package io.github.notoriouzz.fallback

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.runBlocking
import io.github.notoriouzz.fallback.data.ThemeMode
import io.github.notoriouzz.fallback.navigation.BreathingRoute
import io.github.notoriouzz.fallback.navigation.BurnTimerRoute
import io.github.notoriouzz.fallback.navigation.CompassRoute
import io.github.notoriouzz.fallback.navigation.LevelRoute
import io.github.notoriouzz.fallback.navigation.NumbersRoute
import io.github.notoriouzz.fallback.navigation.PlanRoute
import io.github.notoriouzz.fallback.navigation.SosSoundRoute
import io.github.notoriouzz.fallback.navigation.SuppliesRoute
import io.github.notoriouzz.fallback.navigation.TriageRoute
import io.github.notoriouzz.fallback.ui.personal.NumbersScreen
import io.github.notoriouzz.fallback.ui.personal.PlanScreen
import io.github.notoriouzz.fallback.ui.tools.BreathingScreen
import io.github.notoriouzz.fallback.ui.tools.BurnTimerScreen
import io.github.notoriouzz.fallback.ui.tools.CompassScreen
import io.github.notoriouzz.fallback.ui.tools.LevelScreen
import io.github.notoriouzz.fallback.ui.tools.SosSoundScreen
import io.github.notoriouzz.fallback.ui.tools.SuppliesScreen
import io.github.notoriouzz.fallback.ui.triage.TriageScreen
import io.github.notoriouzz.fallback.navigation.AboutRoute
import io.github.notoriouzz.fallback.navigation.CardRoute
import io.github.notoriouzz.fallback.navigation.CategoryRoute
import io.github.notoriouzz.fallback.navigation.ChecklistRoute
import io.github.notoriouzz.fallback.navigation.DisclaimerRoute
import io.github.notoriouzz.fallback.navigation.FlashlightRoute
import io.github.notoriouzz.fallback.navigation.HomeRoute
import io.github.notoriouzz.fallback.navigation.InfoCardRoute
import io.github.notoriouzz.fallback.navigation.LocationRoute
import io.github.notoriouzz.fallback.navigation.MetronomeRoute
import io.github.notoriouzz.fallback.navigation.PreparednessRoute
import io.github.notoriouzz.fallback.navigation.SearchRoute
import io.github.notoriouzz.fallback.navigation.SettingsRoute
import io.github.notoriouzz.fallback.ui.about.AboutScreen
import io.github.notoriouzz.fallback.ui.card.CardScreen
import io.github.notoriouzz.fallback.ui.category.CategoryScreen
import io.github.notoriouzz.fallback.ui.disclaimer.DisclaimerScreen
import io.github.notoriouzz.fallback.ui.flashlight.FlashlightScreen
import io.github.notoriouzz.fallback.ui.home.HomeScreen
import io.github.notoriouzz.fallback.ui.location.LocationScreen
import io.github.notoriouzz.fallback.ui.metronome.MetronomeScreen
import io.github.notoriouzz.fallback.ui.preparedness.ChecklistScreen
import io.github.notoriouzz.fallback.ui.preparedness.InfoCardScreen
import io.github.notoriouzz.fallback.ui.preparedness.PreparednessScreen
import io.github.notoriouzz.fallback.ui.search.SearchScreen
import io.github.notoriouzz.fallback.ui.settings.SettingsScreen
import io.github.notoriouzz.fallback.ui.theme.FallbackTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as FallbackApp).container
        applyStoredThemeMode(container)
        enableEdgeToEdge()
        setContent {
            FallbackTheme {
                // Root Surface so text gets the theme's onBackground color (dark-mode fix).
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FallbackNavHost()
                }
            }
        }
    }

    private fun applyStoredThemeMode(container: AppContainer) {
        val mode = runBlocking { container.settingsRepository.themeMode.first() }
        val nightMode = when (mode) {
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
            AppCompatDelegate.setDefaultNightMode(nightMode)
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
                naturalCards = container.contentRepository.cardsForCategory("natural"),
                onNavigate = { navController.navigate(it) }
            )
        }

        composable<TriageRoute> {
            TriageScreen(
                questions = container.contentRepository.triage(),
                onBack = { navController.popBackStack() },
                onCard = { navController.navigate(CardRoute(it)) },
                onSearch = { navController.navigate(SearchRoute) }
            )
        }

        composable<BreathingRoute> { BreathingScreen(onBack = { navController.popBackStack() }) }
        composable<CompassRoute> { CompassScreen(onBack = { navController.popBackStack() }) }
        composable<LevelRoute> { LevelScreen(onBack = { navController.popBackStack() }) }
        composable<BurnTimerRoute> { BurnTimerScreen(onBack = { navController.popBackStack() }) }
        composable<SosSoundRoute> {
            SosSoundScreen(
                onBack = { navController.popBackStack() },
                onFlashlight = { navController.navigate(FlashlightRoute) }
            )
        }
        composable<SuppliesRoute> {
            SuppliesScreen(
                onBack = { navController.popBackStack() },
                onOpenKit = { navController.navigate(ChecklistRoute("kit-home")) }
            )
        }
        composable<NumbersRoute> {
            NumbersScreen(container.personalRepository, onBack = { navController.popBackStack() })
        }
        composable<PlanRoute> {
            PlanScreen(container.personalRepository, onBack = { navController.popBackStack() })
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
                            "breathing" -> navController.navigate(BreathingRoute)
                            "burn-timer" -> navController.navigate(BurnTimerRoute)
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

        composable<SettingsRoute> {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

