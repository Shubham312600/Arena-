package com.example.data

import com.example.data.local.PromptCategory
import com.example.data.local.PromptSnippet
import com.example.data.local.PromptSnippetDao
import kotlinx.coroutines.flow.Flow

/** Repository managing local Arena AI prompt snippets and starter template seeding. */
class PromptRepository(
    private val dao: PromptSnippetDao
) {
    val snippets: Flow<List<PromptSnippet>> = dao.observeAll()

    suspend fun seedDefaultsIfEmpty() {
        if (dao.count() > 0) return
        val now = System.currentTimeMillis()
        dao.insertAll(
            listOf(
                PromptSnippet(
                    title = "Blind Code Refactor Test",
                    content = "Refactor the following function for clarity, time complexity, and edge-case safety. Explain every trade-off concisely and include unit tests.",
                    category = PromptCategory.CODING.name,
                    isPinned = true,
                    updatedAt = now - 1_000L
                ),
                PromptSnippet(
                    title = "Multi-Step Logic Stress Test",
                    content = "Solve this problem step by step. Before giving your final answer, double-check every assumption and explicitly verify whether any edge case breaks your solution.",
                    category = PromptCategory.REASONING.name,
                    isPinned = true,
                    updatedAt = now - 2_000L
                ),
                PromptSnippet(
                    title = "UI/UX Critique from Screenshot",
                    content = "Analyze this uploaded interface screenshot. Identify the top 3 visual hierarchy, spacing, or accessibility issues and propose specific fixes.",
                    category = PromptCategory.VISION.name,
                    isPinned = false,
                    updatedAt = now - 3_000L
                ),
                PromptSnippet(
                    title = "Executive Summary Distiller",
                    content = "Summarize the key points below into 5 high-signal bullet points for a technical decision maker. Keep it under 150 words with zero filler.",
                    category = PromptCategory.WRITING.name,
                    isPinned = false,
                    updatedAt = now - 4_000L
                ),
                PromptSnippet(
                    title = "Kotlin Coroutines Debug",
                    content = "Diagnose potential race conditions, structured concurrency leaks, or main-thread blocking calls in this Kotlin code and provide a clean idiomatic fix.",
                    category = PromptCategory.CODING.name,
                    isPinned = false,
                    updatedAt = now - 5_000L
                )
            )
        )
    }

    suspend fun saveSnippet(
        id: Long?,
        title: String,
        content: String,
        category: PromptCategory,
        isPinned: Boolean = false
    ) {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()
        if (trimmedTitle.isEmpty() || trimmedContent.isEmpty()) return

        if (id == null || id == 0L) {
            dao.insert(
                PromptSnippet(
                    title = trimmedTitle,
                    content = trimmedContent,
                    category = category.name,
                    isPinned = isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.update(
                PromptSnippet(
                    id = id,
                    title = trimmedTitle,
                    content = trimmedContent,
                    category = category.name,
                    isPinned = isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun togglePin(id: Long) {
        dao.togglePin(id)
    }

    suspend fun deleteSnippet(id: Long) {
        dao.deleteById(id)
    }
}
