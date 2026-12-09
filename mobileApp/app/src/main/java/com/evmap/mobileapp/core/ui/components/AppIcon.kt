package core.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/** Zbiór symboli wykorzystywanych przez wspólny komponent ikon. */
enum class AppSymbol(val asset: String) {
    /** Reprezentuje ikonę oznaczającą ekran startowy. */
    Home("feed-imgIconHouse"),
    /** Reprezentuje ikonę oznaczającą mapę. */
    Map("feed-imgIcon"),
    /** Reprezentuje ikonę oznaczającą tworzenie. */
    Create("feed-imgIcon1"),
    /** Reprezentuje ikonę oznaczającą rozmowy. */
    Chats("feed-imgIcon2"),
    /** Reprezentuje ikonę oznaczającą profil. */
    Profile("feed-imgIcon3"),
    /** Reprezentuje ikonę oznaczającą znacznik miejsca. */
    Pin("feed-imgIconMapPin"),
    /** Reprezentuje ikonę oznaczającą wyszukiwanie. */
    Search("feed-imgIconSearch"),
    /** Reprezentuje ikonę oznaczającą filtry. */
    Filters("feed-imgIconSlidersHorizontal"),
    /** Reprezentuje ikonę oznaczającą zapisanie. */
    Bookmark("feed-imgIconBookmark"),
    /** Reprezentuje ikonę oznaczającą kalendarz. */
    Calendar("feed-imgIconCalendarDays"),
    /** Reprezentuje ikonę oznaczającą ocenę. */
    Star("feed-imgIconStar"),
    /** Reprezentuje ikonę oznaczającą komentarz. */
    Comment("feed-imgIconMessageCircle"),
    /** Reprezentuje ikonę oznaczającą rozwinięcie. */
    Down("feed-imgIconChevronDown"),
    /** Reprezentuje ikonę oznaczającą następny krok. */
    Next("create-imgIconChevronRight"),
    /** Reprezentuje ikonę oznaczającą powrót. */
    Back("create-imgIconArrowLeft"),
    /** Reprezentuje ikonę oznaczającą ustawienia. */
    Settings("profile-imgIconSettings"),
    /** Reprezentuje ikonę oznaczającą siatkę. */
    Grid("profile-imgIconLayoutGrid"),
    /** Reprezentuje ikonę oznaczającą listę. */
    List("profile-imgIconList"),
    /** Reprezentuje ikonę oznaczającą widoczność. */
    Eye("login-imgIcon"),
    /** Reprezentuje ikonę oznaczającą mikrofon. */
    Mic("chat-imgIconMic"),
    /** Reprezentuje ikonę oznaczającą załącznik. */
    Attach("chat-imgIconPaperclip"),
    /** Reprezentuje ikonę oznaczającą odtwarzanie. */
    Play("chat-imgIconPlay"),
    /** Reprezentuje ikonę oznaczającą więcej opcji. */
    More("chat-imgIconEllipsis"),
    /** Reprezentuje ikonę oznaczającą wysyłanie. */
    Send("send-icon"),
}

/**
 * Rysuje wskazany symbol z dostępną etykietą, rozmiarem i kolorem.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun AppIcon(
    symbol: AppSymbol, description: String? = null, modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current, size: Dp = 24.dp,
) {
    AsyncImage(
        model = "file:///android_asset/figma/${symbol.asset}.svg",
        contentDescription = description, modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}
