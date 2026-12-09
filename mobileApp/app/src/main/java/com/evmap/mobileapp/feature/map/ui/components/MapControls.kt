package feature.map.ui.components
import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import core.designsystem.Spacing
import core.ui.components.ActionIconButton

/**
 * Wyświetla przyciski zbliżania, przywracania kadru i lokalizacji urządzenia.
 *
 * @param onMyLocation akcja rozpoczęcia ustalania pozycji urządzenia.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun MapControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onRecenter: () -> Unit,
    onMyLocation: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        horizontalAlignment = Alignment.End
    ) {
        // Zoom In
        ActionIconButton(
            icon = Icons.Default.Add,
            contentDescription = stringResource(R.string.form_zoom_in_e59ac8),
            onClick = onZoomIn
        )
        
        // Zoom Out
        ActionIconButton(
            icon = Icons.Default.Remove,
            contentDescription = stringResource(R.string.form_zoom_out_87af1d),
            onClick = onZoomOut
        )
        
        Spacer(modifier = Modifier.height(Spacing.s))
        
        // Recenter
        ActionIconButton(
            icon = Icons.Default.CenterFocusStrong,
            contentDescription = stringResource(R.string.form_recenter_da67fd),
            onClick = onRecenter
        )
        
        // My Location (optional)
        onMyLocation?.let { onMyLocationClick ->
            ActionIconButton(
                icon = Icons.Default.MyLocation,
                contentDescription = stringResource(R.string.form_my_location_fba084),
                onClick = onMyLocationClick
            )
        }
    }
}
