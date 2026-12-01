package com.rw.chch

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File

internal fun prepareAttachment(context: Context, uri: Uri): UploadPart {
    val resolver = context.contentResolver
    val mime = resolver.getType(uri).orEmpty()
    if (!mime.startsWith("image/") && !mime.startsWith("video/")) {
        throw ChchError("Можно прикреплять изображения и видео")
    }
    val maxBytes = 32L * 1024 * 1024
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            if (!cursor.isNull(1) && cursor.getLong(1) > maxBytes) throw ChchError("Вложение больше 32 МБ")
            cursor.getString(0)
        }
        ?.substringAfterLast('/')?.substringAfterLast('\\')?.filterNot { it.isISOControl() }
        ?.take(160)?.takeIf { it.isNotBlank() }
        ?: "file." + (MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin")

    val folder = File(context.cacheDir, "reply-files").apply { mkdirs() }
    val file = File.createTempFile("upload-", ".part", folder)
    var converted: File? = null
    try {
        val input = resolver.openInputStream(uri) ?: throw ChchError("Не удалось открыть вложение")
        input.use { source ->
            file.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val size = source.read(buffer)
                    if (size < 0) break
                    total += size
                    if (total > maxBytes) throw ChchError("Вложение больше 32 МБ")
                    out.write(buffer, 0, size)
                }
            }
        }
        if (file.length() == 0L) throw ChchError("Пустое вложение")
        if (mime != "image/heic" && mime != "image/heif") return UploadPart(name, file, mime)

        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, options)
        options.inJustDecodeBounds = false
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 4096) {
            options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
        }
        val bitmap = BitmapFactory.decodeFile(file.path, options) ?: throw ChchError("Не удалось открыть HEIC")
        val jpeg = File.createTempFile("upload-", ".jpg", folder)
        converted = jpeg
        try {
            if (!jpeg.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }) {
                throw ChchError("Не удалось преобразовать HEIC")
            }
        } finally {
            bitmap.recycle()
        }
        file.delete()
        return UploadPart(name.substringBeforeLast('.') + ".jpg", jpeg, "image/jpeg")
    } catch (failure: Exception) {
        file.delete()
        converted?.delete()
        throw failure
    }
}

internal data class CaptchaProgress(
    val puzzle: EmojiCaptcha,
    val picks: List<String> = emptyList(),
    val solved: String? = null,
) {
    fun accept(index: Int, success: String?, next: EmojiCaptcha?): CaptchaProgress {
        val selected = puzzle.keyboard.getOrNull(index) ?: return this
        if (solved != null) return this
        if (!success.isNullOrBlank()) return copy(picks = picks + selected, solved = success)
        if (next == null || next.token != puzzle.token) return this
        val updated = next.copy(hash = puzzle.hash, template = puzzle.template, limit = puzzle.limit)
        return copy(puzzle = updated, picks = picks + selected)
    }
}
