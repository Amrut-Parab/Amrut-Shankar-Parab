package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaErrorRed
import com.example.ui.theme.GoaOutlineSubtle
import com.example.ui.theme.GoaVerifiedBg
import com.example.ui.theme.GoaVerifiedGreen
import kotlinx.coroutines.launch

@Composable
fun AccountAndAuthScreen(
  currentUser: UserEntity?,
  languageCode: String,
  onLanguageChange: (String) -> Unit,
  onUpdateProfile: suspend (name: String, phone: String, role: UserRole) -> Result<Unit>,
  onShowMessage: (String) -> Unit,
  onLogout: () -> Unit,
  onOpenRegisterBusiness: () -> Unit,
  onOpenBusinessDashboard: () -> Unit,
  onOpenAdminDashboard: () -> Unit,
  onOpenInfoPage: (String) -> Unit,
) {
  val scope = rememberCoroutineScope()

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    if (currentUser == null) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@Box
    }

    var name by remember(currentUser) { mutableStateOf(currentUser.name) }
    var phone by remember(currentUser) { mutableStateOf(currentUser.phone) }
    var selectedRole by remember(currentUser) {
      mutableStateOf(
        UserRole.entries.firstOrNull { it.name == currentUser.role } ?: UserRole.CUSTOMER,
      )
    }
    var saving by remember { mutableStateOf(false) }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("My Account", style = MaterialTheme.typography.headlineMedium)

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(color = GoaBlueContainer, shape = RoundedCornerShape(50)) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = GoaBluePrimary, modifier = Modifier.padding(10.dp))
              }
              Column {
                Text(currentUser.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(currentUser.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            StatusPill(
              text = currentUser.role.replace("_", " "),
              containerColor = if (currentUser.role == UserRole.ADMIN.name) GoaVerifiedBg else GoaBlueContainer,
              contentColor = if (currentUser.role == UserRole.ADMIN.name) GoaVerifiedGreen else GoaBluePrimary,
            )
          }

          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Mobile Number (10 digits)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          if (currentUser.role != UserRole.ADMIN.name) {
            Text("Account Mode", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = selectedRole == UserRole.CUSTOMER,
                onClick = { selectedRole = UserRole.CUSTOMER },
                label = { Text("Customer") },
              )
              FilterChip(
                selected = selectedRole == UserRole.BUSINESS_OWNER,
                onClick = { selectedRole = UserRole.BUSINESS_OWNER },
                label = { Text("Business Owner") },
              )
            }
          }

          Button(
            onClick = {
              saving = true
              scope.launch {
                onUpdateProfile(name, phone, selectedRole)
                  .onSuccess { onShowMessage("Profile saved to Cloud Firestore") }
                  .onFailure { onShowMessage(it.localizedMessage ?: "Failed to save profile") }
                saving = false
              }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(if (saving) "Saving..." else "Save Profile")
          }
        }
      }

      if (currentUser.role == UserRole.ADMIN.name) {
        Button(
          onClick = onOpenAdminDashboard,
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_admin_dashboard"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Open Administrator Dashboard")
        }
      }

      Button(
        onClick = onOpenBusinessDashboard,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_business_dashboard"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Rounded.Storefront, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("My Business Dashboard & Plans")
      }

      OutlinedButton(
        onClick = onOpenRegisterBusiness,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Rounded.AddBusiness, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Register a New Business")
      }

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoaOutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Language, contentDescription = null, tint = GoaBluePrimary)
            Text("App Language", style = MaterialTheme.typography.titleSmall)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
              FilterChip(
                selected = languageCode == lang.code,
                onClick = { onLanguageChange(lang.code) },
                label = { Text(lang.nativeName) },
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = onLogout,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoaErrorRed),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Sign Out")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        TextButton(onClick = { onOpenInfoPage("about") }) { Text("About") }
        TextButton(onClick = { onOpenInfoPage("contact") }) { Text("Contact") }
        TextButton(onClick = { onOpenInfoPage("privacy") }) { Text("Privacy") }
        TextButton(onClick = { onOpenInfoPage("terms") }) { Text("Terms") }
      }
    }
  }
}
