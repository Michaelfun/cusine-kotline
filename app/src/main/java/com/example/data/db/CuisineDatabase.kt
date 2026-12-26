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
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CuisineDatabase : RoomDatabase() {
    abstract fun cuisineDao(): CuisineDao

    companion object {
        @Volatile
        private var INSTANCE: CuisineDatabase? = null

        private val VEGAN_OIL_FIX_IDS = setOf("chapati", "ugali-rosti")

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
                .addMigrations(MIGRATION_1_2)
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
