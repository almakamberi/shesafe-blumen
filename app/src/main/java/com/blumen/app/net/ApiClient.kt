package com.blumen.app.net

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** One response. [code] is -1 when the server could not be reached at all. */
internal class ApiResponse(val code: Int, val body: JSONObject?) {
    val ok get() = code in 200..299
    val unreachable get() = code == -1
}

/**
 * A very small JSON client for the backend (backend/README.md, "API for the Android app"),
 * on the platform's HttpURLConnection and org.json: no extra dependencies.
 *
 * Blocking: call it only off the main thread (AlertReporter does). It never throws for
 * network problems; it returns [ApiResponse.unreachable] instead. It logs nothing.
 */
internal class ApiClient(private val baseUrl: String) {

    fun call(
        method: String,
        path: String,
        body: JSONObject? = null,
        bearer: String? = null,
        headers: Map<String, String> = emptyMap(),
    ): ApiResponse {
        val conn = try {
            URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            return ApiResponse(-1, null)
        }
        return try {
            // HttpURLConnection has no PATCH; Laravel honours the override header on a POST.
            if (method == "PATCH") {
                conn.requestMethod = "POST"
                conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            } else {
                conn.requestMethod = method
            }
            conn.connectTimeout = TIMEOUT_MS
            conn.readTimeout = TIMEOUT_MS
            conn.useCaches = false
            conn.setRequestProperty("Accept", "application/json")
            bearer?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            ApiResponse(code, runCatching { JSONObject(text) }.getOrNull())
        } catch (e: Exception) {
            ApiResponse(-1, null)
        } finally {
            conn.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
    }
}
