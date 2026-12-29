package com.example.domain

data class Occasion(
    val title: String,
    val isHoliday: Boolean = false,
    val category: String = "ملی"
)

object PersianOccasions {
    // Solar Hijri (Persian) month-day occasions
    private val solarOccasions: Map<Pair<Int, Int>, List<Occasion>> = mapOf(
        (1 to 1) to listOf(Occasion("جشن نوروز / آغاز سال نو خورشیدی", true, "باستانی")),
        (1 to 2) to listOf(Occasion("عید نوروز", true, "ملی")),
        (1 to 3) to listOf(Occasion("عید نوروز", true, "ملی")),
        (1 to 4) to listOf(Occasion("عید نوروز", true, "ملی")),
        (1 to 6) to listOf(Occasion("روز امید، روز شادباش‌نویسی و زادروز زرتشت", false, "باستانی")),
        (1 to 12) to listOf(Occasion("روز جمهوری اسلامی ایران", true, "ملی")),
        (1 to 13) to listOf(Occasion("جشن سیزده‌بدر / روز طبیعت", true, "باستانی")),
        (1 to 19) to listOf(Occasion("فروردینگان، جشن فروردین", false, "باستانی")),
        (1 to 25) to listOf(Occasion("روز بزرگداشت عطار نیشابوری", false, "فرهنگی")),
        (2 to 1) to listOf(Occasion("روز بزرگداشت سعدی", false, "فرهنگی")),
        (2 to 3) to listOf(Occasion("روز بزرگداشت شیخ بهایی / روز معمار", false, "فرهنگی")),
        (2 to 10) to listOf(Occasion("جشن چهلم نوروز / روز ملی خلیج فارس", false, "ملی")),
        (2 to 12) to listOf(Occasion("روز معلم", false, "ملی")),
        (2 to 25) to listOf(Occasion("روز بزرگداشت فردوسی / پاسداشت زبان فارسی", false, "فرهنگی")),
        (2 to 28) to listOf(Occasion("روز بزرگداشت حکیم عمر خیام", false, "فرهنگی")),
        (3 to 1) to listOf(Occasion("روز بهره‌وری و بزرگداشت ملاصدرا", false, "فرهنگی")),
        (3 to 14) to listOf(Occasion("رحلت امام خمینی (ره)", true, "ملی")),
        (3 to 15) to listOf(Occasion("قیام خونین ۱۵ خرداد", true, "ملی")),
        (4 to 1) to listOf(Occasion("جشن آب‌پاشونک / آغاز تابستان", false, "باستانی")),
        (4 to 13) to listOf(Occasion("جشن تیرگان", false, "باستانی")),
        (5 to 7) to listOf(Occasion("امردادگان، جشن امرداد", false, "باستانی")),
        (6 to 1) to listOf(Occasion("روز پزشک / بزرگداشت ابوعلی سینا", false, "فرهنگی")),
        (6 to 4) to listOf(Occasion("روز کارمند", false, "ملی")),
        (6 to 5) to listOf(Occasion("روز داروسازی / بزرگداشت محمدبن زکریای رازی", false, "فرهنگی")),
        (6 to 11) to listOf(Occasion("روز صنعت چاپ", false, "فرهنگی")),
        (6 to 27) to listOf(Occasion("روز شعر و ادب فارسی / بزرگداشت شهریار", false, "فرهنگی")),
        (7 to 1) to listOf(Occasion("آغاز ماه مهر و سال تحصیلی", false, "ملی")),
        (7 to 8) to listOf(Occasion("روز بزرگداشت مولوی", false, "فرهنگی")),
        (7 to 16) to listOf(Occasion("جشن مهرگان", false, "باستانی")),
        (7 to 20) to listOf(Occasion("روز بزرگداشت حافظ شیرازی", false, "فرهنگی")),
        (8 to 10) to listOf(Occasion("جشن آبانگان", false, "باستانی")),
        (8 to 13) to listOf(Occasion("روز دانش‌آموز", false, "ملی")),
        (9 to 9) to listOf(Occasion("جشن آذرگان", false, "باستانی")),
        (9 to 16) to listOf(Occasion("روز دانشجو", false, "ملی")),
        (9 to 30) to listOf(Occasion("جشن شب یلدا (چله)", false, "باستانی")),
        (10 to 5) to listOf(Occasion("روز ایمنی در برابر زلزله", false, "ملی")),
        (11 to 10) to listOf(Occasion("جشن سده", false, "باستانی")),
        (11 to 22) to listOf(Occasion("پیروزی انقلاب اسلامی ایران", true, "ملی")),
        (12 to 5) to listOf(Occasion("روز مهندس / بزرگداشت خواجه نصیرالدین طوسی", false, "فرهنگی")),
        (12 to 15) to listOf(Occasion("روز درختکاری", false, "ملی")),
        (12 to 29) to listOf(Occasion("روز ملی شدن صنعت نفت ایران", true, "ملی"))
    )

    // Lunar Hijri month-day occasions
    private val lunarOccasions: Map<Pair<Int, Int>, List<Occasion>> = mapOf(
        (1 to 1) to listOf(Occasion("آغاز سال نو هجری قمری", false, "مذهبی")),
        (1 to 9) to listOf(Occasion("تاسوعای حسینی", true, "مذهبی")),
        (1 to 10) to listOf(Occasion("عاشورای حسینی", true, "مذهبی")),
        (2 to 20) to listOf(Occasion("اربعین حسینی", true, "مذهبی")),
        (2 to 28) to listOf(Occasion("رحلت پیامبر اکرم (ص) و شهادت امام حسن مجتبی (ع)", true, "مذهبی")),
        (2 to 30) to listOf(Occasion("شهادت امام رضا (ع)", true, "مذهبی")),
        (3 to 8) to listOf(Occasion("شهادت امام حسن عسکری (ع)", true, "مذهبی")),
        (3 to 17) to listOf(Occasion("میلاد پیامبر اکرم (ص) و امام جعفر صادق (ع)", true, "مذهبی")),
        (6 to 3) to listOf(Occasion("شهادت حضرت فاطمه زهرا (س)", true, "مذهبی")),
        (7 to 13) to listOf(Occasion("ولادت امام علی (ع) / روز پدر", true, "مذهبی")),
        (7 to 27) to listOf(Occasion("مبعث پیامبر اکرم (ص)", true, "مذهبی")),
        (8 to 15) to listOf(Occasion("ولادت حضرت مهدی (عج) / نیمه شعبان", true, "مذهبی")),
        (9 to 1) to listOf(Occasion("آغاز ماه مبارک رمضان", false, "مذهبی")),
        (9 to 19) to listOf(Occasion("شب قدر و ضربت خوردن امام علی (ع)", false, "مذهبی")),
        (9 to 21) to listOf(Occasion("شهادت امام علی (ع)", true, "مذهبی")),
        (10 to 1) to listOf(Occasion("عید سعید فطر", true, "مذهبی")),
        (10 to 2) to listOf(Occasion("تعطیلات عید سعید فطر", true, "مذهبی")),
        (10 to 25) to listOf(Occasion("شهادت امام جعفر صادق (ع)", true, "مذهبی")),
        (12 to 10) to listOf(Occasion("عید سعید قربان", true, "مذهبی")),
        (12 to 18) to listOf(Occasion("عید سعید غدیر خم", true, "مذهبی"))
    )

    fun getOccasions(info: FullDateInfo): List<Occasion> {
        val list = mutableListOf<Occasion>()
        solarOccasions[info.persian.month to info.persian.day]?.let { list.addAll(it) }
        lunarOccasions[info.hijri.month to info.hijri.day]?.let { list.addAll(it) }
        return list
    }

    fun isHoliday(info: FullDateInfo): Boolean {
        if (info.dayOfWeekIndex == 6) return true // Friday
        return getOccasions(info).any { it.isHoliday }
    }
}
