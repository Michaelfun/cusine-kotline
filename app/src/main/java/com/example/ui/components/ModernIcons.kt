package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BreakfastDining
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.KebabDining
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.ui.graphics.vector.ImageVector

object ModernIcons {
    fun forCuisine(cuisineId: String): ImageVector = when (cuisineId.lowercase()) {
        "all" -> Icons.Rounded.Restaurant
        "african" -> Icons.Rounded.LocalFireDepartment
        "healthy" -> Icons.Rounded.Eco
        "italian" -> Icons.Rounded.DinnerDining
        "mexican" -> Icons.Rounded.Whatshot
        "asian" -> Icons.Rounded.RamenDining
        "indian" -> Icons.Rounded.BakeryDining
        "american" -> Icons.Rounded.LunchDining
        else -> Icons.Rounded.Public
    }

    fun forIngredient(label: String, category: String): ImageVector {
        val key = label.lowercase()
        return when {
            key.contains("chicken") || key.contains("beef") -> Icons.Rounded.KebabDining
            key.contains("fish") -> Icons.Rounded.SetMeal
            key.contains("egg") -> Icons.Rounded.Egg
            key.contains("chickpea") || key.contains("lentil") -> Icons.Rounded.Grain
            key.contains("rice") || key.contains("pasta") || key.contains("maize") -> Icons.Rounded.RiceBowl
            key.contains("flour") || key.contains("bread") -> Icons.Rounded.BakeryDining
            key.contains("milk") || key.contains("cream") || key.contains("butter") || key.contains("coconut") -> Icons.Rounded.WaterDrop
            key.contains("cheese") -> Icons.Rounded.BreakfastDining
            key.contains("chilli") -> Icons.Rounded.Whatshot
            key.contains("spinach") || key.contains("avocado") || key.contains("mango") -> Icons.Rounded.Spa
            category == "veg" -> Icons.Rounded.Eco
            category == "protein" -> Icons.Rounded.LocalDining
            category == "grain" -> Icons.Rounded.Grain
            category == "dairy" -> Icons.Rounded.WaterDrop
            else -> Icons.Rounded.Kitchen
        }
    }

    fun forPantryCategory(catId: String): ImageVector = when (catId.lowercase()) {
        "protein" -> Icons.Rounded.KebabDining
        "veg" -> Icons.Rounded.Eco
        "dairy" -> Icons.Rounded.WaterDrop
        "pantry" -> Icons.Rounded.Kitchen
        "grain" -> Icons.Rounded.Grain
        else -> Icons.Rounded.AutoAwesome
    }
}
