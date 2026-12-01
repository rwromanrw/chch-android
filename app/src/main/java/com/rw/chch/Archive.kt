package com.rw.chch

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import okhttp3.Request

/** Durable snapshots, stored separately from the disposable thread and image caches. */
object Archive {
    data class Entry(val board: String, val num: Int, val title: String, val saved: Long, val bytes: Long, val images: Int, val totalImages: Int)
    data class Match(val board: String, val num: Int, val title: String, val post: Int, val excerpt: String)

    private fun root(context: Context) = File(context.filesDir, "archive")
    private fun folder(context: Context, board: String, num: Int): File {
        require(board.isNotEmpty() && board.all { it.isLetterOrDigit() } && num > 0)
        return File(root(context), "$board-$num")
    }

    fun read(context: Context, board: String, num: Int): ThreadPage? = runCatching {
        val raw = AtomicFile(File(folder(context, board, num), "thread.json")).readFully().decodeToString()
        JsonRead.thread(raw, board, num)
    }.getOrNull()

    fun list(context: Context): List<Entry> = root(context).listFiles().orEmpty().mapNotNull { dir ->
        val board = dir.name.substringBeforeLast('-', "")
        val num = dir.name.substringAfterLast('-', "").toIntOrNull() ?: return@mapNotNull null
        if (!dir.isDirectory || board.isEmpty() || !board.all { it.isLetterOrDigit() }) return@mapNotNull null
        val page = read(context, board, num) ?: return@mapNotNull null
        val snapshot = File(dir, "thread.json")
        val media = File(dir, "media").listFiles().orEmpty().filter { it.isFile && !it.name.endsWith(".tmp") }
        val total = page.posts.flatMap { it.files }.filter { it.isImage }.mapNotNull { it.fullUrl }.distinct().size
        Entry(board, num, page.title.ifBlank { "Тред $num" }, snapshot.lastModified(), snapshot.length() + media.sumOf { it.length() }, media.size, total)
    }.sortedByDescending { it.saved }

    fun image(context: Context, board: String, num: Int, url: String?): File? {
        if (url == null) return null
        return File(File(folder(context, board, num), "media"), mediaName(url)).takeIf { it.isFile }
    }

    private fun mediaName(url: String): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        val extension = url.substringBefore('?').substringBefore('#').substringAfterLast('.', "").lowercase()
        return if (extension in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "apng")) "$hash.$extension" else hash
    }

    fun delete(context: Context, board: String, num: Int): Boolean =
        folder(context, board, num).deleteRecursively()

    fun save(context: Context, api: DvachApi, page: ThreadPage, withImages: Boolean, fromArchive: Boolean = false, onProgress: (Int, Int) -> Unit) {
        val saved = runCatching {
            AtomicFile(File(folder(context, page.board, page.num), "thread.json")).readFully().decodeToString()
        }.getOrNull()
        val raw = (if (fromArchive) saved else Disk.readRaw(context, page.board, page.num) ?: saved)
            ?: throw IOException("Нет загруженного треда")
        JsonRead.thread(raw, page.board, page.num)
        val dir = folder(context, page.board, page.num)
        if (!dir.exists() && !dir.mkdirs()) throw IOException("Не удалось создать архив")
        val atomic = AtomicFile(File(dir, "thread.json"))
        val stream = atomic.startWrite()
        try {
            stream.write(raw.toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
        if (!withImages) return
        val media = page.posts.flatMap { it.files }.filter { it.isImage }.mapNotNull { it.fullUrl }.distinct()
        val mediaDir = File(dir, "media")
        if (!mediaDir.exists() && !mediaDir.mkdirs()) throw IOException("Не удалось создать папку изображений")
        media.forEachIndexed { index, url ->
            if (image(context, page.board, page.num, url) == null) {
                val target = AtomicFile(File(mediaDir, mediaName(url)))
                api.client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("Изображение недоступно: ${response.code}")
                    val output = target.startWrite()
                    try {
                        response.body.byteStream().use { it.copyTo(output) }
                        target.finishWrite(output)
                    } catch (error: Exception) {
                        target.failWrite(output)
                        throw error
                    }
                }
            }
            onProgress(index + 1, media.size)
        }
    }

    fun search(context: Context, query: String): List<Match> {
        if (query.isBlank()) return emptyList()
        return list(context).flatMap { item ->
            read(context, item.board, item.num)?.posts.orEmpty().mapNotNull { post ->
                val plain = HtmlText.pieces(post.comment).joinToString("") { piece ->
                    when (piece) {
                        is Piece.Text -> piece.value
                        is Piece.Reply -> piece.label
                        is Piece.External -> piece.label
                        is Piece.Spoiler -> piece.value
                    }
                }.replace('\n', ' ')
                val index = plain.indexOf(query, ignoreCase = true)
                if (index < 0 && !post.subject.contains(query, true)) null else {
                    val start = (index - 55).coerceAtLeast(0)
                    Match(item.board, item.num, item.title, post.num, plain.drop(start).take(150))
                }
            }
        }
    }

    fun export(context: Context, entry: Entry, uri: Uri, withImages: Boolean) {
        val page = read(context, entry.board, entry.num) ?: throw IOException("Архив не найден")
        fun escape(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
        val html = buildString {
            append("<!doctype html><html lang=\"ru\"><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width\"><title>")
            append(escape(page.title))
            append("</title><style>body{max-width:48rem;margin:auto;padding:1rem;font:16px/1.5 system-ui}article{padding:1rem 0;border-bottom:1px solid #ccc}pre{white-space:pre-wrap;font:inherit}img{max-width:100%;max-height:24rem}</style><h1>")
            append(escape(page.title)).append("</h1>")
            page.posts.forEach { post ->
                append("<article id=\"").append(post.num).append("\"><b>№").append(post.num).append("</b><pre>")
                HtmlText.pieces(post.comment).forEach { piece ->
                    when (piece) {
                        is Piece.Text -> append(escape(piece.value))
                        is Piece.Reply -> append("<a href=\"#").append(piece.number).append("\">").append(escape(piece.label)).append("</a>")
                        is Piece.External -> append(escape(piece.label))
                        is Piece.Spoiler -> append(escape(piece.value))
                    }
                }
                append("</pre>")
                if (withImages) post.files.forEach { file ->
                    val saved = image(context, page.board, page.num, file.fullUrl)
                    if (saved != null) append("<img loading=\"lazy\" src=\"media/").append(saved.name).append("\" alt=\"\">")
                }
                append("</article>")
            }
            append("</html>")
        }
        val stream = context.contentResolver.openOutputStream(uri) ?: throw IOException("Не удалось открыть файл")
        stream.use { out ->
            if (!withImages) out.write(html.toByteArray()) else ZipOutputStream(out).use { zip ->
                zip.putNextEntry(ZipEntry("index.html")); zip.write(html.toByteArray()); zip.closeEntry()
                File(folder(context, entry.board, entry.num), "media").listFiles().orEmpty().filter { it.isFile }.forEach { file ->
                    zip.putNextEntry(ZipEntry("media/${file.name}")); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
            }
        }
    }
}
