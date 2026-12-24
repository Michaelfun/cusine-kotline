package com.example.data.db

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SerializedIngredient(
    val name: String,
    val normalizedName: String,
    val quantity: String,
    val optional: Boolean = false
)

@Serializable
data class SerializedStep(
    val order: Int,
    val title: String,
    val instruction: String,
    val timeMinutes: Int
)

object SeedRecipes {
    private val json = Json { ignoreUnknownKeys = true }

    private fun ing(name: String, normalized: String, qty: String, optional: Boolean = false) =
        SerializedIngredient(name, normalized, qty, optional)

    private fun step(order: Int, title: String, instruction: String, minutes: Int) =
        SerializedStep(order, title, instruction, minutes)

    fun all(): List<RecipeEntity> = listOf(
        RecipeEntity(
            id = "ugali-choma",
            title = "Ugali Choma na Kachumbari",
            description = "Smoky grilled beef served alongside velvety Kenyan ugali and bright lime-kissed kachumbari tomato salad.",
            cuisine = "African",
            regionTag = "Kenyan",
            difficulty = "Medium",
            cookTimeMinutes = 40,
            calories = 520,
            rating = 5.0f,
            protein = "34g",
            carbs = "48g",
            fat = "21g",
            imageKey = "ugali_choma",
            isFeatured = true,
            isTrending = true,
            badgeText = "African Favorite",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Beef sirloin strips", "beef", "500g"),
                ing("White maize flour", "maize flour", "2 cups"),
                ing("Ripe tomatoes, diced", "tomato", "3 medium"),
                ing("Red onion, finely sliced", "onion", "1 large"),
                ing("Fresh coriander & lime", "coriander", "1 bunch"),
                ing("Green chilli, sliced", "chilli", "1 small", optional = true),
                ing("Sea salt & oil", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Season & Grill Beef", "Coat beef strips with oil, salt, and cracked pepper. Sear over a hot grill or cast-iron pan until smoky and charred on the edges.", 18),
                step(2, "Toss Kachumbari", "Rinse sliced red onion in salted water, drain, and toss with diced tomatoes, lime juice, coriander, and optional green chilli.", 6),
                step(3, "Simmer Water for Ugali", "Bring 4 cups of salted water to a rolling boil in a heavy-bottomed sufuria.", 6),
                step(4, "Fold & Rest", "Slowly rain in maize flour while stirring firmly with a wooden spoon until smooth and pulling away from the sides. Rest 2 minutes and serve hot.", 10)
            )),
            isSaved = true
        ),
        RecipeEntity(
            id = "wali-kuku",
            title = "Wali na Kuku wa Kupaka",
            description = "Coastal Swahili charcoal-kissed chicken bathed in rich coconut, garlic, tamarind, and turmeric sauce over fragrant rice.",
            cuisine = "African",
            regionTag = "Swahili",
            difficulty = "Easy",
            cookTimeMinutes = 15,
            calories = 460,
            rating = 4.9f,
            protein = "32g",
            carbs = "44g",
            fat = "16g",
            imageKey = "wali_kuku",
            isFeatured = true,
            isTrending = false,
            badgeText = "Under 20 Min",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Chicken thighs, boned", "chicken", "400g"),
                ing("Thick coconut milk", "coconut milk", "1 cup"),
                ing("Cooked jasmine rice", "rice", "2 cups"),
                ing("Garlic cloves, minced", "garlic", "3 cloves"),
                ing("Red onion & tomato", "tomato", "1 each"),
                ing("Turmeric, cumin & salt", "salt", "1 tsp each")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Crisp the Chicken", "Season chicken with turmeric, cumin, and salt. Pan-sear until deeply golden.", 6),
                step(2, "Build Coconut Gravy", "Sauté garlic, onion, and tomato until jammy, then pour in thick coconut milk and simmer gently.", 6),
                step(3, "Glaze & Plate", "Return chicken to coat generously in the velvety Swahili sauce and spoon over warm steamed rice.", 3)
            )),
            isSaved = true
        ),
        RecipeEntity(
            id = "chapati",
            title = "Soft Layered East African Chapati",
            description = "Golden, flaky spiral-layered flatbread brushed with warm oil—soft inside with toasted caramelized blisters.",
            cuisine = "African",
            regionTag = "East African",
            difficulty = "Easy",
            cookTimeMinutes = 18,
            calories = 290,
            rating = 4.8f,
            protein = "7g",
            carbs = "42g",
            fat = "10g",
            imageKey = "chapati",
            isFeatured = false,
            isTrending = false,
            badgeText = "Quick Bread",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal")),
            ingredientsJson = json.encodeToString(listOf(
                ing("All-purpose flour", "flour", "3 cups"),
                ing("Warm water", "water", "1¼ cups"),
                ing("Cooking oil or butter", "butter", "4 tbsp"),
                ing("Pinch of salt", "salt", "1 tsp"),
                ing("Pinch of sugar", "sugar", "1 tsp", optional = true)
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Knead Supple Dough", "Combine flour, salt, oil, and warm water into a soft elastic ball. Rest 5 minutes.", 5),
                step(2, "Coil into Spirals", "Roll thin, brush with oil, slice into ribbons, and coil tightly into disks for flaky layers.", 6),
                step(3, "Toast on Dry Skillet", "Roll flat and cook on a hot tawa until golden spots bloom, brushing each side lightly with oil.", 7)
            )),
            isSaved = true
        ),
        RecipeEntity(
            id = "tuscan-pasta",
            title = "Creamy Tuscan Garlic Chicken Pasta",
            description = "Silky garlic cream sauce tossed with seared golden chicken, sweet sundried tomatoes, and wilted baby spinach.",
            cuisine = "Italian",
            regionTag = "Tuscan",
            difficulty = "Easy",
            cookTimeMinutes = 25,
            calories = 480,
            rating = 4.9f,
            protein = "36g",
            carbs = "46g",
            fat = "18g",
            imageKey = "tuscan_pasta",
            isFeatured = true,
            isTrending = true,
            badgeText = "Chef's Choice",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Chicken breasts, sliced", "chicken", "2 large"),
                ing("Garlic cloves, minced", "garlic", "3 cloves"),
                ing("Heavy cream", "cream", "1 cup"),
                ing("Sundried tomatoes", "tomato", "1/2 cup"),
                ing("Baby spinach", "spinach", "2 cups"),
                ing("Penne or fettuccine pasta", "pasta", "250g"),
                ing("Parmesan cheese", "cheese", "1/2 cup", optional = true)
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Prepare the Chicken", "Season chicken slices with salt, pepper, and Italian herbs. Sauté in a large skillet over medium-high heat until golden brown and cooked through.", 8),
                step(2, "Aromatic Base", "Set chicken aside. In the same pan, sauté minced garlic and chopped sundried tomatoes until deeply fragrant.", 3),
                step(3, "Simmer the Sauce", "Pour in heavy cream and bring to a gentle simmer. Stir in parmesan until velvety smooth.", 6),
                step(4, "Fold Spinach & Pasta", "Toss in cooked pasta, baby spinach, and seared chicken until every strand is coated in silky sauce.", 8)
            )),
            isSaved = true
        ),
        RecipeEntity(
            id = "ugali-samaki",
            title = "Ugali na Samaki wa Kupaka",
            description = "Crispy pan-fried lake tilapia finished in zesty coastal tomato-coconut gravy with soft warm ugali.",
            cuisine = "African",
            regionTag = "Lakeside",
            difficulty = "Medium",
            cookTimeMinutes = 35,
            calories = 490,
            rating = 4.9f,
            protein = "38g",
            carbs = "45g",
            fat = "17g",
            imageKey = "ugali_samaki",
            isFeatured = false,
            isTrending = true,
            badgeText = "Coastal Classic",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Whole tilapia or fish fillets", "fish", "500g"),
                ing("Maize flour for ugali", "maize flour", "2 cups"),
                ing("Coconut milk", "coconut milk", "1 cup"),
                ing("Tomatoes, blended", "tomato", "2 large"),
                ing("Onion & garlic", "onion", "1 onion, 2 cloves"),
                ing("Salt & lime", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Crisp the Fish", "Score the fish, rub with lime and salt, and sear until crisp and flaky.", 12),
                step(2, "Simmer Tomato-Coconut Sauce", "Cook onion, garlic, and blended tomatoes until rich, then finish with coconut milk.", 12),
                step(3, "Serve with Warm Ugali", "Cook firm, smooth ugali and ladle the fragrant sauce generously over the fish.", 11)
            ))
        ),
        RecipeEntity(
            id = "ugali-rosti",
            title = "Ugali Rosti Crisps",
            description = "Inventive golden-crusted maize cakes seasoned with garlic, red onion, and a bright herb dipping sauce.",
            cuisine = "African",
            regionTag = "Modern Kenyan",
            difficulty = "Easy",
            cookTimeMinutes = 22,
            calories = 310,
            rating = 4.7f,
            protein = "6g",
            carbs = "44g",
            fat = "12g",
            imageKey = "ugali_rosti",
            isFeatured = false,
            isTrending = false,
            badgeText = "Zero Waste",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Cooked maize meal (ugali)", "maize flour", "2 cups"),
                ing("Onion, finely diced", "onion", "1 small"),
                ing("Garlic powder & chilli", "chilli", "1/2 tsp each"),
                ing("Butter or oil for searing", "butter", "2 tbsp"),
                ing("Sea salt", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Shred & Season", "Coarsely crumble firm leftover ugali and mix with diced onion, garlic, salt, and chilli.", 6),
                step(2, "Press into Patties", "Shape tightly into compact golden rosti disks.", 4),
                step(3, "Pan-Crisp Both Sides", "Sear in sizzling butter until deep amber and shattering crisp on both faces.", 12)
            ))
        ),
        RecipeEntity(
            id = "nyama-choma",
            title = "Nyama Choma with Pilau Spice",
            description = "Slow-roasted East African spiced beef rubbed with crushed cardamom, cloves, cumin, and cracked black pepper.",
            cuisine = "African",
            regionTag = "Kenyan",
            difficulty = "Medium",
            cookTimeMinutes = 45,
            calories = 540,
            rating = 5.0f,
            protein = "42g",
            carbs = "8g",
            fat = "36g",
            imageKey = "nyama_choma",
            isFeatured = false,
            isTrending = true,
            badgeText = "Grill Master",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "Low Carb", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Beef short ribs or chuck", "beef", "700g"),
                ing("Garlic cloves, crushed", "garlic", "4 cloves"),
                ing("Red onion, sliced", "onion", "1 medium"),
                ing("Pilau spice & chilli", "chilli", "2 tsp"),
                ing("Coarse sea salt", "salt", "1½ tsp")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Dry Rub Marinade", "Massage beef thoroughly with pilau spice, crushed garlic, salt, and a splash of oil.", 10),
                step(2, "Low & Slow Roast", "Grill gently over indirect heat, turning every 10 minutes until tender and caramelized.", 30),
                step(3, "Rest & Carve", "Let juices redistribute 5 minutes before carving against the grain with charred onions.", 5)
            ))
        ),
        RecipeEntity(
            id = "wali-pilau",
            title = "Coconut Pilau Rice",
            description = "One-pot fragrant long-grain rice infused with caramelized onions, coconut milk, and toasted coastal spices.",
            cuisine = "Indian",
            regionTag = "Swahili-Fusion",
            difficulty = "Easy",
            cookTimeMinutes = 19,
            calories = 340,
            rating = 4.8f,
            protein = "6g",
            carbs = "56g",
            fat = "10g",
            imageKey = "wali_pilau",
            isFeatured = false,
            isTrending = false,
            badgeText = "Under 20 Min",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Gluten-Free", "Halal")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Basmati rice, rinsed", "rice", "2 cups"),
                ing("Coconut milk", "coconut milk", "1 cup"),
                ing("Onion, thinly sliced", "onion", "1 large"),
                ing("Garlic & ginger paste", "garlic", "1 tbsp"),
                ing("Salt & whole spices", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Caramelize Onion", "Slowly brown sliced onion in oil until glossy and mahogany.", 6),
                step(2, "Toast Spices & Rice", "Add garlic and rinsed rice, stirring gently for 2 minutes until translucent.", 3),
                step(3, "Steam Fluffy", "Pour coconut milk and water, cover tightly, and simmer on low until every grain is tender.", 10)
            ))
        ),
        RecipeEntity(
            id = "smash-burger",
            title = "Smash Burger with Caramelised Onions",
            description = "Lacy-edged seared beef patty layered with melted cheddar, jammy sweet onions, and toasted brioche.",
            cuisine = "American",
            regionTag = "Diner Classic",
            difficulty = "Easy",
            cookTimeMinutes = 18,
            calories = 610,
            rating = 4.8f,
            protein = "33g",
            carbs = "38g",
            fat = "35g",
            imageKey = "burger",
            isFeatured = false,
            isTrending = false,
            badgeText = "Under 20 Min",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Ground beef chuck", "beef", "300g"),
                ing("Yellow onion, shaved", "onion", "1 large"),
                ing("Cheddar cheese slices", "cheese", "2 slices"),
                ing("Unsalted butter", "butter", "1 tbsp"),
                ing("Ripe tomato slices", "tomato", "2 slices"),
                ing("Sea salt & pepper", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Jammy Onions", "Cook shaved onion in butter with a pinch of salt until golden and silky.", 8),
                step(2, "Smash & Sear", "Press loose beef balls flat onto a smoking skillet, season well, and sear until crisp-edged.", 5),
                step(3, "Melt & Stack", "Top with cheddar, steam briefly under a lid, and stack with caramelised onions and tomato.", 5)
            ))
        ),
        RecipeEntity(
            id = "honey-wings",
            title = "Crispy Honey-Garlic Chicken Wings",
            description = "Oven-crisped wings lacquered in a sticky, glossy honey, roasted garlic, and gentle chilli glaze.",
            cuisine = "American",
            regionTag = "Comfort",
            difficulty = "Easy",
            cookTimeMinutes = 30,
            calories = 490,
            rating = 4.9f,
            protein = "30g",
            carbs = "26g",
            fat = "28g",
            imageKey = "chicken_wings",
            isFeatured = false,
            isTrending = true,
            badgeText = "Trending",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Chicken wings", "chicken", "600g"),
                ing("Garlic cloves, minced", "garlic", "4 cloves"),
                ing("Butter", "butter", "2 tbsp"),
                ing("Red chilli flakes", "chilli", "1/2 tsp"),
                ing("Salt & black pepper", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Pat Dry & Roast", "Dry wings thoroughly, season with salt, and bake hot until golden and blistered.", 20),
                step(2, "Simmer Sticky Glaze", "Melt butter with garlic, honey, and chilli flakes until fragrant and glossy.", 5),
                step(3, "Toss to Shine", "Coat piping-hot wings vigorously in the sticky honey-garlic glaze.", 5)
            ))
        ),
        RecipeEntity(
            id = "shakshuka",
            title = "Smoky Shakshuka with Feta",
            description = "Runny farm eggs poached directly in a spiced roasted tomato, onion, garlic, and crumbled cheese skillet.",
            cuisine = "Mexican",
            regionTag = "Spiced Skillet",
            difficulty = "Easy",
            cookTimeMinutes = 20,
            calories = 360,
            rating = 4.9f,
            protein = "18g",
            carbs = "22g",
            fat = "22g",
            imageKey = "shakshuka",
            isFeatured = false,
            isTrending = true,
            badgeText = "One Pan",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Halal", "Gluten-Free", "Low Carb")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Farm eggs", "eggs", "4 large"),
                ing("Crushed tomatoes", "tomato", "400g"),
                ing("Red onion & garlic", "onion", "1 onion, 3 cloves"),
                ing("Crumbled feta cheese", "cheese", "1/2 cup"),
                ing("Chilli & cumin", "chilli", "1 tsp")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Build Spiced Tomato Base", "Sauté onion, garlic, chilli, and cumin before simmering crushed tomatoes until thick.", 10),
                step(2, "Nestle & Poach Eggs", "Make 4 wells, crack in eggs, cover, and cook gently until whites just set.", 7),
                step(3, "Crown with Cheese", "Scatter crumbled feta over the bubbling skillet and serve warm with flatbread.", 3)
            ))
        ),
        RecipeEntity(
            id = "quinoa-bowl",
            title = "Roasted Chickpea & Quinoa Power Bowl",
            description = "Crisp spiced chickpeas, baby spinach, juicy tomatoes, creamy avocado, and bright tahini-lime drizzle.",
            cuisine = "Healthy",
            regionTag = "Mediterranean",
            difficulty = "Easy",
            cookTimeMinutes = 25,
            calories = 410,
            rating = 4.8f,
            protein = "16g",
            carbs = "48g",
            fat = "17g",
            imageKey = "quinoa_bowl",
            isFeatured = true,
            isTrending = false,
            badgeText = "Nourish Bowl",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Gluten-Free", "Halal")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Cooked chickpeas", "chickpeas", "1½ cups"),
                ing("Fresh baby spinach", "spinach", "2 cups"),
                ing("Ripe avocado, sliced", "avocado", "1 medium"),
                ing("Cherry tomatoes", "tomato", "1 cup"),
                ing("Garlic & sea salt", "garlic", "1 tsp")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Roast Chickpeas", "Toss chickpeas with oil, garlic, and salt. Roast until nutty and crunchy.", 15),
                step(2, "Assemble Greens", "Layer spinach, warm quinoa or rice, juicy cherry tomatoes, and fanned avocado.", 5),
                step(3, "Top & Drizzle", "Spoon crispy chickpeas over the bowl and finish with bright lime dressing.", 5)
            ))
        ),
        RecipeEntity(
            id = "summer-roll",
            title = "Mango Avocado Summer Roll",
            description = "Crisp rice-paper parcels packed with sweet ripe mango, buttery avocado, and delicate garden greens.",
            cuisine = "Asian",
            regionTag = "Fresh Rolls",
            difficulty = "Easy",
            cookTimeMinutes = 15,
            calories = 240,
            rating = 4.8f,
            protein = "5g",
            carbs = "34g",
            fat = "9g",
            imageKey = "summer_roll",
            isFeatured = false,
            isTrending = true,
            badgeText = "Under 20 Min",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Gluten-Free", "Halal")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Ripe mango, julienned", "mango", "1 large"),
                ing("Avocado, sliced", "avocado", "1 medium"),
                ing("Fresh spinach leaves", "spinach", "1 cup"),
                ing("Cooked rice vermicelli or rice", "rice", "1 cup"),
                ing("Chilli & lime dip", "chilli", "to taste", optional = true)
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Prep Vibrant Fillings", "Slice mango and avocado into neat matchsticks and rinse crisp spinach leaves.", 6),
                step(2, "Roll Tightly", "Dip rice paper briefly in warm water, layer fruit and greens, fold sides, and roll snug.", 7),
                step(3, "Halve & Serve", "Slice diagonally to reveal the jewel-toned cross-section and serve with zesty lime dip.", 2)
            ))
        )
    )
}
