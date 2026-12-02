package com.example.ui

import android.net.Uri
import com.example.data.local.PromptCategory
import com.example.data.local.PromptSnippet

/** Arena AI canonical URLs and in-app vs. external link routing rules. */
object ArenaUrls {
    const val HOME = "https://arena.ai/"
    const val LEADERBOARD = "https://arena.ai/leaderboard"

    private val inAppDomains = listOf(
        "arena.ai",
        "lmarena.ai",
        "lmsys.org",
        "accounts.google.com",
        "accounts.youtube.com",
        "github.com",
        "challenges.cloudflare.com",
        "cloudflare.com",
        "discord.com",
        "auth0.com",
        "clerk.accounts.dev",
        "supabase.co",
        "hcaptcha.com",
        "recaptcha.net"
    )

    fun isInAppUrl(url: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host?.lowercase() ?: return false
        return inAppDomains.any { domain ->
            host == domain || host.endsWith(".$domain")
        }
    }

    fun sectionForUrl(url: String): ArenaSection {
        val lower = url.lowercase()
        return if (lower.contains("/leaderboard")) {
            ArenaSection.LEADERBOARD
        } else {
            ArenaSection.ARENA
        }
    }
}

enum class ArenaSection {
    ARENA,
    LEADERBOARD
}

data class BrowserUiState(
    val currentUrl: String = ArenaUrls.HOME,
    val pageTitle: String = "Arena AI",
    val activeSection: ArenaSection = ArenaSection.ARENA,
    val loadProgress: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isInitialLoadFinished: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isAtTopOfPage: Boolean = true,
    val isOffline: Boolean = false,
    val hasLoadError: Boolean = false,
    val errorDescription: String? = null
)

data class PromptDrawerUiState(
    val snippets: List<PromptSnippet> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: PromptCategory? = null
)

sealed interface WebViewCommand {
    data class LoadUrl(val url: String) : WebViewCommand
    data object GoBack : WebViewCommand
    data object GoForward : WebViewCommand
    data object Reload : WebViewCommand
    data object StopLoading : WebViewCommand
    data object ClearCacheAndReload : WebViewCommand
    data class InjectPrompt(val promptText: String) : WebViewCommand
}
