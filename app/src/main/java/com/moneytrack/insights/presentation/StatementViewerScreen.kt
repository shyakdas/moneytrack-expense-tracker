// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod")

package com.moneytrack.insights.presentation

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import com.moneytrack.R
import com.moneytrack.insights.monthly.StatementMonth
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ui.components.calm.CalmTopBar
import ui.components.calm.ScreenPadding
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.theme.AppTheme

/** Shows a saved monthly statement page by page, with buttons to share it or save a copy. */
@Composable
fun StatementViewerRoute(
    monthKey: String,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val month = remember(monthKey) { StatementMonth.fromKey(monthKey) }
    val file = remember(monthKey) { statementFile(context, monthKey) }
    val title = month?.label().orEmpty()
    val scope = rememberCoroutineScope()
    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) { copyTo(context, file, uri) }
                val message = if (saved) R.string.statement_saved else R.string.statement_save_failed
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val renderer = remember(file) { StatementPages.open(file) }
    DisposableEffect(renderer) { onDispose { renderer?.close() } }

    Scaffold(
        containerColor = AppTheme.colors.background,
        topBar = { CalmTopBar(title = title, onBack = onBackClick) },
        bottomBar = {
            if (renderer != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LargeButton(
                        text = stringResource(id = R.string.statement_share),
                        onClick = { shareStatement(context, file, title) },
                        modifier = Modifier.weight(1f),
                        leadingIcon = Icons.Outlined.Share,
                    )
                    LargeButton(
                        text = stringResource(id = R.string.statement_save_copy),
                        onClick = { saveLauncher.launch("MoneyTrack-${file.nameWithoutExtension}.pdf") },
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.SECONDARY,
                        leadingIcon = Icons.Outlined.Download,
                    )
                }
            }
        },
    ) { innerPadding ->
        if (renderer == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(ScreenPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.statement_open_failed),
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(count = renderer.pageCount) { index -> StatementPage(renderer, index) }
            }
        }
    }
}

@Composable
private fun StatementPage(
    pages: StatementPages,
    index: Int,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, pages, index) { value = pages.render(index) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(pages.aspectRatio)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = stringResource(id = R.string.statement_page, index + 1),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Draws the statement's pages one at a time; the renderer can only have one page open. */
private class StatementPages(
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
) {
    private val mutex = Mutex()
    val pageCount: Int = renderer.pageCount
    val aspectRatio: Float = renderer.openPage(0).use { it.width.toFloat() / it.height }

    suspend fun render(index: Int): Bitmap? = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                renderer.openPage(index).use { page ->
                    val width = RENDER_WIDTH
                    val height = (width * page.height.toFloat() / page.width).toInt()
                    createBitmap(width, height).also { bitmap ->
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }.getOrNull()
        }
    }

    fun close() {
        runCatching { renderer.close() }
        runCatching { descriptor.close() }
    }

    companion object {
        private const val RENDER_WIDTH = 1080

        fun open(file: File): StatementPages? = runCatching {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(descriptor)
            if (renderer.pageCount == 0) error("Empty statement")
            StatementPages(descriptor, renderer)
        }.getOrNull()
    }
}

internal fun statementFile(context: Context, monthKey: String): File =
    File(File(context.filesDir, "statements"), "$monthKey.pdf")

private fun shareStatement(context: Context, file: File, title: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, context.getString(R.string.statement_share)))
}

private fun copyTo(context: Context, file: File, uri: Uri): Boolean = runCatching {
    context.contentResolver.openOutputStream(uri)?.use { output ->
        file.inputStream().use { input -> input.copyTo(output) }
    } ?: error("No output")
}.isSuccess
