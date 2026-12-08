package com.example.data.model

enum class UserRole(val displayLabel: String) {
  CUSTOMER("Customer"),
  BUSINESS_OWNER("Business Owner"),
  ADMIN("Administrator"),
}

enum class BusinessStatus(val displayLabel: String) {
  PENDING("Pending Approval"),
  APPROVED("Approved"),
  REJECTED("Rejected"),
  SUSPENDED("Suspended"),
}

enum class PlanType(
  val displayName: String,
  val priceInr: Int,
  val maxPhotos: Int,
  val features: List<String>,
) {
  FREE(
    displayName = "Free Plan",
    priceInr = 0,
    maxPhotos = 2,
    features = listOf(
      "Basic business listing",
      "Business contact information",
      "Basic category placement",
    ),
  ),
  PREMIUM(
    displayName = "Premium Plan",
    priceInr = 199,
    maxPhotos = 6,
    features = listOf(
      "Priority placement in search",
      "Up to 6 business photographs",
      "Premium business badge",
      "Basic listing statistics",
    ),
  ),
  FEATURED(
    displayName = "Featured Plan",
    priceInr = 499,
    maxPhotos = 12,
    features = listOf(
      "Featured placement on home screen",
      "Top priority visibility",
      "Featured business badge",
      "Enhanced listing statistics",
    ),
  ),
}

enum class SubscriptionStatus(val displayLabel: String) {
  PENDING_APPROVAL("Pending Admin Approval"),
  ACTIVE("Active"),
  REJECTED("Rejected"),
  EXPIRED("Expired"),
}

enum class ReportStatus(val displayLabel: String) {
  OPEN("Open"),
  RESOLVED("Resolved"),
  DISMISSED("Dismissed"),
}

enum class AppLanguage(val code: String, val nativeName: String, val shortLabel: String) {
  ENGLISH("en", "English", "EN"),
  HINDI("hi", "हिन्दी", "हिं"),
  MARATHI("mr", "मराठी", "मर"),
  KONKANI("kok", "कोंकणी", "कों"),
}

data class Testimonial(
  val id: String,
  val customerName: String,
  val location: String,
  val serviceUsed: String,
  val quote: String,
  val rating: Int,
)
