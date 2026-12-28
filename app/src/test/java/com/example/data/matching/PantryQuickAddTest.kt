package com.example.data.matching

import com.example.data.model.CuisineCatalogMeta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PantryQuickAddTest {

    @Test
    fun pantryCategories_includeYours() {
        assertTrue(CuisineCatalogMeta.pantryCategories.contains("yours" to "Yours"))
    }

    @Test
    fun recordAddedCustomIngredients_ignoresBuiltInsAndDeduplicatesByNormalizedName() {
        val updated = PantryQuickAdd.recordAddedCustomIngredients(
            existingSaved = setOf("Plantain"),
            addedItems = listOf("tomatoes", "CHICKEN", "plantains", "  sukuma wiki ", "", "   ")
        )
        assertEquals(setOf("Plantain", "Sukuma wiki"), updated)
        assertFalse(PantryQuickAdd.isCustomIngredient("Tomatoes"))
        assertFalse(PantryQuickAdd.isCustomIngredient("eggs"))
        assertTrue(PantryQuickAdd.isCustomIngredient("Sukuma wiki"))
    }

    @Test
    fun mergeCustomIngredients_retainsSavedItemsAfterRemovalAndIncludesPreExistingPantryItems() {
        // Simulates pre-existing custom pantry item "Omena" and previously saved "Plantain" removed from pantry.
        val merged = PantryQuickAdd.mergeCustomIngredients(
            existingSaved = setOf("Plantain", "Coriander"),
            currentPantry = listOf("Tomato", "Omena", "plantains")
        )
        assertEquals(listOf("Coriander", "Omena", "Plantain"), merged)

        // After removing everything from active pantry, saved custom items remain in "Yours".
        val savedAfterClear = PantryQuickAdd.recordAddedCustomIngredients(
            existingSaved = setOf("Plantain", "Coriander"),
            addedItems = listOf("Tomato", "Omena")
        )
        val afterClear = PantryQuickAdd.mergeCustomIngredients(
            existingSaved = savedAfterClear,
            currentPantry = emptyList()
        )
        assertEquals(listOf("Coriander", "Omena", "Plantain"), afterClear)
    }

    @Test
    fun buildQuickAddItems_filtersByCategoryAndPlacesCustomItemsInYoursAndAll() {
        val custom = listOf("Omena", "Plantain")

        val yoursItems = PantryQuickAdd.buildQuickAddItems(custom, PantryQuickAdd.YOURS_CATEGORY_ID)
        assertEquals(listOf("Omena", "Plantain"), yoursItems.map { it.label })
        assertTrue(yoursItems.all { it.isCustom && it.category == PantryQuickAdd.YOURS_CATEGORY_ID })

        val allItems = PantryQuickAdd.buildQuickAddItems(custom, "all")
        assertEquals(CuisineCatalogMeta.pantrySuggestions.size + custom.size, allItems.size)
        assertTrue(allItems.any { it.label == "Omena" && it.isCustom })
        assertTrue(allItems.any { it.label == "Plantain" && it.isCustom })

        val proteinItems = PantryQuickAdd.buildQuickAddItems(custom, "protein")
        assertTrue(proteinItems.none { it.isCustom })
        assertTrue(proteinItems.all { it.category == "protein" })
    }
}
