package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.ui.BrowseFilterState
import com.example.ui.components.BusinessCard
import com.example.ui.components.GoaLocationDropdownRow
import com.example.util.IntentHelpers
import com.example.util.LocalizedStrings

@Composable
fun BrowseScreen(
  businesses: List<BusinessEntity>,
  categories: List<CategoryEntity>,
  locations: List<LocationEntity>,
  favouriteIds: Set<String>,
  filterState: BrowseFilterState,
  strings: LocalizedStrings,
  onQueryChange: (String) -> Unit,
  onCategorySelect: (String?) -> Unit,
  onDistrictSelect: (String?) -> Unit,
  onTownSelect: (String?) -> Unit,
  onVillageSelect: (String?) -> Unit,
  onToggleVerifiedOnly: () -> Unit,
  onClearFilters: () -> Unit,
  onOpenBusiness: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onCallBusiness: (BusinessEntity) -> Unit,
  onWhatsappBusiness: (BusinessEntity) -> Unit,
) {
  val context = LocalContext.current

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Browse Goa Services",
          style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedTextField(
          value = filterState.query,
          onValueChange = onQueryChange,
          placeholder = { Text(strings.searchHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (filterState.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("browse_search_input"),
        )

        GoaLocationDropdownRow(
          locations = locations,
          selectedDistrict = filterState.district,
          selectedTown = filterState.town,
          selectedVillage = filterState.village,
          allGoaLabel = strings.allGoa,
          onSelectDistrict = onDistrictSelect,
          onSelectTown = onTownSelect,
          onSelectVillage = onVillageSelect,
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = filterState.verifiedOnly,
              onClick = onToggleVerifiedOnly,
              label = { Text("Verified Only") },
              leadingIcon = {
                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
              },
            )
          }
          item {
            FilterChip(
              selected = filterState.categoryId == null,
              onClick = { onCategorySelect(null) },
              label = { Text("All Categories") },
            )
          }
          items(categories, key = { it.id }) { cat ->
            FilterChip(
              selected = filterState.categoryId == cat.id,
              onClick = {
                onCategorySelect(if (filterState.categoryId == cat.id) null else cat.id)
              },
              label = { Text(cat.name) },
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${businesses.size} listing(s) found",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (filterState != BrowseFilterState()) {
            TextButton(onClick = onClearFilters) {
              Text("Reset Filters")
            }
          }
        }
      }

      if (businesses.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = "No local services match these filters",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Try selecting another Goa village, clearing the search text, or choosing All Categories.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          Button(onClick = onClearFilters) {
            Text("Reset Filters")
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(businesses, key = { it.id }) { biz ->
            BusinessCard(
              business = biz,
              isFavourite = biz.id in favouriteIds,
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
