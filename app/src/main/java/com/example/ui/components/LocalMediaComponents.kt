package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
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
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

fun copyImageUriToInternalStorage(
    context: Context,
    uri: Uri,
    prefix: String = "media"
): String? {
    return runCatching {
        val dir = File(context.filesDir, "vakeeldesk_media").apply {
            if (!exists()) mkdirs()
        }
        val destFile = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
    }.getOrNull()
}

@Composable
fun rememberLocalImageBitmap(path: String, maxDimensionPx: Int = 1080): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = path, key2 = maxDimensionPx) {
        value = if (path.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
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
