package com.shoppinglist.app.ui.components

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.findViewTreeOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.shoppinglist.app.R
import com.shoppinglist.app.data.AppLanguage
import com.shoppinglist.app.data.ItemPriority
import com.shoppinglist.app.data.ListIcon
import com.shoppinglist.app.data.ShoppingCategory
import com.shoppinglist.app.data.ShoppingItem
import com.shoppinglist.app.data.ThemeMode
import com.shoppinglist.app.ui.theme.LocalAppStrings
import com.shoppinglist.app.ui.theme.ResolvedLanguage
import com.shoppinglist.app.ui.theme.currentSystemLanguageCode
import com.shoppinglist.app.ui.theme.priorityCheckTint
import com.shoppinglist.app.ui.theme.priorityColor
import com.shoppinglist.app.ui.theme.resolveLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemEditorBottomSheet(
    existingItem: ShoppingItem?,
    defaultCategory: ShoppingCategory,
    categoryLabel: (ShoppingCategory) -> String,
    categoryIcon: (ShoppingCategory) -> ListIcon = {
        if (it == ShoppingCategory.GROCERIES) ListIcon.GROCERIES else ListIcon.MISC
    },
    checkedItems: List<ShoppingItem> = emptyList(),
    isActivityImeVisible: Boolean = false,
    onRestoreCheckedItem: ((ShoppingItem) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, category: ShoppingCategory, priority: ItemPriority, isChecked: Boolean) -> Unit,
    onDelete: ((ShoppingItem) -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    var title by rememberSaveable(existingItem?.id) { mutableStateOf(existingItem?.title ?: "") }
    var note by rememberSaveable(existingItem?.id) { mutableStateOf(existingItem?.note ?: "") }
    var category by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.category ?: defaultCategory)
    }
    var priority by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.priority ?: ItemPriority.LOW)
    }
    var isChecked by rememberSaveable(existingItem?.id) {
        mutableStateOf(existingItem?.isChecked ?: false)
    }

    val focusRequester = remember { FocusRequester() }
    val isEditing = existingItem != null
    val canSave = title.isNotBlank()
    val suggestions = remember(title, category, checkedItems, isEditing, onRestoreCheckedItem) {
        if (isEditing || onRestoreCheckedItem == null) {
            emptyList()
        } else {
            findCheckedSuggestions(
                query = title,
                checkedItems = checkedItems,
                preferredCategory = category
            )
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(isLandscape) {
        if (!isLandscape) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        val localImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        val isImeVisible = isActivityImeVisible || localImeVisible
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        DialogBackHandler(
            onBack = {
                if (isImeVisible) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                } else {
                    onDismiss()
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (isEditing) strings.editItemTitle else strings.newItemTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.nameLabel) },
                placeholder = {
                    Text(
                        if (category == ShoppingCategory.GROCERIES) strings.groceriesPlaceholder
                        else strings.miscPlaceholder
                    )
                },
                singleLine = false,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )

            AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.restoreSuggestionHeader,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    suggestions.forEach { item ->
                        val subtitle = buildString {
                            if (item.note.isNotBlank()) append(item.note)
                            if (item.category != category) {
                                if (isNotEmpty()) append(" · ")
                                append(categoryLabel(item.category))
                            }
                        }
                        Surface(
                            onClick = {
                                onRestoreCheckedItem?.invoke(item)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(priorityColor(item.priority))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (subtitle.isNotEmpty()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.restoreSuggestionAction,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(30) },
                label = { Text(strings.noteLabel) },
                placeholder = { Text(strings.notePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (canSave) {
                            onSave(title, note, category, priority, isChecked)
                            onDismiss()
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ShoppingCategory.entries.forEach { option ->
                    val selected = category == option
                    FilterChip(
                        selected = selected,
                        onClick = { category = option },
                        label = {
                            Text(
                                text = categoryLabel(option),
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            val iconRes = listIconRes(categoryIcon(option), selected = selected)
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Priority selector on the left, completion toggle on the right when editing.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ItemPriority.entries.forEach { option ->
                        val selected = priority == option
                        val dotColor = priorityColor(option)
                        val checkTint = priorityCheckTint(option)
                        val scale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 1.0f,
                            label = "priority_scale"
                        )
                        val ringWidth by animateDpAsState(
                            targetValue = if (selected) 2.5.dp else 0.dp,
                            label = "priority_ring"
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .selectable(
                                    selected = selected,
                                    onClick = { priority = option },
                                    role = Role.RadioButton
                                )
                                .semantics {
                                    contentDescription = strings.priorityDesc(option)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .scale(scale)
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                width = ringWidth,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = checkTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (isEditing) {
                    Surface(
                        onClick = { isChecked = !isChecked },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isChecked) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        },
                        contentColor = if (isChecked) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        border = if (isChecked) {
                            null
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .semantics {
                                contentDescription = strings.checkedStatusLabel
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isChecked) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_done_all),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .border(
                                            width = 1.75.dp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.cancel,
                onConfirm = {
                    if (canSave) {
                        onSave(title, note, category, priority, isChecked)
                        onDismiss()
                    }
                },
                confirmEnabled = canSave,
                confirmDescription = if (isEditing) strings.save else strings.add,
                onDelete = if (existingItem != null && onDelete != null) {
                    {
                        onDelete(existingItem)
                        onDismiss()
                    }
                } else null,
                deleteDescription = strings.delete
            )
        }
    }
}

@Composable
fun RenameListDialog(
    currentTitle: String,
    defaultTitle: String,
    currentIcon: ListIcon,
    isActivityImeVisible: Boolean = false,
    onSave: (String, ListIcon) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var fieldValue by rememberSaveable(currentTitle, stateSaver = TextFieldValue.Saver) {
        val initialText = currentTitle.take(14)
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var selectedIcon by rememberSaveable(currentIcon) { mutableStateOf(currentIcon) }
    val focusRequester = remember { FocusRequester() }
    val canSave = fieldValue.text.isNotBlank()

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(isLandscape) {
        if (!isLandscape) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = strings.renameListTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            val localImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            val isImeVisible = isActivityImeVisible || localImeVisible
            val keyboardController = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            DialogBackHandler(
                onBack = {
                    if (isImeVisible) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    } else {
                        onDismiss()
                    }
                }
            )

            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = fieldValue,
                    onValueChange = { newValue ->
                        fieldValue = if (newValue.text.length <= 14) {
                            newValue
                        } else {
                            TextFieldValue(
                                text = newValue.text.take(14),
                                selection = TextRange(
                                    newValue.selection.start.coerceAtMost(14),
                                    newValue.selection.end.coerceAtMost(14)
                                )
                            )
                        }
                    },
                    label = { Text(strings.nameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (canSave) {
                                onSave(fieldValue.text, selectedIcon)
                                onDismiss()
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.selectableGroup()
                ) {
                    ListIcon.entries.chunked(3).forEach { rowIcons ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowIcons.forEach { icon ->
                                val isSelected = selectedIcon == icon
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .selectable(
                                            selected = isSelected,
                                            onClick = { selectedIcon = icon },
                                            role = Role.RadioButton
                                        )
                                        .semantics {
                                            contentDescription = strings.iconLabel(icon)
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = if (isSelected) {
                                        androidx.compose.foundation.BorderStroke(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        null
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(
                                                listIconRes(icon, selected = isSelected)
                                            ),
                                            contentDescription = null,
                                            tint = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.cancel,
                onConfirm = {
                    if (canSave) {
                        onSave(fieldValue.text, selectedIcon)
                        onDismiss()
                    }
                },
                confirmEnabled = canSave,
                confirmDescription = strings.save
            )
        }
    )
}

@Composable
fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val systemResolved = resolveLanguage(AppLanguage.SYSTEM, currentSystemLanguageCode())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = strings.languageDialogTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .selectableGroup()
            ) {
                val options = listOf(
                    Triple(
                        AppLanguage.SYSTEM,
                        strings.languageSystem,
                        strings.languageSystemDesc(systemResolved)
                    ),
                    Triple(AppLanguage.EN, ResolvedLanguage.EN.nativeName, null),
                    Triple(AppLanguage.DE, ResolvedLanguage.DE.nativeName, null),
                    Triple(AppLanguage.FR, ResolvedLanguage.FR.nativeName, null),
                    Triple(AppLanguage.IT, ResolvedLanguage.IT.nativeName, null),
                    Triple(AppLanguage.ES, ResolvedLanguage.ES.nativeName, null),
                    Triple(AppLanguage.CS, ResolvedLanguage.CS.nativeName, null),
                    Triple(AppLanguage.PL, ResolvedLanguage.PL.nativeName, null),
                    Triple(AppLanguage.UK, ResolvedLanguage.UK.nativeName, null),
                    Triple(AppLanguage.RU, ResolvedLanguage.RU.nativeName, null)
                )
                options.forEach { (option, title, description) ->
                    val selected = option == currentLanguage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .selectable(
                                selected = selected,
                                onClick = {
                                    onSelect(option)
                                    onDismiss()
                                },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (description != null) {
                                Text(
                                    text = description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.close
            )
        }
    )
}

@Composable
fun ThemePickerDialog(
    currentMode: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = strings.themeTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                Text(
                    text = strings.themeDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                ThemeMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    val iconRes = when (mode) {
                        ThemeMode.SYSTEM -> R.drawable.ic_theme_auto
                        ThemeMode.LIGHT -> R.drawable.ic_theme_light
                        ThemeMode.DARK -> R.drawable.ic_theme_dark
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .selectable(
                                selected = selected,
                                onClick = {
                                    onSelect(mode)
                                    onDismiss()
                                },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.themeLabel(mode),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.themeDesc(mode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.close
            )
        }
    )
}

@Composable
fun ClearTabConfirmDialog(
    categoryLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(text = strings.clearDialogTitle(categoryLabel))
        },
        text = {
            Text(
                text = strings.clearDialogBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.cancel,
                onConfirm = {
                    onConfirm()
                    onDismiss()
                },
                confirmDescription = strings.clear,
                confirmIsDestructive = true
            )
        }
    )
}

@Composable
fun ImportExportDialog(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = strings.importExportTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.importExportDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        onDismiss()
                        onExport()
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.exportAction)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onImport()
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.importAction)
                }
            }
        },
        confirmButton = {
            ExpressiveDialogActionBar(
                onCancel = onDismiss,
                cancelDescription = strings.close
            )
        }
    )
}

@Composable
private fun ExpressiveDialogActionBar(
    onCancel: () -> Unit,
    cancelDescription: String,
    modifier: Modifier = Modifier,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    confirmDescription: String = "",
    confirmIsDestructive: Boolean = false,
    onDelete: (() -> Unit)? = null,
    deleteDescription: String = ""
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onDelete != null) {
            Surface(
                onClick = onDelete,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                    .width(64.dp)
                    .height(48.dp)
                    .semantics { contentDescription = deleteDescription }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Surface(
            onClick = onCancel,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .then(
                    if (onConfirm == null) Modifier.fillMaxWidth() else Modifier.width(84.dp)
                )
                .height(48.dp)
                .semantics { contentDescription = cancelDescription }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (onConfirm != null) {
            val containerColor = when {
                !confirmEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                confirmIsDestructive -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.primary
            }
            val contentColor = when {
                !confirmEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                confirmIsDestructive -> MaterialTheme.colorScheme.onError
                else -> MaterialTheme.colorScheme.onPrimary
            }
            Surface(
                onClick = onConfirm,
                enabled = confirmEnabled,
                shape = CircleShape,
                color = containerColor,
                contentColor = contentColor,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .semantics { contentDescription = confirmDescription }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(
                            if (confirmIsDestructive) R.drawable.ic_delete else R.drawable.ic_check
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogBackHandler(onBack: () -> Unit) {
    val view = LocalView.current
    val dialogBackOwner = remember(view) { view.findViewTreeOnBackPressedDispatcherOwner() }
    if (dialogBackOwner != null) {
        CompositionLocalProvider(LocalOnBackPressedDispatcherOwner provides dialogBackOwner) {
            BackHandler(enabled = true, onBack = onBack)
        }
    } else {
        BackHandler(enabled = true, onBack = onBack)
    }
}

fun listIconRes(icon: ListIcon, selected: Boolean): Int = when (icon) {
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

private fun normalizeForSearch(text: String): String =
    text.trim().lowercase().replace('ё', 'е')

private fun findCheckedSuggestions(
    query: String,
    checkedItems: List<ShoppingItem>,
    preferredCategory: ShoppingCategory
): List<ShoppingItem> {
    val normalizedQuery = normalizeForSearch(query)
    if (normalizedQuery.length < 2) return emptyList()

    return checkedItems
        .mapNotNull { item ->
            val normalizedTitle = normalizeForSearch(item.title)
            val matchRank = when {
                normalizedTitle.startsWith(normalizedQuery) -> 0
                normalizedTitle.contains(normalizedQuery) -> 1
                else -> return@mapNotNull null
            }
            val categoryRank = if (item.category == preferredCategory) 0 else 1
            Triple(categoryRank, matchRank, item)
        }
        .sortedWith(
            compareBy<Triple<Int, Int, ShoppingItem>> { it.first }
                .thenBy { it.second }
                .thenByDescending { it.third.checkedAt ?: it.third.createdAt }
        )
        .take(3)
        .map { it.third }
}
