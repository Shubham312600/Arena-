package com.example

import com.example.data.local.PromptCategory
import com.example.ui.ArenaSection
import com.example.ui.ArenaUrls
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun sectionForUrl_detectsArenaAndLeaderboard() {
        assertEquals(ArenaSection.ARENA, ArenaUrls.sectionForUrl("https://arena.ai/"))
        assertEquals(ArenaSection.ARENA, ArenaUrls.sectionForUrl("https://arena.ai/?mode=direct"))
        assertEquals(
            ArenaSection.LEADERBOARD,
            ArenaUrls.sectionForUrl("https://arena.ai/leaderboard")
        )
        assertEquals(
            ArenaSection.LEADERBOARD,
            ArenaUrls.sectionForUrl("https://arena.ai/leaderboard/coding")
        )
    }

    @Test
    fun promptCategory_fromName_fallsBackToCustom() {
        assertEquals(PromptCategory.CODING, PromptCategory.fromName("CODING"))
        assertEquals(PromptCategory.VISION, PromptCategory.fromName("vision"))
        assertEquals(PromptCategory.CUSTOM, PromptCategory.fromName("unknown_category"))
    }
}
