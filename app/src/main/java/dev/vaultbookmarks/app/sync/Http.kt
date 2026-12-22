package dev.vaultbookmarks.app.sync

import java.net.HttpURLConnection
import java.net.URL

data class Response(val code: Int, val body: String, val location: String? = null) {
    val ok: Boolean get() = code in 200..299
}

class HttpException(val code: Int, message: String) : Exception(message)

/** HttpURLConnection, because the app needs a handful of requests a day, not a client library. */
open class Http {

    /**
     * A page fetch. Redirects are followed by hand, three at most: a share sheet's link is often a
     * shortener, and a chain that long is a loop or a trap.
     */
    open fun get(url: String, headers: Map<String, String> = emptyMap()): String {
        var current = url
        var hops = 0
        while (true) {
            val response = raw("GET", current, headers, null, follow = false)
            val location = response.location
            if (response.code in 300..399 && !location.isNullOrBlank()) {
                if (hops >= MAX_REDIRECTS) throw HttpException(response.code, "Too many redirects from ${hostOf(url)}")
                current = URL(URL(current), location).toString()
                hops += 1
                continue
            }
            if (!response.ok) throw HttpException(response.code, "GET ${hostOf(current)} returned ${response.code}")
            return response.body
        }
    }

    open fun request(method: String, url: String, headers: Map<String, String>, body: String?): Response =
        raw(method, url, headers, body, follow = true)

    /** Reads the response line by line as it arrives, for a streamed model answer. */
    open fun stream(method: String, url: String, headers: Map<String, String>, body: String?, onLine: (String) -> Unit) {
        val connection = open(method, url, headers, body, follow = true)
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                val text = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw HttpException(code, "Request failed with $code: " + text.take(300))
            }
            connection.inputStream.bufferedReader().use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    onLine(line)
                    line = reader.readLine()
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun raw(method: String, url: String, headers: Map<String, String>, body: String?, follow: Boolean): Response {
        val connection = open(method, url, headers, body, follow)
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            return Response(code, text, connection.getHeaderField("Location"))
        } finally {
            connection.disconnect()
        }
    }

    private fun open(method: String, url: String, headers: Map<String, String>, body: String?, follow: Boolean): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.connectTimeout = 20000
        connection.readTimeout = 25000
        connection.instanceFollowRedirects = follow
        connection.setRequestProperty("Accept-Encoding", "identity")
        connection.setRequestProperty("User-Agent", BROWSER_UA)
        for ((key, value) in headers) connection.setRequestProperty(key, value)
        if (body != null) {
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        return connection
    }

    private fun hostOf(url: String): String = try {
        URL(url).host
    } catch (e: Exception) {
        url
    }

    companion object {
        const val MAX_REDIRECTS = 3

        /** A phone browser's own UA: some sites serve a readable page only to something that looks like one. */
        const val BROWSER_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}
