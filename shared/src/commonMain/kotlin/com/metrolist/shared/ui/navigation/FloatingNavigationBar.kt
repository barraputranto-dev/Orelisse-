@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.spatialMotion
val LocalFloatingNavBar = compositionLocalOf { false }

private val FloatingBarHeight = 72.dp
private val FloatingItemHeight = 48.dp
private val FloatingBarShadow = 8.dp

@Composable
internal fun <T> FloatingNavigation(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    navigationVisible: Boolean,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    onBarHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // Snap like the classic bar: animating the size clips the pill and moves the mini player every frame.
    if (navigationVisible) {
        FloatingNavigationBar(
            items = items,
            selectedKey = selectedKey,
            onSelect = onSelect,
            separateKey = separateKey,
            itemModifier = itemModifier,
            modifier =
                modifier.onSizeChanged { size ->
                    onBarHeightChanged(with(density) { size.height.toDp() })
                },
        )
    }
}

@Composable
private fun <T> FloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = items.indexOfFirst { it.key == selectedKey }.coerceAtLeast(0)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(ShortNavigationBarDefaults.windowInsets)
            .padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 16.dp)
            .height(74.dp),
    ) {
        val horizontalInset = 32.dp
        val itemCount = items.size.coerceAtLeast(1)
        val itemWidth = (maxWidth - horizontalInset - horizontalInset) / itemCount.toFloat()
        val orbCenter by animateDpAsState(
            targetValue = horizontalInset + itemWidth * (selectedIndex.toFloat() + 0.5f),
            animationSpec = spatialMotion(
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            ),
            label = "orbNavigationPosition",
        )
        val orbX = orbCenter - 24.dp
        val barShape = remember(orbCenter) { OrbNotchedCapsuleShape(orbCenter) }
        val colorScheme = MaterialTheme.colorScheme
        val warmObsidian = Color(0xFF1E1A19)
        val glassBrush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.10f),
            0.42f to warmObsidian.copy(alpha = 0.90f),
            1f to Color(0xFF121214).copy(alpha = 0.93f),
        )
        val glassBorder = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.32f),
            1f to Color(0xFFB5995A).copy(alpha = 0.22f),
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(FloatingBarHeight),
            shape = barShape,
            color = Color.Transparent,
            contentColor = colorScheme.onSurface,
            shadowElevation = FloatingBarShadow,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(glassBrush, barShape)
                    .border(BorderStroke(1.dp, glassBorder), barShape)
                    .padding(horizontal = horizontalInset),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val tint by animateColorAsState(
                        targetValue = if (selected) colorScheme.onSurface else colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        label = "orbNavigationIconTint",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .then(itemModifier(item.key))
                            .clip(CircleShape)
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(item.key) },
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(enableFocusIndication = false),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(top = 15.dp, bottom = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (!selected) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(25.dp),
                                )
                            } else {
                                Box(Modifier.size(25.dp))
                            }
                            Text(
                                text = item.label,
                                color = if (selected) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .offset(x = orbX, y = (-16).dp)
                .size(48.dp)
                .border(
                    BorderStroke(1.5.dp, Brush.verticalGradient(
                        listOf(Color(0xFFC9757A).copy(alpha = 0.72f), Color(0xFFB5995A).copy(alpha = 0.68f)),
                    )),
                    CircleShape,
                )
                .border(BorderStroke(0.75.dp, Color.White.copy(alpha = 0.38f)), CircleShape),
            shape = CircleShape,
            color = colorScheme.primary.copy(alpha = 0.68f),
            contentColor = Color.White,
            shadowElevation = 8.dp,
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), colorScheme.primary.copy(alpha = 0.82f)),
                    ),
                    CircleShape,
                ),
                contentAlignment = Alignment.Center,
            ) {
                val selectedItem = items.getOrNull(selectedIndex)
                if (selectedItem != null) {
                    Icon(
                        imageVector = selectedItem.selectedIcon,
                        contentDescription = selectedItem.label,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
        }
    }
}

private class OrbNotchedCapsuleShape(
    private val notchCenter: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = size.height / 2f
        val center = with(density) { notchCenter.toPx() }
            .coerceIn(radius, size.width - radius)
        val maximumHalfWidth = with(density) { 52.dp.toPx() }
        val halfWidth = minOf(
            maximumHalfWidth,
            center - radius,
            size.width - radius - center,
        ).coerceAtLeast(0f)
        val depth = with(density) { 24.dp.toPx() }.coerceAtMost(size.height * 0.34f)
        val path = Path().apply {
            moveTo(radius, 0f)
            if (halfWidth > 0f) {
                val left = center - halfWidth
                val right = center + halfWidth
                lineTo(left, 0f)
                cubicTo(
                    left + halfWidth * 0.42f,
                    0f,
                    center - halfWidth * 0.55f,
                    depth,
                    center,
                    depth,
                )
                cubicTo(
                    center + halfWidth * 0.55f,
                    depth,
                    right - halfWidth * 0.42f,
                    0f,
                    right,
                    0f,
                )
            }
            lineTo(size.width - radius, 0f)
            quadraticTo(size.width, 0f, size.width, radius)
            lineTo(size.width, size.height - radius)
            quadraticTo(size.width, size.height, size.width - radius, size.height)
            lineTo(radius, size.height)
            quadraticTo(0f, size.height, 0f, size.height - radius)
            lineTo(0f, radius)
            quadraticTo(0f, 0f, radius, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}
