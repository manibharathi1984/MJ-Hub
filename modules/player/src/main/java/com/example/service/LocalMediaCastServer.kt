package com.example.service

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.net.ConnectivityManager
import android.provider.OpenableColumns
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/**
 * Tiny LAN HTTP server used when a Cast receiver needs to read media behind
 * an Android content:// or file:// URI.
 */
class LocalMediaCastServer(private val context: Context) {
    private data class Entry(
        val uri: Uri,
        val mimeType: String,
        val length: Long?
    )

    private val entries = ConcurrentHashMap<String, Entry>()
    @Volatile private var serverSocket: ServerSocket? = null
    @Volatile private var running = false
    private var port: Int = 0

    fun start() {
        if (running) return
        val socket = ServerSocket(0, 16, InetAddress.getByName("0.0.0.0"))
        serverSocket = socket
        port = socket.localPort
        running = true
        thread(name = "MJ-CastHttpServer", isDaemon = true) {
            while (running) {
                try {
                    val client = socket.accept()
                    thread(name = "MJ-CastHttpClient", isDaemon = true) { handle(client) }
                } catch (_: Exception) {
                    if (!running) break
                }
            }
        }
    }

    fun stop() {
        running = false
        try { serverSocket?.close() } catch (_: Exception) {}
        serverSocket = null
        entries.clear()
    }

    fun urlFor(uri: Uri, mimeType: String?): String {
        if (!running) start()
        val token = UUID.randomUUID().toString().replace("-", "")
        val type = mimeType?.takeIf { it.isNotBlank() }
            ?: context.contentResolver.getType(uri)
            ?: "application/octet-stream"
        entries[token] = Entry(uri, type, queryLength(uri))
        val host = localIpv4Address()
            ?: throw IllegalStateException("No LAN IPv4 address available for Cast")
        return "http://$host:$port/cast/$token"
    }

    private fun handle(socket: Socket) {
        socket.use { client ->
            val reader = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.US_ASCII))
            val requestLine = reader.readLine() ?: return
            val headers = HashMap<String, String>()
            while (true) {
                val line = reader.readLine() ?: return
                if (line.isEmpty()) break
                val colon = line.indexOf(':')
                if (colon > 0) {
                    headers[line.substring(0, colon).trim().lowercase()] =
                        line.substring(colon + 1).trim()
                }
            }

            val parts = requestLine.split(' ')
            if (parts.size < 2 || (parts[0] != "GET" && parts[0] != "HEAD")) {
                writeError(client, 405, "Method Not Allowed")
                return
            }

            val path = parts[1].substringBefore('?')
            val token = path.removePrefix("/cast/")
            val entry = entries[token]
            if (!path.startsWith("/cast/") || entry == null) {
                writeError(client, 404, "Not Found")
                return
            }

            val total = entry.length ?: queryLength(entry.uri)
            val range = headers["range"]?.let(::parseRange)
            val start = range?.first ?: 0L
            val end = when {
                range?.second != null -> range.second!!
                total != null -> total - 1L
                else -> Long.MAX_VALUE
            }

            if (total != null && (start >= total || end < start)) {
                val out = client.getOutputStream()
                out.write(
                    ("HTTP/1.1 416 Range Not Satisfiable\r\n" +
                        "Content-Range: bytes */$total\r\n" +
                        "Connection: close\r\n\r\n").toByteArray(Charsets.US_ASCII)
                )
                out.flush()
                return
            }

            val contentLength = if (total != null) {
                (end.coerceAtMost(total - 1L) - start + 1L)
            } else null

            val status = if (range != null) "206 Partial Content" else "200 OK"
            val out = client.getOutputStream()
            val header = buildString {
                append("HTTP/1.1 $status\r\n")
                append("Content-Type: ${entry.mimeType}\r\n")
                append("Accept-Ranges: bytes\r\n")
                if (contentLength != null) append("Content-Length: $contentLength\r\n")
                if (range != null && total != null) {
                    append("Content-Range: bytes $start-${end.coerceAtMost(total - 1L)}/$total\r\n")
                }
                append("Access-Control-Allow-Origin: *\r\n")
                append("Connection: close\r\n\r\n")
            }
            out.write(header.toByteArray(Charsets.US_ASCII))
            out.flush()

            if (parts[0] == "HEAD") return

            val input = openStream(entry.uri) ?: return
            input.use {
                skipFully(it, start)
                val buffer = ByteArray(64 * 1024)
                var remaining = contentLength
                while (true) {
                    val wanted = if (remaining == null) {
                        buffer.size
                    } else {
                        minOf(buffer.size.toLong(), remaining).toInt()
                    }
                    if (wanted <= 0) break
                    val read = it.read(buffer, 0, wanted)
                    if (read <= 0) break
                    out.write(buffer, 0, read)
                    if (remaining != null) {
                        remaining -= read.toLong()
                        if (remaining <= 0L) break
                    }
                }
                out.flush()
            }
        }
    }

    private fun parseRange(value: String): Pair<Long, Long?>? {
        if (!value.startsWith("bytes=")) return null
        val spec = value.removePrefix("bytes=").substringBefore(',')
        val dash = spec.indexOf('-')
        if (dash < 0) return null
        val start = spec.substring(0, dash).trim().toLongOrNull() ?: return null
        val end = spec.substring(dash + 1).trim().toLongOrNull()
        return start to end
    }

    private fun openStream(uri: Uri): InputStream? =
        try {
            BufferedInputStream(context.contentResolver.openInputStream(uri) ?: return null)
        } catch (_: Exception) {
            null
        }

    /** Resolves a LAN Cast URL back to the original local media URI. */
    fun originalUriFor(url: String): Uri? {
        val token = Uri.parse(url).lastPathSegment ?: return null
        return entries[token]?.uri
    }

    private fun queryLength(uri: Uri): Long? {
        if (uri.scheme == "file") {
            return try {
                java.io.File(uri.path ?: return null).length().takeIf { it > 0L }
            } catch (_: Exception) { null }
        }

        val resolver: ContentResolver = context.contentResolver
        var cursor: Cursor? = null
        return try {
            cursor = resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else null
            } else null
        } catch (_: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }

    private fun skipFully(input: InputStream, bytes: Long) {
        var remaining = bytes
        while (remaining > 0) {
            val skipped = input.skip(remaining)
            if (skipped > 0) {
                remaining -= skipped
            } else {
                if (input.read() < 0) return
                remaining--
            }
        }
    }

    private fun writeError(socket: Socket, code: Int, reason: String) {
        val out = socket.getOutputStream()
        out.write(
            "HTTP/1.1 $code $reason\r\nConnection: close\r\nContent-Length: 0\r\n\r\n"
                .toByteArray(Charsets.US_ASCII)
        )
        out.flush()
    }

    private fun localIpv4Address(): String? {
        // Prefer the currently active network. VPN/virtual interfaces can advertise an
        // unreachable address to the Cast receiver and cause the Cast load to fail.
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val active = cm.activeNetwork
        val activeIpv4 = active?.let { cm.getLinkProperties(it) }
            ?.linkAddresses
            ?.mapNotNull { it.address }
            ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
            ?.hostAddress
        if (activeIpv4 != null) return activeIpv4

        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
        val candidates = mutableListOf<String>()
        while (interfaces.hasMoreElements()) {
            val networkInterface = interfaces.nextElement()
            if (!networkInterface.isUp || networkInterface.isLoopback) continue
            val addresses = networkInterface.inetAddresses
            while (addresses.hasMoreElements()) {
                val address = addresses.nextElement()
                if (address is Inet4Address && !address.isLoopbackAddress) {
                    candidates += address.hostAddress
                }
            }
        }
        return candidates.firstOrNull {
            it.startsWith("192.168.") || it.startsWith("10.") || it.startsWith("172.")
        } ?: candidates.firstOrNull()
    }
}
