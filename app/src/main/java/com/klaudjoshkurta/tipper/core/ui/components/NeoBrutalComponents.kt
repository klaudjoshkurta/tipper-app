package com.klaudjoshkurta.tipper.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.tipper.core.ui.theme.TipperThemeTokens

@Composable
fun NeoBrutalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = TipperThemeTokens.colors.surface,
    contentColor: Color = TipperThemeTokens.colors.ink,
    borderColor: Color = TipperThemeTokens.colors.border,
    shadowColor: Color = TipperThemeTokens.colors.shadow,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    cornerRadius: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                val radiusPx = cornerRadius.toPx()
                val cardWidth = (size.width - offsetPx).coerceAtLeast(0f)
                val cardHeight = (size.height - offsetPx).coerceAtLeast(0f)
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = Size(cardWidth, cardHeight),
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
            .background(color = containerColor, shape = shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clip(shape)
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun NeoBrutalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = TipperThemeTokens.colors.surface,
    contentColor: Color = TipperThemeTokens.colors.ink,
    disabledContainerColor: Color = TipperThemeTokens.colors.disabledSurface,
    disabledContentColor: Color = TipperThemeTokens.colors.disabledInk,
    borderColor: Color = TipperThemeTokens.colors.border,
    shadowColor: Color = TipperThemeTokens.colors.shadow,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 3.dp,
    cornerRadius: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) (shadowOffset - 1.dp).coerceAtLeast(0.dp) else 0.dp,
        animationSpec = tween(durationMillis = 60),
        label = "neoButtonPressOffset"
    )
    val activeContainer by animateColorAsState(
        targetValue = if (enabled) containerColor else disabledContainerColor,
        animationSpec = tween(durationMillis = 120),
        label = "neoButtonContainerColor"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .drawBehind {
                if (enabled) {
                    val offsetPx = shadowOffset.toPx()
                    val radiusPx = cornerRadius.toPx()
                    val faceWidth = (size.width - offsetPx).coerceAtLeast(0f)
                    val faceHeight = (size.height - offsetPx).coerceAtLeast(0f)
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(offsetPx, offsetPx),
                        size = Size(faceWidth, faceHeight),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
            .offset(x = pressOffset, y = pressOffset)
            .background(color = activeContainer, shape = shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) contentColor else disabledContentColor
        ) {
            content()
        }
    }
}

@Composable
fun NeoBrutalIconBox(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    containerColor: Color = TipperThemeTokens.colors.yellow,
    iconTint: Color = TipperThemeTokens.colors.onAccent,
    boxSize: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    borderWidth: Dp = 2.dp,
    cornerRadius: Dp = 8.dp
) {
    val colors = TipperThemeTokens.colors
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(boxSize)
            .background(color = containerColor, shape = shape)
            .border(width = borderWidth, color = colors.border, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun NeoBrutalBadge(
    text: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    Box(
        modifier = modifier
            .background(color = containerColor, shape = RoundedCornerShape(6.dp))
            .border(width = 2.dp, color = colors.border, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onAccent
        )
    }
}

@Composable
fun NeoBrutalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = TipperThemeTokens.colors
    val trackWidth = 58.dp
    val trackHeight = 32.dp
    val thumbSize = 20.dp
    val borderWidth = 2.5.dp
    val shadowOffset = 2.5.dp
    val trackShape = RoundedCornerShape(8.dp)
    val thumbShape = RoundedCornerShape(4.dp)

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.mint else colors.surface,
        animationSpec = tween(durationMillis = 120),
        label = "neoSwitchTrackColor"
    )
    val thumbStartPadding by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - 6.dp else 6.dp,
        animationSpec = tween(durationMillis = 120),
        label = "neoSwitchThumbStartPadding"
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth + shadowOffset)
                .height(trackHeight + shadowOffset)
                .drawBehind {
                    val offsetPx = shadowOffset.toPx()
                    val radiusPx = 8.dp.toPx()
                    drawRoundRect(
                        color = colors.shadow,
                        topLeft = Offset(offsetPx, offsetPx),
                        size = Size(size.width - offsetPx, size.height - offsetPx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
                .padding(end = shadowOffset, bottom = shadowOffset)
                .background(color = trackColor, shape = trackShape)
                .border(width = borderWidth, color = colors.border, shape = trackShape)
                .clip(trackShape)
                .padding(start = thumbStartPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(thumbSize)
                    .background(
                        color = if (checked) colors.onAccent else colors.ink,
                        shape = thumbShape
                    )
            )
        }
    }
}
