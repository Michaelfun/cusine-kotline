package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import android.content.Intent
import com.example.ui.components.CuisineBottomNavBar
import com.example.ui.components.EntranceRegistry
import com.example.ui.components.LocalEntranceRegistry
import com.example.ui.components.LocalSharedPhotoCoordinator
import com.example.ui.components.LocalSharedTransitionScope
import com.example.ui.components.MainTab
import com.example.ui.components.ProvideAnimatedVisibilityScope
import com.example.ui.components.SharedPhotoCoordinator
import com.example.ui.screens.aichef.AiChefScreen
import com.example.ui.screens.detail.RecipeDetailScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.onboarding.AiChefDemoScreen
import com.example.ui.screens.onboarding.CuisineLaunchOverlay
import com.example.ui.screens.onboarding.DietaryPreferencesScreen
import com.example.ui.screens.onboarding.FavoriteCuisinesScreen
import com.example.ui.screens.onboarding.SkillLevelScreen
import com.example.ui.screens.onboarding.WelcomeScreen
import com.example.ui.screens.pantry.PantryScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.recipes.RecipesScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.state.AiChefViewModel
import com.example.ui.state.CuisineViewModel
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CuisineTokens
import com.example.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable data object WelcomeRoute
@Serializable data object SkillLevelRoute
@Serializable data object FavoriteCuisinesRoute
@Serializable data object DietaryPreferencesRoute
@Serializable data object AiChefDemoRoute
@Serializable data object HomeRoute
@Serializable data object RecipesRoute
@Serializable data object PantryRoute
@Serializable data object AiChefRoute
@Serializable data object ProfileRoute
@Serializable data object SettingsRoute
@Serializable data class RecipeDetailRoute(val recipeId: String)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CuisineNavHost(
    cuisineViewModel: CuisineViewModel,
    aiChefViewModel: AiChefViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val context = LocalContext.current

    val recipes by cuisineViewModel.recipes.collectAsStateWithLifecycle()
    val safeRecipes by cuisineViewModel.safeRecipes.collectAsStateWithLifecycle()
    val filteredRecipes by cuisineViewModel.filteredRecipes.collectAsStateWithLifecycle()
    val pantryItems by cuisineViewModel.pantryItems.collectAsStateWithLifecycle()
    val customPantryIngredients by cuisineViewModel.customPantryIngredients.collectAsStateWithLifecycle()
    val pantryMatches by cuisineViewModel.pantryMatches.collectAsStateWithLifecycle()
    val savedRecipes by cuisineViewModel.savedRecipes.collectAsStateWithLifecycle()
    val cookedHistory by cuisineViewModel.cookedHistory.collectAsStateWithLifecycle()
    val loadedUserProfile by cuisineViewModel.loadedUserProfile.collectAsStateWithLifecycle()
    val filters by cuisineViewModel.filters.collectAsStateWithLifecycle()
    val homeCategory by cuisineViewModel.selectedHomeCategory.collectAsStateWithLifecycle()
    val toastMessage by cuisineViewModel.toastMessage.collectAsStateWithLifecycle()
    val aiUiState by aiChefViewModel.uiState.collectAsStateWithLifecycle()
    val aiRecipeState by aiChefViewModel.aiRecipeState.collectAsStateWithLifecycle()

    val reduceMotion = rememberReduceMotion()
    var splashDone by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) {
        if (!splashDone) {
            if (!reduceMotion) {
                delay(1550L)
            }
            splashDone = true
        }
    }

    val userProfile = loadedUserProfile

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            cuisineViewModel.consumeToast()
        }
    }

    val activeTab = when {
        currentDestination?.hasRoute<HomeRoute>() == true -> MainTab.Home
        currentDestination?.hasRoute<RecipesRoute>() == true -> MainTab.Recipes
        currentDestination?.hasRoute<PantryRoute>() == true -> MainTab.Pantry
        currentDestination?.hasRoute<AiChefRoute>() == true -> MainTab.AiChef
        currentDestination?.hasRoute<ProfileRoute>() == true -> MainTab.Profile
        else -> null
    }

    fun navigateToTab(tab: MainTab) {
        val target: Any = when (tab) {
            MainTab.Home -> HomeRoute
            MainTab.Recipes -> RecipesRoute
            MainTab.Pantry -> PantryRoute
            MainTab.AiChef -> AiChefRoute
            MainTab.Profile -> ProfileRoute
        }
        navController.navigate(target) {
            popUpTo(HomeRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val sharedPhotoCoordinator = remember { SharedPhotoCoordinator() }
    val entranceRegistry = remember { EntranceRegistry() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        if (userProfile != null) {
            val startDestination: Any = remember {
                if (userProfile.hasCompletedOnboarding) HomeRoute else WelcomeRoute
            }

            SharedTransitionLayout {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this,
                LocalSharedPhotoCoordinator provides sharedPhotoCoordinator,
                LocalEntranceRegistry provides entranceRegistry
            ) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    enterTransition = {
                        if (reduceMotion) {
                            fadeIn(tween(150))
                        } else {
                            fadeIn(tween(CuisineTokens.DurationFastMs + 20, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(CuisineTokens.DurationStandardMs, easing = FastOutSlowInEasing)) { it / 16 }
                        }
                    },
                    exitTransition = {
                        if (reduceMotion) {
                            fadeOut(tween(120))
                        } else {
                            fadeOut(tween(180)) +
                                slideOutHorizontally(tween(CuisineTokens.DurationFastMs + 20, easing = FastOutSlowInEasing)) { -it / 18 }
                        }
                    },
                    popEnterTransition = {
                        if (reduceMotion) {
                            fadeIn(tween(150))
                        } else {
                            fadeIn(tween(CuisineTokens.DurationFastMs + 20, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(CuisineTokens.DurationStandardMs, easing = FastOutSlowInEasing)) { -it / 16 }
                        }
                    },
                    popExitTransition = {
                        if (reduceMotion) {
                            fadeOut(tween(120))
                        } else {
                            fadeOut(tween(180)) +
                                slideOutHorizontally(tween(CuisineTokens.DurationFastMs + 20, easing = FastOutSlowInEasing)) { it / 16 }
                        }
                    }
                ) {
                    composable<WelcomeRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            WelcomeScreen(
                                onNext = { navController.navigate(SkillLevelRoute) },
                                onSkip = {
                                    cuisineViewModel.completeOnboardingGuest()
                                    navController.navigate(HomeRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    composable<SkillLevelRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            SkillLevelScreen(
                                selectedLevel = userProfile.skillLevel,
                                onContinue = { level ->
                                    cuisineViewModel.selectSkillLevel(level)
                                    navController.navigate(FavoriteCuisinesRoute)
                                },
                                onSkip = { navController.navigate(FavoriteCuisinesRoute) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<FavoriteCuisinesRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            FavoriteCuisinesScreen(
                                savedCuisines = userProfile.favoriteCuisines,
                                onContinue = { cuisines ->
                                    cuisineViewModel.updateFavoriteCuisines(cuisines)
                                    navController.navigate(DietaryPreferencesRoute)
                                },
                                onSkip = { navController.navigate(DietaryPreferencesRoute) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<DietaryPreferencesRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            DietaryPreferencesScreen(
                                savedPreferences = userProfile.dietaryPreferences,
                                onContinue = { tags ->
                                    cuisineViewModel.updateDietaryPreferences(tags, showToast = false)
                                    navController.navigate(AiChefDemoRoute)
                                },
                                onSkip = { navController.navigate(AiChefDemoRoute) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<AiChefDemoRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            AiChefDemoScreen(
                                onFinish = {
                                    cuisineViewModel.completeOnboardingGuest()
                                    navController.navigate(HomeRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onSkip = {
                                    cuisineViewModel.completeOnboardingGuest()
                                    navController.navigate(HomeRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<HomeRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            HomeScreen(
                                recipes = safeRecipes,
                                cookedHistory = cookedHistory,
                                userProfile = userProfile,
                                selectedCategory = homeCategory,
                                onSelectCategory = cuisineViewModel::selectHomeCategory,
                                onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                onToggleSave = cuisineViewModel::toggleSaved,
                                onOpenPantry = { navigateToTab(MainTab.Pantry) },
                                onSeeAllCategory = { cat ->
                                    cuisineViewModel.selectExploreCategory(cat)
                                    navigateToTab(MainTab.Recipes)
                                },
                                onOpenProfile = { navigateToTab(MainTab.Profile) }
                            )
                        }
                    }

                    composable<RecipesRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            RecipesScreen(
                                recipes = filteredRecipes,
                                safeRecipeCount = safeRecipes.size,
                                totalRecipeCount = recipes.size,
                                activeDietaryPreferences = userProfile.dietaryPreferences,
                                filters = filters,
                                onSelectCategory = cuisineViewModel::selectExploreCategory,
                                onSearchChange = cuisineViewModel::updateSearchQuery,
                                onUpdateFilters = cuisineViewModel::updateFilterCriteria,
                                onUpdateDietaryPreferences = cuisineViewModel::updateDietaryPreferences,
                                onToggleLayout = cuisineViewModel::toggleExploreLayout,
                                onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                onToggleSave = cuisineViewModel::toggleSaved
                            )
                        }
                    }

                    composable<PantryRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            PantryScreen(
                                ingredients = pantryItems,
                                customIngredients = customPantryIngredients,
                                matchedRecipes = pantryMatches,
                                aiRecipeState = aiRecipeState,
                                onAddIngredient = cuisineViewModel::addPantryIngredient,
                                onRemoveIngredient = cuisineViewModel::removePantryIngredient,
                                onClearAll = cuisineViewModel::clearPantry,
                                onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                onToggleSave = cuisineViewModel::toggleSaved,
                                onGenerateAiRecipe = aiChefViewModel::generatePantryRecipe,
                                onDismissAiRecipe = aiChefViewModel::clearAiRecipe,
                                onAskAiWithPantry = { list ->
                                    aiChefViewModel.setActiveRecipeContext(null)
                                    navigateToTab(MainTab.AiChef)
                                    aiChefViewModel.sendMessage("What can I cook using these ingredients: $list?")
                                },
                                onBack = { navigateToTab(MainTab.Home) }
                            )
                        }
                    }

                    composable<AiChefRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            AiChefScreen(
                                uiState = aiUiState,
                                onSendMessage = aiChefViewModel::sendMessage,
                                onRetry = aiChefViewModel::retryLastPrompt,
                                onClearChat = aiChefViewModel::clearConversation,
                                onClearContext = { aiChefViewModel.setActiveRecipeContext(null) },
                                onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                onBack = { navigateToTab(MainTab.Home) }
                            )
                        }
                    }

                    composable<ProfileRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            ProfileScreen(
                                userProfile = userProfile,
                                savedRecipes = savedRecipes,
                                cookedHistory = cookedHistory,
                                pantryCount = pantryItems.size,
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                onBrowseRecipes = { navigateToTab(MainTab.Recipes) },
                                onToggleSave = cuisineViewModel::toggleSaved,
                                onShareProfile = {
                                    val displayName = userProfile.name.ifBlank { "My kitchen" }
                                    val mealsCount = cookedHistory.size
                                    val mealsLabel = if (mealsCount == 1) "1 meal" else "$mealsCount meals"
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            if (mealsCount > 0) {
                                                "$displayName on Cuisine — $mealsLabel cooked in my diary!"
                                            } else {
                                                "Exploring recipes and cooking offline with Cuisine."
                                            }
                                        )
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Cooking Diary"))
                                }
                            )
                        }
                    }

                    composable<SettingsRoute> {
                        ProvideAnimatedVisibilityScope(this) {
                            SettingsScreen(
                                userProfile = userProfile,
                                onBack = { navController.popBackStack() },
                                onUpdateProfile = cuisineViewModel::updateProfile,
                                onUpdateDietary = cuisineViewModel::updateDietaryPreferences,
                                onReplaySetup = {
                                    cuisineViewModel.resetOnboarding()
                                    navController.navigate(WelcomeRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    composable<RecipeDetailRoute> { entry ->
                        ProvideAnimatedVisibilityScope(this) {
                            val route = entry.toRoute<RecipeDetailRoute>()
                            val recipe = recipes.find { it.id == route.recipeId } ?: recipes.firstOrNull()
                            if (recipe != null) {
                                RecipeDetailScreen(
                                    recipe = recipe,
                                    onBack = { navController.popBackStack() },
                                    onToggleSave = { cuisineViewModel.toggleSaved(recipe.id) },
                                    onMarkCooked = { cuisineViewModel.markRecipeCooked(recipe) },
                                    onAskChefAi = { title ->
                                        aiChefViewModel.setActiveRecipeContext(title)
                                        navigateToTab(MainTab.AiChef)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating persistent bottom navigation bar on main tabs only
        AnimatedVisibility(
            visible = activeTab != null,
            enter = if (reduceMotion) {
                fadeIn(tween(150))
            } else {
                slideInVertically(tween(CuisineTokens.DurationStandardMs, easing = FastOutSlowInEasing)) { it } +
                    fadeIn(tween(CuisineTokens.DurationFastMs))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(120))
            } else {
                slideOutVertically(tween(CuisineTokens.DurationFastMs, easing = FastOutSlowInEasing)) { it } +
                    fadeOut(tween(150))
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            activeTab?.let { tab ->
                CuisineBottomNavBar(
                    activeTab = tab,
                    onSelectTab = ::navigateToTab
                )
            }
        }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (activeTab != null) 124.dp else 24.dp, start = 20.dp, end = 20.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = com.example.ui.theme.SheetSurface,
                    contentColor = com.example.ui.theme.TextPrimary,
                    actionColor = com.example.ui.theme.AccentAmber,
                    shape = RoundedCornerShape(18.dp)
                )
            }
        }

        // Single continuous animated cold-launch screen that crossfades into Home or Welcome
        AnimatedVisibility(
            visible = userProfile == null || !splashDone,
            exit = if (reduceMotion) {
                fadeOut(tween(150))
            } else {
                fadeOut(tween(420, easing = FastOutSlowInEasing)) +
                    scaleOut(
                        targetScale = 1.04f,
                        animationSpec = tween(420, easing = FastOutSlowInEasing)
                    )
            },
            modifier = Modifier.fillMaxSize()
        ) {
            CuisineLaunchOverlay()
        }
    }
}
