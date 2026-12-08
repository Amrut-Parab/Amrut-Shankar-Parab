package com.example.data.repository

import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.FavouriteEntity
import com.example.data.local.GoaServicesDatabase
import com.example.data.local.LocationEntity
import com.example.data.local.ReportEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionPreferences
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import com.example.data.local.ReviewEntity
import com.example.data.model.BusinessStatus
import com.example.data.model.PlanType
import com.example.data.model.ReportStatus
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserRole
import com.example.data.security.SecurityValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class GoaServicesRepository(
  private val db: GoaServicesDatabase,
  private val prefs: SessionPreferences,
) {

  private val userDao = db.userDao()
  private val businessDao = db.businessDao()
  private val categoryDao = db.categoryDao()
  private val locationDao = db.locationDao()
  private val reviewDao = db.reviewDao()
  private val favouriteDao = db.favouriteDao()
  private val reportDao = db.reportDao()
  private val subscriptionDao = db.subscriptionDao()
  private val settingsDao = db.adminSettingsDao()

  suspend fun ensureSeeded() {
    GoaServicesDatabase.seedInitialData(db)
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  val currentUserFlow: Flow<UserEntity?> = prefs.loggedInUserIdFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(null) else userDao.observeById(uid)
  }

  val languageFlow: Flow<String> = prefs.languageFlow

  val approvedBusinessesFlow: Flow<List<BusinessEntity>> = businessDao.observeApprovedBusinesses()
  val allBusinessesFlow: Flow<List<BusinessEntity>> = businessDao.observeAllBusinesses()
  val activeCategoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeActiveCategories()
  val allCategoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeAllCategories()
  val activeLocationsFlow: Flow<List<LocationEntity>> = locationDao.observeActiveLocations()
  val allLocationsFlow: Flow<List<LocationEntity>> = locationDao.observeAllLocations()
  val allReportsFlow: Flow<List<ReportEntity>> = reportDao.observeAllReports()
  val allReviewsFlow: Flow<List<ReviewEntity>> = reviewDao.observeAllReviews()
  val allSubscriptionsFlow: Flow<List<SubscriptionEntity>> = subscriptionDao.observeAllSubscriptions()
  val adminSettingsFlow: Flow<AdminSettingsEntity?> = settingsDao.observeSettings()

  fun observeBusinessById(businessId: String): Flow<BusinessEntity?> =
    businessDao.observeById(businessId)

  fun observeReviewsForBusiness(businessId: String): Flow<List<ReviewEntity>> =
    reviewDao.observeVisibleForBusiness(businessId)

  fun observeOwnedBusinesses(ownerId: String): Flow<List<BusinessEntity>> =
    businessDao.observeByOwner(ownerId)

  fun observeOwnedSubscriptions(ownerId: String): Flow<List<SubscriptionEntity>> =
    subscriptionDao.observeByOwner(ownerId)

  @OptIn(ExperimentalCoroutinesApi::class)
  val favouriteBusinessIdsFlow: Flow<List<String>> = prefs.loggedInUserIdFlow.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(emptyList()) else favouriteDao.observeFavouriteIds(uid)
  }

  suspend fun setLanguage(code: String) {
    prefs.setLanguage(code)
    // Also update current user profile if signed in
    // (best-effort)
  }

  suspend fun registerUser(
    name: String,
    email: String,
    phone: String,
    password: String,
    requestedRole: UserRole,
  ): Result<UserEntity> {
    val cleanName = name.trim()
    val cleanEmail = email.trim().lowercase()
    val cleanPhone = SecurityValidator.normalizeIndianPhone(phone)

    if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name."))
    if (!SecurityValidator.isValidEmail(cleanEmail)) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    if (!SecurityValidator.isValidIndianMobile(cleanPhone)) {
      return Result.failure(IllegalArgumentException("Please enter a valid 10-digit Indian mobile number."))
    }
    SecurityValidator.validateStrongPassword(password)?.let {
      return Result.failure(IllegalArgumentException(it))
    }
    if (userDao.findByEmail(cleanEmail) != null) {
      return Result.failure(IllegalArgumentException("An account with this email already exists."))
    }

    // Strict RBAC enforcement: self-registration can NEVER elevate to ADMIN once claimed.
    val effectiveRole = if (requestedRole == UserRole.ADMIN) {
      val settings = settingsDao.getSettings()
      val adminCount = userDao.countAdmins()
      if (settings?.adminClaimed == true || adminCount > 0) {
        return Result.failure(SecurityException("Administrator role is already claimed. Self-promotion is not allowed."))
      }
      UserRole.ADMIN
    } else {
      requestedRole
    }

    val salt = SecurityValidator.generateSalt()
    val hash = SecurityValidator.hashPassword(password, salt)
    val user = UserEntity(
      id = "usr_${UUID.randomUUID().toString().take(12)}",
      name = cleanName,
      email = cleanEmail,
      phone = cleanPhone,
      role = effectiveRole.name,
      preferredLanguage = "en",
      passwordHash = hash,
      passwordSalt = salt,
    )
    userDao.insert(user)
    if (effectiveRole == UserRole.ADMIN) {
      if (settingsDao.getSettings() == null) {
        settingsDao.upsert(SeedData.defaultAdminSettings.copy(adminClaimed = true))
      } else {
        settingsDao.markAdminClaimed()
      }
    }
    prefs.setLoggedInUserId(user.id)
    return Result.success(user)
  }

  suspend fun loginUser(email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    if (!SecurityValidator.isValidEmail(cleanEmail)) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    val user = userDao.findByEmail(cleanEmail)
      ?: return Result.failure(IllegalArgumentException("No account found for this email."))
    if (!SecurityValidator.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
      return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
    }
    prefs.setLoggedInUserId(user.id)
    return Result.success(user)
  }

  suspend fun logout() {
    prefs.setLoggedInUserId(null)
  }

  suspend fun submitBusinessRegistration(
    ownerUser: UserEntity,
    businessName: String,
    ownerName: String,
    mobileNumber: String,
    whatsappNumber: String,
    email: String,
    category: CategoryEntity,
    serviceDescription: String,
    address: String,
    village: String,
    town: String,
    district: String,
    pinCode: String,
    googleMapsLink: String,
    photoUris: List<String>,
    workingHours: String,
    yearsOfExperience: Int,
  ): Result<BusinessEntity> {
    val cleanBusinessName = businessName.trim()
    val cleanOwnerName = ownerName.trim()
    val cleanMobile = SecurityValidator.normalizeIndianPhone(mobileNumber)
    val cleanWhatsapp = SecurityValidator.normalizeIndianPhone(whatsappNumber.ifBlank { mobileNumber })
    val cleanEmail = email.trim()

    if (cleanBusinessName.length < 3) {
      return Result.failure(IllegalArgumentException("Business name must be at least 3 characters."))
    }
    if (cleanOwnerName.length < 2) {
      return Result.failure(IllegalArgumentException("Owner name is required."))
    }
    if (!SecurityValidator.isValidIndianMobile(cleanMobile)) {
      return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number."))
    }
    if (!SecurityValidator.isValidIndianMobile(cleanWhatsapp)) {
      return Result.failure(IllegalArgumentException("Enter a valid 10-digit WhatsApp number."))
    }
    if (!SecurityValidator.isValidEmail(cleanEmail)) {
      return Result.failure(IllegalArgumentException("Enter a valid business email address."))
    }
    if (serviceDescription.trim().length < 15) {
      return Result.failure(IllegalArgumentException("Please describe your services (minimum 15 characters)."))
    }
    if (address.trim().length < 5) {
      return Result.failure(IllegalArgumentException("Please provide the complete address."))
    }
    if (village.isBlank() || town.isBlank() || district.isBlank()) {
      return Result.failure(IllegalArgumentException("Please select District, Town, and Village in Goa."))
    }
    if (!SecurityValidator.isValidPinCode(pinCode)) {
      return Result.failure(IllegalArgumentException("Enter a valid 6-digit Goa PIN code (e.g. 403512)."))
    }
    if (!SecurityValidator.isValidHttpUrl(googleMapsLink)) {
      return Result.failure(IllegalArgumentException("Google Maps link must start with https:// or http://."))
    }
    if (yearsOfExperience < 0 || yearsOfExperience > 80) {
      return Result.failure(IllegalArgumentException("Years of experience must be between 0 and 80."))
    }
    if (businessDao.countDuplicates(cleanMobile, cleanBusinessName) > 0) {
      return Result.failure(IllegalArgumentException("A listing with this business name and mobile number already exists."))
    }

    val entity = BusinessEntity(
      id = "biz_${UUID.randomUUID().toString().take(12)}",
      ownerUserId = ownerUser.id,
      businessName = cleanBusinessName,
      ownerName = cleanOwnerName,
      mobileNumber = cleanMobile,
      whatsappNumber = cleanWhatsapp,
      email = cleanEmail,
      categoryId = category.id,
      categoryName = category.name,
      serviceDescription = serviceDescription.trim(),
      address = address.trim(),
      village = village.trim(),
      town = town.trim(),
      district = district.trim(),
      pinCode = pinCode.trim(),
      googleMapsLink = googleMapsLink.trim().ifEmpty {
        "https://maps.google.com/?q=${village.trim()},${town.trim()},Goa"
      },
      photoUris = photoUris.take(PlanType.FREE.maxPhotos).joinToString("|"),
      workingHours = workingHours.trim().ifEmpty { "9:00 AM - 7:00 PM" },
      yearsOfExperience = yearsOfExperience,
      status = BusinessStatus.PENDING.name,
      planType = PlanType.FREE.name,
      isFeatured = false,
      isVerified = false,
      isDemo = false,
    )
    businessDao.insert(entity)
    return Result.success(entity)
  }

  suspend fun updateOwnedBusiness(
    actingUser: UserEntity,
    existing: BusinessEntity,
    businessName: String,
    serviceDescription: String,
    address: String,
    mobileNumber: String,
    whatsappNumber: String,
    workingHours: String,
    googleMapsLink: String,
    photoUris: List<String>,
  ): Result<Unit> {
    val isAdmin = actingUser.role == UserRole.ADMIN.name
    if (!isAdmin && existing.ownerUserId != actingUser.id) {
      return Result.failure(SecurityException("Only the business owner or an administrator can edit this listing."))
    }
    val cleanMobile = SecurityValidator.normalizeIndianPhone(mobileNumber)
    val cleanWhatsapp = SecurityValidator.normalizeIndianPhone(whatsappNumber)
    if (!SecurityValidator.isValidIndianMobile(cleanMobile) || !SecurityValidator.isValidIndianMobile(cleanWhatsapp)) {
      return Result.failure(IllegalArgumentException("Enter valid 10-digit mobile and WhatsApp numbers."))
    }
    if (!SecurityValidator.isValidHttpUrl(googleMapsLink)) {
      return Result.failure(IllegalArgumentException("Google Maps link must start with https:// or http://."))
    }
    val plan = PlanType.entries.firstOrNull { it.name == existing.planType } ?: PlanType.FREE
    businessDao.update(
      existing.copy(
        businessName = businessName.trim(),
        serviceDescription = serviceDescription.trim(),
        address = address.trim(),
        mobileNumber = cleanMobile,
        whatsappNumber = cleanWhatsapp,
        workingHours = workingHours.trim(),
        googleMapsLink = googleMapsLink.trim(),
        photoUris = photoUris.take(plan.maxPhotos).joinToString("|"),
        updatedAt = System.currentTimeMillis(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun recordView(businessId: String) {
    businessDao.incrementViews(businessId)
  }

  suspend fun recordCallClick(businessId: String) {
    businessDao.incrementCalls(businessId)
  }

  suspend fun recordWhatsappClick(businessId: String) {
    businessDao.incrementWhatsapp(businessId)
  }

  suspend fun toggleFavourite(userId: String, businessId: String): Boolean {
    val exists = favouriteDao.isFavourite(userId, businessId) > 0
    if (exists) {
      favouriteDao.delete(userId, businessId)
      return false
    } else {
      favouriteDao.insert(FavouriteEntity(userId = userId, businessId = businessId))
      return true
    }
  }

  suspend fun submitReview(
    user: UserEntity,
    businessId: String,
    rating: Int,
    comment: String,
    serviceDate: String,
  ): Result<Unit> {
    if (rating !in 1..5) {
      return Result.failure(IllegalArgumentException("Rating must be between 1 and 5 stars."))
    }
    if (comment.trim().length < 5) {
      return Result.failure(IllegalArgumentException("Please write a short review (at least 5 characters)."))
    }
    val review = ReviewEntity(
      id = "rev_${UUID.randomUUID().toString().take(12)}",
      businessId = businessId,
      userId = user.id,
      userName = user.name,
      rating = rating,
      comment = comment.trim(),
      serviceDate = serviceDate.trim().ifEmpty { "Recent service" },
    )
    reviewDao.insert(review)
    recalculateBusinessRating(businessId)
    return Result.success(Unit)
  }

  private suspend fun recalculateBusinessRating(businessId: String) {
    val visible = reviewDao.getVisibleForBusiness(businessId)
    if (visible.isEmpty()) {
      businessDao.updateRatingStats(businessId, 0.0, 0)
    } else {
      val avg = visible.map { it.rating }.average()
      businessDao.updateRatingStats(businessId, avg, visible.size)
    }
  }

  suspend fun submitReport(
    user: UserEntity,
    business: BusinessEntity,
    reason: String,
    details: String,
  ): Result<Unit> {
    if (reason.isBlank()) {
      return Result.failure(IllegalArgumentException("Please choose a reason for reporting."))
    }
    val report = ReportEntity(
      id = "rep_${UUID.randomUUID().toString().take(12)}",
      businessId = business.id,
      businessName = business.businessName,
      reporterUserId = user.id,
      reporterName = user.name,
      reason = reason.trim(),
      details = details.trim(),
    )
    reportDao.insert(report)
    return Result.success(Unit)
  }

  suspend fun submitSubscriptionRequest(
    owner: UserEntity,
    business: BusinessEntity,
    planType: PlanType,
    paymentReference: String,
    proofImageUri: String,
  ): Result<Unit> {
    if (business.ownerUserId != owner.id) {
      return Result.failure(SecurityException("You can only upgrade your own business listing."))
    }
    if (planType == PlanType.FREE) {
      return Result.failure(IllegalArgumentException("Select Premium or Featured plan to upgrade."))
    }
    if (paymentReference.trim().length < 6) {
      return Result.failure(IllegalArgumentException("Enter a valid UPI/Bank payment reference number (minimum 6 characters)."))
    }
    val sub = SubscriptionEntity(
      id = "sub_${UUID.randomUUID().toString().take(12)}",
      businessId = business.id,
      businessName = business.businessName,
      ownerUserId = owner.id,
      planType = planType.name,
      amountInr = planType.priceInr,
      paymentReference = paymentReference.trim(),
      proofImageUri = proofImageUri,
      status = SubscriptionStatus.PENDING_APPROVAL.name,
    )
    subscriptionDao.insert(sub)
    return Result.success(Unit)
  }

  // --- ADMIN FUNCTIONS (Strictly Role-Verified) ---

  private fun requireAdmin(user: UserEntity): Result<Unit> {
    return if (user.role == UserRole.ADMIN.name) {
      Result.success(Unit)
    } else {
      Result.failure(SecurityException("Unauthorized: Administrator access required."))
    }
  }

  suspend fun adminUpdateBusinessStatus(
    admin: UserEntity,
    business: BusinessEntity,
    newStatus: BusinessStatus,
    verified: Boolean = business.isVerified,
    featured: Boolean = business.isFeatured,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    businessDao.update(
      business.copy(
        status = newStatus.name,
        isVerified = verified,
        isFeatured = featured,
        updatedAt = System.currentTimeMillis(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun adminDeleteBusiness(admin: UserEntity, businessId: String): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    businessDao.deleteById(businessId)
    return Result.success(Unit)
  }

  suspend fun adminApproveSubscription(
    admin: UserEntity,
    subscription: SubscriptionEntity,
    approve: Boolean,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    val now = System.currentTimeMillis()
    val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
    if (approve) {
      val expires = now + thirtyDaysMs
      subscriptionDao.update(
        subscription.copy(
          status = SubscriptionStatus.ACTIVE.name,
          startsAt = now,
          expiresAt = expires,
        )
      )
      businessDao.getById(subscription.businessId)?.let { biz ->
        businessDao.update(
          biz.copy(
            planType = subscription.planType,
            isFeatured = subscription.planType == PlanType.FEATURED.name,
            subscriptionExpiresAt = expires,
            updatedAt = now,
          )
        )
      }
    } else {
      subscriptionDao.update(
        subscription.copy(status = SubscriptionStatus.REJECTED.name)
      )
    }
    return Result.success(Unit)
  }

  suspend fun adminAddLocation(
    admin: UserEntity,
    district: String,
    town: String,
    village: String,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    if (town.isBlank() || village.isBlank()) {
      return Result.failure(IllegalArgumentException("Town and village names are required."))
    }
    locationDao.insert(
      LocationEntity(
        id = "loc_${UUID.randomUUID().toString().take(8)}",
        district = district.trim(),
        town = town.trim(),
        village = village.trim(),
      )
    )
    return Result.success(Unit)
  }

  suspend fun adminAddCategory(admin: UserEntity, name: String): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    if (name.trim().length < 2) {
      return Result.failure(IllegalArgumentException("Category name is too short."))
    }
    categoryDao.insert(
      CategoryEntity(
        id = "cat_${UUID.randomUUID().toString().take(8)}",
        name = name.trim(),
        iconKey = "other",
        sortOrder = 50,
      )
    )
    return Result.success(Unit)
  }

  suspend fun adminUpdateReportStatus(
    admin: UserEntity,
    reportId: String,
    status: ReportStatus,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    reportDao.updateStatus(reportId, status.name)
    return Result.success(Unit)
  }

  suspend fun adminToggleReviewHidden(
    admin: UserEntity,
    review: ReviewEntity,
    hidden: Boolean,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    reviewDao.setHidden(review.id, hidden)
    recalculateBusinessRating(review.businessId)
    return Result.success(Unit)
  }

  suspend fun adminUpdateSettings(
    admin: UserEntity,
    upiId: String,
    bankName: String,
    bankAccount: String,
    ifsc: String,
    instructions: String,
    supportPhone: String,
    supportEmail: String,
  ): Result<Unit> {
    requireAdmin(admin).onFailure { return Result.failure(it) }
    val current = settingsDao.getSettings() ?: SeedData.defaultAdminSettings
    settingsDao.upsert(
      current.copy(
        upiId = upiId.trim(),
        bankAccountName = bankName.trim(),
        bankAccountNumber = bankAccount.trim(),
        ifscCode = ifsc.trim(),
        paymentInstructions = instructions.trim(),
        supportPhone = supportPhone.trim(),
        supportEmail = supportEmail.trim(),
      )
    )
    return Result.success(Unit)
  }
}
