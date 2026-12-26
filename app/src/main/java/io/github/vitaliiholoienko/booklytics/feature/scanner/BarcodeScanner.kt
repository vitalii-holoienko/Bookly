package io.github.vitaliiholoienko.booklytics.feature.scanner

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import io.github.vitaliiholoienko.booklytics.domain.model.Isbn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed interface ScanResult {
    data class Success(val isbn: String) : ScanResult
    data object NotAnIsbn : ScanResult
    data object Cancelled : ScanResult
    data object Failed : ScanResult
}

suspend fun scanIsbn(context: Context): ScanResult = suspendCancellableCoroutine { continuation ->
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13)
        .enableAutoZoom()
        .build()
    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val isbn = barcode.rawValue?.let(Isbn::normalize)
            continuation.resume(if (isbn != null) ScanResult.Success(isbn) else ScanResult.NotAnIsbn)
        }
        .addOnCanceledListener { continuation.resume(ScanResult.Cancelled) }
        .addOnFailureListener { continuation.resume(ScanResult.Failed) }
}
