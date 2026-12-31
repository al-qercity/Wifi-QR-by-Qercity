package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.export.QrExportHelper
import com.example.model.GeneratedQrResult
import com.example.model.SecurityType
import com.example.model.WifiQrUiState
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftIconButton
import com.example.ui.components.SoftPrimaryButton
import com.example.ui.components.SoftSecondaryButton
import com.example.ui.components.SoftSecuritySelector
import com.example.ui.components.SoftSwitch
import com.example.ui.components.SoftTextField
import com.example.ui.theme.DarkInk
import com.example.ui.theme.LocalSoftPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    uiState: WifiQrUiState,
    onSsidChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSecurityTypeSelected: (SecurityType) -> Unit,
    onHiddenChanged: (Boolean) -> Unit,
    onCreateQr: (onResult: (success: Boolean, errorRes: Int?) -> Unit) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSoftPalette.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var qrCardOffsetY by remember { mutableStateOf(0f) }

    val savedMsg = stringResource(R.string.msg_saved_to_gallery)
    val saveFailedMsg = stringResource(R.string.error_save_failed)
    val shareFailedMsg = stringResource(R.string.error_share_failed)
    val permissionDeniedMsg = stringResource(R.string.error_permission_denied)

    val triggerSave: (GeneratedQrResult) -> Unit = { qr ->
        scope.launch {
            val ok = QrExportHelper.saveQrToGallery(
                context = context,
                bitmap = qr.exportBitmap,
                ssid = qr.displaySsid,
            )
            snackbarHostState.showSnackbar(if (ok) savedMsg else saveFailedMsg)
        }
    }

    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val currentQr = uiState.generatedQr
        if (granted && currentQr != null) {
            triggerSave(currentQr)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(permissionDeniedMsg)
            }
        }
    }

    val handleSaveClick: (GeneratedQrResult) -> Unit = { qr ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ writes directly to MediaStore Pictures/WifiQR with zero permissions.
            triggerSave(qr)
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                triggerSave(qr)
            } else {
                legacyPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    val handleCreateClick: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        onCreateQr { success, errorRes ->
            if (success) {
                scope.launch {
                    delay(180)
                    scrollState.animateScrollTo(
                        value = qrCardOffsetY.toInt().coerceAtLeast(scrollState.maxValue),
                        animationSpec = tween(durationMillis = 360),
                    )
                }
            } else if (errorRes != null) {
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(errorRes))
                }
            }
        }
    }

    Scaffold(
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 12.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = palette.surfaceRaisedTop,
                    contentColor = palette.textPrimary,
                )
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .drawBehind {
                    // Subtle ambient tint in top corner for quiet depth on the dark surface
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.06f),
                            radius = size.maxDimension * 0.55f,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.06f),
                        radius = size.maxDimension * 0.55f,
                    )
                }
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .imePadding()
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header row with app name and Settings icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.main_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    SoftIconButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_open_settings),
                        onClick = onOpenSettings,
                        iconTint = palette.accentOnDark,
                        testTag = "open_settings_button",
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Main input form card
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    SoftTextField(
                        value = uiState.ssid,
                        onValueChange = onSsidChanged,
                        label = stringResource(R.string.label_ssid),
                        placeholder = stringResource(R.string.placeholder_ssid),
                        leadingIcon = Icons.Rounded.Wifi,
                        errorText = uiState.ssidErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = if (uiState.securityType.requiresPassword) {
                                ImeAction.Next
                            } else {
                                ImeAction.Done
                            },
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = { handleCreateClick() },
                        ),
                        testTag = "ssid_input",
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = stringResource(R.string.label_security),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                    )
                    SoftSecuritySelector(
                        selected = uiState.securityType,
                        onSelect = onSecurityTypeSelected,
                    )

                    // Hide password field cleanly when security type is None
                    AnimatedVisibility(
                        visible = uiState.securityType.requiresPassword,
                        enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(160)),
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(20.dp))
                            SoftTextField(
                                value = uiState.password,
                                onValueChange = onPasswordChanged,
                                label = stringResource(R.string.label_password),
                                placeholder = stringResource(R.string.placeholder_password),
                                leadingIcon = Icons.Rounded.Key,
                                errorText = uiState.passwordErrorRes?.let { stringResource(it) },
                                visualTransformation = if (uiState.isPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { handleCreateClick() },
                                ),
                                testTag = "password_input",
                                trailingContent = {
                                    IconButton(
                                        onClick = onTogglePasswordVisibility,
                                        modifier = Modifier.testTag("toggle_password_visibility_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isPasswordVisible) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = stringResource(
                                                if (uiState.isPasswordVisible) {
                                                    R.string.cd_hide_password
                                                } else {
                                                    R.string.cd_show_password
                                                },
                                            ),
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Hidden network switch row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.label_hidden_network),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = stringResource(R.string.hint_hidden_network),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        SoftSwitch(
                            checked = uiState.isHidden,
                            onCheckedChange = onHiddenChanged,
                            testTag = "hidden_network_switch",
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    SoftPrimaryButton(
                        text = if (uiState.isGenerating) {
                            stringResource(R.string.action_creating_qr)
                        } else {
                            stringResource(R.string.action_create_qr)
                        },
                        leadingIcon = Icons.Rounded.QrCode2,
                        onClick = handleCreateClick,
                        enabled = !uiState.isGenerating,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "create_qr_button",
                    )
                }

                // Inline generated QR code result card below the form
                AnimatedVisibility(
                    visible = uiState.generatedQr != null,
                    enter = expandVertically(tween(280)) + fadeIn(tween(280)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        qrCardOffsetY = coordinates.positionInParent().y
                    },
                ) {
                    val qr = uiState.generatedQr
                    if (qr != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(20.dp))

                            SoftCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_result_card"),
                            ) {
                                // Pure white quiet-zone container so the QR always scans reliably
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 20.dp, vertical = 20.dp),
                                ) {
                                    Image(
                                        bitmap = qr.previewBitmap.asImageBitmap(),
                                        contentDescription = stringResource(
                                            R.string.cd_qr_code,
                                            qr.displaySsid,
                                        ),
                                        contentScale = ContentScale.Fit,
                                        filterQuality = FilterQuality.None,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 280.dp)
                                            .aspectRatio(1f)
                                            .testTag("qr_code_image"),
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = qr.displaySsid,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = DarkInk,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("qr_network_name"),
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.hint_scan_to_connect),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    SoftSecondaryButton(
                                        text = stringResource(R.string.action_share),
                                        leadingIcon = Icons.Rounded.Share,
                                        onClick = {
                                            scope.launch {
                                                val ok = QrExportHelper.shareQrBitmap(
                                                    context = context,
                                                    bitmap = qr.exportBitmap,
                                                    ssid = qr.displaySsid,
                                                )
                                                if (!ok) {
                                                    snackbarHostState.showSnackbar(shareFailedMsg)
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTag = "share_qr_button",
                                    )
                                    SoftSecondaryButton(
                                        text = stringResource(R.string.action_save_to_gallery),
                                        leadingIcon = Icons.Rounded.Download,
                                        onClick = { handleSaveClick(qr) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "save_qr_button",
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.privacy_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
        }
    }
}
