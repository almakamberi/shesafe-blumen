package com.blumen.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import java.security.MessageDigest

/**
 * Small persistent settings shared by the real app and the calculator disguise.
 * The PIN is stored only as a salted SHA-256 hash, never in plain text.
 */
object Prefs {
    private const val FILE = "blumen"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_DISGUISE = "disguise"
    private const val KEY_API_TOKEN = "api_token"
    private const val DEMO_PIN = "1234"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun hash(pin: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("blumen:$pin".toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun pinIsDefault(ctx: Context) = !prefs(ctx).contains(KEY_PIN_HASH)

    fun checkPin(ctx: Context, pin: String): Boolean {
        val stored = prefs(ctx).getString(KEY_PIN_HASH, null) ?: return pin == DEMO_PIN
        return stored == hash(pin)
    }

    fun setPin(ctx: Context, pin: String) {
        prefs(ctx).edit().putString(KEY_PIN_HASH, hash(pin)).apply()
    }

    /** The app user's sign-in token for the backend (Sanctum). Not the per-alert control token. */
    fun apiToken(ctx: Context): String? = prefs(ctx).getString(KEY_API_TOKEN, null)

    fun setApiToken(ctx: Context, token: String?) {
        prefs(ctx).edit().apply { if (token == null) remove(KEY_API_TOKEN) else putString(KEY_API_TOKEN, token) }.apply()
    }

    /** Privacy check-up steps she has marked done (ids only). */
    fun checksDone(ctx: Context): Set<String> = prefs(ctx).getStringSet("checks_done", emptySet()) ?: emptySet()

    fun setChecksDone(ctx: Context, ids: Set<String>) {
        prefs(ctx).edit().putStringSet("checks_done", ids).apply()
    }

    fun disguised(ctx: Context) = prefs(ctx).getBoolean(KEY_DISGUISE, false)

    /**
     * Swaps which launcher entry is visible: "b.lumen" or "Calculator". Both are
     * activity-aliases in the manifest; exactly one is enabled at a time. Launchers can take
     * a few seconds to refresh, and a home-screen shortcut to the old icon may disappear.
     */
    fun setDisguised(ctx: Context, on: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_DISGUISE, on).apply()
        val pm = ctx.packageManager
        val real = ComponentName(ctx, "com.blumen.app.Launcher")
        val calc = ComponentName(ctx, "com.blumen.app.LauncherCalculator")
        pm.setComponentEnabledSetting(
            calc,
            if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
        pm.setComponentEnabledSetting(
            real,
            if (on) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
