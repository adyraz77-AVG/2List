package com.shoppinglist.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shoppinglist.app.data.AppLanguage
import com.shoppinglist.app.data.ItemPriority
import com.shoppinglist.app.data.ListIcon
import com.shoppinglist.app.data.LocalStorageRepository
import com.shoppinglist.app.data.PersistedState
import com.shoppinglist.app.data.ShoppingCategory
import com.shoppinglist.app.data.ShoppingItem
import com.shoppinglist.app.data.ThemeMode
import com.shoppinglist.app.ui.theme.AppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

data class ShoppingUiState(
    val selectedTab: ShoppingCategory = ShoppingCategory.GROCERIES,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val customGroceriesTitle: String = "",
    val customMiscTitle: String = "",
    val groceriesIcon: ListIcon = ListIcon.GROCERIES,
    val miscIcon: ListIcon = ListIcon.MISC,
    val activeItems: List<ShoppingItem> = emptyList(),
    val checkedItems: List<ShoppingItem> = emptyList(),
    val allCheckedItems: List<ShoppingItem> = emptyList(),
    val groceriesRemainingCount: Int = 0,
    val miscRemainingCount: Int = 0,
    val showCheckedSection: Boolean = true
) {
    fun titleFor(category: ShoppingCategory, strings: AppStrings): String = when (category) {
        ShoppingCategory.GROCERIES -> customGroceriesTitle.ifBlank { strings.defaultGroceries }
        ShoppingCategory.MISC -> customMiscTitle.ifBlank { strings.defaultMisc }
    }

    fun iconFor(category: ShoppingCategory): ListIcon = when (category) {
        ShoppingCategory.GROCERIES -> groceriesIcon
        ShoppingCategory.MISC -> miscIcon
    }
}

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalStorageRepository.getInstance(application)
    private val _showCheckedSection = MutableStateFlow(true)
    private val _lastDeleted = MutableStateFlow<ShoppingItem?>(null)
    private val backupJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    val uiState: StateFlow<ShoppingUiState> = combine(
        repository.state,
        _showCheckedSection
    ) { persisted: PersistedState, showChecked: Boolean ->
        val tab = persisted.lastTab
        val tabItems = persisted.items.filter { it.category == tab }

        // Unchecked items stay on top, sorted by priority (red -> yellow -> green), then newest first.
        val active = tabItems
            .filter { !it.isChecked }
            .sortedWith(
                compareBy<ShoppingItem> { it.priority.sortOrder }
                    .thenByDescending { it.createdAt }
            )

        // Checked items drop to the bottom, also sorted by priority, then check time.
        val checked = tabItems
            .filter { it.isChecked }
            .sortedWith(
                compareBy<ShoppingItem> { it.priority.sortOrder }
                    .thenBy { it.checkedAt ?: it.createdAt }
            )

        ShoppingUiState(
            selectedTab = tab,
            themeMode = persisted.themeMode,
            language = persisted.language,
            customGroceriesTitle = persisted.groceriesTitle,
            customMiscTitle = persisted.miscTitle,
            groceriesIcon = persisted.groceriesIcon,
            miscIcon = persisted.miscIcon,
            activeItems = active,
            checkedItems = checked,
            allCheckedItems = persisted.items.filter { it.isChecked },
            groceriesRemainingCount = persisted.items.count {
                it.category == ShoppingCategory.GROCERIES && !it.isChecked
            },
            miscRemainingCount = persisted.items.count {
                it.category == ShoppingCategory.MISC && !it.isChecked
            },
            showCheckedSection = showChecked
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShoppingUiState()
    )

    fun selectTab(category: ShoppingCategory) {
        viewModelScope.launch {
            repository.update { it.copy(lastTab = category) }
        }
    }

    fun renameList(
        category: ShoppingCategory,
        newTitle: String,
        defaultTitle: String,
        icon: ListIcon
    ) {
        val trimmed = newTitle.trim().take(14)
        // Persist empty string when matching the localized default so language switches keep translating it.
        val valueToStore = if (trimmed.isEmpty() || trimmed == defaultTitle.take(14)) "" else trimmed
        viewModelScope.launch {
            repository.update { state ->
                when (category) {
                    ShoppingCategory.GROCERIES -> state.copy(
                        groceriesTitle = valueToStore,
                        groceriesIcon = icon
                    )
                    ShoppingCategory.MISC -> state.copy(
                        miscTitle = valueToStore,
                        miscIcon = icon
                    )
                }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.update { it.copy(themeMode = mode) }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.update { it.copy(language = language) }
        }
    }

    fun toggleCheckedSectionExpanded() {
        _showCheckedSection.value = !_showCheckedSection.value
    }

    fun addItem(
        title: String,
        note: String,
        category: ShoppingCategory,
        priority: ItemPriority
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newItem = ShoppingItem(
            title = cleanTitle,
            note = note.trim(),
            category = category,
            priority = priority,
            isChecked = false,
            createdAt = System.currentTimeMillis(),
            checkedAt = null
        )
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    items = listOf(newItem) + state.items,
                    lastTab = category
                )
            }
        }
    }

    fun updateItem(
        id: String,
        title: String,
        note: String,
        category: ShoppingCategory,
        priority: ItemPriority,
        isChecked: Boolean
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        if (isChecked) {
            _showCheckedSection.value = true
        }
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    items = state.items.map { item ->
                        if (item.id == id) {
                            val nextCheckedAt = when {
                                !isChecked -> null
                                item.isChecked -> item.checkedAt ?: now
                                else -> now
                            }
                            item.copy(
                                title = cleanTitle,
                                note = note.trim(),
                                category = category,
                                priority = priority,
                                isChecked = isChecked,
                                checkedAt = nextCheckedAt
                            )
                        } else item
                    }
                )
            }
        }
    }

    fun toggleItemChecked(id: String) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    items = state.items.map { item ->
                        if (item.id == id) {
                            val nextChecked = !item.isChecked
                            if (nextChecked) {
                                _showCheckedSection.value = true
                            }
                            item.copy(
                                isChecked = nextChecked,
                                checkedAt = if (nextChecked) now else null
                            )
                        } else item
                    }
                )
            }
        }
    }

    fun restoreCheckedItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    lastTab = item.category,
                    items = state.items.map { existing ->
                        if (existing.id == item.id) {
                            existing.copy(isChecked = false, checkedAt = null)
                        } else existing
                    }
                )
            }
        }
    }

    fun deleteItem(item: ShoppingItem) {
        _lastDeleted.value = item
        viewModelScope.launch {
            repository.update { state ->
                state.copy(items = state.items.filterNot { it.id == item.id })
            }
        }
    }

    fun undoDelete() {
        val item = _lastDeleted.value ?: return
        _lastDeleted.value = null
        viewModelScope.launch {
            repository.update { state ->
                if (state.items.any { it.id == item.id }) state
                else state.copy(items = state.items + item)
            }
        }
    }

    fun clearCheckedInCurrentTab() {
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    items = state.items.filterNot {
                        it.category == state.lastTab && it.isChecked
                    }
                )
            }
        }
    }

    fun clearAllInCurrentTab() {
        viewModelScope.launch {
            repository.update { state ->
                state.copy(
                    items = state.items.filterNot { it.category == state.lastTab }
                )
            }
        }
    }

    fun exportBackupJson(): String {
        return backupJson.encodeToString(repository.state.value)
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        if (rawJson.isBlank()) return false
        val imported = try {
            val element = backupJson.parseToJsonElement(rawJson)
            if (!element.jsonObject.containsKey("items")) return false
            backupJson.decodeFromString<PersistedState>(rawJson)
        } catch (_: Exception) {
            return false
        }
        repository.update { imported }
        return true
    }
}
