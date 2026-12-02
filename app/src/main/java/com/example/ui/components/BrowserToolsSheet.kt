package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserToolsSheet(
    currentUrl: String,
    keepScreenAwake: Boolean,
    desktopMode: Boolean,
    onDismiss: () -> Unit,
    onToggleKeepAwake: (Boolean) -> Unit,
    onToggleDesktopMode: (Boolean) -> Unit,
    onSharePage: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenInExternalBrowser: () -> Unit,
    onClearCache: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        modifier = Modifier.testTag("browser_tools_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.tools_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )

                if (keepScreenAwake) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colorScheme.tertiaryContainer)
                            .border(1.dp, colorScheme.tertiary.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.tools_awake_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.tertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(colorScheme.surfaceContainerLowest)
                    .border(1.dp, colorScheme.outline, MaterialTheme.shapes.small)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = currentUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ToolToggleCard(
                icon = Icons.Rounded.WbSunny,
                title = stringResource(id = R.string.tools_keep_awake_title),
                subtitle = stringResource(id = R.string.tools_keep_awake_desc),
                checked = keepScreenAwake,
                onCheckedChange = onToggleKeepAwake,
                switchTestTag = "toggle_keep_awake"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolToggleCard(
                icon = Icons.Rounded.Computer,
                title = stringResource(id = R.string.tools_desktop_mode_title),
                subtitle = stringResource(id = R.string.tools_desktop_mode_desc),
                checked = desktopMode,
                onCheckedChange = onToggleDesktopMode,
                switchTestTag = "toggle_desktop_mode"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickToolActionTile(
                    icon = Icons.Rounded.Share,
                    label = stringResource(id = R.string.tools_action_share),
                    onClick = onSharePage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_share_page")
                )
                QuickToolActionTile(
                    icon = Icons.Rounded.ContentCopy,
                    label = stringResource(id = R.string.tools_action_copy_url),
                    onClick = onCopyUrl,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_copy_url")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickToolActionTile(
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    label = stringResource(id = R.string.tools_action_open_browser),
                    onClick = onOpenInExternalBrowser,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_open_external")
                )
                QuickToolActionTile(
                    icon = Icons.Rounded.CleaningServices,
                    label = stringResource(id = R.string.tools_action_clear_cache),
                    onClick = onClearCache,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_clear_cache")
                )
            }
        }
    }
}

@Composable
private fun ToolToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colorScheme.surfaceVariant)
            .border(1.dp, colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) colorScheme.primary else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary
            ),
            modifier = Modifier.testTag(switchTestTag)
        )
    }
}

@Composable
private fun QuickToolActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(50.dp)
            .clip(MaterialTheme.shapes.small)
            .background(colorScheme.surfaceVariant)
            .border(1.dp, colorScheme.outline, MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
