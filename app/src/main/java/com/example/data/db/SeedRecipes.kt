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
                ing("Cooking oil", "oil", "4 tbsp"),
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
                ing("Cooking oil for searing", "oil", "2 tbsp"),
                ing("Sea salt", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Shred & Season", "Coarsely crumble firm leftover ugali and mix with diced onion, garlic, salt, and chilli.", 6),
                step(2, "Press into Patties", "Shape tightly into compact golden rosti disks.", 4),
                step(3, "Pan-Crisp Both Sides", "Sear in sizzling oil until deep amber and shattering crisp on both faces.", 12)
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
        ),
        RecipeEntity(
            id = "githeri",
            title = "Kenyan Githeri (Maize & Bean Stew)",
            description = "Comforting Kenyan stew of simmered maize kernels, red kidney beans, tomatoes, and carrots. If starting from dried kidney beans, soak overnight and boil thoroughly until tender before use. Serves 4.",
            cuisine = "African",
            regionTag = "Kenyan",
            difficulty = "Easy",
            cookTimeMinutes = 35,
            calories = 250,
            rating = 0f,
            protein = "9g",
            carbs = "38g",
            fat = "8g",
            imageKey = "githeri",
            isFeatured = false,
            isTrending = false,
            badgeText = "Comfort Classic",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Cooked maize kernels", "maize", "2 cups"),
                ing("Cooked kidney beans (if using dried, soak overnight and boil thoroughly until tender)", "kidney beans", "1½ cups"),
                ing("Ripe tomatoes, diced", "tomato", "2 medium"),
                ing("Red onion, diced", "onion", "1 medium"),
                ing("Garlic cloves, minced", "garlic", "2 cloves"),
                ing("Carrot, diced", "carrot", "1 cup"),
                ing("Cooking oil", "oil", "2 tbsp"),
                ing("Fresh coriander", "coriander", "1/4 cup", optional = true),
                ing("Sea salt & cumin", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Sauté Aromatics", "Cook diced red onion, garlic, and cumin in cooking oil until softened and fragrant.", 6),
                step(2, "Simmer Tomatoes & Carrots", "Add diced tomatoes and carrots; cook gently until the tomatoes break down and carrots start to soften.", 8),
                step(3, "Simmer Maize & Beans", "Fold in cooked maize kernels and thoroughly cooked kidney beans with a splash of water and salt. Simmer until thickened.", 18),
                step(4, "Finish & Serve", "Top with optional fresh coriander and serve warm.", 3)
            ))
        ),
        RecipeEntity(
            id = "sukuma-wiki-ugali",
            title = "Sukuma Wiki na Ugali",
            description = "Sautéed Kenyan collard greens with tomatoes and onion served alongside warm, firm maize-flour ugali. Serves 4.",
            cuisine = "African",
            regionTag = "Kenyan",
            difficulty = "Easy",
            cookTimeMinutes = 30,
            calories = 335,
            rating = 0f,
            protein = "8g",
            carbs = "58g",
            fat = "9g",
            imageKey = "sukuma_wiki_ugali",
            isFeatured = false,
            isTrending = false,
            badgeText = "Everyday Classic",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Collard greens or kale, finely sliced", "collard greens", "1 large bunch"),
                ing("Ripe tomatoes, diced", "tomato", "2 medium"),
                ing("Red onion, sliced", "onion", "1 medium"),
                ing("White maize flour", "maize flour", "2 cups"),
                ing("Water (for ugali)", "water", "4½ cups"),
                ing("Cooking oil", "oil", "2 tbsp"),
                ing("Green chilli, minced", "chilli", "1 small", optional = true),
                ing("Sea salt", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Sauté Onion & Tomatoes", "Soften sliced red onion, diced tomatoes, and optional minced green chilli in cooking oil with a pinch of salt.", 6),
                step(2, "Cook the Greens", "Toss in finely sliced collard greens and cook until wilted yet bright green.", 7),
                step(3, "Boil Water & Stir Ugali", "Bring 4½ cups of salted water to a rolling boil in a heavy sufuria. Slowly rain in white maize flour while stirring firmly with a wooden spoon until smooth, thick, and pulling away from the sides.", 15),
                step(4, "Rest & Plate", "Cover and rest the ugali briefly off the heat, then plate warm alongside the sukuma wiki.", 2)
            ))
        ),
        RecipeEntity(
            id = "maharagwe-nazi",
            title = "Maharagwe ya Nazi (Swahili Coconut Beans)",
            description = "Coastal red kidney beans simmered in velvety coconut milk with tomatoes, ginger, garlic, and warm cardamom. If starting from dried kidney beans, soak overnight and boil thoroughly until tender before use. Serves 4.",
            cuisine = "African",
            regionTag = "Swahili",
            difficulty = "Easy",
            cookTimeMinutes = 30,
            calories = 280,
            rating = 0f,
            protein = "10g",
            carbs = "28g",
            fat = "16g",
            imageKey = "maharagwe_nazi",
            isFeatured = false,
            isTrending = false,
            badgeText = "Coastal Classic",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Cooked red kidney beans (if using dried, soak overnight and boil thoroughly until tender)", "kidney beans", "2 cups"),
                ing("Thick coconut milk", "coconut milk", "1 cup"),
                ing("Ripe tomatoes, diced", "tomato", "2 medium"),
                ing("Red onion, finely diced", "onion", "1 medium"),
                ing("Garlic cloves, minced", "garlic", "2 cloves"),
                ing("Fresh ginger, grated", "ginger", "1 tsp"),
                ing("Ground cardamom", "cardamom", "1/4 tsp"),
                ing("Cooking oil", "oil", "1 tbsp"),
                ing("Sea salt", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Sauté Spiced Base", "Soften onion, garlic, ginger, and ground cardamom in cooking oil until aromatic.", 6),
                step(2, "Cook Down Tomatoes", "Stir in diced tomatoes and simmer until rich and jammy.", 6),
                step(3, "Simmer in Coconut Milk", "Add thick coconut milk and thoroughly cooked kidney beans; simmer gently until glossy and slightly thickened.", 15),
                step(4, "Season & Rest", "Adjust sea salt and let sit briefly before serving warm.", 3)
            ))
        ),
        RecipeEntity(
            id = "beef-pilau",
            title = "East African Beef Pilau",
            description = "One-pot coastal spiced halal beef braised until tender with deeply caramelized onions, pilau masala, and fluffy basmati rice. Serves 4.",
            cuisine = "African",
            regionTag = "Swahili",
            difficulty = "Medium",
            cookTimeMinutes = 110,
            calories = 690,
            rating = 0f,
            protein = "32g",
            carbs = "80g",
            fat = "26g",
            imageKey = "beef_pilau",
            isFeatured = false,
            isTrending = false,
            badgeText = "Slow Braised",
            dietaryTagsJson = json.encodeToString(listOf("Halal", "Gluten-Free", "High Protein")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Halal beef chuck, cubed", "beef", "500g"),
                ing("Basmati rice, rinsed", "rice", "2 cups"),
                ing("Red onions, thinly sliced", "onion", "2 large"),
                ing("Ripe tomatoes, chopped", "tomato", "2 medium"),
                ing("Garlic & ginger paste", "garlic", "1 tbsp"),
                ing("Pilau masala (cumin, cinnamon, cardamom, cloves, black pepper)", "pilau masala", "2 tsp"),
                ing("Cooking oil", "oil", "3 tbsp"),
                ing("Water or beef broth (check the label is gluten-free and halal)", "water", "3 cups total at rice stage"),
                ing("Sea salt", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Caramelize Onions", "Sauté thinly sliced red onions in cooking oil over medium heat until deeply browned and fragrant.", 12),
                step(2, "Brown Beef & Spices", "Add garlic-ginger paste, pilau masala, and halal beef cubes; sear until richly coated and browned.", 8),
                step(3, "Braise Beef Until Tender", "Stir in chopped tomatoes, salt, and enough water to partially cover the beef. Cover tightly and braise gently on low heat, adding water as needed, until the beef is fork-tender.", 60),
                step(4, "Measure Liquid & Add Rice", "Measure the remaining braising liquid and top up with water or broth (check the label is gluten-free and halal) to reach 3 cups total. Stir in rinsed basmati rice and bring to a gentle simmer.", 5),
                step(5, "Steam Fluffy", "Cover tightly and cook on the lowest heat until the liquid is absorbed and the rice is tender.", 18),
                step(6, "Rest & Fluff", "Turn off the heat, keep covered to rest, then fluff gently before serving.", 7)
            ))
        ),
        RecipeEntity(
            id = "mandazi",
            title = "Swahili Coconut Cardamom Mandazi",
            description = "Golden, puffed triangular East African coconut cardamom dough pastries—soft inside with a light crisp edge. Serves 6 (about 12 pieces).",
            cuisine = "African",
            regionTag = "Swahili",
            difficulty = "Easy",
            cookTimeMinutes = 30,
            calories = 360,
            rating = 0f,
            protein = "6g",
            carbs = "50g",
            fat = "16g",
            imageKey = "mandazi",
            isFeatured = false,
            isTrending = false,
            badgeText = "Coastal Treat",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal")),
            ingredientsJson = json.encodeToString(listOf(
                ing("All-purpose wheat flour", "flour", "2½ cups"),
                ing("Thick coconut milk", "coconut milk", "3/4 cup"),
                ing("Granulated sugar", "sugar", "1/3 cup"),
                ing("Baking powder", "baking powder", "1½ tsp"),
                ing("Ground cardamom", "cardamom", "1 tsp"),
                ing("Cooking oil (plus extra for frying)", "oil", "2 tbsp"),
                ing("Salt", "salt", "1/4 tsp")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Whisk Dry Ingredients", "Combine wheat flour, sugar, baking powder, ground cardamom, and salt in a bowl.", 3),
                step(2, "Mix & Rest Dough", "Stir in thick coconut milk and 2 tbsp cooking oil, knead into a soft smooth dough, and let rest.", 10),
                step(3, "Roll & Cut", "Roll dough out to about 1 cm thick and cut into neat triangles.", 5),
                step(4, "Fry Until Golden", "Fry in hot oil until puffed and golden brown on both sides; drain briefly and serve warm.", 12)
            ))
        ),
        RecipeEntity(
            id = "tomato-egg-stir-fry",
            title = "Chinese Tomato & Egg Stir-Fry",
            description = "Silky soft-scrambled eggs folded into juicy, savory-sweet ripe tomato wedges and spring onions. Made without soy sauce. Serves 2.",
            cuisine = "Chinese",
            regionTag = "Home Style",
            difficulty = "Easy",
            cookTimeMinutes = 15,
            calories = 315,
            rating = 0f,
            protein = "15g",
            carbs = "13g",
            fat = "24g",
            imageKey = "tomato_egg_stir_fry",
            isFeatured = false,
            isTrending = false,
            badgeText = "Under 20 Min",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Halal", "Gluten-Free", "Low Carb")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Eggs", "eggs", "4 large"),
                ing("Ripe tomatoes, cut into wedges", "tomato", "3 medium"),
                ing("Spring onions, sliced", "spring onion", "2 stalks"),
                ing("Garlic cloves, minced", "garlic", "2 cloves"),
                ing("Sugar", "sugar", "1 tsp"),
                ing("Sesame oil", "sesame oil", "1 tsp", optional = true),
                ing("Cooking oil", "oil", "2 tbsp"),
                ing("Sea salt & white pepper", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Soft-Scramble Eggs", "Whisk eggs with a pinch of salt. Scramble gently in oil until softly set, then transfer to a plate.", 3),
                step(2, "Cook Tomato Sauce", "Sauté minced garlic, white spring-onion stems, and tomato wedges with sugar and salt until juicy and saucy.", 6),
                step(3, "Fold Eggs Back In", "Return eggs to the pan and fold gently through the tomato juices until just warmed through.", 4),
                step(4, "Finish & Serve", "Top with sliced green spring onions, white pepper, and optional sesame oil.", 2)
            ))
        ),
        RecipeEntity(
            id = "mediterranean-chickpea-salad",
            title = "Mediterranean Chickpea & Feta Salad",
            description = "Crisp cucumber, juicy cherry tomatoes, olives, and chickpeas tossed in lemon-oregano olive oil with vegetarian, halal-suitable feta. Serves 3.",
            cuisine = "Mediterranean",
            regionTag = "Greek-Inspired",
            difficulty = "Easy",
            cookTimeMinutes = 12,
            calories = 340,
            rating = 0f,
            protein = "12g",
            carbs = "33g",
            fat = "18g",
            imageKey = "mediterranean_chickpea_salad",
            isFeatured = false,
            isTrending = false,
            badgeText = "No Cook",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Halal", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Cooked chickpeas, rinsed", "chickpeas", "1½ cups"),
                ing("English cucumber, diced", "cucumber", "1 medium"),
                ing("Cherry tomatoes, halved", "tomato", "1 cup"),
                ing("Red onion, finely diced", "onion", "1/2 small"),
                ing("Pitted olives", "olives", "1/3 cup"),
                ing("Crumbled vegetarian, halal-suitable feta", "feta", "1/2 cup"),
                ing("Extra-virgin olive oil", "olive oil", "2 tbsp"),
                ing("Fresh lemon juice", "lemon", "1½ tbsp"),
                ing("Dried oregano", "oregano", "1/2 tsp"),
                ing("Sea salt & black pepper", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Chop Vegetables", "Dice the cucumber, halve cherry tomatoes, finely dice red onion, and drain olives.", 5),
                step(2, "Whisk Dressing", "Whisk extra-virgin olive oil, fresh lemon juice, dried oregano, salt, and black pepper.", 2),
                step(3, "Toss Salad", "Combine chickpeas and chopped vegetables with the dressing until evenly coated.", 3),
                step(4, "Top with Feta", "Scatter crumbled vegetarian, halal-suitable feta over the bowl and serve chilled.", 2)
            ))
        ),
        RecipeEntity(
            id = "shorbat-adas",
            title = "Middle Eastern Red Lentil Soup (Shorbat Adas)",
            description = "Smooth, golden red lentil soup gently spiced with cumin and turmeric and brightened with fresh lemon juice. Serves 3.",
            cuisine = "Middle Eastern",
            regionTag = "Levantine",
            difficulty = "Easy",
            cookTimeMinutes = 30,
            calories = 340,
            rating = 0f,
            protein = "16g",
            carbs = "48g",
            fat = "10g",
            imageKey = "shorbat_adas",
            isFeatured = false,
            isTrending = false,
            badgeText = "Cozy Bowl",
            dietaryTagsJson = json.encodeToString(listOf("Vegetarian", "Vegan", "Halal", "Gluten-Free")),
            ingredientsJson = json.encodeToString(listOf(
                ing("Dry red lentils, rinsed", "red lentils", "1 cup"),
                ing("Yellow onion, diced", "onion", "1 medium"),
                ing("Carrot, chopped", "carrot", "1 medium"),
                ing("Garlic cloves, minced", "garlic", "3 cloves"),
                ing("Ground cumin", "cumin", "1½ tsp"),
                ing("Ground turmeric", "turmeric", "1/2 tsp"),
                ing("Olive oil", "olive oil", "2 tbsp"),
                ing("Water or vegetable broth (check the label is gluten-free and halal)", "water", "4 cups"),
                ing("Fresh lemon juice", "lemon", "1½ tbsp"),
                ing("Sea salt & black pepper", "salt", "to taste")
            )),
            stepsJson = json.encodeToString(listOf(
                step(1, "Soften Aromatics", "Sauté diced yellow onion, chopped carrot, and minced garlic in olive oil until softened.", 6),
                step(2, "Bloom Spices", "Stir in ground cumin and turmeric until fragrant.", 1),
                step(3, "Simmer Lentils", "Add rinsed red lentils and 4 cups water or vegetable broth (check the label is gluten-free and halal). Simmer until completely tender.", 18),
                step(4, "Blend & Brighten", "Blend until velvety smooth, stir in fresh lemon juice, and adjust salt and black pepper before serving.", 5)
            ))
        )
    )
}
