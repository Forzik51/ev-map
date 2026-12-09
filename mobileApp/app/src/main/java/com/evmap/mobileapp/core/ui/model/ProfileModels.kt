package core.ui.model

/** Stan oglądanego profilu, relacji obserwowania, rozmowy i sposobu prezentacji wydarzeń. */
data class ProfileUiState(
    val user: ProfileUserUi? = null,
    val isMe: Boolean = false,
    val isFollowing: Boolean = false,
    val selectedViewIsGrid: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isChangingFollow: Boolean = false,
    val followStatusAvailable: Boolean = true,
    val openingChat: Boolean = false,
    val openedChatId: Long? = null,
)

/**
 * Prezentacja osoby z nazwą, zdjęciem, opisem i licznikami obserwowania.
 *
 * @property username nazwa użytkownika.
 */
data class ProfileUserUi(
    val id: String,
    val username: String,
    val avatarUrl: String? = null,
    val title: String? = null,
    val bio: String? = null,
    val followers: Int = 0,
    val following: Int = 0
)

/** Osoba na liście relacji wraz z informacją, czy bieżący użytkownik ją obserwuje. */
data class UserFollowUi(
    val user: ProfileUserUi,
    val isFollowing: Boolean = false
)
