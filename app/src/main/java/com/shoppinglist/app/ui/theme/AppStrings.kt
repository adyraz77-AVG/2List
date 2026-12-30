package com.shoppinglist.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.shoppinglist.app.data.AppLanguage
import com.shoppinglist.app.data.ItemPriority
import com.shoppinglist.app.data.ListIcon
import com.shoppinglist.app.data.ShoppingCategory
import com.shoppinglist.app.data.ThemeMode

enum class ResolvedLanguage(val code: String, val nativeName: String) {
    EN("en", "English"),
    RU("ru", "Русский"),
    UK("uk", "Українська")
}

/**
 * Resolves the active app language.
 * When set to SYSTEM, uses Russian for "ru", Ukrainian for "uk",
 * and English for all other system languages.
 */
fun resolveLanguage(selected: AppLanguage, systemLanguageCode: String): ResolvedLanguage {
    return when (selected) {
        AppLanguage.EN -> ResolvedLanguage.EN
        AppLanguage.RU -> ResolvedLanguage.RU
        AppLanguage.UK -> ResolvedLanguage.UK
        AppLanguage.SYSTEM -> when (systemLanguageCode.lowercase()) {
            "ru" -> ResolvedLanguage.RU
            "uk" -> ResolvedLanguage.UK
            else -> ResolvedLanguage.EN
        }
    }
}

data class AppStrings(
    val language: ResolvedLanguage,
    val defaultGroceries: String,
    val defaultMisc: String,
    val renameListAction: String,
    val renameListTitle: String,
    val renameListDesc: (String) -> String,
    val defaultNameButton: (String) -> String,
    val listIconLabel: String,
    val iconGroceries: String,
    val iconMisc: String,
    val iconNotes: String,
    val iconMedia: String,
    val iconTravel: String,
    val iconFinance: String,
    val iconHealth: String,
    val iconHomeProjects: String,
    val iconGifts: String,
    val themeTitle: String,
    val themeDescription: String,
    val themeSystem: String,
    val themeSystemDesc: String,
    val themeLight: String,
    val themeLightDesc: String,
    val themeDark: String,
    val themeDarkDesc: String,
    val languageMenuLabel: String,
    val languageDialogTitle: String,
    val languageSystem: String,
    val languageSystemDesc: (ResolvedLanguage) -> String,
    val shareListDesc: String,
    val addReminderDesc: String,
    val importExportMenu: String,
    val importExportTitle: String,
    val importExportDesc: String,
    val exportAction: String,
    val importAction: String,
    val exportSuccess: String,
    val exportError: String,
    val importSuccess: String,
    val importError: String,
    val moreOptions: String,
    val clearCheckedMenu: String,
    val clearAllMenu: String,
    val addItemDesc: String,
    val newItemTitle: String,
    val editItemTitle: String,
    val checkedStatusLabel: String,
    val restoreSuggestionHeader: String,
    val restoreSuggestionAction: String,
    val nameLabel: String,
    val groceriesPlaceholder: String,
    val miscPlaceholder: String,
    val noteLabel: String,
    val notePlaceholder: String,
    val save: String,
    val add: String,
    val cancel: String,
    val delete: String,
    val close: String,
    val undo: String,
    val clear: String,
    val clearDialogTitle: (String) -> String,
    val clearDialogBody: String,
    val deletedMessage: (String) -> String,
    val checkedSection: (Int) -> String,
    val hideCheckedLabel: String,
    val showCheckedLabel: String,
    val expandCheckedDesc: String,
    val collapseCheckedDesc: String,
    val checkItemDesc: (String) -> String,
    val uncheckItemDesc: (String) -> String,
    val priorityDesc: (ItemPriority) -> String,
    val allDoneTitle: String,
    val allDoneSubtitle: String,
    val emptyTitle: (String) -> String,
    val emptySubtitle: String,
    val subtitleActiveOnly: (Int) -> String,
    val subtitleCheckedOnly: (Int) -> String,
    val subtitleBoth: (Int, Int) -> String
) {
    fun defaultTitleFor(category: ShoppingCategory): String = when (category) {
        ShoppingCategory.GROCERIES -> defaultGroceries
        ShoppingCategory.MISC -> defaultMisc
    }

    fun iconLabel(icon: ListIcon): String = when (icon) {
        ListIcon.GROCERIES -> iconGroceries
        ListIcon.MISC -> iconMisc
        ListIcon.NOTES -> iconNotes
        ListIcon.MEDIA -> iconMedia
        ListIcon.TRAVEL -> iconTravel
        ListIcon.FINANCE -> iconFinance
        ListIcon.HEALTH -> iconHealth
        ListIcon.HOME_PROJECTS -> iconHomeProjects
        ListIcon.GIFTS -> iconGifts
    }

    fun themeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> themeSystem
        ThemeMode.LIGHT -> themeLight
        ThemeMode.DARK -> themeDark
    }

    fun themeDesc(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> themeSystemDesc
        ThemeMode.LIGHT -> themeLightDesc
        ThemeMode.DARK -> themeDarkDesc
    }
}

private val EnglishStrings = AppStrings(
    language = ResolvedLanguage.EN,
    defaultGroceries = "Groceries",
    defaultMisc = "Other",
    renameListAction = "Rename list",
    renameListTitle = "List name",
    renameListDesc = { "Rename list \"$it\"" },
    defaultNameButton = { "Default: $it" },
    listIconLabel = "List icon",
    iconGroceries = "Groceries",
    iconMisc = "Other",
    iconNotes = "Notes / Ideas",
    iconMedia = "Watch / Read",
    iconTravel = "Trips / Places",
    iconFinance = "Finance / Bills",
    iconHealth = "Health / Habits",
    iconHomeProjects = "Projects / Home",
    iconGifts = "Gifts / Wishes",
    themeTitle = "Appearance",
    themeDescription = "Accent colors follow your device's Monet (Material You) palette automatically.",
    themeSystem = "System",
    themeSystemDesc = "Follow device setting",
    themeLight = "Light",
    themeLightDesc = "Always use light theme",
    themeDark = "Dark",
    themeDarkDesc = "Always use dark theme",
    languageMenuLabel = "Language",
    languageDialogTitle = "Language",
    languageSystem = "System",
    languageSystemDesc = { "Currently: ${it.nativeName}" },
    shareListDesc = "Share list",
    addReminderDesc = "Add calendar reminder",
    importExportMenu = "Import / Export",
    importExportTitle = "Import & Export",
    importExportDesc = "Save both lists with all items, notes, priorities, and names to a JSON file, or restore them from a backup.",
    exportAction = "Export to file",
    importAction = "Import from file",
    exportSuccess = "Backup saved",
    exportError = "Could not save backup",
    importSuccess = "Lists restored",
    importError = "Could not read backup file",
    moreOptions = "More",
    clearCheckedMenu = "Clear checked",
    clearAllMenu = "Clear entire list",
    addItemDesc = "Add item",
    newItemTitle = "New item",
    editItemTitle = "Edit item",
    checkedStatusLabel = "Checked",
    restoreSuggestionHeader = "Already in checked — tap to restore:",
    restoreSuggestionAction = "Restore",
    nameLabel = "Name",
    groceriesPlaceholder = "e.g. Milk",
    miscPlaceholder = "e.g. AA batteries",
    noteLabel = "Quantity or note",
    notePlaceholder = "Optional, e.g. 2 pcs",
    save = "Save",
    add = "Add",
    cancel = "Cancel",
    delete = "Delete",
    close = "Close",
    undo = "Undo",
    clear = "Clear",
    clearDialogTitle = { "Clear \"$it\"?" },
    clearDialogBody = "All items in this list will be permanently deleted from this device.",
    deletedMessage = { "\"$it\" deleted" },
    checkedSection = { "$it checked" },
    hideCheckedLabel = "Hide",
    showCheckedLabel = "Show",
    expandCheckedDesc = "Expand checked items",
    collapseCheckedDesc = "Collapse checked items",
    checkItemDesc = { "Mark \"$it\" as checked" },
    uncheckItemDesc = { "Unmark \"$it\"" },
    priorityDesc = {
        when (it) {
            ItemPriority.HIGH -> "High priority"
            ItemPriority.MEDIUM -> "Medium priority"
            ItemPriority.LOW -> "Low priority"
        }
    },
    allDoneTitle = "All done",
    allDoneSubtitle = "Checked items have been moved to the bottom",
    emptyTitle = { "\"$it\" is empty" },
    emptySubtitle = "Tap \"+\" to add your first item.\nEverything is stored only on this device.",
    subtitleActiveOnly = { "$it to buy" },
    subtitleCheckedOnly = { "Checked: $it" },
    subtitleBoth = { active, checked -> "$active to buy · $checked checked" }
)

private val RussianStrings = AppStrings(
    language = ResolvedLanguage.RU,
    defaultGroceries = "Продукты",
    defaultMisc = "Разное",
    renameListAction = "Переименовать список",
    renameListTitle = "Название списка",
    renameListDesc = { "Переименовать список «$it»" },
    defaultNameButton = { "По умолчанию: $it" },
    listIconLabel = "Иконка списка",
    iconGroceries = "Продукты",
    iconMisc = "Разное",
    iconNotes = "Заметки / Идеи",
    iconMedia = "Посмотреть / Почитать",
    iconTravel = "Поездки / Места",
    iconFinance = "Финансы / Счета",
    iconHealth = "Здоровье / Привычки",
    iconHomeProjects = "Проекты / Дом",
    iconGifts = "Подарки / Желания",
    themeTitle = "Оформление",
    themeDescription = "Цветовой акцент подбирается автоматически из палитры Monet (Material You).",
    themeSystem = "Системная",
    themeSystemDesc = "Как на устройстве",
    themeLight = "Светлая",
    themeLightDesc = "Всегда светлое оформление",
    themeDark = "Тёмная",
    themeDarkDesc = "Всегда тёмное оформление",
    languageMenuLabel = "Язык",
    languageDialogTitle = "Язык приложения",
    languageSystem = "Системный",
    languageSystemDesc = { "Сейчас: ${it.nativeName}" },
    shareListDesc = "Поделиться списком",
    addReminderDesc = "Напоминание в календарь",
    importExportMenu = "Импорт / Экспорт",
    importExportTitle = "Импорт и экспорт",
    importExportDesc = "Сохраните оба списка со всеми записями, заметками, приоритетами и названиями в JSON-файл или восстановите их после переустановки.",
    exportAction = "Экспорт в файл",
    importAction = "Импорт из файла",
    exportSuccess = "Резервная копия сохранена",
    exportError = "Не удалось сохранить файл",
    importSuccess = "Списки восстановлены",
    importError = "Не удалось загрузить резервную копию",
    moreOptions = "Ещё",
    clearCheckedMenu = "Удалить отмеченные",
    clearAllMenu = "Очистить весь раздел",
    addItemDesc = "Добавить покупку",
    newItemTitle = "Новая покупка",
    editItemTitle = "Редактировать запись",
    checkedStatusLabel = "Куплено",
    restoreSuggestionHeader = "Есть в купленных — нажмите, чтобы вернуть:",
    restoreSuggestionAction = "Вернуть",
    nameLabel = "Название",
    groceriesPlaceholder = "Например, молоко",
    miscPlaceholder = "Например, батарейки АА",
    noteLabel = "Количество или заметка",
    notePlaceholder = "Необязательно, например 2 шт.",
    save = "Сохранить",
    add = "Добавить",
    cancel = "Отмена",
    delete = "Удалить",
    close = "Закрыть",
    undo = "Отменить",
    clear = "Очистить",
    clearDialogTitle = { "Очистить «$it»?" },
    clearDialogBody = "Все записи в этом разделе будут удалены с устройства без возможности восстановления.",
    deletedMessage = { "«$it» удалено" },
    checkedSection = { "$it куплено" },
    hideCheckedLabel = "Скрыть",
    showCheckedLabel = "Показать",
    expandCheckedDesc = "Развернуть отмеченные",
    collapseCheckedDesc = "Свернуть отмеченные",
    checkItemDesc = { "Отметить «$it»" },
    uncheckItemDesc = { "Снять отметку с «$it»" },
    priorityDesc = {
        when (it) {
            ItemPriority.HIGH -> "Высокий приоритет"
            ItemPriority.MEDIUM -> "Средний приоритет"
            ItemPriority.LOW -> "Низкий приоритет"
        }
    },
    allDoneTitle = "Всё куплено",
    allDoneSubtitle = "Отмеченные позиции перенесены вниз списка",
    emptyTitle = { "Список «$it» пуст" },
    emptySubtitle = "Нажмите «+», чтобы добавить первую запись.\nВсё хранится только на этом устройстве.",
    subtitleActiveOnly = { "$it к покупке" },
    subtitleCheckedOnly = { "Куплено: $it" },
    subtitleBoth = { active, checked -> "$active к покупке · $checked куплено" }
)

private val UkrainianStrings = AppStrings(
    language = ResolvedLanguage.UK,
    defaultGroceries = "Продукти",
    defaultMisc = "Різне",
    renameListAction = "Перейменувати список",
    renameListTitle = "Назва списку",
    renameListDesc = { "Перейменувати список «$it»" },
    defaultNameButton = { "За замовчуванням: $it" },
    listIconLabel = "Іконка списку",
    iconGroceries = "Продукти",
    iconMisc = "Різне",
    iconNotes = "Нотатки / Ідеї",
    iconMedia = "Подивитися / Почитати",
    iconTravel = "Поїздки / Місця",
    iconFinance = "Фінанси / Рахунки",
    iconHealth = "Здоров'я / Звички",
    iconHomeProjects = "Проєкти / Дім",
    iconGifts = "Подарунки / Бажання",
    themeTitle = "Оформлення",
    themeDescription = "Кольоровий акцент підбирається автоматично з палітри Monet (Material You).",
    themeSystem = "Системна",
    themeSystemDesc = "Як на пристрої",
    themeLight = "Світла",
    themeLightDesc = "Завжди світле оформлення",
    themeDark = "Темна",
    themeDarkDesc = "Завжди темне оформлення",
    languageMenuLabel = "Мова",
    languageDialogTitle = "Мова застосунку",
    languageSystem = "Системна",
    languageSystemDesc = { "Зараз: ${it.nativeName}" },
    shareListDesc = "Поділитися списком",
    addReminderDesc = "Нагадування в календар",
    importExportMenu = "Імпорт / Експорт",
    importExportTitle = "Імпорт та експорт",
    importExportDesc = "Збережіть обидва списки з усіма записами, нотатками, пріоритетами та назвами у JSON-файл або відновіть їх після перевстановлення.",
    exportAction = "Експорт у файл",
    importAction = "Імпорт із файлу",
    exportSuccess = "Резервну копію збережено",
    exportError = "Не вдалося зберегти файл",
    importSuccess = "Списки відновлено",
    importError = "Не вдалося завантажити резервну копію",
    moreOptions = "Ще",
    clearCheckedMenu = "Видалити відмічені",
    clearAllMenu = "Очистити весь розділ",
    addItemDesc = "Додати покупку",
    newItemTitle = "Нова покупка",
    editItemTitle = "Редагувати запис",
    checkedStatusLabel = "Куплено",
    restoreSuggestionHeader = "Є у куплених — натисніть, щоб повернути:",
    restoreSuggestionAction = "Повернути",
    nameLabel = "Назва",
    groceriesPlaceholder = "Наприклад, молоко",
    miscPlaceholder = "Наприклад, батарейки АА",
    noteLabel = "Кількість або нотатка",
    notePlaceholder = "Необов'язково, наприклад 2 шт.",
    save = "Зберегти",
    add = "Додати",
    cancel = "Скасувати",
    delete = "Видалити",
    close = "Закрити",
    undo = "Скасувати",
    clear = "Очистити",
    clearDialogTitle = { "Очистити «$it»?" },
    clearDialogBody = "Усі записи в цьому розділі буде видалено з пристрою без можливості відновлення.",
    deletedMessage = { "«$it» видалено" },
    checkedSection = { "$it куплено" },
    hideCheckedLabel = "Сховати",
    showCheckedLabel = "Показати",
    expandCheckedDesc = "Розгорнути відмічені",
    collapseCheckedDesc = "Згорнути відмічені",
    checkItemDesc = { "Відмітити «$it»" },
    uncheckItemDesc = { "Зняти відмітку з «$it»" },
    priorityDesc = {
        when (it) {
            ItemPriority.HIGH -> "Високий пріоритет"
            ItemPriority.MEDIUM -> "Середній пріоритет"
            ItemPriority.LOW -> "Низький пріоритет"
        }
    },
    allDoneTitle = "Усе куплено",
    allDoneSubtitle = "Відмічені позиції перенесено вниз списку",
    emptyTitle = { "Список «$it» порожній" },
    emptySubtitle = "Натисніть «+», щоб додати перший запис.\nУсе зберігається лише на цьому пристрої.",
    subtitleActiveOnly = { "$it до покупки" },
    subtitleCheckedOnly = { "Куплено: $it" },
    subtitleBoth = { active, checked -> "$active до покупки · $checked куплено" }
)

fun stringsFor(language: ResolvedLanguage): AppStrings = when (language) {
    ResolvedLanguage.EN -> EnglishStrings
    ResolvedLanguage.RU -> RussianStrings
    ResolvedLanguage.UK -> UkrainianStrings
}

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
