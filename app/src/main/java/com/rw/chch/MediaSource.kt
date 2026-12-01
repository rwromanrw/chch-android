package com.rw.chch

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.io.InputStream

@UnstableApi
internal class ChchMediaSource(private val client: OkHttpClient) : BaseDataSource(true) {
    private var response: Response? = null
    private var stream: InputStream? = null
    private var remaining = C.LENGTH_UNSET.toLong()
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        val address = Dvach.url(dataSpec.uri.toString()) ?: throw IOException("Видео недоступно")
        val request = Request.Builder().url(address)
        dataSpec.httpRequestHeaders.forEach { (name, value) -> request.header(name, value) }
        request.header("Accept-Encoding", "identity")
        if (dataSpec.position != 0L || dataSpec.length != C.LENGTH_UNSET.toLong()) {
            val end = if (dataSpec.length == C.LENGTH_UNSET.toLong()) "" else (dataSpec.position + dataSpec.length - 1).toString()
            request.header("Range", "bytes=" + dataSpec.position + "-" + end)
        }
        val received = client.newCall(request.build()).execute()
        try {
            if (!received.isSuccessful) throw IOException("HTTP " + received.code)
            val input = received.body.byteStream()
            var skip = if (received.code == 200) dataSpec.position else 0L
            val length = received.body.contentLength()
            remaining = when {
                dataSpec.length != C.LENGTH_UNSET.toLong() -> dataSpec.length
                length >= 0 -> (length - skip).coerceAtLeast(0)
                else -> C.LENGTH_UNSET.toLong()
            }
            while (skip > 0) {
                val skipped = input.skip(skip)
                if (skipped <= 0) {
                    if (input.read() < 0) throw IOException("Позиция вне файла")
                    skip--
                } else skip -= skipped
            }
            response = received
            stream = input
            opened = true
            transferStarted(dataSpec)
            return remaining
        } catch (error: Exception) {
            received.close()
            throw error
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (remaining == 0L) return C.RESULT_END_OF_INPUT
        val available = if (remaining < 0) length else minOf(length.toLong(), remaining).toInt()
        val result = requireNotNull(stream).read(buffer, offset, available)
        if (result < 0) return C.RESULT_END_OF_INPUT
        if (remaining > 0) remaining -= result
        bytesTransferred(result)
        return result
    }

    override fun getUri(): android.net.Uri? = response?.request?.url?.toString()?.let(android.net.Uri::parse)

    override fun close() {
        try {
            response?.close()
        } finally {
            response = null
            stream = null
            if (opened) {
                opened = false
                transferEnded()
            }
        }
    }
}

@UnstableApi
internal fun buildChchPlayer(
    context: android.content.Context, client: OkHttpClient, preferSoftware: Boolean = false,
): androidx.media3.exoplayer.ExoPlayer {
    val renderers = androidx.media3.exoplayer.DefaultRenderersFactory(context).setEnableDecoderFallback(true)
    if (preferSoftware) {
        renderers.setMediaCodecSelector { mime, secure, tunneling ->
            androidx.media3.exoplayer.mediacodec.MediaCodecSelector.DEFAULT
                .getDecoderInfos(mime, secure, tunneling).sortedBy { !it.softwareOnly }
        }
    }
    val source = androidx.media3.exoplayer.source.ProgressiveMediaSource.Factory { ChchMediaSource(client) }
    return androidx.media3.exoplayer.ExoPlayer.Builder(context, renderers).setMediaSourceFactory(source).build()
}
