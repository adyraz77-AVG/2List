package com.shoppinglist.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.provider.CalendarContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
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
import com.shoppinglist.app.ui.theme.ExpressiveMotionScheme
import com.shoppinglist.app.ui.theme.LocalAppStrings
import com.shoppinglist.app.ui.theme.priorityColor
import kotlin.math.abs
import kotlin.math.roundToInt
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

    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var editingItemId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingItem = editingItemId?.let { id ->
        state.activeItems.find { it.id == id } ?: state.checkedItems.find { it.id == id }
    }
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }
    var showImportExportDialog by rememberSaveable { mutableStateOf(false) }
    var openedItemId by remember { mutableStateOf<String?>(null) }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isActivityImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(state.selectedTab) {
        openedItemId = null
    }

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

    val fabElevation = FloatingActionButtonDefaults.elevation(
        defaultElevation = 2.dp,
        pressedElevation = 2.dp,
        focusedElevation = 2.dp,
        hoveredElevation = 2.dp
    )

    Row(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (!isLandscape) {
                    var swapRotationCount by remember { mutableIntStateOf(0) }
                    val swapIconRotation by animateFloatAsState(
                        targetValue = swapRotationCount * 180f,
                        animationSpec = ExpressiveMotionScheme.fastSpatialSpec(),
                        label = "swap_list_rotation"
                    )
                    val nextCategory = if (state.selectedTab == ShoppingCategory.GROCERIES) {
                        ShoppingCategory.MISC
                    } else {
                        ShoppingCategory.GROCERIES
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmallFloatingActionButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                swapRotationCount += 1
                                viewModel.selectTab(nextCategory)
                            },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            elevation = fabElevation,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_swap_horiz),
                                contentDescription = state.titleFor(nextCategory, strings),
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(swapIconRotation)
                            )
                        }

                        FloatingActionButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAddSheet = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            elevation = fabElevation
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = strings.addItemDesc,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!isLandscape) {
                    ExpressiveNavigationBar(
                        selectedTab = state.selectedTab,
                        titleFor = { state.titleFor(it, strings) },
                        iconFor = { state.iconFor(it) },
                        onSelectTab = { category ->
                            if (state.selectedTab != category) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.selectTab(category)
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
        val groceriesListState = rememberLazyListState()
        val miscListState = rememberLazyListState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = state,
                contentKey = { it.selectedTab },
                transitionSpec = {
                    fadeIn(animationSpec = ExpressiveMotionScheme.defaultEffectsSpec()) togetherWith
                        fadeOut(animationSpec = ExpressiveMotionScheme.fastEffectsSpec())
                },
                label = "tab_content",
                modifier = Modifier.fillMaxSize()
            ) { tabState ->
                val tabListTitle = tabState.titleFor(tabState.selectedTab, strings)
                val isEmpty = tabState.activeItems.isEmpty() && tabState.checkedItems.isEmpty()
                if (isEmpty) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                    val listState = when (tabState.selectedTab) {
                        ShoppingCategory.GROCERIES -> groceriesListState
                        ShoppingCategory.MISC -> miscListState
                    }
                    LaunchedEffect(listState.isScrollInProgress) {
                        if (listState.isScrollInProgress && openedItemId != null) {
                            openedItemId = null
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 66.dp,
                            bottom = if (isLandscape) 24.dp else 136.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item(key = "list_title_header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .animateItem()
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${tabState.activeItems.size} / ${tabState.checkedItems.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                EditableListTitle(
                                    title = tabListTitle,
                                    contentDesc = strings.renameListDesc(tabListTitle),
                                    onClick = { showRenameDialog = true },
                                    modifier = Modifier.weight(1f, fill = false)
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
                        val isOpened = openedItemId == item.id
                        ShoppingItemCard(
                            item = item,
                            shape = segmentedItemShape(index, tabState.activeItems.size),
                            isOpened = isOpened,
                            onOpen = { openedItemId = item.id },
                            onClose = {
                                if (openedItemId == item.id) openedItemId = null
                            },
                            onShare = {
                                val text = buildItemShareText(item)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, strings.shareListDesc)
                                )
                            },
                            onReminder = {
                                val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, item.title)
                                    if (item.note.isNotBlank()) {
                                        putExtra(CalendarContract.Events.DESCRIPTION, item.note.trim())
                                    }
                                }
                                try {
                                    context.startActivity(calendarIntent)
                                } catch (_: ActivityNotFoundException) {
                                }
                            },
                            onToggleChecked = {
                                if (isOpened) {
                                    openedItemId = null
                                } else {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleItemChecked(item.id)
                                }
                            },
                            onClick = {
                                if (isOpened) {
                                    openedItemId = null
                                } else {
                                    editingItemId = item.id
                                }
                            },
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
                                val isOpened = openedItemId == item.id
                                ShoppingItemCard(
                                    item = item,
                                    shape = segmentedItemShape(index, tabState.checkedItems.size),
                                    isOpened = isOpened,
                                    onOpen = { openedItemId = item.id },
                                    onClose = {
                                        if (openedItemId == item.id) openedItemId = null
                                    },
                                    onShare = {
                                        val text = buildItemShareText(item)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(sendIntent, strings.shareListDesc)
                                        )
                                    },
                                    onReminder = {
                                        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                                            data = CalendarContract.Events.CONTENT_URI
                                            putExtra(CalendarContract.Events.TITLE, item.title)
                                            if (item.note.isNotBlank()) {
                                                putExtra(
                                                    CalendarContract.Events.DESCRIPTION,
                                                    item.note.trim()
                                                )
                                            }
                                        }
                                        try {
                                            context.startActivity(calendarIntent)
                                        } catch (_: ActivityNotFoundException) {
                                        }
                                    },
                                    onToggleChecked = {
                                        if (isOpened) {
                                            openedItemId = null
                                        } else {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.toggleItemChecked(item.id)
                                        }
                                    },
                                    onClick = {
                                        if (isOpened) {
                                            openedItemId = null
                                        } else {
                                            editingItemId = item.id
                                        }
                                    },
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
                    .padding(top = 8.dp, end = 16.dp)
            )
        }
        }

        if (isLandscape) {
            ExpressiveNavigationRail(
                selectedTab = state.selectedTab,
                titleFor = { state.titleFor(it, strings) },
                iconFor = { state.iconFor(it) },
                addItemDesc = strings.addItemDesc,
                onAddClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showAddSheet = true
                },
                onSelectTab = { category ->
                    if (state.selectedTab != category) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.selectTab(category)
                    }
                }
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
            isActivityImeVisible = isActivityImeVisible,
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
            isActivityImeVisible = isActivityImeVisible,
            onDismiss = { editingItemId = null },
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
            isActivityImeVisible = isActivityImeVisible,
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
    val containerColor = MaterialTheme.colorScheme.secondaryContainer
    val contentColor = MaterialTheme.colorScheme.onSecondaryContainer

    Box(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onReminder,
                shape = RoundedCornerShape(15.dp),
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.addReminderDesc }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_notifications),
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onShare,
                enabled = hasAnyItems,
                shape = CircleShape,
                color = if (hasAnyItems) containerColor else containerColor.copy(alpha = 0.45f),
                contentColor = if (hasAnyItems) contentColor else contentColor.copy(alpha = 0.38f),
                shadowElevation = if (hasAnyItems) 2.dp else 0.dp,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.shareListDesc }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            val themeIcon = when (themeMode) {
                ThemeMode.SYSTEM -> R.drawable.ic_theme_auto
                ThemeMode.LIGHT -> R.drawable.ic_theme_light
                ThemeMode.DARK -> R.drawable.ic_theme_dark
            }
            Surface(
                onClick = onThemeClick,
                shape = RoundedCornerShape(15.dp),
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = strings.themeTitle }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(themeIcon),
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onMenuToggle,
                shape = CircleShape,
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .width(36.dp)
                    .height(46.dp)
                    .semantics { contentDescription = strings.moreOptions }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                }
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
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 3.dp,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        ),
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
private fun SwipeableRevealItem(
    itemId: String,
    isOpened: Boolean,
    isChecked: Boolean,
    shape: RoundedCornerShape,
    onOpen: () -> Unit,
    onClose: () -> Unit,
    onShareClick: () -> Unit,
    onReminderClick: () -> Unit,
    onToggleChecked: () -> Unit,
    shareDescription: String,
    reminderDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val revealWidth = 136.dp
    val revealWidthPx = with(density) { revealWidth.toPx() }
    val toggleMaxPx = with(density) { 104.dp.toPx() }
    val toggleThresholdPx = with(density) { 64.dp.toPx() }
    val offsetX = remember(itemId) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var isDragging by remember(itemId) { mutableStateOf(false) }
    var startedOpened by remember(itemId) { mutableStateOf(false) }
    val snapSpec = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    LaunchedEffect(isOpened, revealWidthPx) {
        if (!isDragging) {
            offsetX.animateTo(if (isOpened) revealWidthPx else 0f, snapSpec)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
    ) {
        // Background layer matching the card height without altering width constraints.
        Box(modifier = Modifier.matchParentSize()) {
            // Left reveal action panel (Share + Reminder), only rendered while swiped open.
            if (offsetX.value > 0.5f) {
                Row(
                    modifier = Modifier
                        .width(revealWidth)
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                ) {
                    Surface(
                        onClick = {
                            onClose()
                            onShareClick()
                        },
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics { contentDescription = shareDescription }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            onClose()
                            onReminderClick()
                        },
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics { contentDescription = reminderDescription }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_notifications),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Right-to-left swipe background for toggling completion status.
            if (offsetX.value < 0f) {
                val swipeBgColor = if (isChecked) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val swipeIconTint = if (isChecked) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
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
        }

        // Foreground draggable card.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(itemId, revealWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            startedOpened = isOpened
                            if (!isOpened) {
                                onOpen()
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val minOffset = if (startedOpened) 0f else -toggleMaxPx
                                val next = (offsetX.value + dragAmount).coerceIn(minOffset, revealWidthPx)
                                offsetX.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            when {
                                !startedOpened && offsetX.value <= -toggleThresholdPx -> {
                                    onClose()
                                    onToggleChecked()
                                    scope.launch { offsetX.animateTo(0f, snapSpec) }
                                }
                                offsetX.value > (if (startedOpened) revealWidthPx * 0.65f else revealWidthPx * 0.4f) -> {
                                    onOpen()
                                    scope.launch { offsetX.animateTo(revealWidthPx, snapSpec) }
                                }
                                else -> {
                                    onClose()
                                    scope.launch { offsetX.animateTo(0f, snapSpec) }
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            if (startedOpened) {
                                scope.launch { offsetX.animateTo(revealWidthPx, snapSpec) }
                            } else {
                                onClose()
                                scope.launch { offsetX.animateTo(0f, snapSpec) }
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    shape: RoundedCornerShape,
    isOpened: Boolean,
    onOpen: () -> Unit,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onReminder: () -> Unit,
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

    SwipeableRevealItem(
        itemId = item.id,
        isOpened = isOpened,
        isChecked = item.isChecked,
        shape = shape,
        onOpen = onOpen,
        onClose = onClose,
        onShareClick = onShare,
        onReminderClick = onReminder,
        onToggleChecked = onToggleChecked,
        shareDescription = strings.shareListDesc,
        reminderDescription = strings.addReminderDesc,
        modifier = modifier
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
                    maxLines = 1,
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
                        maxLines = 1,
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
                text = if (expanded) strings.hideCheckedLabel else strings.showCheckedLabel,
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

private fun buildItemShareText(item: ShoppingItem): String {
    return if (item.note.isNotBlank()) {
        "${item.title}\n${item.note.trim()}"
    } else {
        item.title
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

@Composable
private fun ExpressiveNavigationBar(
    selectedTab: ShoppingCategory,
    titleFor: (ShoppingCategory) -> String,
    iconFor: (ShoppingCategory) -> ListIcon,
    onSelectTab: (ShoppingCategory) -> Unit
) {
    val categories = ShoppingCategory.entries
    val selectedIndex = categories.indexOf(selectedTab).coerceAtLeast(0)
    val baseIndicatorWidth = 64.dp
    val indicatorHeight = 32.dp

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .fillMaxWidth()
                .height(80.dp)
        ) {
            val tabWidth = maxWidth / categories.size
            val targetOffsetX = tabWidth * selectedIndex + (tabWidth - baseIndicatorWidth) / 2
            val indicatorOffsetX by animateDpAsState(
                targetValue = targetOffsetX,
                animationSpec = ExpressiveMotionScheme.fastSpatialSpec(),
                label = "nav_pill_offset_x"
            )
            val travelDelta = abs((indicatorOffsetX - targetOffsetX).value)
            val pillStretch = (travelDelta * 0.14f).coerceAtMost(18f).dp
            val pillWidth = baseIndicatorWidth + pillStretch

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffsetX - pillStretch / 2, y = 14.dp)
                    .size(width = pillWidth, height = indicatorHeight)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                categories.forEach { category ->
                    val selected = category == selectedTab
                    val tabTitle = titleFor(category)
                    val iconRes = listIconRes(iconFor(category), selected = selected)

                    val iconColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ExpressiveMotionScheme.fastEffectsSpec(),
                        label = "nav_icon_color"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ExpressiveMotionScheme.fastEffectsSpec(),
                        label = "nav_text_color"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(category) }
                            )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(width = baseIndicatorWidth, height = indicatorHeight)
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = tabTitle,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tabTitle,
                            color = textColor,
                            fontSize = 14.sp,
                            lineHeight = 16.sp,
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

@Composable
private fun ExpressiveNavigationRail(
    selectedTab: ShoppingCategory,
    titleFor: (ShoppingCategory) -> String,
    iconFor: (ShoppingCategory) -> ListIcon,
    addItemDesc: String,
    onAddClick: () -> Unit,
    onSelectTab: (ShoppingCategory) -> Unit
) {
    // Bottom-to-top visual order: List 1 at bottom, List 2 above it, "+" FAB above List 2.
    val railCategories = listOf(ShoppingCategory.MISC, ShoppingCategory.GROCERIES)

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Vertical + WindowInsetsSides.End
        )
    ) {
        Spacer(modifier = Modifier.weight(1f))

        FloatingActionButton(
            onClick = onAddClick,
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 2.dp,
                pressedElevation = 2.dp,
                focusedElevation = 2.dp,
                hoveredElevation = 2.dp
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = addItemDesc,
                modifier = Modifier.size(26.dp)
            )
        }

        railCategories.forEach { category ->
            Spacer(modifier = Modifier.weight(1f))

            val selected = category == selectedTab
            val tabTitle = titleFor(category)
            val iconRes = listIconRes(iconFor(category), selected = selected)

            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(category) },
                icon = {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = tabTitle,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = tabTitle,
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
