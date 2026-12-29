package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RecipeEntity::class,
        PantryItemEntity::class,
        CookedHistoryEntity::class,
        ChatSessionEntity::class,
        ChatMessageEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class CuisineDatabase : RoomDatabase() {
    abstract fun cuisineDao(): CuisineDao

    companion object {
        @Volatile
        private var INSTANCE: CuisineDatabase? = null

        private val VEGAN_OIL_FIX_IDS = setOf("chapati", "ugali-rosti")

        val PHASE_5B_BATCH_1_IDS = setOf(
            "githeri",
            "sukuma-wiki-ugali",
            "maharagwe-nazi",
            "beef-pilau",
            "mandazi",
            "tomato-egg-stir-fry",
            "mediterranean-chickpea-salad",
            "shorbat-adas"
        )

        val PHASE_5B_BATCH_2_IDS = setOf(
            "chipsi-mayai",
            "vitumbua",
            "ndizi-nyama",
            "mchicha-na-karanga",
            "chana-masala",
            "egg-fried-rice",
            "black-bean-tacos",
            "spaghetti-aglio-e-olio"
        )

        val RECLASSIFIED_CUISINES = mapOf(
            "wali-pilau" to "African",
            "shakshuka" to "Middle Eastern"
        )

        /**
         * Updates existing v1 installs so Chapati and Ugali Rosti match their Vegan tag (oil only)
         * without resetting saved flags, pantry items, cooking history, or chat messages.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                SeedRecipes.all()
                    .filter { it.id in VEGAN_OIL_FIX_IDS }
                    .forEach { recipe ->
                        db.execSQL(
                            "UPDATE recipes SET ingredientsJson = ?, stepsJson = ? WHERE id = ?",
                            arrayOf<Any>(recipe.ingredientsJson, recipe.stepsJson, recipe.id)
                        )
                    }
            }
        }

        /**
         * Adds Phase 5B Batch 1 recipes to existing v2 installs using INSERT OR IGNORE so
         * existing saved recipes, pantry items, cooking history, and chat messages stay intact.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                SeedRecipes.all()
                    .filter { it.id in PHASE_5B_BATCH_1_IDS }
                    .forEach { recipe ->
                        db.execSQL(
                            """
                            INSERT OR IGNORE INTO recipes (
                                id, title, description, cuisine, regionTag, difficulty,
                                cookTimeMinutes, calories, rating, protein, carbs, fat,
                                imageKey, isFeatured, isTrending, badgeText,
                                dietaryTagsJson, ingredientsJson, stepsJson, isSaved
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """.trimIndent(),
                            arrayOf<Any?>(
                                recipe.id,
                                recipe.title,
                                recipe.description,
                                recipe.cuisine,
                                recipe.regionTag,
                                recipe.difficulty,
                                recipe.cookTimeMinutes,
                                recipe.calories,
                                recipe.rating,
                                recipe.protein,
                                recipe.carbs,
                                recipe.fat,
                                recipe.imageKey,
                                if (recipe.isFeatured) 1 else 0,
                                if (recipe.isTrending) 1 else 0,
                                recipe.badgeText,
                                recipe.dietaryTagsJson,
                                recipe.ingredientsJson,
                                recipe.stepsJson,
                                if (recipe.isSaved) 1 else 0
                            )
                        )
                    }
            }
        }

        /**
         * Adds Phase 5B Batch 2 recipes to existing v3 installs using INSERT OR IGNORE, and
         * reclassifies Coconut Pilau Rice to African and Smoky Shakshuka to Middle Eastern,
         * preserving saved flags, pantry items, cooking history, and chat messages.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                SeedRecipes.all()
                    .filter { it.id in PHASE_5B_BATCH_2_IDS }
                    .forEach { recipe ->
                        insertRecipeOrIgnore(db, recipe)
                    }
                RECLASSIFIED_CUISINES.forEach { (id, cuisine) ->
                    db.execSQL(
                        "UPDATE recipes SET cuisine = ? WHERE id = ?",
                        arrayOf<Any>(cuisine, id)
                    )
                }
            }
        }

        /**
         * Removes invented star ratings from existing v4 installs by resetting rating to 0,
         * keeping saved flags, pantry items, cooking history, and chat messages intact.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE recipes SET rating = 0")
            }
        }

        /**
         * Adds chat_sessions and sessionId on chat_messages. Any existing messages are kept
         * together under a single session titled "Earlier chat". Empty installs get no empty session.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_sessions (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE chat_messages ADD COLUMN sessionId TEXT NOT NULL DEFAULT '$LEGACY_CHAT_SESSION_ID'"
                )
                db.query("SELECT COUNT(*), MIN(timestampMillis), MAX(timestampMillis) FROM chat_messages").use { cursor ->
                    if (cursor.moveToFirst()) {
                        val count = cursor.getInt(0)
                        if (count > 0 && !cursor.isNull(1) && !cursor.isNull(2)) {
                            val minTs = cursor.getLong(1)
                            val maxTs = cursor.getLong(2)
                            db.execSQL(
                                """
                                INSERT OR IGNORE INTO chat_sessions (
                                    id, title, createdAtMillis, updatedAtMillis
                                ) VALUES (?, ?, ?, ?)
                                """.trimIndent(),
                                arrayOf<Any>(
                                    LEGACY_CHAT_SESSION_ID,
                                    LEGACY_CHAT_SESSION_TITLE,
                                    minTs,
                                    maxTs
                                )
                            )
                        }
                    }
                }
            }
        }

        private fun insertRecipeOrIgnore(db: SupportSQLiteDatabase, recipe: RecipeEntity) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO recipes (
                    id, title, description, cuisine, regionTag, difficulty,
                    cookTimeMinutes, calories, rating, protein, carbs, fat,
                    imageKey, isFeatured, isTrending, badgeText,
                    dietaryTagsJson, ingredientsJson, stepsJson, isSaved
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    recipe.id,
                    recipe.title,
                    recipe.description,
                    recipe.cuisine,
                    recipe.regionTag,
                    recipe.difficulty,
                    recipe.cookTimeMinutes,
                    recipe.calories,
                    recipe.rating,
                    recipe.protein,
                    recipe.carbs,
                    recipe.fat,
                    recipe.imageKey,
                    if (recipe.isFeatured) 1 else 0,
                    if (recipe.isTrending) 1 else 0,
                    recipe.badgeText,
                    recipe.dietaryTagsJson,
                    recipe.ingredientsJson,
                    recipe.stepsJson,
                    if (recipe.isSaved) 1 else 0
                )
            )
        }

        fun getInstance(context: Context): CuisineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): CuisineDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                CuisineDatabase::class.java,
                "cuisine_offline.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val instance = getInstance(context)
                            seedIfNeeded(instance.cuisineDao())
                        }
                    }
                })
                .build()
        }

        suspend fun seedIfNeeded(dao: CuisineDao) {
            if (dao.getRecipeCount() == 0) {
                dao.insertRecipes(SeedRecipes.all())
            }
        }
    }
}
