package com.rw.chch

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class Tab { Boards, Favorites, Watching, History, Settings, Search, Archive }

data class ThreadTarget(val board: String, val num: Int)
private data class BoardTarget(val board: String, val page: Int, val catalog: Boolean, val sort: Int)
private val replyReferencePattern = Regex(">>(\\d+)|(?:&gt;){2}(\\d+)")

class ChchModel(app: Application) : AndroidViewModel(app) {
    private val api = (app as ChchApp).api
    private val gate = Mutex()
    private var placeJob: Job? = null
    private var boardToken = 0
    private var threadToken = 0
    private var threadJob: Job? = null
    private var boardJob: Job? = null
    private var catalogTarget: BoardTarget? = null
    private var visiblePost: Int? = null
    private var archiveRevision = 0

    var ready by mutableStateOf(false)
    var wideLayout by mutableStateOf(false)
    var tab by mutableStateOf(Tab.Boards)
    var showBoardList by mutableStateOf(false)
    var mode by mutableStateOf(ThemeMode.System)
    var ink by mutableStateOf(Ink.Ink)
    var classic by mutableStateOf(false)
    var classicTheme by mutableStateOf(Classic.Black)
    var iconFollows by mutableStateOf(true)
    var home by mutableStateOf("b")
    var boardId by mutableStateOf("b")
    var page by mutableIntStateOf(0)
    var catalogMode by mutableStateOf(false)
    var boards by mutableStateOf<List<Board>>(emptyList())
    var catalog by mutableStateOf<Catalog?>(null)
    var thread by mutableStateOf<ThreadPage?>(null)
    var threadTarget by mutableStateOf<ThreadTarget?>(null)
        private set
    private var threadLoading by mutableStateOf(false)
    private var boardLoading by mutableStateOf(false)
    private var boardsLoading by mutableStateOf(false)
    val loading: Boolean
        get() = when {
            threadTarget != null -> threadLoading
            showBoardList -> boardsLoading
            else -> boardLoading
        }
    var threadError by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
    var favorites by mutableStateOf<List<Favorite>>(emptyList())
    var watching by mutableStateOf<List<Watch>>(emptyList())
    var history by mutableStateOf<List<ThreadVisit>>(emptyList())
    var archives by mutableStateOf<List<Archive.Entry>>(emptyList())
    var bookmarks by mutableStateOf<Set<String>>(emptySet())
    var archiveMode by mutableStateOf(false)
        private set
    var archiveBusy by mutableStateOf(false)
        private set
    var archiveProgress by mutableStateOf("")
        private set
    var collapsed by mutableStateOf<Set<String>>(emptySet())
    var hidden by mutableStateOf<Set<String>>(emptySet())
    var hiddenThreads by mutableStateOf<Set<String>>(emptySet())
    var linksInPopup by mutableStateOf(true)
    var habits by mutableStateOf(Habits())
    var boardMenu by mutableStateOf(false)
    var navMenu by mutableStateOf(false)
    var showTabs by mutableStateOf(false)
    var threadQuery by mutableStateOf("")
    var addingBoard by mutableStateOf(false)
    var boardIndex by mutableIntStateOf(0)
    var boardOffset by mutableIntStateOf(0)
    var restoreBoard by mutableStateOf(false)
    var peek by mutableStateOf<Post?>(null)
    var peekStack by mutableStateOf(listOf<Post>())
    var status by mutableStateOf<String?>(null)
    var sent by mutableStateOf(false)
    var statusBottom by mutableStateOf(false)
    var freshIds by mutableStateOf(setOf<Int>())
    var ownIds by mutableStateOf(readOwn())
    var aimedIds by mutableStateOf(readAimed())
    var pendingScroll by mutableStateOf<Int?>(null)
    var draft by mutableStateOf("")
    var sage by mutableStateOf(false)
    var replyOpen by mutableStateOf(false)
    var sending by mutableStateOf(false)
    private var captchaProgress by mutableStateOf<CaptchaProgress?>(null)
    val captcha: EmojiCaptcha? get() = captchaProgress?.puzzle
    val captchaPicks: List<String> get() = captchaProgress?.picks.orEmpty()
    val solved: String? get() = captchaProgress?.solved
    var captchaBusy by mutableStateOf(false)
        private set
    private var captchaGeneration = 0
    var captchaError by mutableStateOf<String?>(null)
        private set
    var replyError by mutableStateOf<String?>(null)
        private set
    var attachments by mutableStateOf<List<UploadPart>>(emptyList())
        private set
    var attaching by mutableStateOf(false)
        private set
    private val draftFiles = mutableMapOf<ThreadTarget, List<UploadPart>>()
    private var replyTarget: ThreadTarget? = null
    var gallery by mutableStateOf<List<RemoteFile>?>(null)
    var galleryIndex by mutableIntStateOf(0)
    var player by mutableStateOf<RemoteFile?>(null)
    var resumePost by mutableStateOf<Int?>(null)
    var search by mutableStateOf("")

    init {
        viewModelScope.launch {
            val snap = withContext(Dispatchers.IO) { Shelf.read(getApplication()) }
            mode = ThemeMode.stored(snap.mode)
            ink = Ink.stored(snap.ink)
            classic = snap.classic
            classicTheme = Classic.stored(snap.classicTheme)
            iconFollows = snap.iconFollows
            home = snap.home
            boardId = snap.openBoard.ifEmpty { snap.home }
            favorites = snap.favorites
            watching = snap.watching
            history = snap.history
            bookmarks = snap.bookmarks
            collapsed = snap.collapsed
            hidden = snap.hidden
            hiddenThreads = snap.hiddenThreads
            linksInPopup = snap.linksInPopup
            habits = snap.habits
            page = snap.boardPage
            catalogMode = snap.catalogMode
            val open = snap.openThread
            if (open == null) loadBoard(boardId)
            else openThread(snap.openThreadBoard ?: boardId, open, fromArchive = snap.archiveOpen)
            ready = true
            val revision = archiveRevision
            viewModelScope.launch {
                val found = withContext(Dispatchers.IO) { Archive.list(getApplication()) }
                if (revision == archiveRevision) archives = found
            }
        }
    }

    fun paint(dark: Boolean) = if (classic) classicTheme.paint else ink.paint(dark)

    fun openBoards() {
        showBoardList = true
        if (boards.isEmpty() && !boardsLoading) {
            boardsLoading = true
            viewModelScope.launch {
                message = null
                try {
                    boards = withContext(Dispatchers.IO) { api.boards() }
                } catch (error: ChchError) {
                    message = error.text
                } finally {
                    boardsLoading = false
                    if (status == "Обновляю") status = null
                }
            }
        }
    }

    fun openBoard(id: String) {
        if (threadTarget != null) closeThread()
        tab = Tab.Boards
        showBoardList = false
        boardId = id
        page = 0
        catalog = null
        catalogTarget = null
        resetBoardPlace()
        habits = habits.tabbed(OpenTab(id, 0, 0, "/$id/"))
        persist()
        loadBoard(id)
    }

    fun useCatalog(enabled: Boolean) {
        if (catalogMode == enabled) return
        catalogMode = enabled
        resetBoardPlace()
        persist()
        loadBoard(boardId)
    }

    fun setCatalogSort(sort: Int) {
        habits = habits.copy(catalogSort = sort.coerceIn(0, 1))
        persist()
        if (catalogMode) {
            resetBoardPlace()
            loadBoard(boardId)
        }
    }

    fun replyNew() = beginReply(ThreadTarget(boardId, 0))

    val lastPage: Int
        get() {
            val listed = catalog?.pages?.maxOrNull() ?: BoardPages.last
            return listed.coerceIn(0, BoardPages.last)
        }

    fun showPage(number: Int) {
        val next = number.coerceIn(0, lastPage)
        if (!catalogMode && next == page && catalog != null) return
        page = next
        resetBoardPlace()
        persist()
        loadBoard(boardId)
    }

    fun rememberBoardPlace(index: Int, offset: Int) {
        boardIndex = index
        boardOffset = offset
        restoreBoard = true
    }

    private fun resetBoardPlace() {
        boardIndex = 0
        boardOffset = 0
        restoreBoard = false
    }

    fun openThread(board: String, num: Int, resume: Int? = null, fromArchive: Boolean = false) {
        val target = ThreadTarget(board, num)
        if (threadTarget == target) return
        if (threadTarget != null) closeThread()
        threadTarget = target
        archiveMode = fromArchive
        thread = null
        threadError = null
        visiblePost = null
        resumePost = resume?.takeIf { it > 0 }
            ?: history.firstOrNull { it.board == board && it.num == num }?.post?.takeIf { it > 0 }
        pendingScroll = null
        message = null
        status = null
        freshIds = emptySet()
        threadQuery = ""
        if (!wideLayout) tab = if (fromArchive) Tab.Archive else Tab.Boards
        showBoardList = false
        habits = habits.tabbed(OpenTab(board, page, num, "Тред $num"))
        persist()

        val token = ++threadToken
        threadLoading = true
        threadJob = viewModelScope.launch {
            val cached = withContext(Dispatchers.IO) {
                if (fromArchive) Archive.read(getApplication(), board, num)
                else Disk.readThread(getApplication(), board, num) ?: Archive.read(getApplication(), board, num)
            }
            if (token != threadToken) return@launch
            if (cached != null) {
                thread = cached
                rememberVisit(cached)
                threadLoading = false
            } else {
                loadThread(target, token, announce = false)
            }
        }
    }

    fun closeThread() {
        flushPlace()
        val wasArchive = archiveMode
        ++threadToken
        threadJob?.cancel()
        threadLoading = false
        threadTarget = null
        thread = null
        archiveMode = false
        threadError = null
        closeReply()
        closePeek()
        gallery = null
        player = null
        resumePost = null
        pendingScroll = null
        status = null
        freshIds = emptySet()
        if (wasArchive) tab = Tab.Archive
        if (tab == Tab.Boards && !showBoardList && catalog == null && !boardLoading) loadBoard(boardId)
        persist()
    }

    fun refresh(announce: Boolean = true, fromBottom: Boolean = false) {
        if (archiveMode) {
            message = "Открыта сохраненная копия"
            return
        }
        val target = threadTarget
        when {
            target != null -> {
                if (threadLoading) return
                if (announce) {
                    statusBottom = fromBottom
                    status = "Обновляю"
                }
                val token = ++threadToken
                threadLoading = true
                threadJob = viewModelScope.launch { loadThread(target, token, announce) }
            }
            tab == Tab.Watching -> refreshWatch()
            tab == Tab.Boards -> {
                if (loading) return
                statusBottom = fromBottom
                status = "Обновляю"
                if (showBoardList) {
                    boards = emptyList()
                    openBoards()
                } else loadBoard(boardId)
            }
        }
    }

    fun refreshPanel() {
        when (tab) {
            Tab.Watching -> refreshWatch()
            Tab.Boards -> loadBoard(boardId)
            else -> Unit
        }
    }

    fun toggleHiddenThread(board: String, num: Int) {
        val key = "$board-$num"
        hiddenThreads = if (key in hiddenThreads) hiddenThreads - key else (hiddenThreads + key).take(400).toSet()
        persist()
    }

    fun hiddenOn(board: String) = hiddenThreads.count { it.startsWith("$board-") }

    fun clearHiddenThreads(board: String) {
        hiddenThreads = hiddenThreads.filterNot { it.startsWith("$board-") }.toSet()
        persist()
    }

    fun followReply(number: Int) {
        val open = thread ?: return
        val target = open.posts.firstOrNull { it.num == number }
        if (target == null) {
            message = "Пост не найден"
            return
        }
        if (linksInPopup) {
            if (peek == null) peek = target else if (peekStack.lastOrNull()?.num != number && peek?.num != number) {
                peekStack = peekStack + target
            }
        } else {
            threadQuery = ""
            pendingScroll = number
        }
    }

    fun searchThread(query: String) {
        if (threadQuery.isBlank() && query.isNotBlank()) flushPlace()
        if (threadQuery.isNotBlank() && query.isBlank()) resumePost = visiblePost
        threadQuery = query
    }

    fun replyUnread(board: String, num: Int) =
        beginReply(ThreadTarget(board, num), ">>" + num + "\n")

    fun showOp(post: Post) {
        peekStack = emptyList()
        peek = post
    }

    fun closePeek() {
        peek = null
        peekStack = emptyList()
    }

    fun peekBack() {
        if (peekStack.isNotEmpty()) peekStack = peekStack.dropLast(1)
    }

    val shownPeek: Post? get() = peekStack.lastOrNull() ?: peek

    fun answersMe(post: Post): Boolean {
        val mine = ownIds
        if (mine.isEmpty()) return false
        return replyReferencePattern.findAll(post.comment).any { match ->
            val raw = match.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull()
            raw != null && raw != post.num && raw in mine
        }
    }

    private fun ownPrefs() = getApplication<Application>().getSharedPreferences("chch_own", Application.MODE_PRIVATE)

    private fun readOwn(): Set<Int> {
        return ownPrefs().getStringSet("ids", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    private fun readAimed(): Set<Int> {
        return ownPrefs().getStringSet("aimed", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun noteOwn(comment: String) {
        val text = comment.trim().take(180)
        if (text.isEmpty()) return
        val prefs = ownPrefs()
        val list = prefs.getStringSet("pending", emptySet()).orEmpty().toMutableSet()
        list.add(text)
        val aimed = readAimed().toMutableSet()
        Regex(">>(\\d+)").findAll(text).forEach { match ->
            match.groupValues[1].toIntOrNull()?.let { aimed.add(it) }
        }
        val kept = aimed.toList().takeLast(400).map { it.toString() }.toSet()
        prefs.edit().putStringSet("pending", list).putStringSet("aimed", kept).apply()
        aimedIds = kept.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun claimOwn(posts: List<Post>) {
        val prefs = ownPrefs()
        val pending = prefs.getStringSet("pending", emptySet()).orEmpty()
        if (pending.isEmpty()) return
        val ids = ownIds.toMutableSet()
        val left = pending.toMutableSet()
        for (raw in pending) {
            val needle = raw.replace("\n", " ")
            val found = posts.lastOrNull { HtmlText.plain(it.comment).replace("\n", " ").contains(needle) }
            if (found != null) {
                ids.add(found.num)
                left.remove(raw)
            }
        }
        prefs.edit().putStringSet("ids", ids.map { it.toString() }.toSet()).putStringSet("pending", left).apply()
        ownIds = ids
    }

    fun replyToPost(post: Post, withQuote: Boolean) {
        val target = threadTarget ?: ThreadTarget(boardId, post.num)
        val quote = if (withQuote) quoteBlock(post.num, HtmlText.plain(post.comment)) else ">>" + post.num + "\n"
        beginReply(target, quote)
    }

    fun usePopupLinks(value: Boolean) {
        linksInPopup = value
        persist()
    }

    fun closeTab(id: String) {
        habits = habits.copy(tabs = habits.tabs.filterNot { it.id == id })
        persist()
    }

    fun closeTabs() {
        habits = habits.copy(tabs = emptyList())
        showTabs = false
        persist()
    }

    fun addExtraBoard(id: String) {
        val clean = id.trim().trim('/').lowercase()
        if (!clean.matches(Regex("[a-z0-9]{1,12}"))) {
            message = "Непонятная доска"
            return
        }
        habits = habits.copy(extraBoards = (listOf(clean) + habits.extraBoards).distinct().take(40))
        addingBoard = false
        persist()
        openBoard(clean)
    }

    fun tune(next: Habits) {
        val sortChanged = next.catalogSort != habits.catalogSort
        habits = next
        persist()
        if (sortChanged && catalogMode) loadBoard(boardId)
    }

    fun keepDraft() {
        val target = replyTarget ?: return
        val key = habits.draftKey(target.board, target.num)
        val saved = Draft(draft, sage)
        val current = habits.drafts[key]
        if ((draft.isBlank() && !sage && current == null) || current == saved) return
        val next = habits.drafts.toMutableMap().apply { remove(key) }
        val drafts = if (draft.isBlank() && !sage) next else mapOf(key to saved) + next
        habits = habits.copy(drafts = drafts.entries.take(20).associate { it.key to it.value })
        persist()
    }

    fun clearCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            context.cacheDir.listFiles()?.filter { it.name != "reply-files" }?.forEach { it.deleteRecursively() }
            val folder = java.io.File(context.filesDir, "threads")
            val keep = favoriteFiles() + listOfNotNull(threadTarget?.let { "${it.board}-${it.num}.json" })
            folder.listFiles()?.filter { it.name !in keep }?.forEach { it.delete() }
            withContext(Dispatchers.Main) { message = "Кеш очищен" }
        }
    }

    fun toggleCollapsed(board: String, num: Int) {
        val key = "$board-$num"
        collapsed = if (key in collapsed) collapsed - key else (collapsed + key).take(400).toSet()
        persist()
    }

    fun toggleHidden(board: String, threadNum: Int, post: Int) {
        val key = "$board-$threadNum-$post"
        hidden = if (key in hidden) hidden - key else (hidden + key).take(2000).toSet()
        persist()
    }

    fun isHidden(board: String, threadNum: Int, post: Int) = "$board-$threadNum-$post" in hidden

    fun noteVisible(post: Int) {
        val target = threadTarget ?: return
        if (resumePost != null || threadQuery.isNotBlank() || visiblePost == post) return
        visiblePost = post
        placeJob?.cancel()
        placeJob = viewModelScope.launch {
            delay(800)
            if (threadTarget == target) flushPlace()
        }
    }

    fun flushPlace() {
        val target = threadTarget ?: return
        val post = visiblePost ?: return
        val old = history.firstOrNull { it.board == target.board && it.num == target.num }
        if (old == null || old.post == post) return
        history = ThreadHistory.place(history, target.board, target.num, post, System.currentTimeMillis())
        persist()
    }

    fun noteReadPosts(visible: Set<Int>) {
        if (archiveMode) return
        val page = thread ?: return
        val watch = watching.firstOrNull { it.board == page.board && it.num == page.num } ?: return
        val anchor = page.posts.indexOfLast { it.num <= watch.post }
        if (anchor < 0) return
        val index = advanceReadIndex(page.posts, watch.post, visible)
        if (index == anchor) return
        val read = page.posts[index].num
        val count = maxOf(page.posts.count { it.num > read }, watch.fresh - (index - anchor), 0)
        watching = watching.map { if (it.id == watch.id) it.copy(post = read, fresh = count) else it }
        persist()
    }

    fun markAllRead() {
        val page = thread ?: return
        val watch = watching.firstOrNull { it.board == page.board && it.num == page.num }
        if (watch == null) {
            message = "Добавь тред в «Слежу»"
            return
        }
        val local = page.posts.filter { it.num > watch.post }
        if (watch.fresh <= local.size) {
            val last = page.posts.lastOrNull()?.num ?: return
            watching = watching.map {
                if (it.id == watch.id) it.copy(post = maxOf(last, watch.post), fresh = 0) else it
            }
            persist()
            return
        }
        viewModelScope.launch {
            try {
                val latest = withContext(Dispatchers.IO) { api.newer(page.board, page.num, watch.post) }
                val last = latest.maxOfOrNull { it.num } ?: throw ChchError("Не удалось получить новые посты")
                watching = watching.map {
                    if (it.id == watch.id && it.post == watch.post) it.copy(post = last, fresh = 0) else it
                }
                persist()
            } catch (error: ChchError) {
                message = error.text
            }
        }
    }

    fun forgetVisit(id: String) {
        history = ThreadHistory.remove(history, id)
        persist()
    }

    fun clearHistory() {
        history = emptyList()
        persist()
    }

    fun isWatching(board: String, num: Int) = watching.any { it.board.equals(board, true) && it.num == num }

    fun toggleWatch(page: ThreadPage) {
        if (isWatching(page.board, page.num)) {
            watching = watching.filterNot { it.board.equals(page.board, true) && it.num == page.num }
            message = "Больше не слежу"
        } else {
            val seen = history.firstOrNull { it.board.equals(page.board, true) && it.num == page.num }?.post?.takeIf { it > 0 }
                ?: page.posts.lastOrNull()?.num
                ?: 0
            val item = Watch(page.board, page.num, page.title.ifBlank { "Тред ${page.num}" }, seen, System.currentTimeMillis())
            watching = (listOf(item) + watching.filterNot { it.id == item.id }).take(200)
            message = "Слежу за тредом"
        }
        persist()
    }

    fun dropWatch(board: String, num: Int) {
        watching = watching.filterNot { it.board.equals(board, true) && it.num == num }
        persist()
    }

    fun toggleBookmark(post: Int) {
        val target = threadTarget ?: return
        val key = "${target.board}/${target.num}/$post"
        bookmarks = if (key in bookmarks) bookmarks - key else bookmarks + key
        message = if (key in bookmarks) "Пост сохранен" else "Закладка удалена"
        persist()
    }

    fun removeBookmark(key: String) {
        bookmarks = bookmarks - key
        persist()
    }

    private var watchBusy = false

    fun refreshWatch() {
        if (watchBusy || watching.isEmpty()) return
        watchBusy = true
        statusBottom = false
        status = "Обновляю"
        viewModelScope.launch {
            val next = watching.map { item ->
                if (item.post <= 0) item
                else {
                    val count = withContext(Dispatchers.IO) {
                        runCatching { api.newer(item.board, item.num, item.post).count { it.num > item.post } }.getOrNull()
                    }
                    if (count == null) item else item.copy(fresh = count)
                }
            }
            val counts = next.associateBy { it.id }
            watching = watching.map { item ->
                counts[item.id]?.takeIf { it.post == item.post && it.updated == item.updated }
                    ?.let { item.copy(fresh = it.fresh) } ?: item
            }
            watchBusy = false
            status = null
            persist()
        }
    }

    fun isFavorite(board: String, num: Int) = favorites.any { it.board == board && it.num == num }

    fun removeFavorite(board: String, num: Int) {
        favorites = favorites.filterNot { it.board == board && it.num == num }
        message = "Убрано из избранного"
        persist()
    }

    fun saveArchive(withImages: Boolean) {
        val page = thread ?: return
        if (archiveBusy) return
        archiveRevision++
        archiveBusy = true
        archiveProgress = "Сохраняю тред"
        message = "Сохраняю тред"
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    Archive.save(getApplication(), api, page, withImages, archiveMode) { done, total ->
                        viewModelScope.launch { if (archiveBusy) archiveProgress = "Сохраняю картинки: $done / $total" }
                    }
                }
                archives = withContext(Dispatchers.IO) { Archive.list(getApplication()) }
                message = "Тред сохранен для чтения"
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                archives = withContext(Dispatchers.IO) { Archive.list(getApplication()) }
                message = "Не удалось полностью сохранить тред"
            } finally {
                archiveBusy = false
                archiveProgress = ""
            }
        }
    }

    fun deleteArchive(entry: Archive.Entry) {
        if (archiveBusy) return
        archiveBusy = true
        archiveProgress = "Удаляю тред из архива"
        archiveRevision++
        viewModelScope.launch {
            try {
                val removed = withContext(Dispatchers.IO) { Archive.delete(getApplication(), entry.board, entry.num) }
                archives = withContext(Dispatchers.IO) { Archive.list(getApplication()) }
                message = if (removed) "Тред удален из архива" else "Не удалось удалить тред из архива"
            } finally {
                archiveBusy = false
                archiveProgress = ""
            }
        }
    }

    fun keepFavorite(board: String, num: Int, title: String, thumb: String, pictures: String) {
        val item = Favorite(board, num, title.ifEmpty { "Тред $num" }, thumb, pictures, System.currentTimeMillis())
        favorites = listOf(item) + favorites.filterNot { it.id == item.id }
        message = if (num == 0) "Доска в избранном" else "Тред в избранном"
        persist()
        if (num == 0) return
        viewModelScope.launch {
            runCatching {
                val raw = withContext(Dispatchers.IO) {
                    Disk.readRaw(getApplication(), board, num) ?: api.threadRaw(board, num).also {
                        Disk.writeThread(getApplication(), board, num, it, favoriteFiles())
                    }
                }
                if (pictures == "full") cacheFullPictures(JsonRead.thread(raw, board, num))
                message = "Тред в избранном"
            }.onFailure { error ->
                message = (error as? ChchError)?.text ?: "Не удалось сохранить"
            }
        }
    }

    fun chooseMode(value: ThemeMode) {
        mode = value
        persist()
    }

    fun useClassic(value: Boolean) {
        classic = value
        persist()
    }

    fun chooseClassic(value: Classic) {
        classicTheme = value
        persist()
    }

    fun chooseInk(value: Ink) {
        ink = value
        if (iconFollows) Icons.apply(getApplication(), value.key)
        persist()
    }

    fun followIcon(value: Boolean) {
        iconFollows = value
        if (value) Icons.apply(getApplication(), ink.key)
        persist()
    }

    fun chooseHome(value: String): Boolean {
        val clean = value.trim().lowercase()
        if (clean.isEmpty() || clean.any { !it.isLetterOrDigit() }) return false
        home = clean
        persist()
        return true
    }

    fun savePasscode(value: String) {
        viewModelScope.launch {
            sending = true
            message = null
            try {
                if (value.isBlank()) {
                    withContext(Dispatchers.IO) { Secrets.save(getApplication(), "") }
                    message = "Пасскод стерт"
                } else {
                    withContext(Dispatchers.IO) {
                        api.login(value.trim())
                        Secrets.save(getApplication(), value.trim())
                    }
                    message = "Пасскод сохранен"
                }
            } catch (error: ChchError) {
                message = error.text
            } finally {
                sending = false
            }
        }
    }

    fun openReply() {
        threadTarget?.let { beginReply(it) }
    }

    private fun beginReply(target: ThreadTarget, quote: String = "") {
        if (sending) return
        if (threadTarget == target && thread?.closed == true) {
            message = "Тред закрыт"
            return
        }
        if (replyTarget != target) {
            closeReply()
            val saved = habits.drafts[habits.draftKey(target.board, target.num)]
            draft = saved?.text.orEmpty()
            sage = saved?.sage ?: false
            attachments = draftFiles[target].orEmpty()
            replyTarget = target
        }
        if (quote.isNotEmpty()) draft = listOf(draft.trimEnd(), quote).filter { it.isNotEmpty() }.joinToString("\n")
        replyOpen = true
        sent = false
        replyError = null
        if (captchaProgress == null && !captchaBusy) loadCaptcha()
    }

    fun closeReply() {
        keepDraft()
        replyError = null
        if (!sending) {
            replyTarget = null
            attachments = emptyList()
            attaching = false
        }
        cancelCaptcha()
        replyOpen = false
    }

    fun cancelCaptcha() {
        ++captchaGeneration
        captchaProgress = null
        captchaError = null
        captchaBusy = false
    }

    fun loadCaptcha() {
        val target = replyTarget ?: return
        if (!replyOpen || captchaBusy) return
        cancelCaptcha()
        val generation = captchaGeneration
        captchaBusy = true
        viewModelScope.launch {
            try {
                val puzzle = withContext(Dispatchers.IO) { api.emojiCaptcha(target.board, target.num) }
                if (isCaptchaCurrent(target, generation)) captchaProgress = CaptchaProgress(puzzle)
            } catch (error: ChchError) {
                if (isCaptchaCurrent(target, generation)) captchaError = error.text
            } finally {
                if (isCaptchaCurrent(target, generation)) captchaBusy = false
            }
        }
    }

    private fun isCaptchaCurrent(target: ThreadTarget, generation: Int): Boolean =
        replyOpen && replyTarget == target && captchaGeneration == generation

    fun clickEmoji(index: Int) {
        val target = replyTarget ?: return
        val current = captchaProgress ?: return
        if (captchaBusy || current.solved != null || index !in current.puzzle.keyboard.indices) return
        val generation = captchaGeneration
        captchaBusy = true
        captchaError = null
        viewModelScope.launch {
            try {
                val (success, again) = withContext(Dispatchers.IO) { api.clickEmoji(current.puzzle.token, index) }
                if (isCaptchaCurrent(target, generation)) {
                    captchaProgress = current.accept(index, success, again)
                    if (!success.isNullOrBlank() && replyError == "Сначала пройдите капчу") replyError = null
                }
            } catch (error: ChchError) {
                if (isCaptchaCurrent(target, generation)) captchaError = error.text
            } finally {
                if (isCaptchaCurrent(target, generation)) captchaBusy = false
            }
        }
    }

    fun attach(uris: List<Uri>) {
        val target = replyTarget ?: return
        val remaining = 4 - attachments.size
        if (uris.isEmpty() || attaching || sending || remaining <= 0) return
        attaching = true
        viewModelScope.launch {
            var error: String? = if (uris.size > remaining) "Можно приложить до четырёх файлов" else null
            val added = withContext(Dispatchers.IO) {
                uris.take(remaining).mapNotNull { uri ->
                    try {
                        prepareAttachment(getApplication(), uri)
                    } catch (failure: ChchError) {
                        error = failure.text
                        null
                    } catch (_: java.io.IOException) {
                        error = "Не удалось прочитать вложение"
                        null
                    } catch (_: SecurityException) {
                        error = "Нет доступа к вложению"
                        null
                    }
                }
            }
            draftFiles[target] = (draftFiles[target].orEmpty() + added).take(4)
            if (replyTarget == target) {
                attachments = draftFiles[target].orEmpty()
                attaching = false
            }
            if (replyOpen && replyTarget == target && error != null) message = error
        }
    }

    fun removeAttachment(part: UploadPart) {
        val target = replyTarget ?: return
        if (sending) return
        attachments = attachments - part
        draftFiles[target] = attachments
        viewModelScope.launch(Dispatchers.IO) { part.file.delete() }
    }

    fun send() {
        val target = replyTarget ?: return
        if (!replyOpen || sending || attaching || captchaBusy) return
        val current = captchaProgress
        val solved = current?.solved
        if (draft.isBlank() && attachments.isEmpty()) {
            replyError = "Пустой пост"
            return
        }
        if (current == null || solved.isNullOrEmpty()) {
            replyError = "Сначала пройдите капчу"
            return
        }
        val text = draft
        val files = attachments
        val useSage = sage
        val name = habits.posterName
        replyError = null
        sending = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    api.createPost(target.board, target.num, text, useSage, current.puzzle, solved, files, name)
                }
                noteOwn(text)
                draftFiles.remove(target)
                viewModelScope.launch(Dispatchers.IO) { files.forEach { it.file.delete() } }
                if (replyTarget == target) {
                    draft = ""
                    attachments = emptyList()
                    sage = false
                    keepDraft()
                    cancelCaptcha()
                    replyOpen = false
                    replyTarget = null
                }
                sent = true
                message = "Отправлено"
                if (threadTarget == target) refresh(announce = false)
            } catch (error: ChchError) {
                if (replyTarget == target) {
                    cancelCaptcha()
                    if (replyOpen) loadCaptcha()
                }
                if (replyTarget == target && replyOpen) replyError = error.text else message = error.text
            } finally {
                sending = false
            }
        }
    }

    fun openGallery(file: RemoteFile, files: List<RemoteFile>) {
        if (habits.legacyViewer) {
            gallery = listOf(file)
            galleryIndex = 0
            return
        }
        val media = files.filter { (it.isImage || it.isVideo) && it.fullUrl != null }
        gallery = media
        galleryIndex = media.indexOfFirst { it.path == file.path }.coerceAtLeast(0)
    }

    private fun loadBoard(id: String) {
        val target = BoardTarget(id, page, catalogMode, habits.catalogSort)
        val token = ++boardToken
        boardJob?.cancel()
        if (catalogTarget != target) {
            catalog = null
            catalogTarget = null
        }
        boardLoading = true
        message = null
        boardJob = viewModelScope.launch {
            try {
                val next = withContext(Dispatchers.IO) {
                    if (target.catalog) api.catalog(target.board, target.sort)
                    else api.page(target.board, target.page)
                }
                if (token != boardToken) return@launch
                catalog = next
                catalogTarget = target
                if (status == "Обновляю") status = "Доска обновлена"
            } catch (error: ChchError) {
                if (token == boardToken) {
                    message = error.text
                    if (status == "Обновляю") status = null
                }
            } finally {
                if (token == boardToken) boardLoading = false
            }
        }
    }

    private suspend fun loadThread(target: ThreadTarget, token: Int, announce: Boolean) {
        val (board, num) = target
        threadError = null
        message = null
        val current = thread
        try {
            val loaded = withContext(Dispatchers.IO) {
                if (habits.incremental && current != null && current.posts.isNotEmpty()) {
                    val last = current.posts.last().num
                    val delta = try {
                        api.after(board, num, last)
                    } catch (error: ChchError) {
                        if (error.code == 404) throw error
                        null
                    }
                    if (delta != null) {
                        kotlinx.coroutines.currentCoroutineContext().ensureActive()
                        val fresh = delta.posts
                        val updated = current.copy(posts = current.posts + fresh, closed = current.closed || delta.closed)
                        if (updated != current) {
                            Disk.writeDelta(getApplication(), board, num, delta)
                        }
                        return@withContext updated
                    }
                }
                val raw = api.threadRaw(board, num)
                val result = parseJson { JsonRead.thread(raw, board, num) }
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                Disk.writeThread(getApplication(), board, num, raw, favoriteFiles())
                result
            }
            if (token != threadToken) return
            val before = current?.posts?.map { it.num }?.toSet().orEmpty()
            val fresh = if (current == null) emptyList() else loaded.posts.filter { it.num !in before }
            thread = loaded
            watching = watching.map { item ->
                if (item.board == board && item.num == num && loaded.posts.any { it.num == item.post }) {
                    item.copy(fresh = maxOf(item.fresh, loaded.posts.count { it.num > item.post }))
                } else item
            }
            claimOwn(loaded.posts)
            rememberVisit(loaded)
            freshIds = fresh.map { it.num }.toSet()
            if (announce) {
                status = when {
                    loaded.closed && fresh.isEmpty() -> "Тред закрыт"
                    loaded.closed -> "Новых постов: ${fresh.size}. Тред закрыт"
                    fresh.isEmpty() -> "Новых постов нет"
                    else -> "Новых постов: ${fresh.size}"
                }
            }
        } catch (error: ChchError) {
            if (token != threadToken) return
            if (current == null) threadError = error.text
            else if (announce) message = error.text
        } catch (_: java.io.IOException) {
            if (token != threadToken) return
            val text = "Не удалось записать кеш треда"
            if (current == null) threadError = text else if (announce) message = text
        } finally {
            if (token == threadToken) {
                threadLoading = false
                if (status == "Обновляю") status = null
            }
        }
    }

    private fun rememberVisit(page: ThreadPage) {
        val op = page.posts.firstOrNull()
        val title = page.title.ifBlank { op?.subject.orEmpty() }.ifBlank { HtmlText.excerpt(op?.comment.orEmpty()) }
        val visit = ThreadVisit(
            board = page.board,
            num = page.num,
            title = title.ifBlank { "Тред ${page.num}" },
            preview = HtmlText.excerpt(op?.comment.orEmpty()),
            thumb = op?.files?.firstOrNull()?.let { it.fullUrl ?: it.thumbUrl }.orEmpty(),
            seen = System.currentTimeMillis(),
            post = history.firstOrNull { it.board.equals(page.board, true) && it.num == page.num }?.post ?: op?.num ?: 0,
        )
        history = ThreadHistory.record(history, visit)
        val titled = visit.title
        habits = habits.copy(
            tabs = habits.tabs.map { tab ->
                if (tab.board.equals(page.board, true) && tab.thread == page.num) tab.copy(title = titled) else tab
            },
        )
        persist()
    }

    private suspend fun cacheFullPictures(page: ThreadPage) {
        val folder = java.io.File(getApplication<Application>().filesDir, "favorite-media/${page.board}-${page.num}")
        folder.mkdirs()
        var used = folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        for (file in page.posts.flatMap { it.files }.filter { it.isImage }) {
            val url = file.fullUrl ?: continue
            val target = java.io.File(folder, url.substringAfterLast('/'))
            if (target.exists()) continue
            if (used + file.bytes > 1_000_000_000L) break
            val bytes = withContext(Dispatchers.IO) {
                api.client.newCall(okhttp3.Request.Builder().url(url).build()).execute().body.bytes()
            }
            target.writeBytes(bytes)
            used += bytes.size
        }
    }

    private fun favoriteFiles() = favorites.map { it.fileName }.toSet()

    private fun persist() {
        val snap = Snapshot(
            mode.key, ink.key, iconFollows, home, boardId, threadTarget?.num,
            favorites, watching, history, collapsed, hidden, hiddenThreads, linksInPopup, habits,
            classic, classicTheme.key, threadTarget?.board, page, catalogMode, archiveMode, bookmarks,
        )
        viewModelScope.launch {
            gate.withLock { withContext(Dispatchers.IO) { Shelf.write(getApplication(), snap) } }
        }
    }

}
