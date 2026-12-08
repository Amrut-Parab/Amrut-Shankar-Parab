package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminSettingsEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPagesScreen(
  pageKey: String,
  adminSettings: AdminSettingsEntity?,
  onBack: () -> Unit,
) {
  val (title, sections) = when (pageKey) {
    "contact" -> "Contact Us" to listOf(
      "Platform Support" to "Need help listing your business in Pernem, Mapusa, Panaji, Margao, or anywhere in Goa? Reach our administrator support desk directly.",
      "Support Phone" to (adminSettings?.supportPhone ?: "+91 832 000 0000"),
      "Support Email" to (adminSettings?.supportEmail ?: "support@goaservices.in"),
      "Launch Coverage" to "Initial focus in Pernem & North Goa, expanding across every town and village in North Goa and South Goa.",
    )
    "privacy" -> "Privacy Policy" to listOf(
      "Information We Collect" to "We collect only the account details and business listing information you voluntarily submit (name, mobile, WhatsApp, email, and business location).",
      "Private Payment & Report Protection" to "Payment reference numbers, payment screenshots, and user report details are strictly restricted to the submitting owner and authorized administrators. They are never published publicly.",
      "Cloud Storage & Security" to "Accounts are authenticated via Google Sign-In and protected by Cloud Firestore role-based security rules so your private records remain accessible only to you and authorized administrators.",
    )
    "terms" -> "Terms & Conditions" to listOf(
      "Marketplace Disclaimer" to "GOA SERVICES is an independent local business discovery and listing platform. We are not the employer, contractor, or direct service provider.",
      "Listing Verification & Approval" to "All newly submitted business listings enter PENDING status and require Administrator approval before becoming publicly visible. Duplicate, misleading, or fraudulent listings may be suspended or removed.",
      "Paid Plans (INR)" to "Premium (₹199/month) and Featured (₹499/month) upgrades require manual payment verification by an administrator before activation.",
    )
    else -> "About GOA SERVICES" to listOf(
      "Our Mission" to "Find Local Services. Connect. Get Work Done. GOA SERVICES connects residents and visitors across Goa with trusted local technicians, shops, hotels, restaurants, and professionals.",
      "Goa Coverage" to "Starting with Pernem, Arambol, Morjim, Mandrem, Mapusa, Siolim, Anjuna, Assagao, Calangute, Candolim, Panaji, Porvorim, Bicholim, Vasco, Margao, Ponda, and Canacona.",
      "Languages" to "Designed to be simple for everyone in English, Hindi, Marathi, and Konkani.",
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(title) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        sections.forEach { (heading, body) ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.height(6.dp))
              Text(body, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
  }
}
