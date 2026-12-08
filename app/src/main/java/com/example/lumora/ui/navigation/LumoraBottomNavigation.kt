package com.example.lumora.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.ui.theme.IbmPlexSansCondensed
import com.example.lumora.ui.theme.LumoraBorder
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextMuted

@Composable
fun LumoraBottomNavigation(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(LumoraSurface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = LumoraBorder, thickness = 1.dp)
        NavigationBar(
            containerColor = LumoraSurface,
            contentColor = LumoraGold,
            tonalElevation = 0.dp,
            modifier = Modifier.height(64.dp)
        ) {
            Screen.bottomNavItems.forEach { screen ->
                val isSelected = currentScreen == screen
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onScreenSelected(screen) },
                    icon = {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title,
                            modifier = Modifier.size(24.dp),
                            tint = if (isSelected) LumoraGold else LumoraTextMuted
                        )
                    },
                    label = {
                        Text(
                            text = screen.title,
                            fontFamily = IbmPlexSansCondensed,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) LumoraGold else LumoraTextMuted
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = LumoraGold,
                        selectedTextColor = LumoraGold,
                        unselectedIconColor = LumoraTextMuted,
                        unselectedTextColor = LumoraTextMuted,
                        indicatorColor = LumoraBorder.copy(alpha = 0.5f)
                    )
                )
            }
        }
    }
}
