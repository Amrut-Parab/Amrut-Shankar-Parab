package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  fun observeById(id: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): UserEntity?

  @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
  suspend fun countAdmins(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(user: UserEntity)

  @Query("UPDATE users SET preferredLanguage = :langCode WHERE id = :userId")
  suspend fun updateLanguage(userId: String, langCode: String)
}

@Dao
interface BusinessDao {
  @Query("SELECT * FROM businesses WHERE status = 'APPROVED' ORDER BY isFeatured DESC, CASE planType WHEN 'FEATURED' THEN 3 WHEN 'PREMIUM' THEN 2 ELSE 1 END DESC, createdAt DESC")
  fun observeApprovedBusinesses(): Flow<List<BusinessEntity>>

  @Query("SELECT * FROM businesses ORDER BY createdAt DESC")
  fun observeAllBusinesses(): Flow<List<BusinessEntity>>

  @Query("SELECT * FROM businesses WHERE ownerUserId = :ownerUserId ORDER BY createdAt DESC")
  fun observeByOwner(ownerUserId: String): Flow<List<BusinessEntity>>

  @Query("SELECT * FROM businesses WHERE id = :businessId LIMIT 1")
  fun observeById(businessId: String): Flow<BusinessEntity?>

  @Query("SELECT * FROM businesses WHERE id = :businessId LIMIT 1")
  suspend fun getById(businessId: String): BusinessEntity?

  @Query("SELECT COUNT(*) FROM businesses WHERE mobileNumber = :mobile AND LOWER(businessName) = LOWER(:name) AND status != 'REJECTED'")
  suspend fun countDuplicates(mobile: String, name: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(businesses: List<BusinessEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(business: BusinessEntity)

  @Update
  suspend fun update(business: BusinessEntity)

  @Query("UPDATE businesses SET viewsCount = viewsCount + 1 WHERE id = :businessId")
  suspend fun incrementViews(businessId: String)

  @Query("UPDATE businesses SET callClicks = callClicks + 1 WHERE id = :businessId")
  suspend fun incrementCalls(businessId: String)

  @Query("UPDATE businesses SET whatsappClicks = whatsappClicks + 1 WHERE id = :businessId")
  suspend fun incrementWhatsapp(businessId: String)

  @Query("UPDATE businesses SET averageRating = :avg, reviewCount = :count WHERE id = :businessId")
  suspend fun updateRatingStats(businessId: String, avg: Double, count: Int)

  @Query("DELETE FROM businesses WHERE id = :businessId")
  suspend fun deleteById(businessId: String)
}

@Dao
interface CategoryDao {
  @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC")
  fun observeActiveCategories(): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
  fun observeAllCategories(): Flow<List<CategoryEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(categories: List<CategoryEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(category: CategoryEntity)

  @Query("UPDATE categories SET isActive = :active WHERE id = :id")
  suspend fun setActive(id: String, active: Boolean)
}

@Dao
interface LocationDao {
  @Query("SELECT * FROM locations WHERE isActive = 1 ORDER BY district ASC, town ASC, village ASC")
  fun observeActiveLocations(): Flow<List<LocationEntity>>

  @Query("SELECT * FROM locations ORDER BY district ASC, town ASC, village ASC")
  fun observeAllLocations(): Flow<List<LocationEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(locations: List<LocationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(location: LocationEntity)

  @Query("UPDATE locations SET isActive = :active WHERE id = :id")
  suspend fun setActive(id: String, active: Boolean)
}

@Dao
interface ReviewDao {
  @Query("SELECT * FROM reviews WHERE businessId = :businessId AND isHidden = 0 ORDER BY createdAt DESC")
  fun observeVisibleForBusiness(businessId: String): Flow<List<ReviewEntity>>

  @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
  fun observeAllReviews(): Flow<List<ReviewEntity>>

  @Query("SELECT * FROM reviews WHERE businessId = :businessId AND isHidden = 0")
  suspend fun getVisibleForBusiness(businessId: String): List<ReviewEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(review: ReviewEntity)

  @Query("UPDATE reviews SET isHidden = :hidden WHERE id = :reviewId")
  suspend fun setHidden(reviewId: String, hidden: Boolean)

  @Query("DELETE FROM reviews WHERE id = :reviewId")
  suspend fun deleteById(reviewId: String)
}

@Dao
interface FavouriteDao {
  @Query("SELECT businessId FROM favourites WHERE userId = :userId")
  fun observeFavouriteIds(userId: String): Flow<List<String>>

  @Query("SELECT COUNT(*) FROM favourites WHERE userId = :userId AND businessId = :businessId")
  suspend fun isFavourite(userId: String, businessId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(favourite: FavouriteEntity)

  @Query("DELETE FROM favourites WHERE userId = :userId AND businessId = :businessId")
  suspend fun delete(userId: String, businessId: String)
}

@Dao
interface ReportDao {
  @Query("SELECT * FROM reports ORDER BY createdAt DESC")
  fun observeAllReports(): Flow<List<ReportEntity>>

  @Query("SELECT * FROM reports WHERE reporterUserId = :userId ORDER BY createdAt DESC")
  fun observeByReporter(userId: String): Flow<List<ReportEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(report: ReportEntity)

  @Query("UPDATE reports SET status = :status WHERE id = :reportId")
  suspend fun updateStatus(reportId: String, status: String)
}

@Dao
interface SubscriptionDao {
  @Query("SELECT * FROM subscriptions WHERE ownerUserId = :ownerUserId ORDER BY createdAt DESC")
  fun observeByOwner(ownerUserId: String): Flow<List<SubscriptionEntity>>

  @Query("SELECT * FROM subscriptions ORDER BY createdAt DESC")
  fun observeAllSubscriptions(): Flow<List<SubscriptionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(subscription: SubscriptionEntity)

  @Update
  suspend fun update(subscription: SubscriptionEntity)
}

@Dao
interface AdminSettingsDao {
  @Query("SELECT * FROM admin_settings WHERE id = 'singleton' LIMIT 1")
  fun observeSettings(): Flow<AdminSettingsEntity?>

  @Query("SELECT * FROM admin_settings WHERE id = 'singleton' LIMIT 1")
  suspend fun getSettings(): AdminSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(settings: AdminSettingsEntity)

  @Query("UPDATE admin_settings SET adminClaimed = 1 WHERE id = 'singleton'")
  suspend fun markAdminClaimed()
}
