package com.rw.chch

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.Locale
import java.util.UUID

class DownloadControl {
    @Volatile private var cancelled = false
    @Volatile private var call: Call? = null

    fun cancel() {
        cancelled = true
        call?.cancel()
    }

    internal fun attach(value: Call) {
        call = value
        if (cancelled) value.cancel()
    }

    internal fun detach() { call = null }

    internal fun check() {
        if (cancelled) throw IOException("Canceled")
    }
}

object Saves {
    const val root = "download/2ch Browser"
    private val transfer = Mutex()
    fun fileName(url: String): String {
        val name = urlName(url).replace(Regex("[^A-Za-z0-9._-]"), "_")
        return name.takeIf { it.isNotBlank() && it != "." && it != ".." } ?: "file"
    }

    private fun urlName(url: String) = url.substringBefore('?').substringBefore('#').substringAfterLast('/').trim()

    fun threadFolder(num: Int) = root

    private fun prefs(context: Context) = context.getSharedPreferences("downloads", Context.MODE_PRIVATE)

    fun selectedFolder(context: Context): Uri? =
        prefs(context).getString("folder", null)?.let(Uri::parse)

    fun chooseFolder(context: Context, uri: Uri?) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        if (uri != null) context.contentResolver.takePersistableUriPermission(uri, flags)
        val previous = selectedFolder(context)
        prefs(context).edit().putString("folder", uri?.toString()).apply()
        if (previous != null && previous != uri) {
            runCatching { context.contentResolver.releasePersistableUriPermission(previous, flags) }
        }
    }

    suspend fun present(context: Context, url: String): Boolean = withContext(Dispatchers.IO) {
        url.isNotBlank() && runCatching { destination(context).find(fileName(url)) != null }.getOrDefault(false)
    }

    fun mega(done: Long, total: Long): String {
        fun one(bytes: Long) = String.format(Locale.US, "%,.1f", bytes / 1_048_576.0)
            .replace(',', ' ').replace('.', ',')
        return if (total > 0) one(done) + " / " + one(total) + " МБ" else one(done) + " МБ"
    }

    suspend fun saveChosen(
        context: Context, api: DvachApi, url: String, replace: Boolean,
        control: DownloadControl = DownloadControl(),
        onProgress: ((Long, Long) -> Unit)? = null,
    ): String = save(context, api, url, if (replace) Collision.Replace else Collision.Copy, control, onProgress)

    suspend fun saveOne(
        context: Context, api: DvachApi, url: String,
        control: DownloadControl = DownloadControl(),
        onProgress: ((Long, Long) -> Unit)? = null,
    ): String = save(context, api, url, Collision.Skip, control, onProgress)

    suspend fun saveLocal(
        context: Context, api: DvachApi, url: String, local: File, replace: Boolean?,
        control: DownloadControl = DownloadControl(), onProgress: ((Long, Long) -> Unit)? = null,
    ): String = save(
        context, api, url,
        when (replace) { null -> Collision.Skip; true -> Collision.Replace; false -> Collision.Copy },
        control, onProgress, local,
    )

    suspend fun savePost(context: Context, api: DvachApi, urls: List<String>): String {
        if (urls.isEmpty()) return "В посте нет файлов"
        if (urls.size == 1) return saveOne(context, api, urls.first())
        val messages = urls.distinct().map { saveOne(context, api, it) }
        val saved = messages.count { it.startsWith("Сохранено в ") }
        return if (saved > 0) "Сохранено файлов: " + saved + " из " + messages.size
        else messages.first()
    }

    private enum class Collision { Skip, Copy, Replace }

    private suspend fun save(
        context: Context, api: DvachApi, url: String, collision: Collision, control: DownloadControl,
        onProgress: ((Long, Long) -> Unit)?, local: File? = null,
    ): String = withContext(Dispatchers.IO) {
        transfer.withLock {
            try {
                control.check()
                val folder = destination(context)
                val name = fileName(url)
                val old = folder.find(name)
                if (old != null && collision == Collision.Skip) return@withLock "Такой файл уже есть"
                val finalName = if (old != null && collision == Collision.Copy) freshName(folder, name) else name
                val temporary = "ChCh-" + UUID.randomUUID() + "-" + finalName
                var entry = folder.create(temporary, mimeOf(finalName))
                try {
                    if (local == null) {
                        download(api, url, folder.output(entry), control, onProgress)
                    } else {
                        local.inputStream().use { input -> folder.output(entry).use { output -> input.copyTo(output) } }
                    }
                    currentCoroutineContext().ensureActive()
                    control.check()
                    val backup = if (old != null && collision == Collision.Replace) {
                        folder.rename(old, "ChCh-backup-" + UUID.randomUUID() + "-" + name)
                    } else null
                    try {
                        entry = folder.rename(entry, finalName)
                        folder.publish(entry)
                    } catch (error: Exception) {
                        runCatching { folder.delete(entry) }
                        if (backup != null) runCatching { folder.rename(backup, name) }
                        throw error
                    }
                    if (backup != null) runCatching { folder.delete(backup) }
                    "Сохранено в " + folder.label + "/" + finalName
                } catch (error: Exception) {
                    runCatching { folder.delete(entry) }
                    throw error
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SecurityException) {
                "Нет доступа к папке загрузок. Выбери её в настройках"
            } catch (_: IllegalArgumentException) {
                "Android не открыл папку загрузок. Выбери её в настройках"
            } catch (error: IOException) {
                if (error.message == "Canceled") "Загрузка отменена" else "Не удалось сохранить файл"
            }
        }
    }

    suspend fun fileForSharing(
        context: Context, api: DvachApi, url: String, control: DownloadControl,
        onProgress: ((Long, Long) -> Unit)?, local: File? = null,
    ): File = withContext(Dispatchers.IO) {
        transfer.withLock {
            val folder = File(File(context.cacheDir, "share"), UUID.randomUUID().toString())
            if (!folder.mkdirs()) throw IOException("Не удалось создать папку")
            val file = File(folder, fileName(url))
            try {
                if (local == null) download(api, url, file.outputStream(), control, onProgress)
                else local.inputStream().use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                control.check()
                file
            } catch (error: Exception) {
                folder.deleteRecursively()
                throw error
            }
        }
    }

    private suspend fun download(
        api: DvachApi, url: String, output: OutputStream, control: DownloadControl,
        progress: ((Long, Long) -> Unit)?,
    ) = output.use { out ->
        val approved = Dvach.url(url) ?: throw IOException("Некорректный адрес файла")
        val call = api.mediaClient.newCall(Request.Builder().url(approved).build())
        control.attach(call)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP " + response.code)
                val expected = response.body.contentLength()
                var written = 0L
                response.body.byteStream().use { input ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        written += read
                        if (progress != null && written / (256 * 1024) != (written - read) / (256 * 1024)) {
                            withContext(Dispatchers.Main) { progress(written, expected) }
                        }
                    }
                }
                if (written == 0L || (expected >= 0 && written != expected)) throw IOException("Неполный файл")
                if (call.isCanceled()) throw IOException("Canceled")
            }
        } finally {
            control.detach()
        }
    }

    private fun freshName(folder: Folder, name: String): String {
        val extension = name.substringAfterLast('.', "")
        val base = name.substringBeforeLast('.', name)
        var index = 2
        while (true) {
            val label = base + " " + index
            val candidate = if (extension.isEmpty() || extension == name) label else label + "." + extension
            if (folder.find(candidate) == null) return candidate
            index++
        }
    }

    private fun destination(context: Context): Folder {
        selectedFolder(context)?.let { return TreeFolder(context.contentResolver, it) }
        return MediaFolder(context.contentResolver)
    }

    private interface Folder {
        val label: String
        fun find(name: String): Uri?
        fun create(name: String, mime: String): Uri
        fun output(uri: Uri): OutputStream
        fun rename(uri: Uri, name: String): Uri
        fun publish(uri: Uri) {}
        fun delete(uri: Uri)
    }

    private class MediaFolder(private val resolver: ContentResolver) : Folder {
        private val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        override val label = root
        override fun find(name: String): Uri? = resolver.query(
            collection, arrayOf(MediaStore.MediaColumns._ID),
            MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + " IN (?,?)",
            arrayOf(name, root + "/", "Download/2ch Browser/"), null,
        )?.use { if (it.moveToFirst()) ContentUris.withAppendedId(collection, it.getLong(0)) else null }

        override fun create(name: String, mime: String): Uri = resolver.insert(collection, ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, root + "/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }) ?: throw IOException("Не удалось создать файл")

        override fun output(uri: Uri) = resolver.openOutputStream(uri) ?: throw IOException("Не удалось открыть файл")
        override fun rename(uri: Uri, name: String): Uri {
            if (resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, name) }, null, null) != 1) {
                throw IOException("Не удалось переименовать")
            }
            return uri
        }
        override fun publish(uri: Uri) {
            if (resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null) != 1) {
                throw IOException("Не удалось завершить запись")
            }
        }
        override fun delete(uri: Uri) { resolver.delete(uri, null, null) }
    }

    private class TreeFolder(private val resolver: ContentResolver, private val tree: Uri) : Folder {
        private val parentId = DocumentsContract.getTreeDocumentId(tree)
        private val parent = DocumentsContract.buildDocumentUriUsingTree(tree, parentId)
        override val label = parentId.substringAfter(':').ifBlank { "Выбранная папка" }
        override fun find(name: String): Uri? {
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId)
            val columns = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            return resolver.query(children, columns, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == name) return@use DocumentsContract.buildDocumentUriUsingTree(tree, cursor.getString(0))
                }
                null
            }
        }
        override fun create(name: String, mime: String) =
            DocumentsContract.createDocument(resolver, parent, mime, name) ?: throw IOException("Не удалось создать файл")
        override fun output(uri: Uri) = resolver.openOutputStream(uri) ?: throw IOException("Не удалось открыть файл")
        override fun rename(uri: Uri, name: String) =
            DocumentsContract.renameDocument(resolver, uri, name) ?: throw IOException("Не удалось переименовать")
        override fun delete(uri: Uri) { DocumentsContract.deleteDocument(resolver, uri) }
    }

    internal fun mimeOf(name: String) = when (name.substringAfterLast('.', "").lowercase()) {
        "png", "apng" -> "image/png"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "webm" -> "video/webm"
        "mp4" -> "video/mp4"
        "ogg", "oga" -> "audio/ogg"
        "jpg", "jpeg" -> "image/jpeg"
        else -> "application/octet-stream"
    }
}
