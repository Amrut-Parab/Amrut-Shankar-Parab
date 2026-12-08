package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.UserEntity
import com.example.data.security.SecurityValidator
import com.example.ui.components.BusinessPhoto
import com.example.ui.components.FilterDropdownChip
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaErrorRed
import com.example.ui.theme.GoaVerifiedBg
import com.example.ui.theme.GoaVerifiedGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterBusinessScreen(
  currentUser: UserEntity?,
  categories: List<CategoryEntity>,
  locations: List<LocationEntity>,
  onBack: () -> Unit,
  onGoToLogin: () -> Unit,
  onSubmitBusiness: suspend (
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
  ) -> Result<BusinessEntity>,
  onSuccessNavigateDashboard: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var businessName by remember { mutableStateOf("") }
  var ownerName by remember(currentUser) { mutableStateOf(currentUser?.name.orEmpty()) }
  var mobileNumber by remember(currentUser) { mutableStateOf(currentUser?.phone.orEmpty()) }
  var whatsappNumber by remember(currentUser) { mutableStateOf(currentUser?.phone.orEmpty()) }
  var email by remember(currentUser) { mutableStateOf(currentUser?.email.orEmpty()) }
  var selectedCategory by remember(categories) { mutableStateOf(categories.firstOrNull()) }
  var serviceDescription by remember { mutableStateOf("") }
  var address by remember { mutableStateOf("") }
  var selectedDistrict by remember { mutableStateOf("North Goa") }
  val townsForDistrict = remember(locations, selectedDistrict) {
    locations.filter { it.district == selectedDistrict }.map { it.town }.distinct().sorted()
  }
  var selectedTown by remember(townsForDistrict) { mutableStateOf(townsForDistrict.firstOrNull() ?: "Pernem") }
  val villagesForTown = remember(locations, selectedDistrict, selectedTown) {
    locations.filter { it.district == selectedDistrict && it.town == selectedTown }.map { it.village }.distinct().sorted()
  }
  var selectedVillage by remember(villagesForTown) { mutableStateOf(villagesForTown.firstOrNull() ?: "Pernem Town") }
  var pinCode by remember { mutableStateOf("403512") }
  var googleMapsLink by remember { mutableStateOf("") }
  var workingHours by remember { mutableStateOf("9:00 AM - 7:00 PM") }
  var yearsOfExperience by remember { mutableStateOf("3") }
  val selectedPhotos = remember { mutableStateListOf<String>() }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var isSubmitting by remember { mutableStateOf(false) }
  var submittedBusiness by remember { mutableStateOf<BusinessEntity?>(null) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      SecurityValidator.validatePickedImage(context, uri)
        .onSuccess {
          runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
          if (selectedPhotos.size < 2) {
            selectedPhotos.add(uri.toString())
            errorMsg = null
          } else {
            errorMsg = "Free Plan supports up to 2 photos. Upgrade to Premium/Featured after registration for more."
          }
        }
        .onFailure { errorMsg = it.message }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Register Your Business") },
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
      if (currentUser == null) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoaBluePrimary, modifier = Modifier.size(64.dp))
          Spacer(Modifier.height(12.dp))
          Text("Sign in to Register Your Business", style = MaterialTheme.typography.titleLarge)
          Spacer(Modifier.height(8.dp))
          Text(
            "Create a Business Owner or Customer account so you can manage your listing, upload photos, and track approval status.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(16.dp))
          Button(onClick = onGoToLogin) { Text("Login / Create Account") }
        }
        return@Box
      }

      if (submittedBusiness != null) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Surface(color = GoaVerifiedBg, shape = RoundedCornerShape(50)) {
            Icon(
              Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = GoaVerifiedGreen,
              modifier = Modifier
                .padding(16.dp)
                .size(52.dp),
            )
          }
          Spacer(Modifier.height(16.dp))
          Text("Submitted for Admin Approval!", style = MaterialTheme.typography.headlineSmall)
          Spacer(Modifier.height(8.dp))
          Text(
            text = "${submittedBusiness!!.businessName} is currently PENDING. Once the Administrator reviews and approves your listing, it will appear to customers across Goa.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(20.dp))
          Button(onClick = onSuccessNavigateDashboard) {
            Text("Go to Business Dashboard")
          }
        }
        return@Box
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(color = GoaBlueContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = GoaBluePrimary)
            Text(
              "All new business listings start as PENDING and become visible to customers after Administrator approval.",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text("Business & Contact Details", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
              value = businessName,
              onValueChange = { businessName = it },
              label = { Text("Business Name *") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("reg_business_name"),
            )
            OutlinedTextField(
              value = ownerName,
              onValueChange = { ownerName = it },
              label = { Text("Owner Name *") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("reg_owner_name"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = mobileNumber,
                onValueChange = { mobileNumber = it },
                label = { Text("Mobile (10 digits) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("reg_mobile"),
              )
              OutlinedTextField(
                value = whatsappNumber,
                onValueChange = { whatsappNumber = it },
                label = { Text("WhatsApp Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("reg_whatsapp"),
              )
            }
            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("Business Email *") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )

            Text("Service Category *", style = MaterialTheme.typography.labelLarge)
            FilterDropdownChip(
              label = selectedCategory?.name ?: "Choose Category",
              options = categories,
              optionLabel = { it.name },
              onSelect = { selectedCategory = it },
            )

            OutlinedTextField(
              value = serviceDescription,
              onValueChange = { serviceDescription = it },
              label = { Text("Service Description (min 15 chars) *") },
              minLines = 3,
              modifier = Modifier.fillMaxWidth().testTag("reg_description"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = workingHours,
                onValueChange = { workingHours = it },
                label = { Text("Working Hours") },
                singleLine = true,
                modifier = Modifier.weight(1.4f),
              )
              OutlinedTextField(
                value = yearsOfExperience,
                onValueChange = { yearsOfExperience = it.filter { ch -> ch.isDigit() } },
                label = { Text("Experience (Yrs)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text("Goa Location & Maps", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
              value = address,
              onValueChange = { address = it },
              label = { Text("Complete Street / Shop Address *") },
              minLines = 2,
              modifier = Modifier.fillMaxWidth().testTag("reg_address"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Column(modifier = Modifier.weight(1f)) {
                Text("District", style = MaterialTheme.typography.labelSmall)
                FilterDropdownChip(
                  label = selectedDistrict,
                  options = listOf("North Goa", "South Goa"),
                  optionLabel = { it },
                  onSelect = {
                    selectedDistrict = it
                    val firstTown = locations.firstOrNull { loc -> loc.district == it }?.town.orEmpty()
                    selectedTown = firstTown
                    selectedVillage = locations.firstOrNull { loc -> loc.district == it && loc.town == firstTown }?.village.orEmpty()
                  },
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text("Town", style = MaterialTheme.typography.labelSmall)
                FilterDropdownChip(
                  label = selectedTown,
                  options = townsForDistrict,
                  optionLabel = { it },
                  onSelect = {
                    selectedTown = it
                    selectedVillage = locations.firstOrNull { loc -> loc.district == selectedDistrict && loc.town == it }?.village.orEmpty()
                  },
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Column(modifier = Modifier.weight(1.3f)) {
                Text("Village / Locality", style = MaterialTheme.typography.labelSmall)
                FilterDropdownChip(
                  label = selectedVillage,
                  options = villagesForTown,
                  optionLabel = { it },
                  onSelect = { selectedVillage = it },
                )
              }
              OutlinedTextField(
                value = pinCode,
                onValueChange = { pinCode = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("PIN Code *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
            }

            OutlinedTextField(
              value = googleMapsLink,
              onValueChange = { googleMapsLink = it },
              label = { Text("Google Maps Link (optional https://...)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text("Business Photographs (JPG/PNG/WebP, max 5MB)", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
              onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("Add Business Photo (${selectedPhotos.size}/2 Free Plan)")
            }
            if (selectedPhotos.isNotEmpty()) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(selectedPhotos) { uri ->
                  Box {
                    BusinessPhoto(
                      photoKeyOrUri = uri,
                      contentDescription = "Selected business photo",
                      modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    )
                    Surface(
                      onClick = { selectedPhotos.remove(uri) },
                      shape = RoundedCornerShape(50),
                      border = BorderStroke(1.dp, GoaErrorRed),
                      modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                      Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = GoaErrorRed, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }
        }

        errorMsg?.let {
          Text(it, color = GoaErrorRed, style = MaterialTheme.typography.bodyMedium)
        }

        Button(
          onClick = {
            val cat = selectedCategory
            if (cat == null) {
              errorMsg = "Please choose a category."
              return@Button
            }
            isSubmitting = true
            errorMsg = null
            scope.launch {
              onSubmitBusiness(
                businessName,
                ownerName,
                mobileNumber,
                whatsappNumber,
                email,
                cat,
                serviceDescription,
                address,
                selectedVillage,
                selectedTown,
                selectedDistrict,
                pinCode,
                googleMapsLink,
                selectedPhotos.toList(),
                workingHours,
                yearsOfExperience.toIntOrNull() ?: 0,
              ).onSuccess {
                submittedBusiness = it
              }.onFailure {
                errorMsg = it.message ?: "Failed to submit listing."
              }
              isSubmitting = false
            }
          },
          enabled = !isSubmitting,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("submit_business_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(if (isSubmitting) "Submitting..." else "Submit Business for Approval")
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}
