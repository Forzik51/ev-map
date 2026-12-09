package feature.auth.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R
import core.ui.components.*

/**
 * Prezentuje formularz logowania z przejściem do rejestracji i odzyskiwania hasła.
 *
 * @param password hasło przekazywane w celu weryfikacji danych konta.
 */
@Composable
fun LoginScreen(
    emailOrUsername: String = "", password: String = "", showPassword: Boolean = false,
    isLoading: Boolean = false, errorMessage: String? = null, fieldErrors: Map<String,String> = emptyMap(),
    onEmailChange: (String) -> Unit = {}, onPasswordChange: (String) -> Unit = {},
    onTogglePassword: () -> Unit = {}, onLogin: () -> Unit = {},
    onNavigateToSignup: () -> Unit = {}, onNavigateToForgot: () -> Unit = {},
) {
    val focus = LocalFocusManager.current
    FormScaffold {
        Spacer(Modifier.height(48.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppIcon(AppSymbol.Pin, size = 34.dp, tint = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.auth_tagline), style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.welcome_back), style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.sign_in_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        AuthTextField(
            emailOrUsername, onEmailChange, stringResource(R.string.form_email_username_bc2d6a),
            required = true, enabled = !isLoading, error = fieldErrors["usernameOrEmail"],
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
        )
        Spacer(Modifier.height(16.dp))
        PasswordTextField(
            password, onPasswordChange, stringResource(R.string.form_password_8be3c9),
            showPassword, onTogglePassword, required = true, error = fieldErrors["password"],
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); if (!isLoading) onLogin() }),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextLink(if (showPassword) stringResource(R.string.form_hide_34d8b6) else stringResource(R.string.form_show_d97d1e), onTogglePassword)
            TextLink(stringResource(R.string.forgot_password), onNavigateToForgot)
        }
        errorMessage?.takeIf(String::isNotBlank)?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (isLoading) stringResource(R.string.form_logging_in_2b01ab) else stringResource(R.string.sign_in),
            onLogin, enabled = !isLoading && emailOrUsername.isNotBlank() && password.isNotBlank())
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.form_don_t_have_an_account_yet_18d066), modifier = Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextLink(stringResource(R.string.create_account), onNavigateToSignup)
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.required_fields), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
