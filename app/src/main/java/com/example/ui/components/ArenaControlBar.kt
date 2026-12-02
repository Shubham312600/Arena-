package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ArenaSection

@Composable
fun ArenaBottomControlBar(
    activeSection: ArenaSection,
    isPromptsOpen: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    isLoading: Boolean,
    keepScreenAwake: Boolean,
    onSelectArena: () -> Unit,
    onSelectLeaderboard: () -> Unit,
    onOpenPrompts: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        color = colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("arena_bottom_control_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = colorScheme.outline.copy(alpha = 0.7f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1.35f)
                ) {
                    BottomDestinationItem(
                        label = stringResource(id = R.string.nav_arena),
                        selected = activeSection == ArenaSection.ARENA && !isPromptsOpen,
                        selectedIcon = Icons.Rounded.AutoAwesome,
                        unselectedIcon = Icons.Outlined.AutoAwesome,
                        onClick = onSelectArena,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_arena_button")
                    )
                    BottomDestinationItem(
                        label = stringResource(id = R.string.nav_leaderboard),
                        selected = activeSection == ArenaSection.LEADERBOARD && !isPromptsOpen,
                        selectedIcon = Icons.Rounded.Leaderboard,
                        unselectedIcon = Icons.Outlined.Leaderboard,
                        onClick = onSelectLeaderboard,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_leaderboard_button")
                    )
                    BottomDestinationItem(
                        label = stringResource(id = R.string.nav_prompts),
                        selected = isPromptsOpen,
                        selectedIcon = Icons.Rounded.Bookmarks,
                        unselectedIcon = Icons.Outlined.Bookmarks,
                        onClick = onOpenPrompts,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_prompts_button")
                    )
                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = colorScheme.outline.copy(alpha = 0.65f),
                    modifier = Modifier
                        .height(32.dp)
                        .padding(horizontal = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.weight(1.1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        enabled = canGoBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("browser_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_nav_back),
                            tint = if (canGoBack) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onForward,
                        enabled = canGoForward,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("browser_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(id = R.string.cd_nav_forward),
                            tint = if (canGoForward) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onReloadOrStop,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("browser_reload_button")
                    ) {
                        Icon(
                            imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                            contentDescription = stringResource(
                                id = if (isLoading) R.string.cd_nav_stop else R.string.cd_nav_reload
                            ),
                            tint = if (isLoading) colorScheme.primary else colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenTools,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("browser_tools_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(id = R.string.cd_nav_tools),
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                            if (keepScreenAwake) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.tertiary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomDestinationItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillColor = if (selected) colorScheme.primaryContainer else Color.Transparent
    val iconTint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant
    val textColor = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(pillColor)
                .padding(horizontal = 12.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ArenaNavigationRail(
    activeSection: ArenaSection,
    isPromptsOpen: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    isLoading: Boolean,
    keepScreenAwake: Boolean,
    onSelectArena: () -> Unit,
    onSelectLeaderboard: () -> Unit,
    onOpenPrompts: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = colorScheme.primary,
        selectedTextColor = colorScheme.primary,
        indicatorColor = colorScheme.primaryContainer,
        unselectedIconColor = colorScheme.onSurfaceVariant,
        unselectedTextColor = colorScheme.onSurfaceVariant
    )

    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = colorScheme.surface,
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("arena_navigation_rail")
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            NavigationRailItem(
                selected = activeSection == ArenaSection.ARENA && !isPromptsOpen,
                onClick = onSelectArena,
                icon = {
                    Icon(
                        imageVector = if (activeSection == ArenaSection.ARENA) {
                            Icons.Rounded.AutoAwesome
                        } else {
                            Icons.Outlined.AutoAwesome
                        },
                        contentDescription = stringResource(id = R.string.nav_arena)
                    )
                },
                label = { Text(stringResource(id = R.string.nav_arena)) },
                colors = itemColors,
                modifier = Modifier.testTag("nav_arena_button")
            )

            NavigationRailItem(
                selected = activeSection == ArenaSection.LEADERBOARD && !isPromptsOpen,
                onClick = onSelectLeaderboard,
                icon = {
                    Icon(
                        imageVector = if (activeSection == ArenaSection.LEADERBOARD) {
                            Icons.Rounded.Leaderboard
                        } else {
                            Icons.Outlined.Leaderboard
                        },
                        contentDescription = stringResource(id = R.string.nav_leaderboard)
                    )
                },
                label = { Text(stringResource(id = R.string.nav_leaderboard)) },
                colors = itemColors,
                modifier = Modifier.testTag("nav_leaderboard_button")
            )

            NavigationRailItem(
                selected = isPromptsOpen,
                onClick = onOpenPrompts,
                icon = {
                    Icon(
                        imageVector = if (isPromptsOpen) {
                            Icons.Rounded.Bookmarks
                        } else {
                            Icons.Outlined.Bookmarks
                        },
                        contentDescription = stringResource(id = R.string.nav_prompts)
                    )
                },
                label = { Text(stringResource(id = R.string.nav_prompts)) },
                colors = itemColors,
                modifier = Modifier.testTag("nav_prompts_button")
            )

            Spacer(modifier = Modifier.weight(1f))

            HorizontalDivider(
                color = colorScheme.outline,
                modifier = Modifier
                    .width(36.dp)
                    .padding(vertical = 8.dp)
            )

            IconButton(
                onClick = onBack,
                enabled = canGoBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("browser_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_nav_back),
                    tint = if (canGoBack) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    }
                )
            }

            IconButton(
                onClick = onForward,
                enabled = canGoForward,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("browser_forward_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = stringResource(id = R.string.cd_nav_forward),
                    tint = if (canGoForward) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    }
                )
            }

            IconButton(
                onClick = onReloadOrStop,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("browser_reload_button")
            ) {
                Icon(
                    imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                    contentDescription = stringResource(
                        id = if (isLoading) R.string.cd_nav_stop else R.string.cd_nav_reload
                    ),
                    tint = if (isLoading) colorScheme.primary else colorScheme.onSurface
                )
            }

            IconButton(
                onClick = onOpenTools,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("browser_tools_button")
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(id = R.string.cd_nav_tools),
                        tint = colorScheme.onSurface
                    )
                    if (keepScreenAwake) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colorScheme.tertiary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        VerticalDivider(thickness = 1.dp, color = colorScheme.outline.copy(alpha = 0.7f))
    }
}
