package com.example.domain

enum class LibraryCategory(val titleFa: String) {
    ALL("همه منابع"),
    QURAN("قرآن کریم"),
    DUA_ZIYARAT("دعا و زیارت"),
    ETHICS_SERMONS("خطبه‌ها و حکمت")
}

data class ReligiousResourceItem(
    val id: String,
    val titleFa: String,
    val authorOrCompilerFa: String,
    val descriptionFa: String,
    val languageFa: String,
    val publisherFa: String,
    val url: String,
    val category: LibraryCategory,
    val verifiedDate: String
)

/**
 * Curated offline catalog of legitimate external religious text portals.
 * No copyrighted full books or PDFs are bundled inside the APK.
 * Every URL below returned HTTP 200 OK when verified on 2026-12-29 UTC.
 */
object ReligiousLibraryCatalog {
    const val RETRIEVAL_DATE = "2026-12-29"

    val items: List<ReligiousResourceItem> = listOf(
        ReligiousResourceItem(
            id = "quran_tanzil",
            titleFa = "قرآن کریم — متن دقیق تنزیل",
            authorOrCompilerFa = "پروژه بین‌المللی تنزیل",
            descriptionFa = "متن دقیق و استاندارد قرآن کریم با امکان جست‌وجو، ترجمه‌های معتبر فارسی و نمایش سوره‌ها و جزءها در مرورگر.",
            languageFa = "عربی / فارسی",
            publisherFa = "Tanzil Project (tanzil.net)",
            url = "https://tanzil.net",
            category = LibraryCategory.QURAN,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "quran_com",
            titleFa = "قرآن کریم — قرائت و تفسیر",
            authorOrCompilerFa = "بنیاد Quran.com",
            descriptionFa = "پلتفرم رسمی و آزاد برای مطالعه، جست‌وجو، گوش دادن به قرائت قاریان و مطالعه ترجمه‌های متعدد قرآن کریم.",
            languageFa = "عربی / فارسی / انگلیسی",
            publisherFa = "Quran.com",
            url = "https://quran.com",
            category = LibraryCategory.QURAN,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "mafatih_erfan",
            titleFa = "مفاتیح‌الجنان",
            authorOrCompilerFa = "شیخ عباس قمی (ترجمه استاد انصاریان)",
            descriptionFa = "متن کامل دعاها، زیارات، اعمال ایام هفته و ماه‌های قمری همراه با ترجمه فارسی در پایگاه رسمی عرفان.",
            languageFa = "عربی / فارسی",
            publisherFa = "پایگاه فرهنگی عرفان (erfan.ir)",
            url = "https://erfan.ir/farsi/mafatih",
            category = LibraryCategory.DUA_ZIYARAT,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "sahifa_erfan",
            titleFa = "صحیفه سجادیه",
            authorOrCompilerFa = "امام زین‌العابدین (ع)",
            descriptionFa = "مجموعه ۵۴ دعای ارزشمند امام سجاد (ع) با ترجمه روان فارسی، قابل مطالعه آنلاین در پایگاه عرفان.",
            languageFa = "عربی / فارسی",
            publisherFa = "پایگاه فرهنگی عرفان (erfan.ir)",
            url = "https://erfan.ir/farsi/sahifeh",
            category = LibraryCategory.DUA_ZIYARAT,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "sahifa_duas",
            titleFa = "صحیفه سجادیه (نسخه چندزبانه و صوتی)",
            authorOrCompilerFa = "امام زین‌العابدین (ع)",
            descriptionFa = "فهرست کامل دعاهای صحیفه سجادیه همراه با متن عربی، ترجمه انگلیسی و دسترسی به فایل‌های صوتی در مرورگر.",
            languageFa = "عربی / انگلیسی",
            publisherFa = "Duas.org",
            url = "https://www.duas.org/mobile/sahifa-sajjadia-index.html",
            category = LibraryCategory.DUA_ZIYARAT,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "nahj_duas",
            titleFa = "نهج‌البلاغه",
            authorOrCompilerFa = "گردآوری سید رضی — سخنان امام علی (ع)",
            descriptionFa = "مرجع خطبه‌ها، نامه‌ها و حکمت‌های نهج‌البلاغه با امکان مطالعه مستقیم از طریق وب‌سایت معتبر Duas.org.",
            languageFa = "عربی / انگلیسی",
            publisherFa = "Duas.org",
            url = "https://www.duas.org/nahjulbalagha.htm",
            category = LibraryCategory.ETHICS_SERMONS,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "erfan_portal",
            titleFa = "پورتال جامع متون دینی و تفاسیر عرفان",
            authorOrCompilerFa = "مرکز نشر آثار استاد حسین انصاریان",
            descriptionFa = "دسترسی رسمی به مجموعه آثار، نهج‌البلاغه، ادعیه و سخنرانی‌های مذهبی به زبان فارسی.",
            languageFa = "فارسی / عربی",
            publisherFa = "پایگاه فرهنگی عرفان (erfan.ir)",
            url = "https://erfan.ir",
            category = LibraryCategory.ETHICS_SERMONS,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "duas_org_main",
            titleFa = "مجموعه جامع دعاها و زیارات (Duas.org)",
            authorOrCompilerFa = "کتابخانه عمومی دعا",
            descriptionFa = "مجموعه طبقه‌بندی‌شده دعاهای روزانه، ماه‌های قمری و زیارتنامه‌های معتبر همراه با متن و راهنما.",
            languageFa = "عربی / انگلیسی",
            publisherFa = "Duas.org",
            url = "https://www.duas.org",
            category = LibraryCategory.DUA_ZIYARAT,
            verifiedDate = RETRIEVAL_DATE
        ),
        ReligiousResourceItem(
            id = "aviny_archive",
            titleFa = "پایگاه فرهنگی و آرشیو معارف اسلامی آوینی",
            authorOrCompilerFa = "مؤسسه فرهنگی شهید آوینی",
            descriptionFa = "دسترسی آنلاین به آرشیو فارسی قرآن، ادعیه و منابع معارف اسلامی در مرورگر خارجی.",
            languageFa = "فارسی",
            publisherFa = "Aviny.com",
            url = "https://www.aviny.com/",
            category = LibraryCategory.DUA_ZIYARAT,
            verifiedDate = RETRIEVAL_DATE
        )
    )

    fun byCategory(category: LibraryCategory): List<ReligiousResourceItem> =
        if (category == LibraryCategory.ALL) items else items.filter { it.category == category }
}
