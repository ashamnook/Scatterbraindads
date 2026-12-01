package app.dadsidekick.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.dadsidekick.data.Category
import app.dadsidekick.data.Urgency

/** A pastel colour with the darker text colour that sits on it. */
data class Swatch(val tint: Color, val ink: Color, val ring: Color = ink)

/** Light, pastel and tied to roles, never gender: same palette as the prototype. */
object Palette {
    val Cream = Color(0xFFFFF8F0)
    val Card = Color(0xFFFFFFFF)
    val Ink = Color(0xFF2B2A33)
    val Muted = Color(0xFF6B6A75)
    val Line = Color(0xFFEFE5D9)
    /** Outline for controls: 3.5:1 on white, so the shape of a button is visible. */
    val Edge = Color(0xFF8F877D)
    val Done = Swatch(Color(0xFFDDF2DC), Color(0xFF2F6A2A))
    val Overdue = Swatch(Color(0xFFFFE1DA), Color(0xFF9A3324))

    val Doer = Swatch(Color(0xFFD6EFEA), Color(0xFF164F46), Color(0xFFA9DED3))
    val Planner = Swatch(Color(0xFFEAE3FB), Color(0xFF4B3A8A), Color(0xFFCDBFF3))
    val Baby = Swatch(Color(0xFFFFF3BF), Color(0xFF6B5200), Color(0xFFE8CD6A))

    fun category(c: Category): Swatch = when (c) {
        Category.BABY -> Baby
        Category.PARTNER -> Swatch(Color(0xFFEAE3FB), Color(0xFF4B3A8A), Color(0xFFB9A8EC))
        Category.ME -> Swatch(Color(0xFFDDEEFA), Color(0xFF1F5477), Color(0xFF94C4E6))
        Category.OTHERS -> Swatch(Color(0xFFDDF2DC), Color(0xFF2F6A2A), Color(0xFF93CC8E))
    }

    fun urgency(u: Urgency): Swatch = when (u) {
        Urgency.WHENEVER -> Swatch(Color(0xFFEFEBE5), Color(0xFF4E4D57))
        Urgency.SOON -> Swatch(Color(0xFFFDE6C9), Color(0xFF7A4E00))
        Urgency.URGENT -> Overdue
    }
}

private val Base = Typography()

@Composable
fun SidekickTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Doer.ink,
            onPrimary = Color.White,
            background = Palette.Cream,
            surface = Palette.Card,
            onSurface = Palette.Ink,
            onSurfaceVariant = Palette.Muted,
            error = Palette.Overdue.ink,
        ),
        typography = Base.copy(
            headlineMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
            titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
            titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
            labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        ),
        content = content,
    )
}
