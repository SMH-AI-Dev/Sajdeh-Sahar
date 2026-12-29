package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// 10 verified SIL OFL locally bundled Persian-supporting font families
// (every TTF passed cmap verification for all 32 Persian letters and digits ۰-۹)
val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val NotoSansArabicFontFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold)
)

val NotoNaskhArabicFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

val NotoKufiArabicFontFamily = FontFamily(
    Font(R.font.noto_kufi_arabic, FontWeight.Normal),
    Font(R.font.noto_kufi_arabic, FontWeight.SemiBold),
    Font(R.font.noto_kufi_arabic, FontWeight.Bold)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

val LalezarFontFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal)
)

val MarkaziTextFontFamily = FontFamily(
    Font(R.font.markazi_text, FontWeight.Normal),
    Font(R.font.markazi_text, FontWeight.SemiBold),
    Font(R.font.markazi_text, FontWeight.Bold)
)

val HarmattanFontFamily = FontFamily(
    Font(R.font.harmattan, FontWeight.Normal)
)

val MirzaFontFamily = FontFamily(
    Font(R.font.mirza, FontWeight.Normal)
)

val LateefFontFamily = FontFamily(
    Font(R.font.lateef, FontWeight.Normal)
)

// Latin display & tabular clock fonts
val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal)
)

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal)
)

data class PersianFontOption(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val license: String,
    val sizeKb: Int,
    val family: FontFamily,
    val lineHeightBoost: Float = 1.0f
)

object PersianFontCatalog {
    const val DEFAULT_BODY_FONT_ID = "vazirmatn"
    const val DEFAULT_TITLE_FONT_ID = "lalezar"
    const val MIN_SCALE = 0.85f
    const val MAX_SCALE = 1.35f

    /**
     * All 10 entries verified programmatically via TTF `cmap` table for 100% coverage of
     * all 32 Persian letters (ا..ی including پ، چ، ژ، ک، گ، ی) and Persian digits (۰..۹).
     * Note: Readex Pro was tested and intentionally excluded because it lacked پ، چ، ژ، ک، گ، ی and ۰-۹.
     */
    val fonts: List<PersianFontOption> = listOf(
        PersianFontOption("vazirmatn", "وزیرمتن", "Vazirmatn", "سن‌سریف مدرن و خوانا", "SIL OFL 1.1", 236, VazirmatnFontFamily, 1.0f),
        PersianFontOption("noto_sans_arabic", "نوتو سنس", "Noto Sans Arabic", "مدرن و متوازن برای رابط کاربری", "SIL OFL 1.1", 825, NotoSansArabicFontFamily, 1.02f),
        PersianFontOption("noto_naskh_arabic", "نوتو نسخ", "Noto Naskh Arabic", "نسخ کتابی و رسمی", "SIL OFL 1.1", 300, NotoNaskhArabicFontFamily, 1.06f),
        PersianFontOption("noto_kufi_arabic", "نوتو کوفی", "Noto Kufi Arabic", "هندسی و مدرن (تیتر)", "SIL OFL 1.1", 424, NotoKufiArabicFontFamily, 1.04f),
        PersianFontOption("amiri", "امیری", "Amiri", "نسخ کلاسیک و قرآنی", "SIL OFL 1.1", 421, AmiriFontFamily, 1.12f),
        PersianFontOption("lalezar", "لاله‌زار", "Lalezar", "نمایشی ضخیم (تیتر)", "SIL OFL 1.1", 283, LalezarFontFamily, 0.98f),
        PersianFontOption("markazi_text", "مرکزی", "Markazi Text", "سریف مطبوعاتی و آرام", "SIL OFL 1.1", 290, MarkaziTextFontFamily, 1.08f),
        PersianFontOption("harmattan", "هارماتان", "Harmattan", "نستعلیق‌گونه ساده و روان", "SIL OFL 1.1", 560, HarmattanFontFamily, 1.10f),
        PersianFontOption("mirza", "میرزا", "Mirza", "کلاسیک زینتی و ادبی", "SIL OFL 1.1", 174, MirzaFontFamily, 1.08f),
        PersianFontOption("lateef", "لطیف", "Lateef", "تحریری ملایم و سنتی", "SIL OFL 1.1", 235, LateefFontFamily, 1.12f)
    )

    fun byId(id: String): PersianFontOption = fonts.find { it.id == id } ?: fonts.first()
}

fun buildSabaTypography(
    bodyFontId: String = PersianFontCatalog.DEFAULT_BODY_FONT_ID,
    titleFontId: String = PersianFontCatalog.DEFAULT_TITLE_FONT_ID,
    userScale: Float = 1.0f
): Typography {
    val bodyOpt = PersianFontCatalog.byId(bodyFontId)
    val titleOpt = PersianFontCatalog.byId(titleFontId)
    val body = bodyOpt.family
    val title = titleOpt.family
    val s = userScale.coerceIn(PersianFontCatalog.MIN_SCALE, PersianFontCatalog.MAX_SCALE)
    val blh = bodyOpt.lineHeightBoost
    val tlh = titleOpt.lineHeightBoost

    return Typography(
        displayLarge = TextStyle(
            fontFamily = title,
            fontWeight = FontWeight.Normal,
            fontSize = (42f * s).sp,
            lineHeight = (50f * s * tlh).sp
        ),
        displayMedium = TextStyle(
            fontFamily = title,
            fontWeight = FontWeight.Normal,
            fontSize = (30f * s).sp,
            lineHeight = (38f * s * tlh).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = (25f * s).sp,
            lineHeight = (34f * s * blh).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = (21f * s).sp,
            lineHeight = (29f * s * blh).sp
        ),
        titleLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Bold,
            fontSize = (18f * s).sp,
            lineHeight = (26f * s * blh).sp
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s * blh).sp
        ),
        titleSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s * blh).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * s).sp,
            lineHeight = (24f * s * blh).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = (13f * s).sp,
            lineHeight = (20f * s * blh).sp
        ),
        bodySmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (18f * s * blh).sp
        ),
        labelLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = (13f * s).sp,
            lineHeight = (18f * s * blh).sp
        ),
        labelMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s * blh).sp
        ),
        labelSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * s).sp,
            lineHeight = (14f * s * blh).sp
        )
    )
}

val SabaTypography: Typography by lazy { buildSabaTypography() }
