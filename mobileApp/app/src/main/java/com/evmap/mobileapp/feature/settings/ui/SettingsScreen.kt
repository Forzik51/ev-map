package feature.settings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R
import core.ui.components.*

/**
 * Prezentuje ustawienia profilu i sesji oraz dostęp do funkcji administracyjnych.
 *
 * @param onNavigate akcja przejścia do wskazanej trasy.
 * @param onBack akcja powrotu do poprzedniego ekranu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenProfileEdit: () -> Unit, onOpenSaved: () -> Unit, onOpenAdmin: () -> Unit,
    showAdmin: Boolean, onNavigate: (String) -> Unit, onLogOut: () -> Unit,
    onBack: () -> Unit, modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.form_settings_c7f73b)) },
            navigationIcon = { IconButton(onClick = onBack) { AppIcon(AppSymbol.Back, stringResource(R.string.form_back_b52b36)) } }) },
        bottomBar = { AppBottomBar("settings", onNavigate) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.account), style = MaterialTheme.typography.titleMedium)
            SettingsRow(stringResource(R.string.form_edit_profile_15141e), onOpenProfileEdit,
                subtitle = stringResource(R.string.profile_edit_hint))
            SettingsRow(stringResource(R.string.form_saved_events_f9cdab), onOpenSaved,
                subtitle = stringResource(R.string.saved_lists_hint))
            if (showAdmin) SettingsRow(stringResource(R.string.form_admin_moderation_e37380), onOpenAdmin)
            Text(stringResource(R.string.personalisation), style = MaterialTheme.typography.titleMedium)
            ListItem(headlineContent = { Text(stringResource(R.string.appearance)) },
                supportingContent = { Text(stringResource(R.string.evening_theme)) },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
            ListItem(headlineContent = { Text(stringResource(R.string.language)) },
                supportingContent = { Text(stringResource(R.string.english)) },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer))
            AppOutlinedButton(onClick = onLogOut, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.form_log_out_6e78c9))
            }
        }
    }
}
