package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirestoreGoaRepository
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SeedData
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import com.example.data.model.BusinessStatus
import com.example.data.model.PlanType
import com.example.data.model.ReportStatus
import com.example.data.model.UserRole
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowseFilterState(
  val query: String = "",
  val categoryId: String? = null,
  val district: String? = null,
  val town: String? = null,
  val village: String? = null,
  val verifiedOnly: Boolean = false,
)

class MainViewModel(
  private val repository: FirestoreGoaRepository,
  private val currentUserId: String,
  private val firebaseUser: FirebaseUser,
) : ViewModel() {

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  private fun <T> Flow<T>.safeStateIn(initial: T, label: String): StateFlow<T> =
    this.catch { error ->
      val fsErr = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (fsErr == null && error is CancellationException) throw error
      val root = fsErr ?: error
      Log.w(TAG, "Error observing $label", root)
      _feedbackMessage.value = root.localizedMessage ?: "Unable to sync $label"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), initial)

  val currentUser: StateFlow<UserEntity?> = repository.observeUser(currentUserId)
    .safeStateIn(null, "profile")

  val language: StateFlow<String> = repository.languageFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "en")

  val approvedBusinesses: StateFlow<List<BusinessEntity>> =
    repository.observeApprovedBusinesses(currentUserId)
      .safeStateIn(SeedData.demoBusinesses, "businesses")

  val categories: StateFlow<List<CategoryEntity>> =
    repository.observeActiveCategories(currentUserId)
      .safeStateIn(SeedData.categories, "categories")

  val locations: StateFlow<List<LocationEntity>> =
    repository.observeActiveLocations(currentUserId)
      .safeStateIn(SeedData.locations, "locations")

  val favouriteIds: StateFlow<Set<String>> =
    repository.observeFavouriteIds(currentUserId)
      .map { it.toSet() }
      .safeStateIn(emptySet(), "favourites")

  val adminSettings: StateFlow<AdminSettingsEntity?> =
    repository.observeAdminSettings(currentUserId)
      .safeStateIn(SeedData.defaultAdminSettings.copy(adminClaimed = true), "settings")

  val ownedBusinesses: StateFlow<List<BusinessEntity>> =
    repository.observeOwnedBusinesses(currentUserId)
      .safeStateIn(emptyList(), "my businesses")

  val ownedSubscriptions: StateFlow<List<SubscriptionEntity>> =
    repository.observeOwnedSubscriptions(currentUserId)
      .safeStateIn(emptyList(), "my subscriptions")

  @OptIn(ExperimentalCoroutinesApi::class)
  private val isAdminFlow: Flow<Boolean> = currentUser.map { it?.role == UserRole.ADMIN.name }

  @OptIn(ExperimentalCoroutinesApi::class)
  val allBusinesses: StateFlow<List<BusinessEntity>> = isAdminFlow
    .flatMapLatest { isAdmin -> repository.observeAllBusinessesForAdmin(isAdmin) }
    .safeStateIn(emptyList(), "all businesses")

  @OptIn(ExperimentalCoroutinesApi::class)
  val allReports: StateFlow<List<ReportEntity>> = isAdminFlow
    .flatMapLatest { isAdmin -> repository.observeAllReportsForAdmin(isAdmin) }
    .safeStateIn(emptyList(), "reports")

  @OptIn(ExperimentalCoroutinesApi::class)
  val allReviews: StateFlow<List<ReviewEntity>> = isAdminFlow
    .flatMapLatest { isAdmin -> repository.observeAllReviewsForAdmin(isAdmin) }
    .safeStateIn(emptyList(), "reviews")

  @OptIn(ExperimentalCoroutinesApi::class)
  val allSubscriptions: StateFlow<List<SubscriptionEntity>> = isAdminFlow
    .flatMapLatest { isAdmin -> repository.observeAllSubscriptionsForAdmin(isAdmin) }
    .safeStateIn(emptyList(), "subscriptions")

  val allCategories: StateFlow<List<CategoryEntity>> = categories

  private val _filterState = MutableStateFlow(BrowseFilterState())
  val filterState: StateFlow<BrowseFilterState> = _filterState.asStateFlow()

  val filteredBusinesses: StateFlow<List<BusinessEntity>> = combine(
    approvedBusinesses,
    _filterState,
  ) { list, filter ->
    val q = filter.query.trim().lowercase()
    list.filter { biz ->
      val matchesQuery = q.isEmpty() ||
        biz.businessName.lowercase().contains(q) ||
        biz.categoryName.lowercase().contains(q) ||
        biz.serviceDescription.lowercase().contains(q) ||
        biz.village.lowercase().contains(q) ||
        biz.town.lowercase().contains(q)
      val matchesCategory = filter.categoryId == null || biz.categoryId == filter.categoryId
      val matchesDistrict = filter.district == null || biz.district == filter.district
      val matchesTown = filter.town == null || biz.town == filter.town
      val matchesVillage = filter.village == null || biz.village == filter.village
      val matchesVerified = !filter.verifiedOnly || biz.isVerified
      matchesQuery && matchesCategory && matchesDistrict && matchesTown && matchesVillage && matchesVerified
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

  init {
    viewModelScope.launch {
      repository.ensureUserProfile(firebaseUser)
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to load profile" }
    }
  }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun showMessage(msg: String) {
    _feedbackMessage.value = msg
  }

  fun setLanguage(code: String) {
    viewModelScope.launch { repository.setLanguage(code, currentUserId) }
  }

  fun updateSearchQuery(query: String) {
    _filterState.update { it.copy(query = query) }
  }

  fun updateCategoryFilter(categoryId: String?) {
    _filterState.update { it.copy(categoryId = categoryId) }
  }

  fun updateDistrictFilter(district: String?) {
    _filterState.update { it.copy(district = district, town = null, village = null) }
  }

  fun updateTownFilter(town: String?) {
    _filterState.update { it.copy(town = town, village = null) }
  }

  fun updateVillageFilter(village: String?) {
    _filterState.update { it.copy(village = village) }
  }

  fun toggleVerifiedOnly() {
    _filterState.update { it.copy(verifiedOnly = !it.verifiedOnly) }
  }

  fun clearFilters() {
    _filterState.value = BrowseFilterState()
  }

  fun observeBusiness(businessId: String): Flow<BusinessEntity?> =
    repository.observeBusinessById(businessId).catch { error ->
      val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fsErr == null && error is CancellationException) throw error
      emit(null)
    }

  fun observeReviews(businessId: String): Flow<List<ReviewEntity>> =
    repository.observeReviewsForBusiness(businessId).catch { error ->
      val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
      if (fsErr == null && error is CancellationException) throw error
      emit(emptyList())
    }

  fun recordView(businessId: String) {
    viewModelScope.launch { repository.recordEngagement(businessId, "viewsCount") }
  }

  fun recordCall(businessId: String) {
    viewModelScope.launch { repository.recordEngagement(businessId, "callClicks") }
  }

  fun recordWhatsapp(businessId: String) {
    viewModelScope.launch { repository.recordEngagement(businessId, "whatsappClicks") }
  }

  fun toggleFavourite(businessId: String) {
    viewModelScope.launch {
      repository.toggleFavourite(businessId)
        .onSuccess { saved ->
          _feedbackMessage.value = if (saved) "Saved to favourites" else "Removed from favourites"
        }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update favourites" }
    }
  }

  suspend fun updateProfile(name: String, phone: String, role: UserRole): Result<Unit> =
    repository.updateUserProfile(currentUserId, name, phone, role)

  suspend fun submitBusiness(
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
  ): Result<BusinessEntity> = repository.submitBusinessRegistration(
    businessName = businessName,
    ownerName = ownerName,
    mobileNumber = mobileNumber,
    whatsappNumber = whatsappNumber,
    email = email,
    category = category,
    serviceDescription = serviceDescription,
    address = address,
    village = village,
    town = town,
    district = district,
    pinCode = pinCode,
    googleMapsLink = googleMapsLink,
    photoUris = photoUris,
    workingHours = workingHours,
    yearsOfExperience = yearsOfExperience,
  )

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
  ): Result<Unit> = repository.updateOwnedBusiness(
    existing = existing,
    businessName = businessName,
    serviceDescription = serviceDescription,
    address = address,
    mobileNumber = mobileNumber,
    whatsappNumber = whatsappNumber,
    workingHours = workingHours,
    googleMapsLink = googleMapsLink,
    photoUris = photoUris,
  )

  suspend fun submitReview(
    businessId: String,
    rating: Int,
    comment: String,
    serviceDate: String,
  ): Result<Unit> {
    val user = currentUser.value
      ?: return Result.failure(IllegalStateException("Loading profile, please try again."))
    return repository.submitReview(user, businessId, rating, comment, serviceDate)
  }

  suspend fun submitReport(
    business: BusinessEntity,
    reason: String,
    details: String,
  ): Result<Unit> {
    val user = currentUser.value
      ?: return Result.failure(IllegalStateException("Loading profile, please try again."))
    return repository.submitReport(user, business, reason, details)
  }

  suspend fun submitSubscriptionRequest(
    business: BusinessEntity,
    planType: PlanType,
    paymentReference: String,
    proofImageUri: String,
  ): Result<Unit> = repository.submitSubscriptionRequest(business, planType, paymentReference, proofImageUri)

  fun adminUpdateBusiness(
    business: BusinessEntity,
    status: BusinessStatus,
    verified: Boolean,
    featured: Boolean,
  ) {
    viewModelScope.launch {
      repository.adminUpdateBusinessStatus(business, status, verified, featured)
        .onSuccess { _feedbackMessage.value = "Updated ${business.businessName}" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Update failed" }
    }
  }

  fun adminDeleteBusiness(business: BusinessEntity) {
    viewModelScope.launch {
      repository.adminDeleteBusiness(business.id)
        .onSuccess { _feedbackMessage.value = "Deleted ${business.businessName}" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Delete failed" }
    }
  }

  fun adminHandleSubscription(subscription: SubscriptionEntity, approve: Boolean) {
    viewModelScope.launch {
      repository.adminApproveSubscription(subscription, approve)
        .onSuccess {
          _feedbackMessage.value = if (approve) "Subscription activated" else "Subscription rejected"
        }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  fun adminAddLocation(district: String, town: String, village: String) {
    viewModelScope.launch {
      repository.adminAddLocation(district, town, village)
        .onSuccess { _feedbackMessage.value = "Added $village, $town ($district)" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  fun adminAddCategory(name: String) {
    viewModelScope.launch {
      repository.adminAddCategory(name)
        .onSuccess { _feedbackMessage.value = "Category '$name' added" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  fun adminUpdateReportStatus(reportId: String, status: ReportStatus) {
    viewModelScope.launch {
      repository.adminUpdateReportStatus(reportId, status)
        .onSuccess { _feedbackMessage.value = "Report marked ${status.displayLabel}" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  fun adminToggleReviewHidden(review: ReviewEntity) {
    viewModelScope.launch {
      repository.adminToggleReviewHidden(review)
        .onSuccess { _feedbackMessage.value = if (review.isHidden) "Review restored" else "Review hidden" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  fun adminSaveSettings(
    upiId: String,
    bankName: String,
    bankAccount: String,
    ifsc: String,
    instructions: String,
    supportPhone: String,
    supportEmail: String,
  ) {
    viewModelScope.launch {
      repository.adminUpdateSettings(upiId, bankName, bankAccount, ifsc, instructions, supportPhone, supportEmail)
        .onSuccess { _feedbackMessage.value = "Platform settings saved" }
        .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed" }
    }
  }

  private companion object {
    const val TAG = "MainViewModel"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
