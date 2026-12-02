package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ArenaBottomControlBar
import com.example.ui.components.ArenaNavigationRail
import com.example.ui.components.ArenaOfflineOverlay
import com.example.ui.components.ArenaSplashOverlay
import com.example.ui.components.BrowserToolsSheet
import com.example.ui.components.PromptSnippetsSheet
import com.example.ui.web.ArenaWebView
import com.example.ui.web.rememberWebFileChooserBridge
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ArenaAppShell(
    viewModel: ArenaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }

    val browserState by viewModel.browserState.collectAsStateWithLifecycle()
    val promptState by viewModel.promptDrawerState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()

    var showPromptsSheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var pullProgress by remember { mutableFloatStateOf(0f) }

    val fileChooserBridge = rememberWebFileChooserBridge()

    fun showFeedback(messageResId: Int) {
        val message = context.getString(messageResId)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun openExternalUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            showFeedback(R.string.msg_no_browser_found)
        }
    }

    fun shareCurrentUrl(url: String, title: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, url)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.share_chooser_title)
        )
        runCatching { context.startActivity(chooser) }
    }

    // Intercept system back press: close sheets first, then navigate WebView history
    BackHandler(enabled = showPromptsSheet || showToolsSheet || browserState.canGoBack) {
        when {
            showPromptsSheet -> showPromptsSheet = false
            showToolsSheet -> showToolsSheet = false
            browserState.canGoBack -> viewModel.goBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 840.dp

            Scaffold(
                containerColor = colorScheme.background,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = colorScheme.surfaceContainerHighest,
                            contentColor = colorScheme.onSurface,
                            shape = MaterialTheme.shapes.small
                        )
                    }
                },
                bottomBar = {
                    if (!isExpandedScreen) {
                        ArenaBottomControlBar(
                            activeSection = browserState.activeSection,
                            isPromptsOpen = showPromptsSheet,
                            canGoBack = browserState.canGoBack,
                            canGoForward = browserState.canGoForward,
                            isLoading = browserState.isLoading,
                            keepScreenAwake = preferences.keepScreenAwake,
                            onSelectArena = {
                                showPromptsSheet = false
                                viewModel.navigateToSection(ArenaSection.ARENA)
                            },
                            onSelectLeaderboard = {
                                showPromptsSheet = false
                                viewModel.navigateToSection(ArenaSection.LEADERBOARD)
                            },
                            onOpenPrompts = { showPromptsSheet = true },
                            onBack = { viewModel.goBack() },
                            onForward = { viewModel.goForward() },
                            onReloadOrStop = { viewModel.reloadOrStop() },
                            onOpenTools = { showToolsSheet = true }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .imePadding()
                ) {
                    if (isExpandedScreen) {
                        ArenaNavigationRail(
                            activeSection = browserState.activeSection,
                            isPromptsOpen = showPromptsSheet,
                            canGoBack = browserState.canGoBack,
                            canGoForward = browserState.canGoForward,
                            isLoading = browserState.isLoading,
                            keepScreenAwake = preferences.keepScreenAwake,
                            onSelectArena = {
                                showPromptsSheet = false
                                viewModel.navigateToSection(ArenaSection.ARENA)
                            },
                            onSelectLeaderboard = {
                                showPromptsSheet = false
                                viewModel.navigateToSection(ArenaSection.LEADERBOARD)
                            },
                            onOpenPrompts = { showPromptsSheet = true },
                            onBack = { viewModel.goBack() },
                            onForward = { viewModel.goForward() },
                            onReloadOrStop = { viewModel.reloadOrStop() },
                            onOpenTools = { showToolsSheet = true }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        // Sleek top electric-cyan progress indicator
                        TopLoadingProgressStrip(
                            visible = browserState.isLoading && !browserState.isOffline && !browserState.hasLoadError,
                            progress = browserState.loadProgress
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            ArenaWebView(
                                initialUrl = ArenaUrls.HOME,
                                desktopMode = preferences.desktopMode,
                                commands = viewModel.commands,
                                fileChooserBridge = fileChooserBridge,
                                onPageStarted = { url, canGoBack, canGoForward ->
                                    viewModel.onPageStarted(url, canGoBack, canGoForward)
                                },
                                onPageFinished = { url, title, canGoBack, canGoForward ->
                                    viewModel.onPageFinished(url, title, canGoBack, canGoForward)
                                },
                                onProgressChanged = { progress ->
                                    viewModel.onProgressChanged(progress)
                                },
                                onVisitedHistoryUpdated = { url, canGoBack, canGoForward ->
                                    viewModel.onVisitedHistoryUpdated(url, canGoBack, canGoForward)
                                },
                                onScrollAtTopChanged = { atTop ->
                                    viewModel.onScrollPositionChanged(atTop)
                                },
                                onPullProgressChanged = { fraction ->
                                    pullProgress = fraction
                                },
                                onPullRefreshTriggered = {
                                    viewModel.pullToRefresh()
                                },
                                onMainFrameError = { desc ->
                                    viewModel.onMainFrameError(desc)
                                },
                                onOpenExternalUrl = { externalUrl ->
                                    openExternalUrl(externalUrl)
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("arena_webview")
                            )

                            // Pull-to-refresh floating indicator
                            PullRefreshIndicatorPill(
                                pullProgress = pullProgress,
                                isRefreshing = browserState.isRefreshing,
                                modifier = Modifier.align(Alignment.TopCenter)
                            )

                            // Offline / load error fallback overlay
                            androidx.compose.animation.AnimatedVisibility(
                                visible = browserState.isOffline || browserState.hasLoadError,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                ArenaOfflineOverlay(
                                    errorDescription = browserState.errorDescription,
                                    onRetry = { viewModel.retryConnection() },
                                    onOpenPrompts = { showPromptsSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showPromptsSheet) {
            PromptSnippetsSheet(
                state = promptState,
                onDismiss = { showPromptsSheet = false },
                onSearchChange = { viewModel.updateSearchQuery(it) },
                onCategorySelected = { viewModel.selectCategory(it) },
                onInsertPrompt = { snippet ->
                    copyToClipboard(snippet.title, snippet.content)
                    viewModel.injectPromptToArena(snippet.content)
                    showPromptsSheet = false
                    showFeedback(R.string.msg_prompt_inserted)
                },
                onCopyPrompt = { snippet ->
                    copyToClipboard(snippet.title, snippet.content)
                    showFeedback(R.string.msg_prompt_copied)
                },
                onSavePrompt = { id, title, content, category, isPinned ->
                    viewModel.saveSnippet(id, title, content, category, isPinned)
                    showFeedback(R.string.msg_prompt_saved)
                },
                onTogglePin = { id -> viewModel.toggleSnippetPin(id) },
                onDeletePrompt = { id ->
                    viewModel.deleteSnippet(id)
                    showFeedback(R.string.msg_prompt_deleted)
                }
            )
        }

        if (showToolsSheet) {
            BrowserToolsSheet(
                currentUrl = browserState.currentUrl,
                keepScreenAwake = preferences.keepScreenAwake,
                desktopMode = preferences.desktopMode,
                onDismiss = { showToolsSheet = false },
                onToggleKeepAwake = { enabled ->
                    viewModel.setKeepScreenAwake(enabled)
                    showFeedback(
                        if (enabled) R.string.msg_awake_enabled else R.string.msg_awake_disabled
                    )
                },
                onToggleDesktopMode = { enabled ->
                    viewModel.setDesktopMode(enabled)
                },
                onSharePage = {
                    showToolsSheet = false
                    shareCurrentUrl(browserState.currentUrl, browserState.pageTitle)
                },
                onCopyUrl = {
                    copyToClipboard("Arena AI Link", browserState.currentUrl)
                    showToolsSheet = false
                    showFeedback(R.string.msg_url_copied)
                },
                onOpenInExternalBrowser = {
                    showToolsSheet = false
                    openExternalUrl(browserState.currentUrl)
                },
                onClearCache = {
                    showToolsSheet = false
                    viewModel.clearCacheAndReload()
                    showFeedback(R.string.msg_cache_cleared)
                }
            )
        }

        // Branded splash overlay featuring custom Arena AI icon
        ArenaSplashOverlay(visible = showSplash)
    }
}

@Composable
private fun TopLoadingProgressStrip(
    visible: Boolean,
    progress: Int
) {
    val colorScheme = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = (progress / 100f).coerceIn(0.05f, 1f),
        label = "page_load_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(colorScheme.background)
    ) {
        if (visible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                colorScheme.secondary,
                                colorScheme.primary,
                                colorScheme.tertiary
                            )
                        )
                    )
                    .testTag("top_loading_progress_bar")
            )
        }
    }
}

@Composable
private fun PullRefreshIndicatorPill(
    pullProgress: Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val visible = isRefreshing || pullProgress > 0.08f
    if (!visible) return

    val offsetY = if (isRefreshing) {
        16.dp
    } else {
        (pullProgress.coerceIn(0f, 1.15f) * 44f).dp
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .offset { IntOffset(x = 0, y = offsetY.roundToPx()) }
            .size(42.dp)
            .clip(CircleShape)
            .background(colorScheme.surface)
            .border(1.dp, colorScheme.primary.copy(alpha = 0.65f), CircleShape)
            .testTag("pull_to_refresh_indicator")
    ) {
        if (isRefreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                strokeCap = StrokeCap.Round,
                color = colorScheme.primary,
                trackColor = colorScheme.outline
            )
        } else {
            CircularProgressIndicator(
                progress = { pullProgress.coerceIn(0f, 1f) },
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                strokeCap = StrokeCap.Round,
                color = if (pullProgress >= 1f) colorScheme.tertiary else colorScheme.primary,
                trackColor = colorScheme.outline
            )
        }
    }
}
