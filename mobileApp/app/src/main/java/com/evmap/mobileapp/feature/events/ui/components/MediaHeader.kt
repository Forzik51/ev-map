package feature.events.ui.components

import core.ui.components.AppOutlinedButton

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.evmap.mobileapp.R
import core.ui.components.AppIcon
import core.ui.components.AppSymbol

/**
 * Wyświetla nagłówek multimedialny wydarzenia.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun MediaHeader(media: List<String>, onAddClick: (() -> Unit)? = null, onRemoveAt: ((Int) -> Unit)? = null, modifier: Modifier = Modifier) {
    if (media.isEmpty()) {
        if (onAddClick != null) AppOutlinedButton(
            onClick = onAddClick, modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            AppIcon(AppSymbol.Create)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.form_add_photo_d14349))
        }
        return
    }
    LazyRow(modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(media) { index, url ->
            Box(Modifier.width(240.dp).fillMaxHeight().clip(MaterialTheme.shapes.large)) {
                AsyncImage(url, contentDescription = stringResource(R.string.photo_number, index + 1),
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                if (onRemoveAt != null) FilledIconButton(onClick = { onRemoveAt(index) },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    Icon(Icons.Default.Close, stringResource(R.string.form_remove_image_5f94b0))
                }
            }
        }
        if (onAddClick != null) item {
            AppOutlinedButton(onClick = onAddClick, modifier = Modifier.width(120.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.large) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppIcon(AppSymbol.Create)
                    Text(stringResource(R.string.form_add_photo_d14349))
                }
            }
        }
    }
}
