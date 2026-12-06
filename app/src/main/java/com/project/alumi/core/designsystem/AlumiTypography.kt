package com.project.alumi.core.designsystem

import android.content.res.AssetManager
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.project.alumi.core.theme.ReadingFont

/**
 * Literata and Lora are reading families, Inter is the interface family.
 * The files are variable fonts in assets/fonts (SIL Open Font License 1.1), shared with the
 * EPUB WebView so the book page and the app use the same letters.
 */
@Immutable
data class AlumiFontFamilies(
    val literata: FontFamily,
    val lora: FontFamily,
    val inter: FontFamily
) {
    fun reading(font: ReadingFont): FontFamily = when (font) {
        ReadingFont.Literata -> literata
        ReadingFont.Lora -> lora
    }
}

object AlumiFontFiles {
    const val Literata = "fonts/literata.ttf"
    const val LiterataItalic = "fonts/literata_italic.ttf"
    const val Lora = "fonts/lora.ttf"
    const val LoraItalic = "fonts/lora_italic.ttf"
    const val Inter = "fonts/inter.ttf"
}

@OptIn(ExperimentalTextApi::class)
private fun variableFamily(
    assets: AssetManager,
    upright: String,
    italic: String?
): FontFamily {
    val weights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
    val fonts = weights.map { Font(path = upright, assetManager = assets, weight = it) } +
        (italic?.let { path ->
            weights.map { Font(path = path, assetManager = assets, weight = it, style = FontStyle.Italic) }
        } ?: emptyList())
    return FontFamily(fonts)
}

fun alumiFontFamilies(assets: AssetManager) = AlumiFontFamilies(
    literata = variableFamily(assets, AlumiFontFiles.Literata, AlumiFontFiles.LiterataItalic),
    lora = variableFamily(assets, AlumiFontFiles.Lora, AlumiFontFiles.LoraItalic),
    inter = variableFamily(assets, AlumiFontFiles.Inter, italic = null)
)

/** Material 3 type scale: Literata for display and headings, Inter for the interface. */
fun alumiTypography(fonts: AlumiFontFamilies): Typography {
    val display = fonts.literata
    val ui = fonts.inter
    return Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 57.sp, lineHeight = 64.sp),
        displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 45.sp, lineHeight = 52.sp),
        displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 36.sp, lineHeight = 44.sp),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 32.sp, lineHeight = 40.sp),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp),
        headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 24.sp, lineHeight = 32.sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
        titleMedium = TextStyle(fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
        titleSmall = TextStyle(fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        bodyLarge = TextStyle(fontFamily = ui, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
        bodyMedium = TextStyle(fontFamily = ui, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.15.sp),
        bodySmall = TextStyle(fontFamily = ui, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp),
        labelLarge = TextStyle(fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
        labelSmall = TextStyle(fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
    )
}

/** Body text as it appears on a book page, for previews and covers. */
fun alumiReadingTextStyle(family: FontFamily, fontSizeSp: Float) = TextStyle(
    fontFamily = family,
    fontWeight = FontWeight.Normal,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * 1.6f).sp
)
