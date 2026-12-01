package com.rw.chch

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class OpenTab(val board: String, val page: Int, val thread: Int, val title: String) {
    val id: String get() = if (thread > 0) "$board/$thread" else "$board/p$page"
}

data class Draft(val text: String, val sage: Boolean)

data class Habits(
    val posterName: String = "",
    val showNames: Boolean = true,
    val showDates: Boolean = false,
    val localTime: Boolean = true,
    val showIcons: Boolean = true,
    val textStep: Int = defaultTextStep,
    val cutPosts: Int = 400,
    val loadThumbs: Boolean = true,
    val multiThumbs: Boolean = false,
    val swipeRefresh: Boolean = true,
    val catalogSort: Int = 0,
    val showAllBoards: Boolean = true,
    val autoRefresh: Boolean = false,
    val autoRefreshSeconds: Int = 60,
    val incremental: Boolean = true,
    val muteVideo: Boolean = true,
    val externalVideo: Boolean = false,
    val legacyViewer: Boolean = false,
    val extraBoards: List<String> = emptyList(),
    val tabs: List<OpenTab> = emptyList(),
    val drafts: Map<String, Draft> = emptyMap(),
) {
    val textSp: Int get() = sizes[textStep.coerceIn(0, sizes.lastIndex)]

    fun tabbed(tab: OpenTab): Habits {
        val next = listOf(tab) + tabs.filterNot { it.id == tab.id }
        return copy(tabs = next.take(40))
    }

    fun draftKey(board: String, num: Int) = "$board/$num"

    companion object {
        const val defaultTextStep = 3
        val sizes = listOf(13, 14, 15, 16, 18, 20, 24)
        val sortNames = listOf("По бампу", "По созданию")
    }
}

object HabitJson {
    fun encode(habits: Habits): String {
        val tabs = JSONArray()
        habits.tabs.forEach {
            tabs.put(JSONObject().put("board", it.board).put("page", it.page).put("thread", it.thread).put("title", it.title))
        }
        val drafts = JSONObject()
        habits.drafts.forEach { (key, draft) ->
            drafts.put(key, JSONObject().put("text", draft.text).put("sage", draft.sage))
        }
        return JSONObject()
            .put("posterName", habits.posterName)
            .put("showNames", habits.showNames)
            .put("showDates", habits.showDates)
            .put("localTime", habits.localTime)
            .put("showIcons", habits.showIcons)
            .put("textStep", habits.textStep)
            .put("cutPosts", habits.cutPosts)
            .put("loadThumbs", habits.loadThumbs)
            .put("multiThumbs", habits.multiThumbs)
            .put("swipeRefresh", habits.swipeRefresh)
            .put("catalogSort", habits.catalogSort)
            .put("showAllBoards", habits.showAllBoards)
            .put("autoRefresh", habits.autoRefresh)
            .put("autoRefreshSeconds", habits.autoRefreshSeconds)
            .put("incremental", habits.incremental)
            .put("muteVideo", habits.muteVideo)
            .put("externalVideo", habits.externalVideo)
            .put("legacyViewer", habits.legacyViewer)
            .put("extraBoards", JSONArray(habits.extraBoards))
            .put("tabs", tabs)
            .put("drafts", drafts)
            .toString()
    }

    fun decode(raw: String): Habits {
        if (raw.isEmpty()) return Habits()
        return runCatching {
            val item = JSONObject(raw)
            val tabs = item.optJSONArray("tabs")
            val drafts = item.optJSONObject("drafts")
            Habits(
                posterName = item.optString("posterName"),
                showNames = item.optBoolean("showNames", true),
                showDates = item.optBoolean("showDates", false),
                localTime = item.optBoolean("localTime", true),
                showIcons = item.optBoolean("showIcons", true),
                textStep = item.optInt("textStep", Habits.defaultTextStep),
                cutPosts = item.optInt("cutPosts", 400),
                loadThumbs = item.optBoolean("loadThumbs", true),
                multiThumbs = item.optBoolean("multiThumbs", false),
                swipeRefresh = item.optBoolean("swipeRefresh", true),
                catalogSort = item.optInt("catalogSort").coerceIn(0, 1),
                showAllBoards = item.optBoolean("showAllBoards", true),
                autoRefresh = item.optBoolean("autoRefresh", false),
                autoRefreshSeconds = item.optInt("autoRefreshSeconds", 60).coerceIn(15, 600),
                incremental = item.optBoolean("incremental", true),
                muteVideo = item.optBoolean("muteVideo", true),
                externalVideo = item.optBoolean("externalVideo", false),
                legacyViewer = item.optBoolean("legacyViewer", false),
                extraBoards = jsonStrings(item.optJSONArray("extraBoards")),
                tabs = if (tabs == null) emptyList() else List(tabs.length()) {
                    val tab = tabs.getJSONObject(it)
                    OpenTab(tab.optString("board"), tab.optInt("page"), tab.optInt("thread"), tab.optString("title"))
                },
                drafts = if (drafts == null) emptyMap() else drafts.keys().asSequence().associateWith { key ->
                    val draft = drafts.getJSONObject(key)
                    Draft(draft.optString("text"), draft.optBoolean("sage"))
                },
            )
        }.getOrDefault(Habits())
    }

    private fun jsonStrings(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return List(array.length()) { array.optString(it) }.filter { it.isNotBlank() }
    }
}

fun catalogPath(board: String, sort: Int) = if (sort == 0) "/$board/catalog.json" else "/$board/catalog_num.json"

fun pageAddress(board: String, page: Int, catalog: Boolean, sort: Int): String {
    val path = when {
        catalog && sort == 1 -> "$board/catalog_num.html"
        catalog -> "$board/catalog.html"
        page <= 0 -> "$board/index.html"
        else -> "$board/$page.html"
    }
    return "https://2ch.su/$path"
}

fun threadAddress(board: String, num: Int) = "https://2ch.su/$board/res/$num.html"

private val clockFormat = ThreadLocal.withInitial { SimpleDateFormat("dd.MM.yy HH:mm", Locale.US) }

fun clock(stamp: Long, fallback: String, local: Boolean): String {
    if (!local || stamp <= 0L) return fallback
    val millis = if (stamp > 10_000_000_000L) stamp else stamp * 1000
    val format = clockFormat.get() ?: return fallback
    format.timeZone = TimeZone.getDefault()
    return format.format(Date(millis))
}

fun visibleBoards(boards: List<Board>, habits: Habits): List<Board> {
    val extra = habits.extraBoards
        .filter { id -> boards.none { it.id.equals(id, true) } }
        .map { Board(it, "Своя доска", "Свои", "") }
    val all = boards + extra
    if (habits.showAllBoards) return all
    return all.filter { board ->
        val category = board.category.lowercase()
        "взросл" !in category && "adult" !in category
    }
}
