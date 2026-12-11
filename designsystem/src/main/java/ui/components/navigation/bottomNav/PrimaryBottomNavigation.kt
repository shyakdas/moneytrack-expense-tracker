// Copyright (c) 2026 shyakdas

package ui.components.navigation.bottomNav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import com.moneytrack.designsystem.R
import ui.theme.AppTheme
import ui.theme.Dimens

/**
 * Three-tab bar (Home, Activity, Profile) with labels and a sliding pill behind the selected icon.
 * Adding an expense lives in [ui.components.calm.AddExpenseButton], not in this bar.
 */
@Composable
fun PrimaryBottomNavigation(
    items: List<BottomNavItem>,
    selectedRoute: String,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface)
            .testTag("PrimaryBottomNavigation"),
    ) {
        HorizontalDivider(thickness = 1.dp, color = AppTheme.colors.outline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.bottomNavHeight)
                .padding(horizontal = Dimens.spacing24),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                BottomBarItem(
                    item = item,
                    isSelected = item.route == selectedRoute,
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

@Preview(name = "Primary Bottom Navigation – Light & Dark")
@Composable
private fun PrimaryBottomNavigationPreview() {
    val items = listOf(
        BottomNavItem("home", R.drawable.home, "Home"),
        BottomNavItem("transaction", R.drawable.transaction, "Activity"),
        BottomNavItem("profile", R.drawable.user, "Profile")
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
