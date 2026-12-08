package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessEntity
import com.example.data.local.UserEntity
import com.example.ui.components.BusinessCard
import com.example.util.IntentHelpers
import com.example.util.LocalizedStrings

@Composable
fun FavouritesScreen(
  currentUser: UserEntity?,
  businesses: List<BusinessEntity>,
  favouriteIds: Set<String>,
  strings: LocalizedStrings,
  onOpenBusiness: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onCallBusiness: (BusinessEntity) -> Unit,
  onWhatsappBusiness: (BusinessEntity) -> Unit,
  onGoToBrowse: () -> Unit,
  onGoToAccount: () -> Unit,
) {
  val context = LocalContext.current
  val savedList = businesses.filter { it.id in favouriteIds }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      Text(
        text = "Saved Businesses",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      )

      if (currentUser == null) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = "Sign in to save favourite services",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Keep quick access to trusted plumbers, electricians, restaurants, and guest houses across Goa.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          Button(onClick = onGoToAccount) {
            Text("Sign In / Register")
          }
        }
      } else if (savedList.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.FavoriteBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = "No favourites saved yet",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Tap the heart icon on any listing to save it here for quick calling or WhatsApp contact.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          Button(onClick = onGoToBrowse) {
            Text("Browse Services")
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(savedList, key = { it.id }) { biz ->
            BusinessCard(
              business = biz,
              isFavourite = true,
              strings = strings,
              onClick = { onOpenBusiness(biz.id) },
              onCall = {
                onCallBusiness(biz)
                IntentHelpers.openDialer(context, biz.mobileNumber)
              },
              onWhatsapp = {
                onWhatsappBusiness(biz)
                IntentHelpers.openWhatsApp(context, biz)
              },
              onDirections = { IntentHelpers.openGoogleMaps(context, biz) },
              onToggleFavourite = { onToggleFavourite(biz.id) },
            )
          }
        }
      }
    }
  }
}
