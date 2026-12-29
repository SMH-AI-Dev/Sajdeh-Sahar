package com.example.domain

data class WeekdayDhikr(
    val dayIndex: Int, // 0 = Saturday ... 6 = Friday
    val dayNameFa: String,
    val arabicText: String,
    val meaningFa: String,
    val virtueFa: String,
    val recommendedCount: Int = 100
)

data class DevotionalReading(
    val id: String,
    val titleFa: String,
    val category: String, // "دعا" یا "قرآن کوتاه"
    val subtitleFa: String,
    val arabicLines: List<String>,
    val reflectionFa: String
)

object DevotionalCatalog {
    val weekdayDhikrs: List<WeekdayDhikr> = listOf(
        WeekdayDhikr(
            dayIndex = 0,
            dayNameFa = "شنبه",
            arabicText = "يَا رَبَّ الْعَالَمِينَ",
            meaningFa = "ای پروردگار جهانیان",
            virtueFa = "آغاز هفته با توکل و طلب آرامش از آفریننده هستی"
        ),
        WeekdayDhikr(
            dayIndex = 1,
            dayNameFa = "یکشنبه",
            arabicText = "يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            meaningFa = "ای صاحب شکوه و بخشش",
            virtueFa = "گشایش در کارها و جلب خیر و برکت در زندگی"
        ),
        WeekdayDhikr(
            dayIndex = 2,
            dayNameFa = "دوشنبه",
            arabicText = "يَا قَاضِيَ الْحَاجَاتِ",
            meaningFa = "ای برآورنده نیازها",
            virtueFa = "یادآوری مهربانی خداوند در لحظه‌های نیازمندی"
        ),
        WeekdayDhikr(
            dayIndex = 3,
            dayNameFa = "سه‌شنبه",
            arabicText = "يَا أَرْحَمَ الرَّاحِمِينَ",
            meaningFa = "ای مهربان‌ترین مهربانان",
            virtueFa = "تقویت امید، دلگرمی و آرامش قلبی"
        ),
        WeekdayDhikr(
            dayIndex = 4,
            dayNameFa = "چهارشنبه",
            arabicText = "يَا حَيُّ يَا قَيُّومُ",
            meaningFa = "ای زنده و پاینده",
            virtueFa = "استواری در تصمیم‌ها و پایداری در مسیر نیکی"
        ),
        WeekdayDhikr(
            dayIndex = 5,
            dayNameFa = "پنجشنبه",
            arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَلِكُ الْحَقُّ الْمُبِينُ",
            meaningFa = "معبودی جز خداوند یکتا و فرمانروای برحق و آشکار نیست",
            virtueFa = "ذکر ویژه پنجشنبه برای روشنی دل و برکت روزی"
        ),
        WeekdayDhikr(
            dayIndex = 6,
            dayNameFa = "جمعه",
            arabicText = "اللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            meaningFa = "پروردگارا بر محمد و خاندان او درود فرست",
            virtueFa = "درود و صلوات در روز نورانی جمعه برای آرامش و معنویت"
        )
    )

    fun dhikrForDayIndex(dayIndex: Int): WeekdayDhikr =
        weekdayDhikrs.getOrElse(dayIndex.coerceIn(0, 6)) { weekdayDhikrs.first() }

    val duas: List<DevotionalReading> = listOf(
        DevotionalReading(
            id = "dua_salamati",
            titleFa = "دعای سلامتی امام زمان (عج)",
            category = "دعا",
            subtitleFa = "یادآور امید، امنیت و دعای خیر برای همگان",
            arabicLines = listOf(
                "اللّٰهُمَّ كُنْ لِوَلِيِّكَ الْحُجَّةِ بْنِ الْحَسَنِ",
                "صَلَوَاتُكَ عَلَيْهِ وَعَلٰى آبَائِهِ",
                "فِي هٰذِهِ السَّاعَةِ وَفِي كُلِّ سَاعَةٍ",
                "وَلِيّاً وَحَافِظاً وَقَائِداً وَنَاصِراً وَدَلِيلًا وَعَيْناً",
                "حَتَّىٰ تُسْكِنَهُ أَرْضَكَ طَوْعاً وَتُمَتِّعَهُ فِيهَا طَوِيلاً"
            ),
            reflectionFa = "درخواست پناه، محافظت، راهنمایی و سرانجام نیک برای ولی‌امر و گسترش عدالت و آرامش در زمین."
        ),
        DevotionalReading(
            id = "dua_morning",
            titleFa = "مناجات کوتاه آغاز روز",
            category = "دعا",
            subtitleFa = "دعای سحرگاهی برای شروعی پرانرژی و باطراوت",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "اللّٰهُمَّ إِنِّي أَسْأَلُكَ عِلْماً نَافِعاً",
                "وَرِزْقاً طَيِّباً وَعَمَلاً مُتَقَبَّلاً",
                "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي"
            ),
            reflectionFa = "شروع هر صبح با درخواست دانایی سودمند، روزی پاکیزه، کردار نیک، گشایش دل و آسانی در کارها."
        ),
        DevotionalReading(
            id = "dua_shokr",
            titleFa = "نیایش شکرگزاری",
            category = "دعا",
            subtitleFa = "برای آرامش ذهن پیش از استراحت یا پایان شیفت کاری",
            arabicLines = listOf(
                "الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِينَ",
                "اللّٰهُمَّ لَكَ الْحَمْدُ عَلٰى نِعَمِكَ كُلِّهَا",
                "مَا عَلِمْتُ مِنْهَا وَمَا لَمْ أَعْلَمْ",
                "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ"
            ),
            reflectionFa = "قدردانی از تمامی نعمت‌های پیدا و پنهان زندگی، آرامش‌بخش دل و سرچشمه برکت در روزهای آینده است."
        ),
        DevotionalReading(
            id = "dua_faraj_short",
            titleFa = "دعای گشایش و آرامش",
            category = "دعا",
            subtitleFa = "برای لحظه‌های دلتنگی و طلب خیر",
            arabicLines = listOf(
                "إِلٰهِي عَظُمَ الْبَلَاءُ وَبَرِحَ الْخَفَاءُ",
                "يَا اللّٰهُ يَا رَحْمٰنُ يَا رَحِيمُ",
                "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلٰى دِينِكَ",
                "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ"
            ),
            reflectionFa = "تکیه بر پروردگار مهربان و درخواست ثبات قدم و گشایش در دشواری‌ها."
        )
    )

    val shortSurahs: List<DevotionalReading> = listOf(
        DevotionalReading(
            id = "surah_tawhid",
            titleFa = "سوره توحید (اخلاص)",
            category = "قرآن کوتاه",
            subtitleFa = "۴ آیه • یادآور یگانگی پروردگار",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "قُلْ هُوَ اللّٰهُ أَحَدٌ ۝ اللّٰهُ الصَّمَدُ",
                "لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُنْ لَهُ كُفُواً أَحَدٌ"
            ),
            reflectionFa = "بیان صریح یکتایی، بی‌نیازی مطلق و بی‌همتایی خداوند."
        ),
        DevotionalReading(
            id = "surah_asr",
            titleFa = "سوره عصر",
            category = "قرآن کوتاه",
            subtitleFa = "۳ آیه • ارزش زمان، ایمان و عمل نیک",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "وَالْعَصْرِ ۝ إِنَّ الْإِنْسَانَ لَفِي خُسْرٍ",
                "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ"
            ),
            reflectionFa = "یادآوری قدر لحظه‌های گذرا و چهار ستون رستگاری: ایمان، کار نیک، سفارش به حقیقت و شکیبایی."
        ),
        DevotionalReading(
            id = "surah_kawthar",
            titleFa = "سوره کوثر",
            category = "قرآن کوتاه",
            subtitleFa = "۳ آیه • خیر کثیر، نماز و سپاس",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
                "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
            ),
            reflectionFa = "مژده خیر فراوان و دعوت به نیایش خالصانه و شکر در برابر نعمت."
        ),
        DevotionalReading(
            id = "surah_sharh",
            titleFa = "سوره انشراح",
            category = "قرآن کوتاه",
            subtitleFa = "۸ آیه • پس از هر دشواری آسانی است",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ ۝ وَوَضَعْنَا عَنْكَ وِزْرَكَ",
                "فَإِنَّ مَعَ الْعُسْرِ يُسْراً ۝ إِنَّ مَعَ الْعُسْرِ يُسْراً",
                "فَإِذَا فَرَغْتَ فَانْصَبْ ۝ وَإِلٰى رَبِّكَ فَارْغَبْ"
            ),
            reflectionFa = "نوید گشایش دل و آرامش روحی؛ با هر سختی آسانی همراه است و دل را با امید به پروردگار پیوند می‌زند."
        ),
        DevotionalReading(
            id = "surah_qadr",
            titleFa = "سوره قدر",
            category = "قرآن کوتاه",
            subtitleFa = "۵ آیه • شب پربرکت سلام و آرامش",
            arabicLines = listOf(
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
                "إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ",
                "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ",
                "لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْرٍ",
                "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ"
            ),
            reflectionFa = "بزرگداشت شب سرشار از برکت و آرامش که تا سپیده‌دم ادامه دارد."
        )
    )
}
