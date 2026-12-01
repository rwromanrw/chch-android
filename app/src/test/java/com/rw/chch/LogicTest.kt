package com.rw.chch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    @Test
    fun readPositionOnlyAdvancesThroughVisiblePostsWithoutSkipping() {
        val posts = listOf(10, 20, 30, 40).map { Post(it, "", "", "", false, false, "", emptyList()) }
        assertEquals(2, advanceReadIndex(posts, 10, setOf(20, 30)))
        assertEquals(0, advanceReadIndex(posts, 10, setOf(40)))
        assertEquals(1, advanceReadIndex(posts, 10, setOf(20, 40)))
        assertEquals(1, advanceReadIndex(posts, 15, setOf(20)))
        assertEquals(-1, advanceReadIndex(posts, 5, setOf(10)))
    }

    @Test
    fun catalogSortAndAdultBoardsFollowTheOldFilters() {
        assertEquals("/b/catalog.json", catalogPath("b", 0))
        assertEquals("/b/catalog_num.json", catalogPath("b", 1))
        val boards = listOf(
            Board("b", "Бред", "Разное", ""),
            Board("sex", "Взрослые", "Взрослым", ""),
        )
        val shown = visibleBoards(boards, Habits())
        assertEquals(listOf("b", "sex"), shown.map { it.id })
        val hidden = visibleBoards(boards, Habits(showAllBoards = false))
        assertEquals(listOf("b"), hidden.map { it.id })
        val tabs = Habits().tabbed(OpenTab("b", 0, 1, "один")).tabbed(OpenTab("b", 0, 1, "снова"))
        assertEquals(1, tabs.tabs.size)
        assertEquals("снова", tabs.tabs.first().title)
    }

    @Test
    fun savedFileKeepsTheUrlNameAndThreadFolder() {
        assertEquals("176.jpg", Saves.fileName("https://2ch.su/b/src/176.jpg?x=1"))
        assertEquals("download/2ch Browser", Saves.root)
        assertEquals(Saves.root, Saves.threadFolder(12))
    }

    @Test
    fun boardPagesUseIndexThenNumberedJson() {
        assertEquals("/b/index.json", BoardPages.path("b", 0))
        assertEquals("/b/2.json", BoardPages.path("b", 2))
        assertEquals("/po/19.json", BoardPages.path("po", 40))
    }

    @Test
    fun quoteKeepsExistingMarks() {
        assertEquals(">>5\n> уже\n> новое\n", quoteBlock(5, "уже\nновое"))
    }

    @Test
    fun windowGrowsByAPageAndSlidesAfterTheCap() {
        assertEquals(0 to 24, PostWindow.grow(0, 0, 100))
        assertEquals(0 to 48, PostWindow.grow(0, 24, 100))
        assertEquals(24, PostWindow.slideForward(0, 72))
        assertNull(PostWindow.slideForward(0, 48))
    }

    @Test
    fun historyKeepsTheNewestVisitAndTheReadPost() {
        val first = ThreadVisit("b", 1, "Раз", "текст", "", 1L, 10)
        val saved = ThreadHistory.record(emptyList(), first)
        val again = ThreadHistory.record(saved, first.copy(title = "Два", seen = 2L, post = 99))
        assertEquals(1, again.size)
        assertEquals("Два", again[0].title)
        assertEquals(10, again[0].post)
        val placed = ThreadHistory.place(again, "b", 1, 40, 3L)
        assertEquals(40, placed[0].post)
    }

    @Test
    fun captchaFindsAKnownNonce() {
        val digest = java.security.MessageDigest.getInstance("SHA-512")
        val hash = digest.digest("chch-7".toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals("7", CaptchaWork.answer(hash, "chch-%d", 20))
        assertNull(CaptchaWork.answer(hash, "без шаблона", 20))
    }

    @Test
    fun incomingRepliesFollowQuotesNotTheThreadParent() {
        fun post(num: Int, comment: String) = Post(num, comment, "", "Аноним", false, false, "", emptyList())
        val map = incomingReplies(listOf(
            post(1, ">>1"),
            post(2, ">>1 и >>9"),
            post(3, "<a data-num=\"1\">>>1</a> &gt;&gt;2"),
        ))
        assertEquals(listOf(2, 3), map[1])
        assertEquals(listOf(3), map[2])
        assertEquals(null, map[3])
    }

    @Test
    fun htmlKeepsAReplyAndHidesASpoilerInTheExcerpt() {
        val html = """<a href="/b/res/1.html#5" data-num="5">>>5</a><br><span class="spoiler">тайна</span>"""
        val parts = HtmlText.pieces(html)
        assertTrue(parts[0] is Piece.Reply)
        assertEquals(5, (parts[0] as Piece.Reply).number)
        assertTrue(parts.any { it is Piece.Spoiler })
        assertTrue("тайна" !in HtmlText.excerpt(html))
    }

    @Test
    fun mediaOriginOnlyAcceptsTheHttpsApiHost() {
        assertEquals("https://2ch.su/b/src/photo.jpg", Dvach.url("/b/src/photo.jpg"))
        assertNull(Dvach.url("//example.com/photo.jpg"))
        assertNull(Dvach.url("https://2ch.su.example.com/photo.jpg"))
        assertNull(Dvach.url("http://2ch.su/photo.jpg"))
        assertNull(Dvach.url("https://2ch.su:1234/photo.jpg"))
    }

    @Test
    fun missingReadingAnchorFallsBackToNearestPost() {
        val posts = listOf(10, 40, 90).map { Post(it, "", "", "", false, false, "", emptyList()) }
        assertEquals(1, closestPostIndex(posts, 40))
        assertEquals(1, closestPostIndex(posts, 60))
        assertEquals(2, closestPostIndex(posts, 100))
    }

    @Test
    fun captchaKeepsAcceptedPicksThroughRetryAndSolution() {
        val puzzle = EmojiCaptcha("token", "first", listOf("a", "b"), "hash", "pattern", 10)
        val next = puzzle.copy(image = "second", keyboard = listOf("c", "d"), hash = "")
        val first = CaptchaProgress(puzzle).accept(1, null, next)
        assertEquals(listOf("b"), first.picks)
        assertEquals("hash", first.puzzle.hash)
        assertEquals(first, first.accept(0, null, null))
        assertEquals(first, first.accept(0, null, next.copy(token = "old")))
        val solved = first.accept(0, "solved", null)
        assertEquals(listOf("b", "c"), solved.picks)
        assertEquals("solved", solved.solved)
    }
}
