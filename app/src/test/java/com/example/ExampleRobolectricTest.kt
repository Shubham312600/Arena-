package com.example

import android.content.Context
import android.net.Uri
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.PromptRepository
import com.example.data.local.ArenaDatabase
import com.example.data.local.PromptCategory
import com.example.ui.ArenaUrls
import com.example.ui.web.WebFileChooserBridge
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appName_matchesArenaAiBranding() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Arena AI", context.getString(R.string.app_name))
    }

    @Test
    fun urlRouting_keepsArenaAndAuthInAppAndExternalOutside() {
        assertTrue(ArenaUrls.isInAppUrl("https://arena.ai/"))
        assertTrue(ArenaUrls.isInAppUrl("https://arena.ai/leaderboard"))
        assertTrue(ArenaUrls.isInAppUrl("https://chat.lmarena.ai/"))
        assertTrue(ArenaUrls.isInAppUrl("https://accounts.google.com/o/oauth2/v2/auth"))
        assertFalse(ArenaUrls.isInAppUrl("https://example.org/article"))
        assertFalse(ArenaUrls.isInAppUrl("mailto:hello@example.com"))
    }

    @Test
    fun promptRepository_seedsAndPersistsCustomSnippets() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ArenaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = PromptRepository(db.promptSnippetDao())
            repo.seedDefaultsIfEmpty()
            val seeded = repo.snippets.first()
            assertTrue(seeded.isNotEmpty())

            repo.saveSnippet(
                id = null,
                title = "System Design Test",
                content = "Design a distributed rate limiter.",
                category = PromptCategory.CODING,
                isPinned = true
            )

            val updated = repo.snippets.first()
            val added = updated.first { it.title == "System Design Test" }
            assertEquals("Design a distributed rate limiter.", added.content)
            assertTrue(added.isPinned)

            repo.deleteSnippet(added.id)
            val afterDelete = repo.snippets.first()
            assertFalse(afterDelete.any { it.id == added.id })
        } finally {
            db.close()
        }
    }

    @Test
    fun fileChooserBridge_routesMediaAndDocumentsWithoutPermissions() {
        var singleMediaCalled = false
        var multiDocumentCalled = false
        val bridge = WebFileChooserBridge(
            launchSingleMedia = { singleMediaCalled = true },
            launchMultiMedia = {},
            launchSingleDocument = {},
            launchMultiDocuments = { multiDocumentCalled = true }
        )

        var receivedUris: Array<Uri>? = null
        val callback = ValueCallback<Array<Uri>> { value -> receivedUris = value }

        val imageParams = object : WebChromeClient.FileChooserParams() {
            override fun getMode(): Int = MODE_OPEN
            override fun getAcceptTypes(): Array<String> = arrayOf("image/png", "image/jpeg")
            override fun isCaptureEnabled(): Boolean = false
            override fun getTitle(): CharSequence? = null
            override fun getFilenameHint(): String? = null
            override fun createIntent() = android.content.Intent()
        }

        assertTrue(bridge.onShowFileChooser(callback, imageParams))
        assertTrue(singleMediaCalled)

        val expectedUri = Uri.parse("content://media/picker/1")
        bridge.deliverResult(listOf(expectedUri))
        assertEquals(1, receivedUris?.size)
        assertEquals(expectedUri, receivedUris?.first())

        var dismissedResult: Array<Uri>? = arrayOf(expectedUri)
        val docCallback = ValueCallback<Array<Uri>> { value -> dismissedResult = value }
        val docParams = object : WebChromeClient.FileChooserParams() {
            override fun getMode(): Int = MODE_OPEN_MULTIPLE
            override fun getAcceptTypes(): Array<String> = arrayOf("application/pdf", ".txt")
            override fun isCaptureEnabled(): Boolean = false
            override fun getTitle(): CharSequence? = null
            override fun getFilenameHint(): String? = null
            override fun createIntent() = android.content.Intent()
        }

        assertTrue(bridge.onShowFileChooser(docCallback, docParams))
        assertTrue(multiDocumentCalled)
        bridge.cancelPending()
        assertNull(dismissedResult)
    }
}
