package nl.tartaruzz.fallback

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nl.tartaruzz.fallback.navigation.AboutRoute
import nl.tartaruzz.fallback.navigation.CardRoute
import nl.tartaruzz.fallback.navigation.CategoryRoute
import nl.tartaruzz.fallback.navigation.ChecklistRoute
import nl.tartaruzz.fallback.navigation.DisclaimerRoute
import nl.tartaruzz.fallback.navigation.FlashlightRoute
import nl.tartaruzz.fallback.navigation.HomeRoute
import nl.tartaruzz.fallback.navigation.InfoCardRoute
import nl.tartaruzz.fallback.navigation.LocationRoute
import nl.tartaruzz.fallback.navigation.MetronomeRoute
import nl.tartaruzz.fallback.navigation.PreparednessRoute
import nl.tartaruzz.fallback.navigation.SearchRoute
import nl.tartaruzz.fallback.ui.about.AboutScreen
import nl.tartaruzz.fallback.ui.card.CardScreen
import nl.tartaruzz.fallback.ui.category.CategoryScreen
import nl.tartaruzz.fallback.ui.disclaimer.DisclaimerScreen
import nl.tartaruzz.fallback.ui.flashlight.FlashlightScreen
import nl.tartaruzz.fallback.ui.home.HomeScreen
import nl.tartaruzz.fallback.ui.location.LocationScreen
import nl.tartaruzz.fallback.ui.metronome.MetronomeScreen
import nl.tartaruzz.fallback.ui.preparedness.ChecklistScreen
import nl.tartaruzz.fallback.ui.preparedness.InfoCardScreen
import nl.tartaruzz.fallback.ui.preparedness.PreparednessScreen
import nl.tartaruzz.fallback.ui.search.SearchScreen
import nl.tartaruzz.fallback.ui.theme.FallbackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FallbackTheme {
                FallbackNavHost()
            }
        }
    }
}

@Composable
fun FallbackNavHost() {
    val container = (LocalContext.current.applicationContext as FallbackApp).container
    val navController = rememberNavController()

    val hasShownDisclaimer by produceState<Boolean?>(initialValue = null, container) {
        value = container.settingsRepository.hasShownDisclaimer.first()
    }

    if (hasShownDisclaimer == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (hasShownDisclaimer == true) HomeRoute else DisclaimerRoute
    ) {
        composable<DisclaimerRoute> {
            val scope = rememberCoroutineScope()
            DisclaimerScreen(
                onAccept = {
                    scope.launch {
                        container.settingsRepository.setDisclaimerShown()
                        navController.navigate(HomeRoute) {
                            popUpTo(DisclaimerRoute) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                onSearch = { navController.navigate(SearchRoute) },
                onCategory = { navController.navigate(CategoryRoute(it)) },
                onMyLocation = { navController.navigate(LocationRoute) },
                onMetronome = { navController.navigate(MetronomeRoute) },
                onFlashlight = { navController.navigate(FlashlightRoute) },
                onAbout = { navController.navigate(AboutRoute) }
            )
        }

        composable<CategoryRoute> { entry ->
            val route = entry.toRoute<CategoryRoute>()
            CategoryScreen(
                categoryId = route.categoryId,
                cards = container.contentRepository.cardsForCategory(route.categoryId),
                onBack = { navController.popBackStack() },
                onCard = { navController.navigate(CardRoute(it)) }
            )
        }

        composable<CardRoute> { entry ->
            val route = entry.toRoute<CardRoute>()
            val card = container.contentRepository.card(route.cardId)
            if (card != null) {
                CardScreen(
                    card = card,
                    onBack = { navController.popBackStack() },
                    onTool = { shortcut ->
                        when (shortcut) {
                            "location" -> navController.navigate(LocationRoute)
                            "cpr-metronome" -> navController.navigate(MetronomeRoute)
                            "flashlight" -> navController.navigate(FlashlightRoute)
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable<LocationRoute> {
            LocationScreen(onBack = { navController.popBackStack() })
        }

        composable<MetronomeRoute> {
            MetronomeScreen(
                onBack = { navController.popBackStack() },
                onOpenCprCard = { navController.navigate(CardRoute("cpr-aed")) }
            )
        }

        composable<FlashlightRoute> {
            FlashlightScreen(onBack = { navController.popBackStack() })
        }

        composable<PreparednessRoute> {
            PreparednessScreen(
                onBack = { navController.popBackStack() },
                onChecklist = { navController.navigate(ChecklistRoute(it)) },
                onInfoCard = { navController.navigate(InfoCardRoute(it)) }
            )
        }

        composable<ChecklistRoute> { entry ->
            val route = entry.toRoute<ChecklistRoute>()
            val checklist = container.contentRepository.checklist(route.checklistId)
            if (checklist != null) {
                ChecklistScreen(checklist = checklist, onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable<InfoCardRoute> { entry ->
            val route = entry.toRoute<InfoCardRoute>()
            val info = container.contentRepository.infoCard(route.infoId)
            if (info != null) {
                InfoCardScreen(info = info, onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable<SearchRoute> {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onCard = { navController.navigate(CardRoute(it)) }
            )
        }

        composable<AboutRoute> {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}

