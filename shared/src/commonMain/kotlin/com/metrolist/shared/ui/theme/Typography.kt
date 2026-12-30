/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cardo_bold
import com.metrolist.shared.generated.resources.cardo_regular
import com.metrolist.shared.generated.resources.dm_sans_bold
import com.metrolist.shared.generated.resources.dm_sans_medium
import com.metrolist.shared.generated.resources.dm_sans_regular
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.resolveAppLanguageTag
import com.metrolist.shared.state.GlobalYouTube
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.resolveAppLanguageTag
import com.metrolist.shared.state.GlobalYouTube

@Composable
fun currentAppLocaleList(): LocaleList = resolveAppLocaleList(Settings.shared.appLanguage, systemLocaleList())

@Composable
internal expect fun systemLocaleList(): LocaleList

internal fun resolveAppLocaleList(
    configuredLanguage: String,
    systemLocales: LocaleList,
): LocaleList {
    if (configuredLanguage.isBlank() || configuredLanguage.equals(GlobalYouTube.SYSTEM, ignoreCase = true)) {
        return systemLocales
    }
    val primaryTag = resolveAppLanguageTag(configuredLanguage, systemLocales.map { it.toLanguageTag() })
    if (primaryTag.isBlank()) return systemLocales
    val primary = Locale(primaryTag)
    val fallbacks = systemLocales.localeList.filterNot { it.toLanguageTag().equals(primaryTag, ignoreCase = true) }
    return LocaleList(listOf(primary) + fallbacks)
}

@Composable
expect fun localeAwareSystemFontFamily(languageTag: String): FontFamily

@Composable
fun MetrolistTypography(
    localeList: LocaleList = currentAppLocaleList(),
    font: FontFamily = localeAwareSystemFontFamily(localeList[0].toLanguageTag()),
): Typography {
    val displayFont = FontFamily(
        Font(Res.font.cardo_regular, FontWeight.Normal),
        Font(Res.font.cardo_bold, FontWeight.Bold),
    )
    val bodyFont = FontFamily(
        Font(Res.font.dm_sans_regular, FontWeight.Normal),
        Font(Res.font.dm_sans_medium, FontWeight.Medium),
        Font(Res.font.dm_sans_bold, FontWeight.Bold),
    )
    return remember(localeList, font) {
        Typography(
            fontFamily = bodyFont,
            displayLarge =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    localeList = localeList,
                    fontSize = 57.sp,
                    lineHeight = 64.sp,
                    letterSpacing = (-0.25).sp,
                ),
            displayMedium =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 45.sp,
                    localeList = localeList,
                    lineHeight = 52.sp,
                    letterSpacing = 0.sp,
                ),
            displaySmall =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    localeList = localeList,
                    lineHeight = 44.sp,
                    letterSpacing = 0.sp,
                ),
            headlineLarge =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    localeList = localeList,
                    lineHeight = 40.sp,
                    letterSpacing = 0.sp,
                ),
            headlineMedium =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    localeList = localeList,
                    lineHeight = 36.sp,
                    letterSpacing = 0.sp,
                ),
            headlineSmall =
                TextStyle(
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    localeList = localeList,
                    lineHeight = 32.sp,
                    letterSpacing = 0.sp,
                ),
            titleLarge =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.SemiBold,
                    localeList = localeList,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    letterSpacing = 0.sp,
                ),
            titleMedium =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    localeList = localeList,
                    lineHeight = 24.sp,
                    letterSpacing = 0.15.sp,
                ),
            titleSmall =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    localeList = localeList,
                    lineHeight = 20.sp,
                    letterSpacing = 0.1.sp,
                ),
            bodyLarge =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    localeList = localeList,
                    lineHeight = 24.sp,
                    letterSpacing = 0.5.sp,
                ),
            bodyMedium =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    localeList = localeList,
                    lineHeight = 20.sp,
                    letterSpacing = 0.25.sp,
                ),
            bodySmall =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    localeList = localeList,
                    lineHeight = 16.sp,
                    letterSpacing = 0.4.sp,
                ),
            labelLarge =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    localeList = localeList,
                    lineHeight = 20.sp,
                    letterSpacing = 0.1.sp,
                ),
            labelMedium =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    localeList = localeList,
                    lineHeight = 16.sp,
                    letterSpacing = 0.5.sp,
                ),
            labelSmall =
                TextStyle(
                    fontFamily = bodyFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    localeList = localeList,
                    lineHeight = 16.sp,
                    letterSpacing = 0.5.sp,
                ),
        )
    }
}
