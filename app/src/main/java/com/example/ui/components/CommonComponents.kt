package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MiscellaneousServices
import androidx.compose.material.icons.rounded.PestControl
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BusinessEntity
import com.example.data.local.LocationEntity
import com.example.data.model.AppLanguage
import com.example.ui.theme.GoaBlueContainer
import com.example.ui.theme.GoaBluePrimary
import com.example.ui.theme.GoaDemoBg
import com.example.ui.theme.GoaDemoSlate
import com.example.ui.theme.GoaFeaturedBg
import com.example.ui.theme.GoaFeaturedGold
import com.example.ui.theme.GoaOutlineSubtle
import com.example.ui.theme.GoaVerifiedBg
import com.example.ui.theme.GoaVerifiedGreen
import com.example.ui.theme.GoaWhatsappGreen
import com.example.util.LocalizedStrings
import java.util.Locale

fun categoryIconFor(iconKey: String): ImageVector {
  return when (iconKey) {
    "plumber" -> Icons.Rounded.Plumbing
    "electrician" -> Icons.Rounded.ElectricalServices
    "carpenter" -> Icons.Rounded.Handyman
    "painter" -> Icons.Rounded.FormatPaint
    "ac_repair" -> Icons.Rounded.AcUnit
    "fridge_repair" -> Icons.Rounded.Kitchen
    "washing_machine" -> Icons.Rounded.LocalLaundryService
    "home_cleaning" -> Icons.Rounded.CleaningServices
    "housekeeping" -> Icons.Rounded.CleaningServices
    "pest_control" -> Icons.Rounded.PestControl
    "mason" -> Icons.Rounded.Construction
    "interior" -> Icons.Rounded.DesignServices
    "mobile_repair" -> Icons.Rounded.PhoneAndroid
    "computer_repair" -> Icons.Rounded.Computer
    "car_mechanic" -> Icons.Rounded.DirectionsCar
    "bike_mechanic" -> Icons.Rounded.TwoWheeler
    "taxi" -> Icons.Rounded.LocalTaxi
    "hotel" -> Icons.Rounded.Hotel
    "restaurant" -> Icons.Rounded.Restaurant
    "grocery" -> Icons.Rounded.ShoppingBag
    "beauty" -> Icons.Rounded.Spa
    else -> Icons.Rounded.MiscellaneousServices
  }
}

@Composable
fun BusinessPhoto(
  photoKeyOrUri: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val key = photoKeyOrUri?.trim().orEmpty()
  when {
    key == "drawable:img_service_repair" -> Image(
      painter = painterResource(id = R.drawable.img_service_repair),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = ContentScale.Crop,
    )
    key == "drawable:img_goa_hospitality" -> Image(
      painter = painterResource(id = R.drawable.img_goa_hospitality),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = ContentScale.Crop,
    )
    key == "drawable:img_goa_hero" -> Image(
      painter = painterResource(id = R.drawable.img_goa_hero),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = ContentScale.Crop,
    )
    key.isNotEmpty() -> AsyncImage(
      model = key,
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = ContentScale.Crop,
      error = painterResource(id = R.drawable.img_goa_hero),
      placeholder = painterResource(id = R.drawable.img_goa_hero),
    )
    else -> Box(
      modifier = modifier.background(GoaBlueContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Build,
        contentDescription = contentDescription,
        tint = GoaBluePrimary,
        modifier = Modifier.size(36.dp),
      )
    }
  }
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector? = null,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(13.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessCard(
  business: BusinessEntity,
  isFavourite: Boolean,
  strings: LocalizedStrings,
  onClick: () -> Unit,
  onCall: () -> Unit,
  onWhatsapp: () -> Unit,
  onDirections: () -> Unit,
  onToggleFavourite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryPhoto = remember(business.photoUris) {
    business.photoUris.split("|").firstOrNull { it.isNotBlank() }
  }
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("business_card_${business.id}")
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, GoaOutlineSubtle),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp)
          .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
      ) {
        BusinessPhoto(
          photoKeyOrUri = primaryPhoto,
          contentDescription = "${business.businessName} photo",
          modifier = Modifier.fillMaxSize(),
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
          ) {
            if (business.isDemo) {
              StatusPill("DEMO", GoaDemoBg, GoaDemoSlate)
            }
            if (business.isFeatured || business.planType == "FEATURED") {
              StatusPill("FEATURED", GoaFeaturedBg, GoaFeaturedGold, Icons.Rounded.WorkspacePremium)
            } else if (business.planType == "PREMIUM") {
              StatusPill("PREMIUM", GoaBlueContainer, GoaBluePrimary, Icons.Rounded.WorkspacePremium)
            }
            if (business.isVerified) {
              StatusPill("VERIFIED", GoaVerifiedBg, GoaVerifiedGreen, Icons.Rounded.Verified)
            }
          }
          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = CircleShape,
          ) {
            IconButton(
              onClick = onToggleFavourite,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("fav_btn_${business.id}"),
            ) {
              Icon(
                imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavourite) strings.saved else strings.save,
                tint = if (isFavourite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = business.categoryName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
          if (business.reviewCount > 0 || business.averageRating > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Rating",
                tint = GoaFeaturedGold,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(3.dp))
              Text(
                text = String.format(Locale.US, "%.1f (%d)", business.averageRating, business.reviewCount),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }

        Spacer(Modifier.height(4.dp))
        Text(
          text = business.businessName,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = "${business.village}, ${business.town} • ${business.district}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = business.serviceDescription,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onCall,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.callNow, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          FilledTonalButton(
            onClick = onWhatsapp,
            modifier = Modifier
              .weight(1.1f)
              .minimumInteractiveComponentSize(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = Color(0xFFDCFCE7),
              contentColor = GoaWhatsappGreen,
            ),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.whatsapp, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          OutlinedButton(
            onClick = onDirections,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize(),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.directions, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
fun LanguageSelectorChip(
  currentCode: String,
  onSelectLanguage: (String) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  val active = AppLanguage.entries.firstOrNull { it.code == currentCode } ?: AppLanguage.ENGLISH
  Box {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(50),
      color = Color.White.copy(alpha = 0.18f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("language_selector"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Language,
          contentDescription = "Select language",
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = active.shortLabel,
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      AppLanguage.entries.forEach { lang ->
        DropdownMenuItem(
          text = { Text("${lang.nativeName} (${lang.shortLabel})") },
          onClick = {
            expanded = false
            onSelectLanguage(lang.code)
          },
        )
      }
    }
  }
}

@Composable
fun GoaLocationDropdownRow(
  locations: List<LocationEntity>,
  selectedDistrict: String?,
  selectedTown: String?,
  selectedVillage: String?,
  allGoaLabel: String,
  onSelectDistrict: (String?) -> Unit,
  onSelectTown: (String?) -> Unit,
  onSelectVillage: (String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val districts = remember { listOf("North Goa", "South Goa") }
  val towns = remember(locations, selectedDistrict) {
    locations
      .filter { selectedDistrict == null || it.district == selectedDistrict }
      .map { it.town }
      .distinct()
      .sorted()
  }
  val villages = remember(locations, selectedDistrict, selectedTown) {
    locations
      .filter {
        (selectedDistrict == null || it.district == selectedDistrict) &&
          (selectedTown == null || it.town == selectedTown)
      }
      .map { it.village }
      .distinct()
      .sorted()
  }

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterDropdownChip(
      label = selectedDistrict ?: allGoaLabel,
      options = listOf<String?>(null) + districts,
      optionLabel = { it ?: allGoaLabel },
      onSelect = onSelectDistrict,
      modifier = Modifier.weight(1f),
    )
    FilterDropdownChip(
      label = selectedTown ?: "All Towns",
      options = listOf<String?>(null) + towns,
      optionLabel = { it ?: "All Towns" },
      onSelect = onSelectTown,
      modifier = Modifier.weight(1f),
    )
    FilterDropdownChip(
      label = selectedVillage ?: "All Villages",
      options = listOf<String?>(null) + villages,
      optionLabel = { it ?: "All Villages" },
      onSelect = onSelectVillage,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
fun <T> FilterDropdownChip(
  label: String,
  options: List<T>,
  optionLabel: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier) {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { opt ->
        DropdownMenuItem(
          text = { Text(optionLabel(opt)) },
          onClick = {
            expanded = false
            onSelect(opt)
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisclaimerFooter(
  onOpenInfoPage: (String) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, GoaOutlineSubtle),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = stringResource(R.string.brand_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.platform_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(10.dp))
      HorizontalDivider(color = GoaOutlineSubtle)
      Spacer(Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextButton(onClick = { onOpenInfoPage("about") }) { Text("About Us") }
        TextButton(onClick = { onOpenInfoPage("contact") }) { Text("Contact Us") }
        TextButton(onClick = { onOpenInfoPage("privacy") }) { Text("Privacy Policy") }
        TextButton(onClick = { onOpenInfoPage("terms") }) { Text("Terms") }
      }
    }
  }
}
