package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionPreferences
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import com.example.data.model.BusinessStatus
import com.example.data.model.PlanType
import com.example.data.model.ReportStatus
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserRole
import com.example.data.security.SecurityValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreGoaRepository(
  private val db: FirebaseFirestore,
  private val prefs: SessionPreferences,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context, prefs: SessionPreferences) : this(
    db = FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
    prefs = prefs,
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  private fun isBootstrappedAdmin(user: FirebaseUser?): Boolean {
    return user != null && user.isEmailVerified && user.email.equals("amrutparabamrut@gmail.com", ignoreCase = true)
  }

  val languageFlow: Flow<String> = prefs.languageFlow

  suspend fun setLanguage(code: String, userId: String?) {
    prefs.setLanguage(code)
    if (!userId.isNullOrBlank()) {
      runCatching {
        db.collection("users").document(userId)
          .update(mapOf("preferredLanguage" to code, "updatedAt" to FieldValue.serverTimestamp()))
          .await()
      }.onFailure { e ->
        if (e is CancellationException) throw e
        handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
      }
    }
  }

  suspend fun ensureUserProfile(firebaseUser: FirebaseUser): Result<UserEntity> {
    val uid = firebaseUser.uid
    val path = "users/$uid"
    return try {
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      if (snap.exists()) {
        val existing = snap.toObject(FsUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        if (existing != null) {
          return Result.success(existing.toUiModel())
        }
      }
      val isAdmin = isBootstrappedAdmin(firebaseUser) ||
        runCatching { db.collection("admins").document(uid).get().await().exists() }.getOrDefault(false)
      val role = if (isAdmin) UserRole.ADMIN.name else UserRole.CUSTOMER.name
      val payload = mapOf(
        "userId" to uid,
        "name" to (firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Goa Services User"),
        "email" to (firebaseUser.email?.takeIf { it.isNotBlank() } ?: "$uid@goaservices.in"),
        "phone" to (firebaseUser.phoneNumber.orEmpty()),
        "role" to role,
        "preferredLanguage" to "en",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      if (isAdmin) {
        seedInitialFirestoreCatalogIfAdmin()
      }
      val fresh = docRef.get().await().toObject(FsUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success((fresh ?: FsUser(id = uid, userId = uid, role = role)).toUiModel())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun seedInitialFirestoreCatalogIfAdmin() {
    try {
      val existingCats = db.collection("categories").whereEqualTo("isActive", true).limit(1).get().await()
      if (existingCats.isEmpty) {
        val batch = db.batch()
        SeedData.categories.forEach { cat ->
          batch.set(
            db.collection("categories").document(cat.id),
            mapOf(
              "name" to cat.name,
              "iconKey" to cat.iconKey,
              "sortOrder" to cat.sortOrder,
              "isActive" to cat.isActive,
            ),
          )
        }
        SeedData.locations.forEach { loc ->
          batch.set(
            db.collection("locations").document(loc.id),
            mapOf(
              "district" to loc.district,
              "town" to loc.town,
              "village" to loc.village,
              "isActive" to loc.isActive,
            ),
          )
        }
        SeedData.demoBusinesses.forEach { biz ->
          batch.set(
            db.collection("businesses").document(biz.id),
            mapOf(
              "ownerUserId" to biz.ownerUserId,
              "businessName" to biz.businessName,
              "ownerName" to biz.ownerName,
              "mobileNumber" to biz.mobileNumber,
              "whatsappNumber" to biz.whatsappNumber,
              "email" to biz.email,
              "categoryId" to biz.categoryId,
              "categoryName" to biz.categoryName,
              "serviceDescription" to biz.serviceDescription,
              "address" to biz.address,
              "village" to biz.village,
              "town" to biz.town,
              "district" to biz.district,
              "pinCode" to biz.pinCode,
              "googleMapsLink" to biz.googleMapsLink,
              "photoUris" to biz.photoUris,
              "workingHours" to biz.workingHours,
              "yearsOfExperience" to biz.yearsOfExperience,
              "status" to biz.status,
              "planType" to biz.planType,
              "isFeatured" to biz.isFeatured,
              "isVerified" to biz.isVerified,
              "isDemo" to biz.isDemo,
              "viewsCount" to biz.viewsCount,
              "callClicks" to biz.callClicks,
              "whatsappClicks" to biz.whatsappClicks,
              "averageRating" to biz.averageRating,
              "reviewCount" to biz.reviewCount,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        SeedData.demoReviews.forEach { rev ->
          batch.set(
            db.collection("reviews").document(rev.id),
            mapOf(
              "businessId" to rev.businessId,
              "userId" to rev.userId,
              "userName" to rev.userName,
              "rating" to rev.rating,
              "comment" to rev.comment,
              "serviceDate" to rev.serviceDate,
              "isHidden" to rev.isHidden,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        val settings = SeedData.defaultAdminSettings
        batch.set(
          db.collection("adminSettings").document("singleton"),
          mapOf(
            "upiId" to settings.upiId,
            "bankAccountName" to settings.bankAccountName,
            "bankAccountNumber" to settings.bankAccountNumber,
            "ifscCode" to settings.ifscCode,
            "paymentInstructions" to settings.paymentInstructions,
            "supportPhone" to settings.supportPhone,
            "supportEmail" to settings.supportEmail,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        batch.commit().await()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "categories/seed")
    }
  }

  fun observeUser(uid: String): Flow<UserEntity?> {
    if (uid.isBlank()) return flowOf(null)
    val path = "users/$uid"
    return db.collection("users").document(uid)
      .snapshots()
      .map { snap ->
        snap.toObject(FsUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toUiModel()
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.GET, path)
        }
        throw error
      }
  }

  suspend fun updateUserProfile(uid: String, name: String, phone: String, role: UserRole): Result<Unit> {
    val path = "users/$uid"
    return try {
      val currentUid = requireUserId()
      check(currentUid == uid) { "Cannot update another user's profile." }
      val cleanRole = if (role == UserRole.ADMIN) UserRole.BUSINESS_OWNER else role
      val cleanPhone = if (phone.isBlank()) "" else SecurityValidator.normalizeIndianPhone(phone)
      if (cleanPhone.isNotBlank() && !SecurityValidator.isValidIndianMobile(cleanPhone)) {
        return Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number."))
      }
      db.collection("users").document(uid)
        .update(
          mapOf(
            "name" to name.trim().take(100),
            "phone" to cleanPhone,
            "role" to cleanRole.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  fun observeApprovedBusinesses(uid: String): Flow<List<BusinessEntity>> {
    if (uid.isBlank()) return flowOf(emptyList())
    val path = "businesses"
    return db.collection(path)
      .whereEqualTo("status", "APPROVED")
      .snapshots()
      .map { snap ->
        val remote = snap.toObjects(FsBusiness::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
        val list = if (remote.isEmpty()) SeedData.demoBusinesses else remote
        list.sortedWith(
          compareByDescending<BusinessEntity> { it.isFeatured }
            .thenByDescending {
              when (it.planType) {
                "FEATURED" -> 3
                "PREMIUM" -> 2
                else -> 1
              }
            }
            .thenByDescending { it.createdAt },
        )
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeOwnedBusinesses(ownerUid: String): Flow<List<BusinessEntity>> {
    if (ownerUid.isBlank()) return flowOf(emptyList())
    val path = "businesses"
    return db.collection(path)
      .whereEqualTo("ownerUserId", ownerUid)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsBusiness::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == ownerUid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeAllBusinessesForAdmin(isAdmin: Boolean): Flow<List<BusinessEntity>> {
    if (!isAdmin) return flowOf(emptyList())
    val path = "businesses"
    return db.collection(path)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsBusiness::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        throw error
      }
  }

  fun observeBusinessById(businessId: String): Flow<BusinessEntity?> {
    if (businessId.isBlank()) return flowOf(null)
    val path = "businesses/$businessId"
    return db.collection("businesses").document(businessId)
      .snapshots()
      .map { snap ->
        val remote = snap.toObject(FsBusiness::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toUiModel()
        remote ?: SeedData.demoBusinesses.firstOrNull { it.id == businessId }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
        throw error
      }
  }

  fun observeActiveCategories(uid: String): Flow<List<CategoryEntity>> {
    if (uid.isBlank()) return flowOf(emptyList())
    val path = "categories"
    return db.collection(path)
      .whereEqualTo("isActive", true)
      .snapshots()
      .map { snap ->
        val remote = snap.toObjects(FsCategory::class.java).map { it.toUiModel() }
        (if (remote.isEmpty()) SeedData.categories else remote).sortedBy { it.sortOrder }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeActiveLocations(uid: String): Flow<List<LocationEntity>> {
    if (uid.isBlank()) return flowOf(emptyList())
    val path = "locations"
    return db.collection(path)
      .whereEqualTo("isActive", true)
      .snapshots()
      .map { snap ->
        val remote = snap.toObjects(FsLocation::class.java).map { it.toUiModel() }
        (if (remote.isEmpty()) SeedData.locations else remote)
          .sortedWith(compareBy({ it.district }, { it.town }, { it.village }))
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeReviewsForBusiness(businessId: String): Flow<List<ReviewEntity>> {
    if (businessId.isBlank()) return flowOf(emptyList())
    val path = "reviews"
    return db.collection(path)
      .whereEqualTo("businessId", businessId)
      .whereEqualTo("isHidden", false)
      .snapshots()
      .map { snap ->
        val remote = snap.toObjects(FsReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
        val combined = if (remote.isEmpty()) {
          SeedData.demoReviews.filter { it.businessId == businessId }
        } else {
          remote
        }
        combined.sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        throw error
      }
  }

  fun observeFavouriteIds(uid: String): Flow<List<String>> {
    if (uid.isBlank()) return flowOf(emptyList())
    val path = "favourites"
    return db.collection(path)
      .whereEqualTo("userId", uid)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsFavourite::class.java).map { it.businessId }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeOwnedSubscriptions(ownerUid: String): Flow<List<SubscriptionEntity>> {
    if (ownerUid.isBlank()) return flowOf(emptyList())
    val path = "subscriptions"
    return db.collection(path)
      .whereEqualTo("ownerUserId", ownerUid)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == ownerUid) {
          handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeAllSubscriptionsForAdmin(isAdmin: Boolean): Flow<List<SubscriptionEntity>> {
    if (!isAdmin) return flowOf(emptyList())
    val path = "subscriptions"
    return db.collection(path)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        throw error
      }
  }

  fun observeAllReportsForAdmin(isAdmin: Boolean): Flow<List<ReportEntity>> {
    if (!isAdmin) return flowOf(emptyList())
    val path = "reports"
    return db.collection(path)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        throw error
      }
  }

  fun observeAllReviewsForAdmin(isAdmin: Boolean): Flow<List<ReviewEntity>> {
    if (!isAdmin) return flowOf(emptyList())
    val path = "reviews"
    return db.collection(path)
      .snapshots()
      .map { snap ->
        snap.toObjects(FsReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .map { it.toUiModel() }
          .sortedByDescending { it.createdAt }
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
        throw error
      }
  }

  fun observeAdminSettings(uid: String): Flow<AdminSettingsEntity?> {
    if (uid.isBlank()) return flowOf(null)
    val path = "adminSettings/singleton"
    return db.collection("adminSettings").document("singleton")
      .snapshots()
      .map { snap ->
        snap.toObject(FsAdminSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toUiModel()
          ?: SeedData.defaultAdminSettings.copy(adminClaimed = true)
      }
      .catch { error ->
        val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
          handleFirestoreError(fsErr ?: error, OperationType.GET, path)
        }
        throw error
      }
  }

  suspend fun submitBusinessRegistration(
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
    var path = "businesses"
    return try {
      val uid = requireUserId()
      val cleanBusinessName = businessName.trim().take(120)
      val cleanOwnerName = ownerName.trim().take(100)
      val cleanMobile = SecurityValidator.normalizeIndianPhone(mobileNumber)
      val cleanWhatsapp = SecurityValidator.normalizeIndianPhone(whatsappNumber.ifBlank { mobileNumber })
      val cleanEmail = email.trim().take(150)

      if (cleanBusinessName.length < 3 || cleanBusinessName.length > 120) {
        return Result.failure(IllegalArgumentException("Business name must be 3–120 characters."))
      }
      if (cleanOwnerName.length < 2) {
        return Result.failure(IllegalArgumentException("Owner name is required."))
      }
      if (!SecurityValidator.isValidIndianMobile(cleanMobile) || !SecurityValidator.isValidIndianMobile(cleanWhatsapp)) {
        return Result.failure(IllegalArgumentException("Enter valid 10-digit mobile and WhatsApp numbers."))
      }
      if (!SecurityValidator.isValidEmail(cleanEmail)) {
        return Result.failure(IllegalArgumentException("Enter a valid business email address."))
      }
      if (serviceDescription.trim().length < 15) {
        return Result.failure(IllegalArgumentException("Please describe your services (minimum 15 characters)."))
      }
      if (address.trim().length < 5) {
        return Result.failure(IllegalArgumentException("Please enter the complete address."))
      }
      if (village.isBlank() || town.isBlank() || district !in listOf("North Goa", "South Goa")) {
        return Result.failure(IllegalArgumentException("Select a valid District, Town, and Village in Goa."))
      }
      if (!SecurityValidator.isValidPinCode(pinCode)) {
        return Result.failure(IllegalArgumentException("Enter a valid 6-digit Goa PIN code."))
      }
      if (!SecurityValidator.isValidHttpUrl(googleMapsLink)) {
        return Result.failure(IllegalArgumentException("Google Maps link must start with https:// or http://."))
      }
      if (yearsOfExperience !in 0..80) {
        return Result.failure(IllegalArgumentException("Years of experience must be between 0 and 80."))
      }

      // Duplicate check scoped to owner's listings (allowed by rules)
      val ownerExisting = db.collection("businesses").whereEqualTo("ownerUserId", uid).get().await()
      val hasDuplicate = ownerExisting.toObjects(FsBusiness::class.java).any {
        it.mobileNumber == cleanMobile && it.businessName.equals(cleanBusinessName, ignoreCase = true) && it.status != "REJECTED"
      }
      if (hasDuplicate) {
        return Result.failure(IllegalArgumentException("You already have an active or pending listing with this name and mobile number."))
      }

      val docId = "biz_${UUID.randomUUID().toString().replace("-", "").take(16)}"
      path = "businesses/$docId"
      val maps = googleMapsLink.trim().ifEmpty {
        "https://maps.google.com/?q=${village.trim()},${town.trim()},Goa"
      }.take(500)
      val photos = photoUris.take(PlanType.FREE.maxPhotos).joinToString("|").take(3000)
      val rawHours = workingHours.trim().take(120)
      val hours = if (rawHours.length < 2) "9:00 AM - 7:00 PM" else rawHours

      val payload = mapOf(
        "ownerUserId" to uid,
        "businessName" to cleanBusinessName,
        "ownerName" to cleanOwnerName,
        "mobileNumber" to cleanMobile,
        "whatsappNumber" to cleanWhatsapp,
        "email" to cleanEmail,
        "categoryId" to category.id,
        "categoryName" to category.name.take(80),
        "serviceDescription" to serviceDescription.trim().take(2000),
        "address" to address.trim().take(300),
        "village" to village.trim().take(80),
        "town" to town.trim().take(80),
        "district" to district,
        "pinCode" to pinCode.trim(),
        "googleMapsLink" to maps,
        "photoUris" to photos,
        "workingHours" to hours,
        "yearsOfExperience" to yearsOfExperience,
        "status" to BusinessStatus.PENDING.name,
        "planType" to PlanType.FREE.name,
        "isFeatured" to false,
        "isVerified" to false,
        "isDemo" to false,
        "viewsCount" to 0,
        "callClicks" to 0,
        "whatsappClicks" to 0,
        "averageRating" to 0.0,
        "reviewCount" to 0,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      db.collection("businesses").document(docId).set(payload).await()
      Result.success(
        BusinessEntity(
          id = docId,
          ownerUserId = uid,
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
          district = district,
          pinCode = pinCode.trim(),
          googleMapsLink = maps,
          photoUris = photos,
          workingHours = hours,
          yearsOfExperience = yearsOfExperience,
          status = BusinessStatus.PENDING.name,
          planType = PlanType.FREE.name,
        ),
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateOwnedBusiness(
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
    val path = "businesses/${existing.id}"
    return try {
      val uid = requireUserId()
      val cleanBusinessName = businessName.trim().take(120)
      val cleanDesc = serviceDescription.trim().take(2000)
      val cleanAddress = address.trim().take(300)
      val cleanMobile = SecurityValidator.normalizeIndianPhone(mobileNumber)
      val cleanWhatsapp = SecurityValidator.normalizeIndianPhone(whatsappNumber)
      if (cleanBusinessName.length < 3) {
        return Result.failure(IllegalArgumentException("Business name must be at least 3 characters."))
      }
      if (cleanDesc.length < 15) {
        return Result.failure(IllegalArgumentException("Service description must be at least 15 characters."))
      }
      if (cleanAddress.length < 5) {
        return Result.failure(IllegalArgumentException("Address must be at least 5 characters."))
      }
      if (!SecurityValidator.isValidIndianMobile(cleanMobile) || !SecurityValidator.isValidIndianMobile(cleanWhatsapp)) {
        return Result.failure(IllegalArgumentException("Enter valid 10-digit mobile and WhatsApp numbers."))
      }
      if (!SecurityValidator.isValidHttpUrl(googleMapsLink)) {
        return Result.failure(IllegalArgumentException("Google Maps link must start with https:// or http://."))
      }
      val rawHours = workingHours.trim().take(120)
      val cleanHours = if (rawHours.length < 2) "9:00 AM - 7:00 PM" else rawHours
      val plan = PlanType.entries.firstOrNull { it.name == existing.planType } ?: PlanType.FREE
      db.collection("businesses").document(existing.id)
        .update(
          mapOf(
            "businessName" to cleanBusinessName,
            "serviceDescription" to cleanDesc,
            "address" to cleanAddress,
            "mobileNumber" to cleanMobile,
            "whatsappNumber" to cleanWhatsapp,
            "workingHours" to cleanHours,
            "googleMapsLink" to googleMapsLink.trim().take(500),
            "photoUris" to photoUris.take(plan.maxPhotos).joinToString("|").take(3000),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun recordEngagement(businessId: String, field: String) {
    val path = "businesses/$businessId"
    try {
      requireUserId()
      val snap = db.collection("businesses").document(businessId).get().await()
      if (snap.exists()) {
        db.collection("businesses").document(businessId)
          .update(field, FieldValue.increment(1))
          .await()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
    }
  }

  suspend fun toggleFavourite(businessId: String): Result<Boolean> {
    var path = "favourites"
    return try {
      val uid = requireUserId()
      val favId = "${uid}_$businessId"
      path = "favourites/$favId"
      val docRef = db.collection("favourites").document(favId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.delete().await()
        Result.success(false)
      } else {
        val bizSnap = db.collection("businesses").document(businessId).get().await()
        if (!bizSnap.exists()) {
          return Result.failure(IllegalStateException("Sample demo listing cannot be saved until initialized in Firestore by an administrator."))
        }
        docRef.set(
          mapOf(
            "userId" to uid,
            "businessId" to businessId,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
        Result.success(true)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun submitReview(
    user: UserEntity,
    businessId: String,
    rating: Int,
    comment: String,
    serviceDate: String,
  ): Result<Unit> {
    var path = "reviews"
    return try {
      val uid = requireUserId()
      if (rating !in 1..5) return Result.failure(IllegalArgumentException("Rating must be between 1 and 5."))
      if (comment.trim().length < 5) return Result.failure(IllegalArgumentException("Review must be at least 5 characters."))
      val bizSnap = db.collection("businesses").document(businessId).get().await()
      if (!bizSnap.exists()) {
        return Result.failure(IllegalStateException("Sample demo listing is preview-only until initialized in Firestore by an administrator."))
      }
      val revId = "rev_${UUID.randomUUID().toString().replace("-", "").take(14)}"
      path = "reviews/$revId"
      val cleanDate = serviceDate.trim().ifEmpty { "Recent service" }.take(40)
      db.collection("reviews").document(revId)
        .set(
          mapOf(
            "businessId" to businessId,
            "userId" to uid,
            "userName" to user.name.ifBlank { "Customer" }.take(100),
            "rating" to rating,
            "comment" to comment.trim().take(1000),
            "serviceDate" to (if (cleanDate.length < 4) "Recent service" else cleanDate),
            "isHidden" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      recalculateRatingInFirestore(businessId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  private suspend fun recalculateRatingInFirestore(businessId: String) {
    try {
      val visible = db.collection("reviews")
        .whereEqualTo("businessId", businessId)
        .whereEqualTo("isHidden", false)
        .get()
        .await()
        .toObjects(FsReview::class.java)
      if (visible.isNotEmpty()) {
        val avg = visible.map { it.rating }.average()
        db.collection("businesses").document(businessId)
          .update(mapOf("averageRating" to avg, "reviewCount" to visible.size))
          .await()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "businesses/$businessId")
    }
  }

  suspend fun submitReport(
    user: UserEntity,
    business: BusinessEntity,
    reason: String,
    details: String,
  ): Result<Unit> {
    var path = "reports"
    return try {
      val uid = requireUserId()
      if (reason.trim().length < 3) return Result.failure(IllegalArgumentException("Choose a report reason."))
      val bizSnap = db.collection("businesses").document(business.id).get().await()
      if (!bizSnap.exists()) {
        return Result.failure(IllegalStateException("Sample demo listing is preview-only until initialized in Firestore by an administrator."))
      }
      val repId = "rep_${UUID.randomUUID().toString().replace("-", "").take(14)}"
      path = "reports/$repId"
      db.collection("reports").document(repId)
        .set(
          mapOf(
            "businessId" to business.id,
            "businessName" to business.businessName.take(120),
            "reporterUserId" to uid,
            "reporterName" to user.name.ifBlank { "Customer" }.take(100),
            "reason" to reason.trim().take(150),
            "details" to details.trim().take(1000),
            "status" to ReportStatus.OPEN.name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitSubscriptionRequest(
    business: BusinessEntity,
    planType: PlanType,
    paymentReference: String,
    proofImageUri: String,
  ): Result<Unit> {
    var path = "subscriptions"
    return try {
      val uid = requireUserId()
      if (planType == PlanType.FREE) {
        return Result.failure(IllegalArgumentException("Select Premium or Featured plan."))
      }
      if (paymentReference.trim().length < 6) {
        return Result.failure(IllegalArgumentException("Enter a valid payment reference (minimum 6 characters)."))
      }
      val subId = "sub_${UUID.randomUUID().toString().replace("-", "").take(14)}"
      path = "subscriptions/$subId"
      db.collection("subscriptions").document(subId)
        .set(
          mapOf(
            "businessId" to business.id,
            "businessName" to business.businessName.take(120),
            "ownerUserId" to uid,
            "planType" to planType.name,
            "amountInr" to planType.priceInr,
            "paymentReference" to paymentReference.trim().take(120),
            "proofImageUri" to proofImageUri.take(500),
            "status" to SubscriptionStatus.PENDING_APPROVAL.name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  // --- ADMIN OPERATIONS ---

  suspend fun adminUpdateBusinessStatus(
    business: BusinessEntity,
    newStatus: BusinessStatus,
    verified: Boolean,
    featured: Boolean,
  ): Result<Unit> {
    val path = "businesses/${business.id}"
    return try {
      requireUserId()
      db.collection("businesses").document(business.id)
        .update(
          mapOf(
            "status" to newStatus.name,
            "isVerified" to verified,
            "isFeatured" to featured,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminDeleteBusiness(businessId: String): Result<Unit> {
    val path = "businesses/$businessId"
    return try {
      requireUserId()
      db.collection("businesses").document(businessId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun adminApproveSubscription(subscription: SubscriptionEntity, approve: Boolean): Result<Unit> {
    val path = "subscriptions/${subscription.id}"
    return try {
      requireUserId()
      val now = System.currentTimeMillis()
      val expires = now + 30L * 24L * 60L * 60L * 1000L
      if (approve) {
        db.collection("subscriptions").document(subscription.id)
          .update(
            mapOf(
              "status" to SubscriptionStatus.ACTIVE.name,
              "startsAt" to now,
              "expiresAt" to expires,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          .await()
        db.collection("businesses").document(subscription.businessId)
          .update(
            mapOf(
              "planType" to subscription.planType,
              "isFeatured" to (subscription.planType == PlanType.FEATURED.name),
              "subscriptionExpiresAt" to expires,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          .await()
      } else {
        db.collection("subscriptions").document(subscription.id)
          .update(
            mapOf(
              "status" to SubscriptionStatus.REJECTED.name,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminAddLocation(district: String, town: String, village: String): Result<Unit> {
    val id = "loc_${UUID.randomUUID().toString().replace("-", "").take(10)}"
    val path = "locations/$id"
    return try {
      requireUserId()
      if (town.isBlank() || village.isBlank()) {
        return Result.failure(IllegalArgumentException("Town and village names are required."))
      }
      db.collection("locations").document(id)
        .set(
          mapOf(
            "district" to district.trim(),
            "town" to town.trim(),
            "village" to village.trim(),
            "isActive" to true,
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminAddCategory(name: String): Result<Unit> {
    val id = "cat_${UUID.randomUUID().toString().replace("-", "").take(10)}"
    val path = "categories/$id"
    return try {
      requireUserId()
      if (name.trim().length < 2) {
        return Result.failure(IllegalArgumentException("Category name is too short."))
      }
      db.collection("categories").document(id)
        .set(
          mapOf(
            "name" to name.trim(),
            "iconKey" to "other",
            "sortOrder" to 50,
            "isActive" to true,
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminUpdateReportStatus(reportId: String, status: ReportStatus): Result<Unit> {
    val path = "reports/$reportId"
    return try {
      requireUserId()
      db.collection("reports").document(reportId)
        .update(mapOf("status" to status.name, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminToggleReviewHidden(review: ReviewEntity): Result<Unit> {
    val path = "reviews/${review.id}"
    return try {
      requireUserId()
      db.collection("reviews").document(review.id)
        .update(mapOf("isHidden" to !review.isHidden, "updatedAt" to FieldValue.serverTimestamp()))
        .await()
      recalculateRatingInFirestore(review.businessId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adminUpdateSettings(
    upiId: String,
    bankName: String,
    bankAccount: String,
    ifsc: String,
    instructions: String,
    supportPhone: String,
    supportEmail: String,
  ): Result<Unit> {
    val path = "adminSettings/singleton"
    return try {
      requireUserId()
      db.collection("adminSettings").document("singleton")
        .set(
          mapOf(
            "upiId" to upiId.trim().take(100),
            "bankAccountName" to bankName.trim().take(120),
            "bankAccountNumber" to bankAccount.trim().take(60),
            "ifscCode" to ifsc.trim().take(30),
            "paymentInstructions" to instructions.trim().take(1000),
            "supportPhone" to supportPhone.trim().take(30),
            "supportEmail" to supportEmail.trim().take(150),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }
}
