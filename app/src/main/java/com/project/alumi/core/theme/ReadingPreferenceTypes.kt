package com.project.alumi.core.theme

import com.project.alumi.core.designsystem.AlumiThemeMode
import kotlin.math.abs

/** What the person chose. [System] follows the device's light/dark setting. */
enum class ThemePreference(val storageKey: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
    Sepia("sepia");

    fun resolve(systemInDarkTheme: Boolean): AlumiThemeMode = when (this) {
        System -> if (systemInDarkTheme) AlumiThemeMode.Dark else AlumiThemeMode.Light
        Light -> AlumiThemeMode.Light
        Dark -> AlumiThemeMode.Dark
        Sepia -> AlumiThemeMode.Sepia
    }

    companion object {
        val Default = System

        fun fromStorage(value: String?): ThemePreference =
            entries.firstOrNull { it.storageKey == value?.lowercase() } ?: Default
    }
}

enum class ReadingFont(val storageKey: String) {
    Literata("literata"),
    Lora("lora");

    companion object {
        val Default = Literata

        fun fromStorage(value: String?): ReadingFont =
            entries.firstOrNull { it.storageKey == value?.lowercase() } ?: Default
    }
}

enum class ReadingMargin(val multiplier: Float) {
    Narrow(0.8f),
    Normal(1f),
    Wide(1.5f);

    companion object {
        val Default = Normal

        fun fromMultiplier(value: Float): ReadingMargin =
            entries.minBy { abs(it.multiplier - value) }
    }
}

object ReadingTextSize {
    const val Min = 14f
    const val Max = 26f
    const val Default = 18f
}

/** Pages turn sideways like a book; Scroll is one long column per chapter. */
enum class ReadingMode(val storageKey: String) {
    Pages("paged"),
    Scroll("scroll");

    companion object {
        val Default = Pages

        fun fromStorage(value: String?): ReadingMode = when (value?.lowercase()) {
            "scroll", "continuous" -> Scroll
            "paged" -> Pages
            else -> Default
        }
    }
}

/** The markers a passage can carry. Colors per theme live in the design system. */
enum class HighlightStyle(val storageKey: String) {
    Yellow("yellow"),
    Green("green"),
    Blue("blue"),
    Pink("pink"),
    Underline("underline");

    companion object {
        val Default = Yellow

        fun fromStorage(value: String?): HighlightStyle =
            entries.firstOrNull { it.storageKey == value?.lowercase() } ?: Default
    }
}
