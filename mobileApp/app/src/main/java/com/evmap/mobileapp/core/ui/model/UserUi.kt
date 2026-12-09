package core.ui.model

/**
 * Skrócona reprezentacja użytkownika do wyświetlenia w interfejsie.
 *
 * @property username nazwa użytkownika.
 */
data class UserUi(
    val id: String,
    val username: String,
    val avatarUrl: String? = null,
    val bio: String? = null
)
