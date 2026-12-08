package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BusinessEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.UserEntity
import com.example.ui.components.BusinessPhoto
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaDemoBg
import com.example.ui.theme.GoaDemoSlate
import com.example.ui.theme.GoaErrorBg
import com.example.ui.theme.GoaErrorRed
import com.example.ui.theme.GoaFeaturedBg
import com.example.ui.theme.GoaFeaturedGold
import com.example.ui.theme.GoaOutlineSubtle
import com.example.ui.theme.GoaVerifiedBg
import com.example.ui.theme.GoaVerifiedGreen
import com.example.ui.theme.GoaWhatsappGreen
import com.example.util.IntentHelpers
import com.example.util.LocalizedStrings
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BusinessDetailScreen(
  business: BusinessEntity?,
  reviews: List<ReviewEntity>,
  currentUser: UserEntity?,
  isFavourite: Boolean,
  strings: LocalizedStrings,
  onBack: () -> Unit,
  onRecordView: () -> Unit,
  onRecordCall: () -> Unit,
  onRecordWhatsapp: () -> Unit,
  onToggleFavourite: () -> Unit,
  onSubmitReview: suspend (rating: Int, comment: String, serviceDate: String) -> Result<Unit>,
  onSubmitReport: suspend (reason: String, details: String) -> Result<Unit>,
  onNeedAuth: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var showReviewDialog by remember { mutableStateOf(false) }
  var showReportDialog by remember { mutableStateOf(false) }

  LaunchedEffect(business?.id) {
    if (business != null) {
      onRecordView()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(business?.categoryName ?: "Business Details") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (business != null) {
            IconButton(
              onClick = onToggleFavourite,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavourite) strings.saved else strings.save,
                tint = if (isFavourite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (business == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    val photos = remember(business.photoUris) {
      business.photoUris.split("|").filter { it.isNotBlank() }.ifEmpty { listOf("") }
    }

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
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Photo Gallery
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(photos) { photo ->
              BusinessPhoto(
                photoKeyOrUri = photo,
                contentDescription = "${business.businessName} photo",
                modifier = Modifier
                  .size(width = 300.dp, height = 200.dp)
                  .clip(RoundedCornerShape(18.dp)),
              )
            }
          }
        }

        // Header & Badges
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (business.isDemo) StatusPill("DEMO LISTING", GoaDemoBg, GoaDemoSlate)
              if (business.isVerified) StatusPill("VERIFIED", GoaVerifiedBg, GoaVerifiedGreen, Icons.Rounded.Verified)
              if (business.isFeatured || business.planType == "FEATURED") {
                StatusPill("FEATURED", GoaFeaturedBg, GoaFeaturedGold, Icons.Rounded.WorkspacePremium)
              } else if (business.planType == "PREMIUM") {
                StatusPill("PREMIUM", GoaBlueContainer, GoaBluePrimary, Icons.Rounded.WorkspacePremium)
              }
              if (business.status != "APPROVED") {
                StatusPill(business.status, GoaErrorBg, GoaErrorRed)
              }
            }

            Text(
              text = business.businessName,
              style = MaterialTheme.typography.headlineMedium,
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = business.categoryName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              if (business.reviewCount > 0 || business.averageRating > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.Star, contentDescription = null, tint = GoaFeaturedGold, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = String.format(Locale.US, "%.1f (%d reviews)", business.averageRating, business.reviewCount),
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
              }
            }
          }
        }

        // Primary Contact Action Buttons
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                onRecordCall()
                IntentHelpers.openDialer(context, business.mobileNumber)
              },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("detail_call_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.callNow)
            }
            FilledTonalButton(
              onClick = {
                onRecordWhatsapp()
                IntentHelpers.openWhatsApp(context, business)
              },
              modifier = Modifier
                .weight(1.15f)
                .minimumInteractiveComponentSize()
                .testTag("detail_whatsapp_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = Color(0xFFDCFCE7),
                contentColor = GoaWhatsappGreen,
              ),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.whatsapp)
            }
            OutlinedButton(
              onClick = { IntentHelpers.openGoogleMaps(context, business) },
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("detail_directions_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text(strings.directions, maxLines = 1)
            }
          }
        }

        // Details Card
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GoaOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text("About This Service", style = MaterialTheme.typography.titleMedium)
              Text(business.serviceDescription, style = MaterialTheme.typography.bodyMedium)
              HorizontalDivider(color = GoaOutlineSubtle)
              DetailInfoRow(Icons.Rounded.Person, "Owner", business.ownerName)
              DetailInfoRow(Icons.Rounded.Call, "Phone / WhatsApp", "+91 ${business.mobileNumber}")
              DetailInfoRow(Icons.Rounded.Email, "Email", business.email)
              DetailInfoRow(Icons.Rounded.AccessTime, "Working Hours", business.workingHours)
              DetailInfoRow(Icons.Rounded.WorkHistory, "Experience", "${business.yearsOfExperience} years")
              DetailInfoRow(
                Icons.Rounded.LocationOn,
                "Address",
                "${business.address}, ${business.village}, ${business.town}, ${business.district} - ${business.pinCode}",
              )
            }
          }
        }

        // Reviews Section
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("${strings.reviewsTitle} (${reviews.size})", style = MaterialTheme.typography.titleLarge)
            FilledTonalButton(
              onClick = {
                if (currentUser == null) onNeedAuth() else showReviewDialog = true
              },
              modifier = Modifier.testTag("write_review_button"),
            ) {
              Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Write Review")
            }
          }
        }

        if (reviews.isEmpty()) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "No customer reviews yet. Share your experience after completing a service.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(reviews, key = { it.id }) { rev ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(rev.userName, style = MaterialTheme.typography.titleSmall)
                  Row {
                    repeat(rev.rating) {
                      Icon(Icons.Rounded.Star, contentDescription = null, tint = GoaFeaturedGold, modifier = Modifier.size(16.dp))
                    }
                  }
                }
                Spacer(Modifier.height(4.dp))
                Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Service date: ${rev.serviceDate}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Report Listing + Disclaimer
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = {
                if (currentUser == null) onNeedAuth() else showReportDialog = true
              },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = GoaErrorRed),
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("report_listing_button"),
            ) {
              Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Report Incorrect or Fraudulent Listing")
            }
            Text(
              text = stringResource(R.string.platform_disclaimer),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (showReviewDialog) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var serviceDate by remember { mutableStateOf("2026-12-08") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
      onDismissRequest = { showReviewDialog = false },
      title = { Text("Submit Genuine Review") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Tap stars to rate:", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { star ->
              IconButton(onClick = { rating = star }) {
                Icon(
                  imageVector = Icons.Rounded.Star,
                  contentDescription = "$star stars",
                  tint = if (star <= rating) GoaFeaturedGold else Color.LightGray,
                  modifier = Modifier.size(30.dp),
                )
              }
            }
          }
          OutlinedTextField(
            value = serviceDate,
            onValueChange = { serviceDate = it },
            label = { Text("Service Date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Your experience") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
          )
          errorMsg?.let { Text(it, color = GoaErrorRed, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(onClick = {
          scope.launch {
            onSubmitReview(rating, comment, serviceDate)
              .onSuccess {
                showReviewDialog = false
                onShowMessage("Thank you! Your review has been posted.")
              }
              .onFailure { errorMsg = it.message }
          }
        }) { Text("Post Review") }
      },
      dismissButton = {
        TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showReportDialog) {
    var reason by remember { mutableStateOf("Incorrect Phone / Address") }
    var details by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val reasons = listOf(
      "Incorrect Phone / Address",
      "Business Closed / Not Operating",
      "Suspected Fraud / Scam",
      "Wrong Category or Spam",
    )

    AlertDialog(
      onDismissRequest = { showReportDialog = false },
      title = { Text("Report Listing") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          reasons.forEach { option ->
            Surface(
              onClick = { reason = option },
              shape = RoundedCornerShape(10.dp),
              color = if (reason == option) GoaBlueContainer else MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = option,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
          OutlinedTextField(
            value = details,
            onValueChange = { details = it },
            label = { Text("Additional details (optional)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
          errorMsg?.let { Text(it, color = GoaErrorRed, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            scope.launch {
              onSubmitReport(reason, details)
                .onSuccess {
                  showReportDialog = false
                  onShowMessage("Report submitted to Administrator.")
                }
                .onFailure { errorMsg = it.message }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = GoaErrorRed),
        ) { Text("Submit Report") }
      },
      dismissButton = {
        TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun DetailInfoRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(icon, contentDescription = null, tint = GoaBluePrimary, modifier = Modifier.size(20.dp))
    Column {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.bodyMedium)
    }
  }
}
