package com.example.data.matching

import com.example.data.model.CuisineCatalogMeta

data class PantryQuickAddItem(
    val key: String,
    val label: String,
    val category: String,
    val isCustom: Boolean
)

/**
 * Pure Kotlin rules for remembering user-added custom pantry ingredients so they
 * remain available as quick-add tiles under "Yours" even after removal from the pantry.
 */
object PantryQuickAdd {
    const val YOURS_CATEGORY_ID = "yours"

    val builtInNormalizedNames: Set<String> = CuisineCatalogMeta.pantrySuggestions
        .map { RecipeMatcher.normalizeIngredient(it.label) }
        .filter { it.isNotEmpty() }
        .toSet()

    fun formatDisplayName(raw: String): String {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        return cleaned.replaceFirstChar { it.uppercase() }
    }

    fun isCustomIngredient(raw: String): Boolean {
        val normalized = RecipeMatcher.normalizeIngredient(raw)
        return normalized.isNotEmpty() && normalized !in builtInNormalizedNames
    }

    /**
     * Records any custom ingredients into the saved set, deduplicating by normalized name
     * and ignoring empty entries or built-in quick-add suggestions.
     */
    fun recordAddedCustomIngredients(
        existingSaved: Set<String>,
        addedItems: Collection<String>
    ): Set<String> {
        val byNormalized = linkedMapOf<String, String>()
        existingSaved.forEach { raw ->
            val norm = RecipeMatcher.normalizeIngredient(raw)
            val display = formatDisplayName(raw)
            if (norm.isNotEmpty() && norm !in builtInNormalizedNames && norm !in byNormalized) {
                byNormalized[norm] = display
            }
        }
        addedItems.forEach { raw ->
            val norm = RecipeMatcher.normalizeIngredient(raw)
            val display = formatDisplayName(raw)
            if (norm.isNotEmpty() && norm !in builtInNormalizedNames && norm !in byNormalized) {
                byNormalized[norm] = display
            }
        }
        return byNormalized.values.toSet()
    }

    /**
     * Merges persisted custom quick-add items with any custom items already in the active pantry
     * (so existing installs keep previously added custom items under "Yours" immediately).
     */
    fun mergeCustomIngredients(
        existingSaved: Set<String>,
        currentPantry: List<String>
    ): List<String> {
        return recordAddedCustomIngredients(
            existingSaved = existingSaved,
            addedItems = currentPantry
        ).sortedBy { it.lowercase() }
    }

    fun buildQuickAddItems(
        customItems: List<String>,
        activeCategory: String
    ): List<PantryQuickAddItem> {
        val builtInItems = CuisineCatalogMeta.pantrySuggestions.map { sug ->
            PantryQuickAddItem(
                key = "builtin_${sug.id}",
                label = sug.label,
                category = sug.category,
                isCustom = false
            )
        }
        val customQuickItems = customItems.map { label ->
            PantryQuickAddItem(
                key = "custom_${RecipeMatcher.normalizeIngredient(label)}",
                label = label,
                category = YOURS_CATEGORY_ID,
                isCustom = true
            )
        }
        return when (activeCategory) {
            "all" -> builtInItems + customQuickItems
            YOURS_CATEGORY_ID -> customQuickItems
            else -> builtInItems.filter { it.category == activeCategory }
        }
    }
}
