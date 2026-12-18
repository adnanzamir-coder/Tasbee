package app.tasbee.data

import java.time.LocalDate

/** Something the counter can count: a phrase of dhikr or a surah / passage of the Quran. */
sealed interface Countable {
    val key: String
    /** Arabic shown on the counter. */
    val arabic: String
    val title: String
    val meaning: String
    /** Suggested number of repetitions. */
    val target: Int
    /** Short guidance on how many times / when to say it. */
    val howMany: String
    /** The "tip": why it is worth saying. */
    val tip: String
    val source: String
}

data class Dhikr(
    val id: String,
    override val arabic: String,
    val transliteration: String,
    override val meaning: String,
    override val target: Int,
    override val howMany: String,
    override val tip: String,
    override val source: String,
) : Countable {
    override val key: String get() = "d:$id"
    override val title: String get() = transliteration
}

data class Verse(
    val surah: Int,
    val number: Int,
    val transliteration: String,
) {
    val arabic: String get() = QuranText.arabic(surah, number)
    val english: String get() = QuranText.english(surah, number)
}

data class Passage(
    val id: String,
    val name: String,
    val arabicName: String,
    val englishName: String,
    /** e.g. "Surah 112 · 4 verses" */
    val reference: String,
    val showBismillah: Boolean,
    val verses: List<Verse>,
    override val target: Int,
    override val howMany: String,
    override val tip: String,
    override val source: String,
) : Countable {
    override val key: String get() = "p:$id"
    override val arabic: String get() = arabicName
    override val title: String get() = name
    override val meaning: String get() = englishName
}

data class RoutineStep(val key: String, val target: Int)

data class Routine(
    val id: String,
    val title: String,
    val description: String,
    val source: String,
    val steps: List<RoutineStep>,
)

object Library {

    val bismillah: String get() = QuranText.arabic(1, 1)

    val dhikr: List<Dhikr> = listOf(
        Dhikr(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            meaning = "Glory be to Allah",
            target = 33,
            howMany = "33 times after each prayer",
            tip = "The Prophet ﷺ asked: \"Is any of you unable to earn a thousand good deeds every day?\" " +
                "Glorify Allah 100 times, and a thousand good deeds are written for you or a thousand sins are removed.",
            source = "Sahih Muslim 2698",
        ),
        Dhikr(
            id = "alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            meaning = "All praise is for Allah",
            target = 33,
            howMany = "33 times after each prayer",
            tip = "\"Alhamdulillah fills the scale, and SubhanAllah and Alhamdulillah together fill " +
                "what is between the heavens and the earth.\"",
            source = "Sahih Muslim 223",
        ),
        Dhikr(
            id = "allahuakbar",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            meaning = "Allah is the Greatest",
            target = 33,
            howMany = "33 times after each prayer (34 at bedtime)",
            tip = "Completes the after-prayer tasbih. Whoever says SubhanAllah, Alhamdulillah and Allahu Akbar " +
                "33 times each after every prayer and completes the hundred with \"La ilaha illallahu wahdahu...\", " +
                "has his sins forgiven even if they were like the foam of the sea.",
            source = "Sahih Muslim 597",
        ),
        Dhikr(
            id = "lailahaillallah",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            meaning = "There is no god but Allah",
            target = 100,
            howMany = "Any time, as often as you can",
            tip = "\"The best remembrance is La ilaha illallah, and the best supplication is Alhamdulillah.\"",
            source = "Jami' at-Tirmidhi 3383 (hasan)",
        ),
        Dhikr(
            id = "subhanallahi-wa-bihamdihi",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi",
            meaning = "Glory be to Allah, and praise be to Him",
            target = 100,
            howMany = "100 times a day",
            tip = "Whoever says it 100 times a day has his sins wiped away, even if they are like the foam of the sea.",
            source = "Sahih al-Bukhari 6405, Sahih Muslim 2691",
        ),
        Dhikr(
            id = "two-light-words",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim",
            meaning = "Glory be to Allah and praise be to Him; glory be to Allah, the Magnificent",
            target = 33,
            howMany = "Any time, as often as you can",
            tip = "\"Two words that are light on the tongue, heavy on the scale, and beloved to the Most Merciful.\"",
            source = "Sahih al-Bukhari 6406, Sahih Muslim 2694",
        ),
        Dhikr(
            id = "astaghfirullah",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            meaning = "I seek Allah's forgiveness",
            target = 100,
            howMany = "100 times a day",
            tip = "The Prophet ﷺ said: \"O people, turn to Allah in repentance, for I turn to Him " +
                "a hundred times a day.\"",
            source = "Sahih Muslim 2702",
        ),
        Dhikr(
            id = "la-hawla",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            meaning = "There is no power and no strength except with Allah",
            target = 33,
            howMany = "Any time, especially when things feel hard",
            tip = "\"It is one of the treasures of Paradise.\"",
            source = "Sahih al-Bukhari 6384, Sahih Muslim 2704",
        ),
        Dhikr(
            id = "salawat",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad",
            meaning = "O Allah, send Your blessings upon Muhammad and the family of Muhammad",
            target = 100,
            howMany = "Often, especially on Fridays",
            tip = "\"Whoever sends blessings upon me once, Allah sends blessings upon him ten times.\"",
            source = "Sahih Muslim 408",
        ),
        Dhikr(
            id = "tahlil",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "La ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamd, " +
                "wa huwa 'ala kulli shay'in qadir",
            meaning = "There is no god but Allah alone, with no partner. His is the dominion and His is the praise, " +
                "and He has power over all things",
            target = 100,
            howMany = "100 times a day",
            tip = "Said 100 times in a day, it is like freeing ten slaves: 100 good deeds are written, " +
                "100 sins are erased, and it is a protection from Shaytan for that day until evening.",
            source = "Sahih al-Bukhari 3293, Sahih Muslim 2691",
        ),
        Dhikr(
            id = "four-beloved-words",
            arabic = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
            transliteration = "SubhanAllah, walhamdulillah, wa la ilaha illallah, wallahu akbar",
            meaning = "Glory be to Allah, all praise is for Allah, there is no god but Allah, and Allah is the Greatest",
            target = 33,
            howMany = "Any time, as often as you can",
            tip = "\"The most beloved words to Allah are four... It does not matter which of them you begin with.\"",
            source = "Sahih Muslim 2137",
        ),
        Dhikr(
            id = "adada-khalqihi",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
            transliteration = "SubhanAllahi wa bihamdihi, 'adada khalqihi, wa rida nafsihi, wa zinata 'arshihi, " +
                "wa midada kalimatihi",
            meaning = "Glory and praise be to Allah, as many times as the number of His creation, as much as pleases Him, " +
                "as much as the weight of His Throne, and as much as the ink of His words",
            target = 3,
            howMany = "3 times, in the morning",
            tip = "The Prophet ﷺ taught these words to Juwayriyah and said that, said three times, " +
                "they would outweigh everything she had said since dawn.",
            source = "Sahih Muslim 2726",
        ),
        Dhikr(
            id = "dua-yunus",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "La ilaha illa anta, subhanaka, inni kuntu minaz-zalimin",
            meaning = "There is no god but You. Glory be to You. Indeed, I have been of the wrongdoers",
            target = 33,
            howMany = "In times of difficulty (Quran 21:87)",
            tip = "The supplication of Prophet Yunus in the belly of the whale. \"No Muslim ever calls upon his " +
                "Lord with it for anything, except that Allah answers him.\"",
            source = "Jami' at-Tirmidhi 3505",
        ),
        Dhikr(
            id = "hasbunallah",
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "Hasbunallahu wa ni'mal-wakil",
            meaning = "Allah is sufficient for us, and He is the best Disposer of affairs",
            target = 33,
            howMany = "When worried or afraid (Quran 3:173)",
            tip = "Ibrahim said it when he was thrown into the fire, and Muhammad ﷺ said it when told " +
                "that an army had gathered against them.",
            source = "Sahih al-Bukhari 4563",
        ),
    )

    val passages: List<Passage> = listOf(
        Passage(
            id = "al-fatiha",
            name = "Al-Fatihah",
            arabicName = "سُورَةُ الفَاتِحَة",
            englishName = "The Opening",
            reference = "Surah 1 · 7 verses",
            showBismillah = false, // The basmala is verse 1 of Al-Fatihah.
            verses = listOf(
                Verse(1, 1, "Bismillahir-Rahmanir-Rahim"),
                Verse(1, 2, "Al-hamdu lillahi Rabbil-'alamin"),
                Verse(1, 3, "Ar-Rahmanir-Rahim"),
                Verse(1, 4, "Maliki yawmid-din"),
                Verse(1, 5, "Iyyaka na'budu wa iyyaka nasta'in"),
                Verse(1, 6, "Ihdinas-siratal-mustaqim"),
                Verse(1, 7, "Siratal-ladhina an'amta 'alayhim, ghayril-maghdubi 'alayhim wa lad-dallin"),
            ),
            target = 1,
            howMany = "In every unit (rak'ah) of prayer",
            tip = "The Prophet ﷺ called it the greatest surah in the Quran: \"the seven oft-repeated verses " +
                "and the Great Quran that I have been given.\"",
            source = "Sahih al-Bukhari 4474",
        ),
        Passage(
            id = "ayat-al-kursi",
            name = "Ayat al-Kursi",
            arabicName = "آيَةُ الكُرْسِي",
            englishName = "The Verse of the Throne",
            reference = "Al-Baqarah 2:255",
            showBismillah = false,
            verses = listOf(
                Verse(
                    2, 255,
                    "Allahu la ilaha illa Huwal-Hayyul-Qayyum. La ta'khudhuhu sinatun wa la nawm. " +
                        "Lahu ma fis-samawati wa ma fil-ard. Man dhal-ladhi yashfa'u 'indahu illa bi-idhnih. " +
                        "Ya'lamu ma bayna aydihim wa ma khalfahum, wa la yuhituna bi shay'im-min 'ilmihi " +
                        "illa bima sha'. Wasi'a kursiyyuhus-samawati wal-ard, wa la ya'uduhu hifzuhuma, " +
                        "wa Huwal-'Aliyyul-'Azim",
                ),
            ),
            target = 1,
            howMany = "After each obligatory prayer, and before sleeping",
            tip = "The greatest verse in the Book of Allah. Recite it before you sleep and a guardian from Allah " +
                "will protect you, and Shaytan will not come near you until morning.",
            source = "Sahih Muslim 810, Sahih al-Bukhari 5010",
        ),
        Passage(
            id = "baqarah-end",
            name = "End of Al-Baqarah",
            arabicName = "خَوَاتِيمُ البَقَرَة",
            englishName = "The last two verses of The Cow",
            reference = "Al-Baqarah 2:285–286",
            showBismillah = false,
            verses = listOf(
                Verse(
                    2, 285,
                    "Amanar-Rasulu bima unzila ilayhi mir-Rabbihi wal-mu'minun. Kullun amana billahi " +
                        "wa mala'ikatihi wa kutubihi wa rusulih. La nufarriqu bayna ahadim-mir-rusulih. " +
                        "Wa qalu sami'na wa ata'na, ghufranaka Rabbana wa ilaykal-masir",
                ),
                Verse(
                    2, 286,
                    "La yukallifullahu nafsan illa wus'aha. Laha ma kasabat wa 'alayha mak-tasabat. " +
                        "Rabbana la tu'akhidhna in nasina aw akhta'na. Rabbana wa la tahmil 'alayna isran " +
                        "kama hamaltahu 'alal-ladhina min qablina. Rabbana wa la tuhammilna ma la taqata lana bih. " +
                        "Wa'fu 'anna, waghfir lana, warhamna. Anta mawlana fansurna 'alal-qawmil-kafirin",
                ),
            ),
            target = 1,
            howMany = "Every night",
            tip = "\"Whoever recites the last two verses of Surah al-Baqarah at night, they will be sufficient for him.\"",
            source = "Sahih al-Bukhari 5009, Sahih Muslim 807",
        ),
        Passage(
            id = "al-ikhlas",
            name = "Al-Ikhlas",
            arabicName = "سُورَةُ الإِخْلَاص",
            englishName = "Sincerity",
            reference = "Surah 112 · 4 verses",
            showBismillah = true,
            verses = listOf(
                Verse(112, 1, "Qul Huwallahu Ahad"),
                Verse(112, 2, "Allahus-Samad"),
                Verse(112, 3, "Lam yalid wa lam yulad"),
                Verse(112, 4, "Wa lam yakul-lahu kufuwan ahad"),
            ),
            target = 3,
            howMany = "3 times morning and evening, with Al-Falaq and An-Nas",
            tip = "It is equal to a third of the Quran. Recited three times with Al-Falaq and An-Nas " +
                "in the morning and evening, they will suffice you against everything.",
            source = "Sahih al-Bukhari 5013, Sahih Muslim 811, Sunan Abi Dawud 5082",
        ),
        Passage(
            id = "al-falaq",
            name = "Al-Falaq",
            arabicName = "سُورَةُ الفَلَق",
            englishName = "The Daybreak",
            reference = "Surah 113 · 5 verses",
            showBismillah = true,
            verses = listOf(
                Verse(113, 1, "Qul a'udhu bi Rabbil-falaq"),
                Verse(113, 2, "Min sharri ma khalaq"),
                Verse(113, 3, "Wa min sharri ghasiqin idha waqab"),
                Verse(113, 4, "Wa min sharrin-naffathati fil-'uqad"),
                Verse(113, 5, "Wa min sharri hasidin idha hasad"),
            ),
            target = 3,
            howMany = "3 times morning and evening, and before sleeping",
            tip = "A surah of protection. Before sleeping, the Prophet ﷺ would recite Al-Ikhlas, Al-Falaq " +
                "and An-Nas into his cupped hands and wipe over his body, three times.",
            source = "Sahih Muslim 814, Sahih al-Bukhari 5017",
        ),
        Passage(
            id = "an-nas",
            name = "An-Nas",
            arabicName = "سُورَةُ النَّاس",
            englishName = "Mankind",
            reference = "Surah 114 · 6 verses",
            showBismillah = true,
            verses = listOf(
                Verse(114, 1, "Qul a'udhu bi Rabbin-nas"),
                Verse(114, 2, "Malikin-nas"),
                Verse(114, 3, "Ilahin-nas"),
                Verse(114, 4, "Min sharril-waswasil-khannas"),
                Verse(114, 5, "Alladhi yuwaswisu fi sudurin-nas"),
                Verse(114, 6, "Minal-jinnati wan-nas"),
            ),
            target = 3,
            howMany = "3 times morning and evening, and before sleeping",
            tip = "Seeks refuge from the whisperer. The Prophet ﷺ said of Al-Falaq and An-Nas: " +
                "\"Verses have been revealed tonight the like of which has never been seen.\"",
            source = "Sahih Muslim 814",
        ),
        Passage(
            id = "al-kafirun",
            name = "Al-Kafirun",
            arabicName = "سُورَةُ الكَافِرُون",
            englishName = "The Disbelievers",
            reference = "Surah 109 · 6 verses",
            showBismillah = true,
            verses = listOf(
                Verse(109, 1, "Qul ya ayyuhal-kafirun"),
                Verse(109, 2, "La a'budu ma ta'budun"),
                Verse(109, 3, "Wa la antum 'abiduna ma a'bud"),
                Verse(109, 4, "Wa la ana 'abidum-ma 'abadtum"),
                Verse(109, 5, "Wa la antum 'abiduna ma a'bud"),
                Verse(109, 6, "Lakum dinukum wa liya din"),
            ),
            target = 1,
            howMany = "Before sleeping, and in the 2 sunnah units before Fajr",
            tip = "Recite it before you sleep: it is a declaration of freedom from associating partners with Allah. " +
                "The Prophet ﷺ recited it with Al-Ikhlas in the two units before Fajr.",
            source = "Sunan Abi Dawud 5055, Sahih Muslim 726",
        ),
        Passage(
            id = "al-kawthar",
            name = "Al-Kawthar",
            arabicName = "سُورَةُ الكَوْثَر",
            englishName = "Abundance",
            reference = "Surah 108 · 3 verses",
            showBismillah = true,
            verses = listOf(
                Verse(108, 1, "Inna a'taynakal-kawthar"),
                Verse(108, 2, "Fasalli li Rabbika wanhar"),
                Verse(108, 3, "Inna shani'aka huwal-abtar"),
            ),
            target = 1,
            howMany = "The shortest surah: easy to memorise and use in prayer",
            tip = "When it was revealed, the Prophet ﷺ explained that al-Kawthar is a river in Paradise " +
                "that his Lord has promised him.",
            source = "Sahih Muslim 400",
        ),
        Passage(
            id = "al-asr",
            name = "Al-'Asr",
            arabicName = "سُورَةُ العَصْر",
            englishName = "Time",
            reference = "Surah 103 · 3 verses",
            showBismillah = true,
            verses = listOf(
                Verse(103, 1, "Wal-'asr"),
                Verse(103, 2, "Innal-insana lafi khusr"),
                Verse(103, 3, "Illal-ladhina amanu wa 'amilus-salihati wa tawasaw bil-haqqi wa tawasaw bis-sabr"),
            ),
            target = 1,
            howMany = "Any time: short enough to reflect on daily",
            tip = "Three verses that sum up success: faith, good deeds, and urging one another to truth and patience. " +
                "Imam ash-Shafi'i said that if people reflected on this surah alone, it would be enough for them.",
            source = "Imam ash-Shafi'i, quoted in Tafsir Ibn Kathir",
        ),
    )

    val routines: List<Routine> = listOf(
        Routine(
            id = "after-prayer",
            title = "After-prayer tasbih",
            description = "SubhanAllah ×33, Alhamdulillah ×33, Allahu Akbar ×33, then the tahlil once to make 100.",
            source = "Sahih Muslim 597",
            steps = listOf(
                RoutineStep("d:subhanallah", 33),
                RoutineStep("d:alhamdulillah", 33),
                RoutineStep("d:allahuakbar", 33),
                RoutineStep("d:tahlil", 1),
            ),
        ),
        Routine(
            id = "bedtime",
            title = "Before sleeping",
            description = "SubhanAllah ×33, Alhamdulillah ×33, Allahu Akbar ×34: taught to Fatimah and Ali " +
                "as better for them than a servant.",
            source = "Sahih al-Bukhari 3705, Sahih Muslim 2727",
            steps = listOf(
                RoutineStep("d:subhanallah", 33),
                RoutineStep("d:alhamdulillah", 33),
                RoutineStep("d:allahuakbar", 34),
            ),
        ),
        Routine(
            id = "three-quls",
            title = "Morning & evening protection",
            description = "Al-Ikhlas, Al-Falaq and An-Nas, three times each: \"they will suffice you against everything.\"",
            source = "Sunan Abi Dawud 5082, Jami' at-Tirmidhi 3575",
            steps = listOf(
                RoutineStep("p:al-ikhlas", 3),
                RoutineStep("p:al-falaq", 3),
                RoutineStep("p:an-nas", 3),
            ),
        ),
    )

    private val byKey: Map<String, Countable> = (dhikr + passages).associateBy { it.key }

    val default: Countable get() = dhikr.first()

    fun find(key: String?): Countable? = key?.let { byKey[it] }

    fun routine(id: String?): Routine? = routines.firstOrNull { it.id == id }

    fun passage(id: String?): Passage? = passages.firstOrNull { it.id == id }

    /** Dhikr and surahs interleaved, so "next tip" alternates between the two. */
    val tips: List<Countable> = buildList<Countable> {
        val d = dhikr.iterator()
        val p = passages.iterator()
        while (d.hasNext() || p.hasNext()) {
            if (d.hasNext()) add(d.next())
            if (d.hasNext()) add(d.next())
            if (p.hasNext()) add(p.next())
        }
    }

    fun tipOfTheDay(): Int = Math.floorMod(LocalDate.now().toEpochDay(), tips.size.toLong()).toInt()
}

private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun Int.toArabicDigits(): String = toString().map { arabicDigits[it - '0'] }.joinToString("")
