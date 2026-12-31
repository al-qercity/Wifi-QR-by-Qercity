package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ThemePreferences
import com.example.model.GeneratedQrResult
import com.example.model.SecurityType
import com.example.model.WifiQrUiState
import com.example.qr.WifiQrEncoder
import com.example.ui.theme.DefaultAccentColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shared Activity-scoped ViewModel so form inputs and the generated QR code
 * persist smoothly when navigating between Main and Settings.
 * Wi-Fi credentials live strictly in memory and are never written to disk.
 */
class WifiQrViewModel(application: Application) : AndroidViewModel(application) {

    private val themePreferences = ThemePreferences(application.applicationContext)

    val accentColor: StateFlow<Color> = themePreferences.accentColorFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DefaultAccentColor,
        )

    private val _uiState = MutableStateFlow(WifiQrUiState())
    val uiState: StateFlow<WifiQrUiState> = _uiState.asStateFlow()

    fun onSsidChanged(value: String) {
        _uiState.update {
            it.copy(
                ssid = value,
                ssidErrorRes = null,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordErrorRes = null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onSecurityTypeSelected(securityType: SecurityType) {
        _uiState.update { current ->
            current.copy(
                securityType = securityType,
                passwordErrorRes = if (!securityType.requiresPassword) null else current.passwordErrorRes,
            )
        }
    }

    fun onHiddenChanged(isHidden: Boolean) {
        _uiState.update { it.copy(isHidden = isHidden) }
    }

    /**
     * Validates inputs and generates a black-on-white QR code off the main thread.
     * Invokes [onResult] with a boolean indicating success, or an error string resource on failure.
     */
    fun createQrCode(onResult: (success: Boolean, errorRes: Int?) -> Unit) {
        val snapshot = _uiState.value
        val trimmedSsid = snapshot.ssid.trim()

        val ssidError = if (trimmedSsid.isEmpty()) R.string.error_ssid_required else null
        val passwordError = if (snapshot.securityType.requiresPassword && snapshot.password.isEmpty()) {
            R.string.error_password_required
        } else {
            null
        }

        if (ssidError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    ssidErrorRes = ssidError,
                    passwordErrorRes = passwordError,
                )
            }
            onResult(false, null)
            return
        }

        if (snapshot.isGenerating) return
        _uiState.update {
            it.copy(
                isGenerating = true,
                ssidErrorRes = null,
                passwordErrorRes = null,
            )
        }

        val appContext = getApplication<Application>().applicationContext
        val payload = WifiQrEncoder.buildWifiPayload(
            ssid = trimmedSsid,
            password = snapshot.password,
            securityType = snapshot.securityType,
            isHidden = snapshot.isHidden,
        )

        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching {
                    val previewBitmap = WifiQrEncoder.generateQrBitmap(payload = payload, sizePx = 960)
                    val exportBitmap = WifiQrEncoder.buildLabeledExportBitmap(
                        context = appContext,
                        qrBitmap = previewBitmap,
                        ssid = trimmedSsid,
                    )
                    GeneratedQrResult(
                        displaySsid = trimmedSsid,
                        payload = payload,
                        previewBitmap = previewBitmap,
                        exportBitmap = exportBitmap,
                    )
                }.getOrNull()
            }

            if (result != null) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        generatedQr = result,
                    )
                }
                onResult(true, null)
            } else {
                _uiState.update { it.copy(isGenerating = false) }
                onResult(false, R.string.error_qr_failed)
            }
        }
    }

    fun applyAccentColor(color: Color) {
        viewModelScope.launch {
            themePreferences.setAccentColor(color)
        }
    }

    fun resetAccentColor() {
        viewModelScope.launch {
            themePreferences.resetToDefault()
        }
    }
}
