package com.example.ui.about

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicEmerald
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicRose
import com.example.ui.theme.CosmicSilver
import com.example.ui.theme.CosmicSky
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.VazirmatnFontFamily

enum class ProfileActionType {
    NONE,
    EMAIL,
    PHONE,
    URL
}

data class DeveloperLineSpec(
    val id: String,
    val text: String,
    val fontFamily: FontFamily,
    val fontSize: TextUnit,
    val textColor: Color,
    val borderColor: Color,
    val cardTint: Color,
    val isRtl: Boolean,
    val actionType: ProfileActionType = ProfileActionType.NONE,
    val actionValue: String = ""
)

/**
 * Permanent developer profile definition for reuse across all apps.
 * Each line is rendered in its own separate styled box with a distinct font, size, and color.
 */
object DeveloperProfile {
    const val INSPIRING_MESSAGE_FA =
        "هر ثانیه‌ای که می‌گذرد، فرصتی تازه برای ساختن، یاد گرفتن و زیباتر دیدن زندگی است. به قدم‌های کوچک امروزت ایمان داشته باش؛ چرا که فرداهای بزرگ و درخشان از همین لحظه‌های باانگیزه آغاز می‌شوند."

    const val INSPIRING_FOOTER_FA = "با امید، پشتکار و لبخند ادامه بده؛ آینده از آنِ سازندگان است."

    val lines: List<DeveloperLineSpec> = listOf(
        DeveloperLineSpec(
            id = "fa_bio",
            text = "سید مهدی حسینی مهندس نرم افزار کامپیوتر و متخصص هوش مصنوعی",
            fontFamily = LalezarFontFamily,
            fontSize = 18.sp,
            textColor = CosmicGold,
            borderColor = CosmicGold,
            cardTint = Color(0xFF2B2210),
            isRtl = true
        ),
        DeveloperLineSpec(
            id = "en_name",
            text = "👤 Seyed Mehdi Hosseini",
            fontFamily = PlayfairDisplayFontFamily,
            fontSize = 22.sp,
            textColor = CosmicTeal,
            borderColor = CosmicTeal,
            cardTint = Color(0xFF0A2A2D),
            isRtl = false
        ),
        DeveloperLineSpec(
            id = "en_title",
            text = "💻 Computer Software Engineer and AI specialist",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 15.sp,
            textColor = CosmicViolet,
            borderColor = CosmicViolet,
            cardTint = Color(0xFF1A1538),
            isRtl = false
        ),
        DeveloperLineSpec(
            id = "email",
            text = "📧 dev.smh.ai@gmail.com",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 14.sp,
            textColor = CosmicEmerald,
            borderColor = CosmicEmerald,
            cardTint = Color(0xFF082A22),
            isRtl = false,
            actionType = ProfileActionType.EMAIL,
            actionValue = "dev.smh.ai@gmail.com"
        ),
        DeveloperLineSpec(
            id = "phone",
            text = "📱 +98 902 491 2785",
            fontFamily = OutfitFontFamily,
            fontSize = 17.sp,
            textColor = CosmicAmber,
            borderColor = CosmicAmber,
            cardTint = Color(0xFF2C1D0D),
            isRtl = false,
            actionType = ProfileActionType.PHONE,
            actionValue = "+989024912785"
        ),
        DeveloperLineSpec(
            id = "huggingface",
            text = "🤗 https://huggingface.co/SMH-DEV-AI/",
            fontFamily = VazirmatnFontFamily,
            fontSize = 13.sp,
            textColor = Color(0xFFFFE066),
            borderColor = Color(0xFFFFE066),
            cardTint = Color(0xFF2B260F),
            isRtl = false,
            actionType = ProfileActionType.URL,
            actionValue = "https://huggingface.co/SMH-DEV-AI/"
        ),
        DeveloperLineSpec(
            id = "github",
            text = "💻 https://github.com/SMH-AI-Dev/",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 13.sp,
            textColor = CosmicSilver,
            borderColor = CosmicSilver,
            cardTint = Color(0xFF161D2E),
            isRtl = false,
            actionType = ProfileActionType.URL,
            actionValue = "https://github.com/SMH-AI-Dev/"
        ),
        DeveloperLineSpec(
            id = "linkedin",
            text = "💻www.linkedin.com/in/SMH-DEV-AI",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 14.sp,
            textColor = CosmicSky,
            borderColor = CosmicSky,
            cardTint = Color(0xFF0C2236),
            isRtl = false,
            actionType = ProfileActionType.URL,
            actionValue = "https://www.linkedin.com/in/SMH-DEV-AI"
        ),
        DeveloperLineSpec(
            id = "emoji_signature",
            text = "💻💻",
            fontFamily = OutfitFontFamily,
            fontSize = 28.sp,
            textColor = CosmicRose,
            borderColor = CosmicRose,
            cardTint = Color(0xFF291426),
            isRtl = false
        )
    )
}
