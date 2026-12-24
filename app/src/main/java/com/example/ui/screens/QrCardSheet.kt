package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.UserProfile
import com.example.data.buildProfileQrPayload
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.RecommendSoftGold
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaYellow
import com.example.ui.theme.SamvadaYellowDeep
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

fun generateQrBitmap(content: String, sizePx: Int = 640): Bitmap {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.MARGIN to 1,
        EncodeHintType.CHARACTER_SET to "UTF-8"
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val darkColor = android.graphics.Color.parseColor("#191919")
    val lightColor = android.graphics.Color.WHITE
    for (x in 0 until sizePx) {
        for (y in 0 until sizePx) {
            bitmap.setPixel(x, y, if (matrix[x, y]) darkColor else lightColor)
        }
    }
    return bitmap
}

private fun renderShareableQrCardBitmap(profile: UserProfile, qrBitmap: Bitmap): Bitmap {
    val width = 900
    val height = 1160
    val card = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(card)

    // Warm gold gradient backdrop
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                android.graphics.Color.parseColor("#FFF8CC"),
                android.graphics.Color.parseColor("#FEE500"),
                android.graphics.Color.parseColor("#F5D800")
            ),
            null,
            android.graphics.Shader.TileMode.CLAMP
        )
    }
    canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 64f, 64f, bgPaint)

    // Inner dark charcoal border frame
    val whiteCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
    }
    val innerRect = RectF(56f, 64f, width - 56f, height - 64f)
    canvas.drawRoundRect(innerRect, 52f, 52f, whiteCardPaint)

    val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#191919")
        textAlign = Paint.Align.CENTER
    }

    // Header
    inkPaint.textSize = 44f
    inkPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    canvas.drawText("संवादः", width / 2f, 152f, inkPaint)

    inkPaint.textSize = 36f
    canvas.drawText(profile.displayName.ifBlank { "संवाद-मित्रम्" }, width / 2f, 224f, inkPaint)

    val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#6B5600")
        textSize = 32f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("@${profile.handle}", width / 2f, 274f, handlePaint)

    // QR Code
    val qrSize = 560
    val qrLeft = (width - qrSize) / 2f
    val qrTop = 328f
    val qrFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = android.graphics.Color.parseColor("#FEE500")
    }
    canvas.drawRoundRect(
        RectF(qrLeft - 20f, qrTop - 20f, qrLeft + qrSize + 20f, qrTop + qrSize + 20f),
        36f, 36f, qrFramePaint
    )
    val scaledQr = Bitmap.createScaledBitmap(qrBitmap, qrSize, qrSize, false)
    canvas.drawBitmap(scaledQr, qrLeft, qrTop, null)

    // Center emblem on QR
    val centerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#FEE500")
    }
    val cx = width / 2f
    val cy = qrTop + qrSize / 2f
    canvas.drawCircle(cx, cy, 46f, whiteCardPaint)
    canvas.drawCircle(cx, cy, 38f, centerCirclePaint)
    inkPaint.textSize = 40f
    canvas.drawText("स", cx, cy + 14f, inkPaint)

    // UID pill
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#FFF8D6")
    }
    val pillRect = RectF(110f, 948f, width - 110f, 1022f)
    canvas.drawRoundRect(pillRect, 24f, 24f, pillPaint)
    val uidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#191919")
        textSize = 22f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
    }
    val shortUid = if (profile.id.length > 28) profile.id.take(28) + "…" else profile.id
    canvas.drawText("UID: $shortUid", width / 2f, 994f, uidPaint)

    // Footer hint
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#66666A")
        textSize = 24f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("स्कैन कृत्वा संवादं आरभस्व", width / 2f, 1068f, footerPaint)

    return card
}

private suspend fun shareQrCard(context: Context, profile: UserProfile, qrBitmap: Bitmap) {
    val file = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "qr_cards").apply { mkdirs() }
        val target = File(dir, "samvada_qr_${profile.handle.ifBlank { "user" }}.png")
        val cardBitmap = renderShareableQrCardBitmap(profile, qrBitmap)
        FileOutputStream(target).use { out ->
            cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        target
    }
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(
            Intent.EXTRA_TEXT,
            "संवादः — ${profile.displayName} (@${profile.handle})\nUID: ${profile.id}"
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "सङ्केतचिह्नं साझेदारी कुरु"))
}

@Composable
fun QrCardOverlay(
    visible: Boolean,
    profile: UserProfile,
    onDismiss: () -> Unit,
    onOpenScanner: (() -> Unit)? = null,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val payload = remember(profile.id) { buildProfileQrPayload(profile.id) }
    val qrBitmap = remember(payload) { generateQrBitmap(payload, sizePx = 560) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = SamvadaPureWhite,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("qr_card_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFFBE2), SamvadaPureWhite, SamvadaPureWhite)
                            )
                        )
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SamvadaYellow
                        ) {
                            Text(
                                text = "सङ्केतचिह्नम्",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SamvadaInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = CircleShape,
                            color = Color(0x14000000),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss)
                                .testTag("qr_card_close_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                    tint = SamvadaInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    SquircleAvatar(
                        source = AvatarPresets.resolve(profile.avatarPreset),
                        size = 64.dp,
                        borderWidth = 3.dp,
                        borderColor = SamvadaYellow
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = profile.displayName.ifBlank { "संवाद-मित्रम्" },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = SamvadaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${profile.handle}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF7A6100)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // QR Matrix inside stylized gold border with lotus emblem center
                    Box(
                        modifier = Modifier
                            .size(216.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(SamvadaPureWhite)
                            .border(3.dp, SamvadaYellowDeep, RoundedCornerShape(22.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QR कोडः ${profile.handle}",
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = SamvadaYellow,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(38.dp)
                                .border(3.dp, SamvadaPureWhite, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "स",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = SamvadaInk
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Copyable UID pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RecommendSoftGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Samvada UID", profile.id))
                                onCopied("UID अनुलिखितः! (@${profile.handle})")
                            }
                            .testTag("qr_copy_uid_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "UID: ${profile.id.take(18)}${if (profile.id.length > 18) "…" else ""}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SamvadaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "UID अनुलिख",
                                tint = SamvadaInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "अनेन संकेतेन मित्रैः सह झटिति संयोज्यताम्।",
                        style = MaterialTheme.typography.bodySmall,
                        color = SamvadaMutedText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    try {
                                        shareQrCard(context, profile, qrBitmap)
                                    } catch (_: Exception) {
                                        onCopied("साझेदारी विफला। कृपया पुनः प्रयतताम्।")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SamvadaInk,
                                contentColor = SamvadaPureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("qr_share_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("साझेदारी", fontWeight = FontWeight.Bold)
                        }

                        if (onOpenScanner != null) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDismiss()
                                    onOpenScanner()
                                },
                                shape = RoundedCornerShape(24.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, SamvadaInk),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_open_scanner_btn")
                            ) {
                                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = SamvadaInk, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("पठ्यताम्", color = SamvadaInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
