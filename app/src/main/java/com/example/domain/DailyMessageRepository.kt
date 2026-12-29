package com.example.domain

import com.example.data.prefs.UserGender
import kotlin.random.Random

data class DailyMessageEntry(
    val id: String,
    val text: String,
    val themeLabel: String,
    val targetGender: UserGender = UserGender.UNSPECIFIED
)

data class DailyMessageResult(
    val id: String,
    val text: String,
    val themeLabel: String,
    val isBirthdayGreeting: Boolean = false
)

data class DailyMessageRotationState(
    val lastMessageId: String,
    val lastJdn: Int,
    val shownIds: Set<String>,
    val cycleSeed: Int
)

/**
 * Curated offline Persian human-centered daily messages.
 * Tone: calm, warm, grounded, natural; zero AI clichés, zero stereotypes, zero unsourced religious claims.
 * Uses deterministic non-repeating cycle tracking so no message repeats until the full pool is exhausted.
 */
object DailyMessageRepository {

    private val neutralEntries: List<DailyMessageEntry> = listOf(
        "یک فنجان آرامش در آغاز روز، از هر عجله‌ای کارسازتر است." to "آرامش",
        "کارهای بزرگ معمولاً با همین قدم‌های کوچک و پیوسته شکل می‌گیرند." to "پشتکار",
        "اگر امروز همه‌چیز مطابق برنامه پیش نرفت، اشکالی ندارد؛ دوباره شروع کردن هم خودش مهارت است." to "مهربانی با خود",
        "گاه یک تشکر ساده از آدم‌های اطرافمان، حال کل یک روز را عوض می‌کند." to "قدردانی",
        "لازم نیست امروز همه کارها تمام شوند؛ کافی است مهم‌ترینش با دقت انجام شود." to "تمرکز",
        "صبر فقط انتظار نیست؛ نوعی هوشمندی آرام در میان روزهای شلوغ است." to "شکیبایی",
        "هوای امروزتان را با چند نفس عمیق و یک لبخند واقعی تازه کنید." to "طراوت",
        "آدم‌های قابل اعتماد معمولاً همان‌هایی هستند که به وعده‌های کوچکشان عمل می‌کنند." to "نظم",
        "خستگی نشانه ضعف نیست؛ یادآوری است برای استراحت به‌موقع." to "مراقبت",
        "گاهی بهترین پیشرفت، رها کردن یک نگرانی بی‌فایده است." to "رهاسازی",
        "پیشرفت واقعی اغلب بی‌سروصدا اتفاق می‌افتد؛ به روند خودتان اعتماد کنید." to "رشد",
        "یک حرف خوش و بدون کنایه، ساده‌ترین هدیه‌ای است که می‌توانیم امروز بدهیم." to "همدلی",
        "اگر ذهنتان شلوغ است، کار بعدی را روی یک تکه کاغذ بنویسید؛ سنگینی‌اش نصف می‌شود." to "وضوح",
        "شروع دوباره همیشه از ایستادن در گذشته ارزشمندتر است." to "امید",
        "در میان برنامه‌ها و ساعت‌ها، چند دقیقه برای حال خوب خودتان نگه دارید." to "تعادل",
        "کیفیت کار امروز، آرامش فردا را می‌سازد." to "دقت",
        "هیچ‌کس از مسیر آرامِ مداوم ضرر نکرده است." to "استمرار",
        "مقایسه خودمان با دیگران معمولاً تنها تمرکزمان را می‌گیرد؛ دیروز خودتان معیار بهتری است." to "خودباوری",
        "وقتی چیزی را نمی‌دانیم، پرسیدن نشانه هوشیاری است." to "یادگیری",
        "یک گوش شنوای صمیمی، گاهی از هزار نصیحت اثرگذارتر است." to "ارتباط",
        "خوشحالی‌های کوچک روزمره را بی‌تفاوت رد نکنید؛ زندگی از همین‌ها ساخته می‌شود." to "سپاسگزاری",
        "نظم ملایم و همیشگی، خیلی بیشتر از سخت‌گیری‌های مقطعی دوام می‌آورد." to "انضباط",
        "قبل از پاسخ دادن در لحظه‌های پرفشار، پنج ثانیه مکث کنید." to "خویشتن‌داری",
        "هر روز فرصتی تازه است تا کمی ساده‌تر و روشن‌تر زندگی کنیم." to "سادگی",
        "کار خوب وقتی ارزش بیشتری دارد که با احترام انجام شود." to "منش",
        "به خودتان حق بدهید که بعضی روزها فقط آرام باشید و پیش بروید." to "آسودگی",
        "یک تماس کوتاه با کسی که دوستش دارید، می‌تواند بهترین بخش امروز باشد." to "پیوند",
        "روشن کردن مسیر برای دیگران، نور خودمان را کم نمی‌کند." to "سخاوت",
        "اگر کار دشواری پیش رو دارید، آن را به دو قدم خیلی کوچک تقسیم کنید." to "تدبیر",
        "امروز هم یک فرصت واقعی برای ساختن عادتی تازه و مفید است." to "سازندگی",
        "زیبایی صبح، حتی در روزهای ابری هم پیدا است اگر کمی آهسته‌تر نگاه کنیم." to "توجه",
        "آدمِ آرام در میانه روزهای پرشتاب، بهترین تصمیم‌ها را می‌گیرد." to "متانت",
        "قدردان تلاشی باشید که در همین هفته‌های گذشته انجام داده‌اید." to "انصاف",
        "برای بهتر شدن لازم نیست کامل باشیم؛ کافی است صادقانه تلاش کنیم." to "صداقت",
        "ساده حرف زدن، روشن فکر کردن و به‌موقع عمل کردن همیشه می‌درخشد." to "پختگی",
        "شبِ آرام نتیجه روزی است که در آن به توان خودتان احترام گذاشته‌اید." to "توازن",
        "بعضی کارها زمان می‌برند؛ عجله فقط لذت مسیر را کمرنگ می‌کند." to "حوصله",
        "دقت در جزئیات کوچک، امضای آدم‌های مسئولیت‌پذیر است." to "تعهد",
        "به یاد داشته باشید: استراحت هم جزئی از برنامه یک روز خوب است." to "احیا",
        "امیدوار بودن به معنای ندیدن سختی‌ها نیست؛ یعنی باور به گذر از آن‌ها." to "امیدواری",
        "امروز را فقط برای امروز زندگی کنید؛ همین مقدار برای یک قدم مؤثر کافی است." to "حضور",
        "هر گفت‌وگوی محترمانه، دنیای کوچک اطرافمان را امن‌تر می‌کند." to "احترام",
        "نخستین گام را سبک بردارید؛ بقیه مسیر خودش را نشان می‌دهد." to "آغاز",
        "گوشه دلتان جایی برای مهربانی بی‌چشم‌داشت نگه دارید." to "مهربانی",
        "شادی پایدار از هماهنگی بین حرف، فکر و عمل می‌آید." to "یکپارچگی",
        "کافی است امروز یک گره کوچک از کار خودتان یا دیگری باز کنید." to "اثرگذاری",
        "سفرهای طولانی هم از یک صبح معمولی و یک تصمیم ساده شروع می‌شوند." to "حرکت",
        "به یاد دارید پارسال چه نگرانی‌هایی داشتید که امروز گذشته‌اند؟ امروز هم می‌گذرد." to "دوراندیشی"
    ).mapIndexed { idx, (text, label) ->
        DailyMessageEntry(id = "n_${idx + 1}", text = text, themeLabel = label)
    }

    private val maleWarmEntries: List<DailyMessageEntry> = listOf(
        DailyMessageEntry(
            id = "m_1",
            text = "دوست عزیز، امروز با خیال راحت قدم اول را بردار؛ باقی مسیر هموارتر از آن است که به نظر می‌رسد.",
            themeLabel = "همراهی",
            targetGender = UserGender.MALE
        ),
        DailyMessageEntry(
            id = "m_2",
            text = "در شلوغی امروز، یک لحظه برای خودت بایست و به راهی که تا اینجا آمده‌ای لبخند بزن.",
            themeLabel = "قدردانی",
            targetGender = UserGender.MALE
        )
    )

    private val femaleWarmEntries: List<DailyMessageEntry> = listOf(
        DailyMessageEntry(
            id = "f_1",
            text = "دوست گرامی، دقت و صبوری‌ای که در جریان روزت به خرج می‌دهی، واقعاً ارزشمند است.",
            themeLabel = "همراهی",
            targetGender = UserGender.FEMALE
        ),
        DailyMessageEntry(
            id = "f_2",
            text = "در شلوغی امروز، یک لحظه برای خودت بایست و به راهی که تا اینجا آمده‌ای لبخند بزن.",
            themeLabel = "قدردانی",
            targetGender = UserGender.FEMALE
        )
    )

    fun poolFor(gender: UserGender): List<DailyMessageEntry> = when (gender) {
        UserGender.MALE -> neutralEntries + maleWarmEntries
        UserGender.FEMALE -> neutralEntries + femaleWarmEntries
        UserGender.UNSPECIFIED -> neutralEntries
    }

    fun isBirthdayToday(profileBirthJalali: String, todayPersian: PersianDate): Boolean {
        val parts = profileBirthJalali.trim().split("-")
        if (parts.size != 3) return false
        val bm = parts[1].toIntOrNull() ?: return false
        val bd = parts[2].toIntOrNull() ?: return false
        return bm == todayPersian.month && bd == todayPersian.day
    }

    /**
     * Resolves the message for `jdn` using the persisted non-repeating rotation state.
     * - Returns the exact same message on repeated app restarts during the same `jdn`.
     * - Picks deterministically from unshown entries until the full pool is exhausted.
     * - Reshuffles with a new seed only after every entry in the pool has been shown.
     */
    fun selectNextMessage(
        jdn: Int,
        todayPersian: PersianDate,
        displayName: String,
        birthJalali: String,
        gender: UserGender,
        rotationState: DailyMessageRotationState
    ): Pair<DailyMessageResult, DailyMessageRotationState> {
        val namePrefix = displayName.trim().takeIf { it.isNotEmpty() }
        if (birthJalali.isNotBlank() && isBirthdayToday(birthJalali, todayPersian)) {
            val greeting = if (namePrefix != null) {
                "$namePrefix عزیز، زادروزتان مبارک. برایتان سالی سرشار از سلامتی، آرامش و روزهای روشن آرزو می‌کنیم."
            } else {
                "زادروزتان مبارک. برایتان سالی سرشار از سلامتی، آرامش و روزهای روشن آرزو می‌کنیم."
            }
            return DailyMessageResult(
                id = "birthday_${todayPersian.year}",
                text = greeting,
                themeLabel = "تبریک زادروز",
                isBirthdayGreeting = true
            ) to rotationState
        }

        val pool = poolFor(gender)
        val poolById = pool.associateBy { it.id }

        // Keep today's already-selected message stable across app restarts
        if (rotationState.lastJdn == jdn && poolById.containsKey(rotationState.lastMessageId)) {
            val kept = poolById.getValue(rotationState.lastMessageId)
            val text = decorateWithOptionalName(kept.text, namePrefix, jdn)
            return DailyMessageResult(kept.id, text, kept.themeLabel) to rotationState
        }

        val validShown = rotationState.shownIds.intersect(poolById.keys)
        val (remainingPool, nextSeed, baseShown) = if (validShown.size >= pool.size) {
            // Entire collection exhausted -> deterministically start a fresh cycle
            val freshSeed = rotationState.cycleSeed + 1
            val shuffled = pool.shuffled(Random(freshSeed * 9973))
            // Avoid immediate back-to-back repeat across cycle boundary
            val firstChoice = if (shuffled.size > 1 && shuffled.first().id == rotationState.lastMessageId) {
                listOf(shuffled[1]) + shuffled.filterIndexed { idx, _ -> idx != 1 }
            } else {
                shuffled
            }
            Triple(firstChoice, freshSeed, emptySet<String>())
        } else {
            val ordered = pool.shuffled(Random(rotationState.cycleSeed * 9973))
            val unshown = ordered.filter { it.id !in validShown }
            Triple(unshown, rotationState.cycleSeed, validShown)
        }

        val chosen = remainingPool.first()
        val updatedState = DailyMessageRotationState(
            lastMessageId = chosen.id,
            lastJdn = jdn,
            shownIds = baseShown + chosen.id,
            cycleSeed = nextSeed
        )
        val text = decorateWithOptionalName(chosen.text, namePrefix, jdn)
        return DailyMessageResult(chosen.id, text, chosen.themeLabel) to updatedState
    }

    private fun decorateWithOptionalName(body: String, namePrefix: String?, jdn: Int): String =
        if (namePrefix != null && jdn % 5 == 0) "$namePrefix، $body" else body

    /**
     * Backward-compatible deterministic helper used by existing callers/tests.
     */
    fun messageForDate(
        jdn: Int,
        todayPersian: PersianDate,
        displayName: String,
        birthJalali: String,
        gender: UserGender
    ): DailyMessageResult {
        val namePrefix = displayName.trim().takeIf { it.isNotEmpty() }
        if (birthJalali.isNotBlank() && isBirthdayToday(birthJalali, todayPersian)) {
            val greeting = if (namePrefix != null) {
                "$namePrefix عزیز، زادروزتان مبارک. برایتان سالی سرشار از سلامتی، آرامش و روزهای روشن آرزو می‌کنیم."
            } else {
                "زادروزتان مبارک. برایتان سالی سرشار از سلامتی، آرامش و روزهای روشن آرزو می‌کنیم."
            }
            return DailyMessageResult(
                id = "birthday_${todayPersian.year}",
                text = greeting,
                themeLabel = "تبریک زادروز",
                isBirthdayGreeting = true
            )
        }

        val pool = poolFor(gender)
        val idx = ((jdn % pool.size) + pool.size) % pool.size
        val chosen = pool[idx]
        return DailyMessageResult(
            id = chosen.id,
            text = decorateWithOptionalName(chosen.text, namePrefix, jdn),
            themeLabel = chosen.themeLabel,
            isBirthdayGreeting = false
        )
    }
}
