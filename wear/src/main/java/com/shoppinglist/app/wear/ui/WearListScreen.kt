package com.shoppinglist.app.wear.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.dynamicColorScheme
import com.shoppinglist.app.wear.R
import com.shoppinglist.app.wear.data.ItemPriority
import com.shoppinglist.app.wear.data.ListIcon
import com.shoppinglist.app.wear.data.ShoppingItem

@Composable
fun WearApp(viewModel: WearViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = resolveWearStrings(state.language)
    val haptics = LocalHapticFeedback.current
    var selectedItemId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedItem = selectedItemId?.let { id ->
        state.allItems.find { it.id == id }
    }

    val context = LocalContext.current
    val colorScheme = dynamicColorScheme(context) ?: ColorScheme(
        primary = Color(0xFFADC6FF),
        onPrimary = Color(0xFF002F65),
        surfaceContainer = Color(0xFF20232C),
        surfaceContainerLow = Color(0xFF17191F),
        surfaceContainerHigh = Color(0xFF2C3242),
        onSurface = Color(0xFFE3E4EA),
        onSurfaceVariant = Color(0xFF8E9199),
        outline = Color(0xFF394152)
    )

    MaterialTheme(colorScheme = colorScheme) {
        if (selectedItem != null) {
            BackHandler {
                selectedItemId = null
            }
            WearItemDetailsScreen(
                item = selectedItem,
                strings = strings,
                onSelectPriority = { priority ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.updatePriority(selectedItem.id, priority)
                },
                onBack = { selectedItemId = null }
            )
        } else {
            WearListScreen(
                state = state,
                strings = strings,
                onSwitchList = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.switchTab()
                },
                onToggleChecked = { itemId ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.toggleChecked(itemId)
                },
                onOpenDetails = { itemId ->
                    selectedItemId = itemId
                }
            )
        }
    }
}

@Composable
private fun WearListScreen(
    state: WearUiState,
    strings: WearStrings,
    onSwitchList: () -> Unit,
    onToggleChecked: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    val listState = rememberScalingLazyListState()

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 28.dp,
                bottom = 36.dp,
                start = 10.dp,
                end = 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "top_header_buttons") {
                HeaderActionButtons(
                    listIcon = state.listIcon,
                    onSwitchClick = onSwitchList
                )
            }

            item(key = "list_title") {
                Text(
                    text = state.listTitle.ifBlank { strings.defaultTitleFor(state.selectedTab) },
                    style = androidx.wear.compose.material.MaterialTheme.typography.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            if (state.items.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = strings.emptyList,
                        style = androidx.wear.compose.material.MaterialTheme.typography.body2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                items(
                    items = state.items,
                    key = { it.id }
                ) { item ->
                    WearShoppingItemRow(
                        item = item,
                        onToggleChecked = { onToggleChecked(item.id) },
                        onClick = { onOpenDetails(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderActionButtons(
    listIcon: ListIcon,
    onSwitchClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                painter = painterResource(wearListIconRes(listIcon, selected = true)),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onSwitchClick)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_swap_horiz),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun WearShoppingItemRow(
    item: ShoppingItem,
    onToggleChecked: () -> Unit,
    onClick: () -> Unit
) {
    val dotColor = wearPriorityColor(item.priority)
    val bgColor = if (item.isChecked) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val textColor = if (item.isChecked) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleChecked)
        ) {
            if (item.isChecked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(2.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = item.title,
            style = androidx.wear.compose.material.MaterialTheme.typography.body1.copy(
                fontSize = 15.sp,
                lineHeight = 19.sp,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}

@Composable
private fun WearItemDetailsScreen(
    item: ShoppingItem,
    strings: WearStrings,
    onSelectPriority: (ItemPriority) -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberScalingLazyListState()

    ScreenScaffold(
        scrollState = listState,
        timeText = { TimeText() },
        edgeButton = {
            EdgeButton(
                onClick = onBack,
                buttonSize = EdgeButtonSize.Medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = strings.back,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 28.dp,
                bottom = 58.dp,
                start = 12.dp,
                end = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "detail_title") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = item.title,
                        style = androidx.wear.compose.material.MaterialTheme.typography.body1.copy(
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (item.note.isNotBlank()) {
                item(key = "detail_note") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = item.note,
                            style = androidx.wear.compose.material.MaterialTheme.typography.body2,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item(key = "detail_priority_row") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    ItemPriority.entries.forEach { priority ->
                        val isSelected = item.priority == priority
                        val pColor = wearPriorityColor(priority)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) pColor else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { onSelectPriority(priority) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(pColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun wearPriorityColor(priority: ItemPriority): Color = when (priority) {
    ItemPriority.HIGH -> Color(0xFFEF5350)
    ItemPriority.MEDIUM -> Color(0xFFFDD835)
    ItemPriority.LOW -> Color(0xFF66BB6A)
}

private fun wearListIconRes(icon: ListIcon, selected: Boolean): Int = when (icon) {
    ListIcon.GROCERIES -> if (selected) R.drawable.ic_groceries_filled else R.drawable.ic_groceries_outlined
    ListIcon.MISC -> if (selected) R.drawable.ic_misc_filled else R.drawable.ic_misc_outlined
    ListIcon.NOTES -> R.drawable.ic_list_notes
    ListIcon.MEDIA -> R.drawable.ic_list_media
    ListIcon.TRAVEL -> R.drawable.ic_list_travel
    ListIcon.FINANCE -> R.drawable.ic_list_finance
    ListIcon.HEALTH -> R.drawable.ic_list_health
    ListIcon.HOME_PROJECTS -> R.drawable.ic_list_home
    ListIcon.GIFTS -> R.drawable.ic_list_gifts
}
