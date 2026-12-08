package com.kisakisakuran.app.ui.reader

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kisakisakuran.app.ui.reader.components.AyahView
import com.kisakisakuran.app.ui.reader.components.PlayerPillBar
import com.kisakisakuran.app.ui.reader.components.ReaderSettingsSheet
import com.kisakisakuran.app.ui.reader.theme.ReaderAccentPurple
import com.kisakisakuran.app.ui.reader.theme.ReaderBg
import com.kisakisakuran.app.ui.reader.theme.ReaderSurface
import com.kisakisakuran.app.ui.reader.theme.ReaderTextDim
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onNavigateToSurah: (Int) -> Unit,
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(uiState.playback.isPlaying, context) {
        val window = (context as? Activity)?.window
        if (uiState.playback.isPlaying) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var sliderPositionMs by remember { mutableLongStateOf(0L) }
    var activePair by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var loopAyahEnabled by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.playback.isPlaying, uiState.playback.currentAudioUrl, uiState.contentState, loopAyahEnabled) {
        var tick = 0
        while (true) {
            val pos = viewModel.currentPositionMs()
            val success = uiState.contentState as? ReaderContentState.Success
            if (success != null) {
                val nextPair = viewModel.findActiveWord(pos)
                if (loopAyahEnabled && uiState.playback.isPlaying && activePair != null) {
                    val lockedAyah = success.content.ayahs.getOrNull(activePair!!.first)
                    if (lockedAyah != null && lockedAyah.endMs > lockedAyah.startMs && pos >= lockedAyah.endMs) {
                        viewModel.seekToMs(lockedAyah.startMs)
                    } else if (nextPair != activePair) {
                        activePair = nextPair
                    }
                } else if (nextPair != activePair) {
                    activePair = nextPair
                }
            }
            if (tick % 6 == 0) {
                sliderPositionMs = pos
            }
            tick++
            delay(16L)
        }
    }

    LaunchedEffect(uiState.playback.errorMessage) {
        val msg = uiState.playback.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearPlaybackError()
        }
    }

    var showSettings by rememberSaveable { mutableStateOf(false) }
    var autoScrollPaused by rememberSaveable { mutableStateOf(false) }
    var initialScrollDone by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.contentState, uiState.initialScrollAyahNumber) {
        val success = uiState.contentState as? ReaderContentState.Success ?: return@LaunchedEffect
        if (!initialScrollDone) {
            val targetIdx = success.content.ayahs.indexOfFirst { it.number == uiState.initialScrollAyahNumber }
            if (targetIdx > 0) listState.scrollToItem(targetIdx)
            initialScrollDone = true
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { scrolling ->
                if (scrolling && uiState.playback.isPlaying) autoScrollPaused = true
            }
    }

    LaunchedEffect(listState, uiState.contentState) {
        val success = uiState.contentState as? ReaderContentState.Success ?: return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
                success.content.ayahs.getOrNull(idx)?.let { viewModel.onAyahVisible(it.number) }
            }
    }

    LaunchedEffect(activePair?.first, autoScrollPaused) {
        val ayahIdx = activePair?.first ?: return@LaunchedEffect
        if (!autoScrollPaused && uiState.playback.isPlaying) {
            listState.animateScrollToItem(index = ayahIdx, scrollOffset = -120)
        }
    }

    val topTitle = when (val c = uiState.contentState) {
        is ReaderContentState.Success -> "${c.content.surah.number}. ${c.content.surah.nameTurkish}"
        else -> "Sure ${uiState.surahNumber}"
    }

    Scaffold(
        containerColor = ReaderBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(topTitle, color = Color.White, fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReaderBg),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp).semantics { contentDescription = "Sure listesine dön" }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                actions = {
                    if (uiState.surahNumber > 1) {
                        IconButton(
                            onClick = { onNavigateToSurah(uiState.surahNumber - 1) },
                            modifier = Modifier.size(48.dp).semantics { contentDescription = "Önceki sure" }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = ReaderTextDim)
                        }
                    }
                    if (uiState.surahNumber < 114) {
                        IconButton(
                            onClick = { onNavigateToSurah(uiState.surahNumber + 1) },
                            modifier = Modifier.size(48.dp).semantics { contentDescription = "Sonraki sure" }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ReaderTextDim)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ReaderBg)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val content = uiState.contentState) {
                is ReaderContentState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ReaderAccentPurple)
                    }
                }

                is ReaderContentState.Error -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(content.message, color = ReaderTextDim, fontSize = 15.sp)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.loadSurah() },
                                colors = ButtonDefaults.buttonColors(containerColor = ReaderAccentPurple)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Tekrar Dene")
                            }
                        }
                    }
                }

                is ReaderContentState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .pointerInput(uiState.settings.fontSizeSp) {
                                    awaitEachGesture {
                                        var currentSize = uiState.settings.fontSizeSp
                                        do {
                                            val event = awaitPointerEvent()
                                            if (event.changes.size >= 2) {
                                                val zoom = event.calculateZoom()
                                                if (zoom != 1f) {
                                                    currentSize = (currentSize * zoom).coerceIn(24f, 48f)
                                                    viewModel.setFontSize(currentSize)
                                                    event.changes.forEach { it.consume() }
                                                }
                                            }
                                        } while (event.changes.any { it.pressed })
                                    }
                                }
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                itemsIndexed(
                                    items = content.content.ayahs,
                                    key = { _, ayah -> ayah.number }
                                ) { index, ayah ->
                                    val activeWordIndex = activePair?.takeIf { it.first == index }?.second
                                    AyahView(
                                        ayah = ayah,
                                        activeWord = activeWordIndex,
                                        fontSize = uiState.settings.fontSizeSp,
                                        wordHighlightEnabled = uiState.settings.wordHighlightEnabled,
                                        showTranslation = uiState.settings.showTranslation,
                                        onWordClick = { word ->
                                            autoScrollPaused = false
                                            viewModel.seekToWord(word)
                                        }
                                    )
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = autoScrollPaused && activePair != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        autoScrollPaused = false
                                        activePair?.first?.let { idx ->
                                            scope.launch { listState.animateScrollToItem(idx, scrollOffset = -120) }
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ReaderSurface,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Okunan yere dön")
                                }
                            }
                        }

                        PlayerPillBar(
                            playback = uiState.playback,
                            positionMs = sliderPositionMs,
                            loopAyahEnabled = loopAyahEnabled,
                            onToggleLoopAyah = { loopAyahEnabled = !loopAyahEnabled },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onPreviousAyah = { viewModel.previousAyah(activePair?.first ?: listState.firstVisibleItemIndex) },
                            onNextAyah = { viewModel.nextAyah(activePair?.first ?: listState.firstVisibleItemIndex) },
                            onSeekTo = { ms ->
                                sliderPositionMs = ms
                                activePair = viewModel.findActiveWord(ms)
                                viewModel.seekToMs(ms)
                            },
                            onCycleSpeed = {
                                val nextSpeed = when (uiState.playback.playbackSpeed) {
                                    0.75f -> 1.0f
                                    1.0f -> 1.25f
                                    else -> 0.75f
                                }
                                viewModel.setSpeed(nextSpeed)
                            },
                            onOpenSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        ReaderSettingsSheet(
            settings = uiState.settings,
            onDismiss = { showSettings = false },
            onFontSizeChange = viewModel::setFontSize,
            onWordHighlightChange = viewModel::setWordHighlightEnabled,
            onShowTranslationChange = viewModel::setShowTranslation,
            onReciterSelect = viewModel::setReciter,
            onOpenAbout = onOpenAbout
        )
    }
}
