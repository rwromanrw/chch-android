package com.rw.chch

import java.security.MessageDigest

object BoardPages {
    const val last = 19

    fun path(board: String, page: Int): String {
        val number = page.coerceIn(0, last)
        return if (number == 0) "/$board/index.json" else "/$board/$number.json"
    }
}

fun quoteBlock(number: Int, plain: String): String {
    val body = plain.lineSequence().joinToString("\n") { line ->
        val trimmed = line.trimEnd()
        when {
            trimmed.isEmpty() -> ">"
            trimmed.startsWith(">") -> trimmed
            else -> "> $trimmed"
        }
    }
    return if (body.isBlank()) ">>$number\n" else ">>$number\n$body\n"
}

object PostWindow {
    const val page = 24
    const val limit = 48

    fun grow(start: Int, shown: Int, count: Int): Pair<Int, Int> {
        if (count <= 0) return 0 to 0
        val lower = start.coerceIn(0, count)
        val upper = shown.coerceIn(lower, count)
        if (upper >= count) return lower to upper
        return lower to minOf(count, upper + page)
    }

    fun slideForward(start: Int, shown: Int): Int? {
        if (shown - start <= limit) return null
        val next = start + page
        if (next >= shown) return null
        return next
    }
}

data class ThreadVisit(
    val board: String,
    val num: Int,
    val title: String,
    val preview: String,
    val thumb: String,
    val seen: Long,
    val post: Int,
) {
    val id: String get() = "${board.lowercase()}-$num"
}

object ThreadHistory {
    const val limit = 500

    fun record(items: List<ThreadVisit>, visit: ThreadVisit): List<ThreadVisit> {
        val next = items.toMutableList()
        val index = next.indexOfFirst { it.id == visit.id }
        if (index >= 0) {
            val old = next.removeAt(index)
            next.add(
                0,
                old.copy(
                    title = visit.title.ifEmpty { old.title },
                    preview = visit.preview.ifEmpty { old.preview },
                    thumb = visit.thumb.ifEmpty { old.thumb },
                    seen = visit.seen,
                ),
            )
        } else {
            next.add(0, visit)
        }
        return if (next.size > limit) next.take(limit) else next
    }

    fun place(items: List<ThreadVisit>, board: String, num: Int, post: Int, seen: Long): List<ThreadVisit> {
        val id = "${board.lowercase()}-$num"
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return items
        val item = items[index].copy(post = post, seen = seen)
        val next = items.toMutableList()
        next.removeAt(index)
        next.add(0, item)
        return next
    }

    fun filter(items: List<ThreadVisit>, query: String): List<ThreadVisit> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return items
        return items.filter {
            it.title.lowercase().contains(needle) ||
                it.preview.lowercase().contains(needle) ||
                it.board.lowercase().contains(needle) ||
                it.num.toString().contains(needle)
        }
    }

    fun remove(items: List<ThreadVisit>, id: String) = items.filter { it.id != id }
}

object CaptchaWork {
    fun answer(hash: String, template: String, limit: Int): String? {
        if (!template.contains("%d") || limit < 0 || limit > 200_000) return null
        val want = hash.lowercase()
        val digest = MessageDigest.getInstance("SHA-512")
        for (nonce in 0..limit) {
            val trial = template.replace("%d", nonce.toString())
            val bytes = digest.digest(trial.toByteArray(Charsets.UTF_8))
            digest.reset()
            if (hex(bytes) == want) return nonce.toString()
        }
        return null
    }

    private fun hex(bytes: ByteArray) = buildString(bytes.size * 2) {
        for (b in bytes) append("%02x".format(b))
    }
}

internal fun advanceReadIndex(posts: List<Post>, anchor: Int, visible: Set<Int>): Int {
    val start = posts.indexOfLast { it.num <= anchor }
    if (start < 0) return -1
    var index = start
    while (index + 1 < posts.size && posts[index + 1].num in visible) index++
    return index
}

sealed interface Piece {
    data class Text(val value: String, val quote: Boolean, val bold: Boolean, val italic: Boolean) : Piece
    data class Reply(val number: Int, val label: String) : Piece
    data class External(val url: String, val label: String) : Piece
    data class Spoiler(val id: Int, val value: String) : Piece
}

object HtmlText {
    fun excerpt(html: String, limit: Int = 160): String {
        val hidden = spoilerBlock.replace(html, " ")
        val text = plain(hidden).replace(whitespace, " ").trim()
        if (text.length <= limit) return text
        return text.take(limit).trimEnd() + "…"
    }

    fun plain(html: String): String = pieces(html).joinToString("") {
        when (it) {
            is Piece.Text -> it.value
            is Piece.Reply -> it.label
            is Piece.External -> it.label
            is Piece.Spoiler -> ""
        }
    }

    fun pieces(html: String, paragraphSeparator: Char = '\n'): List<Piece> {
        val out = ArrayList<Piece>()
        val buffer = StringBuilder()
        var quote = 0
        var bold = 0
        var italic = 0
        var spoilers = 0
        var index = 0

        fun flush() {
            val value = decode(buffer.toString())
            buffer.setLength(0)
            if (value.isEmpty()) return
            out.add(Piece.Text(value, quote > 0, bold > 0, italic > 0))
        }

        while (index < html.length) {
            if (html[index] == '<') {
                val close = html.indexOf('>', index)
                if (close < 0) break
                val tag = html.substring(index + 1, close)
                val after = close + 1
                val token = tagToken(tag)
                val closing = tag.trimStart().startsWith("/")
                when {
                    token == "br" -> buffer.append('\n')
                    closing && token == "p" -> buffer.append(paragraphSeparator)
                    !closing && token == "span" && (classHas(tag, "spoiler") || classHas(tag, "s")) -> {
                        flush()
                        val (inner, next) = balanced(html, after, "span")
                        out.add(Piece.Spoiler(spoilers, plain(inner)))
                        spoilers += 1
                        index = next
                        continue
                    }
                    !closing && token == "span" && classHas(tag, "unkfunc") -> {
                        flush()
                        quote += 1
                    }
                    closing && token == "span" -> {
                        flush()
                        if (quote > 0) quote -= 1
                    }
                    !closing && (token == "b" || token == "strong") -> {
                        flush()
                        bold += 1
                    }
                    closing && (token == "b" || token == "strong") -> {
                        flush()
                        if (bold > 0) bold -= 1
                    }
                    !closing && (token == "i" || token == "em") -> {
                        flush()
                        italic += 1
                    }
                    closing && (token == "i" || token == "em") -> {
                        flush()
                        if (italic > 0) italic -= 1
                    }
                    !closing && token == "a" -> {
                        flush()
                        val (inner, next) = balanced(html, after, "a")
                        appendLink(tag, inner, out)
                        index = next
                        continue
                    }
                }
                index = after
            } else {
                buffer.append(html[index])
                index += 1
            }
        }
        flush()
        while (out.firstOrNull().let { it is Piece.Text && it.value.isBlank() }) out.removeAt(0)
        while (out.lastOrNull().let { it is Piece.Text && it.value.isBlank() }) out.removeAt(out.lastIndex)
        return out
    }

    private fun appendLink(tag: String, inner: String, out: MutableList<Piece>) {
        val label = plain(inner).trim()
        val dataNum = attr(tag, "data-num").toIntOrNull()
        val fromLabel = replyInText.find(label)?.groupValues?.get(1)?.toIntOrNull()
        val number = dataNum ?: fromLabel
        if (number != null) {
            out.add(Piece.Reply(number, if (label.isEmpty()) ">>$number" else label))
            return
        }
        val href = attr(tag, "href")
        if (href.isEmpty()) {
            if (label.isNotEmpty()) out.add(Piece.Text(label, false, false, false))
            return
        }
        val url = if (href.startsWith("http")) href else Dvach.origin + (if (href.startsWith("/")) href else "/$href")
        out.add(Piece.External(url, label.ifEmpty { url }))
    }

    private fun balanced(html: String, from: Int, tag: String): Pair<String, Int> {
        var depth = 1
        var index = from
        val open = "<$tag"
        val shut = "</$tag"
        while (index < html.length && depth > 0) {
            val nextOpen = findIgnoreCase(html, open, index)
            val nextShut = findIgnoreCase(html, shut, index)
            if (nextShut < 0) return html.substring(from) to html.length
            if (nextOpen in 0 until nextShut) {
                depth += 1
                val end = html.indexOf('>', nextOpen)
                index = if (end < 0) html.length else end + 1
            } else {
                depth -= 1
                val end = html.indexOf('>', nextShut)
                if (depth == 0) {
                    return html.substring(from, nextShut) to (if (end < 0) html.length else end + 1)
                }
                index = if (end < 0) html.length else end + 1
            }
        }
        return html.substring(from) to html.length
    }

    private fun findIgnoreCase(text: String, needle: String, from: Int): Int {
        if (needle.isEmpty()) return -1
        val last = text.length - needle.length
        var index = from.coerceAtLeast(0)
        while (index <= last) {
            if (text.regionMatches(index, needle, 0, needle.length, ignoreCase = true)) return index
            index += 1
        }
        return -1
    }

    private fun tagToken(tag: String): String {
        val body = tag.trim().removePrefix("/").trim()
        val end = body.indexOfFirst { it.isWhitespace() || it == '/' }
        val token = if (end < 0) body else body.substring(0, end)
        return token.lowercase()
    }

    private fun classHas(tag: String, name: String): Boolean {
        val value = attr(tag, "class")
        if (value.isEmpty()) return false
        return value.split(' ', '\n', '\t', '\r').any { it.equals(name, ignoreCase = true) }
    }

    private fun attr(tag: String, name: String): String {
        var match = attribute.find(tag)
        while (match != null) {
            if (match.groupValues[1].equals(name, ignoreCase = true)) {
                val double = match.groupValues[2]
                return if (double.isNotEmpty()) double else match.groupValues[3]
            }
            match = match.next()
        }
        return ""
    }

    private fun decode(raw: String): String {
        if (!raw.contains('&')) return raw
        val out = StringBuilder()
        var index = 0
        while (index < raw.length) {
            if (raw[index] != '&') {
                out.append(raw[index])
                index += 1
                continue
            }
            val semi = raw.indexOf(';', index)
            if (semi < 0 || semi - index > 12) {
                out.append(raw[index])
                index += 1
                continue
            }
            val body = raw.substring(index + 1, semi)
            val ch: Char? = when (body) {
                "amp" -> '&'
                "lt" -> '<'
                "gt" -> '>'
                "quot" -> '"'
                "apos" -> '\''
                "nbsp" -> ' '
                else -> when {
                    body.startsWith("#x", ignoreCase = true) -> body.drop(2).toIntOrNull(16)?.toChar()
                    body.startsWith("#") -> body.drop(1).toIntOrNull()?.toChar()
                    else -> null
                }
            }
            if (ch == null) {
                out.append(raw[index])
                index += 1
            } else {
                out.append(ch)
                index = semi + 1
            }
        }
        return out.toString()
    }

    private val spoilerBlock = Regex(
        """<span\b[^>]*class="[^"]*\b(?:spoiler|s)\b[^"]*"[^>]*>[\s\S]*?</span>""",
        RegexOption.IGNORE_CASE,
    )
    private val whitespace = Regex("\\s+")
    private val replyInText = Regex(">>(\\d+)")
    private val attribute = Regex("""([A-Za-z0-9_:.-]+)\s*=\s*(?:"([^"]*)"|'([^']*)')""")
}

fun incomingReplies(posts: List<Post>): Map<Int, List<Int>> {
    val known = posts.map { it.num }.toSet()
    val map = linkedMapOf<Int, MutableList<Int>>()
    val pattern = Regex(">>(\\d+)|(?:&gt;){2}(\\d+)|data-num=\"(\\d+)\"")
    for (post in posts) {
        val seen = linkedSetOf<Int>()
        for (match in pattern.findAll(post.comment)) {
            val raw = match.groupValues.drop(1).firstOrNull { it.isNotEmpty() } ?: continue
            val target = raw.toIntOrNull() ?: continue
            if (target == post.num || target !in known || !seen.add(target)) continue
            val list = map.getOrPut(target) { mutableListOf() }
            if (post.num !in list) list.add(post.num)
        }
    }
    return map
}

internal fun closestPostIndex(posts: List<Post>, number: Int): Int =
    posts.indices.minByOrNull { kotlin.math.abs(posts[it].num.toLong() - number) } ?: 0
