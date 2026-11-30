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

enum class AppSymbol(val asset: String) {
    Home("feed-imgIconHouse"), Map("feed-imgIcon"), Create("feed-imgIcon1"),
    Chats("feed-imgIcon2"), Profile("feed-imgIcon3"), Pin("feed-imgIconMapPin"),
    Search("feed-imgIconSearch"), Filters("feed-imgIconSlidersHorizontal"),
    Bookmark("feed-imgIconBookmark"), Calendar("feed-imgIconCalendarDays"),
    Star("feed-imgIconStar"), Comment("feed-imgIconMessageCircle"),
    Down("feed-imgIconChevronDown"), Next("create-imgIconChevronRight"),
    Back("create-imgIconArrowLeft"), Settings("profile-imgIconSettings"),
    Grid("profile-imgIconLayoutGrid"), List("profile-imgIconList"), Eye("login-imgIcon"),
    Mic("chat-imgIconMic"), Attach("chat-imgIconPaperclip"), Play("chat-imgIconPlay"),
    More("chat-imgIconEllipsis"), Send("send-icon"),
}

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
