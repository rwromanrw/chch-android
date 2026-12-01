package com.rw.chch

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Precision
import coil3.size.Size
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ChchRoot(model: ChchModel = viewModel()) {
    val context = LocalContext.current
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    SideEffect { model.wideLayout = windowWidth >= 840.dp }
    val dark = if (model.classic) model.classicTheme.dark else when (model.mode) {
        ThemeMode.Dark -> true
        ThemeMode.Light -> false
        ThemeMode.System -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    val paint = model.paint(dark)
    val scheme = remember(paint, dark) { paint.scheme(dark) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        model.flushPlace()
        model.keepDraft()
    }
    MaterialTheme(colorScheme = scheme) {
        Box(Modifier.fillMaxSize().background(paint.background)) {
            val target = model.threadTarget
            val posts = model.thread?.posts.orEmpty()
            val answers = remember(posts) { incomingReplies(posts) }
            when {
                !model.ready -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = paint.accent)
                target != null -> {
                    val threadContent = remember(target) {
                        movableContentOf<Paint, Map<Int, List<Int>>> { colors, replies ->
                            ThreadScreen(model, colors, replies)
                        }
                    }
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                    if (maxWidth >= 840.dp) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.width(320.dp).fillMaxHeight()) { Shell(model, paint) }
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                                Box(Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight()) {
                                    threadContent(paint, answers)
                                }
                            }
                        }
                    } else {
                        Box(Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight().align(Alignment.TopCenter)) {
                            threadContent(paint, answers)
                        }
                    }
                    }
                }
                else -> Shell(model, paint)
            }
            if (model.gallery != null) GalleryScreen(model, paint)
            if (model.player != null) PlayerScreen(model, paint)
            model.shownPeek?.let { PeekCard(model, paint, it, answers[it.num].orEmpty()) }
            model.status?.let { text ->
                Row(
                    Modifier.align(if (model.statusBottom) Alignment.BottomCenter else Alignment.TopCenter).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (text == "Обновляю") CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(text, color = paint.text)
                }
            }
            LaunchedEffect(model.status) {
                val current = model.status ?: return@LaunchedEffect
                if (current == "Обновляю" || current == "Тред не найден или удален" || current.contains("Тред закрыт")) return@LaunchedEffect
                delay(1200)
                if (model.status == current) {
                    model.status = null
                    model.freshIds = emptySet()
                }
            }
            model.message?.let { text ->
                Text(
                    text,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .background(paint.background)
                        .border(1.dp, paint.border)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    color = paint.text,
                    fontSize = 14.sp,
                )
            }
            LaunchedEffect(model.message) {
                if (model.message != null) {
                    delay(3200)
                    model.message = null
                }
            }
            if (model.replyOpen) {
                BackHandler { model.closeReply() }
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .imePadding()
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .fillMaxHeight(0.78f)
                        .background(paint.card, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .border(1.dp, paint.border, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                ) {
                    ReplySheet(model, paint)
                }
            }
            if (model.navMenu) {
                ChoiceDialog(
                    title = "Меню",
                    paint = paint,
                    lines = listOf("Доски", "Избранное", "Слежу", "История", "Поиск", "Настройки"),
                    onPick = { index ->
                        when (index) {
                            0 -> model.tab = Tab.Boards
                            1 -> model.tab = Tab.Favorites
                            2 -> model.tab = Tab.Watching
                            3 -> model.tab = Tab.History
                            4 -> model.tab = Tab.Search
                            5 -> model.tab = Tab.Settings
                        }
                        model.navMenu = false
                    },
                    onDismiss = { model.navMenu = false },
                )
            }
            if (model.showTabs) TabsSheet(model, paint)
            if (model.archiveBusy) {
                Row(
                    Modifier.align(Alignment.BottomCenter).padding(16.dp).background(paint.background, RoundedCornerShape(8.dp))
                        .border(1.dp, paint.border, RoundedCornerShape(8.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = paint.accent, strokeWidth = 2.dp)
                    Text(model.archiveProgress, color = paint.text, modifier = Modifier.padding(start = 8.dp))
                }
            }
            if (model.boardMenu) {
                ChoiceDialog(
                    title = "/${model.boardId}/",
                    paint = paint,
                    lines = listOf(
                        if (model.catalogMode) "Страницы" else "Каталог",
                        if (model.habits.catalogSort == 0) "По созданию" else "По бампам",
                        "Новый тред",
                        "Доски",
                        "В браузере",
                        "Поиск",
                        "Избранное",
                        "История",
                        "Слежу",
                        "Настройки",
                        if (model.isFavorite(model.boardId, 0)) "Убрать доску из избранного" else "В избранное доску",
                    ),
                    onPick = { index ->
                        when (index) {
                            0 -> model.useCatalog(!model.catalogMode)
                            1 -> model.setCatalogSort(1 - model.habits.catalogSort)
                            2 -> model.replyNew()
                            3 -> model.openBoards()
                            4 -> browse(context, pageAddress(model.boardId, model.page, model.catalogMode, model.habits.catalogSort))
                            5 -> model.tab = Tab.Search
                            6 -> model.tab = Tab.Favorites
                            7 -> model.tab = Tab.History
                            8 -> model.tab = Tab.Watching
                            9 -> model.tab = Tab.Settings
                            10 -> {
                                val board = model.boardId
                                if (model.isFavorite(board, 0)) model.removeFavorite(board, 0)
                                else model.keepFavorite(board, 0, "/" + board + "/", "", "thumbs")
                            }
                        }
                        model.boardMenu = false
                    },
                    onDismiss = { model.boardMenu = false },
                )
            }
            if (model.addingBoard) AddBoardDialog(model, paint)
        }
    }
}

@Composable
private fun Shell(model: ChchModel, paint: Paint) {
    BackHandler(enabled = model.threadTarget == null && (model.tab != Tab.Boards || model.showBoardList)) {
        if (model.tab != Tab.Boards) model.tab = Tab.Boards
        else model.showBoardList = false
    }
    val refresh: (() -> Unit)? = when (model.tab) {
        Tab.Boards, Tab.Watching -> { { if (model.threadTarget != null) model.refreshPanel() else model.refresh() } }
        else -> null
    }
    Scaffold(
        containerColor = paint.background,
        topBar = { Bar(titleFor(model), paint, refresh) {
            IconButton(onClick = {
                if (model.tab == Tab.Boards && !model.showBoardList) model.boardMenu = true else model.navMenu = true
            }) { Icon(Icons.Filled.MoreVert, contentDescription = "Меню") }
        } },
        bottomBar = {
            if (model.tab == Tab.Boards && !model.showBoardList && !model.catalogMode) {
                PageBar(model, paint)
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (model.tab) {
                Tab.Boards -> if (model.showBoardList) BoardList(model, paint) else CatalogList(model, paint)
                Tab.Favorites -> FavoritesList(model, paint)
                Tab.Watching -> WatchList(model, paint)
                Tab.History -> HistoryList(model, paint)
                Tab.Settings -> SettingsPage(model, paint)
                Tab.Search -> SearchPage(model, paint)
                Tab.Archive -> ArchivePage(model, paint)
            }
            if (model.loading && model.catalog == null && model.boards.isEmpty()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = paint.accent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Bar(
    title: String,
    paint: Paint,
    onRefresh: (() -> Unit)?,
    onBack: (() -> Unit)? = null,
    leadingAction: @Composable () -> Unit = {},
    extra: @Composable () -> Unit = {},
) {
    Column {
        TopAppBar(
            title = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (onBack != null) IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            actions = {
                leadingAction()
                if (onRefresh != null) IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Обновить")
                }
                extra()
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = paint.background,
                titleContentColor = paint.text,
                navigationIconContentColor = paint.secondary,
                actionIconContentColor = paint.secondary,
            ),
            expandedHeight = 56.dp,
        )
        HorizontalDivider(color = paint.border)
    }
}

private fun titleFor(model: ChchModel) = when (model.tab) {
    Tab.Boards -> if (model.showBoardList) "Доски" else "/${model.boardId}/ ${model.catalog?.name.orEmpty()}"
    Tab.Favorites -> "Избранное"
    Tab.Watching -> "Слежу"
    Tab.History -> "История"
    Tab.Settings -> "Настройки"
    Tab.Search -> "Поиск"
    Tab.Archive -> "Архив"
}

@Composable
private fun BoardList(model: ChchModel, paint: Paint) {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { model.showBoardList = false }) { Text("К доске /${model.boardId}/", color = paint.accent) }
                TextButton(onClick = { model.addingBoard = true }) { Text("Добавить", color = paint.accent) }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
        groupBoards(visibleBoards(model.boards, model.habits)).forEach { (name, boards) ->
            item {
                Text(
                    name,
                    color = paint.secondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            items(boards, key = { it.id }) { board ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { model.openBoard(board.id) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        "/${board.id}/  ${board.name}",
                        color = paint.text,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        maxLines = 2,
                    )
                    if (board.blurb.isNotEmpty()) {
                        Text(
                            board.blurb,
                            color = paint.secondary,
                            maxLines = 2,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RefreshGestureBox(
    list: LazyListState,
    enabled: Boolean,
    refreshing: Boolean,
    paint: Paint,
    refresh: (Boolean, Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val topState = rememberPullToRefreshState()
    val haptic = LocalHapticFeedback.current
    val currentRefresh by rememberUpdatedState(refresh)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentRefreshing by rememberUpdatedState(refreshing)
    val bottomPull = remember { mutableFloatStateOf(0f) }
    // Material's pull-to-refresh indicator travels at half the finger distance.
    // Match the distance of the actual gesture at both ends of the list.
    val topIndicatorThreshold = 120.dp
    val bottomThreshold = with(LocalDensity.current) { (topIndicatorThreshold * 2).toPx() }
    LaunchedEffect(topState, enabled) {
        var signaled = false
        snapshotFlow { topState.distanceFraction }.collect { fraction ->
            if (fraction <= 0f) signaled = false
            else if (fraction >= 1f && !signaled && currentEnabled && !currentRefreshing && !topState.isAnimating) {
                signaled = true
                haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            }
        }
    }
    val bottomConnection = remember(list, bottomThreshold, haptic) {
        object : NestedScrollConnection {
            private var signaled = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!currentEnabled || currentRefreshing || list.canScrollForward) {
                    bottomPull.floatValue = 0f
                } else if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    bottomPull.floatValue = (bottomPull.floatValue - available.y).coerceAtLeast(0f)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (currentEnabled && !currentRefreshing && source == NestedScrollSource.UserInput &&
                    !list.canScrollForward && available.y < 0f) {
                    bottomPull.floatValue = (bottomPull.floatValue - available.y).coerceAtMost(bottomThreshold * 1.5f)
                    if (!signaled && bottomPull.floatValue >= bottomThreshold) {
                        signaled = true
                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val shouldRefresh = currentEnabled && !currentRefreshing && !list.canScrollForward && bottomPull.floatValue >= bottomThreshold
                bottomPull.floatValue = 0f
                signaled = false
                if (shouldRefresh) currentRefresh(true, true)
                return Velocity.Zero
            }
        }
    }
    LaunchedEffect(enabled, refreshing) {
        if (!enabled || refreshing) bottomPull.floatValue = 0f
    }
    Box(Modifier.fillMaxSize().nestedScroll(bottomConnection)) {
        Box(Modifier.fillMaxSize().pullToRefresh(
            isRefreshing = refreshing,
            state = topState,
            enabled = enabled,
            threshold = topIndicatorThreshold,
            onRefresh = { if (currentEnabled && !currentRefreshing) currentRefresh(true, false) },
        )) {
            content()
            PullToRefreshDefaults.Indicator(
                state = topState,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        if (enabled && !refreshing && bottomPull.floatValue > 0f) {
            Text(
                if (bottomPull.floatValue >= bottomThreshold) "Отпустите, чтобы обновить" else "Потяните сильнее для обновления",
                modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                    .background(paint.card, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                color = paint.text,
                fontSize = 12.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogList(model: ChchModel, paint: Paint) {
    val context = LocalContext.current
    val list = rememberLazyListState()
    val threads = model.catalog?.threads.orEmpty()
    var menu by remember { mutableStateOf<CatalogThread?>(null) }
    var drag by remember { mutableFloatStateOf(0f) }
    var lastPage by remember { mutableIntStateOf(model.page) }
    var lastCatalogMode by remember { mutableStateOf(model.catalogMode) }
    var lastBoardId by remember { mutableStateOf(model.boardId) }
    LaunchedEffect(model.page, model.catalogMode, model.boardId, model.catalog, model.restoreBoard) {
        if (lastPage != model.page || lastCatalogMode != model.catalogMode || lastBoardId != model.boardId) {
            list.scrollToItem(0)
            lastPage = model.page
            lastCatalogMode = model.catalogMode
            lastBoardId = model.boardId
        } else if (model.restoreBoard && model.catalog != null) {
            list.scrollToItem(model.boardIndex, model.boardOffset)
            model.restoreBoard = false
        }
    }
    val boardList: @Composable () -> Unit = {
        LazyColumn(
            Modifier
                .fillMaxSize()
                .pointerInput(model.catalogMode, model.page) {
                    if (model.catalogMode) return@pointerInput
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount -> drag += amount },
                        onDragEnd = {
                            when {
                                drag > 72 -> model.showPage(model.page - 1)
                                drag < -72 -> model.showPage(model.page + 1)
                            }
                            drag = 0f
                        },
                        onDragCancel = { drag = 0f },
                    )
                },
            state = list,
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { model.openBoards() }) { Text("Доски", color = paint.accent) }
                    if (model.hiddenOn(model.boardId) > 0) {
                        TextButton(onClick = { model.clearHiddenThreads(model.boardId) }) {
                            Text("Скрыто ${model.hiddenOn(model.boardId)}", color = paint.secondary)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (model.catalogMode) {
                        Text("Каталог", color = paint.secondary, fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
                    }
                }
            }
            items(threads, key = { it.post.num }) { thread ->
                val key = model.boardId + "-" + thread.post.num
                val hidden = key in model.hiddenThreads
                val isCollapsed = key in model.collapsed
                if (hidden) {
                    Text(
                        "Тред ${thread.post.num} скрыт",
                        color = paint.secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { model.toggleHiddenThread(model.boardId, thread.post.num) }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                    )
                    HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                } else {
                    CatalogRow(thread, paint, model, list, isCollapsed, context) { menu = thread }
                    HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                }
            }
        }
    }
    RefreshGestureBox(list, model.habits.swipeRefresh, model.loading, paint, model::refresh) { boardList() }
    menu?.let { thread ->
        ChoiceDialog(
            title = "Тред ${thread.post.num}",
                    paint = paint,
            lines = listOf(
                "Ответить не читая",
                "Показать ОП",
                if ((model.boardId + "-" + thread.post.num) in model.collapsed) "Развернуть" else "Свернуть",
                "Скрыть тред",
                if (model.isFavorite(model.boardId, thread.post.num)) "Убрать из избранного" else "В избранное",
            ),
            onPick = { index ->
                when (index) {
                    0 -> model.replyUnread(model.boardId, thread.post.num)
                    1 -> model.showOp(thread.post)
                    2 -> model.toggleCollapsed(model.boardId, thread.post.num)
                    3 -> model.toggleHiddenThread(model.boardId, thread.post.num)
                    4 -> {
                        val title = thread.post.subject.ifBlank { HtmlText.excerpt(thread.post.comment, 90) }.ifBlank { "Тред ${thread.post.num}" }
                        val thumb = thread.post.files.firstOrNull()?.thumbUrl.orEmpty()
                        if (model.isFavorite(model.boardId, thread.post.num)) model.removeFavorite(model.boardId, thread.post.num)
                        else model.keepFavorite(model.boardId, thread.post.num, title, thumb, "thumbs")
                    }
                }
                menu = null
            },
            onDismiss = { menu = null },
        )
    }
}

@Composable
private fun OriginalPicture(
    data: String?,
    description: String,
    modifier: Modifier = Modifier,
    scale: ContentScale = ContentScale.Crop,
) {
    AsyncImage(
        model = data,
        contentDescription = description,
        modifier = modifier,
        contentScale = scale,
    )
}

@Composable
private fun OriginalClip(url: String?, fallback: String?, description: String, modifier: Modifier = Modifier) {
    OriginalPicture(fallback, description, modifier)
}

@Composable
private fun ThumbImage(data: Any?, description: String, side: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { side.roundToPx() }.coerceAtLeast(32)
    val request = remember(data, px) {
        ImageRequest.Builder(context)
            .data(data)
            .size(px)
            .precision(Precision.INEXACT)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = description,
        modifier = modifier,
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun BoardStar(model: ChchModel, num: Int, title: String, thumb: String) {
    val saved = model.isFavorite(model.boardId, num)
    IconButton(
        onClick = {
            if (saved) model.removeFavorite(model.boardId, num)
            else model.keepFavorite(model.boardId, num, title, thumb, "thumbs")
        },
        modifier = Modifier.size(36.dp),
    ) {
        Icon(
            if (saved) Icons.Filled.Star else Icons.Outlined.Star,
            contentDescription = if (saved) "В избранном" else "В избранное",
            tint = if (saved) Color(0xFFFFC72E) else Color.Gray,
        )
    }
}

private suspend fun sourceFrame(url: String): android.graphics.Bitmap? =
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val retriever = android.media.MediaMetadataRetriever()
        try {
            retriever.setDataSource(url, mapOf("User-Agent" to Dvach.userAgent))
            retriever.getFrameAtTime(0, android.media.MediaMetadataRetriever.OPTION_CLOSEST)
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

@Composable
private fun PageBar(model: ChchModel, paint: Paint) {
    Column(Modifier.fillMaxWidth().background(paint.card)) {
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { model.showPage(model.page - 1) }, enabled = model.page > 0) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Предыдущая страница",
                    tint = if (model.page > 0) paint.accent else paint.secondary,
                )
            }
            Text(
                "${model.page} / ${model.lastPage}",
                color = paint.secondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            IconButton(onClick = { model.showPage(model.page + 1) }, enabled = model.page < model.lastPage) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Следующая страница",
                    tint = if (model.page < model.lastPage) paint.accent else paint.secondary,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ThreadScreen(model: ChchModel, paint: Paint, answers: Map<Int, List<Int>>) {
    val page = model.thread
    val all = page?.posts.orEmpty()
    val query = model.threadQuery.trim()
    val ordinals = remember(all) { all.mapIndexed { index, post -> post.num to index + 1 }.toMap() }
    val posts = remember(all, query) {
        if (query.isEmpty()) all else all.filter { post ->
            post.num.toString().contains(query) || post.subject.contains(query, true) ||
                HtmlText.plain(post.comment).contains(query, true)
        }
    }
    val ownIds = model.ownIds
    val watch = page?.let { current -> model.watching.firstOrNull { it.board == current.board && it.num == current.num } }
    val firstUnread = watch?.let { watched -> all.firstOrNull { it.num > watched.post } }
    val markedByMe = remember(posts, ownIds) {
        if (ownIds.isEmpty()) emptySet<Int>()
        else buildSet(posts.size) { posts.forEach { if (model.answersMe(it)) add(it.num) } }
    }
    val cacheWindow = remember { LazyLayoutCacheWindow(aheadFraction = 0.30f, behindFraction = 0.15f) }
    val list = rememberLazyListState(cacheWindow)
    var menu by remember { mutableStateOf<Post?>(null) }
    var more by remember { mutableStateOf(false) }
    var saveArchive by remember { mutableStateOf(false) }
    var mediaGrid by remember { mutableStateOf(false) }
    var returnPost by remember(page?.num) { mutableStateOf<Int?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bottomSpace = with(LocalDensity.current) { 64.dp.toPx() }
    val mediaOpen = model.gallery != null || model.player != null
    BackHandler(enabled = !mediaOpen && !model.replyOpen) { model.closeThread() }
    LaunchedEffect(page?.num, model.habits.autoRefresh, model.habits.autoRefreshSeconds, mediaOpen) {
        if (!model.habits.autoRefresh || page == null || mediaOpen || model.archiveMode) return@LaunchedEffect
        while (true) {
            delay(model.habits.autoRefreshSeconds.coerceIn(15, 600) * 1000L)
            model.refresh(announce = false)
        }
    }
    LaunchedEffect(page?.num, model.resumePost, query) {
        val resume = model.resumePost ?: return@LaunchedEffect
        if (all.isEmpty() || query.isNotEmpty()) return@LaunchedEffect
        val index = closestPostIndex(all, resume)
        list.scrollToItem(index + 1)
        model.resumePost = null
    }
    LaunchedEffect(model.pendingScroll, page?.num, query) {
        val number = model.pendingScroll ?: return@LaunchedEffect
        if (query.isNotEmpty()) return@LaunchedEffect
        val index = ordinals[number] ?: return@LaunchedEffect
        list.scrollToItem(index)
        model.pendingScroll = null
    }
    LaunchedEffect(list) {
        snapshotFlow { list.firstVisibleItemIndex to list.isScrollInProgress }
            .distinctUntilChanged()
            .collectLatest { (_, scrolling) ->
                if (!scrolling) delay(600)
                if (!scrolling && model.threadQuery.isBlank() && model.resumePost == null && model.pendingScroll == null && !model.replyOpen && model.gallery == null && model.player == null) {
                    list.layoutInfo.visibleItemsInfo.firstNotNullOfOrNull { item -> item.key as? Int }
                        ?.let(model::noteVisible)
                    model.noteReadPosts(list.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? Int }.toSet())
                }
            }
    }
    Scaffold(
        containerColor = paint.background,
        topBar = {
            Column {
            Bar(
                title = page?.let { "/${it.board}/" } ?: "Тред",
                paint = paint,
                onRefresh = { model.refresh() },
                onBack = model::closeThread,
                leadingAction = {
                    if (page != null && !page.closed && !model.archiveMode) TextButton(onClick = model::openReply) {
                        Text("Ответить", color = paint.accent)
                    }
                },
            ) {
                IconButton(onClick = { more = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Меню") }
            }
            if (query.isEmpty() && (markedByMe.isNotEmpty() || (firstUnread != null && watch != null && watch.fresh > 0))) {
                FlowRow(
                    Modifier.fillMaxWidth().background(paint.background).padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (markedByMe.isNotEmpty()) {
                        TextButton(onClick = {
                            val currentIndex = (list.firstVisibleItemIndex - 1).coerceAtLeast(0)
                            if (returnPost == null) returnPost = posts.getOrNull(currentIndex)?.num
                            val next = posts.drop(currentIndex + 1).firstOrNull { it.num in markedByMe }
                                ?: posts.firstOrNull { it.num in markedByMe }
                            model.pendingScroll = next?.num
                        }) { Text("Ответы мне", color = paint.accent) }
                        if (returnPost != null) TextButton(onClick = {
                            model.pendingScroll = returnPost
                            returnPost = null
                        }) { Text("Вернуться", color = paint.accent) }
                    }
                    if (firstUnread != null && watch != null && watch.fresh > 0) {
                        TextButton(onClick = { model.pendingScroll = firstUnread.num }) {
                            Text("↓ ${watch.fresh} новых", color = paint.accent)
                        }
                    }
                }
                HorizontalDivider(color = paint.border)
            }
            }
        },
    ) { padding ->
        if (page == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                val error = model.threadError
                if (error == null) CircularProgressIndicator(color = paint.accent)
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error, color = paint.text)
                    TextButton(onClick = { model.refresh() }) { Text("Повторить") }
                }
            }
        } else {
            val threadBody: @Composable () -> Unit = {
                Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.fillMaxSize().background(threadSurface(paint)),
                    state = list,
                    contentPadding = PaddingValues(bottom = 64.dp),
                ) {
                    item {
                        ThreadReadingHeader(
                            page = page,
                            query = model.threadQuery,
                            onQuery = model::searchThread,
                            paint = paint,
                        )
                    }
                    items(posts, key = { it.num }, contentType = { if (it.files.isEmpty()) "text" else "media" }) { post ->
                        if (post.num == firstUnread?.num && query.isEmpty()) {
                            Text(
                                "Новые сообщения", color = paint.accent, fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                        if (model.isHidden(page.board, page.num, post.num)) {
                            Text(
                                "Пост скрыт",
                                color = paint.secondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).clickable {
                                    model.toggleHidden(page.board, page.num, post.num)
                                },
                            )
                        } else {
                            Column {
                                val mine = post.num in ownIds
                                PostRow(
                                    post, paint, page, model,
                                    answers = answers[post.num].orEmpty(),
                                    index = ordinals.getValue(post.num),
                                    mine = mine,
                                    marked = mine || post.num in markedByMe,
                                    onMenu = { menu = post },
                                )
                                HorizontalDivider(color = paint.border, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
                ThreadFastScroll(
                    list = list,
                    itemCount = posts.size + 1,
                    accent = paint.accent,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
                }
            }
            Box(Modifier.padding(padding)) {
                RefreshGestureBox(list, model.habits.swipeRefresh && !mediaOpen && !model.replyOpen, model.loading, paint, model::refresh) { threadBody() }
                if (list.canScrollForward) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 24.dp, bottom = 8.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(paint.text)
                            .clickable {
                                if (posts.isNotEmpty()) scope.launch {
                                    list.animateScrollToItem(posts.size)
                                    list.animateScrollBy(bottomSpace)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "В конец треда", tint = paint.background, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
    menu?.let { post ->
        val open = page
        ChoiceDialog(
            title = "Пост ${post.num}",
                    paint = paint,
            lines = listOf("Ответить", "Ответить с цитатой", "Копировать", "Сохранить", "Поделиться", "Скрыть",
                if ("${page?.board}/${page?.num}/${post.num}" in model.bookmarks) "Убрать закладку" else "Закладка на пост"),
            onPick = { index ->
                when (index) {
                    0 -> model.replyToPost(post, false)
                    1 -> model.replyToPost(post, true)
                    2 -> {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("post", HtmlText.plain(post.comment)))
                        model.message = "Текст скопирован"
                    }
                    3 -> {
                        val urls = post.files.mapNotNull { it.fullUrl }
                        scope.launch {
                            model.message = Saves.savePost(context, (context.applicationContext as ChchApp).api, urls)
                        }
                    }
                    4 -> {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, HtmlText.plain(post.comment).ifBlank { "Пост ${post.num}" })
                        }, "Поделиться"))
                    }
                    5 -> if (open != null) model.toggleHidden(open.board, open.num, post.num)
                    6 -> model.toggleBookmark(post.num)
                }
                menu = null
            },
            onDismiss = { menu = null },
        )
    }
    if (more && page != null) {
        ChoiceDialog(
            title = "Тред ${page.num}",
            paint = paint,
            lines = listOf(
                if (model.isFavorite(page.board, page.num)) "Убрать из избранного" else "В избранное",
                if (model.isWatching(page.board, page.num)) "Не следить" else "Следить",
                "Поделиться",
                "Открыть в браузере",
                "Доски",
                "Избранное",
                "Слежу",
                "История",
                "Поиск",
                "Настройки",
                "Отметить все прочитанными",
                "Сохранить для чтения",
                "Вложения треда",
            ),
            onPick = { index ->
                val open = page
                when (index) {
                    0 -> if (model.isFavorite(open.board, open.num)) model.removeFavorite(open.board, open.num)
                    else model.keepFavorite(open.board, open.num, open.title, open.posts.firstOrNull()?.files?.firstOrNull()?.thumbUrl.orEmpty(), "thumbs")
                    1 -> model.toggleWatch(open)
                    2 -> context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, threadAddress(open.board, open.num))
                    }, "Поделиться"))
                    3 -> browse(context, threadAddress(open.board, open.num))
                    4 -> {
                        model.closeThread()
                        model.openBoards()
                    }
                    5 -> {
                        model.closeThread()
                        model.tab = Tab.Favorites
                    }
                    6 -> {
                        model.closeThread()
                        model.tab = Tab.Watching
                    }
                    7 -> {
                        model.closeThread()
                        model.tab = Tab.History
                    }
                    8 -> {
                        model.closeThread()
                        model.tab = Tab.Search
                    }
                    9 -> {
                        model.closeThread()
                        model.tab = Tab.Settings
                    }
                    10 -> model.markAllRead()
                    11 -> saveArchive = true
                    12 -> mediaGrid = true
                }
                more = false
            },
            onDismiss = { more = false },
        )
    }
    if (saveArchive) {
        ChoiceDialog(
            title = "Сохранить для чтения",
            paint = paint,
            lines = listOf("Только текст", "Текст и картинки"),
            onPick = { index ->
                model.saveArchive(index == 1)
                saveArchive = false
            },
            onDismiss = { saveArchive = false },
        )
    }
    if (mediaGrid && page != null) {
        val files = remember(page.posts) { page.posts.flatMap { it.files }.filter { it.isImage || it.isVideo } }
        Dialog(onDismissRequest = { mediaGrid = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(Modifier.fillMaxSize().background(paint.background).safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { mediaGrid = false }) { Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = paint.text) }
                    Text("Вложения · ${files.size}", color = paint.text, fontSize = 18.sp)
                }
                if (files.isEmpty()) EmptyHint("В треде нет изображений и видео.", paint)
                else LazyVerticalGrid(columns = GridCells.Adaptive(104.dp), contentPadding = PaddingValues(8.dp)) {
                    gridItems(files) { file ->
                        Box(Modifier.padding(4.dp).aspectRatio(1f).clickable {
                            mediaGrid = false
                            model.openGallery(file, files)
                        }) {
                            val saved = remember(model.archiveMode, page.board, page.num, file.fullUrl) {
                                if (model.archiveMode) Archive.image(context, page.board, page.num, file.fullUrl) else null
                            }
                            ThumbImage(saved ?: file.thumbUrl ?: file.fullUrl, if (file.isVideo) "Ролик" else "Картинка", 104.dp, Modifier.fillMaxSize())
                            if (file.isVideo) Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogRow(
    thread: CatalogThread,
    paint: Paint,
    model: ChchModel,
    list: LazyListState,
    collapsed: Boolean,
    context: android.content.Context,
    onMenu: () -> Unit,
) {
    val title = thread.post.subject.ifBlank { HtmlText.excerpt(thread.post.comment, 90) }.ifBlank { "Тред ${thread.post.num}" }
    val cover = thread.post.files.firstOrNull()
    val preview = remember(thread.post.comment, title) {
        HtmlText.excerpt(thread.post.comment, 120).takeIf { it.isNotEmpty() && it != title }.orEmpty()
    }
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    model.rememberBoardPlace(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
                    model.openThread(model.boardId, thread.post.num)
                },
                onLongClick = onMenu,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        if (!collapsed && model.habits.loadThumbs && cover != null) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { openMedia(model, cover, thread.post.files, context) },
            ) {
                ThumbImage(cover.thumbUrl ?: cover.fullUrl, "Превью", 56.dp, Modifier.fillMaxSize())
                if (cover.isVideo || cover.isAudio) {
                    Icon(Icons.Outlined.PlayArrow, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                }
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = paint.text, maxLines = 2, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (!collapsed && preview.isNotEmpty()) {
                Text(
                    preview,
                    color = paint.secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Text(
                "${thread.postsCount} постов · ${thread.filesCount} файлов",
                color = paint.secondary,
                maxLines = 1,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun ThreadFastScroll(
    list: LazyListState,
    itemCount: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val progress = remember {
        derivedStateOf {
            val total = list.layoutInfo.totalItemsCount.coerceAtLeast(1)
            if (total <= 1) 0f
            else (list.firstVisibleItemIndex.toFloat() / (total - 1).toFloat()).coerceIn(0f, 1f)
        }
    }
    var dragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    if (itemCount < 12) return
    BoxWithConstraints(
        modifier
            .fillMaxHeight()
            .width(20.dp),
    ) {
        val thumbHeight = 44.dp
        val travel = (maxHeight - thumbHeight).coerceAtLeast(0.dp)
        val travelPx = with(LocalDensity.current) { travel.toPx() }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(end = 2.dp)
                .offset {
                    val fraction = if (dragging) dragProgress else progress.value
                    IntOffset(0, (travelPx * fraction).roundToInt())
                }
                .width(16.dp)
                .height(thumbHeight)
                .drawBehind {
                    val width = (if (dragging) 6.dp else 4.dp).toPx()
                    drawRoundRect(
                        color = accent.copy(alpha = if (dragging) 0.95f else 0.45f),
                        topLeft = Offset(size.width - width, 0f),
                        size = androidx.compose.ui.geometry.Size(width, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(width / 2f),
                    )
                }
                .pointerInput(list, itemCount, travelPx) {
                    var requestedIndex = -1
                    detectVerticalDragGestures(
                        onDragStart = {
                            requestedIndex = -1
                            dragging = true
                            dragProgress = progress.value
                        },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val next = if (travelPx <= 0f) 0f else (dragProgress + dragAmount / travelPx).coerceIn(0f, 1f)
                            dragProgress = next
                            val index = (next * (itemCount - 1)).roundToInt()
                            if (index != requestedIndex) {
                                requestedIndex = index
                                list.requestScrollToItem(index)
                            }
                        },
                    )
                },
        )
    }
}

private fun openPostFile(model: ChchModel, page: ThreadPage, file: RemoteFile, context: android.content.Context) {
    openMedia(model, file, page.posts.flatMap { it.files }, context)
}

private fun openMedia(model: ChchModel, file: RemoteFile, files: List<RemoteFile>, context: android.content.Context) {
    val url = file.fullUrl
    if (url == null) {
        model.message = "Файл недоступен"
        return
    }
    when {
        file.isImage || (file.isVideo && !model.habits.externalVideo) -> model.openGallery(file, files)
        (file.isVideo || file.isAudio) && !model.habits.externalVideo -> model.player = file
        else -> browse(context, url)
    }
}

@Composable
private fun PostRow(
    post: Post,
    paint: Paint,
    page: ThreadPage,
    model: ChchModel,
    answers: List<Int> = emptyList(),
    index: Int = 0,
    mine: Boolean = false,
    marked: Boolean = false,
    onMenu: () -> Unit,
) {
    val context = LocalContext.current
    val who = if (model.habits.showNames) post.name else ""
    val whenText = if (model.habits.showDates) clock(post.stamp, post.date, model.habits.localTime) else ""
    val fill = postFill(post, model, paint, marked)
    val threadTitle = page.title.takeIf { post.num == page.num && it.isNotBlank() }
    val showSubject = post.subject.isNotBlank() &&
        (threadTitle == null || !matchesThreadTitle(post.subject, threadTitle))
    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                if (fill != Color.Unspecified) drawRect(fill)
            }
            .combinedClickable(onClick = {}, onLongClick = onMenu),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(
                start = if (marked) 20.dp else 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp,
            ),
        ) {
            ReadingPostMeta(post, paint, model, index, who, whenText)
            val files = if (model.habits.loadThumbs) post.files.take(8) else emptyList()
            if (files.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    files.forEach { file -> PostThumb(file, 64.dp, paint, model) { openPostFile(model, page, file, context) } }
                }
            }
            if (showSubject) {
                Text(post.subject, color = paint.title, fontWeight = FontWeight.SemiBold, maxLines = 2, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
            }
            ReaderPostBody(post, paint, model, threadTitle)
            if (answers.isNotEmpty()) AnswerLine(answers, paint) { model.followReply(it) }
        }
        PostEdge(mine = mine, reply = marked && !mine, modifier = Modifier.matchParentSize())
    }
}

private val titleWhitespace = Regex("[\\s\\p{Z}]+")

private fun matchesThreadTitle(text: String, title: String): Boolean =
    text.replace(titleWhitespace, " ").trim()
        .equals(title.replace(titleWhitespace, " ").trim(), ignoreCase = true)

private val markColor = Color(0xFFC3672A)

private fun threadSurface(paint: Paint): Color =
    if (paint.classic) Color.White.copy(alpha = 0.05f).compositeOver(paint.card) else paint.card

private fun postFill(post: Post, model: ChchModel, paint: Paint, marked: Boolean): Color {
    val wash = when {
        post.num in model.freshIds -> paint.accent.copy(alpha = 0.16f)
        post.num in model.ownIds -> markColor.copy(alpha = 0.24f)
        marked -> markColor.copy(alpha = 0.14f)
        post.num in model.aimedIds -> markColor.copy(alpha = 0.18f)
        else -> return Color.Unspecified
    }
    return wash.compositeOver(threadSurface(paint))
}

@Composable
private fun PostEdge(mine: Boolean, reply: Boolean, modifier: Modifier = Modifier) {
    if (!mine && !reply) return
    val density = LocalDensity.current
    val dash = remember(density) {
        with(density) { PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx())) }
    }
    Canvas(modifier) {
        if (mine) {
            drawRect(markColor, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height))
        } else {
            drawLine(
                color = markColor,
                start = Offset(2.dp.toPx(), 0f),
                end = Offset(2.dp.toPx(), size.height),
                strokeWidth = 3.dp.toPx(),
                pathEffect = dash,
            )
        }
    }
}

@Composable
private fun PostThumb(file: RemoteFile, side: androidx.compose.ui.unit.Dp, paint: Paint, model: ChchModel, onOpen: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menu by remember(file) { mutableStateOf(false) }
    Box(Modifier.size(side).combinedClickable(onClick = onOpen, onLongClick = { menu = true }), contentAlignment = Alignment.Center) {
        val saved = remember(model.archiveMode, model.thread?.board, model.thread?.num, file.fullUrl) {
            model.thread?.takeIf { model.archiveMode }?.let { Archive.image(context, it.board, it.num, file.fullUrl) }
        }
        if (file.isVideo) ThumbImage(file.thumbUrl ?: file.fullUrl, "Ролик", side, Modifier.fillMaxSize())
        else ThumbImage(saved ?: file.thumbUrl ?: file.fullUrl, "Картинка", side, Modifier.fillMaxSize())
        if (file.isVideo || file.isAudio) Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White)
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = paint.background) {
            Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(enabled = file.fullUrl != null, onClick = {
                    menu = false
                    file.fullUrl?.let { url ->
                        scope.launch {
                            val api = (context.applicationContext as ChchApp).api
                            model.message = if (saved == null) Saves.saveOne(context, api, url)
                            else Saves.saveLocal(context, api, url, saved, null)
                        }
                    }
                }) { Icon(Icons.Filled.Download, contentDescription = "Скачать", tint = paint.text) }
                IconButton(enabled = file.fullUrl != null, onClick = {
                    menu = false
                    scope.launch {
                        try {
                            shareFile(context, (context.applicationContext as ChchApp).api, file, DownloadControl(), saved)
                        } catch (error: java.io.IOException) {
                            model.message = "Не удалось подготовить файл"
                        }
                    }
                }) { Icon(Icons.Filled.Share, contentDescription = "Поделиться", tint = paint.text) }
                if (file.isImage) IconButton(enabled = file.fullUrl != null, onClick = {
                    menu = false
                    file.fullUrl?.let { url ->
                        browse(context, "https://www.google.com/searchbyimage?image_url=" + Uri.encode(url))
                    }
                }) { Icon(Icons.Outlined.Search, contentDescription = "Найти по картинке", tint = paint.text) }
            }
        }
    }
}

@Composable
private fun AnswerLine(answers: List<Int>, paint: Paint, onOpen: (Int) -> Unit) {
    val current by rememberUpdatedState(onOpen)
    val links = remember(answers, paint.accent) {
        buildAnnotatedString {
            answers.forEachIndexed { index, number ->
                withLink(
                    LinkAnnotation.Clickable(
                        "answer-$number",
                        TextLinkStyles(SpanStyle(color = paint.accent, fontWeight = FontWeight.Medium)),
                    ) { current(number) },
                ) { append(">>$number") }
                if (index != answers.lastIndex) append("  ")
            }
        }
    }
    Row(
        Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Ответы", color = paint.secondary, fontSize = 11.sp, modifier = Modifier.alignByBaseline())
        Text(links, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.alignByBaseline())
    }
}

@Composable
private fun ReaderPostBody(post: Post, paint: Paint, model: ChchModel, threadTitle: String?) {
    val cut = model.habits.cutPosts
    var expanded by androidx.compose.runtime.saveable.rememberSaveable(post.num, cut) { mutableStateOf(false) }
    var overflow by remember(post.comment, cut) { mutableStateOf(false) }
    val clipped = cut > 0 && !expanded
    PostBody(
        post.comment, paint, model.habits.textSp,
        maxBodyHeight = if (clipped) cut.dp else Dp.Unspecified,
        repeatedTitle = threadTitle,
        onOverflow = { hasOverflow -> if (clipped) overflow = hasOverflow },
        onReply = model::followReply,
    )
    if (clipped && overflow) TextButton(onClick = { expanded = true }) { Text("Дальше", color = paint.accent) }
}

@Composable
private fun PostBody(
    html: String, paint: Paint, size: Int,
    maxBodyHeight: Dp = Dp.Unspecified,
    repeatedTitle: String? = null,
    onOverflow: (Boolean) -> Unit = {},
    onReply: (Int) -> Unit,
) {
    val pieces = remember(html) { HtmlText.pieces(html, '\u2029') }
    val repeatsTitle = remember(pieces, repeatedTitle) {
        repeatedTitle != null && pieces.all { it is Piece.Text && !it.quote } &&
            matchesThreadTitle(pieces.joinToString("") { (it as Piece.Text).value }, repeatedTitle)
    }
    if (repeatsTitle || pieces.isEmpty()) return

    var revealed by remember(html) { mutableStateOf(setOf<Int>()) }
    val context = LocalContext.current
    val currentReply by rememberUpdatedState(onReply)
    val (lead, rest) = remember(pieces) { splitLeadQuote(pieces) }
    fun annotate(source: List<Piece>, quoteBlock: Boolean = false) = buildAnnotatedString {
        source.forEach { piece ->
            when (piece) {
                is Piece.Text -> withStyle(
                    SpanStyle(
                        color = if (piece.quote) paint.quote else paint.text,
                        fontWeight = if (piece.bold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (piece.italic) FontStyle.Italic else FontStyle.Normal,
                    ),
                ) { append(if (quoteBlock) piece.value.replace('\u2029', '\n') else piece.value) }
                is Piece.Reply -> withLink(
                    LinkAnnotation.Clickable(
                        "reply-${piece.number}",
                        TextLinkStyles(SpanStyle(color = paint.accent, fontWeight = FontWeight.Medium)),
                    ) { currentReply(piece.number) },
                ) { append(piece.label) }
                is Piece.External -> withLink(
                    LinkAnnotation.Clickable(
                        piece.url,
                        TextLinkStyles(SpanStyle(color = paint.accent)),
                    ) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(piece.url)))
                    },
                ) { append(piece.label) }
                is Piece.Spoiler -> if (piece.id in revealed) {
                    withStyle(SpanStyle(color = paint.text)) { append(piece.value) }
                } else {
                    withLink(
                        LinkAnnotation.Clickable(
                            "spoiler-${piece.id}",
                            TextLinkStyles(SpanStyle(color = paint.spoilerText, background = paint.spoiler)),
                        ) { revealed = revealed + piece.id },
                    ) { append("спойлер") }
                }
            }
        }
    }
    val leadText = remember(lead, paint, revealed, context) {
        val text = annotate(lead, quoteBlock = true)
        text.subSequence(0, text.text.trimEnd().length)
    }
    val paragraphGap = with(LocalDensity.current) { 6.dp.toSp() }
    val bodyText = remember(rest, lead, paint, revealed, context, paragraphGap) {
        val text = annotate(rest)
        val start = if (lead.isEmpty()) 0 else text.length - text.text.trimStart().length
        text.subSequence(start, text.length).withPostParagraphSpacing(paragraphGap)
    }
    Column(Modifier.padding(top = 8.dp)) {
        if (lead.isNotEmpty()) {
            Text(
                leadText,
                color = paint.secondary,
                fontSize = (size - 1).coerceAtLeast(12).sp,
                lineHeight = ((size - 1).coerceAtLeast(12) * 1.4f).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val stripe = 2.dp.toPx()
                        drawRect(
                            color = paint.accent,
                            topLeft = Offset.Zero,
                            size = androidx.compose.ui.geometry.Size(stripe, this.size.height),
                        )
                    }
                    .padding(start = 10.dp, top = 6.dp, bottom = 6.dp),
            )
        }
        if (bodyText.isNotEmpty()) {
            Text(
                bodyText,
                color = paint.text,
                fontSize = size.sp,
                lineHeight = (size * 1.5f).sp,
                overflow = if (maxBodyHeight == Dp.Unspecified) TextOverflow.Clip else TextOverflow.Ellipsis,
                onTextLayout = { if (maxBodyHeight != Dp.Unspecified) onOverflow(it.hasVisualOverflow) },
                modifier = Modifier
                    .padding(top = if (lead.isNotEmpty()) 8.dp else 0.dp)
                    .heightIn(max = maxBodyHeight),
            )
        }
    }
}

private val postParagraphBreak = Regex("(?:\\n[ \\t]*\\n|\u2029)[ \\t\\n\u2029]*")

private fun AnnotatedString.withPostParagraphSpacing(gap: TextUnit): AnnotatedString {
    val first = postParagraphBreak.find(text) ?: return this
    return buildAnnotatedString {
        var start = 0
        for (paragraphBreak in generateSequence(first) { it.next() }) {
            val end = paragraphBreak.range.first
            val next = paragraphBreak.range.last + 1
            if (start < end) {
                append(this@withPostParagraphSpacing, start, end)
                if (next < this@withPostParagraphSpacing.length) {
                    // A paragraph style starts a new line in Compose. Keep the spacer itself short.
                    withStyle(ParagraphStyle(lineHeight = gap)) {
                        withStyle(SpanStyle(fontSize = 1.sp)) { append(' ') }
                    }
                }
            }
            start = next
        }
        append(this@withPostParagraphSpacing, start, this@withPostParagraphSpacing.length)
    }
}

private fun splitLeadQuote(pieces: List<Piece>): Pair<List<Piece>, List<Piece>> {
    var end = 0
    while (end < pieces.size) {
        when (val piece = pieces[end]) {
            is Piece.Reply -> end += 1
            is Piece.Text -> {
                val blank = piece.value.isBlank()
                if (piece.quote || blank) end += 1 else break
            }
            else -> break
        }
    }
    if (end == 0) return emptyList<Piece>() to pieces
    val lead = pieces.take(end)
    val meaningful = lead.any { piece ->
        piece is Piece.Reply || (piece is Piece.Text && piece.quote && piece.value.isNotBlank())
    }
    if (!meaningful) return emptyList<Piece>() to pieces
    return lead to pieces.drop(end)
}

@Composable
private fun ReadingPostMeta(
    post: Post,
    paint: Paint,
    model: ChchModel,
    index: Int,
    who: String,
    whenText: String,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                who.ifBlank { if (model.habits.showNames) "Аноним" else "#$index" },
                color = paint.text,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (post.op) Text(" OP", color = paint.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            if (post.sage) Text(" SAGE", color = paint.sage, fontSize = 11.sp)
            if (model.habits.showIcons && post.icon.isNotEmpty()) {
                ThumbImage(Dvach.url(post.icon), "Иконка поста", 14.dp, Modifier.size(14.dp).padding(start = 4.dp))
            }
        }
        val right = remember(post.num, whenText) {
            buildString {
                append("№${post.num}")
                if (whenText.isNotEmpty()) append(" · ").append(whenText)
            }
        }
        Text(
            right,
            color = paint.secondary,
            fontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier
                .clickable { model.replyToPost(post, false) }
                .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
        )
    }
}

@Composable
private fun ThreadReadingHeader(
    page: ThreadPage,
    query: String,
    onQuery: (String) -> Unit,
    paint: Paint,
) {
    var open by remember(page.num) { mutableStateOf(query.isNotEmpty()) }
    if (open || query.isNotEmpty()) {
        OutlinedTextField(
            query,
            {
                onQuery(it)
                if (it.isNotEmpty()) open = true
            },
            placeholder = { Text("Поиск в треде", color = paint.secondary) },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = {
                    onQuery("")
                    open = false
                }) { Icon(Icons.Filled.Close, contentDescription = "Закрыть поиск", tint = paint.secondary) }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        )
    } else {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(page.title.ifBlank { "Тред ${page.num}" }, color = paint.text, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("/${page.board}/ · тред №${page.num}", color = paint.secondary, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
            }
            Row(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { open = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Поиск", color = paint.accent, fontSize = 12.sp)
                Icon(Icons.Outlined.Search, contentDescription = null, tint = paint.accent, modifier = Modifier.size(16.dp).padding(start = 4.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(paint.border.copy(alpha = 0.7f)))
    }
}

@Composable
private fun FormatWord(title: String, paint: Paint) {
    val style = when (title) {
        "жирный" -> SpanStyle(fontWeight = FontWeight.Bold, color = paint.accent)
        "курсив" -> SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = paint.accent)
        "подчеркнутый" -> SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline, color = paint.accent)
        "зачеркнутый" -> SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough, color = paint.accent)
        "спойлер" -> SpanStyle(color = Color.White.copy(alpha = 0.25f), background = Color.Black)
        else -> SpanStyle(color = paint.accent)
    }
    Text(buildAnnotatedString { withStyle(style) { append(if (title == "цитата") "> цитата" else title) } })
}

@Composable
private fun CaptchaDesk(model: ChchModel, paint: Paint, onClose: () -> Unit) {
    val puzzle = model.captcha
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(paint.background), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = 682.dp).fillMaxWidth().fillMaxHeight().padding(21.dp)) {
                val written = model.draft.trim()
                val gap = 8.dp
                val draftMax = if (written.isEmpty()) 0.dp else minOf(88.dp, maxHeight * 0.16f)
                val side = 56.dp
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().height(44.dp)) {
                        Text("Капча", color = paint.text, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Center))
                        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) {
                            Text("Отмена", color = paint.accent)
                        }
                    }
                    model.replyError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (written.isNotEmpty()) {
                        Text(
                            written,
                            color = paint.text,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = draftMax)
                                .verticalScroll(rememberScrollState())
                                .background(paint.card, RoundedCornerShape(16.dp))
                                .border(1.dp, paint.border, RoundedCornerShape(16.dp))
                                .padding(13.dp),
                        )
                    }
                    model.captchaError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (puzzle == null) {
                        if (model.captchaBusy) {
                            CircularProgressIndicator(
                                color = paint.accent,
                                modifier = Modifier.padding(vertical = 12.dp).size(28.dp),
                            )
                            Text("Загружаю капчу", color = paint.secondary, fontSize = 13.sp)
                        } else {
                            TextButton(onClick = model::loadCaptcha) { Text("Загрузить капчу снова") }
                        }
                        return@Column
                    }
                    Column(
                        Modifier.fillMaxWidth().clickable(
                            enabled = !model.captchaBusy,
                            role = Role.Button,
                            onClick = model::loadCaptcha,
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AsyncImage(
                            model = remember(puzzle.image) { captchaData(puzzle.image) },
                            contentDescription = "Задание",
                            modifier = Modifier.fillMaxWidth().aspectRatio(remember(puzzle.image) { captchaRatio(puzzle.image) }),
                            contentScale = ContentScale.Fit,
                        )
                        Text(
                            "Обновить капчу",
                            color = paint.accent,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                    if (model.captchaPicks.isEmpty()) {
                        Text("Нажми такой же значок", color = paint.secondary)
                    } else {
                        Text("Выбран", color = paint.text, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            model.captchaPicks.forEach { icon ->
                                AsyncImage(
                                    model = remember(icon) { captchaData(icon) },
                                    contentDescription = "Выбранный значок",
                                    modifier = Modifier.size(48.dp).background(Color.White, RoundedCornerShape(8.dp)).border(3.dp, paint.accent, RoundedCornerShape(8.dp)).padding(4.dp),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        puzzle.keyboard.forEachIndexed { index, item ->
                            Box(
                                Modifier
                                    .size(side)
                                    .background(Color.White, RoundedCornerShape(8.dp))
                                    .clickable(enabled = !model.captchaBusy) { model.clickEmoji(index) }
                                    .padding(4.dp),
                            ) {
                                AsyncImage(
                                    model = remember(item) { captchaData(item) },
                                    contentDescription = "Значок ${index + 1}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CaptchaSlot(data: Any?, side: Dp, marked: Boolean, caption: String, paint: Paint) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(side)
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(if (marked) 4.dp else 1.5.dp, if (marked) paint.accent else paint.border, RoundedCornerShape(16.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (data != null) {
                AsyncImage(model = data, contentDescription = caption, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
            if (marked) {
                Icon(Icons.Filled.Check, contentDescription = "Выбран", tint = paint.accent, modifier = Modifier.align(Alignment.TopEnd).size(22.dp))
            }
        }
        Text(caption, color = if (marked) paint.accent else paint.secondary, fontWeight = if (marked) FontWeight.SemiBold else FontWeight.Normal, fontSize = 12.sp)
    }
}

@Composable
private fun PeekCard(model: ChchModel, paint: Paint, post: Post, answers: List<Int>) {
    BackHandler {
        if (model.peekStack.isEmpty()) model.closePeek() else model.peekBack()
    }
    val who = if (model.habits.showNames) post.name.ifBlank { "Аноним" } else "Аноним"
    val whenText = if (model.habits.showDates) clock(post.stamp, post.date, model.habits.localTime) else ""
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.32f))
            .clickable { model.closePeek() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(horizontal = 12.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .background(paint.background)
                .border(1.dp, paint.border)
                .clickable { },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(who, color = paint.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        buildString {
                            append("№${post.num}")
                            if (whenText.isNotEmpty()) append(" · ").append(whenText)
                        },
                        color = paint.secondary,
                        fontSize = 12.sp,
                    )
                }
                PostBody(post.comment, paint, model.habits.textSp) { model.followReply(it) }
                if (answers.isNotEmpty()) {
                    AnswerLine(answers, paint) { model.followReply(it) }
                }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            if (model.peekStack.isNotEmpty()) {
                Text(
                    "Назад",
                    color = paint.accent,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { model.peekBack() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            }
            Text(
                "Ответить",
                color = paint.accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        model.closePeek()
                        model.replyToPost(post, false)
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "С цитатой",
                color = paint.accent,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        model.closePeek()
                        model.replyToPost(post, true)
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Закрыть",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { model.closePeek() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun ReplySheet(model: ChchModel, paint: Paint) {
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { model.attach(it) }
    var field by remember { mutableStateOf(TextFieldValue(model.draft)) }
    var captchaDesk by rememberSaveable { mutableStateOf(false) }
    val board = model.thread?.board ?: model.boardId
    val draftKept = model.draft.isNotBlank() || model.attachments.isNotEmpty() || model.sage
    LaunchedEffect(model.draft) {
        if (field.text != model.draft) field = TextFieldValue(model.draft, TextRange(model.draft.length))
    }
    LaunchedEffect(model.solved) {
        if (model.solved != null) captchaDesk = false
    }
    fun applyMark(mark: String) {
        val next = wrapSelection(field, mark)
        field = next
        model.draft = next.text
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Ответ в /$board/",
                color = paint.text,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = model::closeReply) { Text("Закрыть", color = paint.accent) }
        }
        Row(
            Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MarkupChip("B", paint, FontWeight.Bold) { applyMark("b") }
            MarkupChip("I", paint, italic = true) { applyMark("i") }
            MarkupChip("U", paint, underline = true) { applyMark("u") }
            MarkupChip("S", paint, strike = true) { applyMark("s") }
            MarkupChip("spoiler", paint) { applyMark("spoiler") }
            MarkupChip(">", paint) { applyMark("цитата") }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = { pick.launch(arrayOf("image/*", "video/*")) },
                enabled = !model.sending && !model.attaching && model.attachments.size < 4,
                modifier = Modifier.size(36.dp),
            ) { Icon(Icons.Filled.AttachFile, contentDescription = "Прикрепить", tint = paint.accent, modifier = Modifier.size(20.dp)) }
            Text(
                "Sage",
                color = if (model.sage) paint.accent else paint.secondary,
                fontSize = 13.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { model.sage = !model.sage }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
        OutlinedTextField(
            field,
            {
                field = it
                model.draft = it.text
            },
            placeholder = { Text("Текст поста", color = paint.secondary) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().weight(1f),
            minLines = 6,
        )
        if (model.attachments.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                model.attachments.forEach { attachment ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .border(1.dp, paint.border, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("▧", color = paint.secondary, fontSize = 13.sp)
                        if (attachment.mime.startsWith("image/")) {
                            AsyncImage(
                                model = attachment.file,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 8.dp).size(28.dp).clip(RoundedCornerShape(4.dp)),
                            )
                        }
                        Text(
                            attachment.name,
                            color = paint.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        )
                        Text(
                            "×",
                            color = paint.secondary,
                            modifier = Modifier.clickable(enabled = !model.sending) { model.removeAttachment(attachment) }.padding(4.dp),
                        )
                    }
                }
            }
        }
        if (model.attaching) Text("Подготавливаю вложения", color = paint.secondary, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        (model.replyError ?: model.message)?.let { note ->
            Text(
                note,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .drawBehind {
                    drawLine(
                        color = paint.border,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Капча", color = paint.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
            when {
                model.solved != null -> Text("Готово", color = paint.accent, fontSize = 13.sp)
                model.captchaBusy -> Text("Загрузка…", color = paint.secondary, fontSize = 13.sp)
                model.captcha != null -> Text(
                    "Выбрать значки ›",
                    color = paint.accent,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { captchaDesk = true },
                )
                else -> Text(
                    if (model.captchaError != null) "Повторить ›" else "Загрузить ›",
                    color = paint.accent,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable(enabled = !model.sending) { model.loadCaptcha() },
                )
            }
        }
        model.captchaError?.takeIf { model.captcha == null }?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (draftKept) "Черновик сохранен" else "",
                color = paint.secondary,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    model.send()
                    if (model.replyError == "Сначала пройдите капчу") captchaDesk = true
                },
                enabled = !model.sending && !model.attaching && !model.captchaBusy,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = paint.accent,
                    contentColor = Color.White,
                    disabledContainerColor = paint.accent.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.8f),
                ),
                modifier = Modifier.height(40.dp),
            ) {
                if (model.sent) Icon(Icons.Filled.Check, contentDescription = "Отправлено")
                else Text(if (model.sending) "Отправляю" else "Отправить")
            }
        }
        if (captchaDesk && model.solved == null) {
            CaptchaDesk(model, paint) { captchaDesk = false }
        }
    }
}

@Composable
private fun MarkupChip(
    label: String,
    paint: Paint,
    weight: FontWeight = FontWeight.Medium,
    italic: Boolean = false,
    underline: Boolean = false,
    strike: Boolean = false,
    onClick: () -> Unit,
) {
    Text(
        label,
        color = paint.accent,
        fontSize = 13.sp,
        fontWeight = weight,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = when {
            underline && strike -> androidx.compose.ui.text.style.TextDecoration.Underline + androidx.compose.ui.text.style.TextDecoration.LineThrough
            underline -> androidx.compose.ui.text.style.TextDecoration.Underline
            strike -> androidx.compose.ui.text.style.TextDecoration.LineThrough
            else -> null
        },
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

private fun captchaData(image: String): Any {
    if (image.startsWith("http") || image.startsWith("/")) return Dvach.url(image).orEmpty()
    val raw = image.substringAfter("base64,", image)
    return runCatching { android.util.Base64.decode(raw, android.util.Base64.DEFAULT) }.getOrDefault(ByteArray(0))
}

private fun captchaRatio(image: String): Float {
    val bytes = captchaData(image) as? ByteArray ?: return 3f
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return 3f
    return bounds.outWidth.toFloat() / bounds.outHeight.toFloat()
}

@Composable
private fun GalleryScreen(model: ChchModel, paint: Paint) {
    val files = model.gallery.orEmpty()
    val pager = rememberPagerState(model.galleryIndex) { files.size }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pictureMenu by remember { mutableStateOf(false) }
    var transfer by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var sharing by remember { mutableStateOf<DownloadControl?>(null) }
    DisposableEffect(Unit) { onDispose { sharing?.cancel() } }
    var zoomed by remember { mutableStateOf(false) }
    var sound by remember { mutableStateOf(!model.habits.muteVideo) }
    var loading by remember { mutableStateOf(false) }
    val current = files.getOrNull(pager.currentPage)
    val savedCurrent = remember(model.archiveMode, model.thread?.board, model.thread?.num, current?.fullUrl) {
        model.thread?.takeIf { model.archiveMode }?.let { Archive.image(context, it.board, it.num, current?.fullUrl) }
    }
    LaunchedEffect(pager.currentPage) {
        zoomed = false
        sound = !model.habits.muteVideo
        loading = current?.isImage == true
    }
    var dismissPull by remember { mutableFloatStateOf(0f) }
    val dismissDrag = rememberDraggableState { delta -> dismissPull += delta }
    BackHandler { model.gallery = null }
    Column(
        Modifier
            .fillMaxSize()
            .offset { IntOffset(0, dismissPull.roundToInt()) }
            .background(Color.Black.copy(alpha = (1f - abs(dismissPull) / 700f).coerceIn(0.35f, 1f)))
            .safeDrawingPadding(),
    ) {
        if (loading || sharing != null) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = paint.accent,
                trackColor = Color.White.copy(alpha = 0.15f),
            )
        } else {
            Spacer(Modifier.fillMaxWidth().height(2.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { model.gallery = null }) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = Color.White)
            }
            Spacer(Modifier.weight(1f))
            if (current?.isVideo == true) {
                IconButton(onClick = { sound = !sound }) {
                    Icon(
                        if (sound) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = if (sound) "Выключить звук" else "Включить звук",
                        tint = Color.White,
                    )
                }
            }
            IconButton(enabled = sharing == null && current != null, onClick = {
                val file = current ?: return@IconButton
                val control = DownloadControl()
                sharing = control
                transfer = 0L to -1L
                scope.launch {
                    try {
                        shareFile(context, (context.applicationContext as ChchApp).api, file, control, savedCurrent) { done, total ->
                            transfer = done to total
                        }
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (error: java.io.IOException) {
                        val message = if (error.message == "Canceled") "Загрузка отменена" else "Не удалось подготовить файл"
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    } finally {
                        transfer = null
                        sharing = null
                    }
                }
            }) { Icon(Icons.Filled.Share, contentDescription = "Поделиться", tint = Color.White) }
            DownloadAction(current?.fullUrl, paint, savedCurrent)
            IconButton(onClick = { pictureMenu = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Меню", tint = Color.White)
            }
        }
        HorizontalPager(
            pager,
            Modifier.weight(1f).draggable(
                state = dismissDrag,
                orientation = Orientation.Vertical,
                enabled = !zoomed && current?.isVideo != true,
                onDragStopped = {
                    if (abs(dismissPull) > 140f) model.gallery = null
                    else {
                        val from = dismissPull
                        scope.launch { animate(from, 0f) { value, _ -> dismissPull = value } }
                    }
                },
            ),
            userScrollEnabled = !zoomed,
        ) { page ->
            val file = files[page]
            if (file.isVideo) {
                GalleryVideoPage(file, sound && pager.currentPage == page, onLoading = { if (pager.currentPage == page) loading = it })
            } else {
                GalleryImagePage(
                    file = file,
                    model = model,
                    active = pager.currentPage == page,
                    onZoomed = { zoomed = it },
                    onLoading = { if (pager.currentPage == page) loading = it },
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                enabled = pager.currentPage > 0,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Предыдущий файл",
                    tint = if (pager.currentPage > 0) Color.White else Color.White.copy(alpha = 0.35f),
                )
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${pager.currentPage + 1} / ${files.size}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                current?.badge?.takeIf { it.isNotBlank() }?.let { badge ->
                    Text(
                        badge,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                enabled = pager.currentPage < files.lastIndex,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Следующий файл",
                    tint = if (pager.currentPage < files.lastIndex) Color.White else Color.White.copy(alpha = 0.35f),
                )
            }
        }
    }
    transfer?.let { (done, total) ->
        ProgressSheet(paint, "Загрузка", Saves.mega(done, total), done, total) { sharing?.cancel() }
    }
    if (pictureMenu) {
        val file = current
        ChoiceDialog(
            title = "Файл",
            paint = paint,
            lines = listOf("Открыть в браузере", "Найти по картинке"),
            onPick = { index ->
                val url = file?.fullUrl.orEmpty()
                when (index) {
                    0 -> browse(context, url)
                1 -> browse(context, "https://www.google.com/searchbyimage?image_url=" + Uri.encode(url))
                }
                pictureMenu = false
            },
            onDismiss = { pictureMenu = false },
        )
    }
}

@Composable
private fun GalleryImagePage(
    file: RemoteFile,
    model: ChchModel,
    active: Boolean,
    onZoomed: (Boolean) -> Unit,
    onLoading: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    var scale by remember(file.path) { mutableFloatStateOf(1f) }
    var offsetX by remember(file.path) { mutableFloatStateOf(0f) }
    var offsetY by remember(file.path) { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        if (!active) {
            scale = 1f
            offsetX = 0f
            offsetY = 0f
            onZoomed(false)
        }
    }
    val window = LocalWindowInfo.current.containerSize
    val maximum = (maxOf(window.width, window.height) * 2).coerceIn(512, 3072)
    val saved = remember(model.archiveMode, model.thread?.board, model.thread?.num, file.fullUrl) {
        model.thread?.takeIf { model.archiveMode }?.let { Archive.image(context, it.board, it.num, file.fullUrl) }
    }
    val request = remember(file.path, maximum, saved) {
        ImageRequest.Builder(context).data(saved ?: file.fullUrl).size(maximum).build()
    }
    val painter = rememberAsyncImagePainter(request)
    val imageState by painter.state.collectAsState()
    LaunchedEffect(imageState) {
        onLoading(imageState is AsyncImagePainter.State.Loading)
    }
    val transform = rememberTransformableState { _, zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        onZoomed(scale > 1.05f)
        if (scale == 1f) {
            offsetX = 0f
            offsetY = 0f
        } else {
            offsetX += pan.x
            offsetY += pan.y
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Image(
            painter = painter,
            contentDescription = file.badge,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                }
                .transformable(transform, canPan = { scale > 1.05f })
                .pointerInput(file.path) {
                    detectTapGestures(onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                            onZoomed(false)
                        } else {
                            scale = 2.5f
                            onZoomed(true)
                        }
                    })
                },
        )
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun GalleryVideoPage(file: RemoteFile, audible: Boolean, onLoading: (Boolean) -> Unit) {
    val context = LocalContext.current
    val url = file.fullUrl
    var player by remember(url) { mutableStateOf<ExoPlayer?>(null) }
    var preferSoftware by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    LifecycleStartEffect(url, preferSoftware) {
        val client = (context.applicationContext as ChchApp).api.mediaClient
        val usingSoftware = preferSoftware
        onLoading(true)
        val created = url?.let {
            buildChchPlayer(context, client, usingSoftware).apply {
                addListener(object : androidx.media3.common.Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        onLoading(playbackState == androidx.media3.common.Player.STATE_BUFFERING)
                    }
                    override fun onPlayerError(failure: androidx.media3.common.PlaybackException) {
                        onLoading(false)
                        when (failure.errorCode) {
                            androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FAILED,
                            androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                            -> if (!usingSoftware) preferSoftware = true else error = "Не удалось декодировать видео"
                            else -> error = "Не удалось воспроизвести файл"
                        }
                    }
                })
                setMediaItem(MediaItem.fromUri(it))
                volume = if (audible) 1f else 0f
                repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
                prepare()
                playWhenReady = true
            }
        }
        player = created
        onStopOrDispose {
            created?.release()
            player = null
            onLoading(false)
        }
    }
    LaunchedEffect(player, audible) { player?.volume = if (audible) 1f else 0f }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = {
                PlayerView(it).apply {
                    useController = true
                    controllerShowTimeoutMs = 0
                    setShowPreviousButton(false)
                    setShowNextButton(false)
                }
            },
            update = { it.player = player },
            modifier = Modifier.fillMaxSize(),
        )
        if (url == null || error != null) {
            Text(error ?: "Файл недоступен", color = Color.White)
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun PlayerScreen(model: ChchModel, paint: Paint) {
    val file = model.player ?: return
    val context = LocalContext.current
    val url = file.fullUrl
    var player by remember(url) { mutableStateOf<ExoPlayer?>(null) }
    var sound by remember(url) { mutableStateOf(!model.habits.muteVideo) }
    var position by remember(url) { androidx.compose.runtime.mutableLongStateOf(0L) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    var preferSoftware by remember(url) { mutableStateOf(false) }
    var transfer by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var sharing by remember { mutableStateOf<DownloadControl?>(null) }
    val scope = rememberCoroutineScope()
    DisposableEffect(Unit) { onDispose { sharing?.cancel() } }
    LifecycleStartEffect(url, preferSoftware) {
        val client = (context.applicationContext as ChchApp).api.mediaClient
        val usingSoftware = preferSoftware
        val created = url?.let {
            buildChchPlayer(context, client, usingSoftware).apply {
                addListener(object : androidx.media3.common.Player.Listener {
                    override fun onPlayerError(failure: androidx.media3.common.PlaybackException) {
                        when (failure.errorCode) {
                            androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FAILED,
                            androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                            -> if (!usingSoftware) preferSoftware = true else error = "Не удалось декодировать видео"
                            else -> error = "Не удалось воспроизвести файл"
                        }
                    }
                })
                setMediaItem(MediaItem.fromUri(it), position)
                volume = if (sound) 1f else 0f
                repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
                prepare()
                playWhenReady = true
            }
        }
        player = created
        onStopOrDispose {
            if (created != null) {
                position = created.currentPosition
                created.release()
            }
            player = null
        }
    }
    LaunchedEffect(player, sound) { player?.volume = if (sound) 1f else 0f }
    BackHandler { model.player = null }
    Column(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { model.player = null }) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = Color.White)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { sound = !sound }) {
                Icon(
                    if (sound) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    contentDescription = if (sound) "Выключить звук" else "Включить звук",
                    tint = Color.White,
                )
            }
            IconButton(enabled = sharing == null && file != null, onClick = {
                val control = DownloadControl()
                sharing = control
                transfer = 0L to -1L
                scope.launch {
                    try {
                        shareFile(context, (context.applicationContext as ChchApp).api, file, control) { done, total ->
                            transfer = done to total
                        }
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (_: java.io.IOException) {
                        Toast.makeText(context, "Не удалось подготовить файл", Toast.LENGTH_SHORT).show()
                    } finally {
                        transfer = null
                        sharing = null
                    }
                }
            }) { Icon(Icons.Filled.Share, contentDescription = "Поделиться", tint = Color.White) }
            DownloadAction(url, paint)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            AndroidView(
                factory = {
                    PlayerView(it).apply {
                        useController = true
                        controllerShowTimeoutMs = 0
                        setShowPreviousButton(false)
                        setShowNextButton(false)
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize(),
            )
            if (url == null || error != null) {
                Column(
                    Modifier.background(Color.Black.copy(alpha = 0.75f)).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(error ?: "Файл недоступен", color = Color.White)
                    if (player != null) TextButton(onClick = { error = null; player?.prepare() }) { Text("Повторить") }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("1 / 1", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(
                file.badge,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    transfer?.let { (done, total) ->
        ProgressSheet(paint, "Загрузка", Saves.mega(done, total), done, total) { sharing?.cancel() }
    }
}

@Composable
private fun DownloadAction(url: String?, paint: Paint, local: File? = null) {
    val context = LocalContext.current
    val api = (context.applicationContext as ChchApp).api
    val scope = rememberCoroutineScope()
    var collision by remember { mutableStateOf<String?>(null) }
    var active by remember { mutableStateOf<DownloadControl?>(null) }
    DisposableEffect(Unit) { onDispose { active?.cancel() } }
    var progress by remember { mutableStateOf(0L to -1L) }
    fun start(address: String, replace: Boolean? = null) {
        scope.launch {
            if (active != null) return@launch
            val control = DownloadControl()
            active = control
            progress = 0L to -1L
            try {
                if (replace == null && Saves.present(context, address)) {
                    collision = address
                } else {
                    val update: (Long, Long) -> Unit = { done, total -> progress = done to total }
                    val message = if (local != null) Saves.saveLocal(context, api, address, local, replace, control, update)
                    else if (replace == null) Saves.saveOne(context, api, address, control, update)
                    else Saves.saveChosen(context, api, address, replace, control, update)
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            } finally {
                active = null
            }
        }
    }
    IconButton(enabled = url != null && active == null, onClick = {
        if (url != null) start(url)
    }) { Icon(Icons.Filled.Download, contentDescription = "Скачать", tint = Color.White) }
    collision?.let { address ->
        Dialog(onDismissRequest = { collision = null }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .background(paint.background)
                    .border(1.dp, paint.border),
            ) {
                Text(
                    "Такой файл уже есть",
                    color = paint.text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                Text(
                    Saves.fileName(address),
                    color = paint.secondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                Text(
                    "Заменить",
                    color = paint.accent,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            collision = null
                            start(address, true)
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                Text(
                    "Сохранить как новый",
                    color = paint.accent,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            collision = null
                            start(address, false)
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                Text(
                    "Отмена",
                    color = paint.secondary,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { collision = null }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        }
    }
    if (active != null) {
        val (done, total) = progress
        ProgressSheet(paint, "Загрузка", Saves.mega(done, total), done, total) { active?.cancel() }
    }
}

@Composable
private fun EmptyHint(text: String, paint: Paint) {
    Box(Modifier.fillMaxSize().padding(horizontal = 28.dp), contentAlignment = Alignment.Center) {
        Text(
            text,
            color = paint.secondary,
            fontSize = 15.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun ProgressSheet(
    paint: Paint,
    title: String,
    detail: String,
    done: Long,
    total: Long,
    onCancel: () -> Unit,
) {
    Dialog(onDismissRequest = {}) {
        Column(
            Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .background(paint.background)
                .border(1.dp, paint.border),
        ) {
            Text(
                title,
                color = paint.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (total > 0) {
                    LinearProgressIndicator(
                        progress = { (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = paint.accent,
                        trackColor = paint.border,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = paint.accent,
                        trackColor = paint.border,
                    )
                }
                Text(detail, color = paint.secondary, fontSize = 12.sp)
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Отмена",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun FavoritesList(model: ChchModel, paint: Paint) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Text(
                "Архив · ${model.archives.size}", color = paint.accent, fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth().clickable { model.tab = Tab.Archive }.padding(horizontal = 16.dp, vertical = 16.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            if (model.favorites.isEmpty()) Text(
                "Пока нет избранных досок и тредов.", color = paint.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
            )
        }
        items(model.bookmarks.sorted(), key = { "bookmark-$it" }) { key ->
            val parts = key.split('/')
            val board = parts.getOrNull(0).orEmpty()
            val thread = parts.getOrNull(1)?.toIntOrNull()
            val post = parts.getOrNull(2)?.toIntOrNull()
            if (board.isNotBlank() && thread != null && post != null) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "/$board/$thread · №$post", color = paint.text,
                        modifier = Modifier.weight(1f).clickable {
                            val archived = model.archives.any { it.board == board && it.num == thread }
                            model.openThread(board, thread, post, fromArchive = archived)
                        }.padding(vertical = 16.dp),
                    )
                    IconButton(onClick = { model.removeBookmark(key) }) { Icon(Icons.Filled.Close, contentDescription = "Убрать закладку", tint = paint.secondary) }
                }
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            }
        }
        items(model.favorites, key = { it.id }) { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = {
                                if (item.num == 0) model.openBoard(item.board) else model.openThread(item.board, item.num)
                            },
                            onLongClick = {
                                copyText(
                                    context,
                                    if (item.num == 0) pageAddress(item.board, 0, false, 0) else threadAddress(item.board, item.num),
                                )
                                model.message = "Ссылка скопирована"
                            },
                        ),
                ) {
                    val title = if (item.num == 0) item.title else "/" + item.board + "/ " + item.title
                    Text(title, color = paint.text, maxLines = 2, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    if (item.num > 0) {
                        Text(
                            buildString {
                                append("/${item.board}/${item.num}")
                                if (item.pictures == "full") append(" · Картинки")
                                if (model.isWatching(item.board, item.num)) append(" · Слежу")
                            },
                            color = if (model.isWatching(item.board, item.num)) paint.accent else paint.secondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                Text(
                    "×",
                    color = paint.secondary,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .clickable { model.removeFavorite(item.board, item.num) }
                        .padding(6.dp),
                )
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ArchivePage(model: ChchModel, paint: Paint) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ordered = remember(model.archives, model.history) {
        model.archives.sortedByDescending { entry ->
            model.history.firstOrNull { it.board == entry.board && it.num == entry.num }?.seen ?: entry.saved
        }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var matches by remember { mutableStateOf<List<Archive.Match>>(emptyList()) }
    var selected by remember { mutableStateOf<Archive.Entry?>(null) }
    var exporting by remember { mutableStateOf<Archive.Entry?>(null) }
    var deleting by remember { mutableStateOf<Archive.Entry?>(null) }
    fun writeExport(uri: Uri?, images: Boolean) {
        val entry = exporting ?: return
        if (uri == null) return
        scope.launch {
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Archive.export(context, entry, uri, images) }
                model.message = "Экспорт завершен"
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                model.message = "Не удалось экспортировать тред"
            } finally {
                exporting = null
            }
        }
    }
    val html = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { writeExport(it, false) }
    val zip = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { writeExport(it, true) }
    LaunchedEffect(query, model.archives) {
        matches = if (query.isBlank()) emptyList() else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            Archive.search(context, query.trim())
        }
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            query, { query = it }, label = { Text("Поиск в архиве") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(Modifier.fillMaxSize()) {
            if (query.isBlank()) {
                if (model.archives.isEmpty()) item { EmptyHint("Сохрани тред для чтения через его меню.", paint) }
                if (ordered.isNotEmpty()) item {
                    Text("Продолжить чтение", color = paint.secondary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                items(ordered, key = { "${it.board}-${it.num}" }) { entry ->
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { model.openThread(entry.board, entry.num, fromArchive = true) }.padding(vertical = 8.dp)) {
                            Text("/${entry.board}/ ${entry.title}", color = paint.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("№${entry.num} · ${android.text.format.DateFormat.getDateFormat(context).format(java.util.Date(entry.saved))} · картинки ${entry.images}/${entry.totalImages} · ${Saves.mega(entry.bytes, -1)}", color = paint.secondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { selected = entry }) { Icon(Icons.Filled.MoreVert, contentDescription = "Действия с тредом", tint = paint.secondary) }
                    }
                    HorizontalDivider(color = paint.border)
                }
            } else {
                if (matches.isEmpty()) item { Text("Ничего не найдено", color = paint.secondary, modifier = Modifier.padding(16.dp)) }
                items(matches, key = { "${it.board}-${it.num}-${it.post}" }) { match ->
                    Column(Modifier.fillMaxWidth().clickable { model.openThread(match.board, match.num, match.post, fromArchive = true) }.padding(16.dp)) {
                        Text("/${match.board}/ ${match.title} · №${match.post}", color = paint.text, fontWeight = FontWeight.SemiBold)
                        Text(match.excerpt, color = paint.secondary, fontSize = 13.sp, maxLines = 3)
                    }
                    HorizontalDivider(color = paint.border)
                }
            }
        }
    }
    selected?.let { entry ->
        ChoiceDialog(
            title = entry.title, paint = paint, lines = listOf("Экспортировать HTML", "Экспортировать с картинками (ZIP)", "Удалить из архива"),
            onPick = { index ->
                selected = null
                if (index == 2) {
                    deleting = entry
                } else {
                    exporting = entry
                    if (index == 0) html.launch("chch-${entry.board}-${entry.num}.html") else zip.launch("chch-${entry.board}-${entry.num}.zip")
                }
            },
            onDismiss = { selected = null },
        )
    }
    deleting?.let { entry ->
        ChoiceDialog(
            title = "Удалить сохраненную копию?",
            paint = paint,
            lines = listOf("Удалить из архива"),
            onPick = { model.deleteArchive(entry); deleting = null },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun WatchList(model: ChchModel, paint: Paint) {
    if (model.watching.isEmpty()) {
        EmptyHint("Пока пусто. В меню треда нажми «Следить».", paint)
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(model.watching, key = { it.id }) { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        val resume = item.post.takeIf { it > 0 }
                        model.openThread(item.board, item.num, resume)
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.title.ifBlank { "/${item.board}/${item.num}" },
                        color = paint.text,
                        maxLines = 2,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                    Text(
                        "/${item.board}/${item.num}",
                        color = paint.secondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (item.fresh > 0) {
                    Text(
                        "+${item.fresh}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(paint.accent)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    "×",
                    color = paint.secondary,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .clickable { model.dropWatch(item.board, item.num) }
                        .padding(6.dp),
                )
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun HistoryList(model: ChchModel, paint: Paint) {
    val context = LocalContext.current
    var picked by remember { mutableStateOf<ThreadVisit?>(null) }
    if (model.history.isEmpty()) {
        EmptyHint("История пуста. Открытые треды появятся здесь.", paint)
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            TextButton(
                onClick = { model.clearHistory() },
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            ) { Text("Очистить все", color = paint.accent) }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
        items(model.history, key = { it.id }) { item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = { model.openThread(item.board, item.num, item.post) },
                            onLongClick = { picked = item },
                        ),
                ) {
                    Text(
                        "/${item.board}/ ${item.title}",
                        color = paint.text,
                        maxLines = 2,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                    if (item.preview.isNotEmpty() && !item.preview.equals(item.title, true)) {
                        Text(
                            item.preview,
                            color = paint.secondary,
                            maxLines = 2,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                Text(
                    "×",
                    color = paint.secondary,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .clickable { model.forgetVisit(item.id) }
                        .padding(6.dp),
                )
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
    }
    picked?.let { item ->
        ChoiceDialog(
            title = item.title,
                    paint = paint,
            lines = listOf("Копировать ссылку", "Удалить"),
            onPick = { index ->
                if (index == 0) {
                    copyText(context, threadAddress(item.board, item.num))
                    model.message = "Ссылка скопирована"
                } else {
                    model.forgetVisit(item.id)
                }
                picked = null
            },
            onDismiss = { picked = null },
        )
    }
}

@Composable
private fun SearchPage(model: ChchModel, paint: Paint) {
    val found = ThreadHistory.filter(model.history, model.search)
    val onBoard = model.catalog?.threads.orEmpty().filter { thread ->
        val needle = model.search.trim()
        needle.isNotEmpty() && (
            thread.post.num.toString().contains(needle) ||
                thread.post.subject.contains(needle, true) ||
                HtmlText.plain(thread.post.comment).contains(needle, true)
            )
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            model.search,
            { model.search = it },
            label = { Text("Тред, доска или номер") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Text(
            "По истории и загруженной доске. Старый поиск makaba на 2ch.su не используется.",
            color = paint.secondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f), modifier = Modifier.padding(top = 8.dp))
        val needle = model.search.trim()
        if (needle.isNotEmpty() && onBoard.isEmpty() && found.isEmpty()) {
            Text(
                "Ничего не найдено по запросу.",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
            )
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(onBoard, key = { "board-${it.post.num}" }) { thread ->
                Text(
                    "/${model.boardId}/ ${thread.post.subject.ifBlank { HtmlText.excerpt(thread.post.comment, 80) }}",
                    color = paint.text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { model.openThread(model.boardId, thread.post.num) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            }
            items(found, key = { it.id }) { item ->
                Text(
                    "/${item.board}/ ${item.title}",
                    color = paint.text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { model.openThread(item.board, item.num, item.post) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun SettingsPage(model: ChchModel, paint: Paint) {
    val context = LocalContext.current
    var downloadFolder by remember { mutableStateOf(Saves.selectedFolder(context)) }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { selected ->
        if (selected != null) {
            try {
                Saves.chooseFolder(context, selected)
                downloadFolder = selected
            } catch (_: SecurityException) {
                model.message = "Нет доступа к выбранной папке"
            }
        }
    }
    var home by remember { mutableStateOf(model.home) }
    var pass by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SettingsHeader("Оформление", paint)
        SettingsFlag("Классический вид", model.classic, paint) { model.useClassic(it) }
        if (model.classic) {
            SettingsHint("Тема", paint)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Classic.entries.forEach { theme ->
                    FilterChip(model.classicTheme == theme, { model.chooseClassic(theme) }, label = { Text(theme.title) })
                }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        }
        if (!model.classic) {
            SettingsHint("Режим", paint)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(model.mode == mode, { model.chooseMode(mode) }, label = { Text(mode.title) })
                }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            SettingsHint("Цвет", paint)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Ink.entries.forEach { ink ->
                    FilterChip(model.ink == ink, { model.chooseInk(ink) }, label = { Text(ink.title) })
                }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            SettingsFlag("Иконка под цвет темы", model.iconFollows, paint) { model.followIcon(it) }
        }
        SettingsFlag("Показывать ссылки окном", model.linksInPopup, paint) { model.usePopupLinks(it) }

        SettingsHeader("Чтение", paint)
        SettingsFlag("Имена", model.habits.showNames, paint) { model.tune(model.habits.copy(showNames = it)) }
        SettingsFlag("Время постов", model.habits.showDates, paint) { model.tune(model.habits.copy(showDates = it)) }
        SettingsFlag("Местное время", model.habits.localTime, paint) { model.tune(model.habits.copy(localTime = it)) }
        SettingsFlag("Иконки", model.habits.showIcons, paint) { model.tune(model.habits.copy(showIcons = it)) }
        SettingsFlag("Миниатюры", model.habits.loadThumbs, paint) { model.tune(model.habits.copy(loadThumbs = it)) }
        SettingsFlag("Несколько миниатюр в списке", model.habits.multiThumbs, paint) { model.tune(model.habits.copy(multiThumbs = it)) }
        SettingsFlag("Обновление свайпом", model.habits.swipeRefresh, paint) { model.tune(model.habits.copy(swipeRefresh = it)) }
        SettingsFlag("Только новые посты", model.habits.incremental, paint) { model.tune(model.habits.copy(incremental = it)) }
        SettingsFlag("Автообновление", model.habits.autoRefresh, paint) { model.tune(model.habits.copy(autoRefresh = it)) }
        SettingsFlag("Все доски, включая взрослые", model.habits.showAllBoards, paint) { model.tune(model.habits.copy(showAllBoards = it)) }
        SettingsStepper(
            label = "Размер текста ${model.habits.textSp}",
            paint = paint,
            less = { model.tune(model.habits.copy(textStep = (model.habits.textStep - 1).coerceAtLeast(0))) },
            more = { model.tune(model.habits.copy(textStep = (model.habits.textStep + 1).coerceAtMost(6))) },
            lessLabel = "Меньше",
            moreLabel = "Больше",
        )
        SettingsStepper(
            label = "Обрезка длинных постов: ${model.habits.cutPosts} dp (0 = целиком)",
            paint = paint,
            less = { model.tune(model.habits.copy(cutPosts = (model.habits.cutPosts - 100).coerceAtLeast(0))) },
            more = { model.tune(model.habits.copy(cutPosts = (model.habits.cutPosts + 100).coerceAtMost(1200))) },
            lessLabel = "Короче",
            moreLabel = "Длиннее",
        )
        SettingsStepper(
            label = "Автообновление раз в ${model.habits.autoRefreshSeconds} с",
            paint = paint,
            less = { model.tune(model.habits.copy(autoRefreshSeconds = (model.habits.autoRefreshSeconds - 15).coerceAtLeast(15))) },
            more = { model.tune(model.habits.copy(autoRefreshSeconds = (model.habits.autoRefreshSeconds + 15).coerceAtMost(600))) },
            lessLabel = "Чаще",
            moreLabel = "Реже",
        )

        SettingsHeader("Медиа", paint)
        SettingsFlag("Без звука в видео", model.habits.muteVideo, paint) { model.tune(model.habits.copy(muteVideo = it)) }
        SettingsFlag("Видео во внешнем плеере", model.habits.externalVideo, paint) { model.tune(model.habits.copy(externalVideo = it)) }
        SettingsFlag("По одному файлу", model.habits.legacyViewer, paint) { model.tune(model.habits.copy(legacyViewer = it)) }
        SettingsHint("Папка загрузок", paint)
        Text(
            downloadFolder?.lastPathSegment?.substringAfter(':') ?: Saves.root,
            color = paint.text,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
            TextButton(onClick = { pickFolder.launch(downloadFolder) }) { Text("Выбрать папку", color = paint.accent) }
            if (downloadFolder != null) {
                TextButton(onClick = {
                    Saves.chooseFolder(context, null)
                    downloadFolder = null
                }) { Text("По умолчанию", color = paint.accent) }
            }
        }
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        Text(
            "Очистить кеш",
            color = paint.accent,
            fontSize = 15.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { model.clearCache() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))

        SettingsHeader("Ответ", paint)
        OutlinedTextField(
            model.habits.posterName,
            { model.tune(model.habits.copy(posterName = it)) },
            label = { Text("Имя в посте") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))

        SettingsHeader("Служебное", paint)
        OutlinedTextField(
            home,
            { home = it },
            label = { Text("Доска при запуске") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Text(
            "Сохранить доску",
            color = paint.accent,
            fontSize = 15.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (!model.chooseHome(home)) model.message = "Непонятная доска" else model.message = "Доска сохранена"
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        OutlinedTextField(
            pass,
            { pass = it },
            label = { Text("Пасскод 2ch") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Text(
            "Сохранить пасскод",
            color = paint.accent,
            fontSize = 15.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { model.savePasscode(pass) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
        Text(
            "ChCh читает доски и треды 2ch.su на этом устройстве. Это неофициальное приложение. Новые посты появляются только по кнопке обновить.",
            color = paint.secondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
}

@Composable
private fun SettingsHeader(title: String, paint: Paint) {
    Text(
        title,
        color = paint.secondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun SettingsHint(title: String, paint: Paint) {
    Text(
        title,
        color = paint.secondary,
        fontSize = 12.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun SettingsFlag(label: String, value: Boolean, paint: Paint, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = paint.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(value, onChange)
    }
    HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
}

@Composable
private fun SettingsStepper(
    label: String,
    paint: Paint,
    less: () -> Unit,
    more: () -> Unit,
    lessLabel: String,
    moreLabel: String,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(label, color = paint.secondary, fontSize = 12.sp)
        Row(Modifier.padding(top = 4.dp)) {
            TextButton(onClick = less) { Text(lessLabel, color = paint.accent) }
            TextButton(onClick = more) { Text(moreLabel, color = paint.accent) }
        }
    }
    HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
}

private fun wrapSelection(field: TextFieldValue, mark: String): TextFieldValue {
    val start = field.selection.min
    val end = field.selection.max
    val selected = field.text.substring(start, end)
    val wrapped = if (mark == "цитата") {
        selected.ifBlank { "" }.lineSequence().joinToString("\n") { "> $it" }.ifBlank { "> " }
    } else {
        "[$mark]${selected}[/$mark]"
    }
    val text = field.text.replaceRange(start, end, wrapped)
    return TextFieldValue(text, TextRange(start + wrapped.length))
}

@Composable
private fun ChoiceDialog(
    title: String,
    lines: List<String>,
    paint: Paint,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .background(paint.background)
                .border(1.dp, paint.border),
        ) {
            Text(
                title,
                color = paint.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                lines.forEachIndexed { index, line ->
                    Text(
                        line,
                        color = paint.text,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(index) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                    if (index != lines.lastIndex) {
                        HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                    }
                }
            }
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Закрыть",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

private fun copyText(context: android.content.Context, text: String) {
    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("chch", text))
}

private fun browse(context: android.content.Context, url: String) {
    if (url.isBlank()) return
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

@Composable
private fun TabsSheet(model: ChchModel, paint: Paint) {
    Dialog(onDismissRequest = { model.showTabs = false }) {
        Column(
            Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .background(paint.background)
                .border(1.dp, paint.border),
        ) {
            Text(
                "Вкладки",
                color = paint.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                if (model.habits.tabs.isEmpty()) {
                    Text(
                        "Открытых вкладок нет",
                        color = paint.secondary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                model.habits.tabs.forEach { tab ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            tab.title.ifBlank { if (tab.thread > 0) "/${tab.board}/${tab.thread}" else "/${tab.board}/" },
                            color = paint.text,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    model.showTabs = false
                                    if (tab.thread > 0) model.openThread(tab.board, tab.thread) else model.openBoard(tab.board)
                                },
                        )
                        Text(
                            "×",
                            color = paint.secondary,
                            fontSize = 18.sp,
                            modifier = Modifier.clickable { model.closeTab(tab.id) }.padding(6.dp),
                        )
                    }
                    HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
                }
            }
            Text(
                "Закрыть все",
                color = paint.accent,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { model.closeTabs() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Назад",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { model.showTabs = false }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun AddBoardDialog(model: ChchModel, paint: Paint) {
    var text by remember { mutableStateOf("") }
    Dialog(onDismissRequest = { model.addingBoard = false }) {
        Column(
            Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .background(paint.background)
                .border(1.dp, paint.border)
                .padding(bottom = 8.dp),
        ) {
            Text(
                "Своя доска",
                color = paint.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            OutlinedTextField(
                text,
                { text = it },
                label = { Text("Код, например b") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Добавить",
                color = paint.accent,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { model.addExtraBoard(text) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            HorizontalDivider(color = paint.border.copy(alpha = 0.7f))
            Text(
                "Отмена",
                color = paint.secondary,
                fontSize = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { model.addingBoard = false }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

private suspend fun shareFile(
    context: android.content.Context,
    api: DvachApi,
    file: RemoteFile,
    control: DownloadControl,
    local: File? = null,
    onProgress: ((Long, Long) -> Unit)? = null,
) {
    val url = file.fullUrl ?: return
    val target = Saves.fileForSharing(context, api, url, control, onProgress, local)
    val uri = FileProvider.getUriForFile(context, context.packageName + ".files", target)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = Saves.mimeOf(target.name)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Отправить"))
}
