package core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R

/** Pozycja dolnego paska nawigacji z trasą, etykietą i ikoną. */
data class BottomNavItem(val icon: AppSymbol, val label: String, val route: String)

/** Dopasowuje trasę ekranu do pozycji dolnego paska nawigacji. */
internal fun bottomDestination(route: String?): String = when {
    route == null -> ""
    route.startsWith("profile") || route.startsWith("settings") || route.startsWith("saved") || route.startsWith("follow") -> "profile"
    route.startsWith("chats") || route.startsWith("chat/") -> "chats"
    route.startsWith("map") -> "map"
    route.startsWith("events/create") -> "events/create"
    else -> "feed"
}

/**
 * Rysuje dolny pasek nawigacji z wyróżnieniem bieżącego miejsca docelowego.
 *
 * @param onNavigate akcja przejścia do wskazanej trasy.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun AppBottomBar(currentRoute: String?, onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(
        BottomNavItem(AppSymbol.Home, stringResource(R.string.nav_feed), "feed"),
        BottomNavItem(AppSymbol.Map, stringResource(R.string.nav_map), "map"),
        BottomNavItem(AppSymbol.Create, stringResource(R.string.nav_create), "events/create"),
        BottomNavItem(AppSymbol.Chats, stringResource(R.string.nav_chats), "chats"),
        BottomNavItem(AppSymbol.Profile, stringResource(R.string.nav_profile), "profile"),
    )
    val active = bottomDestination(currentRoute)
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), color = colors.surfaceContainerHigh) {
        Row(Modifier.navigationBarsPadding().fillMaxWidth().height(80.dp).selectableGroup().padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically) {
            items.forEach { item ->
                val selected = active == item.route
                val create = item.route == "events/create"
                val tint = when { create -> colors.onPrimary; selected -> colors.secondary; else -> colors.onSurfaceVariant }
                Column(
                    Modifier.weight(1f).fillMaxHeight().testTag("nav_${item.route}").selectable(
                        selected = selected, role = Role.Tab,
                        onClick = { if (!selected || create) onNavigate(item.route) },
                    ), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp), color = when {
                            create -> colors.primary
                            selected -> colors.primaryContainer
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        },
                    ) {
                        Box(Modifier.size(48.dp, 34.dp), contentAlignment = Alignment.Center) {
                            AppIcon(item.icon, tint = tint)
                        }
                    }
                    Text(item.label, style = MaterialTheme.typography.labelSmall,
                        color = if (selected) colors.secondary else if (create) colors.primary else colors.onSurfaceVariant)
                }
            }
        }
    }
}
