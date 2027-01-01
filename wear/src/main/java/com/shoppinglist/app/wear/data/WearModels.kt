package com.shoppinglist.app.wear.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ShoppingCategory {
    GROCERIES,
    MISC
}

@Serializable
enum class ListIcon {
    GROCERIES,
    MISC,
    NOTES,
    MEDIA,
    TRAVEL,
    FINANCE,
    HEALTH,
    HOME_PROJECTS,
    GIFTS
}

@Serializable
enum class ItemPriority(val sortOrder: Int) {
    HIGH(0),
    MEDIUM(1),
    LOW(2)
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
enum class AppLanguage {
    SYSTEM,
    EN,
    DE,
    FR,
    IT,
    ES,
    CS,
    PL,
    RU,
    UK
}

@Serializable
data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val category: ShoppingCategory = ShoppingCategory.GROCERIES,
    val priority: ItemPriority = ItemPriority.LOW,
    val isChecked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val checkedAt: Long? = null
)

@Serializable
data class PersistedState(
    val items: List<ShoppingItem> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val lastTab: ShoppingCategory = ShoppingCategory.GROCERIES,
    val groceriesTitle: String = "",
    val miscTitle: String = "",
    val groceriesIcon: ListIcon = ListIcon.GROCERIES,
    val miscIcon: ListIcon = ListIcon.MISC
)
