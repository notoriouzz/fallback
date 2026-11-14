package io.github.notoriouzz.fallback.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.notoriouzz.fallback.FallbackApp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.data.ThemeMode
import io.github.notoriouzz.fallback.ui.components.FallbackTopBar

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as FallbackApp).container
    val vm: SettingsViewModel = viewModel { SettingsViewModel(container.settingsRepository) }
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val language = currentLanguage()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        FallbackTopBar(title = stringResource(R.string.settings), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            SectionLabel(stringResource(R.string.appearance))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(
                    label = stringResource(R.string.theme_system),
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { vm.setThemeMode(ThemeMode.SYSTEM) }
                )
                ChoiceChip(
                    label = stringResource(R.string.theme_light),
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { vm.setThemeMode(ThemeMode.LIGHT) }
                )
                ChoiceChip(
                    label = stringResource(R.string.theme_dark),
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { vm.setThemeMode(ThemeMode.DARK) }
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel(stringResource(R.string.language))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(
                    label = stringResource(R.string.language_system),
                    selected = language == "system",
                    onClick = { vm.setLanguage("") }
                )
                ChoiceChip(
                    label = stringResource(R.string.language_dutch),
                    selected = language == "nl",
                    onClick = { vm.setLanguage("nl") }
                )
                ChoiceChip(
                    label = stringResource(R.string.language_english),
                    selected = language == "en",
                    onClick = { vm.setLanguage("en") }
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel(stringResource(R.string.about_fallback))
            Spacer(Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.developed_by),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel(stringResource(R.string.support))
            Spacer(Modifier.height(8.dp))
            KoFiCard()
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun KoFiCard() {
    val context = LocalContext.current
    val link = stringResource(R.string.ko_fi_link)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.ko_fi_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.ko_fi_text), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.ko_fi_button))
            }
        }
    }
}

/** Returns "nl", "en" or "system" for the currently chosen in-app language. */
private fun currentLanguage(): String {
    val language = runCatching { AppCompatDelegate.getApplicationLocales()[0]?.language }.getOrNull()
    return when (language) {
        "nl" -> "nl"
        "en" -> "en"
        else -> "system"
    }
}
