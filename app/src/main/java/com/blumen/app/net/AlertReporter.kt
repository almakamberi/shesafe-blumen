package com.blumen.app.net

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import android.util.Log
import com.blumen.app.BuildConfig
import com.blumen.app.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/**
 * Reports the phone's own alert to the team's log server (backend/, Operate > Alerts).
 *
 * The alert itself goes phone to phone. This is only the team's copy, so:
 * - Every public call returns at once and never throws; all network work runs on a background
 *   queue. Nothing here can block or delay the nearby alert, and nothing is shown on screen.
 * - Failures are quiet: the queue retries with backoff while the alert lives.
 * - The server copy is keyed by the same alert id the nearby message carries, and names the
 *   sender only by the rotating per-alert pseudonym. It is not linked to her account.
 * - The control token that lets this phone update or end the alert lives in memory only,
 *   for the life of the alert.
 * - Logs (debug builds only) carry the call and status code, never coordinates or tokens.
 */
object AlertReporter {
    private const val TAG = "AlertReporter"

    /** The server expires an alert after 60 quiet minutes; stay well inside that. */
    private const val HEARTBEAT_MS = 2 * 60_000L

    /** Counts tick quickly while the alert spreads; send them in batches. */
    private const val COALESCE_MS = 1_500L
    private const val RETRY_MIN_MS = 5_000L
    private const val RETRY_MAX_MS = 60_000L

    /** Stop retrying an alert the server never heard about after this long. */
    private const val GIVE_UP_MS = 2 * 60 * 60_000L

    /** A demo point in central Prishtina, used only when the phone has no location to give. */
    private const val DEMO_LAT = 42.6629
    private const val DEMO_LNG = 21.1655

    // One queue: every state change and every request runs here, in order.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val queue = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + queue)

    private class Report(val uid: String, val pseudonym: String, var reached: Int) {
        val startedAt = SystemClock.elapsedRealtime()
        val wake = Channel<Unit>(Channel.CONFLATED)
        var responders = 0
        var ended = false

        var controlToken: String? = null
        var sentReached = -1
        var sentResponders = -1
        var lastContact = 0L
    }

    private var current: Report? = null

    /** The alert went out (after the countdown). Starts the server copy. */
    fun sent(context: Context, alertId: String, pseudonym: String, phonesReached: Int) {
        val app = context.applicationContext
        if (!enabled(app)) return
        scope.launch {
            current?.let { it.ended = true; it.wake.trySend(Unit) }
            val report = Report(alertId, pseudonym, phonesReached)
            current = report
            run(app, report)
        }
    }

    /** Counts as seen so far. Safe to call on every change; calls are batched. */
    fun counts(alertId: String, phonesReached: Int, responders: Int) {
        scope.launch {
            val r = current?.takeIf { it.uid == alertId } ?: return@launch
            r.reached = maxOf(r.reached, phonesReached)
            r.responders = maxOf(r.responders, responders)
            r.wake.trySend(Unit)
        }
    }

    /** "I'm safe, end alert". The server deletes the stored location. */
    fun ended(alertId: String) {
        scope.launch {
            val r = current?.takeIf { it.uid == alertId } ?: return@launch
            r.ended = true
            r.wake.trySend(Unit)
        }
    }

    /** Off without a server, or with no way to sign in (release builds have no sign-in yet). */
    private fun enabled(context: Context) =
        BuildConfig.API_BASE_URL.isNotBlank() && (Prefs.apiToken(context) != null || canSignIn())

    private fun canSignIn() = BuildConfig.DEBUG && BuildConfig.DEMO_EMAIL.isNotBlank()

    private enum class Step { Wait, Retry, Done }

    private suspend fun run(context: Context, r: Report) {
        val api = ApiClient(BuildConfig.API_BASE_URL)
        var backoff = RETRY_MIN_MS
        while (true) {
            // Anything unexpected is treated like a failed request: quiet, and retried.
            when (runCatching { step(context, api, r) }.getOrDefault(Step.Retry)) {
                Step.Done -> break
                Step.Wait -> {
                    backoff = RETRY_MIN_MS
                    withTimeoutOrNull(HEARTBEAT_MS) { r.wake.receive() }
                    if (!r.ended) delay(COALESCE_MS)
                }
                Step.Retry -> {
                    if (r.controlToken == null && SystemClock.elapsedRealtime() - r.startedAt > GIVE_UP_MS) break
                    delay(backoff)
                    backoff = minOf(backoff * 2, RETRY_MAX_MS)
                }
            }
        }
        r.controlToken = null
        if (current === r) current = null
    }

    private fun step(context: Context, api: ApiClient, r: Report): Step {
        val bearer = token(context, api) ?: return if (canSignIn()) Step.Retry else Step.Done

        // 1. Create the server copy.
        if (r.controlToken == null) {
            val here = location(context)
            val res = api.call(
                "POST", "/api/alerts",
                JSONObject()
                    .put("alert_uid", r.uid)
                    .put("sender_pseudonym", r.pseudonym)
                    .put("latitude", here?.latitude ?: DEMO_LAT)
                    .put("longitude", here?.longitude ?: DEMO_LNG)
                    .put("phones_reached", r.reached),
                bearer = bearer,
            )
            log("create", res)
            when {
                res.code == 201 -> {
                    r.controlToken = res.body?.optString("control_token")?.takeIf { it.isNotEmpty() } ?: return Step.Done
                    r.sentReached = r.reached
                    r.sentResponders = 0
                    r.lastContact = SystemClock.elapsedRealtime()
                }
                res.code == 401 -> { Prefs.setApiToken(context, null); return Step.Retry }
                // 422: invalid, or this id already exists and its token was lost. Nothing to retry.
                res.code in 400..499 -> return Step.Done
                else -> return Step.Retry
            }
        }
        val control = mapOf("X-Alert-Token" to r.controlToken!!)

        // 2. Ended: tell the server, which deletes the location. Safe to repeat.
        if (r.ended) {
            val res = api.call("POST", "/api/alerts/${r.uid}/end", bearer = bearer, headers = control)
            log("end", res)
            return when {
                res.ok -> Step.Done
                res.code == 401 -> { Prefs.setApiToken(context, null); Step.Retry }
                res.code in 400..499 -> Step.Done
                else -> Step.Retry
            }
        }

        // 3. Live: send new counts, or a heartbeat so the server does not expire it.
        val changed = r.reached != r.sentReached || r.responders != r.sentResponders
        val quiet = SystemClock.elapsedRealtime() - r.lastContact >= HEARTBEAT_MS - COALESCE_MS
        if (!changed && !quiet) return Step.Wait

        val reached = r.reached
        val responders = r.responders
        val body = JSONObject().put("phones_reached", reached).put("responders_count", responders)
        location(context)?.let { body.put("latitude", it.latitude).put("longitude", it.longitude) }
        val res = api.call("PATCH", "/api/alerts/${r.uid}", body, bearer = bearer, headers = control)
        log("update", res)
        return when {
            res.ok -> {
                r.sentReached = reached
                r.sentResponders = responders
                r.lastContact = SystemClock.elapsedRealtime()
                Step.Wait
            }
            res.code == 401 -> { Prefs.setApiToken(context, null); Step.Retry }
            // 409: the server already ended or expired it. 403/404: not ours to change.
            res.code in 400..499 -> Step.Done
            else -> Step.Retry
        }
    }

    /**
     * The app user's API token. DEBUG ONLY for now: signs in as the demo user from
     * local.properties (blumen.demoEmail) and keeps the token in [Prefs].
     */
    private fun token(context: Context, api: ApiClient): String? {
        Prefs.apiToken(context)?.let { return it }
        if (!canSignIn()) return null
        val res = api.call(
            "POST", "/api/login",
            JSONObject()
                .put("email", BuildConfig.DEMO_EMAIL)
                .put("password", BuildConfig.DEMO_PASSWORD)
                .put("device_name", "b.lumen debug"),
        )
        log("login", res)
        val token = res.body?.optString("token")?.takeIf { res.ok && it.isNotEmpty() } ?: return null
        Prefs.setApiToken(context, token)
        return token
    }

    /** The last fix the phone has, if she has allowed location. Never logged. */
    @SuppressLint("MissingPermission")
    private fun location(context: Context): Location? {
        val granted = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
        if (!granted) return null
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        return runCatching {
            lm.getProviders(true)
                .mapNotNull { lm.getLastKnownLocation(it) }
                .maxByOrNull { it.elapsedRealtimeNanos }
        }.getOrNull()
    }

    private fun log(call: String, res: ApiResponse) {
        if (BuildConfig.DEBUG) Log.d(TAG, "$call -> ${if (res.unreachable) "unreachable" else res.code}")
    }
}
