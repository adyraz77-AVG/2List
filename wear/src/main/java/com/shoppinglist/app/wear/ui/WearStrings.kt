package com.shoppinglist.app.wear.ui

import com.shoppinglist.app.wear.data.AppLanguage
import com.shoppinglist.app.wear.data.ItemPriority
import com.shoppinglist.app.wear.data.ShoppingCategory
import java.util.Locale

data class WearStrings(
    val defaultList1: String,
    val defaultList2: String,
    val emptyList: String,
    val noNote: String,
    val priorityLabel: String,
    val highPriority: String,
    val mediumPriority: String,
    val lowPriority: String,
    val back: String
) {
    fun defaultTitleFor(category: ShoppingCategory): String = when (category) {
        ShoppingCategory.GROCERIES -> defaultList1
        ShoppingCategory.MISC -> defaultList2
    }

    fun priorityName(priority: ItemPriority): String = when (priority) {
        ItemPriority.HIGH -> highPriority
        ItemPriority.MEDIUM -> mediumPriority
        ItemPriority.LOW -> lowPriority
    }
}

fun resolveWearStrings(selected: AppLanguage): WearStrings {
    val code = when (selected) {
        AppLanguage.SYSTEM -> Locale.getDefault().language.lowercase()
        AppLanguage.EN -> "en"
        AppLanguage.DE -> "de"
        AppLanguage.FR -> "fr"
        AppLanguage.IT -> "it"
        AppLanguage.ES -> "es"
        AppLanguage.CS -> "cs"
        AppLanguage.PL -> "pl"
        AppLanguage.RU -> "ru"
        AppLanguage.UK -> "uk"
    }
    return when (code) {
        "ru" -> WearStrings("Лист 1", "Лист 2", "Список пуст", "Без примечания", "Приоритет", "Высокий", "Средний", "Низкий", "Назад")
        "uk" -> WearStrings("Список 1", "Список 2", "Список порожній", "Без примітки", "Пріоритет", "Високий", "Середній", "Низький", "Назад")
        "de" -> WearStrings("Liste 1", "Liste 2", "Liste ist leer", "Keine Notiz", "Priorität", "Hoch", "Mittel", "Niedrig", "Zurück")
        "fr" -> WearStrings("Liste 1", "Liste 2", "Liste vide", "Aucune note", "Priorité", "Haute", "Moyenne", "Basse", "Retour")
        "it" -> WearStrings("Lista 1", "Lista 2", "Lista vuota", "Nessuna nota", "Priorità", "Alta", "Media", "Bassa", "Indietro")
        "es" -> WearStrings("Lista 1", "Lista 2", "Lista vacía", "Sin nota", "Prioridad", "Alta", "Media", "Baja", "Atrás")
        "cs" -> WearStrings("Seznam 1", "Seznam 2", "Prázdný seznam", "Bez poznámky", "Priorita", "Vysoká", "Střední", "Nízká", "Zpět")
        "pl" -> WearStrings("Lista 1", "Lista 2", "Pusta lista", "Brak notatki", "Priorytet", "Wysoki", "Średni", "Niski", "Wstecz")
        else -> WearStrings("List 1", "List 2", "List is empty", "No note", "Priority", "High", "Medium", "Low", "Back")
    }
}
