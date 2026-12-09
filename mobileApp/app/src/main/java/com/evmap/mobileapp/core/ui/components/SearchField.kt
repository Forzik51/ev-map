package core.ui.components

import core.ui.components.AppTextField

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R

/**
 * Wyświetla pole wyszukiwania z obsługą zatwierdzenia i dostępu do filtrów.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun SearchField(
    value: String, onValueChange: (String) -> Unit, placeholder: String,
    modifier: Modifier = Modifier, onSearch: (() -> Unit)? = null,
    onFilters: (() -> Unit)? = null,
) {
    AppTextField(
        value = value, onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { AppIcon(AppSymbol.Search, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 22.dp) },
        trailingIcon = {
            if (onFilters != null) {
                FilledTonalIconButton(onClick = onFilters, shape = RoundedCornerShape(12.dp)) {
                    AppIcon(AppSymbol.Filters, stringResource(R.string.form_filters_96e578), size = 22.dp)
                }
            } else if (onSearch != null) {
                IconButton(onClick = onSearch) { AppIcon(AppSymbol.Search, stringResource(R.string.form_search_bce064)) }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}
