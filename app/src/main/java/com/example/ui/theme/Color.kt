package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Default Light Emerald & Gold Palette (from reference HTML)
val BgLightStart = Color(0xFFF5FBF8)
val BgLightEnd = Color(0xFFC9E6D6)
val InkLight = Color(0xFF0B2A1F)
val MutedLight = Color(0xFF3D6553)
val EmeraldDeep = Color(0xFF14532D)
val EmeraldMid = Color(0xFF1F7A4D)
val EmeraldBright = Color(0xFF2FA56B)
val GoldLight = Color(0xFFF6DD86)
val GoldDark = Color(0xFFD9A93A)
val GoldInk = Color(0xFF3A2B05)
val GlassLight = Color(0xB8FFFFFF)
val BorderLight = Color(0xD9FFFFFF)

// Default Dark Emerald & Gold Palette (from reference HTML)
val BgDarkStart = Color(0xFF04120C)
val BgDarkEnd = Color(0xFF0B2A1D)
val InkDark = Color(0xFFE8F5EE)
val MutedDark = Color(0xFF9CC7B2)
val MintHighlight = Color(0xFF7FE0AE)
val GlassDark = Color(0x1EFFFFFF)
val BorderDark = Color(0x2EFFFFFF)
val SurfaceDarkModal = Color(0xFF0D2A1E)

val DangerRed = Color(0xFFC0392B)
val CropNeonGreen = Color(0xFF4ADE80)

/**
 * Curated App Theme Palettes (ثيمات التطبيق الأساسية)
 */
enum class AppThemePalette(
    val id: String,
    val arabicName: String,
    val subtitle: String,
    val primaryDeep: Color,
    val primaryMid: Color,
    val primaryBright: Color,
    val highlightDark: Color,
    val bgLightStart: Color,
    val bgLightEnd: Color,
    val inkLight: Color,
    val mutedLight: Color,
    val bgDarkStart: Color,
    val bgDarkEnd: Color,
    val surfaceDark: Color,
    val inkDark: Color,
    val mutedDark: Color
) {
    EMERALD(
        id = "emerald",
        arabicName = "الزمردي الملكي",
        subtitle = "الثيم الرسمي الأخضر والذهبي",
        primaryDeep = Color(0xFF14532D),
        primaryMid = Color(0xFF1F7A4D),
        primaryBright = Color(0xFF2FA56B),
        highlightDark = Color(0xFF7FE0AE),
        bgLightStart = Color(0xFFF5FBF8),
        bgLightEnd = Color(0xFFC9E6D6),
        inkLight = Color(0xFF0B2A1F),
        mutedLight = Color(0xFF3D6553),
        bgDarkStart = Color(0xFF04120C),
        bgDarkEnd = Color(0xFF0B2A1D),
        surfaceDark = Color(0xFF0D2A1E),
        inkDark = Color(0xFFE8F5EE),
        mutedDark = Color(0xFF9CC7B2)
    ),
    SAPPHIRE(
        id = "sapphire",
        arabicName = "الياقوتي الدبلوماسي",
        subtitle = "أزرق ملكي رسمي وهادئ",
        primaryDeep = Color(0xFF1E3A8A),
        primaryMid = Color(0xFF2563EB),
        primaryBright = Color(0xFF3B82F6),
        highlightDark = Color(0xFF93C5FD),
        bgLightStart = Color(0xFFF4F8FF),
        bgLightEnd = Color(0xFFD2E3FC),
        inkLight = Color(0xFF0F2147),
        mutedLight = Color(0xFF415A8A),
        bgDarkStart = Color(0xFF050D1F),
        bgDarkEnd = Color(0xFF0F2147),
        surfaceDark = Color(0xFF12264E),
        inkDark = Color(0xFFEBF3FF),
        mutedDark = Color(0xFFA2C0EC)
    ),
    BURGUNDY(
        id = "burgundy",
        arabicName = "العنابي البغدادي",
        subtitle = "عنابي فاخر بلمسة تراثية",
        primaryDeep = Color(0xFF6B1426),
        primaryMid = Color(0xFF9B1C31),
        primaryBright = Color(0xFFC82846),
        highlightDark = Color(0xFFFDA4AF),
        bgLightStart = Color(0xFFFFF6F7),
        bgLightEnd = Color(0xFFF5D5DC),
        inkLight = Color(0xFF330A14),
        mutedLight = Color(0xFF6E3542),
        bgDarkStart = Color(0xFF170509),
        bgDarkEnd = Color(0xFF2E0B14),
        surfaceDark = Color(0xFF36101A),
        inkDark = Color(0xFFFFECF0),
        mutedDark = Color(0xFFE6A8B6)
    ),
    AMETHYST(
        id = "amethyst",
        arabicName = "الأرجواني الفاخر",
        subtitle = "بنفسجي عصري متألق",
        primaryDeep = Color(0xFF4C1D95),
        primaryMid = Color(0xFF6D28D9),
        primaryBright = Color(0xFF8B5CF6),
        highlightDark = Color(0xFFC4B5FD),
        bgLightStart = Color(0xFFF9F6FF),
        bgLightEnd = Color(0xFFE2D6FC),
        inkLight = Color(0xFF230F47),
        mutedLight = Color(0xFF584182),
        bgDarkStart = Color(0xFF0D061C),
        bgDarkEnd = Color(0xFF1E0F3D),
        surfaceDark = Color(0xFF241347),
        inkDark = Color(0xFFF3EEFF),
        mutedDark = Color(0xFFBBA8E8)
    ),
    NAVY_SLATE(
        id = "navy_slate",
        arabicName = "الكحلي التيتانيوم",
        subtitle = "كحلي معدني احترافي للعمل",
        primaryDeep = Color(0xFF0F2942),
        primaryMid = Color(0xFF1E4976),
        primaryBright = Color(0xFF0EA5E9),
        highlightDark = Color(0xFF7DD3FC),
        bgLightStart = Color(0xFFF4F7FA),
        bgLightEnd = Color(0xFFD5E2EE),
        inkLight = Color(0xFF0D2136),
        mutedLight = Color(0xFF45617D),
        bgDarkStart = Color(0xFF060E17),
        bgDarkEnd = Color(0xFF0F2338),
        surfaceDark = Color(0xFF132A42),
        inkDark = Color(0xFFEAF3FA),
        mutedDark = Color(0xFF9AB8D4)
    ),
    BRONZE_SAND(
        id = "bronze_sand",
        arabicName = "النحاسي الصحراوي",
        subtitle = "برونزي دافئ ومريح للعين",
        primaryDeep = Color(0xFF693612),
        primaryMid = Color(0xFF9A4E18),
        primaryBright = Color(0xFFD97706),
        highlightDark = Color(0xFFFCD34D),
        bgLightStart = Color(0xFFFFFAF5),
        bgLightEnd = Color(0xFFF3DFC8),
        inkLight = Color(0xFF331906),
        mutedLight = Color(0xFF734B2E),
        bgDarkStart = Color(0xFF170B03),
        bgDarkEnd = Color(0xFF2E1708),
        surfaceDark = Color(0xFF381D0B),
        inkDark = Color(0xFFFFF4EB),
        mutedDark = Color(0xFFDEB696)
    )
}

/**
 * Independent Bar & Values Color Palettes (ألوان البارات والقيم والأزرار لتنسيق الألوان بحرية)
 */
enum class BarAndValueAccentPalette(
    val id: String,
    val arabicName: String,
    val subtitle: String,
    val useThemeForBars: Boolean = false,
    val barStart: Color,
    val barEnd: Color,
    val valueLight: Color,
    val valueDark: Color,
    val valueInk: Color
) {
    MATCH_THEME_GOLD(
        id = "match_gold",
        arabicName = "متناسق مع الثيم + قيم ذهبية",
        subtitle = "البارات بلون الثيم المختار والأزرار والقيم بالذهبي الملكي",
        useThemeForBars = true,
        barStart = Color(0xFF14532D),
        barEnd = Color(0xFF1F7A4D),
        valueLight = Color(0xFFF6DD86),
        valueDark = Color(0xFFD9A93A),
        valueInk = Color(0xFF3A2B05)
    ),
    OBSIDIAN_GOLD(
        id = "obsidian_gold",
        arabicName = "بارات فحمية ملكية + قيم ذهبية",
        subtitle = "بارات سوداء فحمية فاخرة مع قيم وأزرار ذهبية ساطعة",
        useThemeForBars = false,
        barStart = Color(0xFF141821),
        barEnd = Color(0xFF262D3D),
        valueLight = Color(0xFFFBE28A),
        valueDark = Color(0xFFE0AD36),
        valueInk = Color(0xFF2E2102)
    ),
    SAPPHIRE_CYAN(
        id = "sapphire_cyan",
        arabicName = "بارات ياقوتية + قيم فيروزية",
        subtitle = "بارات زرقاء داكنة مع شارات وقيم فيروزية مضيئة",
        useThemeForBars = false,
        barStart = Color(0xFF152C69),
        barEnd = Color(0xFF1E40AF),
        valueLight = Color(0xFFA5F3FC),
        valueDark = Color(0xFF38BDF8),
        valueInk = Color(0xFF082F49)
    ),
    CRIMSON_AMBER(
        id = "crimson_amber",
        arabicName = "بارات عنابية + قيم كهرمانية",
        subtitle = "بارات عنابية رسمية مع شارات وقيم كهرمانية دافئة",
        useThemeForBars = false,
        barStart = Color(0xFF5E1122),
        barEnd = Color(0xFF881337),
        valueLight = Color(0xFFFDE68A),
        valueDark = Color(0xFFF59E0B),
        valueInk = Color(0xFF3B1D02)
    ),
    EMERALD_MINT(
        id = "emerald_mint",
        arabicName = "بارات زمردية + قيم نعناعية",
        subtitle = "بارات خضراء زمردية مع شارات وقيم نعناعية ناصعة",
        useThemeForBars = false,
        barStart = Color(0xFF0E3F22),
        barEnd = Color(0xFF1B6B3F),
        valueLight = Color(0xFFA7F3D0),
        valueDark = Color(0xFF34D399),
        valueInk = Color(0xFF052E16)
    ),
    VIOLET_ROSE(
        id = "violet_rose",
        arabicName = "بارات أرجوانية + قيم وردية",
        subtitle = "بارات بنفسجية عميقة مع قيم وأزرار وردية مشرقة",
        useThemeForBars = false,
        barStart = Color(0xFF3B1270),
        barEnd = Color(0xFF5B21B6),
        valueLight = Color(0xFFFBCFE8),
        valueDark = Color(0xFFF472B6),
        valueInk = Color(0xFF4A0424)
    )
}
