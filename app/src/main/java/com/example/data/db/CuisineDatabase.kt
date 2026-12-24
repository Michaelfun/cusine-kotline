package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    version = 1,
    exportSchema = false
)
abstract class CuisineDatabase : RoomDatabase() {
    abstract fun cuisineDao(): CuisineDao

    companion object {
        @Volatile
        private var INSTANCE: CuisineDatabase? = null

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
                dao.insertPantryItem(PantryItemEntity("salt", "Salt"))
                dao.insertPantryItem(PantryItemEntity("tomato", "Tomato"))
                dao.insertCookedHistory(
                    CookedHistoryEntity(
                        recipeId = "ugali-choma",
                        recipeTitle = "Ugali Choma na Kachumbari",
                        imageKey = "ugali_choma",
                        cookTimeMinutes = 40,
                        calories = 520,
                        cookedAtMillis = System.currentTimeMillis() - 86_400_000L
                    )
                )
                dao.insertCookedHistory(
                    CookedHistoryEntity(
                        recipeId = "chapati",
                        recipeTitle = "Soft Layered East African Chapati",
                        imageKey = "chapati",
                        cookTimeMinutes = 18,
                        calories = 290,
                        cookedAtMillis = System.currentTimeMillis() - 172_800_000L
                    )
                )
            }
        }
    }
}
