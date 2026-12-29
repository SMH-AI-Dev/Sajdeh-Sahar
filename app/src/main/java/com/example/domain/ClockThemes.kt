package com.example.domain

enum class ClockLayoutStyle {
    MINIMAL_ANALOG,
    CLASSIC_ANALOG,
    PERSIAN_NUMERAL_ANALOG,
    DIGITAL_MODERN,
    DIGITAL_MINIMAL,
    SPLIT_FLAP,
    TYPOGRAPHY_HERO,
    ELEGANT_GOLD,
    DEEP_EMERALD,
    NIGHT_SKY,
    PERSIAN_GEOMETRIC,
    MONOCHROME_INK,
    MODERN_DASHBOARD,
    AMBIENT_GRADIENT,
    SOLAR_HORIZON,
    DUAL_TIMEZONE,
    DATE_FOCUSED,
    PRAYER_INTEGRATED,
    CALENDAR_INTEGRATED,
    ALWAYS_VISIBLE_OLED
}

data class ClockThemeSpec(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val style: ClockLayoutStyle,
    val isAnalog: Boolean,
    val usesSecondsByDefault: Boolean,
    val isDarkCanvas: Boolean,
    val widgetFaithfulNoteFa: String
)

/**
 * 20 genuinely distinct original clock theme compositions.
 * Each theme has its own layout hierarchy, dial/typography geometry, and indicator style.
 */
object ClockThemeCatalog {
    val themes: List<ClockThemeSpec> = listOf(
        ClockThemeSpec(
            id = "minimal_analog",
            titleFa = "آنالوگ مینیمال",
            titleEn = "Minimal Analog",
            descriptionFa = "صفحه خلوت با خطوط ساعت باریک و عقربه‌های دقیق بدون حشو",
            style = ClockLayoutStyle.MINIMAL_ANALOG,
            isAnalog = true,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "در ویجت اندروید با نسخه دیجیتال هم‌رنگ نمایش داده می‌شود."
        ),
        ClockThemeSpec(
            id = "classic_analog",
            titleFa = "آنالوگ کلاسیک",
            titleEn = "Classic Analog",
            descriptionFa = "حلقه مدرج دوتایی و عقربه‌های مخروطی به سبک ساعت‌های دیواری کلاسیک",
            style = ClockLayoutStyle.CLASSIC_ANALOG,
            isAnalog = true,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "نسخه ویجت، نمایش دیجیتال همراه با تاریخ روز را ارائه می‌دهد."
        ),
        ClockThemeSpec(
            id = "persian_numeral_analog",
            titleFa = "آنالوگ با اعداد فارسی",
            titleEn = "Persian Dial",
            descriptionFa = "اعداد ۱۲ تا ۱ با تایپوگرافی فارسی دور صفحه شمسه‌دار",
            style = ClockLayoutStyle.PERSIAN_NUMERAL_ANALOG,
            isAnalog = true,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "اعداد فارسی در ویجت دیجیتال ساعت پشتیبانی می‌شوند."
        ),
        ClockThemeSpec(
            id = "digital_modern",
            titleFa = "دیجیتال مدرن",
            titleEn = "Digital Modern",
            descriptionFa = "چیدمان افقی خوانا با ثانیه‌شمار ریز و نوار پیشرفت روز",
            style = ClockLayoutStyle.DIGITAL_MODERN,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "قابل نمایش با ساعت زنده بومی (TextClock) در ویجت."
        ),
        ClockThemeSpec(
            id = "digital_minimal",
            titleFa = "دیجیتال مینیمال",
            titleEn = "Digital Minimal",
            descriptionFa = "تنها ساعت و دقیقه با فاصله‌گذاری نفس‌کش بدون کادر اضافی",
            style = ClockLayoutStyle.DIGITAL_MINIMAL,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "هماهنگ با ویجت ساعت ساده اندروید."
        ),
        ClockThemeSpec(
            id = "split_flap",
            titleFa = "تابلوی ورق‌زن (Split-Flap)",
            titleEn = "Split-Flap",
            descriptionFa = "الهام از تابلوهای مکانیکی ساعت و دقیقه با خط افقی میانی",
            style = ClockLayoutStyle.SPLIT_FLAP,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "در ویجت، نسخه دیجیتال تیره و تخت بدون انیمیشن ورق نمایش داده می‌شود."
        ),
        ClockThemeSpec(
            id = "typography_hero",
            titleFa = "تایپوگرافی‌محور",
            titleEn = "Typographic Stack",
            descriptionFa = "ساعت و دقیقه عمودی و عظیم با کنتراست بالا و برچسب روز",
            style = ClockLayoutStyle.TYPOGRAPHY_HERO,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "در ویجت به‌صورت دوخطی خوانا بازتولید می‌شود."
        ),
        ClockThemeSpec(
            id = "elegant_gold",
            titleFa = "زرین اصیل",
            titleEn = "Elegant Gold",
            descriptionFa = "صفحه ذغالی-زمردی با حلقه‌های طلایی ظریف و نشانگرهای لوزی",
            style = ClockLayoutStyle.ELEGANT_GOLD,
            isAnalog = true,
            usesSecondsByDefault = true,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "در ویجت از رنگ‌بندی طلایی روی پس‌زمینه تیره استفاده می‌شود."
        ),
        ClockThemeSpec(
            id = "deep_emerald",
            titleFa = "زمرد شبانه",
            titleEn = "Deep Emerald",
            descriptionFa = "پس‌زمینه سبز عمیق سجده سحر با تایپوگرافی روشن و حاشیه ظریف",
            style = ClockLayoutStyle.DEEP_EMERALD,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "نزدیک به نسخه ویجت تیره زمردی."
        ),
        ClockThemeSpec(
            id = "night_sky",
            titleFa = "آسمان شب",
            titleEn = "Night Sky",
            descriptionFa = "آسمان پرستاره با کمان ماه و نمایش لطیف ساعت در میانه کادر",
            style = ClockLayoutStyle.NIGHT_SKY,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "ویجت نسخه ساده شبانه را بدون ستاره‌های متحرک نشان می‌دهد."
        ),
        ClockThemeSpec(
            id = "persian_geometric",
            titleFa = "هندسی ایرانی (شمسه)",
            titleEn = "Persian Shamsa",
            descriptionFa = "صفحه ساعت درون ستاره هشت‌پر گره‌چینی ایرانی با عقربه‌های لاجوردی",
            style = ClockLayoutStyle.PERSIAN_GEOMETRIC,
            isAnalog = true,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "ویجت از طرح دیجیتال ساده با نام شهر استفاده می‌کند."
        ),
        ClockThemeSpec(
            id = "monochrome_ink",
            titleFa = "تک‌رنگ جوهر",
            titleEn = "Monochrome Ink",
            descriptionFa = "کنتراست مطلق سیاه و سفید شبیه صفحه جوهر الکترونیکی (E-Ink)",
            style = ClockLayoutStyle.MONOCHROME_INK,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "بسیار خوانا در ویجت‌های روشن صفحه اصلی."
        ),
        ClockThemeSpec(
            id = "modern_dashboard",
            titleFa = "داشبورد مدرن",
            titleEn = "Modern Dashboard",
            descriptionFa = "زمان زنده در کنار سه شاخص: درصد روز، اذان بعدی و تاریخ قمری",
            style = ClockLayoutStyle.MODERN_DASHBOARD,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "قابل مقایسه با ویجت کامل اوقات شرعی."
        ),
        ClockThemeSpec(
            id = "ambient_gradient",
            titleFa = "طیف آرام (Ambient)",
            titleEn = "Ambient Dusk",
            descriptionFa = "گرادیان نرم فیروزه‌ای و کهربایی هماهنگ با حال‌وهوای سحر و غروب",
            style = ClockLayoutStyle.AMBIENT_GRADIENT,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "در ویجت از پس‌زمینه گرادیان ثابت استفاده می‌شود."
        ),
        ClockThemeSpec(
            id = "solar_horizon",
            titleFa = "طلوع و غروب خورشید",
            titleEn = "Solar Horizon",
            descriptionFa = "کمان حرکت خورشید بین طلوع و غروب با موقعیت زنده خورشید",
            style = ClockLayoutStyle.SOLAR_HORIZON,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "ویجت نسخه دیجیتال بدون انیمیشن کمان خورشید است."
        ),
        ClockThemeSpec(
            id = "dual_timezone",
            titleFa = "دوزمانه (شهر و دستگاه)",
            titleEn = "Dual Time Zone",
            descriptionFa = "مقایسه هم‌زمان ساعت شهر انتخابی با ساعت فعلی گوشی یا تهران",
            style = ClockLayoutStyle.DUAL_TIMEZONE,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "ویجت یک منطقه زمانی اصلی (شهر انتخابی) را نشان می‌دهد."
        ),
        ClockThemeSpec(
            id = "date_focused",
            titleFa = "تاریخ‌محور",
            titleEn = "Date Focused",
            descriptionFa = "عدد بزرگ روز شمسی در مرکز و ساعت و ماه در لایه مکمل",
            style = ClockLayoutStyle.DATE_FOCUSED,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "بسیار نزدیک به چیدمان ویجت فشرده سجده سحر."
        ),
        ClockThemeSpec(
            id = "prayer_integrated",
            titleFa = "ترکیبی با اوقات شرعی",
            titleEn = "Prayer Integrated",
            descriptionFa = "ساعت زنده همراه با شمارش معکوس و خط زمانی صبح، ظهر و مغرب",
            style = ClockLayoutStyle.PRAYER_INTEGRATED,
            isAnalog = false,
            usesSecondsByDefault = true,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "قابل مشاهده با جزئیات کامل در ویجت «سجده سحر (کامل)»."
        ),
        ClockThemeSpec(
            id = "calendar_integrated",
            titleFa = "ترکیبی با هفته جاری",
            titleEn = "Calendar Strip",
            descriptionFa = "نوار ۷ روزه هفته شمسی با نشانگر روز جاری زیر ساعت دقیق",
            style = ClockLayoutStyle.CALENDAR_INTEGRATED,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = false,
            widgetFaithfulNoteFa = "ویجت روز جاری را به‌صورت متنی نشان می‌دهد."
        ),
        ClockThemeSpec(
            id = "always_visible_oled",
            titleFa = "آرام و کم‌مصرف (OLED)",
            titleEn = "OLED Calm",
            descriptionFa = "پس‌زمینه سیاه مطلق با خطوط بسیار نازک برای مشاهده شبانه روی میز",
            style = ClockLayoutStyle.ALWAYS_VISIBLE_OLED,
            isAnalog = false,
            usesSecondsByDefault = false,
            isDarkCanvas = true,
            widgetFaithfulNoteFa = "مناسب صفحه قفل و استفاده شبانه با کمترین مصرف انرژی."
        )
    )

    fun byId(id: String): ClockThemeSpec = themes.find { it.id == id } ?: themes.first()
}
