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
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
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

    MaterialTheme {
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
            item(key = "top_split_pill") {
                SplitListHeaderPill(
                    listIcon = state.listIcon,
                    onSwitchClick = onSwitchList
                )
            }

            item(key = "list_title") {
                Text(
                    text = state.listTitle.ifBlank { strings.defaultTitleFor(state.selectedTab) },
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onBackground,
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
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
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
private fun SplitListHeaderPill(
    listIcon: ListIcon,
    onSwitchClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(36.dp)
            .width(104.dp)
            .clip(CircleShape)
            .background(Color(0xFF202531))
            .border(BorderStroke(1.dp, Color(0xFF394152)), CircleShape)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Icon(
                painter = painterResource(wearListIconRes(listIcon, selected = true)),
                contentDescription = null,
                tint = Color(0xFFADC6FF),
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(20.dp)
                .background(Color(0xFF394152))
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onSwitchClick)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_swap_horiz),
                contentDescription = null,
                tint = MaterialTheme.colors.onSurface,
                modifier = Modifier.size(18.dp)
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
    val bgColor = if (item.isChecked) Color(0xFF17191F) else Color(0xFF20232C)
    val textColor = if (item.isChecked) Color(0xFF8E9199) else Color(0xFFE3E4EA)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleChecked)
        ) {
            if (item.isChecked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFADC6FF))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Color(0xFF002F65),
                        modifier = Modifier.size(13.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(2.dp, Color(0xFF8E9199), CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.body2.copy(
                fontSize = 14.sp,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(10.dp)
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
                start = 12.dp,
                end = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "detail_title") {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )
            }

            item(key = "detail_note") {
                val hasNote = item.note.isNotBlank()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF20232C))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (hasNote) item.note else strings.noNote,
                        style = MaterialTheme.typography.body2,
                        color = if (hasNote) Color(0xFFE3E4EA) else Color(0xFF8E9199),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "detail_priority_label") {
                Text(
                    text = strings.priorityLabel,
                    style = MaterialTheme.typography.caption1,
                    color = MaterialTheme.colors.onSurfaceVariant
                )
            }

            items(
                items = ItemPriority.entries,
                key = { it.name }
            ) { priority ->
                val isSelected = item.priority == priority
                val pColor = wearPriorityColor(priority)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFF2C3242) else Color(0xFF1A1C23))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) pColor else Color(0xFF313540),
                            shape = CircleShape
                        )
                        .clickable { onSelectPriority(priority) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(pColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.priorityName(priority),
                        style = MaterialTheme.typography.body2,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = Color(0xFFE3E4EA)
                    )
                }
            }

            item(key = "detail_back") {
                Chip(
                    onClick = onBack,
                    label = {
                        Text(
                            text = strings.back,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = strings.back,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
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
