package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaPreferences
import com.example.data.PromptRepository
import com.example.data.UserPreferencesRepository
import com.example.data.local.PromptCategory
import com.example.network.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** MVVM ViewModel coordinating Arena AI WebView state, offline recovery, prompt snippets, and preferences. */
class ArenaViewModel(
    private val promptRepository: PromptRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _browserState = MutableStateFlow(
        BrowserUiState(isOffline = !networkMonitor.isCurrentlyOnline())
    )
    val browserState: StateFlow<BrowserUiState> = _browserState.asStateFlow()

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<PromptCategory?>(null)

    val promptDrawerState: StateFlow<PromptDrawerUiState> = combine(
        promptRepository.snippets,
        _searchQuery,
        _selectedCategory
    ) { snippets, query, category ->
        val trimmed = query.trim()
        val filtered = snippets.filter { snippet ->
            val categoryMatch = category == null ||
                PromptCategory.fromName(snippet.category) == category
            val queryMatch = trimmed.isEmpty() ||
                snippet.title.contains(trimmed, ignoreCase = true) ||
                snippet.content.contains(trimmed, ignoreCase = true) ||
                snippet.category.contains(trimmed, ignoreCase = true)
            categoryMatch && queryMatch
        }
        PromptDrawerUiState(
            snippets = filtered,
            searchQuery = query,
            selectedCategory = category
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PromptDrawerUiState()
    )

    val preferences: StateFlow<ArenaPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ArenaPreferences()
        )

    private val _commands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 16)
    val commands: SharedFlow<WebViewCommand> = _commands.asSharedFlow()

    private var splashMinimumElapsed = false

    init {
        viewModelScope.launch {
            promptRepository.seedDefaultsIfEmpty()
        }

        // Minimum branded splash display + safety timeout so slow networks never trap the user
        viewModelScope.launch {
            delay(1_150L)
            splashMinimumElapsed = true
            if (_browserState.value.isInitialLoadFinished || _browserState.value.isOffline) {
                _showSplash.value = false
            }
            delay(2_850L)
            _showSplash.value = false
        }

        // Observe connectivity and auto-retry when internet comes back after an error/offline state
        viewModelScope.launch {
            var wasOfflineOrErrored = !networkMonitor.isCurrentlyOnline()
            networkMonitor.isOnline.collect { online ->
                _browserState.update { current ->
                    current.copy(isOffline = !online)
                }
                if (online && (wasOfflineOrErrored || _browserState.value.hasLoadError)) {
                    wasOfflineOrErrored = false
                    retryConnection()
                } else if (!online) {
                    wasOfflineOrErrored = true
                }
            }
        }
    }

    fun navigateToSection(section: ArenaSection) {
        val targetUrl = when (section) {
            ArenaSection.ARENA -> ArenaUrls.HOME
            ArenaSection.LEADERBOARD -> ArenaUrls.LEADERBOARD
        }
        _browserState.update {
            it.copy(
                activeSection = section,
                hasLoadError = false,
                errorDescription = null
            )
        }
        _commands.tryEmit(WebViewCommand.LoadUrl(targetUrl))
    }

    fun goBack() {
        _commands.tryEmit(WebViewCommand.GoBack)
    }

    fun goForward() {
        _commands.tryEmit(WebViewCommand.GoForward)
    }

    fun reloadOrStop() {
        if (_browserState.value.isLoading) {
            _commands.tryEmit(WebViewCommand.StopLoading)
        } else {
            _browserState.update { it.copy(hasLoadError = false, errorDescription = null) }
            _commands.tryEmit(WebViewCommand.Reload)
        }
    }

    fun pullToRefresh() {
        _browserState.update {
            it.copy(
                isRefreshing = true,
                hasLoadError = false,
                errorDescription = null
            )
        }
        _commands.tryEmit(WebViewCommand.Reload)
    }

    fun retryConnection() {
        val target = _browserState.value.currentUrl.ifBlank { ArenaUrls.HOME }
        _browserState.update {
            it.copy(
                hasLoadError = false,
                errorDescription = null,
                isLoading = true
            )
        }
        _commands.tryEmit(WebViewCommand.LoadUrl(target))
    }

    fun clearCacheAndReload() {
        _browserState.update {
            it.copy(
                hasLoadError = false,
                errorDescription = null,
                isLoading = true
            )
        }
        _commands.tryEmit(WebViewCommand.ClearCacheAndReload)
    }

    fun injectPromptToArena(promptText: String) {
        _commands.tryEmit(WebViewCommand.InjectPrompt(promptText))
    }

    fun onPageStarted(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
        val resolvedUrl = url?.takeIf { it.isNotBlank() } ?: _browserState.value.currentUrl
        _browserState.update {
            it.copy(
                currentUrl = resolvedUrl,
                activeSection = ArenaUrls.sectionForUrl(resolvedUrl),
                isLoading = true,
                hasLoadError = false,
                errorDescription = null,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
    }

    fun onPageFinished(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        val resolvedUrl = url?.takeIf { it.isNotBlank() } ?: _browserState.value.currentUrl
        _browserState.update {
            it.copy(
                currentUrl = resolvedUrl,
                pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: it.pageTitle,
                activeSection = ArenaUrls.sectionForUrl(resolvedUrl),
                loadProgress = 100,
                isLoading = false,
                isRefreshing = false,
                isInitialLoadFinished = true,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
        if (splashMinimumElapsed) {
            _showSplash.value = false
        }
    }

    fun onProgressChanged(progress: Int) {
        _browserState.update {
            it.copy(
                loadProgress = progress.coerceIn(0, 100),
                isLoading = progress in 1..99
            )
        }
        if (progress >= 90 && splashMinimumElapsed) {
            _showSplash.value = false
        }
    }

    fun onVisitedHistoryUpdated(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
        val resolvedUrl = url?.takeIf { it.isNotBlank() } ?: _browserState.value.currentUrl
        _browserState.update {
            it.copy(
                currentUrl = resolvedUrl,
                activeSection = ArenaUrls.sectionForUrl(resolvedUrl),
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
    }

    fun onScrollPositionChanged(isAtTop: Boolean) {
        if (_browserState.value.isAtTopOfPage != isAtTop) {
            _browserState.update { it.copy(isAtTopOfPage = isAtTop) }
        }
    }

    fun onMainFrameError(description: String?) {
        _browserState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                isInitialLoadFinished = true,
                hasLoadError = true,
                errorDescription = description?.takeIf { d -> d.isNotBlank() }
            )
        }
        if (splashMinimumElapsed) {
            _showSplash.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: PromptCategory?) {
        _selectedCategory.value = category
    }

    fun saveSnippet(
        id: Long?,
        title: String,
        content: String,
        category: PromptCategory,
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            promptRepository.saveSnippet(id, title, content, category, isPinned)
        }
    }

    fun toggleSnippetPin(id: Long) {
        viewModelScope.launch {
            promptRepository.togglePin(id)
        }
    }

    fun deleteSnippet(id: Long) {
        viewModelScope.launch {
            promptRepository.deleteSnippet(id)
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setKeepScreenAwake(enabled)
        }
    }

    fun setDesktopMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDesktopMode(enabled)
        }
    }
}

class ArenaViewModelFactory(
    private val promptRepository: PromptRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArenaViewModel::class.java)) {
            return ArenaViewModel(
                promptRepository = promptRepository,
                preferencesRepository = preferencesRepository,
                networkMonitor = networkMonitor
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
