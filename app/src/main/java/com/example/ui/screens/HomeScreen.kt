package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BusinessEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.LocationEntity
import com.example.data.local.SeedData
import com.example.ui.BrowseFilterState
import com.example.ui.components.BusinessCard
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.GoaLocationDropdownRow
import com.example.ui.components.LanguageSelectorChip
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaBlueSecondary
import com.example.ui.theme.GoaFeaturedGold
import com.example.ui.theme.GoaOutlineSubtle
import com.example.util.IntentHelpers
import com.example.util.LocalizedStrings

@Composable
fun HomeScreen(
  businesses: List<BusinessEntity>,
  categories: List<CategoryEntity>,
  locations: List<LocationEntity>,
  favouriteIds: Set<String>,
  filterState: BrowseFilterState,
  languageCode: String,
  strings: LocalizedStrings,
  onLanguageChange: (String) -> Unit,
  onSearchSubmit: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onSelectDistrict: (String?) -> Unit,
  onSelectTown: (String?) -> Unit,
  onSelectVillage: (String?) -> Unit,
  onOpenBrowse: () -> Unit,
  onOpenBusiness: (String) -> Unit,
  onRegisterBusiness: () -> Unit,
  onToggleFavourite: (String) -> Unit,
  onCallBusiness: (BusinessEntity) -> Unit,
  onWhatsappBusiness: (BusinessEntity) -> Unit,
  onOpenInfoPage: (String) -> Unit,
) {
  val context = LocalContext.current
  var quickQuery by remember { mutableStateOf("") }

  val filteredHome = remember(businesses, filterState.district, filterState.town, filterState.village) {
    businesses.filter { biz ->
      (filterState.district == null || biz.district == filterState.district) &&
        (filterState.town == null || biz.town == filterState.town) &&
        (filterState.village == null || biz.village == filterState.village)
    }
  }
  val featuredList = remember(filteredHome) {
    filteredHome.filter { it.isFeatured || it.planType == "FEATURED" }
  }
  val realListings = remember(filteredHome) {
    filteredHome.filter { !it.isDemo }
  }
  val demoListings = remember(filteredHome) {
    filteredHome.filter { it.isDemo }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner Header
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(GoaBluePrimary, GoaBlueSecondary),
              ),
            )
            .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.goa_services_icon),
                  contentDescription = "Goa Services Logo",
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp)),
                  contentScale = ContentScale.Crop,
                )
                Column {
                  Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                  )
                }
              }
              LanguageSelectorChip(
                currentCode = languageCode,
                onSelectLanguage = onLanguageChange,
              )
            }

            // Coastal Illustration Strip
            Image(
              painter = painterResource(id = R.drawable.img_goa_hero),
              contentDescription = "Goa local services illustration",
              modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(16.dp)),
              contentScale = ContentScale.Crop,
            )

            // Search Bar
            OutlinedTextField(
              value = quickQuery,
              onValueChange = { quickQuery = it },
              placeholder = { Text(strings.searchHint) },
              leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = GoaBluePrimary)
              },
              trailingIcon = {
                Button(
                  onClick = { onSearchSubmit(quickQuery) },
                  modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("home_search_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text("Go")
                }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(quickQuery) }),
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_input"),
            )

            // Goa District -> Town -> Village Picker
            GoaLocationDropdownRow(
              locations = locations,
              selectedDistrict = filterState.district,
              selectedTown = filterState.town,
              selectedVillage = filterState.village,
              allGoaLabel = strings.allGoa,
              onSelectDistrict = onSelectDistrict,
              onSelectTown = onSelectTown,
              onSelectVillage = onSelectVillage,
            )
          }
        }
      }

      // Cloud Firestore Status Banner
      item {
        Surface(
          color = GoaBlueContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = GoaBluePrimary)
            Text(
              text = stringResource(R.string.cloud_connected_notice),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // Popular Service Categories
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.popularCategories,
              style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = onOpenBrowse) {
              Text("All ${categories.size}")
            }
          }
          Spacer(Modifier.height(6.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(categories, key = { it.id }) { category ->
              Surface(
                onClick = { onSelectCategory(category.id) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoaOutlineSubtle),
                modifier = Modifier
                  .width(106.dp)
                  .minimumInteractiveComponentSize()
                  .testTag("category_chip_${category.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(42.dp)
                      .clip(CircleShape)
                      .background(GoaBlueContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = categoryIconFor(category.iconKey),
                      contentDescription = category.name,
                      tint = GoaBluePrimary,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Register Your Business CTA Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = GoaBluePrimary),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.registerYourBusiness,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = strings.registerBannerSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
              )
              Spacer(Modifier.height(10.dp))
              Button(
                onClick = onRegisterBusiness,
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color.White,
                  contentColor = GoaBluePrimary,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("home_register_business_button"),
              ) {
                Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.registerYourBusiness)
              }
            }
          }
        }
      }

      // Featured Businesses
      if (featuredList.isNotEmpty()) {
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.featuredBusinesses,
                style = MaterialTheme.typography.titleLarge,
              )
              TextButton(onClick = onOpenBrowse) { Text("Browse") }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(featuredList, key = { "feat_${it.id}" }) { biz ->
                Box(modifier = Modifier.width(304.dp)) {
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

      // Real Verified & Recently Added Businesses (kept separate from DEMO listings)
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.Verified, contentDescription = null, tint = GoaBluePrimary)
            Text(
              text = strings.verifiedListings,
              style = MaterialTheme.typography.titleLarge,
            )
          }
          if (realListings.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, GoaOutlineSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "No real approved business listings yet in this area.",
                  style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Be the first local technician, shop, or service provider to register and get approved by the Admin.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      if (realListings.isNotEmpty()) {
        items(realListings, key = { "real_${it.id}" }) { biz ->
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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

      // Sample Demo Businesses (Explicitly Separated & Labelled)
      if (demoListings.isNotEmpty()) {
        item {
          Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
              text = "Sample Directory Listings (DEMO)",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Clearly marked DEMO examples showing how Pernem, North Goa & South Goa businesses appear.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        items(demoListings, key = { "demo_${it.id}" }) { biz ->
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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

      // Customer Testimonials
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = strings.testimonialsTitle,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          Spacer(Modifier.height(8.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(SeedData.testimonials, key = { it.id }) { t ->
              Card(
                modifier = Modifier.width(276.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoaOutlineSubtle),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.FormatQuote,
                      contentDescription = null,
                      tint = GoaBluePrimary,
                    )
                    Row {
                      repeat(t.rating) {
                        Icon(
                          imageVector = Icons.Rounded.Star,
                          contentDescription = null,
                          tint = GoaFeaturedGold,
                          modifier = Modifier.size(15.dp),
                        )
                      }
                    }
                  }
                  Spacer(Modifier.height(6.dp))
                  Text(
                    text = "\"${t.quote}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(Modifier.height(10.dp))
                  Text(
                    text = "${t.customerName} • ${t.location}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "Used ${t.serviceUsed}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }

      // Footer
      item {
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
          DisclaimerFooter(onOpenInfoPage = onOpenInfoPage)
        }
      }
    }
  }
}
