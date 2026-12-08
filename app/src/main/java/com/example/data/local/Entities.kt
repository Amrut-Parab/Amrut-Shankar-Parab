package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val id: String,
  val name: String,
  val email: String,
  val phone: String,
  val role: String, // CUSTOMER, BUSINESS_OWNER, ADMIN
  val preferredLanguage: String = "en",
  val passwordHash: String,
  val passwordSalt: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "businesses")
data class BusinessEntity(
  @PrimaryKey val id: String,
  val ownerUserId: String,
  val businessName: String,
  val ownerName: String,
  val mobileNumber: String,
  val whatsappNumber: String,
  val email: String,
  val categoryId: String,
  val categoryName: String,
  val serviceDescription: String,
  val address: String,
  val village: String,
  val town: String,
  val district: String, // North Goa, South Goa
  val pinCode: String,
  val googleMapsLink: String,
  val photoUris: String, // pipe-separated URIs or drawable: keys
  val workingHours: String,
  val yearsOfExperience: Int,
  val status: String, // PENDING, APPROVED, REJECTED, SUSPENDED
  val planType: String = "FREE", // FREE, PREMIUM, FEATURED
  val isFeatured: Boolean = false,
  val isVerified: Boolean = false,
  val isDemo: Boolean = false,
  val viewsCount: Int = 0,
  val callClicks: Int = 0,
  val whatsappClicks: Int = 0,
  val averageRating: Double = 0.0,
  val reviewCount: Int = 0,
  val subscriptionExpiresAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class CategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val iconKey: String,
  val sortOrder: Int,
  val isActive: Boolean = true,
)

@Entity(tableName = "locations")
data class LocationEntity(
  @PrimaryKey val id: String,
  val district: String, // North Goa or South Goa
  val town: String,
  val village: String,
  val isActive: Boolean = true,
)

@Entity(tableName = "reviews")
data class ReviewEntity(
  @PrimaryKey val id: String,
  val businessId: String,
  val userId: String,
  val userName: String,
  val rating: Int,
  val comment: String,
  val serviceDate: String,
  val isHidden: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favourites", primaryKeys = ["userId", "businessId"])
data class FavouriteEntity(
  val userId: String,
  val businessId: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reports")
data class ReportEntity(
  @PrimaryKey val id: String,
  val businessId: String,
  val businessName: String,
  val reporterUserId: String,
  val reporterName: String,
  val reason: String,
  val details: String,
  val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
  @PrimaryKey val id: String,
  val businessId: String,
  val businessName: String,
  val ownerUserId: String,
  val planType: String, // PREMIUM, FEATURED
  val amountInr: Int,
  val paymentReference: String,
  val proofImageUri: String,
  val status: String = "PENDING_APPROVAL", // PENDING_APPROVAL, ACTIVE, REJECTED, EXPIRED
  val startsAt: Long? = null,
  val expiresAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
  @PrimaryKey val id: String = "singleton",
  val upiId: String,
  val bankAccountName: String,
  val bankAccountNumber: String,
  val ifscCode: String,
  val paymentInstructions: String,
  val adminClaimed: Boolean = false,
  val supportPhone: String,
  val supportEmail: String,
)
