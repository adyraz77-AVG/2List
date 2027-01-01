package com.shoppinglist.app.wear.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shoppinglist.app.wear.data.AppLanguage
import com.shoppinglist.app.wear.data.ItemPriority
import com.shoppinglist.app.wear.data.ListIcon
import com.shoppinglist.app.wear.data.PersistedState
import com.shoppinglist.app.wear.data.ShoppingCategory
import com.shoppinglist.app.wear.data.ShoppingItem
import com.shoppinglist.app.wear.data.WearRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WearUiState(
    val selectedTab: ShoppingCategory = ShoppingCategory.GROCERIES,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val listTitle: String = "",
    val listIcon: ListIcon = ListIcon.GROCERIES,
    val items: List<ShoppingItem> = emptyList(),
    val allItems: List<ShoppingItem> = emptyList()
)

class WearViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WearRepository.getInstance(application)

    val uiState: StateFlow<WearUiState> = repository.state
        .map { persisted: PersistedState ->
            val tab = persisted.lastTab
            val strings = resolveWearStrings(persisted.language)
            val title = when (tab) {
                ShoppingCategory.GROCERIES -> persisted.groceriesTitle.ifBlank { strings.defaultList1 }
                ShoppingCategory.MISC -> persisted.miscTitle.ifBlank { strings.defaultList2 }
            }
            val icon = when (tab) {
                ShoppingCategory.GROCERIES -> persisted.groceriesIcon
                ShoppingCategory.MISC -> persisted.miscIcon
            }
            val tabItems = persisted.items.filter { it.category == tab }
            val active = tabItems
                .filter { !it.isChecked }
                .sortedWith(
                    compareBy<ShoppingItem> { it.priority.sortOrder }
                        .thenByDescending { it.createdAt }
                )
            val checked = tabItems
                .filter { it.isChecked }
                .sortedWith(
                    compareBy<ShoppingItem> { it.priority.sortOrder }
                        .thenByDescending { it.checkedAt ?: it.createdAt }
                )

            WearUiState(
                selectedTab = tab,
                language = persisted.language,
                listTitle = title,
                listIcon = icon,
                items = active + checked,
                allItems = persisted.items
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WearUiState()
        )

    init {
        requestSync()
    }

    fun requestSync() {
        viewModelScope.launch {
            repository.pullOrRequestSync()
        }
    }

    fun switchTab() {
        viewModelScope.launch {
            repository.update { current ->
                val next = if (current.lastTab == ShoppingCategory.GROCERIES) {
                    ShoppingCategory.MISC
                } else {
                    ShoppingCategory.GROCERIES
                }
                current.copy(lastTab = next)
            }
        }
    }

    fun toggleChecked(itemId: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.update { current ->
                current.copy(
                    items = current.items.map { item ->
                        if (item.id == itemId) {
                            val newChecked = !item.isChecked
                            item.copy(
                                isChecked = newChecked,
                                checkedAt = if (newChecked) now else null
                            )
                        } else {
                            item
                        }
                    }
                )
            }
        }
    }

    fun updatePriority(itemId: String, priority: ItemPriority) {
        viewModelScope.launch {
            repository.update { current ->
                current.copy(
                    items = current.items.map { item ->
                        if (item.id == itemId) item.copy(priority = priority) else item
                    }
                )
            }
        }
    }
}
