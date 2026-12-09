package core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.unit.sp
import com.evmap.mobileapp.R

@OptIn(ExperimentalTextApi::class)
val Roboto = FontFamily(
    Font(R.font.roboto, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.roboto, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.roboto, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/** Tworzy styl typografii aplikacji dla podanego rozmiaru i kroju. */
private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Roboto, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
)

val Typography = Typography(
    displayLarge = type(44, 54, FontWeight.Bold), displayMedium = type(36, 46, FontWeight.Bold),
    displaySmall = type(32, 42, FontWeight.Bold), headlineLarge = type(28, 38, FontWeight.Bold),
    headlineMedium = type(26, 35, FontWeight.Bold), headlineSmall = type(24, 32, FontWeight.Bold),
    titleLarge = type(22, 30, FontWeight.Bold), titleMedium = type(18, 25, FontWeight.Bold),
    titleSmall = type(16, 22, FontWeight.Medium), bodyLarge = type(16, 22),
    bodyMedium = type(14, 20), bodySmall = type(12, 17),
    labelLarge = type(16, 22, FontWeight.Medium), labelMedium = type(13, 18, FontWeight.Medium),
    labelSmall = type(11, 15, FontWeight.Medium),
)
