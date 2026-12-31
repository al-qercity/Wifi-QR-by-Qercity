package com.example.qr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.SecurityType
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Encodes Wi-Fi credentials according to the standard ZXing `WIFI:` format
 * and renders crisp black-on-white QR bitmaps with a generous quiet zone.
 */
object WifiQrEncoder {

    /**
     * Escapes `\`, `;`, `,`, `:`, and `"` with a leading backslash.
     * Backslash is replaced first so subsequent escapes are not double-escaped.
     */
    fun escapeWifiField(value: String): String {
        return buildString(value.length + 8) {
            for (ch in value) {
                when (ch) {
                    '\\', ';', ',', ':', '"' -> {
                        append('\\')
                        append(ch)
                    }
                    else -> append(ch)
                }
            }
        }
    }

    /**
     * Builds the exact `WIFI:T:<type>;S:<ssid>;P:<password>;H:<true/false>;;` payload.
     * Omits `P:` when [securityType] is [SecurityType.NONE].
     */
    fun buildWifiPayload(
        ssid: String,
        password: String,
        securityType: SecurityType,
        isHidden: Boolean,
    ): String {
        val escapedSsid = escapeWifiField(ssid)
        val typeCode = securityType.qrTypeCode
        return if (securityType == SecurityType.NONE) {
            "WIFI:T:$typeCode;S:$escapedSsid;H:$isHidden;;"
        } else {
            val escapedPassword = escapeWifiField(password)
            "WIFI:T:$typeCode;S:$escapedSsid;P:$escapedPassword;H:$isHidden;;"
        }
    }

    /**
     * Renders a crisp black-on-white QR code bitmap with a 4-module quiet zone.
     */
    fun generateQrBitmap(
        payload: String,
        sizePx: Int = 960,
    ): Bitmap {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 4,
        )
        val matrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            hints,
        )
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) {
                    AndroidColor.BLACK
                } else {
                    AndroidColor.WHITE
                }
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * Composes a share/save-ready PNG bitmap: pure white card background,
     * black-on-white QR code with generous quiet zone, and the network name below it.
     */
    fun buildLabeledExportBitmap(
        context: Context,
        qrBitmap: Bitmap,
        ssid: String,
    ): Bitmap {
        val qrSize = 920
        val outerPadding = 84
        val textGap = 40
        val bottomPadding = 76
        val cardWidth = qrSize + outerPadding * 2

        val baseTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.nunito)
        }.getOrNull() ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = 54f
            typeface = boldTypeface
            letterSpacing = -0.01f
        }

        val maxTextWidth = qrSize - 16
        val textLayout = StaticLayout.Builder
            .obtain(ssid, 0, ssid.length, textPaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setLineSpacing(6f, 1f)
            .build()

        val cardHeight = outerPadding + qrSize + textGap + textLayout.height + bottomPadding
        val output = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        // Pure white background guarantees reliable camera scanning regardless of theme color.
        canvas.drawColor(AndroidColor.WHITE)

        val scaledQr = if (qrBitmap.width == qrSize && qrBitmap.height == qrSize) {
            qrBitmap
        } else {
            Bitmap.createScaledBitmap(qrBitmap, qrSize, qrSize, false)
        }
        val qrRect = RectF(
            outerPadding.toFloat(),
            outerPadding.toFloat(),
            (outerPadding + qrSize).toFloat(),
            (outerPadding + qrSize).toFloat(),
        )
        canvas.drawBitmap(scaledQr, null, qrRect, Paint().apply { isFilterBitmap = false })

        canvas.save()
        canvas.translate(
            outerPadding + 8f,
            (outerPadding + qrSize + textGap).toFloat(),
        )
        textLayout.draw(canvas)
        canvas.restore()

        if (scaledQr !== qrBitmap) {
            scaledQr.recycle()
        }
        return output
    }
}
