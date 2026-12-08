package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsUser(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val email: String = "",
  val phone: String = "",
  val role: String = "CUSTOMER",
  val preferredLanguage: String = "en",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): UserEntity = UserEntity(
    id = userId.ifBlank { id },
    name = name,
    email = email,
    phone = phone,
    role = role,
    preferredLanguage = preferredLanguage,
    passwordHash = "",
    passwordSalt = "",
    createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
  )
}

@Keep
@IgnoreExtraProperties
data class FsBusiness(
  @DocumentId val id: String = "",
  val ownerUserId: String = "",
  val businessName: String = "",
  val ownerName: String = "",
  val mobileNumber: String = "",
  val whatsappNumber: String = "",
  val email: String = "",
  val categoryId: String = "",
  val categoryName: String = "",
  val serviceDescription: String = "",
  val address: String = "",
  val village: String = "",
  val town: String = "",
  val district: String = "North Goa",
  val pinCode: String = "",
  val googleMapsLink: String = "",
  val photoUris: String = "",
  val workingHours: String = "",
  val yearsOfExperience: Long = 0L,
  val status: String = "PENDING",
  val planType: String = "FREE",
  @get:PropertyName("isFeatured") @PropertyName("isFeatured") val isFeatured: Boolean = false,
  @get:PropertyName("isVerified") @PropertyName("isVerified") val isVerified: Boolean = false,
  @get:PropertyName("isDemo") @PropertyName("isDemo") val isDemo: Boolean = false,
  val viewsCount: Long = 0L,
  val callClicks: Long = 0L,
  val whatsappClicks: Long = 0L,
  val averageRating: Double = 0.0,
  val reviewCount: Long = 0L,
  val subscriptionExpiresAt: Long? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): BusinessEntity = BusinessEntity(
    id = id,
    ownerUserId = ownerUserId,
    businessName = businessName,
    ownerName = ownerName,
    mobileNumber = mobileNumber,
    whatsappNumber = whatsappNumber,
    email = email,
    categoryId = categoryId,
    categoryName = categoryName,
    serviceDescription = serviceDescription,
    address = address,
    village = village,
    town = town,
    district = district,
    pinCode = pinCode,
    googleMapsLink = googleMapsLink,
    photoUris = photoUris,
    workingHours = workingHours,
    yearsOfExperience = yearsOfExperience.toInt(),
    status = status,
    planType = planType,
    isFeatured = isFeatured,
    isVerified = isVerified,
    isDemo = isDemo,
    viewsCount = viewsCount.toInt(),
    callClicks = callClicks.toInt(),
    whatsappClicks = whatsappClicks.toInt(),
    averageRating = averageRating,
    reviewCount = reviewCount.toInt(),
    subscriptionExpiresAt = subscriptionExpiresAt,
    createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    updatedAt = updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
  )
}

@Keep
@IgnoreExtraProperties
data class FsCategory(
  @DocumentId val id: String = "",
  val name: String = "",
  val iconKey: String = "other",
  val sortOrder: Long = 0L,
  @get:PropertyName("isActive") @PropertyName("isActive") val isActive: Boolean = true,
) {
  fun toUiModel(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    sortOrder = sortOrder.toInt(),
    isActive = isActive,
  )
}

@Keep
@IgnoreExtraProperties
data class FsLocation(
  @DocumentId val id: String = "",
  val district: String = "North Goa",
  val town: String = "",
  val village: String = "",
  @get:PropertyName("isActive") @PropertyName("isActive") val isActive: Boolean = true,
) {
  fun toUiModel(): LocationEntity = LocationEntity(
    id = id,
    district = district,
    town = town,
    village = village,
    isActive = isActive,
  )
}

@Keep
@IgnoreExtraProperties
data class FsReview(
  @DocumentId val id: String = "",
  val businessId: String = "",
  val userId: String = "",
  val userName: String = "",
  val rating: Long = 5L,
  val comment: String = "",
  val serviceDate: String = "",
  @get:PropertyName("isHidden") @PropertyName("isHidden") val isHidden: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): ReviewEntity = ReviewEntity(
    id = id,
    businessId = businessId,
    userId = userId,
    userName = userName,
    rating = rating.toInt(),
    comment = comment,
    serviceDate = serviceDate,
    isHidden = isHidden,
    createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
  )
}

@Keep
@IgnoreExtraProperties
data class FsReport(
  @DocumentId val id: String = "",
  val businessId: String = "",
  val businessName: String = "",
  val reporterUserId: String = "",
  val reporterName: String = "",
  val reason: String = "",
  val details: String = "",
  val status: String = "OPEN",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): ReportEntity = ReportEntity(
    id = id,
    businessId = businessId,
    businessName = businessName,
    reporterUserId = reporterUserId,
    reporterName = reporterName,
    reason = reason,
    details = details,
    status = status,
    createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
  )
}

@Keep
@IgnoreExtraProperties
data class FsSubscription(
  @DocumentId val id: String = "",
  val businessId: String = "",
  val businessName: String = "",
  val ownerUserId: String = "",
  val planType: String = "PREMIUM",
  val amountInr: Long = 199L,
  val paymentReference: String = "",
  val proofImageUri: String = "",
  val status: String = "PENDING_APPROVAL",
  val startsAt: Long? = null,
  val expiresAt: Long? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): SubscriptionEntity = SubscriptionEntity(
    id = id,
    businessId = businessId,
    businessName = businessName,
    ownerUserId = ownerUserId,
    planType = planType,
    amountInr = amountInr.toInt(),
    paymentReference = paymentReference,
    proofImageUri = proofImageUri,
    status = status,
    startsAt = startsAt,
    expiresAt = expiresAt,
    createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
  )
}

@Keep
@IgnoreExtraProperties
data class FsAdminSettings(
  @DocumentId val id: String = "singleton",
  val upiId: String = "",
  val bankAccountName: String = "",
  val bankAccountNumber: String = "",
  val ifscCode: String = "",
  val paymentInstructions: String = "",
  val supportPhone: String = "",
  val supportEmail: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toUiModel(): AdminSettingsEntity = AdminSettingsEntity(
    id = id.ifBlank { "singleton" },
    upiId = upiId,
    bankAccountName = bankAccountName,
    bankAccountNumber = bankAccountNumber,
    ifscCode = ifscCode,
    paymentInstructions = paymentInstructions,
    adminClaimed = true,
    supportPhone = supportPhone,
    supportEmail = supportEmail,
  )
}

@Keep
@IgnoreExtraProperties
data class FsFavourite(
  @DocumentId val id: String = "",
  val userId: String = "",
  val businessId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

