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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminSettingsEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import com.example.data.model.BusinessStatus
import com.example.data.model.ReportStatus
import com.example.data.model.UserRole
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
  currentUser: UserEntity?,
  allBusinesses: List<BusinessEntity>,
  allSubscriptions: List<SubscriptionEntity>,
  allLocations: List<LocationEntity>,
  allCategories: List<CategoryEntity>,
  allReports: List<ReportEntity>,
  allReviews: List<ReviewEntity>,
  adminSettings: AdminSettingsEntity?,
  onBack: () -> Unit,
  onUpdateBusiness: (BusinessEntity, BusinessStatus, Boolean, Boolean) -> Unit,
  onDeleteBusiness: (BusinessEntity) -> Unit,
  onHandleSubscription: (SubscriptionEntity, Boolean) -> Unit,
  onAddLocation: (district: String, town: String, village: String) -> Unit,
  onAddCategory: (name: String) -> Unit,
  onUpdateReportStatus: (reportId: String, ReportStatus) -> Unit,
  onToggleReviewHidden: (ReviewEntity) -> Unit,
  onSaveSettings: (
    upiId: String,
    bankName: String,
    bankAccount: String,
    ifsc: String,
    instructions: String,
    supportPhone: String,
    supportEmail: String,
  ) -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Administrator Dashboard") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { innerPadding ->
    if (currentUser?.role != UserRole.ADMIN.name) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoaErrorRed, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Unauthorized Access", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(6.dp))
        Text(
          "Only an authorized Goa Services Administrator can access this console.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Scaffold
    }

    val realCount = allBusinesses.count { !it.isDemo }
    val pendingCount = allBusinesses.count { it.status == "PENDING" }
    val openReportsCount = allReports.count { it.status == "OPEN" }
    val pendingSubsCount = allSubscriptions.count { it.status == "PENDING_APPROVAL" }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Businesses", "Payments", "Locations", "Reports", "Settings")

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 780.dp),
      ) {
        // Platform Stats Strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AdminStatCard("Real Biz", "$realCount", Modifier.weight(1f))
          AdminStatCard("Pending", "$pendingCount", Modifier.weight(1f))
          AdminStatCard("Payments", "$pendingSubsCount", Modifier.weight(1f))
          AdminStatCard("Reports", "$openReportsCount", Modifier.weight(1f))
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
          tabs.forEachIndexed { idx, title ->
            Tab(
              selected = selectedTab == idx,
              onClick = { selectedTab = idx },
              text = { Text(title) },
            )
          }
        }

        when (selectedTab) {
          // 1. Businesses Moderation
          0 -> {
            var filterStatus by remember { mutableStateOf("ALL") }
            val filtered = remember(allBusinesses, filterStatus) {
              when (filterStatus) {
                "PENDING" -> allBusinesses.filter { it.status == "PENDING" }
                "APPROVED" -> allBusinesses.filter { it.status == "APPROVED" }
                "SUSPENDED" -> allBusinesses.filter { it.status == "SUSPENDED" }
                else -> allBusinesses
              }
            }
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf("ALL", "PENDING", "APPROVED", "SUSPENDED").forEach { st ->
                    FilterChip(
                      selected = filterStatus == st,
                      onClick = { filterStatus = st },
                      label = { Text(st) },
                    )
                  }
                }
              }
              items(filtered, key = { it.id }) { biz ->
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, GoaOutlineSubtle),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(biz.businessName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${biz.categoryName} • ${biz.village}, ${biz.town} (${biz.district})", style = MaterialTheme.typography.bodySmall)
                        Text("Owner: ${biz.ownerName} • +91 ${biz.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                      if (biz.isDemo) StatusPill("DEMO", GoaDemoBg, GoaDemoSlate)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      StatusPill(
                        biz.status,
                        if (biz.status == "APPROVED") GoaVerifiedBg else GoaFeaturedBg,
                        if (biz.status == "APPROVED") GoaVerifiedGreen else GoaFeaturedGold,
                      )
                      if (biz.isVerified) StatusPill("VERIFIED", GoaVerifiedBg, GoaVerifiedGreen)
                      if (biz.isFeatured) StatusPill("FEATURED", GoaFeaturedBg, GoaFeaturedGold)
                    }
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      if (biz.status != "APPROVED") {
                        Button(
                          onClick = { onUpdateBusiness(biz, BusinessStatus.APPROVED, true, biz.isFeatured) },
                          modifier = Modifier.testTag("admin_approve_${biz.id}"),
                        ) { Text("Approve") }
                      }
                      if (biz.status == "PENDING") {
                        OutlinedButton(
                          onClick = { onUpdateBusiness(biz, BusinessStatus.REJECTED, false, false) },
                        ) { Text("Reject") }
                      }
                      if (biz.status == "APPROVED") {
                        OutlinedButton(
                          onClick = { onUpdateBusiness(biz, BusinessStatus.SUSPENDED, biz.isVerified, biz.isFeatured) },
                        ) { Text("Suspend") }
                      }
                      OutlinedButton(
                        onClick = {
                          val st = BusinessStatus.entries.firstOrNull { it.name == biz.status } ?: BusinessStatus.APPROVED
                          onUpdateBusiness(biz, st, !biz.isVerified, biz.isFeatured)
                        },
                      ) { Text(if (biz.isVerified) "Unverify" else "Verify") }
                      OutlinedButton(
                        onClick = {
                          val st = BusinessStatus.entries.firstOrNull { it.name == biz.status } ?: BusinessStatus.APPROVED
                          onUpdateBusiness(biz, st, biz.isVerified, !biz.isFeatured)
                        },
                      ) { Text(if (biz.isFeatured) "Unfeature" else "Feature") }
                      OutlinedButton(
                        onClick = { onDeleteBusiness(biz) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoaErrorRed),
                      ) { Text("Delete") }
                    }
                  }
                }
              }
            }
          }

          // 2. Payments & Subscriptions
          1 -> {
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              if (allSubscriptions.isEmpty()) {
                item { Text("No subscription payment requests yet.", style = MaterialTheme.typography.bodyMedium) }
              } else {
                items(allSubscriptions, key = { it.id }) { sub ->
                  Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoaOutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text("${sub.businessName} — ${sub.planType} (₹${sub.amountInr})", style = MaterialTheme.typography.titleSmall)
                      Text("Payment Ref: ${sub.paymentReference}", style = MaterialTheme.typography.bodySmall)
                      Text("Status: ${sub.status}", style = MaterialTheme.typography.labelMedium, color = GoaBluePrimary)
                      if (sub.status == "PENDING_APPROVAL") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                          Button(onClick = { onHandleSubscription(sub, true) }) { Text("Approve & Activate") }
                          OutlinedButton(
                            onClick = { onHandleSubscription(sub, false) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoaErrorRed),
                          ) { Text("Reject") }
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // 3. Locations & Categories
          2 -> {
            var newDistrict by remember { mutableStateOf("North Goa") }
            var newTown by remember { mutableStateOf("") }
            var newVillage by remember { mutableStateOf("") }
            var newCategory by remember { mutableStateOf("") }

            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              item {
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Goa Town / Village", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      FilterChip(selected = newDistrict == "North Goa", onClick = { newDistrict = "North Goa" }, label = { Text("North Goa") })
                      FilterChip(selected = newDistrict == "South Goa", onClick = { newDistrict = "South Goa" }, label = { Text("South Goa") })
                    }
                    OutlinedTextField(value = newTown, onValueChange = { newTown = it }, label = { Text("Town (e.g. Pernem, Mapusa)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newVillage, onValueChange = { newVillage = it }, label = { Text("Village / Locality") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                      onAddLocation(newDistrict, newTown, newVillage)
                      newTown = ""
                      newVillage = ""
                    }) { Text("Add Location") }
                  }
                }
              }
              item {
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Service Category (${allCategories.size} total)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = newCategory, onValueChange = { newCategory = it }, label = { Text("New Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                      onAddCategory(newCategory)
                      newCategory = ""
                    }) { Text("Add Category") }
                  }
                }
              }
              items(allLocations, key = { it.id }) { loc ->
                Text("• ${loc.village}, ${loc.town} (${loc.district})", style = MaterialTheme.typography.bodySmall)
              }
            }
          }

          // 4. Reports & Reviews Moderation
          3 -> {
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              item { Text("Customer Reports (${allReports.size})", style = MaterialTheme.typography.titleMedium) }
              if (allReports.isEmpty()) {
                item { Text("No reports filed.", style = MaterialTheme.typography.bodySmall) }
              } else {
                items(allReports, key = { it.id }) { rep ->
                  Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoaOutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text("${rep.businessName} — ${rep.reason}", style = MaterialTheme.typography.titleSmall)
                      if (rep.details.isNotBlank()) Text(rep.details, style = MaterialTheme.typography.bodySmall)
                      Text("Reported by: ${rep.reporterName} • Status: ${rep.status}", style = MaterialTheme.typography.labelSmall)
                      if (rep.status == "OPEN") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                          Button(onClick = { onUpdateReportStatus(rep.id, ReportStatus.RESOLVED) }) { Text("Mark Resolved") }
                          OutlinedButton(onClick = { onUpdateReportStatus(rep.id, ReportStatus.DISMISSED) }) { Text("Dismiss") }
                        }
                      }
                    }
                  }
                }
              }
              item { Text("Customer Reviews (${allReviews.size})", style = MaterialTheme.typography.titleMedium) }
              items(allReviews, key = { it.id }) { rev ->
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, GoaOutlineSubtle),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${rev.userName} (${rev.rating}★)", style = MaterialTheme.typography.titleSmall)
                      Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { onToggleReviewHidden(rev) }) {
                      Text(if (rev.isHidden) "Restore" else "Hide")
                    }
                  }
                }
              }
            }
          }

          // 5. Platform & Payment Settings
          4 -> {
            var upiId by remember(adminSettings) { mutableStateOf(adminSettings?.upiId ?: "") }
            var bankName by remember(adminSettings) { mutableStateOf(adminSettings?.bankAccountName ?: "") }
            var bankAcc by remember(adminSettings) { mutableStateOf(adminSettings?.bankAccountNumber ?: "") }
            var ifsc by remember(adminSettings) { mutableStateOf(adminSettings?.ifscCode ?: "") }
            var instructions by remember(adminSettings) { mutableStateOf(adminSettings?.paymentInstructions ?: "") }
            var phone by remember(adminSettings) { mutableStateOf(adminSettings?.supportPhone ?: "") }
            var email by remember(adminSettings) { mutableStateOf(adminSettings?.supportEmail ?: "") }

            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item { Text("Payment & Support Configuration", style = MaterialTheme.typography.titleMedium) }
              item { OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Account Name") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = bankAcc, onValueChange = { bankAcc = it }, label = { Text("Bank Account Number") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = ifsc, onValueChange = { ifsc = it }, label = { Text("IFSC Code") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Payment Instructions") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Support Email") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
              item {
                Button(
                  onClick = { onSaveSettings(upiId, bankName, bankAcc, ifsc, instructions, phone, email) },
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("Save Admin Settings") }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = GoaBlueContainer),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, style = MaterialTheme.typography.titleLarge, color = GoaBluePrimary, fontWeight = FontWeight.Bold)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
  }
}
