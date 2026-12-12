// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package ui.components.navigation.bottomNav

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.moneytrack.designsystem.R
import ui.motion.isMotionReduced
import ui.theme.AppTheme

private val BarShape = RoundedCornerShape(32.dp)

/** The pill's spring, the same one Picmorrow's dock uses: low damping, so it overshoots a little and settles. */
internal const val PILL_DAMPING = 0.42f

/**
 * Floating dock tab bar (Home, Activity, Profile), with the same motion as Picmorrow's dock.
 *
 * The bar is a translucent capsule lifted off the bottom edge with a soft glow. Behind the selected tab sits a
 * pill in the brand gradient that springs across to the tab you pick, overshooting a touch before it settles.
 * The picked tab's icon pops and turns white on the pill; the other tabs stay quiet. With animations turned off,
 * the pill jumps straight to its place.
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
                .border(width = 1.dp, brush = rim, shape = BarShape)
                .padding(6.dp),
        ) {
            val slotWidth = maxWidth / items.size.coerceAtLeast(1)
            SlidingPill(index = selectedIndex, slotWidth = slotWidth)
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

/** The gradient pill behind the selected tab. It springs to the new tab, like Picmorrow's dock. */
@Composable
private fun SlidingPill(index: Int, slotWidth: Dp) {
    val reduced = isMotionReduced()
    val offset by animateDpAsState(
        targetValue = slotWidth * index,
        animationSpec = if (reduced) {
            snap()
        } else {
            spring(dampingRatio = PILL_DAMPING, stiffness = Spring.StiffnessMediumLow)
        },
        label = "BottomNavPill",
    )
    Box(
        modifier = Modifier
            .offset(x = offset)
            .width(slotWidth)
            .fillMaxHeight()
            .shadow(elevation = 8.dp, shape = CircleShape, clip = false, spotColor = AppTheme.colors.primary)
            .clip(CircleShape)
            .background(AppTheme.colors.primaryGradient)
            .testTag("BottomNavPill"),
    )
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
