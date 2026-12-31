package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SecurityType
import com.example.ui.theme.LocalSoftPalette
import com.example.ui.theme.SoftBorderStroke
import com.example.ui.theme.SoftHighlightStroke
import com.example.ui.theme.contrastInkFor
import com.example.ui.theme.darkenColor
import com.example.ui.theme.lightenColor

/**
 * Soft, puffy, rounded container with gentle top-left specular highlight
 * and deep outer shadow.
 */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    contentPadding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSoftPalette.current
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.75f),
                spotColor = Color.Black.copy(alpha = 0.85f),
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.surfaceRaisedTop,
                        palette.surfaceRaised,
                        palette.surfaceRaisedBottom,
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SoftHighlightStroke,
                        Color.White.copy(alpha = 0.04f),
                        Color.Black.copy(alpha = 0.45f),
                    ),
                ),
                shape = shape,
            )
            .drawBehind {
                // Soft inner top sheen for rounded depth
                val r = cornerRadius.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.28f,
                    ),
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .padding(contentPadding),
    ) {
        Column(content = content)
    }
}

/**
 * Recessed rounded input field with subtle inner shadow, focus highlight ring,
 * optional trailing icon, and inline error label.
 */
@Composable
fun SoftTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String = "",
    errorText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val palette = LocalSoftPalette.current
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)

    val borderColor by animateColorAsState(
        targetValue = when {
            errorText != null -> palette.error
            isFocused -> palette.accentOnDark
            else -> SoftBorderStroke
        },
        animationSpec = tween(durationMillis = 180),
        label = "field_border",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (errorText != null) palette.error else palette.textSecondary,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            darkenColor(palette.surfaceWell, 0.22f),
                            palette.surfaceWell,
                            palette.surfaceWellHighlight.copy(alpha = 0.7f),
                        ),
                    ),
                )
                .border(
                    width = if (isFocused || errorText != null) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = shape,
                )
                .drawBehind {
                    // Subtle top-inner recess shadow
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = 20f,
                        ),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    )
                }
                .padding(start = 16.dp, end = if (trailingContent != null) 4.dp else 16.dp),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = when {
                    errorText != null -> palette.error
                    isFocused -> palette.accentOnDark
                    else -> palette.textMuted
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.accentOnDark),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
                )
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }

        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = palette.error,
                modifier = Modifier.padding(start = 8.dp, top = 6.dp),
            )
        }
    }
}

/**
 * Rounded puffy accent primary button with top specular sheen, spring press feel,
 * and automatic contrast text/icon ink.
 */
@Composable
fun SoftPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    accentOverride: Color? = null,
    testTag: String = "",
) {
    val palette = LocalSoftPalette.current
    val baseColor = accentOverride ?: palette.accent
    val contentColor = contrastInkFor(baseColor)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "primary_btn_scale",
    )
    val shape = RoundedCornerShape(22.dp)
    val topHighlight = lightenColor(baseColor, 0.24f)
    val bottomShade = darkenColor(baseColor, 0.16f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .defaultMinSize(minHeight = 56.dp)
            .shadow(
                elevation = if (isPressed) 4.dp else 12.dp,
                shape = shape,
                ambientColor = baseColor.copy(alpha = 0.45f),
                spotColor = baseColor.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topHighlight, baseColor, bottomShade),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f),
                    ),
                ),
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.2f)),
                onClick = onClick,
            )
            .padding(horizontal = 22.dp, vertical = 14.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Elevated rounded secondary button matching the dark surface palette.
 */
@Composable
fun SoftSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color? = null,
    enabled: Boolean = true,
    testTag: String = "",
) {
    val palette = LocalSoftPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "secondary_btn_scale",
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .defaultMinSize(minHeight = 52.dp)
            .shadow(
                elevation = if (isPressed) 2.dp else 8.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.7f),
                spotColor = Color.Black.copy(alpha = 0.8f),
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lightenColor(palette.surfaceRaisedTop, 0.04f),
                        palette.surfaceRaised,
                        palette.surfaceRaisedBottom,
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.03f),
                        Color.Black.copy(alpha = 0.4f),
                    ),
                ),
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = palette.textPrimary.copy(alpha = 0.14f)),
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingIconTint ?: palette.accentOnDark,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Circular soft icon button meeting the 48.dp minimum accessible touch target.
 */
@Composable
fun SoftIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
    testTag: String = "",
) {
    val palette = LocalSoftPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "icon_btn_scale",
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        interactionSource = interactionSource,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPressed) 2.dp else 8.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.7f),
                spotColor = Color.Black.copy(alpha = 0.85f),
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.surfaceRaisedTop,
                        palette.surfaceRaised,
                        palette.surfaceRaisedBottom,
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SoftHighlightStroke,
                        Color.Black.copy(alpha = 0.4f),
                    ),
                ),
                shape = CircleShape,
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint ?: palette.textPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * Tactile rounded toggle switch with a full 48.dp accessible height.
 */
@Composable
fun SoftSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
) {
    val palette = LocalSoftPalette.current
    val trackWidth = 56.dp
    val trackHeight = 32.dp
    val thumbSize = 24.dp
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - 4.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "switch_thumb",
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.surfaceWell,
        animationSpec = tween(durationMillis = 180),
        label = "switch_track",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) palette.onAccent else palette.textSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "switch_thumb_color",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(trackColor)
                .border(
                    width = 1.dp,
                    color = if (checked) Color.White.copy(alpha = 0.25f) else SoftBorderStroke,
                    shape = RoundedCornerShape(16.dp),
                ),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(thumbSize)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}

/**
 * Clean 2x2 grid of puffy security selector buttons so labels never clip
 * on narrow phones while remaining spacious on wide screens.
 */
@Composable
fun SoftSecuritySelector(
    selected: SecurityType,
    onSelect: (SecurityType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember { SecurityType.entries.chunked(2) }
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowItems.forEach { type ->
                    SecurityChip(
                        type = type,
                        isSelected = type == selected,
                        onClick = { onSelect(type) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SecurityChip(
    type: SecurityType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSoftPalette.current
    val shape = RoundedCornerShape(18.dp)
    val label = stringResource(type.labelRes)
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) palette.onAccent else palette.textPrimary,
        animationSpec = tween(durationMillis = 160),
        label = "chip_content",
    )

    val backgroundBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(
                lightenColor(palette.accent, 0.2f),
                palette.accent,
                darkenColor(palette.accent, 0.14f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                darkenColor(palette.surfaceWell, 0.18f),
                palette.surfaceWell,
            ),
        )
    }

    Surface(
        onClick = onClick,
        shape = shape,
        color = Color.Transparent,
        border = if (isSelected) {
            BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
        } else {
            BorderStroke(1.dp, SoftBorderStroke)
        },
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .shadow(
                elevation = if (isSelected) 8.dp else 0.dp,
                shape = shape,
                ambientColor = palette.accent.copy(alpha = 0.35f),
                spotColor = palette.accent.copy(alpha = 0.4f),
            )
            .clip(shape)
            .background(backgroundBrush)
            .testTag("security_option_${type.qrTypeCode.lowercase()}"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Helper drawing a crisp thin inner ring used in the color wheel preview.
 */
@Composable
fun ColorSwatchCircle(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.25f),
                    startAngle = 200f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = Size(
                        this.size.width - 6.dp.toPx(),
                        this.size.height - 6.dp.toPx(),
                    ),
                    style = Stroke(width = 2.dp.toPx()),
                )
            },
    )
}
