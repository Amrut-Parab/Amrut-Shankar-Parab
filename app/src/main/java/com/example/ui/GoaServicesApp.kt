package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.signOutWithCredentialCleanup
import com.example.ui.screens.AccountAndAuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.BusinessDashboardScreen
import com.example.ui.screens.BusinessDetailScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPagesScreen
import com.example.ui.screens.RegisterBusinessScreen
import com.example.util.AppLocalizer

object Routes {
  const val HOME = "home"
  const val BROWSE = "browse"
  const val FAVOURITES = "favourites"
  const val ACCOUNT = "account"
  const val BUSINESS_DETAIL = "business_detail/{businessId}"
  const val REGISTER_BUSINESS = "register_business"
  const val BUSINESS_DASHBOARD = "business_dashboard"
  const val ADMIN_DASHBOARD = "admin_dashboard"
  const val INFO_PAGE = "info/{pageKey}"

  fun businessDetail(id: String) = "business_detail/$id"
  fun infoPage(key: String) = "info/$key"
}

private data class TopTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun GoaServicesApp(viewModel: MainViewModel) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }

  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val languageCode by viewModel.language.collectAsStateWithLifecycle()
  val approvedBusinesses by viewModel.approvedBusinesses.collectAsStateWithLifecycle()
  val allBusinesses by viewModel.allBusinesses.collectAsStateWithLifecycle()
  val filteredBusinesses by viewModel.filteredBusinesses.collectAsStateWithLifecycle()
  val categories by viewModel.categories.collectAsStateWithLifecycle()
  val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
  val locations by viewModel.locations.collectAsStateWithLifecycle()
  val favouriteIds by viewModel.favouriteIds.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val adminSettings by viewModel.adminSettings.collectAsStateWithLifecycle()
  val ownedBusinesses by viewModel.ownedBusinesses.collectAsStateWithLifecycle()
  val ownedSubscriptions by viewModel.ownedSubscriptions.collectAsStateWithLifecycle()
  val allReports by viewModel.allReports.collectAsStateWithLifecycle()
  val allReviews by viewModel.allReviews.collectAsStateWithLifecycle()
  val allSubscriptions by viewModel.allSubscriptions.collectAsStateWithLifecycle()
  val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

  val strings = remember(languageCode) { AppLocalizer.stringsFor(languageCode) }

  LaunchedEffect(feedback) {
    feedback?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearFeedback()
    }
  }

  val topTabs = listOf(
    TopTab(Routes.HOME, strings.homeTab, Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    TopTab(Routes.BROWSE, strings.browseTab, Icons.Rounded.Explore, Icons.Outlined.Explore, "tab_browse"),
    TopTab(Routes.FAVOURITES, strings.savedTab, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "tab_favourites"),
    TopTab(Routes.ACCOUNT, strings.accountTab, Icons.Rounded.Person, Icons.Outlined.Person, "tab_account"),
  )

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val showTopLevelNav = topTabs.any { tab ->
    currentDestination?.hierarchy?.any { it.route == tab.route } == true
  }

  fun navigateTopTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            topTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (showTopLevelNav && useNavRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            topTabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = Routes.HOME,
          modifier = Modifier.weight(1f),
        ) {
          composable(Routes.HOME) {
            HomeScreen(
              businesses = approvedBusinesses,
              categories = categories,
              locations = locations,
              favouriteIds = favouriteIds,
              filterState = filterState,
              languageCode = languageCode,
              strings = strings,
              onLanguageChange = viewModel::setLanguage,
              onSearchSubmit = { q ->
                viewModel.updateSearchQuery(q)
                navigateTopTab(Routes.BROWSE)
              },
              onSelectCategory = { catId ->
                viewModel.updateCategoryFilter(catId)
                navigateTopTab(Routes.BROWSE)
              },
              onSelectDistrict = viewModel::updateDistrictFilter,
              onSelectTown = viewModel::updateTownFilter,
              onSelectVillage = viewModel::updateVillageFilter,
              onOpenBrowse = { navigateTopTab(Routes.BROWSE) },
              onOpenBusiness = { id -> navController.navigate(Routes.businessDetail(id)) },
              onRegisterBusiness = { navController.navigate(Routes.REGISTER_BUSINESS) },
              onToggleFavourite = { id -> viewModel.toggleFavourite(id) },
              onCallBusiness = { biz -> viewModel.recordCall(biz.id) },
              onWhatsappBusiness = { biz -> viewModel.recordWhatsapp(biz.id) },
              onOpenInfoPage = { key -> navController.navigate(Routes.infoPage(key)) },
            )
          }

          composable(Routes.BROWSE) {
            BrowseScreen(
              businesses = filteredBusinesses,
              categories = categories,
              locations = locations,
              favouriteIds = favouriteIds,
              filterState = filterState,
              strings = strings,
              onQueryChange = viewModel::updateSearchQuery,
              onCategorySelect = viewModel::updateCategoryFilter,
              onDistrictSelect = viewModel::updateDistrictFilter,
              onTownSelect = viewModel::updateTownFilter,
              onVillageSelect = viewModel::updateVillageFilter,
              onToggleVerifiedOnly = viewModel::toggleVerifiedOnly,
              onClearFilters = viewModel::clearFilters,
              onOpenBusiness = { id -> navController.navigate(Routes.businessDetail(id)) },
              onToggleFavourite = { id -> viewModel.toggleFavourite(id) },
              onCallBusiness = { biz -> viewModel.recordCall(biz.id) },
              onWhatsappBusiness = { biz -> viewModel.recordWhatsapp(biz.id) },
            )
          }

          composable(Routes.FAVOURITES) {
            FavouritesScreen(
              currentUser = currentUser,
              businesses = approvedBusinesses,
              favouriteIds = favouriteIds,
              strings = strings,
              onOpenBusiness = { id -> navController.navigate(Routes.businessDetail(id)) },
              onToggleFavourite = { id -> viewModel.toggleFavourite(id) },
              onCallBusiness = { biz -> viewModel.recordCall(biz.id) },
              onWhatsappBusiness = { biz -> viewModel.recordWhatsapp(biz.id) },
              onGoToBrowse = { navigateTopTab(Routes.BROWSE) },
              onGoToAccount = { navigateTopTab(Routes.ACCOUNT) },
            )
          }

          composable(Routes.ACCOUNT) {
            AccountAndAuthScreen(
              currentUser = currentUser,
              languageCode = languageCode,
              onLanguageChange = viewModel::setLanguage,
              onUpdateProfile = viewModel::updateProfile,
              onShowMessage = viewModel::showMessage,
              onLogout = { signOutWithCredentialCleanup(credentialManager, scope) },
              onOpenRegisterBusiness = { navController.navigate(Routes.REGISTER_BUSINESS) },
              onOpenBusinessDashboard = { navController.navigate(Routes.BUSINESS_DASHBOARD) },
              onOpenAdminDashboard = { navController.navigate(Routes.ADMIN_DASHBOARD) },
              onOpenInfoPage = { key -> navController.navigate(Routes.infoPage(key)) },
            )
          }

          composable(
            route = Routes.BUSINESS_DETAIL,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType }),
          ) { entry ->
            val businessId = entry.arguments?.getString("businessId").orEmpty()
            val business by viewModel.observeBusiness(businessId).collectAsStateWithLifecycle(initialValue = null)
            val reviews by viewModel.observeReviews(businessId).collectAsStateWithLifecycle(initialValue = emptyList())
            BusinessDetailScreen(
              business = business,
              reviews = reviews,
              currentUser = currentUser,
              isFavourite = businessId in favouriteIds,
              strings = strings,
              onBack = { navController.popBackStack() },
              onRecordView = { viewModel.recordView(businessId) },
              onRecordCall = { viewModel.recordCall(businessId) },
              onRecordWhatsapp = { viewModel.recordWhatsapp(businessId) },
              onToggleFavourite = { viewModel.toggleFavourite(businessId) },
              onSubmitReview = { rating, comment, date ->
                viewModel.submitReview(businessId, rating, comment, date)
              },
              onSubmitReport = { reason, details ->
                val biz = business ?: return@BusinessDetailScreen Result.failure(IllegalStateException("Business missing"))
                viewModel.submitReport(biz, reason, details)
              },
              onNeedAuth = { navigateTopTab(Routes.ACCOUNT) },
              onShowMessage = viewModel::showMessage,
            )
          }

          composable(Routes.REGISTER_BUSINESS) {
            RegisterBusinessScreen(
              currentUser = currentUser,
              categories = categories,
              locations = locations,
              onBack = { navController.popBackStack() },
              onGoToLogin = { navigateTopTab(Routes.ACCOUNT) },
              onSubmitBusiness = viewModel::submitBusiness,
              onSuccessNavigateDashboard = {
                navController.popBackStack()
                navController.navigate(Routes.BUSINESS_DASHBOARD)
              },
            )
          }

          composable(Routes.BUSINESS_DASHBOARD) {
            BusinessDashboardScreen(
              ownedBusinesses = ownedBusinesses,
              ownedSubscriptions = ownedSubscriptions,
              adminSettings = adminSettings,
              onBack = { navController.popBackStack() },
              onRegisterNew = { navController.navigate(Routes.REGISTER_BUSINESS) },
              onOpenBusinessDetail = { id -> navController.navigate(Routes.businessDetail(id)) },
              onUpdateBusiness = viewModel::updateOwnedBusiness,
              onSubmitSubscription = viewModel::submitSubscriptionRequest,
              onShowMessage = viewModel::showMessage,
            )
          }

          composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
              currentUser = currentUser,
              allBusinesses = allBusinesses,
              allSubscriptions = allSubscriptions,
              allLocations = locations,
              allCategories = allCategories,
              allReports = allReports,
              allReviews = allReviews,
              adminSettings = adminSettings,
              onBack = { navController.popBackStack() },
              onUpdateBusiness = viewModel::adminUpdateBusiness,
              onDeleteBusiness = viewModel::adminDeleteBusiness,
              onHandleSubscription = viewModel::adminHandleSubscription,
              onAddLocation = viewModel::adminAddLocation,
              onAddCategory = viewModel::adminAddCategory,
              onUpdateReportStatus = viewModel::adminUpdateReportStatus,
              onToggleReviewHidden = viewModel::adminToggleReviewHidden,
              onSaveSettings = viewModel::adminSaveSettings,
            )
          }

          composable(
            route = Routes.INFO_PAGE,
            arguments = listOf(navArgument("pageKey") { type = NavType.StringType }),
          ) { entry ->
            val key = entry.arguments?.getString("pageKey") ?: "about"
            InfoPagesScreen(
              pageKey = key,
              adminSettings = adminSettings,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }
}
