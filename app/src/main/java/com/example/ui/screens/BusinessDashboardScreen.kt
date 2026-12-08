package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.model.PlanType
import com.example.data.security.SecurityValidator
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaErrorBg
import com.example.ui.theme.GoaErrorRed
import com.example.ui.theme.GoaFeaturedBg
import com.example.ui.theme.GoaFeaturedGold
import com.example.ui.theme.GoaOutlineSubtle
import com.example.ui.theme.GoaVerifiedBg
import com.example.ui.theme.GoaVerifiedGreen
import com.example.util.IntentHelpers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDashboardScreen(
  ownedBusinesses: List<BusinessEntity>,
  ownedSubscriptions: List<SubscriptionEntity>,
  adminSettings: AdminSettingsEntity?,
  onBack: () -> Unit,
  onRegisterNew: () -> Unit,
  onOpenBusinessDetail: (String) -> Unit,
  onUpdateBusiness: suspend (
    existing: BusinessEntity,
    businessName: String,
    serviceDescription: String,
    address: String,
    mobileNumber: String,
    whatsappNumber: String,
    workingHours: String,
    googleMapsLink: String,
    photoUris: List<String>,
  ) -> Result<Unit>,
  onSubmitSubscription: suspend (
    business: BusinessEntity,
    planType: PlanType,
    paymentReference: String,
    proofImageUri: String,
  ) -> Result<Unit>,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

  var editingBusiness by remember { mutableStateOf<BusinessEntity?>(null) }
  var upgradingBusiness by remember { mutableStateOf<BusinessEntity?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Business Dashboard") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = onRegisterNew) {
            Icon(Icons.Rounded.AddBusiness, contentDescription = "Register New Business")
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
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (ownedBusinesses.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("No Business Listings Yet", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Register your Goa shop, technician service, guest house, or restaurant to reach local customers.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onRegisterNew) {
                  Icon(Icons.Rounded.AddBusiness, contentDescription = null)
                  Spacer(Modifier.width(8.dp))
                  Text("Register Business")
                }
              }
            }
          }
        } else {
          items(ownedBusinesses, key = { it.id }) { biz ->
            val statusColors = when (biz.status) {
              "APPROVED" -> GoaVerifiedBg to GoaVerifiedGreen
              "PENDING" -> GoaFeaturedBg to GoaFeaturedGold
              else -> GoaErrorBg to GoaErrorRed
            }
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(biz.businessName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${biz.categoryName} • ${biz.village}, ${biz.town}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  StatusPill(biz.status, statusColors.first, statusColors.second)
                }

                // Statistics Row
                Surface(color = GoaBlueContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                  ) {
                    StatColumn("Views", "${biz.viewsCount}")
                    StatColumn("Calls", "${biz.callClicks}")
                    StatColumn("WhatsApp", "${biz.whatsappClicks}")
                    StatColumn("Rating", String.format(Locale.US, "%.1f", biz.averageRating))
                  }
                }

                // Plan & Expiry
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text("Current Plan: ${biz.planType}", style = MaterialTheme.typography.labelLarge, color = GoaBluePrimary)
                    biz.subscriptionExpiresAt?.let { exp ->
                      Text(
                        "Expires: ${dateFmt.format(Date(exp))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  TextButton(onClick = { onOpenBusinessDetail(biz.id) }) {
                    Text("View Profile")
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { editingBusiness = biz },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit & Photos")
                  }
                  Button(
                    onClick = { upgradingBusiness = biz },
                    modifier = Modifier.weight(1f).testTag("upgrade_plan_${biz.id}"),
                  ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upgrade Plan")
                  }
                }
              }
            }
          }
        }

        // Subscription Requests History
        if (ownedSubscriptions.isNotEmpty()) {
          item {
            Text("Subscription & Payment Requests", style = MaterialTheme.typography.titleLarge)
          }
          items(ownedSubscriptions, key = { it.id }) { sub ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("${sub.businessName} (${sub.planType})", style = MaterialTheme.typography.titleSmall)
                  Text("₹${sub.amountInr}/mo", style = MaterialTheme.typography.titleSmall, color = GoaBluePrimary)
                }
                Text("Ref: ${sub.paymentReference}", style = MaterialTheme.typography.bodySmall)
                Text(
                  text = "Status: ${sub.status.replace("_", " ")}",
                  style = MaterialTheme.typography.labelMedium,
                  color = when (sub.status) {
                    "ACTIVE" -> GoaVerifiedGreen
                    "REJECTED" -> GoaErrorRed
                    else -> GoaFeaturedGold
                  },
                )
              }
            }
          }
        }

        // Contact Administrator Card
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GoaOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = GoaBluePrimary)
                Text("Need Help? Contact Administrator", style = MaterialTheme.typography.titleSmall)
              }
              Text(
                "Support: ${adminSettings?.supportPhone ?: "+91 832 000 0000"} • ${adminSettings?.supportEmail ?: "support@goaservices.in"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(onClick = {
                IntentHelpers.openDialer(context, adminSettings?.supportPhone ?: "8320000000")
              }) {
                Text("Call Admin Support")
              }
            }
          }
        }
      }
    }
  }

  editingBusiness?.let { biz ->
    var name by remember { mutableStateOf(biz.businessName) }
    var desc by remember { mutableStateOf(biz.serviceDescription) }
    var addr by remember { mutableStateOf(biz.address) }
    var mobile by remember { mutableStateOf(biz.mobileNumber) }
    var wa by remember { mutableStateOf(biz.whatsappNumber) }
    var hours by remember { mutableStateOf(biz.workingHours) }
    var maps by remember { mutableStateOf(biz.googleMapsLink) }
    val photos = remember { mutableStateListOf(*biz.photoUris.split("|").filter { it.isNotBlank() }.toTypedArray()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val plan = PlanType.entries.firstOrNull { it.name == biz.planType } ?: PlanType.FREE

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        SecurityValidator.validatePickedImage(context, uri)
          .onSuccess {
            runCatching {
              context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (photos.size < plan.maxPhotos) {
              photos.add(uri.toString())
            } else {
              errorMsg = "${plan.displayName} allows up to ${plan.maxPhotos} photos."
            }
          }
          .onFailure { errorMsg = it.message }
      }
    }

    AlertDialog(
      onDismissRequest = { editingBusiness = null },
      title = { Text("Edit Business Details") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2)
          OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Address") }, singleLine = true)
          OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") }, singleLine = true)
          OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp") }, singleLine = true)
          OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Working Hours") }, singleLine = true)
          OutlinedTextField(value = maps, onValueChange = { maps = it }, label = { Text("Google Maps Link") }, singleLine = true)
          OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Photos (${photos.size}/${plan.maxPhotos})")
          }
          errorMsg?.let { Text(it, color = GoaErrorRed, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(onClick = {
          scope.launch {
            onUpdateBusiness(biz, name, desc, addr, mobile, wa, hours, maps, photos.toList())
              .onSuccess {
                editingBusiness = null
                onShowMessage("Business details updated")
              }
              .onFailure { errorMsg = it.message }
          }
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { editingBusiness = null }) { Text("Cancel") }
      },
    )
  }

  upgradingBusiness?.let { biz ->
    var selectedPlan by remember { mutableStateOf(PlanType.PREMIUM) }
    var refNumber by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val proofPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        SecurityValidator.validatePickedImage(context, uri)
          .onSuccess {
            runCatching {
              context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            proofUri = uri.toString()
          }
          .onFailure { errorMsg = it.message }
      }
    }

    AlertDialog(
      onDismissRequest = { upgradingBusiness = null },
      title = { Text("Upgrade Plan (INR)") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = selectedPlan == PlanType.PREMIUM,
              onClick = { selectedPlan = PlanType.PREMIUM },
              label = { Text("Premium ₹199") },
            )
            FilterChip(
              selected = selectedPlan == PlanType.FEATURED,
              onClick = { selectedPlan = PlanType.FEATURED },
              label = { Text("Featured ₹499") },
            )
          }
          selectedPlan.features.forEach { feat ->
            Text("• $feat", style = MaterialTheme.typography.bodySmall)
          }
          HorizontalDivider()
          Text("Manual Payment Instructions", style = MaterialTheme.typography.labelLarge)
          Text(
            "UPI ID: ${adminSettings?.upiId ?: "goaservices@upi"}\nBank: ${adminSettings?.bankAccountName ?: "GOA SERVICES"} (${adminSettings?.ifscCode ?: ""})",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            adminSettings?.paymentInstructions ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = refNumber,
            onValueChange = { refNumber = it },
            label = { Text("UPI / Bank UTR Reference *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("payment_ref_input"),
          )
          OutlinedButton(
            onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(if (proofUri.isBlank()) "Attach Payment Screenshot (Optional)" else "Screenshot Attached ✓")
          }
          errorMsg?.let { Text(it, color = GoaErrorRed, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(onClick = {
          scope.launch {
            onSubmitSubscription(biz, selectedPlan, refNumber, proofUri)
              .onSuccess {
                upgradingBusiness = null
                onShowMessage("Payment submitted for manual Administrator approval.")
              }
              .onFailure { errorMsg = it.message }
          }
        }) { Text("Submit for Approval") }
      },
      dismissButton = {
        TextButton(onClick = { upgradingBusiness = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun StatColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.titleMedium, color = GoaBluePrimary, fontWeight = FontWeight.Bold)
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}
