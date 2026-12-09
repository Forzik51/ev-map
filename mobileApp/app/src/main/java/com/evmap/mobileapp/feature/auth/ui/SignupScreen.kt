package feature.auth.ui
import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import core.designsystem.Spacing
import core.ui.components.AuthTextField
import core.ui.components.DateField
import core.ui.components.FormScaffold
import core.ui.components.PasswordTextField
import core.ui.components.PhoneTextField
import core.ui.components.PrimaryButton
import core.ui.components.TextLink

/**
 * Wyświetla pola rejestracji i błędy walidacji.
 *
 * @param email adres poczty elektronicznej konta.
 * @param username nazwa użytkownika.
 * @param password hasło przekazywane w celu weryfikacji danych konta.
 */
@Preview(showBackground = true)
@Composable
fun SignupScreen(
    name: String = "",
    surname: String = "",
    email: String = "",
    birthDate: String = "",
    phone: String = "",
    username: String = "",
    password: String = "",
    showPassword: Boolean = false,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    fieldErrors: Map<String,String> = emptyMap(),
    onNameChange: (String) -> Unit = {},
    onSurnameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onPickBirthDate: () -> Unit = {},
    onPhoneChange: (String) -> Unit = {},
    onUsernameChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onTogglePassword: () -> Unit = {},
    onSignup: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    FormScaffold {
        Spacer(modifier = Modifier.height(Spacing.m))

        // Title
        Text(
            text = stringResource(R.string.form_sign_up_2ba402),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Spacing.s))
        Text(stringResource(R.string.create_account_hint), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(Spacing.l))
        
        // Name field
        AuthTextField(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.form_name_709a23),
            required = true,
            error = fieldErrors["name"],
            maxLength = 20,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))

        // Surname field
        AuthTextField(
            value = surname,
            onValueChange = onSurnameChange,
            label = stringResource(R.string.form_surname_77dfca),
            required = false,
            error = fieldErrors["surname"],
            maxLength = 20,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))

        // Email field
        AuthTextField(
            value = email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.form_email_84add5),
            required = true,
            error = fieldErrors["email"],
            maxLength = 254,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))

        // Date of birth field
        DateField(
            value = birthDate,
            label = stringResource(R.string.form_date_of_birth_951842),
            required = false,
            error = fieldErrors["dateOfBirth"],
            onClick = onPickBirthDate
        )

        Spacer(modifier = Modifier.height(Spacing.m))
        
        // Phone number field
        PhoneTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = stringResource(R.string.form_phone_number_8961d3),
            required = false,
            error = fieldErrors["phone"],
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))

        // Username field
        AuthTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = stringResource(R.string.form_username_84c290),
            required = true,
            error = fieldErrors["username"],
            maxLength = 20,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))

        // Password field
        PasswordTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.form_password_8be3c9),
            required = true,
            error = fieldErrors["password"],
            show = showPassword,
            onToggleShow = onTogglePassword,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSignup()
                }
            )
        )
        
        Spacer(modifier = Modifier.height(Spacing.l))

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.s))
        }
        
        // Sign up button
        PrimaryButton(
            text = if (isLoading) stringResource(R.string.form_creating_account_27b8a2) else stringResource(R.string.form_sign_up_0b8149),
            onClick = onSignup,
            enabled = !isLoading &&
                name.isNotBlank() &&
                email.isNotBlank() &&
                username.isNotBlank() &&
                password.isNotBlank()
        )
        
        Spacer(modifier = Modifier.height(Spacing.m))
        
        // Login link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Text(
                text = stringResource(R.string.form_already_have_an_account_e41e4c),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextLink(
                text = "Log in",
                onClick = onNavigateToLogin
            )
        }
        
        Spacer(modifier = Modifier.height(Spacing.s))
    }
}
