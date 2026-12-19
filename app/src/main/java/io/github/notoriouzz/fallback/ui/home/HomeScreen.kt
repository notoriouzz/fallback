package io.github.notoriouzz.fallback.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.content.Card as ContentCard
import io.github.notoriouzz.fallback.navigation.AboutRoute
import io.github.notoriouzz.fallback.navigation.BreathingRoute
import io.github.notoriouzz.fallback.navigation.BurnTimerRoute
import io.github.notoriouzz.fallback.navigation.CardRoute
import io.github.notoriouzz.fallback.navigation.CategoryRoute
import io.github.notoriouzz.fallback.navigation.CompassRoute
import io.github.notoriouzz.fallback.navigation.FlashlightRoute
import io.github.notoriouzz.fallback.navigation.LevelRoute
import io.github.notoriouzz.fallback.navigation.LocationRoute
import io.github.notoriouzz.fallback.navigation.MetronomeRoute
import io.github.notoriouzz.fallback.navigation.NumbersRoute
import io.github.notoriouzz.fallback.navigation.PlanRoute
import io.github.notoriouzz.fallback.navigation.PreparednessRoute
import io.github.notoriouzz.fallback.navigation.SearchRoute
import io.github.notoriouzz.fallback.navigation.SettingsRoute
import io.github.notoriouzz.fallback.navigation.SosSoundRoute
import io.github.notoriouzz.fallback.navigation.SuppliesRoute
import io.github.notoriouzz.fallback.navigation.TriageRoute
import io.github.notoriouzz.fallback.ui.Categories
import io.github.notoriouzz.fallback.ui.CategoryMeta
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar
import io.github.notoriouzz.fallback.ui.theme.Section
import io.github.notoriouzz.fallback.ui.theme.sectionColors

private data class Tool(val labelRes: Int, val icon: ImageVector, val route: Any)

private val AllTools = listOf(
    Tool(R.string.my_location, Icons.Filled.MyLocation, LocationRoute),
    Tool(R.string.cpr_metronome, Icons.Filled.MonitorHeart, MetronomeRoute),
    Tool(R.string.flashlight_sos, Icons.Filled.FlashlightOn, FlashlightRoute),
    Tool(R.string.sos_sound_title, Icons.Filled.Campaign, SosSoundRoute),
    Tool(R.string.compass_title, Icons.Filled.Explore, CompassRoute),
    Tool(R.string.level_title, Icons.Filled.Straighten, LevelRoute),
    Tool(R.string.burn_timer_title, Icons.Filled.Timer, BurnTimerRoute),
    Tool(R.string.breathing_title, Icons.Filled.SelfImprovement, BreathingRoute),
    Tool(R.string.supplies_title, Icons.Filled.Calculate, SuppliesRoute),
    Tool(R.string.triage_button, Icons.Filled.Quiz, TriageRoute),
)

/**
 * Home shell with four tabs (Start, Health, Tools, More). Detail screens are separate
 * routes, so the bottom bar is only visible here. [onNavigate] takes any route object.
 */
@Composable
fun HomeScreen(naturalCards: List<ContentCard>, onNavigate: (Any) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        FallbackTopBar(title = stringResource(R.string.app_name), onSettings = { onNavigate(SettingsRoute) })
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            when (tab) {
                0 -> StartTab(naturalCards, onNavigate) { tab = it }
                1 -> HealthTab(naturalCards, onNavigate)
                2 -> ToolsGrid(AllTools, onNavigate)
                else -> MoreTab(onNavigate)
            }
            Spacer(Modifier.height(16.dp))
        }
        NavigationBar {
            listOf(
                R.string.nav_start to Icons.Filled.Home,
                R.string.nav_health to Icons.Filled.Spa,
                R.string.nav_tools to Icons.Filled.Handyman,
                R.string.nav_more to Icons.Filled.Apps
            ).forEachIndexed { index, (label, icon) ->
                NavigationBarItem(
                    selected = tab == index,
                    onClick = { tab = index },
                    icon = { Icon(icon, contentDescription = null) },
                    label = { Text(stringResource(label), maxLines = 1, autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp)) }
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.StartTab(naturalCards: List<ContentCard>, onNavigate: (Any) -> Unit, onTab: (Int) -> Unit) {
    SearchField { onNavigate(SearchRoute) }
    Spacer(Modifier.height(20.dp))

    val nood = sectionColors(Section.EMERGENCY)
    SectionLabel(stringResource(R.string.emergency_now), Section.EMERGENCY)
    val tiles = listOf(
        Triple(R.string.tile_cpr, Icons.Filled.MonitorHeart, "cpr-aed"),
        Triple(R.string.tile_choking, Icons.Filled.Air, "choking-adult"),
        Triple(R.string.tile_bleeding, Icons.Filled.Bloodtype, "severe-bleeding"),
        Triple(R.string.tile_unconscious, Icons.Filled.AirlineSeatFlat, "unconscious-breathing")
    )
    tiles.chunked(columns()).forEach { row ->
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { (label, icon, cardId) ->
                Card(
                    onClick = { onNavigate(CardRoute(cardId)) },
                    colors = CardDefaults.cardColors(containerColor = nood.container, contentColor = nood.onContainer),
                    modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 96.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(label), fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    OutlinedCard(
        onClick = { onNavigate(TriageRoute) },
        border = BorderStroke(2.dp, nood.accent),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Quiz, contentDescription = null, tint = nood.accent, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.triage_button), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.triage_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }

    Spacer(Modifier.height(24.dp))
    SectionLabel(stringResource(R.string.tools_title), Section.TOOLS, action = stringResource(R.string.all_tools)) { onTab(2) }
    ToolsGrid(AllTools.take(4), onNavigate)

    Spacer(Modifier.height(24.dp))
    SectionLabel(stringResource(R.string.health_title), Section.HEALTH, action = stringResource(R.string.nav_health)) { onTab(1) }
    val health = sectionColors(Section.HEALTH)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        naturalCards.forEach { card ->
            Surface(
                onClick = { onNavigate(CardRoute(card.id)) },
                shape = MaterialTheme.shapes.large,
                color = health.container,
                contentColor = health.onContainer,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Box48 { Text(card.title, style = MaterialTheme.typography.bodyLarge) }
            }
        }
    }

    Spacer(Modifier.height(24.dp))
    SectionLabel(stringResource(R.string.categories), Section.CATEGORIES)
    CategoriesGrid(Categories) { id ->
        onNavigate(if (id == "preparedness") PreparednessRoute else CategoryRoute(id))
    }

    Spacer(Modifier.height(24.dp))
    SectionLabel(stringResource(R.string.prepared_title), Section.PREPARED)
    PreparedRow(onNavigate)
}

@Composable
private fun ColumnScope.HealthTab(naturalCards: List<ContentCard>, onNavigate: (Any) -> Unit) {
    val health = sectionColors(Section.HEALTH)
    Text(stringResource(R.string.health_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.health_intro), style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(16.dp))
    Card(
        onClick = { onNavigate(BreathingRoute) },
        colors = CardDefaults.cardColors(containerColor = health.container, contentColor = health.onContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.breathing_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.breathing_intro), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    SectionLabel(stringResource(R.string.category_natural), Section.HEALTH)
    Text(
        stringResource(R.string.evidence_legend),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    naturalCards.forEach { card ->
        Card(onClick = { onNavigate(CardRoute(card.id)) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Spa, contentDescription = null, tint = health.accent)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(card.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        card.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    SectionLabel(stringResource(R.string.health_more), Section.CATEGORIES)
    CategoriesGrid(Categories.filter { it.id == "first-aid" || it.id == "children" }) { onNavigate(CategoryRoute(it)) }
}

@Composable
private fun MoreTab(onNavigate: (Any) -> Unit) {
    val items = listOf(
        Triple(R.string.category_preparedness, Icons.Filled.Shield, PreparednessRoute),
        Triple(R.string.numbers_title, Icons.Filled.Contacts, NumbersRoute),
        Triple(R.string.plan_title, Icons.Filled.FamilyRestroom, PlanRoute),
        Triple(R.string.settings, Icons.Filled.Settings, SettingsRoute),
        Triple(R.string.about_sources, Icons.Filled.Info, AboutRoute)
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, icon, route) ->
            Card(onClick = { onNavigate(route) }, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(label), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun PreparedRow(onNavigate: (Any) -> Unit) {
    val prep = sectionColors(Section.PREPARED)
    // Three across only fits at normal font size.
    val prepItems = listOf(
            Triple(R.string.category_preparedness, Icons.AutoMirrored.Filled.ListAlt, PreparednessRoute),
            Triple(R.string.numbers_title, Icons.Filled.Contacts, NumbersRoute),
            Triple(R.string.plan_title, Icons.Filled.FamilyRestroom, PlanRoute)
        )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { prepItems.chunked(if (columns() == 1) 1 else 3).forEach { row ->
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        row.forEach { (label, icon, route) ->
            Card(
                onClick = { onNavigate(route) },
                colors = CardDefaults.cardColors(containerColor = prep.container, contentColor = prep.onContainer),
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 88.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    } }
}

@Composable
private fun ToolsGrid(tools: List<Tool>, onNavigate: (Any) -> Unit) {
    val colors = sectionColors(Section.TOOLS)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tools.chunked(columns()).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { tool ->
                    Card(
                        onClick = { onNavigate(tool.route) },
                        colors = CardDefaults.cardColors(containerColor = colors.container, contentColor = colors.onContainer),
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 88.dp)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(tool.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(tool.labelRes), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (row.size < columns()) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SearchField(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.search_hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, section: Section, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = sectionColors(section).accent,
            modifier = Modifier.weight(1f)
        )
        if (action != null) {
            Surface(onClick = onAction, shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.background) {
                Box48 { Text("$action →", style = MaterialTheme.typography.labelLarge, color = sectionColors(section).accent) }
            }
        }
    }
}

/** Two columns normally; one when the user's font scale is large, so words never break mid-word. */
@Composable
private fun columns(): Int = if (LocalDensity.current.fontScale > 1.3f) 1 else 2

/** Pads content so the touch target is at least 48dp high. */
@Composable
private fun Box48(content: @Composable () -> Unit) {
    Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        content()
    }
}

@Composable
private fun CategoriesGrid(categories: List<CategoryMeta>, onCategory: (String) -> Unit) {
    val colors = sectionColors(Section.CATEGORIES)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.chunked(columns()).forEach { rowItems ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { meta ->
                    Card(onClick = { onCategory(meta.id) }, modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(Modifier.padding(16.dp)) {
                            Icon(meta.icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(meta.titleRes), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(meta.subtitleRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (rowItems.size < columns()) Spacer(Modifier.weight(1f))
            }
        }
    }
}
