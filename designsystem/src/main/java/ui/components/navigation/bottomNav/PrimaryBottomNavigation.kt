// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package ui.components.navigation.bottomNav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.designsystem.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ui.motion.isMotionReduced
import ui.theme.AppTheme

private val BarShape = RoundedCornerShape(32.dp)

/**
 * Floating "liquid glass" tab bar (Home, Activity, Profile).
 *
 * The bar is a translucent, softly lit pill. Behind the selected tab sits a glass
 * bubble whose two edges follow the selection on different springs: the leading
 * edge snaps ahead and the trailing edge catches up, so the bubble stretches like a
 * drop of liquid while it travels, then settles back into shape.
 * Adding an expense lives in [ui.components.calm.AddExpenseButton], not in this bar.
 */
@Composable
fun PrimaryBottomNavigation(
    items: List<BottomNavItem>,
    selectedRoute: String,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val isDark = colors.background.luminance() < 0.5f
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val glassTop = colors.surface.copy(alpha = 0.78f)
    val glassBottom = colors.surfaceVariant.copy(alpha = 0.86f)
    val rim = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = if (isDark) 0.22f else 0.9f), Color.White.copy(alpha = 0.04f)),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp)
            .testTag("PrimaryBottomNavigation"),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(elevation = 18.dp, shape = BarShape, clip = false, spotColor = colors.primary)
                .background(Brush.verticalGradient(listOf(glassTop, glassBottom)), BarShape)
                .border(width = 1.dp, brush = rim, shape = BarShape),
        ) {
            val slot = with(LocalDensity.current) { maxWidth.toPx() } / items.size.coerceAtLeast(1)
            LiquidBubble(index = selectedIndex, slotWidthPx = slot)
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                items.forEach { item ->
                    BottomBarItem(
                        item = item,
                        isSelected = item.route == selectedRoute,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidBubble(index: Int, slotWidthPx: Float) {
    val colors = AppTheme.colors
    val isDark = colors.background.luminance() < 0.5f
    val reduced = isMotionReduced()
    val inset = with(LocalDensity.current) { 6.dp.toPx() }
    val targetLeft = index * slotWidthPx + inset
    val targetRight = (index + 1) * slotWidthPx - inset
    val left = remember { Animatable(targetLeft) }
    val right = remember { Animatable(targetRight) }
    LaunchedEffect(targetLeft, targetRight, reduced) {
        if (reduced) {
            left.snapTo(targetLeft)
            right.snapTo(targetRight)
            return@LaunchedEffect
        }
        val movingRight = targetLeft > left.value
        val fast = spring<Float>(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
        val slow = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)
        coroutineScope {
            launch { left.animateTo(targetLeft, if (movingRight) slow else fast) }
            launch { right.animateTo(targetRight, if (movingRight) fast else slow) }
        }
    }
    val fill = Brush.horizontalGradient(
        listOf(colors.primaryGradientStart.copy(alpha = 0.22f), colors.primaryGradientEnd.copy(alpha = 0.22f)),
    )
    val shine = Color.White.copy(alpha = if (isDark) 0.16f else 0.7f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = (right.value - left.value).coerceAtLeast(0f)
        val rest = slotWidthPx - inset * 2
        // Stretch makes the drop thinner, like liquid being pulled.
        val stretch = ((width - rest) / rest).coerceIn(0f, 1f)
        val vInset = 6.dp.toPx() + stretch * 5.dp.toPx()
        val height = size.height - vInset * 2
        val radius = CornerRadius(height / 2f, height / 2f)
        drawRoundRect(
            brush = fill,
            topLeft = Offset(left.value, vInset),
            size = Size(width, height),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = shine,
            topLeft = Offset(left.value, vInset),
            size = Size(width, height),
            cornerRadius = radius,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Preview(name = "Primary Bottom Navigation – Light & Dark")
@Composable
private fun PrimaryBottomNavigationPreview() {
    val items = listOf(
        BottomNavItem("home", R.drawable.home, "Home"),
        BottomNavItem("transaction", R.drawable.transaction, "Activity"),
        BottomNavItem("profile", R.drawable.user, "Profile"),
    )
    Column {
        ui.theme.MoneyTrackTheme(darkTheme = false) {
            PrimaryBottomNavigation(items = items, selectedRoute = "home", onItemClick = {})
        }
        ui.theme.MoneyTrackTheme(darkTheme = true) {
            PrimaryBottomNavigation(items = items, selectedRoute = "transaction", onItemClick = {})
        }
    }
}
