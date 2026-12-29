package com.shoppinglist.app.ui

import android.content.Intent
import android.provider.CalendarContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shoppinglist.app.R
import com.shoppinglist.app.data.ListIcon
import com.shoppinglist.app.data.ShoppingCategory
import com.shoppinglist.app.data.ShoppingItem
import com.shoppinglist.app.data.ThemeMode
import com.shoppinglist.app.ui.components.ClearTabConfirmDialog
import com.shoppinglist.app.ui.components.ImportExportDialog
import com.shoppinglist.app.ui.components.ItemEditorBottomSheet
import com.shoppinglist.app.ui.components.LanguagePickerDialog
import com.shoppinglist.app.ui.components.RenameListDialog
import com.shoppinglist.app.ui.components.ThemePickerDialog
import com.shoppinglist.app.ui.components.listIconRes
import com.shoppinglist.app.ui.theme.AppStrings
import com.shoppinglist.app.ui.theme.LiquidBackdropState
import com.shoppinglist.app.ui.theme.LiquidGlassSurface
import com.shoppinglist.app.ui.theme.LocalAppStrings
import com.shoppinglist.app.ui.theme.LocalIsDarkTheme
import com.shoppinglist.app.ui.theme.liquidBackdropSource
import com.shoppinglist.app.ui.theme.priorityColor
import com.shoppinglist.app.ui.theme.rememberLiquidBackdropState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(viewModel: ShoppingViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var showAddSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showImportExportDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val success = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = viewModel.exportBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open output stream")
                    }.isSuccess
                }
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = if (success) strings.exportSuccess else strings.exportError,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.bufferedReader(Charsets.UTF_8).readText()
                        }
                    }.getOrNull()
                }
                val success = raw != null && viewModel.importBackupJson(raw)
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = if (success) strings.importSuccess else strings.importError,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val currentListTitle = state.titleFor(state.selectedTab, strings)
    val backdropState = rememberLiquidBackdropState()
    val isDark = LocalIsDarkTheme.current

    val handleDelete: (ShoppingItem) -> Unit = { item ->
        viewModel.deleteItem(item)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = strings.deletedMessage(item.title),
                actionLabel = strings.undo,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = state,
                contentKey = { it.selectedTab },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content",
                modifier = Modifier
                    .fillMaxSize()
                    .liquidBackdropSource(backdropState)
            ) { tabState ->
                val tabListTitle = tabState.titleFor(tabState.selectedTab, strings)
                val isEmpty = tabState.activeItems.isEmpty() && tabState.checkedItems.isEmpty()
                if (isEmpty) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        EditableListTitle(
                            title = tabListTitle,
                            contentDesc = strings.renameListDesc(tabListTitle),
                            onClick = { showRenameDialog = true },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 16.dp, end = 16.dp, top = 66.dp)
                        )
                        EmptyCategoryState(
                            icon = tabState.iconFor(tabState.selectedTab),
                            listTitle = tabListTitle
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = innerPadding.calculateTopPadding() + 66.dp,
                            bottom = innerPadding.calculateBottomPadding() + 168.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item(key = "list_title_header") {
                            EditableListTitle(
                                title = tabListTitle,
                                contentDesc = strings.renameListDesc(tabListTitle),
                                onClick = { showRenameDialog = true },
                                modifier = Modifier
                                    .padding(bottom = 4.dp)
                                    .animateItem()
                            )
                        }
                    val subtitle = buildSubtitle(
                        strings = strings,
                        activeCount = tabState.activeItems.size,
                        checkedCount = tabState.checkedItems.size
                    )
                    if (subtitle != null) {
                        item(key = "status_summary") {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 8.dp)
                                    .animateItem()
                            )
                        }
                    }

                    if (tabState.activeItems.isEmpty() && tabState.checkedItems.isNotEmpty()) {
                        item(key = "all_done_banner") {
                            AllDoneBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .animateItem()
                            )
                        }
                    }

                    // Active (unchecked) items at the top, sorted by priority.
                    itemsIndexed(
                        items = tabState.activeItems,
                        key = { _, item -> item.id }
                    ) { index, item ->
                        ShoppingItemCard(
                            item = item,
                            shape = segmentedItemShape(index, tabState.activeItems.size),
                            onToggleChecked = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleItemChecked(item.id)
                            },
                            onClick = { editingItem = item },
                            modifier = Modifier.animateItem(
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        )
                    }

                    // Checked items stay visible at the bottom of the list.
                    if (tabState.checkedItems.isNotEmpty()) {
                        item(key = "checked_section_header") {
                            CheckedSectionHeader(
                                count = tabState.checkedItems.size,
                                expanded = tabState.showCheckedSection,
                                onToggleExpanded = viewModel::toggleCheckedSectionExpanded,
                                onClearChecked = viewModel::clearCheckedInCurrentTab,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = if (tabState.activeItems.isNotEmpty()) 16.dp else 4.dp,
                                        bottom = 6.dp
                                    )
                                    .animateItem()
                            )
                        }

                        if (tabState.showCheckedSection) {
                            itemsIndexed(
                                items = tabState.checkedItems,
                                key = { _, item -> item.id }
                            ) { index, item ->
                                ShoppingItemCard(
                                    item = item,
                                    shape = segmentedItemShape(index, tabState.checkedItems.size),
                                    onToggleChecked = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.toggleItemChecked(item.id)
                                    },
                                    onClick = { editingItem = item },
                                    modifier = Modifier.animateItem(
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
            }

            FloatingTopActions(
                backdropState = backdropState,
                themeMode = state.themeMode,
                hasAnyItems = state.activeItems.isNotEmpty() || state.checkedItems.isNotEmpty(),
                hasCheckedItems = state.checkedItems.isNotEmpty(),
                showMenu = showOverflowMenu,
                onReminder = {
                    val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                        data = CalendarContract.Events.CONTENT_URI
                        putExtra(CalendarContract.Events.TITLE, currentListTitle)
                    }
                    runCatching { context.startActivity(calendarIntent) }
                },
                onShare = {
                    val shareText = buildShareText(
                        listTitle = currentListTitle,
                        activeItems = state.activeItems,
                        checkedItems = state.checkedItems
                    )
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, currentListTitle)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(
                        Intent.createChooser(sendIntent, strings.shareListDesc)
                    )
                },
                onThemeClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val nextMode = when (state.themeMode) {
                        ThemeMode.SYSTEM -> ThemeMode.LIGHT
                        ThemeMode.LIGHT -> ThemeMode.DARK
                        ThemeMode.DARK -> ThemeMode.SYSTEM
                    }
                    viewModel.setThemeMode(nextMode)
                },
                onMenuToggle = { showOverflowMenu = !showOverflowMenu },
                onMenuDismiss = { showOverflowMenu = false },
                onRename = {
                    showOverflowMenu = false
                    showRenameDialog = true
                },
                onLanguage = {
                    showOverflowMenu = false
                    showLanguageDialog = true
                },
                onImportExport = {
                    showOverflowMenu = false
                    showImportExportDialog = true
                },
                onClearChecked = {
                    showOverflowMenu = false
                    viewModel.clearCheckedInCurrentTab()
                },
                onClearAll = {
                    showOverflowMenu = false
                    showClearConfirm = true
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 16.dp)
            )

            // Liquid Glass "+" FAB with lens refraction above the floating bottom bar.
            LiquidGlassSurface(
                backdropState = backdropState,
                shape = RoundedCornerShape(20.dp),
                cornerRadiusDp = 20.dp,
                tintColor = if (isDark) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                },
                refractionDp = 16.dp,
                blurDp = 10.dp,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showAddSheet = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 92.dp)
                    .size(58.dp)
                    .semantics { contentDescription = strings.addItemDesc }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Floating Liquid Glass bottom bar with sliding lens indicator.
            LiquidGlassBottomBar(
                backdropState = backdropState,
                selectedTab = state.selectedTab,
                titleFor = { state.titleFor(it, strings) },
                iconFor = { state.iconFor(it) },
                groceriesRemainingCount = state.groceriesRemainingCount,
                miscRemainingCount = state.miscRemainingCount,
                onSelectTab = { category ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectTab(category)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }

    if (showAddSheet) {
        ItemEditorBottomSheet(
            existingItem = null,
            defaultCategory = state.selectedTab,
            categoryLabel = { state.titleFor(it, strings) },
            categoryIcon = { state.iconFor(it) },
            checkedItems = state.allCheckedItems,
            onRestoreCheckedItem = viewModel::restoreCheckedItem,
            onDismiss = { showAddSheet = false },
            onSave = { title, note, category, priority, _ ->
                viewModel.addItem(title, note, category, priority)
            }
        )
    }

    editingItem?.let { item ->
        ItemEditorBottomSheet(
            existingItem = item,
            defaultCategory = item.category,
            categoryLabel = { state.titleFor(it, strings) },
            categoryIcon = { state.iconFor(it) },
            onDismiss = { editingItem = null },
            onSave = { title, note, category, priority, isChecked ->
                viewModel.updateItem(item.id, title, note, category, priority, isChecked)
            },
            onDelete = handleDelete
        )
    }

    if (showRenameDialog) {
        RenameListDialog(
            currentTitle = currentListTitle,
            defaultTitle = strings.defaultTitleFor(state.selectedTab),
            currentIcon = state.iconFor(state.selectedTab),
            onSave = { newTitle, newIcon ->
                viewModel.renameList(
                    category = state.selectedTab,
                    newTitle = newTitle,
                    defaultTitle = strings.defaultTitleFor(state.selectedTab),
                    icon = newIcon
                )
            },
            onDismiss = { showRenameDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = state.language,
            onSelect = viewModel::setLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemePickerDialog(
            currentMode = state.themeMode,
            onSelect = viewModel::setThemeMode,
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showClearConfirm) {
        ClearTabConfirmDialog(
            categoryLabel = currentListTitle,
            onConfirm = viewModel::clearAllInCurrentTab,
            onDismiss = { showClearConfirm = false }
        )
    }

    if (showImportExportDialog) {
        ImportExportDialog(
            onExport = {
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                exportLauncher.launch("2list-backup-$date.json")
            },
            onImport = {
                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onDismiss = { showImportExportDialog = false }
        )
    }
}

@Composable
private fun EditableListTitle(
    title: String,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = contentDesc
            }
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FloatingTopActions(
    backdropState: LiquidBackdropState,
    themeMode: ThemeMode,
    hasAnyItems: Boolean,
    hasCheckedItems: Boolean,
    showMenu: Boolean,
    onReminder: () -> Unit,
    onShare: () -> Unit,
    onThemeClick: () -> Unit,
    onMenuToggle: () -> Unit,
    onMenuDismiss: () -> Unit,
    onRename: () -> Unit,
    onLanguage: () -> Unit,
    onImportExport: () -> Unit,
    onClearChecked: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val density = LocalDensity.current
    val isDark = LocalIsDarkTheme.current
    val glassTint = if (isDark) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.44f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.56f)
    }
    val contentColor = MaterialTheme.colorScheme.onSecondaryContainer

    Box(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassSurface(
                backdropState = backdropState,
                shape = RoundedCornerShape(15.dp),
                cornerRadiusDp = 15.dp,
                tintColor = glassTint,
                refractionDp = 14.dp,
                blurDp = 8.dp,
                onClick = onReminder,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.addReminderDesc }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_notifications),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            LiquidGlassSurface(
                backdropState = backdropState,
                shape = CircleShape,
                cornerRadiusDp = 23.dp,
                tintColor = if (hasAnyItems) glassTint else glassTint.copy(alpha = 0.28f),
                refractionDp = 14.dp,
                blurDp = 8.dp,
                onClick = if (hasAnyItems) onShare else null,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.shareListDesc }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = null,
                    tint = if (hasAnyItems) contentColor else contentColor.copy(alpha = 0.38f),
                    modifier = Modifier.size(21.dp)
                )
            }

            val themeIcon = when (themeMode) {
                ThemeMode.SYSTEM -> R.drawable.ic_theme_auto
                ThemeMode.LIGHT -> R.drawable.ic_theme_light
                ThemeMode.DARK -> R.drawable.ic_theme_dark
            }
            LiquidGlassSurface(
                backdropState = backdropState,
                shape = RoundedCornerShape(15.dp),
                cornerRadiusDp = 15.dp,
                tintColor = glassTint,
                refractionDp = 14.dp,
                blurDp = 8.dp,
                onClick = onThemeClick,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.themeTitle }
            ) {
                Icon(
                    painter = painterResource(themeIcon),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            LiquidGlassSurface(
                backdropState = backdropState,
                shape = CircleShape,
                cornerRadiusDp = 18.dp,
                tintColor = glassTint,
                refractionDp = 14.dp,
                blurDp = 8.dp,
                onClick = onMenuToggle,
                modifier = Modifier
                    .width(36.dp)
                    .height(46.dp)
                    .semantics { contentDescription = strings.moreOptions }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_vert),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        if (showMenu) {
            val menuOffsetY = with(density) { 54.dp.roundToPx() }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, menuOffsetY),
                onDismissRequest = onMenuDismiss,
                properties = PopupProperties(focusable = true)
            ) {
                val visibleState = remember { MutableTransitionState(false) }.apply {
                    targetState = true
                }
                AnimatedVisibility(
                    visibleState = visibleState,
                    enter = fadeIn() + scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        transformOrigin = TransformOrigin(1f, 0f)
                    ),
                    exit = fadeOut() + scaleOut(transformOrigin = TransformOrigin(1f, 0f))
                ) {
                    val menuFrostedTint = if (isDark) {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.74f)
                    } else {
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.74f)
                    }
                    LiquidGlassSurface(
                        backdropState = backdropState,
                        shape = RoundedCornerShape(24.dp),
                        cornerRadiusDp = 24.dp,
                        tintColor = menuFrostedTint,
                        refractionDp = 6.dp,
                        blurDp = 16.dp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            ExpressiveMenuItem(
                                text = strings.renameListAction,
                                iconRes = R.drawable.ic_edit,
                                onClick = onRename
                            )
                            ExpressiveMenuItem(
                                text = strings.languageMenuLabel,
                                iconRes = R.drawable.ic_language,
                                onClick = onLanguage
                            )
                            ExpressiveMenuItem(
                                text = strings.importExportMenu,
                                iconRes = R.drawable.ic_import_export,
                                onClick = onImportExport
                            )
                            if (hasCheckedItems) {
                                ExpressiveMenuItem(
                                    text = strings.clearCheckedMenu,
                                    iconRes = R.drawable.ic_done_all,
                                    onClick = onClearChecked
                                )
                            }
                            if (hasAnyItems) {
                                ExpressiveMenuItem(
                                    text = strings.clearAllMenu,
                                    iconRes = R.drawable.ic_delete,
                                    isDestructive = true,
                                    onClick = onClearAll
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
private fun ExpressiveMenuItem(
    text: String,
    iconRes: Int,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val contentColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        contentColor = contentColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun LiquidGlassBottomBar(
    backdropState: LiquidBackdropState,
    selectedTab: ShoppingCategory,
    titleFor: (ShoppingCategory) -> String,
    iconFor: (ShoppingCategory) -> ListIcon,
    groceriesRemainingCount: Int,
    miscRemainingCount: Int,
    onSelectTab: (ShoppingCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val categories = ShoppingCategory.entries
    val selectedIndex = categories.indexOf(selectedTab).coerceAtLeast(0)

    LiquidGlassSurface(
        backdropState = backdropState,
        shape = CircleShape,
        cornerRadiusDp = 34.dp,
        refractionDp = 14.dp,
        blurDp = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / categories.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "glass_tab_indicator"
            )

            val lensFill = if (isDark) {
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f)
            } else {
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f)
            }
            val lensRim = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f)
                    )
                } else {
                    listOf(
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.95f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                    )
                }
            )

            // Sliding active lens pill.
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(lensFill)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                    .border(1.5.dp, lensRim, CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                categories.forEach { category ->
                    val selected = selectedTab == category
                    val tabTitle = titleFor(category)
                    val badgeCount = when (category) {
                        ShoppingCategory.GROCERIES -> groceriesRemainingCount
                        ShoppingCategory.MISC -> miscRemainingCount
                    }
                    val iconRes = listIconRes(iconFor(category), selected = selected)
                    val tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Tab,
                                onClick = {
                                    if (!selected) onSelectTab(category)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(
                                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(iconRes),
                                    contentDescription = tabTitle,
                                    tint = tint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tabTitle,
                                color = tint,
                                fontSize = 13.sp,
                                lineHeight = 15.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    shape: RoundedCornerShape,
    onToggleChecked: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val containerColor by animateColorAsState(
        targetValue = if (item.isChecked) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "item_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (item.isChecked) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "item_text"
    )
    val checkBgColor by animateColorAsState(
        targetValue = if (item.isChecked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0f)
        },
        label = "check_bg"
    )
    val checkBorderColor by animateColorAsState(
        targetValue = if (item.isChecked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline
        },
        label = "check_border"
    )
    val dotColor = priorityColor(item.priority)
    val dotAlpha by animateFloatAsState(
        targetValue = if (item.isChecked) 0.42f else 1.0f,
        label = "priority_dot_alpha"
    )
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onToggleChecked()
            }
            false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val swipeBgColor = if (item.isChecked) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val swipeIconTint = if (item.isChecked) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(swipeBgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = swipeIconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = containerColor,
            tonalElevation = 0.dp
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Generous 48dp circular touch target for toggling purchased state.
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Checkbox,
                        onClick = onToggleChecked
                    )
                    .semantics {
                        contentDescription = if (item.isChecked) {
                            strings.uncheckItemDesc(item.title)
                        } else {
                            strings.checkItemDesc(item.title)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(checkBgColor)
                        .border(
                            width = 2.dp,
                            color = checkBorderColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.isChecked) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (item.isChecked) 0.55f else 0.9f
                        ),
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Priority dot on the right side of the row (no text label).
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(dotColor)
                    .semantics {
                        contentDescription = strings.priorityDesc(item.priority)
                    }
            )
        }
        }
    }
}

@Composable
private fun CheckedSectionHeader(
    count: Int,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onClearChecked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "chevron_rotation"
    )

    Row(
        modifier = modifier
            .padding(start = 6.dp, end = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = if (expanded) strings.collapseCheckedDesc else strings.expandCheckedDesc,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(arrowRotation)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.checkedSection(count),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TextButton(onClick = onClearChecked) {
            Text(
                text = strings.clear,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AllDoneBanner(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.padding(vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = strings.allDoneTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = strings.allDoneSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun EmptyCategoryState(
    icon: ListIcon,
    listTitle: String
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                val iconRes = if (icon == ListIcon.GROCERIES) {
                    R.drawable.ic_shopping_bag
                } else {
                    listIconRes(icon, selected = false)
                }
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = strings.emptyTitle(listTitle),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strings.emptySubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun buildSubtitle(strings: AppStrings, activeCount: Int, checkedCount: Int): String? {
    return when {
        activeCount == 0 && checkedCount == 0 -> null
        activeCount > 0 && checkedCount == 0 -> strings.subtitleActiveOnly(activeCount)
        activeCount == 0 && checkedCount > 0 -> strings.subtitleCheckedOnly(checkedCount)
        else -> strings.subtitleBoth(activeCount, checkedCount)
    }
}

private fun segmentedItemShape(index: Int, count: Int): RoundedCornerShape {
    val outer = 24.dp
    val inner = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(
            topStart = outer,
            topEnd = outer,
            bottomStart = inner,
            bottomEnd = inner
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = inner,
            topEnd = inner,
            bottomStart = outer,
            bottomEnd = outer
        )
        else -> RoundedCornerShape(inner)
    }
}

private fun buildShareText(
    listTitle: String,
    activeItems: List<ShoppingItem>,
    checkedItems: List<ShoppingItem>
): String {
    return buildString {
        appendLine(listTitle)
        appendLine()
        activeItems.forEach { item ->
            appendLine(formatShareLine(item, isChecked = false))
        }
        checkedItems.forEach { item ->
            appendLine(formatShareLine(item, isChecked = true))
        }
    }.trimEnd()
}

private fun formatShareLine(item: ShoppingItem, isChecked: Boolean): String {
    val prefix = if (isChecked) "{+} " else ""
    return if (item.note.isNotBlank()) {
        "$prefix${item.title} (${item.note})"
    } else {
        "$prefix${item.title}"
    }
}
