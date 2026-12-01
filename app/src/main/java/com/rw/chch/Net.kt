package com.rw.chch

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.util.AtomicFile
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONException
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object Dvach {
    const val origin = "https://2ch.su"
    const val userAgent = "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile"

    private val base = origin.toHttpUrl()

    fun allowed(url: HttpUrl): Boolean =
        url.isHttps && url.host == base.host && url.port == base.port &&
            url.username.isEmpty() && url.password.isEmpty()

    fun url(path: String): String? =
        path.takeIf { it.isNotBlank() }?.let(base::resolve)?.takeIf(::allowed)?.toString()
}

class ChchError(val text: String, val code: Int? = null) : Exception(text)

internal inline fun <T> parseJson(block: () -> T): T = try {
    block()
} catch (_: JSONException) {
    throw ChchError("Сайт прислал непонятный ответ")
}

data class Board(val id: String, val name: String, val category: String, val blurb: String)

data class RemoteFile(
    val path: String,
    val thumbnail: String,
    val name: String,
    val type: String,
    val width: Int,
    val height: Int,
    val bytes: Int,
) {
    val fullUrl: String? get() = Dvach.url(path)
    val thumbUrl: String? get() = Dvach.url(thumbnail)
    val isImage: Boolean get() = type in imageTypes || extension in imageTypes
    val isVideo: Boolean get() = type in videoTypes || extension in videoTypes
    val isAudio: Boolean get() = extension in setOf("ogg", "oga", "opus")
    val extension: String get() = path.substringBefore('?').substringBefore('#').substringAfterLast('.', "").lowercase()
    val badge: String
        get() {
            val kind = when (type) {
                "jpeg", "jpg" -> "JPG"
                "sticker" -> "PNG"
                "" -> extension.uppercase()
                else -> type.uppercase()
            }
            if (bytes <= 0) return kind
            val size = when {
                bytes >= 1024 * 1024 -> String.format(java.util.Locale("ru", "RU"), "%.1f МБ", bytes / 1_048_576.0)
                else -> "${(bytes + 512) / 1024} КБ"
            }
            return if (kind.isEmpty()) size else "$kind · $size"
        }

    companion object {
        private val imageTypes = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "apng")
        private val videoTypes = setOf("webm", "mp4")
    }
}

data class Post(
    val num: Int,
    val comment: String,
    val date: String,
    val name: String,
    val op: Boolean,
    val sage: Boolean,
    val subject: String,
    val files: List<RemoteFile>,
    val stamp: Long = 0,
    val icon: String = "",
)

data class CatalogThread(
    val post: Post,
    val postsCount: Int,
    val filesCount: Int,
    val views: Int,
    val closed: Boolean,
    val sticky: Boolean,
)

data class Catalog(val name: String, val threads: List<CatalogThread>, val pages: List<Int> = emptyList())

data class ThreadPage(
    val board: String,
    val num: Int,
    val title: String,
    val closed: Boolean,
    val posts: List<Post>,
)

data class AfterPosts(val posts: List<Post>, val closed: Boolean, val raw: String)

data class EmojiCaptcha(
    val token: String,
    val image: String,
    val keyboard: List<String>,
    val hash: String,
    val template: String,
    val limit: Int,
)

data class UploadPart(val name: String, val file: File, val mime: String)

object JsonRead {
    fun boards(data: String): List<Board> {
        val array = JSONArray(data)
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.flexString("id")
                if (id.isEmpty()) continue
                add(Board(id, item.flexString("name"), item.flexString("category"), item.flexString("info_outer")))
            }
        }
    }

    fun catalog(data: String): Catalog {
        val root = JSONObject(data)
        val board = root.optJSONObject("board")
        val name = board?.flexString("name").orEmpty().ifEmpty { "Бред" }
        val threads = root.optJSONArray("threads") ?: throw ChchError("Сайт не прислал список тредов")
        val parsed = (0 until threads.length()).mapNotNull { threads.optJSONObject(it)?.let(::catalogThread) }
        return Catalog(name, parsed.filter { it.post.num > 0 }.distinctBy { it.post.num })
    }

    fun boardPage(data: String): Catalog {
        val root = JSONObject(data)
        val board = root.optJSONObject("board")
        val name = board?.flexString("name").orEmpty().ifEmpty { "Бред" }
        val threads = root.optJSONArray("threads") ?: throw ChchError("Сайт не прислал список тредов")
        val parsed = buildList {
            for (index in 0 until threads.length()) {
                val item = threads.optJSONObject(index) ?: continue
                val posts = item.optJSONArray("posts")
                val op = posts?.optJSONObject(0)
                if (op != null) {
                    val card = catalogThread(op)
                    add(
                        card.copy(
                            postsCount = item.flexInt("posts_count").takeIf { it > 0 } ?: card.postsCount,
                            filesCount = item.flexInt("files_count").takeIf { it > 0 } ?: card.filesCount,
                        ),
                    )
                } else {
                    add(catalogThread(item))
                }
            }
        }
        val pages = root.optJSONArray("pages")
        val listed = buildList {
            if (pages != null) {
                for (index in 0 until pages.length()) add(pages.optInt(index))
            }
        }
        return Catalog(name, parsed.filter { it.post.num > 0 }.distinctBy { it.post.num }, listed)
    }

    fun thread(data: String, board: String, num: Int): ThreadPage {
        val root = JSONObject(data)
        val envelopes = root.optJSONArray("threads") ?: JSONArray()
        val first = envelopes.optJSONObject(0)
        val posts = first?.optJSONArray("posts") ?: JSONArray()
        val parsed = List(posts.length()) { post(posts.getJSONObject(it)) }.filter { it.num > 0 }.distinctBy { it.num }
        if (parsed.isEmpty()) throw ChchError("В треде нет постов")
        val title = root.flexString("title").ifEmpty { parsed[0].subject }
        val closed = root.flexInt("is_closed") != 0 || (first?.flexInt("closed") ?: 0) != 0
        return ThreadPage(board, num, title, closed, parsed)
    }

    fun posts(data: String): List<Post> {
        val root = JSONObject(data)
        val array = when {
            root.has("posts") -> root.optJSONArray("posts")
            else -> null
        } ?: return emptyList()
        return List(array.length()) { post(array.getJSONObject(it)) }.filter { it.num > 0 }.distinctBy { it.num }
    }

    private fun catalogThread(item: JSONObject) = CatalogThread(
        post = post(item),
        postsCount = item.flexInt("posts_count"),
        filesCount = item.flexInt("files_count"),
        views = item.flexInt("views"),
        closed = item.flexInt("closed") != 0,
        sticky = item.flexInt("sticky") != 0,
    )

    private fun post(item: JSONObject): Post {
        val files = item.optJSONArray("files")
        val parsed = buildList {
            if (files == null) return@buildList
            for (i in 0 until files.length()) {
                val file = files.optJSONObject(i) ?: continue
                val path = file.flexString("path")
                if (path.isEmpty()) continue
                val shown = file.flexString("displayname").ifEmpty { file.flexString("fullname") }
                val bytes = if (file.has("byteCount")) file.flexInt("byteCount") else file.flexInt("size") * 1024
                add(
                    RemoteFile(
                        path = path,
                        thumbnail = file.flexString("thumbnail"),
                        name = shown,
                        type = mapType(file.opt("type")),
                        width = file.flexInt("width"),
                        height = file.flexInt("height"),
                        bytes = bytes.coerceAtLeast(0),
                    ),
                )
            }
        }
        val rawName = item.flexString("name")
        val email = item.flexString("email").lowercase()
        return Post(
            num = item.flexInt("num"),
            comment = item.flexString("comment"),
            date = item.flexString("date"),
            name = rawName.ifEmpty { "Аноним" },
            op = item.flexInt("op") != 0,
            sage = email == "sage" || rawName.lowercase().contains("sage"),
            subject = item.flexString("subject"),
            files = parsed,
            stamp = item.optLong("timestamp"),
            icon = item.flexString("icon"),
        )
    }

    private fun mapType(value: Any?): String {
        val names = mapOf(1 to "jpg", 2 to "png", 3 to "apng", 4 to "gif", 5 to "bmp", 6 to "webm", 9 to "webp", 10 to "mp4", 100 to "sticker")
        return when (value) {
            is Number -> names[value.toInt()].orEmpty()
            is String -> names[value.toIntOrNull()] ?: value.lowercase()
            else -> ""
        }
    }
}

private fun JSONObject.flexString(key: String): String {
    if (!has(key) || isNull(key)) return ""
    val value = get(key)
    return when (value) {
        is String -> value
        is Number -> if (value.toDouble() % 1.0 == 0.0) value.toLong().toString() else value.toString()
        else -> value.toString()
    }
}

private fun JSONObject.flexInt(key: String): Int {
    if (!has(key) || isNull(key)) return 0
    return when (val value = get(key)) {
        is Number -> value.toInt()
        is String -> value.toIntOrNull() ?: 0
        is Boolean -> if (value) 1 else 0
        else -> 0
    }
}

class MemoryCookies(private val file: File) : CookieJar {
    private val jar = LinkedHashMap<String, MutableList<Cookie>>()

    init {
        if (file.exists()) {
            runCatching {
                val root = JSONArray(file.readText())
                for (i in 0 until root.length()) {
                    val item = root.getJSONObject(i)
                    val cookie = Cookie.Builder()
                        .name(item.getString("name"))
                        .value(item.getString("value"))
                        .domain(item.getString("domain"))
                        .path(item.optString("path", "/"))
                        .build()
                    jar.getOrPut(cookie.domain) { mutableListOf() }.add(cookie)
                }
            }
        }
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val list = jar.getOrPut(url.host) { mutableListOf() }
        for (cookie in cookies) {
            list.removeAll { it.name == cookie.name }
            list.add(cookie)
        }
        persist()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> = jar[url.host].orEmpty().filter { it.matches(url) }

    private fun persist() {
        val array = JSONArray()
        jar.values.flatten().forEach { cookie ->
            array.put(
                JSONObject()
                    .put("name", cookie.name)
                    .put("value", cookie.value)
                    .put("domain", cookie.domain)
                    .put("path", cookie.path),
            )
        }
        file.parentFile?.mkdirs()
        file.writeText(array.toString())
    }
}

class DvachApi internal constructor(context: Context, transport: okhttp3.Interceptor?) {
    constructor(context: Context) : this(context, null)

    private val cookies = MemoryCookies(File(context.filesDir, "cookies.json"))
    val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookies)
        .callTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .retryOnConnectionFailure(false)
        .addInterceptor { chain ->
            var request = chain.request().newBuilder().header("User-Agent", Dvach.userAgent).build()
            repeat(6) {
                if (!Dvach.allowed(request.url)) throw IOException("Адрес вне 2ch.su")
                val response = chain.proceed(request)
                if (!response.isRedirect || request.method != "GET") return@addInterceptor response
                val next = response.header("Location")?.let(request.url::resolve)
                response.close()
                if (next == null || !Dvach.allowed(next)) throw IOException("Перенаправление вне 2ch.su")
                request = request.newBuilder().url(next).build()
            }
            throw IOException("Слишком много перенаправлений")
        }
        .apply { transport?.let(::addInterceptor) }
        .build()

    val mediaClient = client.newBuilder().callTimeout(0, TimeUnit.MILLISECONDS).build()

    fun boards() = parseJson { JsonRead.boards(get("/api/mobile/v2/boards")) }

    fun catalog(board: String, sort: Int = 0): Catalog = parseJson {
        requireBoard(board)
        JsonRead.catalog(get(catalogPath(board, sort)))
    }

    fun newer(board: String, thread: Int, after: Int): List<Post> = after(board, thread, after).posts

    fun after(board: String, thread: Int, after: Int): AfterPosts = parseJson {
        requireBoard(board)
        val raw = get("/api/mobile/v2/after/$board/$thread/$after")
        val root = JSONObject(raw)
        var closed = root.flexInt("is_closed") != 0
        val array = root.optJSONArray("posts")
        if (array != null) {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                if (item.flexInt("closed") != 0) closed = true
            }
        }
        if (array == null && !closed) throw ChchError("Сайт не прислал новые посты")
        AfterPosts(JsonRead.posts(raw).filter { it.num > after }.sortedBy { it.num }, closed, raw)
    }

    fun page(board: String, page: Int): Catalog = parseJson {
        requireBoard(board)
        JsonRead.boardPage(get(BoardPages.path(board, page)))
    }

    fun thread(board: String, num: Int): ThreadPage = parseJson { JsonRead.thread(threadRaw(board, num), board, num) }

    fun threadRaw(board: String, num: Int): String {
        requireBoard(board)
        return get("/$board/res/$num.json")
    }

    fun emojiCaptcha(board: String, thread: Int): EmojiCaptcha = parseJson {
        requireBoard(board)
        val started = JSONObject(get("/api/captcha/emoji/id?board=$board&thread=$thread"))
        val id = started.flexStringPublic("id")
        if (id.isEmpty()) throw ChchError("Капча не выдала ключ")
        val challenge = started.optJSONObject("challenge")
        val shown = JSONObject(get("/api/captcha/emoji/show?id=${java.net.URLEncoder.encode(id, "UTF-8")}"))
        val keyboard = shown.optJSONArray("keyboard")
        val hash = challenge?.flexStringPublic("hash").orEmpty().ifEmpty { started.flexStringPublic("hash") }
        val template = challenge?.flexStringPublic("template").orEmpty().ifEmpty { started.flexStringPublic("template") }
        val limit = (challenge?.flexIntPublic("limit") ?: 0).takeIf { it > 0 } ?: started.flexIntPublic("limit")
        if (hash.isEmpty() || template.isEmpty()) throw ChchError("Капча не выдала задачу")
        EmojiCaptcha(
            token = id,
            image = shown.flexStringPublic("image"),
            keyboard = if (keyboard == null) emptyList() else List(keyboard.length()) { keyboard.optString(it) },
            hash = hash,
            template = template,
            limit = limit,
        )
    }

    fun clickEmoji(token: String, index: Int): Pair<String?, EmojiCaptcha?> = parseJson {
        val body = JSONObject().put("captchaTokenID", token).put("emojiNumber", index).toString()
        val data = post("/api/captcha/emoji/click", body.toRequestBody("application/json".toMediaType()))
        val shown = JSONObject(data)
        val success = shown.flexStringPublic("success")
        if (success.isNotEmpty()) return@parseJson success to null
        val image = shown.flexStringPublic("image")
        if (image.isNotEmpty()) {
            val keyboard = shown.optJSONArray("keyboard")
            return@parseJson null to EmojiCaptcha(
                token,
                image,
                if (keyboard == null) emptyList() else List(keyboard.length()) { keyboard.optString(it) },
                "",
                "",
                0,
            )
        }
        throw ChchError("Капча не приняла ответ")
    }

    fun login(passcode: String) {
        val body = FormBody.Builder().add("passcode", passcode).build()
        check(post("/user/passlogin?json=1", body), "Пасскод не подошел")
    }

    fun createPost(board: String, thread: Int, comment: String, sage: Boolean, captcha: EmojiCaptcha, solved: String?, files: List<UploadPart>, name: String = "") {
        // Не запрашиваем новую капчу здесь: иначе emoji_captcha_id от старой сессии станет недействителен.
        if (captcha.hash.isEmpty() || captcha.template.isEmpty()) {
            throw ChchError("Капча без задачи. Пройди капчу снова")
        }
        if (solved.isNullOrBlank()) {
            throw ChchError("Сначала капча")
        }
        val nonce = CaptchaWork.answer(captcha.hash, captcha.template, captcha.limit)
            ?: throw ChchError("Капча не посчиталась")
        val form = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("task", "post")
            .addFormDataPart("captcha_type", "emoji_captcha")
            .addFormDataPart("board", board)
            .addFormDataPart("thread", thread.toString())
            .addFormDataPart("comment", comment)
            .addFormDataPart("2ch_challenge", nonce)
            .addFormDataPart("emoji_captcha_id", solved)
        if (name.isNotBlank()) form.addFormDataPart("name", name)
        if (sage) form.addFormDataPart("email", "sage")
        for (file in files) {
            form.addFormDataPart("file[]", file.name, file.file.asRequestBody(file.mime.toMediaType()))
        }
        check(post("/user/posting", form.build()), "Пост не отправился")
    }

    private fun get(path: String) = send(Request.Builder().url(Dvach.origin + path).build())

    private fun post(path: String, body: okhttp3.RequestBody) =
        send(Request.Builder().url(Dvach.origin + path).post(body).build())

    private fun send(request: Request): String = try {
        client.newCall(request).execute().use { response ->
            val text = response.body.string()
            if (!response.isSuccessful) {
                val fallback = when {
                    response.code == 404 -> "На сайте такой страницы уже нет"
                    response.code >= 500 -> "Сайт сейчас не отвечает"
                    else -> "Сайт ответил ошибкой " + response.code
                }
                throw ChchError(serverMessage(text) ?: fallback, response.code)
            }
            if (text.isBlank()) throw ChchError("Сайт прислал пустой ответ")
            text
        }
    } catch (error: IOException) {
        throw ChchError(networkMessage(error))
    }

    private fun check(text: String, fallback: String) {
        val root = try {
            JSONObject(text)
        } catch (_: Exception) {
            throw ChchError("Сайт прислал непонятный ответ")
        }
        if (root.optInt("result", 0) != 1) {
            val message = root.optJSONObject("error")?.optString("message").orEmpty()
            throw ChchError(message.ifEmpty { fallback })
        }
    }

    private fun serverMessage(text: String): String? = runCatching {
        val root = JSONObject(text)
        if (root.optInt("result", 1) == 1) return null
        root.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun networkMessage(error: IOException) = when (error) {
        is SocketTimeoutException -> "Сайт не ответил вовремя"
        is UnknownHostException -> "Сайт не открылся"
        else -> "Нет связи с 2ch.su"
    }

    private fun requireBoard(board: String) {
        if (board.isEmpty() || board.any { !it.isLetterOrDigit() }) throw ChchError("Непонятная доска")
    }
}

private fun JSONObject.flexStringPublic(key: String): String {
    if (!has(key) || isNull(key)) return ""
    return when (val value = get(key)) {
        is String -> value
        is Number -> value.toString()
        else -> ""
    }
}

private fun JSONObject.flexIntPublic(key: String): Int {
    if (!has(key) || isNull(key)) return 0
    return when (val value = get(key)) {
        is Number -> value.toInt()
        is String -> value.toIntOrNull() ?: 0
        else -> 0
    }
}

object Disk {
    private const val keep = 30

    fun threadFile(context: Context, board: String, num: Int) =
        File(File(context.filesDir, "threads"), "$board-$num.json")

    @Synchronized
    fun writeThread(context: Context, board: String, num: Int, raw: String, favoriteNames: Set<String>) {
        val target = threadFile(context, board, num)
        val folder = requireNotNull(target.parentFile)
        folder.mkdirs()
        writeAtomic(target, raw)
        val files = folder.listFiles()?.filter { it.extension == "json" }?.sortedBy { it.lastModified() }.orEmpty()
        files.filter { it.name !in favoriteNames && it != target }.dropLast(keep).forEach { it.delete() }
    }

    @Synchronized
    fun readRaw(context: Context, board: String, num: Int): String? = try {
        AtomicFile(threadFile(context, board, num)).readFully().decodeToString()
    } catch (_: java.io.FileNotFoundException) {
        null
    }

    fun readThread(context: Context, board: String, num: Int): ThreadPage? =
        runCatching { readRaw(context, board, num)?.let { JsonRead.thread(it, board, num) } }.getOrNull()

    @Synchronized
    fun writeDelta(context: Context, board: String, num: Int, delta: AfterPosts) {
        val raw = readRaw(context, board, num) ?: throw IOException("Нет кеша треда")
        val merged = parseJson { mergeThreadJson(raw, delta) }
        writeAtomic(threadFile(context, board, num), merged)
    }

    private fun writeAtomic(target: File, text: String) {
        val file = AtomicFile(target)
        val stream = file.startWrite()
        try {
            stream.write(text.encodeToByteArray())
            file.finishWrite(stream)
        } catch (error: IOException) {
            file.failWrite(stream)
            throw error
        }
    }
}

internal fun mergeThreadJson(raw: String, delta: AfterPosts): String {
    val root = JSONObject(raw)
    val posts = root.getJSONArray("threads").getJSONObject(0).getJSONArray("posts")
    val known = (0 until posts.length()).mapTo(mutableSetOf()) { posts.getJSONObject(it).flexInt("num") }
    val appended = JSONObject(delta.raw).optJSONArray("posts")
    if (appended != null) {
        val allowed = delta.posts.mapTo(mutableSetOf()) { it.num }
        (0 until appended.length()).mapNotNull(appended::optJSONObject)
            .sortedBy { it.flexInt("num") }
            .forEach { item ->
                val number = item.flexInt("num")
                if (number in allowed && known.add(number)) posts.put(item)
            }
    }
    if (delta.closed) root.put("is_closed", 1)
    return root.toString()
}

object Secrets {
    private fun prefs(context: Context): SharedPreferences {
        val master = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            context,
            "chch.secrets",
            master,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun passcode(context: Context) = runCatching { prefs(context).getString("passcode", "").orEmpty() }.getOrDefault("")

    fun save(context: Context, value: String) {
        prefs(context).edit().putString("passcode", value).apply()
    }
}

object Icons {
    private val names = listOf("IconInk", "IconTeal", "IconPlum")

    fun apply(context: Context, ink: String) {
        val target = when (ink) {
            "teal" -> "IconTeal"
            "plum" -> "IconPlum"
            else -> "IconInk"
        }
        val manager = context.packageManager
        for (name in names) {
            val state = if (name == target) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            manager.setComponentEnabledSetting(
                ComponentName(context, "com.rw.chch.$name"),
                state,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}

fun groupBoards(boards: List<Board>): List<Pair<String, List<Board>>> {
    val order = LinkedHashMap<String, MutableList<Board>>()
    for (board in boards) {
        val name = board.category.ifEmpty { "Другие" }
        order.getOrPut(name) { mutableListOf() }.add(board)
    }
    return order.map { it.key to it.value }
}
