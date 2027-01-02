package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

private const val CARD_W = 1080
private const val CARD_H = 1350

/**
 * Renders the advocate / legal partner digital visiting card as a crisp high-resolution PNG
 * matching the VakeelDesk Legal Partner navy-and-gold card layout.
 */
fun renderVisitingCardBitmap(card: AdvocateVisitingCardData): Bitmap {
    val bmp = Bitmap.createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val navyObsidian = Color.parseColor("#0B1528")
    val navyPrimary = Color.parseColor("#13233E")
    val gold = Color.parseColor("#D4AF37")
    val goldDeep = Color.parseColor("#C59B27")
    val slateText = Color.parseColor("#475569")
    val lightBg = Color.parseColor("#F1F5F9")
    val cardBoxBg = Color.parseColor("#F8FAFC")
    val borderCol = Color.parseColor("#E2E8F0")
    val greenCol = Color.parseColor("#16A34A")
    val darkSlate = Color.parseColor("#334155")

    // Soft outer backdrop
    canvas.drawColor(Color.parseColor("#EEF2F7"))

    // White rounded card frame with subtle shadow & gold accent
    val cardRect = RectF(44f, 44f, CARD_W - 44f, CARD_H - 44f)
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(28, 11, 21, 40)
    }
    canvas.drawRoundRect(
        RectF(cardRect.left, cardRect.top + 10f, cardRect.right, cardRect.bottom + 10f),
        48f,
        48f,
        shadowPaint
    )
    val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    canvas.drawRoundRect(cardRect, 48f, 48f, whitePaint)

    // Clip to card bounds for header banner
    canvas.save()
    val clipPath = android.graphics.Path().apply {
        addRoundRect(cardRect, 48f, 48f, android.graphics.Path.Direction.CW)
    }
    canvas.clipPath(clipPath)

    // Top Navy Dotted Header Banner
    val headerBottom = 284f
    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navyObsidian }
    canvas.drawRect(cardRect.left, cardRect.top, cardRect.right, headerBottom, headerPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(60, 148, 163, 184)
    }
    var dx = cardRect.left + 32f
    while (dx < cardRect.right) {
        var dy = cardRect.top + 28f
        while (dy < headerBottom) {
            canvas.drawCircle(dx, dy, 3.6f, dotPaint)
            dy += 52f
        }
        dx += 52f
    }

    // Gold hairline under header
    val goldLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
    canvas.drawRect(cardRect.left, headerBottom - 6f, cardRect.right, headerBottom, goldLinePaint)

    // Header Title: "VakeelDesk Legal Partner"
    val headerBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold
        textSize = 36f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.04f
    }
    canvas.drawText("VakeelDesk Legal Partner", CARD_W / 2f, cardRect.top + 78f, headerBrandPaint)

    // Bottom footer strip inside card
    val footerTop = cardRect.bottom - 90f
    canvas.drawRect(cardRect.left, footerTop, cardRect.right, cardRect.bottom, headerPaint)
    canvas.drawRect(cardRect.left, footerTop, cardRect.right, footerTop + 4f, goldLinePaint)
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FDE68A")
        textSize = 24f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("VakeelDesk Legal Partner  •  Verified Digital Card", CARD_W / 2f, footerTop + 55f, footerPaint)

    canvas.restore()

    // Gold border stroke around card
    val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 212, 175, 55)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    canvas.drawRoundRect(cardRect, 48f, 48f, outerBorderPaint)

    // Centered overlapping rounded-square avatar
    val avatarSize = 216f
    val avatarLeft = (CARD_W - avatarSize) / 2f
    val avatarTop = headerBottom - avatarSize / 2f + 8f
    val avatarRect = RectF(avatarLeft, avatarTop, avatarLeft + avatarSize, avatarTop + avatarSize)

    // White halo border
    canvas.drawRoundRect(
        RectF(avatarRect.left - 10f, avatarRect.top - 10f, avatarRect.right + 10f, avatarRect.bottom + 10f),
        52f,
        52f,
        whitePaint
    )

    val photoBmp = card.photoPath.takeIf { it.isNotBlank() }?.let { path ->
        runCatching {
            val f = File(path)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    }

    if (photoBmp != null) {
        val scaled = Bitmap.createScaledBitmap(photoBmp, avatarSize.toInt(), avatarSize.toInt(), true)
        val shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val matrix = android.graphics.Matrix().apply { setTranslate(avatarLeft, avatarTop) }
        shader.setLocalMatrix(matrix)
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
        canvas.drawRoundRect(avatarRect, 44f, 44f, imgPaint)
        photoBmp.recycle()
        scaled.recycle()
    } else {
        val monoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navyObsidian }
        canvas.drawRoundRect(avatarRect, 44f, 44f, monoBg)
        val monoBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(avatarRect, 44f, 44f, monoBorder)
        val ignored = setOf("adv", "adv.", "ca", "cs", "dr", "dr.", "mr", "mr.", "ms", "ms.", "smt", "shri")
        val words = card.name.replace(".", " ").split(Regex("\\s+")).filter { it.isNotBlank() && it.lowercase() !in ignored }
        val initials = when {
            words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "VD"
        }
        val monoText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 78f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(initials, avatarRect.centerX(), avatarRect.centerY() + 26f, monoText)
    }

    // Verified gold checkmark badge
    if (card.isVerified) {
        val badgeCx = avatarRect.right - 6f
        val badgeCy = avatarRect.bottom - 8f
        canvas.drawCircle(badgeCx, badgeCy, 32f, whitePaint)
        val goldBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        canvas.drawCircle(badgeCx, badgeCy, 26f, goldBadgePaint)
        val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyObsidian
            strokeWidth = 6f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val checkPath = android.graphics.Path().apply {
            moveTo(badgeCx - 10f, badgeCy + 1f)
            lineTo(badgeCx - 2f, badgeCy + 9f)
            lineTo(badgeCx + 12f, badgeCy - 8f)
        }
        canvas.drawPath(checkPath, checkPaint)
    }

    var cursorY = avatarRect.bottom + 72f

    // Name (centered wrapped)
    val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = navyObsidian
        textSize = 54f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    val textWidth = (CARD_W - 180)
    val nameLayout = StaticLayout.Builder.obtain(card.name, 0, card.name.length, namePaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setMaxLines(2)
        .build()
    canvas.save()
    canvas.translate(90f, cursorY - 46f)
    nameLayout.draw(canvas)
    canvas.restore()
    cursorY += nameLayout.height - 20f

    // Designation
    val rolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = goldDeep
        textSize = 25f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.08f
    }
    canvas.drawText(card.titleSubtitle.take(44), CARD_W / 2f, cursorY + 26f, rolePaint)
    cursorY += 62f

    // Court / City
    if (card.courtLocation.isNotBlank()) {
        val courtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateText
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(card.courtLocation.take(48), CARD_W / 2f, cursorY + 14f, courtPaint)
        cursorY += 48f
    }

    // Enrolment Pill
    val enrollLabel = "Enrolment: ${card.enrollmentNumber}"
    val enrollPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = navyPrimary
        textSize = 26f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val pillW = (enrollPaint.measureText(enrollLabel) + 84f).coerceAtMost(CARD_W - 140f)
    val pillRect = RectF((CARD_W - pillW) / 2f, cursorY + 12f, (CARD_W + pillW) / 2f, cursorY + 74f)
    val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightBg }
    val pillBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = borderCol
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    canvas.drawRoundRect(pillRect, 40f, 40f, pillBgPaint)
    canvas.drawRoundRect(pillRect, 40f, 40f, pillBorderPaint)
    canvas.drawText(enrollLabel, CARD_W / 2f, pillRect.centerY() + 9f, enrollPaint)
    cursorY = pillRect.bottom + 36f

    // 4 Quick Visual Tiles (Call, WhatsApp, Email, Court) mirroring the card format
    val tileLabels = listOf(
        Triple("Call", navyObsidian, card.phone.isNotBlank()),
        Triple("WhatsApp", greenCol, card.phone.isNotBlank()),
        Triple("Email", Color.parseColor("#CA9B1D"), card.email.isNotBlank()),
        Triple("Court", darkSlate, card.courtLocation.isNotBlank())
    )
    val totalRowW = CARD_W - 160f
    val gap = 22f
    val tileW = (totalRowW - gap * 3f) / 4f
    val tileH = 128f
    val tileBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBoxBg }
    val tileTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = navyObsidian
        textSize = 23f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val tileIconTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 28f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val symbols = listOf("☎", "WA", "@", "⚖")
    tileLabels.forEachIndexed { idx, (label, col, active) ->
        val left = 80f + idx * (tileW + gap)
        val rect = RectF(left, cursorY, left + tileW, cursorY + tileH)
        canvas.drawRoundRect(rect, 24f, 24f, tileBoxPaint)
        canvas.drawRoundRect(rect, 24f, 24f, pillBorderPaint)
        val circPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (active) col else Color.argb(120, Color.red(col), Color.green(col), Color.blue(col))
        }
        canvas.drawCircle(rect.centerX(), rect.top + 48f, 30f, circPaint)
        tileIconTextPaint.color = if (col == Color.parseColor("#CA9B1D")) navyObsidian else Color.WHITE
        canvas.drawText(symbols[idx], rect.centerX(), rect.top + 58f, tileIconTextPaint)
        canvas.drawText(label, rect.centerX(), rect.bottom - 18f, tileTextPaint)
    }
    cursorY += tileH + 34f

    // Chamber & Contact Details Box
    val boxTop = cursorY
    val boxBottom = (footerTop - 28f).coerceAtLeast(boxTop + 180f)
    val infoRect = RectF(80f, boxTop, CARD_W - 80f, boxBottom)
    canvas.drawRoundRect(infoRect, 28f, 28f, tileBoxPaint)
    canvas.drawRoundRect(infoRect, 28f, 28f, pillBorderPaint)

    val detailTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = navyObsidian
        textSize = 27f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val detailSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slateText
        textSize = 24f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    var iy = boxTop + 34f
    val innerW = (infoRect.width() - 64f).toInt()
    val chamberText = card.chamberAddress.ifBlank { "Registered Chamber • VakeelDesk Network" }
    val chLayout = StaticLayout.Builder.obtain(chamberText, 0, chamberText.length, detailTitlePaint, innerW)
        .setMaxLines(2)
        .build()
    canvas.save()
    canvas.translate(infoRect.left + 32f, iy)
    chLayout.draw(canvas)
    canvas.restore()
    iy += chLayout.height + 10f

    if (card.experienceLabel.isNotBlank()) {
        canvas.drawText(card.experienceLabel, infoRect.left + 32f, iy + 22f, detailSubPaint)
        iy += 38f
    }
    if (card.phone.isNotBlank() && iy < boxBottom - 36f) {
        canvas.drawText("Phone / WhatsApp: ${card.phone}", infoRect.left + 32f, iy + 24f, detailSubPaint)
        iy += 38f
    }
    if (card.email.isNotBlank() && iy < boxBottom - 26f) {
        canvas.drawText("Email: ${card.email}", infoRect.left + 32f, iy + 24f, detailSubPaint)
    }

    return bmp
}

private fun writeCardPngToCache(context: Context, card: AdvocateVisitingCardData): Uri? = runCatching {
    val dir = File(context.cacheDir, "cards").apply { mkdirs() }
    val safeName = card.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "partner" }
    val outFile = File(dir, "vakeeldesk_card_$safeName.png")
    val bitmap = renderVisitingCardBitmap(card)
    FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
    }
    bitmap.recycle()
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
}.getOrNull()

fun shareVisitingCardImage(
    context: Context,
    card: AdvocateVisitingCardData,
    preferWhatsApp: Boolean = false
) {
    val caption = buildVisitingCardShareText(card)
    val imageUri = writeCardPngToCache(context, card)
    if (imageUri == null) {
        if (preferWhatsApp) shareVisitingCardToWhatsApp(context, card)
        else shareVisitingCardChooser(context, card)
        return
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, imageUri)
        putExtra(Intent.EXTRA_SUBJECT, "${card.name} - VakeelDesk Legal Partner")
        putExtra(Intent.EXTRA_TEXT, caption)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    if (preferWhatsApp) {
        val waIntent = Intent(sendIntent).apply { `package` = "com.whatsapp" }
        val launchedWa = runCatching { context.startActivity(waIntent) }.isSuccess
        if (launchedWa) return
        val waBizIntent = Intent(sendIntent).apply { `package` = "com.whatsapp.w4b" }
        val launchedBiz = runCatching { context.startActivity(waBizIntent) }.isSuccess
        if (launchedBiz) return
    }
    runCatching {
        context.startActivity(Intent.createChooser(sendIntent, "Share Visiting Card Image"))
    }.onFailure {
        Toast.makeText(context, "Unable to open share sheet on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun saveVisitingCardImageToGallery(context: Context, card: AdvocateVisitingCardData) {
    val bitmap = runCatching { renderVisitingCardBitmap(card) }.getOrNull() ?: run {
        Toast.makeText(context, "Could not generate card image.", Toast.LENGTH_SHORT).show()
        return
    }
    val safeName = card.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "partner" }
    val fileName = "VakeelDesk_${safeName}_${System.currentTimeMillis() % 10000}.png"
    val saved = runCatching {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/VakeelDesk")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("MediaStore insert returned null")
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        } ?: error("OutputStream null")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        true
    }.getOrDefault(false)
    bitmap.recycle()
    Toast.makeText(
        context,
        if (saved) "Card image saved to Pictures/VakeelDesk" else "Share the card image directly via WhatsApp or Share.",
        Toast.LENGTH_SHORT
    ).show()
}
