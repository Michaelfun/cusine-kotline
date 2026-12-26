package com.example.data.ai

import com.example.data.matching.RecipeMatcher
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Pure Kotlin validator for structured AI recipe suggestions:
 * 1. Deserializes raw JSON directly (no regex or markdown code fence stripping).
 * 2. Checks every required Section 5 field is present, sensible, and non-empty.
 * 3. Rejects any suggestion whose dietaryTags omit ANY selected strict dietary filter
 *    (Halal, Vegetarian, Vegan, Gluten-Free).
 * 4. Rejects any suggestion whose title, description, ingredients, OR steps contain
 *    a singular or plural term conflicting with a selected strict dietary filter,
 *    while allowing safe plant/mushroom/gluten-free alternatives (e.g. oyster mushrooms,
 *    coconut milk, peanut butter, gluten-free pasta).
 *
 * Note: Automated filtering reduces mistakes but cannot verify real-world ingredients
 * or cross-contact. Users must always check product labels.
 */
object AiRecipeValidator {

    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    private val ALLOWED_DIFFICULTIES = mapOf(
        "easy" to "Easy",
        "medium" to "Medium",
        "hard" to "Hard"
    )

    private val MEAT_AND_SEAFOOD_TERMS = listOf(
        // Red, game meat & offal (including East African terms)
        "beef", "steak", "veal", "pork", "bacon", "ham", "prosciutto", "pancetta",
        "guanciale", "lard", "tallow", "suet", "sausage", "salami", "pepperoni",
        "chorizo", "bresaola", "mortadella", "meatball", "lamb", "mutton", "goat",
        "venison", "rabbit", "bison", "boar", "gammon", "porchetta", "meat",
        "liver", "tripe", "matumbo", "oxtail", "ox tongue", "tongue", "kidney",
        "gizzard", "heart", "brain", "sweetbread", "offal", "intestine", "stomach",
        "trotter", "cow foot", "marrow",
        // Poultry
        "chicken", "turkey", "duck", "goose", "quail", "pheasant", "poultry",
        // Broths, stocks & animal-derived additives
        "bone broth", "beef broth", "pork broth", "lamb broth", "chicken broth",
        "turkey broth", "duck broth", "fish broth", "meat stock", "beef stock",
        "chicken stock", "fish stock", "gelatin", "gelatine", "collagen", "rennet",
        // Seafood, East African fish & fish-based sauces
        "fish sauce", "oyster sauce", "worcestershire", "dashi", "bonito",
        "dagaa", "omena", "mukene", "kapenta", "usipa", "matemba",
        "nile perch", "mbuta", "sangara", "ngege", "perege", "sato",
        "kamongo", "lungfish", "kambale", "changu", "papa", "kingfish",
        "fish", "tilapia", "salmon", "tuna", "cod", "mackerel", "sardine",
        "trout", "halibut", "snapper", "catfish", "sea bass", "shrimp", "prawn",
        "crab", "lobster", "crayfish", "langoustine", "anchovy", "oyster",
        "squid", "calamari", "octopus", "clam", "mussel", "scallop",
        "seafood", "shellfish", "caviar", "roe"
    )

    private val DAIRY_EGG_HONEY_TERMS = listOf(
        // Eggs & egg-based sauces
        "egg yolk", "egg white", "egg", "mayonnaise", "mayo", "aioli", "meringue",
        // Milk, butter & creams
        "buttermilk", "butter", "ghee", "milk", "condensed milk", "evaporated milk",
        "heavy cream", "whipping cream", "double cream", "single cream", "sour cream",
        "clotted cream", "cream cheese", "half-and-half", "cream",
        // Cheeses
        "parmesan", "parmigiano", "cheddar", "mozzarella", "feta", "paneer",
        "ricotta", "mascarpone", "halloumi", "brie", "camembert", "gouda",
        "gruyere", "pecorino", "gorgonzola", "burrata", "provolone", "cotija",
        "queso", "monterey jack", "cheese",
        // Cultured dairy, milk proteins & bee products
        "yoghurt", "yogurt", "kefir", "whey", "casein", "lactose", "custard",
        "honey", "beeswax"
    )

    private val HALAL_FORBIDDEN_TERMS = listOf(
        // Pork & non-halal gelatin/derivatives
        "pork belly", "pork chop", "pork shoulder", "pork loin", "pork",
        "bacon", "ham", "prosciutto", "pancetta", "guanciale", "gammon", "porchetta",
        "lard", "gelatin", "gelatine", "pepperoni", "salami", "chorizo",
        "mortadella", "blood sausage", "black pudding",
        // Alcohol & fortified cooking wines/spirits
        "wine", "beer", "ale", "stout", "lager", "cider", "rum", "vodka",
        "whiskey", "whisky", "brandy", "cognac", "marsala", "madeira", "port",
        "gin", "tequila", "mezcal", "liquor", "liqueur", "sake", "mirin",
        "bourbon", "scotch", "champagne", "prosecco", "sherry", "vermouth",
        "amaretto", "kahlua", "alcohol"
    )

    private val GLUTEN_FORBIDDEN_TERMS = listOf(
        // Grains & flours
        "whole wheat", "wheat", "barley", "rye", "spelt", "farro", "kamut",
        "einkorn", "emmer", "triticale", "couscous", "bulgur", "semolina",
        "durum", "seitan", "malt", "beer", "ale", "stout", "lager",
        "all-purpose flour", "bread flour", "self-raising flour", "self-rising flour", "flour",
        // Breads, crackers, pastries & baked goods
        "puff pastry", "pie crust", "samosa wrapper", "spring roll wrapper",
        "wonton wrapper", "dumpling wrapper", "gyoza wrapper",
        "bread", "baguette", "bun", "chapati", "mandazi",
        "roti", "naan", "paratha", "pita", "flatbread", "tortilla", "crouton",
        "cracker", "croissant", "pastry", "filo", "phyllo", "biscuit", "panko", "breadcrumb",
        "brioche", "ciabatta", "focaccia", "sourdough", "bagel", "pretzel",
        "pancake", "waffle", "muffin", "dumpling", "wonton", "gnocchi",
        // Pasta & noodles
        "lo mein", "chow mein", "pasta", "spaghetti", "penne", "fettuccine",
        "linguine", "macaroni", "lasagna", "lasagne", "orzo", "tagliatelle",
        "rigatoni", "fusilli", "farfalle", "ravioli", "tortellini",
        "udon", "ramen", "soba", "noodle",
        // Sauces & malt vinegar
        "soy sauce", "teriyaki", "hoisin", "oyster sauce", "malt vinegar"
    )

    private val PLANT_MEAT_SAFE_PHRASES = listOf(
        "king oyster mushroom", "oyster mushroom",
        "coconut meat",
        "artichoke heart", "heart of palm", "hearts of palm",
        "vegetarian oyster sauce", "vegan oyster sauce", "mushroom oyster sauce",
        "vegan fish sauce", "vegan sausage", "vegan meatball", "vegan bacon",
        "vegan chicken", "vegan beef", "vegan pork", "vegan ham",
        "plant-based broth", "vegetable broth", "veggie broth"
    )

    private val VEGETARIAN_SAFE_PHRASES = PLANT_MEAT_SAFE_PHRASES + listOf(
        "goat cheese", "goat's cheese", "goats cheese"
    )

    private val VEGAN_SAFE_PHRASES = PLANT_MEAT_SAFE_PHRASES + listOf(
        "coconut milk", "oat milk", "almond milk", "soy milk", "soya milk",
        "rice milk", "cashew milk", "hemp milk", "pea milk", "plant-based milk",
        "coconut cream", "oat cream", "soy cream", "cashew cream", "cream of tartar",
        "peanut butter", "almond butter", "cashew butter", "hazelnut butter",
        "sunflower butter", "cocoa butter", "shea butter", "apple butter",
        "vegan butter", "vegan cheese", "vegan cream", "vegan mayo", "vegan mayonnaise",
        "dairy-free butter", "dairy-free cheese", "dairy-free cream", "dairy-free milk",
        "dairy-free yogurt", "dairy-free yoghurt",
        "butternut", "eggplant"
    )

    private val HALAL_SAFE_PHRASES = listOf(
        "apple cider vinegar",
        "ginger ale",
        "scotch bonnet"
    )

    private val GLUTEN_FREE_SAFE_PHRASES = listOf(
        "gluten-free soy sauce", "gluten free soy sauce",
        "gluten-free teriyaki", "gluten free teriyaki",
        "gluten-free hoisin", "gluten free hoisin",
        "gluten-free oyster sauce", "gluten free oyster sauce",
        "gluten-free pasta", "gluten free pasta",
        "gluten-free spaghetti", "gluten free spaghetti",
        "gluten-free penne", "gluten free penne",
        "gluten-free macaroni", "gluten free macaroni",
        "gluten-free lasagna", "gluten free lasagna",
        "gluten-free orzo", "gluten free orzo",
        "gluten-free ravioli", "gluten free ravioli",
        "gluten-free gnocchi", "gluten free gnocchi",
        "gluten-free noodle", "gluten free noodle",
        "gluten-free ramen", "gluten free ramen",
        "gluten-free udon", "gluten free udon",
        "gluten-free soba", "gluten free soba",
        "gluten-free bread", "gluten free bread",
        "gluten-free baguette", "gluten free baguette",
        "gluten-free bun", "gluten free bun",
        "gluten-free chapati", "gluten free chapati",
        "gluten-free mandazi", "gluten free mandazi",
        "gluten-free roti", "gluten free roti",
        "gluten-free naan", "gluten free naan",
        "gluten-free pita", "gluten free pita",
        "gluten-free flatbread", "gluten free flatbread",
        "gluten-free flour", "gluten free flour",
        "gluten-free tortilla", "gluten free tortilla",
        "gluten-free crouton", "gluten free crouton",
        "gluten-free cracker", "gluten free cracker",
        "gluten-free croissant", "gluten free croissant",
        "gluten-free pastry", "gluten free pastry",
        "gluten-free biscuit", "gluten free biscuit",
        "gluten-free breadcrumb", "gluten free breadcrumb",
        "gluten-free panko", "gluten free panko",
        "gluten-free samosa wrapper", "gluten free samosa wrapper",
        "gluten-free couscous", "gluten free couscous",
        "gluten-free beer", "gluten free beer",
        "rice flour", "maize flour", "corn flour", "almond flour",
        "chickpea flour", "coconut flour", "oat flour", "cassava flour",
        "tapioca flour", "buckwheat flour", "sorghum flour", "millet flour",
        "gram flour", "teff flour", "teff",
        "rice noodle", "glass noodle", "corn tortilla", "almond bread", "tamari"
    )

    private data class CompiledTerm(val term: String, val regex: Regex)

    private val MEAT_AND_SEAFOOD_COMPILED = compileTerms(MEAT_AND_SEAFOOD_TERMS)
    private val VEGAN_COMPILED = compileTerms(MEAT_AND_SEAFOOD_TERMS + DAIRY_EGG_HONEY_TERMS)
    private val HALAL_COMPILED = compileTerms(HALAL_FORBIDDEN_TERMS)
    private val GLUTEN_COMPILED = compileTerms(GLUTEN_FORBIDDEN_TERMS)

    private val VEGETARIAN_SAFE_COMPILED = VEGETARIAN_SAFE_PHRASES.map(::termPattern)
    private val VEGAN_SAFE_COMPILED = VEGAN_SAFE_PHRASES.map(::termPattern)
    private val HALAL_SAFE_COMPILED = HALAL_SAFE_PHRASES.map(::termPattern)
    private val GLUTEN_SAFE_COMPILED = GLUTEN_FREE_SAFE_PHRASES.map(::termPattern)

    private fun compileTerms(terms: List<String>): List<CompiledTerm> =
        terms.distinct().map { CompiledTerm(it, termPattern(it)) }

    private fun termPattern(term: String): Regex {
        val lower = term.trim().lowercase()
        val escaped = Regex.escape(lower)
        return when {
            lower.endsWith("y") && lower.length > 2 && lower[lower.length - 2] !in "aeiou" -> {
                val stem = Regex.escape(lower.dropLast(1))
                Regex("""\b$stem(?:y|ies)\b""")
            }
            lower.endsWith("s") || lower.endsWith("x") || lower.endsWith("z") ||
                lower.endsWith("ch") || lower.endsWith("sh") -> {
                Regex("""\b$escaped(?:es)?\b""")
            }
            lower.endsWith("f") && lower.length > 2 -> {
                val stem = Regex.escape(lower.dropLast(1))
                Regex("""\b$stem(?:f|ves)\b""")
            }
            else -> Regex("""\b$escaped(?:e?s)?\b""")
        }
    }

    private fun displayFilterName(normalizedFilter: String): String = when (normalizedFilter) {
        "gluten-free" -> "Gluten-Free"
        else -> normalizedFilter.replaceFirstChar { it.uppercase() }
    }

    fun parseAndValidate(
        rawJson: String,
        dietaryPreferences: Set<String>
    ): AiRecipeResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        }

        val parsed = try {
            json.decodeFromString<AiRecipe>(trimmed)
        } catch (_: SerializationException) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        } catch (_: IllegalArgumentException) {
            return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())
        }

        val normalized = validateStructure(parsed)
            ?: return AiRecipeResult.Failure(AiRecipeError.InvalidResponse())

        val missingTag = findMissingStrictDietaryTag(normalized, dietaryPreferences)
        if (missingTag != null) {
            return AiRecipeResult.Failure(missingTag)
        }

        val conflict = findStrictDietaryConflict(normalized, dietaryPreferences)
        if (conflict != null) {
            return AiRecipeResult.Failure(conflict)
        }

        return AiRecipeResult.Success(normalized)
    }

    private fun validateStructure(recipe: AiRecipe): AiRecipe? {
        val title = recipe.title.trim()
        val description = recipe.description.trim()
        if (title.isEmpty() || description.isEmpty()) return null
        if (recipe.totalTimeMinutes <= 0) return null

        val difficulty = ALLOWED_DIFFICULTIES[recipe.difficulty.trim().lowercase()] ?: return null

        if (recipe.ingredients.isEmpty()) return null
        val ingredients = recipe.ingredients.map { ing ->
            val name = ing.name.trim()
            val qty = ing.quantity.trim()
            if (name.isEmpty() || qty.isEmpty()) return null
            AiRecipeIngredient(name = name, quantity = qty, optional = ing.optional)
        }

        if (recipe.steps.isEmpty()) return null
        val steps = recipe.steps.map { step ->
            val instruction = step.instruction.trim()
            if (step.order < 1 || step.minutes < 0 || instruction.isEmpty()) return null
            AiRecipeStep(order = step.order, instruction = instruction, minutes = step.minutes)
        }.sortedBy { it.order }

        val nutrition = recipe.nutritionEstimate
        if (nutrition.calories < 0 ||
            nutrition.protein.isBlank() ||
            nutrition.carbs.isBlank() ||
            nutrition.fat.isBlank()
        ) {
            return null
        }

        val cleanTags = recipe.dietaryTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        return AiRecipe(
            title = title,
            description = description,
            ingredients = ingredients,
            steps = steps,
            totalTimeMinutes = recipe.totalTimeMinutes,
            difficulty = difficulty,
            dietaryTags = cleanTags,
            nutritionEstimate = AiNutritionEstimate(
                calories = nutrition.calories,
                protein = nutrition.protein.trim(),
                carbs = nutrition.carbs.trim(),
                fat = nutrition.fat.trim()
            )
        )
    }

    private fun findMissingStrictDietaryTag(
        recipe: AiRecipe,
        dietaryPreferences: Set<String>
    ): AiRecipeError.DietaryConflict? {
        val required = RecipeMatcher.activeHardDietaryFilters(dietaryPreferences)
        if (required.isEmpty()) return null
        val recipeTags = recipe.dietaryTags.map { it.trim().lowercase() }.toSet()
        for (filter in required.sorted()) {
            if (filter !in recipeTags) {
                val displayName = displayFilterName(filter)
                return AiRecipeError.DietaryConflict(
                    filterName = displayName,
                    matchedTerm = "missing $displayName tag",
                    userMessage = "We hid that suggestion because it wasn't tagged $displayName to match your dietary settings. Please try again."
                )
            }
        }
        return null
    }

    fun findStrictDietaryConflict(
        recipe: AiRecipe,
        dietaryPreferences: Set<String>
    ): AiRecipeError.DietaryConflict? {
        val activeFilters = RecipeMatcher.activeHardDietaryFilters(dietaryPreferences)
        if (activeFilters.isEmpty()) return null

        val textsToCheck = buildList {
            add(recipe.title)
            add(recipe.description)
            recipe.ingredients.forEach { add(it.name) }
            recipe.steps.forEach { add(it.instruction) }
        }

        for (filter in activeFilters.sorted()) {
            val (compiledTerms, safePatterns) = when (filter) {
                "vegan" -> VEGAN_COMPILED to VEGAN_SAFE_COMPILED
                "vegetarian" -> MEAT_AND_SEAFOOD_COMPILED to VEGETARIAN_SAFE_COMPILED
                "halal" -> HALAL_COMPILED to HALAL_SAFE_COMPILED
                "gluten-free" -> GLUTEN_COMPILED to GLUTEN_SAFE_COMPILED
                else -> continue
            }

            for (rawText in textsToCheck) {
                val sanitized = stripSafePhrases(rawText, safePatterns)
                val match = compiledTerms.firstOrNull { it.regex.containsMatchIn(sanitized) }
                if (match != null) {
                    return AiRecipeError.DietaryConflict(
                        filterName = displayFilterName(filter),
                        matchedTerm = match.term
                    )
                }
            }
        }
        return null
    }

    private fun stripSafePhrases(raw: String, safePatterns: List<Regex>): String {
        var result = raw.lowercase()
        for (pattern in safePatterns) {
            result = result.replace(pattern, " ")
        }
        return result
    }
}
