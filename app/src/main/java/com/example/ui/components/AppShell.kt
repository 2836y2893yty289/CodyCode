package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerProfile
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.DeepVoidBg
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HeartPink
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.NumberFormat
import java.util.Locale

enum class TopTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    ADVENTURE("Adventure", Icons.Filled.Map, Icons.Outlined.Map, "nav_adventure"),
    QUESTS("Quests", Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges, "nav_quests"),
    SUMMON("Summon", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_summon"),
    COLLECTION("Vault", Icons.Filled.Layers, Icons.Outlined.Layers, "nav_collection"),
    PROFILE("Cody", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun ResourceChip(
    icon: ImageVector,
    value: String,
    tint: Color,
    contentDesc: String
) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
fun CodyTopBar(
    profile: PlayerProfile?,
    onLogoClick: () -> Unit
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    Surface(
        color = Color(0xCC080518),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onLogoClick)
                        .padding(end = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.linearGradient(listOf(PrimaryBlue, AccentCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "C",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Cody Quest",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ResourceChip(
                        icon = Icons.Filled.MonetizationOn,
                        value = formatter.format(profile?.coins ?: 0),
                        tint = GoldCoin,
                        contentDesc = "Coins"
                    )
                    ResourceChip(
                        icon = Icons.Filled.ConfirmationNumber,
                        value = "${profile?.tickets ?: 0}",
                        tint = Color(0xFF7CE7FF),
                        contentDesc = "Tickets"
                    )
                    ResourceChip(
                        icon = Icons.Filled.Favorite,
                        value = "${profile?.hearts ?: 0}",
                        tint = HeartPink,
                        contentDesc = "Hearts"
                    )
                    if ((profile?.streak ?: 0) > 0) {
                        ResourceChip(
                            icon = Icons.Filled.LocalFireDepartment,
                            value = "${profile?.streak ?: 0}d",
                            tint = FlameOrange,
                            contentDesc = "Streak"
                        )
                    }
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        }
    }
}

@Composable
fun AppShell(
    activeTab: TopTab,
    onSelectTab: (TopTab) -> Unit,
    profile: PlayerProfile?,
    widthSizeClass: WindowWidthSizeClass,
    snackbarHostState: SnackbarHostState,
    showChrome: Boolean = true,
    content: @Composable (PaddingValues) -> Unit
) {
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x573B82F6), DeepSpaceBg, DeepVoidBg),
                    radius = 1800f
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Color(0xFF101B32),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            },
            topBar = {
                if (showChrome) {
                    CodyTopBar(
                        profile = profile,
                        onLogoClick = { onSelectTab(TopTab.HOME) }
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    Surface(
                        color = Color(0xEB080518),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            modifier = Modifier.navigationBarsPadding(),
                            tonalElevation = 0.dp
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { onSelectTab(tab) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF93C5FD),
                                        selectedTextColor = Color.White,
                                        unselectedIconColor = Color.White.copy(alpha = 0.45f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.45f),
                                        indicatorColor = PrimaryBlue.copy(alpha = 0.18f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (showChrome && useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = Color(0xCC080518),
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Spacer(Modifier.height(12.dp))
                        TopTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color(0xFF93C5FD),
                                    selectedTextColor = Color.White,
                                    unselectedIconColor = Color.White.copy(alpha = 0.45f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.45f),
                                    indicatorColor = PrimaryBlue.copy(alpha = 0.2f)
                                )
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        content(PaddingValues(0.dp))
                    }
                }
            } else {
                content(innerPadding)
            }
        }
    }
}
