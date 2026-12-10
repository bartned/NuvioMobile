package com.nuvio.app.core.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Apple TV app inspired styling, used on iOS only (see `isIos` call sites).
 *
 * Text uses [FontFamily.Default], which Compose Multiplatform resolves to the
 * system font (San Francisco) on iOS. Sizes, line heights and tracking follow
 * the iOS Dynamic Type "Large" defaults from the Human Interface Guidelines.
 */
internal object AppleTvStyle {
    private val SystemFont = FontFamily.Default

    private fun style(
        size: Int,
        lineHeight: Int,
        weight: FontWeight,
        tracking: TextUnit,
    ) = TextStyle(
        fontFamily = SystemFont,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        letterSpacing = tracking,
    )

    // HIG text styles
    val largeTitle = style(34, 41, FontWeight.Bold, 0.40.sp)
    val title1 = style(28, 34, FontWeight.Bold, 0.38.sp)
    val title2 = style(22, 28, FontWeight.Bold, (-0.26).sp)
    val title3 = style(20, 25, FontWeight.SemiBold, (-0.45).sp)
    val headline = style(17, 22, FontWeight.SemiBold, (-0.43).sp)
    val body = style(17, 22, FontWeight.Normal, (-0.43).sp)
    val callout = style(16, 21, FontWeight.Normal, (-0.31).sp)
    val subheadline = style(15, 20, FontWeight.Normal, (-0.23).sp)
    val footnote = style(13, 18, FontWeight.Normal, (-0.08).sp)
    val caption1 = style(12, 16, FontWeight.Normal, 0.sp)
    val caption2 = style(11, 13, FontWeight.Normal, 0.06.sp)

    /** Hero titles when no logo artwork is available. */
    val heroTitle = style(40, 44, FontWeight.ExtraBold, 0.37.sp)

    /**
     * Maps the Nuvio type scale onto HIG styles. Body sizes stay one step
     * below HIG body (15 instead of 17) because many existing Nuvio layouts
     * are sized for 14sp body text and would wrap or clip at 17sp.
     */
    val typeScale = NuvioTypeScale(
        labelXs = caption2.copy(fontWeight = FontWeight.SemiBold),
        labelSm = caption1.copy(fontWeight = FontWeight.Medium),
        bodySm = footnote,
        bodyMd = subheadline,
        bodyLg = callout,
        titleSm = headline,
        titleMd = title2,
        titleLg = title1,
        displaySm = largeTitle,
        displayMd = heroTitle,
    )

    val typography = Typography(
        displayLarge = largeTitle,
        headlineLarge = title1,
        titleLarge = title2,
        titleMedium = headline,
        bodyLarge = callout,
        bodyMedium = subheadline,
        labelLarge = subheadline.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = caption1.copy(fontWeight = FontWeight.SemiBold),
    )

    // Layout
    val screenHorizontal = 20.dp
    val shelfGap = 10.dp
    val sectionGap = 28.dp
    val cardCorner = 10.dp
    val heroCorner = 0.dp

    // Colors (system dark palette)
    val background = Color(0xFF000000)
    val secondaryBackground = Color(0xFF1C1C1E)
    val tertiaryBackground = Color(0xFF2C2C2E)
    val label = Color(0xFFFFFFFF)
    val secondaryLabel = Color(0x99EBEBF5)
    val tertiaryLabel = Color(0x4DEBEBF5)
    val separator = Color(0x5C545458)
    val playButtonBackground = Color(0xFFFFFFFF)
    val playButtonForeground = Color(0xFF000000)
    val glassFill = Color(0x33FFFFFF)
}
