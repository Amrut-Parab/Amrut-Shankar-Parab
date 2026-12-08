package com.example.data.local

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
    UserEntity::class,
    BusinessEntity::class,
    CategoryEntity::class,
    LocationEntity::class,
    ReviewEntity::class,
    FavouriteEntity::class,
    ReportEntity::class,
    SubscriptionEntity::class,
    AdminSettingsEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class GoaServicesDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun businessDao(): BusinessDao
  abstract fun categoryDao(): CategoryDao
  abstract fun locationDao(): LocationDao
  abstract fun reviewDao(): ReviewDao
  abstract fun favouriteDao(): FavouriteDao
  abstract fun reportDao(): ReportDao
  abstract fun subscriptionDao(): SubscriptionDao
  abstract fun adminSettingsDao(): AdminSettingsDao

  companion object {
    @Volatile
    private var INSTANCE: GoaServicesDatabase? = null

    fun getInstance(context: Context): GoaServicesDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
      }
    }

    private fun buildDatabase(appContext: Context): GoaServicesDatabase {
      return Room.databaseBuilder(
        appContext,
        GoaServicesDatabase::class.java,
        "goa_services.db",
      )
        .addCallback(object : Callback() {
          override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
              seedInitialData(getInstance(appContext))
            }
          }
        })
        .build()
    }

    suspend fun seedInitialData(db: GoaServicesDatabase) {
      db.categoryDao().insertAll(SeedData.categories)
      db.locationDao().insertAll(SeedData.locations)
      db.businessDao().insertAll(SeedData.demoBusinesses)
      SeedData.demoReviews.forEach { db.reviewDao().insert(it) }
      if (db.adminSettingsDao().getSettings() == null) {
        db.adminSettingsDao().upsert(SeedData.defaultAdminSettings)
      }
    }
  }
}
