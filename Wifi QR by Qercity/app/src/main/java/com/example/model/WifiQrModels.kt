package com.example.model

import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.example.R

/**
 * Supported Wi-Fi authentication schemes mapped to their ZXing `WIFI:` payload type tokens.
 */
enum class SecurityType(
    @param:StringRes val labelRes: Int,
    val qrTypeCode: String,
    val requiresPassword: Boolean,
) {
    WPA_WPA2(
        labelRes = R.string.security_wpa_wpa2,
        qrTypeCode = "WPA",
        requiresPassword = true,
    ),
    WPA3(
        labelRes = R.string.security_wpa3,
        qrTypeCode = "SAE",
        requiresPassword = true,
    ),
    WEP(
        labelRes = R.string.security_wep,
        qrTypeCode = "WEP",
        requiresPassword = true,
    ),
    NONE(
        labelRes = R.string.security_none,
        qrTypeCode = "nopass",
        requiresPassword = false,
    ),
}

/**
 * Holds a generated QR code strictly in memory (never written to disk automatically).
 */
data class GeneratedQrResult(
    val displaySsid: String,
    val payload: String,
    val previewBitmap: Bitmap,
    val exportBitmap: Bitmap,
)

/**
 * Memory-only UI state for the Wi-Fi QR generator screen.
 */
data class WifiQrUiState(
    val ssid: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val securityType: SecurityType = SecurityType.WPA_WPA2,
    val isHidden: Boolean = false,
    @param:StringRes val ssidErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    val isGenerating: Boolean = false,
    val generatedQr: GeneratedQrResult? = null,
)
