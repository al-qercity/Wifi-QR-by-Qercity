package com.example.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Handles privacy-friendly exporting of generated Wi-Fi QR images via
 * FileProvider (for Share) and MediaStore (for Save to gallery).
 */
object QrExportHelper {

    private const val SHARED_DIR_NAME = "shared_qr"
    private const val GALLERY_FOLDER = "WifiQR"

    /**
     * Writes [bitmap] as a temporary PNG in app cache and opens the system share sheet.
     * Returns true if the share sheet launched successfully.
     */
    suspend fun shareQrBitmap(
        context: Context,
        bitmap: Bitmap,
        ssid: String,
    ): Boolean {
        val shareFile = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, SHARED_DIR_NAME).apply { mkdirs() }
                // Clean old cached QR images so credentials don't linger longer than needed.
                dir.listFiles()?.forEach { it.delete() }
                val fileName = "${sanitizeFileName(ssid)}_wifi_qr.png"
                val file = File(dir, fileName)
                FileOutputStream(file).use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        error("Bitmap compression failed")
                    }
                }
                file
            }.getOrNull()
        } ?: return false

        return runCatching {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, shareFile)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_subject, ssid))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(
                sendIntent,
                context.getString(R.string.share_chooser_title),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    /**
     * Saves [bitmap] into `Pictures/WifiQR` using MediaStore.
     * Requires zero runtime permissions on Android 10+ (API 29+).
     */
    suspend fun saveQrToGallery(
        context: Context,
        bitmap: Bitmap,
        ssid: String,
    ): Boolean = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val fileName = "${sanitizeFileName(ssid)}_wifi_qr_${System.currentTimeMillis()}.png"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/$GALLERY_FOLDER",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val uri = resolver.insert(collection, values) ?: return@withContext false

        val wroteSuccessfully = runCatching {
            resolver.openOutputStream(uri)?.use { stream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                    error("Bitmap compression failed")
                }
            } ?: error("Output stream unavailable")
            true
        }.getOrDefault(false)

        if (!wroteSuccessfully) {
            resolver.delete(uri, null, null)
            return@withContext false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val completeValues = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            resolver.update(uri, completeValues, null, null)
        }
        true
    }

    internal fun sanitizeFileName(raw: String): String {
        val cleaned = raw.trim()
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('_')
            .take(40)
        return cleaned.ifEmpty { "network" }
    }
}
