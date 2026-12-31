package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.LocalSoftPalette
import com.example.ui.theme.SoftBorderStroke
import com.example.ui.theme.colorToHex
import com.example.ui.theme.contrastInkFor
import com.example.ui.theme.readableAccentOnDark
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Separate modal dialog hosting the HSV color wheel and brightness slider.
 * Changes affect ONLY the live preview inside this dialog until the user taps "Apply".
 * Cancel, Back, or tapping outside closes the dialog without changing the app theme.
 */
@Composable
fun ColorWheelDialog(
    initialColor: Color,
    onApply: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalSoftPalette.current
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColor.toArgb(), it) }
    }

    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember(initialColor) { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.15f)) }

    val draftColor = remember(hue, saturation, brightness) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    }
    val draftOnAccent = contrastInkFor(draftColor)
    val draftOnDark = readableAccentOnDark(draftColor)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        SoftCard(
            cornerRadius = 30.dp,
            contentPadding = 22.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .testTag("color_wheel_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.dialog_color_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Live preview card inside the dialog (app theme outside stays untouched)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surfaceWell)
                        .border(1.dp, SoftBorderStroke, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(draftColor),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = draftOnAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.dialog_color_preview_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                            Text(
                                text = colorToHex(draftColor),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = draftOnDark,
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(draftColor)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.dialog_color_preview_button),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = draftOnAccent,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Hue + Saturation Color Wheel
                val wheelCd = stringResource(R.string.cd_color_wheel)
                HsvColorWheel(
                    hue = hue,
                    saturation = saturation,
                    brightness = brightness,
                    onChange = { newHue, newSat ->
                        hue = newHue
                        saturation = newSat
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .widthIn(max = 260.dp)
                        .aspectRatio(1f)
                        .semantics { contentDescription = wheelCd }
                        .testTag("color_wheel_canvas"),
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Brightness / Value slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_brightness),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                    )
                    Text(
                        text = "${(brightness * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary,
                    )
                }

                val sliderCd = stringResource(R.string.cd_brightness_slider)
                BrightnessSlider(
                    hue = hue,
                    saturation = saturation,
                    brightness = brightness,
                    onBrightnessChange = { brightness = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .semantics { contentDescription = sliderCd }
                        .testTag("brightness_slider"),
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Cancel and Apply buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SoftSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        testTag = "color_dialog_cancel_button",
                    )
                    SoftPrimaryButton(
                        text = stringResource(R.string.action_apply),
                        onClick = { onApply(draftColor) },
                        accentOverride = draftColor,
                        modifier = Modifier.weight(1f),
                        testTag = "color_dialog_apply_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun HsvColorWheel(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onChange: (hue: Float, saturation: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hueColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000),
        )
    }

    fun updateFromOffset(offset: Offset, size: Size) {
        val radius = minOf(size.width, size.height) / 2f
        if (radius <= 0f) return
        val cx = size.width / 2f
        val cy = size.height / 2f
        val dx = offset.x - cx
        val dy = offset.y - cy
        val distance = hypot(dx, dy)
        val clampedSat = (distance / radius).coerceIn(0f, 1f)
        var angleDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
        if (angleDeg < 0f) angleDeg += 360f
        onChange(angleDeg, clampedSat)
    }

    Box(
        modifier = modifier
            .shadow(10.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(CircleShape),
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        updateFromOffset(pos, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        updateFromOffset(change.position, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                },
        ) {
            val radius = minOf(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Hue sweep
            drawCircle(
                brush = Brush.sweepGradient(colors = hueColors, center = center),
                radius = radius,
                center = center,
            )
            // Saturation radial fade from white center to full hue edge
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
            // Subtle brightness overlay
            if (brightness < 1f) {
                drawCircle(
                    color = Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.85f)),
                    radius = radius,
                    center = center,
                )
            }
            // Crisp rim highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = radius - 1.dp.toPx(),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )

            // Selector handle
            val angleRad = hue * PI / 180.0
            val handleX = center.x + (radius - 4.dp.toPx()) * saturation * cos(angleRad).toFloat()
            val handleY = center.y + (radius - 4.dp.toPx()) * saturation * sin(angleRad).toFloat()
            val selectedColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))

            drawCircle(
                color = Color.Black.copy(alpha = 0.5f),
                radius = 13.dp.toPx(),
                center = Offset(handleX, handleY),
            )
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = Offset(handleX, handleY),
                style = Stroke(width = 3.dp.toPx()),
            )
            drawCircle(
                color = selectedColor,
                radius = 8.5.dp.toPx(),
                center = Offset(handleX, handleY),
            )
        }
    }
}

@Composable
private fun BrightnessSlider(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minBrightness = 0.15f
    val fullBrightColor = remember(hue, saturation) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 1f)))
    }
    val darkColor = remember(hue, saturation) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, minBrightness)))
    }
    val currentColor = remember(hue, saturation, brightness) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    }

    fun updateFromX(x: Float, width: Float) {
        val horizontalInset = 14f
        val usable = (width - horizontalInset * 2f).coerceAtLeast(1f)
        val fraction = ((x - horizontalInset) / usable).coerceIn(0f, 1f)
        onBrightnessChange(minBrightness + fraction * (1f - minBrightness))
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    updateFromX(pos.x, size.width.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromX(change.position.x, size.width.toFloat())
                }
            },
    ) {
        val trackHeight = 16.dp.toPx()
        val thumbRadius = 12.dp.toPx()
        val startX = thumbRadius
        val endX = size.width - thumbRadius
        val centerY = size.height / 2f

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(darkColor, fullBrightColor),
                startX = startX,
                endX = endX,
            ),
            topLeft = Offset(0f, centerY - trackHeight / 2f),
            size = Size(size.width, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(0f, centerY - trackHeight / 2f),
            size = Size(size.width, trackHeight),
            cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            style = Stroke(width = 1.dp.toPx()),
        )

        val fraction = ((brightness - minBrightness) / (1f - minBrightness)).coerceIn(0f, 1f)
        val thumbX = startX + fraction * (endX - startX)
        drawCircle(
            color = Color.Black.copy(alpha = 0.45f),
            radius = thumbRadius + 2.dp.toPx(),
            center = Offset(thumbX, centerY),
        )
        drawCircle(
            color = Color.White,
            radius = thumbRadius,
            center = Offset(thumbX, centerY),
        )
        drawCircle(
            color = currentColor,
            radius = thumbRadius - 3.dp.toPx(),
            center = Offset(thumbX, centerY),
        )
    }
}
