package com.rw.chch

import android.app.Activity
import android.app.Instrumentation
import android.content.ContentUris
import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.CompletableDeferred
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.util.UUID
import java.util.zip.ZipFile

class ChchSmokeRunner : Instrumentation() {
    private var seedUi = false

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        seedUi = arguments?.getString("seed") == "true"
        start()
    }

    override fun onStart() {
        val result = Bundle()
        try {
            runBlocking {
                smoke()
                if (seedUi) seedReader()
            }
            result.putString("stream", "\nChCh smoke passed: cache, archive and export, captcha and posting, origin guard, webm/mp4, downloads and replacement.\n")
            finish(Activity.RESULT_OK, result)
        } catch (failure: Throwable) {
            result.putString("stream", "\n" + failure.stackTraceToString())
            finish(Activity.RESULT_CANCELED, result)
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    private suspend fun smoke() {
        val context = targetContext
        val prefix = "chch-smoke-" + UUID.randomUUID()
        var captchaStarts = 0
        var postsSent = 0
        var click = 0
        var downloadError = false
        var failCaptchaStep = false
        var replaced = false
        val api = DvachApi(context, Interceptor { chain ->
            val request = chain.request()
            val path = request.url.encodedPath
            if (path == "/qa/sample.webm" || path == "/qa/sample.mp4") {
                val bytes = this.context.assets.open(path.substringAfterLast('/')).use { it.readBytes() }
                return@Interceptor Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                    .code(200).message("fixture").body(bytes.toResponseBody()).build()
            }
            var status = 200
            val body = when {
                path == "/qa/res/101.json" ->
                    """{"title":"Тест","threads":[{"posts":[{"num":101},{"num":102}]}]}"""
                path == "/qa/res/102.json" -> "<html>bad gateway</html>"
                path == "/api/mobile/v2/after/qa/101/102" ->
                    """{"is_closed":1,"posts":[{"num":104},{"num":103},{"num":103}]}"""
                path == "/api/captcha/emoji/id" -> {
                    captchaStarts++
                    val hash = "9c3fe792b6760015f8bd07a67125628cff334f06e342d579c1b0a91889c7175fe96dc7c1e36f54616dd3b48d0567fcae5d3509c45741ebed177dadd270db5638"
                    """{"id":"fixture","challenge":{"hash":"$hash","template":"sample-%d","limit":4}}"""
                }
                path == "/api/captcha/emoji/show" ->
                    """{"image":"first","keyboard":["a","b"]}"""
                path == "/api/captcha/emoji/click" -> {
                    check(request.method == "POST")
                    if (failCaptchaStep) {
                        status = 500
                        """{"error":{"message":"Ошибка шага"}}"""
                    } else if (click++ == 0) {
                        """{"image":"second","keyboard":["c","d"]}"""
                    } else """{"success":"local-success"}"""
                }
                path == "/user/posting" -> {
                    check(request.method == "POST")
                    postsSent++
                    val form = request.body as MultipartBody
                    val fields = form.parts.associate { part ->
                        val disposition = checkNotNull(part.headers?.get("Content-Disposition"))
                        val name = disposition.substringAfter("name=\"").substringBefore('"')
                        name to Buffer().also(part.body::writeTo).readUtf8()
                    }
                    check(fields["board"] == "qa" && fields["thread"] == "101")
                    check(fields["comment"] == "Local fixture")
                    if (fields["captcha_type"] == "emoji_captcha" &&
                        fields["emoji_captcha_id"] == "local-success" &&
                        fields["2ch_challenge"] == "2"
                    ) """{"result":1}"""
                    else """{"result":0,"error":{"message":"Капча не валидна"}}"""
                }
                path == "/qa/outside" -> {
                    return@Interceptor Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                        .code(302).message("redirect").header("Location", "https://example.com/file")
                        .body("".toResponseBody()).build()
                }
                path.startsWith("/qa/src/" + prefix) -> when {
                    downloadError -> { status = 500; "failed" }
                    replaced -> "replacement"
                    else -> "original"
                }
                else -> error("Unexpected fixture request: " + path)
            }
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(status).message("fixture").body(body.toResponseBody()).build()
        })

        val raw = api.threadRaw("qa", 101)
        val cache = Disk.threadFile(context, "qa", 101)
        try {
            Disk.writeThread(context, "qa", 101, raw, emptySet())
            val delta = api.after("qa", 101, 102)
            Disk.writeDelta(context, "qa", 101, delta)
            Disk.writeDelta(context, "qa", 101, delta)
            val cached = checkNotNull(Disk.readThread(context, "qa", 101))
            check(cached.posts.map { it.num } == listOf(101, 102, 103, 104))
            check(cached.closed)
            check(runCatching { api.thread("qa", 102) }.exceptionOrNull() is ChchError)
        } finally {
            cache.delete()
        }
        val archiveNum = kotlin.random.Random.nextInt(900_000_000, 990_000_000)
        val archiveRaw = """{"title":"Архив тест","threads":[{"posts":[{"num":$archiveNum,"comment":"Найти эту фразу","files":[{"path":"/qa/src/$prefix.jpg","type":1}]}]}]}"""
        val archiveCache = Disk.threadFile(context, "qa", archiveNum)
        val exported = java.io.File(context.cacheDir, "$prefix.zip")
        try {
            Disk.writeThread(context, "qa", archiveNum, archiveRaw, emptySet())
            val page = checkNotNull(Disk.readThread(context, "qa", archiveNum))
            Archive.save(context, api, page, true) { _, _ -> }
            check(archiveCache.delete())
            val saved = checkNotNull(Archive.read(context, "qa", archiveNum))
            check(saved.posts.single().comment == "Найти эту фразу")
            check(Archive.search(context, "эту фразу").any { it.num == archiveNum && it.post == archiveNum })
            val entry = Archive.list(context).first { it.num == archiveNum }
            check(entry.images == 1 && entry.totalImages == 1)
            val local = checkNotNull(Archive.image(context, "qa", archiveNum, saved.posts.single().files.single().fullUrl))
            downloadError = true
            val address = Dvach.origin + "/qa/src/$prefix-archive.jpg"
            val shared = Saves.fileForSharing(context, api, address, DownloadControl(), null, local)
            check(shared.readText() == "original")
            check(Saves.saveLocal(context, api, address, local, null).startsWith("Сохранено в "))
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            context.contentResolver.delete(collection, "${MediaStore.MediaColumns.DISPLAY_NAME}=?", arrayOf("$prefix-archive.jpg"))
            downloadError = false
            Archive.export(context, entry, Uri.fromFile(exported), true)
            ZipFile(exported).use { zip ->
                val html = zip.getInputStream(zip.getEntry("index.html")).bufferedReader().readText()
                check(html.contains("Найти эту фразу"))
                check(zip.entries().asSequence().any { it.name.startsWith("media/") })
            }
        } finally {
            archiveCache.delete()
            Archive.delete(context, "qa", archiveNum)
            exported.delete()
        }
        check(runCatching {
            api.client.newCall(okhttp3.Request.Builder().url("https://2ch.su/qa/outside").build()).execute()
        }.exceptionOrNull() is java.io.IOException)

        val puzzle = api.emojiCaptcha("qa", 101)
        val (firstSuccess, next) = api.clickEmoji(puzzle.token, 1)
        val first = CaptchaProgress(puzzle).accept(1, firstSuccess, next)
        check(first.picks == listOf("b"))
        failCaptchaStep = true
        check(runCatching { api.clickEmoji(puzzle.token, 0) }.exceptionOrNull() is ChchError)
        check(first.picks == listOf("b"))
        failCaptchaStep = false
        val (success, last) = api.clickEmoji(puzzle.token, 0)
        val solved = first.accept(0, success, last)
        check(solved.picks == listOf("b", "c"))
        api.createPost("qa", 101, "Local fixture", false, solved.puzzle, solved.solved, emptyList())
        check(captchaStarts == 1 && postsSent == 1)

        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val names = listOf("jpg", "webm", "mp4").map { prefix + "." + it }
        val seed = resolver.insert(collection, ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, prefix + "-existing.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Saves.root + "/")
        }) ?: error("Could not seed original download folder")
        fun downloaded(name: String) = resolver.query(collection, arrayOf("_id", "relative_path"),
            MediaStore.MediaColumns.DISPLAY_NAME + "=?", arrayOf(name), null)?.use { cursor ->
            check(cursor.moveToFirst()) { "Missing file " + name }
            ContentUris.withAppendedId(collection, cursor.getLong(0)) to cursor.getString(1)
        } ?: error("No download cursor")
        try {
            val path = downloaded(prefix + "-existing.jpg").second
            names.forEach { name ->
                val url = Dvach.origin + "/qa/src/" + name
                val message = Saves.saveOne(context, api, url)
                check(message.startsWith("Сохранено в ")) { message }
                check(downloaded(name).second == path) { "Folder mismatch " + downloaded(name).second + " vs " + path }
                check(Saves.present(context, url))
            }
            val url = Dvach.origin + "/qa/src/" + names.first()
            downloadError = true
            check(Saves.saveChosen(context, api, url, true) == "Не удалось сохранить файл")
            check(resolver.openInputStream(downloaded(names.first()).first)?.bufferedReader()?.use { it.readText() } == "original")
            downloadError = false
            val cancelled = DownloadControl().apply { cancel() }
            check(Saves.saveChosen(context, api, url, true, cancelled) == "Загрузка отменена")
            check(resolver.openInputStream(downloaded(names.first()).first)?.bufferedReader()?.use { it.readText() } == "original")
            replaced = true
            val message = Saves.saveChosen(context, api, url, true)
            check(message.startsWith("Сохранено в ")) { message }
            check(resolver.openInputStream(downloaded(names.first()).first)?.bufferedReader()?.use { it.readText() } == "replacement")
        } finally {
            resolver.delete(seed, null, null)
            names.forEach { name -> runCatching { resolver.delete(downloaded(name).first, null, null) } }
        }

        for (extension in listOf("webm", "mp4")) {
            withContext(Dispatchers.Main) {
                val firstFrame = CompletableDeferred<Unit>()
                val player = buildChchPlayer(context, api.mediaClient, preferSoftware = true)
                try {
                    val texture = android.graphics.SurfaceTexture(false).apply { setDefaultBufferSize(96, 64) }
                    val surface = android.view.Surface(texture)
                    try {
                        player.setVideoSurface(surface)
                        player.addListener(object : Player.Listener {
                            override fun onRenderedFirstFrame() { firstFrame.complete(Unit) }
                            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                                firstFrame.completeExceptionally(error)
                            }
                        })
                        player.setMediaItem(MediaItem.fromUri(Dvach.origin + "/qa/sample." + extension))
                        player.prepare()
                        player.playWhenReady = true
                        withTimeout(12_000) { firstFrame.await() }
                    } finally {
                        player.clearVideoSurface(surface)
                        surface.release()
                        texture.release()
                    }
                } finally {
                    player.release()
                }
            }
        }

    }
    private suspend fun seedReader() {
        val context = targetContext
        val posts = org.json.JSONArray()
        repeat(180) { index ->
            val number = 80_000 + index
            val comment = if (index == 2) ">>80000 Короткий пост " + number
                else if (index % 2 == 0) "Короткий пост " + number
                else ("Длинный пост " + number + "<br>").repeat(36)
            val post = org.json.JSONObject().put("num", number).put("comment", comment).put("name", "Аноним")
            if (index == 0) post.put("files", org.json.JSONArray().put(
                org.json.JSONObject().put("path", "/qa/src/reader-fixture.jpg").put("thumbnail", "/qa/src/reader-fixture.jpg").put("type", 1),
            ))
            posts.put(post)
        }
        val root = org.json.JSONObject().put("title", "Проверка длинного треда").put(
            "threads", org.json.JSONArray().put(org.json.JSONObject().put("posts", posts)),
        )
        Disk.writeThread(context, "qa", 80_000, root.toString(), emptySet())
        context.getSharedPreferences("chch_own", android.content.Context.MODE_PRIVATE)
            .edit().putStringSet("ids", setOf("80000")).commit()
        val snapshot = Shelf.read(context)
        Shelf.write(context, snapshot.copy(
            openThread = 80_000,
            openThreadBoard = "qa",
            watching = listOf(Watch("qa", 80_000, "Проверка длинного треда", 80_000, System.currentTimeMillis(), 179)),
        ))
    }
}
