package com.interviewprep.brokencalc

import android.util.Log
import okhttp3.Dns
import okio.Buffer
import okio.Pipe
import okio.buffer
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.Socket
import java.net.SocketAddress
import javax.net.SocketFactory
import kotlin.concurrent.thread

// ─────────────────────────────────────────────────────────────────────────────
// THE "NETWORK" BETWEEN THE APP AND THE PRETEND SERVER. NOT PART OF THE EXERCISE, DON'T FIX IT.
//
// OkHttp asks the socket factory for a connection and gets one that never leaves the app:
// two in-memory pipes with CloudServer on the other end. So it needs no internet and no
// INTERNET permission. Everything above the socket is the real OkHttp, so interceptors,
// authenticators, timeouts and cancelling all work like they do with a real server.
// ─────────────────────────────────────────────────────────────────────────────

const val CLOUD_HOST = "cloud.brokencalc.test"

// the name doesn't exist, so don't ask a real DNS server for it
object CloudDns : Dns {
    override fun lookup(hostname: String): List<InetAddress> =
        listOf(InetAddress.getByAddress(hostname, byteArrayOf(127, 0, 0, 1)))
}

object CloudSocketFactory : SocketFactory() {
    override fun createSocket(): Socket = CloudSocket()
    override fun createSocket(host: String?, port: Int): Socket = CloudSocket()
    override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket = CloudSocket()
    override fun createSocket(host: InetAddress?, port: Int): Socket = CloudSocket()
    override fun createSocket(host: InetAddress?, port: Int, localHost: InetAddress?, localPort: Int): Socket = CloudSocket()
}

private class CloudSocket : Socket() {
    private val toServer = Pipe(1024 * 1024)
    private val toApp = Pipe(1024 * 1024)
    private val input = toApp.source.buffer().inputStream()
    private val output = toServer.sink.buffer().outputStream()
    private var timeoutMs = 0

    @Volatile
    private var connected = false

    @Volatile
    private var closed = false

    override fun connect(endpoint: SocketAddress?) = connect(endpoint, 0)

    override fun connect(endpoint: SocketAddress?, timeout: Int) {
        connected = true
        thread(name = "CloudServer", isDaemon = true) { serveOneRequest() }
    }

    override fun close() {
        closed = true
        toServer.cancel()
        toApp.cancel()
    }

    override fun getInputStream(): InputStream = input
    override fun getOutputStream(): OutputStream = output
    override fun isConnected() = connected
    override fun isClosed() = closed
    override fun isInputShutdown() = closed
    override fun isOutputShutdown() = closed
    override fun setSoTimeout(timeout: Int) {
        timeoutMs = timeout
    }
    override fun getSoTimeout() = timeoutMs
    override fun toString() = "CloudSocket"

    // plain HTTP/1.1, one request per connection
    private fun serveOneRequest() {
        var requestLine = ""
        try {
            val source = toServer.source.buffer()
            requestLine = source.readUtf8LineStrict()
            val headers = HashMap<String, String>()
            while (true) {
                val line = source.readUtf8LineStrict()
                if (line == "") break
                headers[line.substringBefore(":").trim().lowercase()] = line.substringAfter(":").trim()
            }
            val body = source.readUtf8(headers["content-length"]?.toLong() ?: 0L)
            val (method, path) = requestLine.split(" ")

            val response = CloudServer.handle(ServerRequest(method, path, headers, body))
            Thread.sleep(response.delayMs)

            val bytes = Buffer().writeUtf8(response.body)
            val sink = toApp.sink.buffer()
            sink.writeUtf8("HTTP/1.1 " + response.code + " \r\n")
            sink.writeUtf8("Content-Type: application/json\r\n")
            sink.writeUtf8("Content-Length: " + bytes.size + "\r\n")
            sink.writeUtf8("Connection: close\r\n")
            for ((name, value) in response.headers) sink.writeUtf8("$name: $value\r\n")
            sink.writeUtf8("\r\n")
            sink.writeAll(bytes)
            sink.close()
        } catch (e: IOException) {
            Log.d("CloudServer", requestLine.removeSuffix(" HTTP/1.1") + ": the app hung up before the answer was sent")
        }
    }
}
