package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.BusinessEntity
import com.example.data.security.SecurityValidator

object IntentHelpers {

  fun openDialer(context: Context, phoneNumber: String) {
    val clean = SecurityValidator.normalizeIndianPhone(phoneNumber)
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$clean"))
    runCatching { context.startActivity(intent) }
      .onFailure { Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show() }
  }

  fun openWhatsApp(context: Context, business: BusinessEntity) {
    val clean = SecurityValidator.normalizeIndianPhone(business.whatsappNumber.ifBlank { business.mobileNumber })
    val msg = Uri.encode("Hello ${business.businessName}, I found your listing on GOA SERVICES and would like to enquire about your service.")
    val url = "https://wa.me/91$clean?text=$msg"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
      .onFailure { Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show() }
  }

  fun openGoogleMaps(context: Context, business: BusinessEntity) {
    val rawUrl = business.googleMapsLink.trim()
    val safeUrl = if (rawUrl.startsWith("https://", ignoreCase = true) || rawUrl.startsWith("http://", ignoreCase = true)) {
      rawUrl
    } else {
      val query = Uri.encode("${business.businessName}, ${business.village}, ${business.town}, ${business.district}, Goa")
      "https://maps.google.com/?q=$query"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
    runCatching { context.startActivity(intent) }
      .onFailure { Toast.makeText(context, "Unable to open Google Maps", Toast.LENGTH_SHORT).show() }
  }
}
