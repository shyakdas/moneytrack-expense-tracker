// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.receipt

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.moneytrack.performance.FirebasePerformanceMonitor
import com.moneytrack.performance.PerformanceMonitor
import com.moneytrack.performance.TraceKey
import com.moneytrack.performance.TraceName
import com.moneytrack.performance.measure
import com.moneytrack.receipt.ReceiptScan
import com.moneytrack.receipt.ReceiptTextParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** What a scanned receipt gave us: the parsed fields and the saved picture. */
data class ScannedReceipt(
    val scan: ReceiptScan,
    val imageUri: Uri,
    val imageName: String,
)

/**
 * Reads a receipt photo on the phone. Google's document scanner takes the picture, and ML Kit's on-device
 * text recognition reads it, so nothing leaves the device.
 */
object ReceiptScanner {
    const val RECEIPTS_DIR = "receipts"

    fun scannerClient() = GmsDocumentScanning.getClient(
        GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(1)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build(),
    )

    /** Copies the scanned page into app storage, reads its text and parses it. */
    suspend fun read(
        context: Context,
        scannedPage: Uri,
        now: Long = System.currentTimeMillis(),
        performance: PerformanceMonitor = FirebasePerformanceMonitor,
    ): ScannedReceipt = performance.createTrace(TraceName.RECEIPT_READ).measure { trace ->
        withContext(Dispatchers.IO) {
            val directory = File(context.filesDir, RECEIPTS_DIR).apply { mkdirs() }
            val name = "receipt-$now.jpg"
            val file = File(directory, name)
            context.contentResolver.openInputStream(scannedPage).use { input ->
                requireNotNull(input) { "Scanned page can't be opened" }
                file.outputStream().use { output -> input.copyTo(output) }
            }
            val image = InputImage.fromFilePath(context, Uri.fromFile(file))
            val parser = ReceiptTextParser()
            var scan = parser.parse(recognize(image, devanagari = false), now)
            if (scan.amount == null) {
                trace.putMetric(TraceKey.DEVANAGARI_PASS, 1)
                val hindi = parser.parse(recognize(image, devanagari = true), now)
                if (hindi.amount != null) scan = hindi
            }
            trace.putMetric(TraceKey.AMOUNT_FOUND, if (scan.amount != null) 1 else 0)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            ScannedReceipt(scan = scan, imageUri = uri, imageName = name)
        }
    }

    private suspend fun recognize(image: InputImage, devanagari: Boolean): String {
        val client = if (devanagari) {
            TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
        } else {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        }
        return client.use { it.process(image).await().text }
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it) }
    addOnFailureListener { continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}
