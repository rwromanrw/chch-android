package com.rw.chch

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.store by preferencesDataStore("chch")

data class Favorite(
    val board: String,
    val num: Int,
    val title: String,
    val thumb: String,
    val pictures: String,
    val updated: Long,
) {
    val id: String get() = "$board-$num"
    val fileName: String get() = "$board-$num.json"
}

data class Watch(
    val board: String,
    val num: Int,
    val title: String,
    val post: Int,
    val updated: Long,
    val fresh: Int = 0,
) {
    val id: String get() = "$board-$num"
}

data class Snapshot(
    val mode: String,
    val ink: String,
    val iconFollows: Boolean,
    val home: String,
    val openBoard: String,
    val openThread: Int?,
    val favorites: List<Favorite>,
    val watching: List<Watch>,
    val history: List<ThreadVisit>,
    val collapsed: Set<String>,
    val hidden: Set<String>,
    val hiddenThreads: Set<String>,
    val linksInPopup: Boolean,
    val habits: Habits,
    val classic: Boolean = false,
    val classicTheme: String = "black",
    val openThreadBoard: String? = null,
    val boardPage: Int = 0,
    val catalogMode: Boolean = false,
    val archiveOpen: Boolean = false,
    val bookmarks: Set<String> = emptySet(),
)

object Shelf {
    private val mode = stringPreferencesKey("theme_mode")
    private val ink = stringPreferencesKey("ink")
    private val follow = booleanPreferencesKey("icon_follows")
    private val home = stringPreferencesKey("home_board")
    private val openBoard = stringPreferencesKey("open_board")
    private val openThread = intPreferencesKey("open_thread")
    private val openThreadBoard = stringPreferencesKey("open_thread_board")
    private val boardPage = intPreferencesKey("board_page")
    private val catalogMode = booleanPreferencesKey("catalog_mode")
    private val archiveOpen = booleanPreferencesKey("archive_open")
    private val bookmarks = stringSetPreferencesKey("post_bookmarks")
    private val favorites = stringPreferencesKey("favorites")
    private val watching = stringPreferencesKey("watched_threads")
    private val history = stringPreferencesKey("thread_history")
    private val collapsed = stringSetPreferencesKey("collapsed_threads")
    private val hidden = stringSetPreferencesKey("hidden_posts")
    private val hiddenThreads = stringSetPreferencesKey("hidden_threads")
    private val linksInPopup = booleanPreferencesKey("links_in_popup")
    private val classic = booleanPreferencesKey("classic_view")
    private val classicTheme = stringPreferencesKey("classic_theme")
    private val adultDefault = booleanPreferencesKey("adult_boards_default")
    private val habits = stringPreferencesKey("habits")

    suspend fun read(context: Context): Snapshot {
        val prefs = context.store.firstSafe()
        return Snapshot(
            mode = prefs[mode] ?: "system",
            ink = prefs[ink] ?: "ink",
            iconFollows = prefs[follow] ?: true,
            home = prefs[home] ?: "b",
            openBoard = prefs[openBoard] ?: prefs[home] ?: "b",
            openThread = prefs[openThread]?.takeIf { it > 0 },
            openThreadBoard = prefs[openThreadBoard],
            boardPage = (prefs[boardPage] ?: 0).coerceIn(0, BoardPages.last),
            catalogMode = prefs[catalogMode] ?: false,
            archiveOpen = prefs[archiveOpen] ?: false,
            bookmarks = prefs[bookmarks].orEmpty(),
            favorites = decodeFavorites(prefs[favorites].orEmpty()),
            watching = decodeWatching(prefs[watching].orEmpty()),
            history = decodeHistory(prefs[history].orEmpty()),
            collapsed = prefs[collapsed].orEmpty(),
            hidden = prefs[hidden].orEmpty(),
            hiddenThreads = prefs[hiddenThreads].orEmpty(),
            linksInPopup = prefs[linksInPopup] ?: true,
            classic = prefs[classic] ?: true,
            classicTheme = prefs[classicTheme] ?: "black",
            habits = HabitJson.decode(prefs[habits].orEmpty()).let { decoded ->
                if (prefs[adultDefault] == true) decoded else decoded.copy(showAllBoards = true)
            },
        )
    }

    suspend fun write(context: Context, snap: Snapshot) {
        context.store.edit { prefs ->
            prefs[mode] = snap.mode
            prefs[ink] = snap.ink
            prefs[follow] = snap.iconFollows
            prefs[home] = snap.home
            prefs[openBoard] = snap.openBoard
            if (snap.openThread == null) prefs.remove(openThread) else prefs[openThread] = snap.openThread
            if (snap.openThreadBoard == null) prefs.remove(openThreadBoard) else prefs[openThreadBoard] = snap.openThreadBoard
            prefs[boardPage] = snap.boardPage
            prefs[catalogMode] = snap.catalogMode
            prefs[archiveOpen] = snap.archiveOpen
            prefs[bookmarks] = snap.bookmarks
            prefs[favorites] = encodeFavorites(snap.favorites)
            prefs[watching] = encodeWatching(snap.watching)
            prefs[history] = encodeHistory(snap.history)
            prefs[collapsed] = snap.collapsed
            prefs[hidden] = snap.hidden
            prefs[hiddenThreads] = snap.hiddenThreads
            prefs[linksInPopup] = snap.linksInPopup
            prefs[classic] = snap.classic
            prefs[classicTheme] = snap.classicTheme
            prefs[adultDefault] = true
            prefs[habits] = HabitJson.encode(snap.habits)
        }
    }
}

private suspend fun androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>.firstSafe() =
    data.first()

private fun encodeFavorites(items: List<Favorite>): String {
    val array = JSONArray()
    items.forEach {
        array.put(
            JSONObject()
                .put("board", it.board)
                .put("num", it.num)
                .put("title", it.title)
                .put("thumb", it.thumb)
                .put("pictures", it.pictures)
                .put("updated", it.updated),
        )
    }
    return array.toString()
}

private fun decodeFavorites(raw: String): List<Favorite> {
    if (raw.isEmpty()) return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) {
            val item = array.getJSONObject(it)
            Favorite(
                item.optString("board"),
                item.optInt("num"),
                item.optString("title"),
                item.optString("thumb"),
                item.optString("pictures", "thumbs"),
                item.optLong("updated"),
            )
        }
    }.getOrDefault(emptyList())
}

private fun encodeWatching(items: List<Watch>): String {
    val array = JSONArray()
    items.forEach {
        array.put(
            JSONObject()
                .put("board", it.board)
                .put("num", it.num)
                .put("title", it.title)
                .put("post", it.post)
                .put("updated", it.updated)
                .put("fresh", it.fresh),
        )
    }
    return array.toString()
}

private fun decodeWatching(raw: String): List<Watch> {
    if (raw.isEmpty()) return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) {
            val item = array.getJSONObject(it)
            Watch(
                item.optString("board"),
                item.optInt("num"),
                item.optString("title"),
                item.optInt("post"),
                item.optLong("updated"),
                item.optInt("fresh"),
            )
        }
    }.getOrDefault(emptyList())
}

private fun encodeHistory(items: List<ThreadVisit>): String {
    val array = JSONArray()
    items.forEach {
        array.put(
            JSONObject()
                .put("board", it.board)
                .put("num", it.num)
                .put("title", it.title)
                .put("preview", it.preview)
                .put("thumb", it.thumb)
                .put("seen", it.seen)
                .put("post", it.post),
        )
    }
    return array.toString()
}

private fun decodeHistory(raw: String): List<ThreadVisit> {
    if (raw.isEmpty()) return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) {
            val item = array.getJSONObject(it)
            ThreadVisit(
                item.optString("board"),
                item.optInt("num"),
                item.optString("title"),
                item.optString("preview"),
                item.optString("thumb"),
                item.optLong("seen"),
                item.optInt("post"),
            )
        }.take(ThreadHistory.limit)
    }.getOrDefault(emptyList())
}
