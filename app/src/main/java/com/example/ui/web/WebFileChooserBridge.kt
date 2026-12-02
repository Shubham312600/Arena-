package com.example.ui.web

import android.net.Uri
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

class WebFileChooserBridge(
    private val launchSingleMedia: (PickVisualMediaRequest) -> Unit,
    private val launchMultiMedia: (PickVisualMediaRequest) -> Unit,
    private val launchSingleDocument: (Array<String>) -> Unit,
    private val launchMultiDocuments: (Array<String>) -> Unit
) {
    private var pendingCallback: ValueCallback<Array<Uri>>? = null

    fun onShowFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: WebChromeClient.FileChooserParams?
    ): Boolean {
        cancelPending()
        if (filePathCallback == null) return false
        pendingCallback = filePathCallback

        val isMultiple =
            fileChooserParams?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
        val acceptTypes = fileChooserParams?.acceptTypes
            ?.flatMap { it.split(",") }
            ?.map { it.trim().lowercase() }
            ?.filter { it.isNotBlank() }
            .orEmpty()

        val wantsImagesOnly = acceptTypes.isNotEmpty() &&
            acceptTypes.all { it.startsWith("image/") || it in IMAGE_EXTENSIONS }
        val wantsVideoOnly = acceptTypes.isNotEmpty() &&
            acceptTypes.all { it.startsWith("video/") || it in VIDEO_EXTENSIONS }
        val wantsVisualMediaOnly = acceptTypes.isNotEmpty() &&
            acceptTypes.all {
                it.startsWith("image/") ||
                    it.startsWith("video/") ||
                    it in IMAGE_EXTENSIONS ||
                    it in VIDEO_EXTENSIONS
            }

        return runCatching {
            when {
                wantsImagesOnly -> {
                    val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    if (isMultiple) launchMultiMedia(request) else launchSingleMedia(request)
                }
                wantsVideoOnly -> {
                    val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    if (isMultiple) launchMultiMedia(request) else launchSingleMedia(request)
                }
                wantsVisualMediaOnly -> {
                    val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    if (isMultiple) launchMultiMedia(request) else launchSingleMedia(request)
                }
                else -> {
                    val mimeTypes = normalizeMimeTypes(acceptTypes)
                    if (isMultiple) launchMultiDocuments(mimeTypes) else launchSingleDocument(mimeTypes)
                }
            }
            true
        }.getOrElse {
            cancelPending()
            false
        }
    }

    fun deliverResult(uris: List<Uri>) {
        val callback = pendingCallback
        pendingCallback = null
        callback?.onReceiveValue(uris.takeIf { it.isNotEmpty() }?.toTypedArray())
    }

    fun cancelPending() {
        val callback = pendingCallback
        pendingCallback = null
        callback?.onReceiveValue(null)
    }

    private fun normalizeMimeTypes(rawTypes: List<String>): Array<String> {
        if (rawTypes.isEmpty()) return arrayOf("*/*")
        val normalized = rawTypes.mapNotNull { type ->
            when {
                type.contains("/") -> type
                type == ".pdf" -> "application/pdf"
                type == ".txt" || type == ".md" -> "text/plain"
                type == ".csv" -> "text/csv"
                type == ".json" -> "application/json"
                type in IMAGE_EXTENSIONS -> "image/*"
                type in VIDEO_EXTENSIONS -> "video/*"
                else -> null
            }
        }.distinct()
        return if (normalized.isEmpty()) arrayOf("*/*") else normalized.toTypedArray()
    }

    private companion object {
        val IMAGE_EXTENSIONS = setOf(".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp", ".heic")
        val VIDEO_EXTENSIONS = setOf(".mp4", ".mov", ".webm", ".mkv")
    }
}

@Composable
fun rememberWebFileChooserBridge(): WebFileChooserBridge {
    val bridgeHolder = remember { arrayOfNulls<WebFileChooserBridge>(1) }

    val singleMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        bridgeHolder[0]?.deliverResult(listOfNotNull(uri))
    }

    val multiMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        bridgeHolder[0]?.deliverResult(uris)
    }

    val singleDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        bridgeHolder[0]?.deliverResult(listOfNotNull(uri))
    }

    val multiDocumentsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        bridgeHolder[0]?.deliverResult(uris)
    }

    val bridge = remember(
        singleMediaLauncher,
        multiMediaLauncher,
        singleDocumentLauncher,
        multiDocumentsLauncher
    ) {
        WebFileChooserBridge(
            launchSingleMedia = { request -> singleMediaLauncher.launch(request) },
            launchMultiMedia = { request -> multiMediaLauncher.launch(request) },
            launchSingleDocument = { mimeTypes -> singleDocumentLauncher.launch(mimeTypes) },
            launchMultiDocuments = { mimeTypes -> multiDocumentsLauncher.launch(mimeTypes) }
        ).also { bridgeHolder[0] = it }
    }

    DisposableEffect(bridge) {
        onDispose {
            bridge.cancelPending()
        }
    }

    return bridge
}
