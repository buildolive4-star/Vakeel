package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryNavyObsidian
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Compresses a picked image into a compact Base64 JPEG data URI so uploaded expert photos,
 * Academy posters, and Home banners sync seamlessly from Admin APK to User APK via Firestore.
 * Falls back to internal storage path if encoding exceeds the safe Firestore budget.
 */
fun copyImageUriToInternalStorage(
    context: Context,
    uri: Uri,
    prefix: String = "media"
): String? {
    return runCatching {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null
        if (rawBytes.isEmpty()) return null

        val maxSide = if (prefix.contains("banner", ignoreCase = true) || prefix.contains("academy", ignoreCase = true)) {
            640
        } else {
            360
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        var sample = 1
        val largest = maxOf(bounds.outWidth, bounds.outHeight)
        while (largest > 0 && (largest / sample) > maxSide * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: return@runCatching writeBytesToInternalFile(context, rawBytes, prefix)

        val scaled = scaleDownBitmap(decoded, maxSide)
        if (scaled !== decoded) decoded.recycle()

        var quality = 74
        var encodedUri: String? = null
        while (quality >= 42) {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val jpegBytes = out.toByteArray()
            if (jpegBytes.size <= 145_000) {
                val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                encodedUri = "data:image/jpeg;base64,$b64"
                break
            }
            quality -= 10
        }
        scaled.recycle()

        encodedUri ?: writeBytesToInternalFile(context, rawBytes, prefix)
    }.getOrNull()
}

private fun scaleDownBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDimension && h <= maxDimension) return bitmap
    val ratio = maxDimension.toFloat() / maxOf(w, h).toFloat()
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
}

private fun writeBytesToInternalFile(context: Context, bytes: ByteArray, prefix: String): String? {
    val dir = File(context.filesDir, "vakeeldesk_media").apply {
        if (!exists()) mkdirs()
    }
    val destFile = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg")
    FileOutputStream(destFile).use { it.write(bytes) }
    return if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
}

@Composable
fun rememberLocalImageBitmap(path: String, maxDimensionPx: Int = 1080): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = path, key2 = maxDimensionPx) {
        value = if (path.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    if (path.startsWith("data:image/", ignoreCase = true)) {
                        val b64Part = path.substringAfter("base64,", "")
                        if (b64Part.isBlank()) return@runCatching null
                        val bytes = Base64.decode(b64Part, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    } else {
                        val file = File(path)
                        if (!file.exists() || !file.isFile) return@runCatching null
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(file.absolutePath, bounds)
                        var sample = 1
                        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                        while (maxSide > 0 && (maxSide / sample) > maxDimensionPx) {
                            sample *= 2
                        }
                        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                        BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }
    return bitmap
}

@Composable
fun UploadedPhotoAvatar(
    photoPath: String,
    fallbackMonogram: String,
    contentDescription: String = "Profile photo",
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    borderColor: Color = LuxuryGold.copy(alpha = 0.7f),
    modifier: Modifier = Modifier
) {
    val localBitmap = rememberLocalImageBitmap(photoPath, maxDimensionPx = 480)
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = LuxuryNavyObsidian,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier.size(size)
    ) {
        if (localBitmap != null) {
            Image(
                bitmap = localBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LuxuryNavyObsidian),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fallbackMonogram.ifBlank { "VD" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontSize = (size.value * 0.36f).sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold,
                    maxLines = 1
                )
            }
        }
    }
}
