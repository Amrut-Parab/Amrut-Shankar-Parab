package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GoaServicesDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.BusinessStatus
import com.example.data.model.PlanType
import com.example.data.model.UserRole
import com.example.data.repository.GoaServicesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GoaServicesRepositoryTest {

  private lateinit var db: GoaServicesDatabase
  private lateinit var repo: GoaServicesRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, GoaServicesDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repo = GoaServicesRepository(db, SessionPreferences(context))
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `end to end registration, rbac admin lock, business approval, review, and premium upgrade`() = runTest {
    repo.ensureSeeded()
    val categories = repo.activeCategoriesFlow.first()
    val locations = repo.activeLocationsFlow.first()
    assertEquals(22, categories.size)
    assertTrue(locations.any { it.town == "Pernem" && it.village == "Arambol" })

    // Demo businesses are seeded and clearly marked as isDemo
    val initialApproved = repo.approvedBusinessesFlow.first()
    assertTrue(initialApproved.isNotEmpty())
    assertTrue(initialApproved.all { it.isDemo })

    // 1. First admin setup succeeds
    val admin = repo.registerUser(
      name = "Goa Admin",
      email = "admin@goaservices.in",
      phone = "9822001122",
      password = "AdminPass123",
      requestedRole = UserRole.ADMIN,
    ).getOrThrow()
    assertEquals(UserRole.ADMIN.name, admin.role)

    // 2. Second user trying to self-register as ADMIN is blocked
    val privilegeEscalation = repo.registerUser(
      name = "Attacker",
      email = "attacker@example.com",
      phone = "9822009999",
      password = "Attacker123",
      requestedRole = UserRole.ADMIN,
    )
    assertTrue(privilegeEscalation.isFailure)

    // 3. Business owner registers & submits a business (starts PENDING)
    val owner = repo.registerUser(
      name = "Suresh Naik",
      email = "suresh@pernemworks.in",
      phone = "9822112233",
      password = "OwnerPass123",
      requestedRole = UserRole.BUSINESS_OWNER,
    ).getOrThrow()

    val submitted = repo.submitBusinessRegistration(
      ownerUser = owner,
      businessName = "Pernem Quick Plumber",
      ownerName = "Suresh Naik",
      mobileNumber = "9822112233",
      whatsappNumber = "9822112233",
      email = "suresh@pernemworks.in",
      category = categories.first(),
      serviceDescription = "24x7 plumbing and pipeline maintenance across Pernem taluka.",
      address = "Near Pernem Bus Stand",
      village = "Pernem Town",
      town = "Pernem",
      district = "North Goa",
      pinCode = "403512",
      googleMapsLink = "https://maps.google.com/?q=Pernem,Goa",
      photoUris = emptyList(),
      workingHours = "8 AM - 8 PM",
      yearsOfExperience = 6,
    ).getOrThrow()

    assertEquals(BusinessStatus.PENDING.name, submitted.status)
    assertFalse(submitted.isDemo)
    assertFalse(repo.approvedBusinessesFlow.first().any { it.id == submitted.id })

    // 4. Non-admin cannot approve business
    val unauthorizedApprove = repo.adminUpdateBusinessStatus(
      admin = owner,
      business = submitted,
      newStatus = BusinessStatus.APPROVED,
      verified = true,
      featured = false,
    )
    assertTrue(unauthorizedApprove.isFailure)

    // 5. Admin approves business -> now visible to customers
    repo.adminUpdateBusinessStatus(
      admin = admin,
      business = submitted,
      newStatus = BusinessStatus.APPROVED,
      verified = true,
      featured = false,
    ).getOrThrow()

    val approvedNow = repo.approvedBusinessesFlow.first()
    assertTrue(approvedNow.any { it.id == submitted.id && !it.isDemo && it.isVerified })

    // 6. Customer submits review & toggles favourite
    val customer = repo.registerUser(
      name = "Anita Kamat",
      email = "anita@goa.in",
      phone = "9822334455",
      password = "Customer123",
      requestedRole = UserRole.CUSTOMER,
    ).getOrThrow()

    repo.submitReview(customer, submitted.id, 5, "Prompt and clean pipe repair!", "2026-12-07").getOrThrow()
    val updatedBiz = repo.observeBusinessById(submitted.id).first()!!
    assertEquals(1, updatedBiz.reviewCount)
    assertEquals(5.0, updatedBiz.averageRating, 0.01)

    assertTrue(repo.toggleFavourite(customer.id, submitted.id))
    assertTrue(repo.favouriteBusinessIdsFlow.first().contains(submitted.id))

    // 7. Owner submits manual ₹199 Premium payment -> Admin approves
    repo.submitSubscriptionRequest(
      owner = owner,
      business = updatedBiz,
      planType = PlanType.PREMIUM,
      paymentReference = "UTR403512998877",
      proofImageUri = "",
    ).getOrThrow()

    val pendingSub = repo.allSubscriptionsFlow.first().first()
    repo.adminApproveSubscription(admin, pendingSub, approve = true).getOrThrow()
    val upgradedBiz = repo.observeBusinessById(submitted.id).first()!!
    assertEquals(PlanType.PREMIUM.name, upgradedBiz.planType)
  }
}
