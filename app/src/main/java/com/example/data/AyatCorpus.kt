package com.example.data

import com.example.domain.FavoriteType
import com.example.domain.ReligiousTextItem
import java.time.LocalDate

object AyatCorpus {

    val items: List<ReligiousTextItem> = listOf(
        ReligiousTextItem(
            id = "ayah_01",
            type = FavoriteType.AYAH,
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            transliteration = "Fa-inna ma'al-'usri yusra. Inna ma'al-'usri yusra.",
            translationEn = "For indeed, with hardship comes ease. Indeed, with hardship comes ease.",
            translationBn = "অতএব, নিশ্চয়ই কষ্টের সাথেই স্বস্তি রয়েছে। নিশ্চয়ই কষ্টের সাথেই স্বস্তি রয়েছে।",
            referenceEn = "Surah Ash-Sharh 94:5–6",
            referenceBn = "সূরা আশ-শারহ ৯৪:৫–৬"
        ),
        ReligiousTextItem(
            id = "ayah_02",
            type = FavoriteType.AYAH,
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            transliteration = "La yukallifullahu nafsan illa wus'aha.",
            translationEn = "Allah does not burden a soul beyond that it can bear.",
            translationBn = "আল্লাহ কোনো ব্যক্তিকে তার সাধ্যের বাইরে দায়িত্ব চাপিয়ে দেন না।",
            referenceEn = "Surah Al-Baqarah 2:286",
            referenceBn = "সূরা আল-বাকারা ২:২৮৬"
        ),
        ReligiousTextItem(
            id = "ayah_03",
            type = FavoriteType.AYAH,
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            transliteration = "Fadhkuruni adhkurkum washkuru li wala takfurun.",
            translationEn = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            translationBn = "সুতরাং তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব। আর আমার কৃতজ্ঞতা প্রকাশ করো, অকৃতজ্ঞ হয়ো না।",
            referenceEn = "Surah Al-Baqarah 2:152",
            referenceBn = "সূরা আল-বাকারা ২:১৫২"
        ),
        ReligiousTextItem(
            id = "ayah_04",
            type = FavoriteType.AYAH,
            arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            transliteration = "Ala bidhikrillahi tatma'innul-qulub.",
            translationEn = "Unquestionably, by the remembrance of Allah hearts are assured.",
            translationBn = "জেনে রেখো, আল্লাহর স্মরণেই অন্তরসমূহ প্রশান্তি লাভ করে।",
            referenceEn = "Surah Ar-Ra'd 13:28",
            referenceBn = "সূরা আর-রা'দ ১৩:২৮"
        ),
        ReligiousTextItem(
            id = "ayah_05",
            type = FavoriteType.AYAH,
            arabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
            transliteration = "Wa idha sa'alaka 'ibadi 'anni fa-inni qarib, ujibu da'watad-da'i idha da'an.",
            translationEn = "And when My servants ask you concerning Me — indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.",
            translationBn = "আর যখন আমার বান্দারা আমার সম্পর্কে তোমাকে জিজ্ঞেস করে, তখন (বলো) আমি তো নিকটেই আছি। আহ্বানকারী যখন আমাকে ডাকে, আমি তার ডাকে সাড়া দিই।",
            referenceEn = "Surah Al-Baqarah 2:186",
            referenceBn = "সূরা আল-বাকারা ২:১৮৬"
        ),
        ReligiousTextItem(
            id = "ayah_06",
            type = FavoriteType.AYAH,
            arabic = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ وَإِنَّهَا لَكَبِيرَةٌ إِلَّا عَلَى الْخَاشِعِينَ",
            transliteration = "Wasta'inu bis-sabri was-salah, wa innaha lakabiratun illa 'alal-khashi'in.",
            translationEn = "And seek help through patience and prayer, and indeed, it is difficult except for the humbly submissive.",
            translationBn = "আর তোমরা ধৈর্য ও সালাতের মাধ্যমে সাহায্য প্রার্থনা করো। নিশ্চয়ই তা বিনয়ীগণ ব্যতীত অন্যদের কাছে কঠিন।",
            referenceEn = "Surah Al-Baqarah 2:45",
            referenceBn = "সূরা আল-বাকারা ২:৪৫"
        ),
        ReligiousTextItem(
            id = "ayah_07",
            type = FavoriteType.AYAH,
            arabic = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            transliteration = "Wa man yatawakkal 'alallahi fahuwa hasbuh.",
            translationEn = "And whoever relies upon Allah — then He is sufficient for him.",
            translationBn = "আর যে ব্যক্তি আল্লাহর ওপর ভরসা করে, তার জন্য তিনিই যথেষ্ট।",
            referenceEn = "Surah At-Talaq 65:3",
            referenceBn = "সূরা আত-তালাক ৬৫:৩"
        ),
        ReligiousTextItem(
            id = "ayah_08",
            type = FavoriteType.AYAH,
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            translationEn = "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.",
            translationBn = "হে আমাদের রব, আমাদের দুনিয়াতে কল্যাণ দান করুন এবং আখিরাতেও কল্যাণ দান করুন আর আমাদের জাহান্নামের শাস্তি থেকে রক্ষা করুন।",
            referenceEn = "Surah Al-Baqarah 2:201",
            referenceBn = "সূরা আল-বাকারা ২:২০১"
        ),
        ReligiousTextItem(
            id = "ayah_09",
            type = FavoriteType.AYAH,
            arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ",
            transliteration = "Qul ya 'ibadiyal-ladhina asrafu 'ala anfusihim la taqnatu mir-rahmatillah.",
            translationEn = "Say, O My servants who have transgressed against themselves, do not despair of the mercy of Allah.",
            translationBn = "বলুন, হে আমার বান্দারা, যারা নিজেদের ওপর জুলুম করেছ, তোমরা আল্লাহর রহমত থেকে নিরাশ হয়ো না।",
            referenceEn = "Surah Az-Zumar 39:53",
            referenceBn = "সূরা আয-যুমার ৩৯:৫৩"
        ),
        ReligiousTextItem(
            id = "ayah_10",
            type = FavoriteType.AYAH,
            arabic = "إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ وَلَذِكْرُ اللَّهِ أَكْبَرُ",
            transliteration = "Innas-salata tanha 'anil-fahsha'i wal-munkar, wa ladhikrullahi akbar.",
            translationEn = "Indeed, prayer prohibits immorality and wrongdoing, and the remembrance of Allah is greater.",
            translationBn = "নিশ্চয়ই সালাত অশ্লীল ও মন্দ কাজ থেকে বিরত রাখে। আর আল্লাহর স্মরণই সর্বশ্রেষ্ঠ।",
            referenceEn = "Surah Al-'Ankabut 29:45",
            referenceBn = "সূরা আল-আনকাবুত ২৯:৪৫"
        ),
        ReligiousTextItem(
            id = "ayah_11",
            type = FavoriteType.AYAH,
            arabic = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            transliteration = "La-in shakartum la-azidannakum.",
            translationEn = "If you are grateful, I will surely increase you in favor.",
            translationBn = "যদি তোমরা কৃতজ্ঞতা প্রকাশ করো, তবে আমি অবশ্যই তোমাদের জন্য (নিয়ামত) আরও বাড়িয়ে দেব।",
            referenceEn = "Surah Ibrahim 14:7",
            referenceBn = "সূরা ইবরাহিম ১৪:৭"
        ),
        ReligiousTextItem(
            id = "ayah_12",
            type = FavoriteType.AYAH,
            arabic = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ",
            transliteration = "Wa huwa ma'akum ayna ma kuntum.",
            translationEn = "And He is with you wherever you are.",
            translationBn = "আর তোমরা যেখানেই থাকো না কেন, তিনি তোমাদের সাথেই আছেন।",
            referenceEn = "Surah Al-Hadid 57:4",
            referenceBn = "সূরা আল-হাদিদ ৫৭:৪"
        ),
        ReligiousTextItem(
            id = "ayah_13",
            type = FavoriteType.AYAH,
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي",
            transliteration = "Rabbish-rah li sadri, wa yassir li amri.",
            translationEn = "My Lord, expand for me my breast and ease for me my task.",
            translationBn = "হে আমার রব, আমার বক্ষ প্রশস্ত করে দিন এবং আমার কাজ সহজ করে দিন।",
            referenceEn = "Surah Ta-Ha 20:25–26",
            referenceBn = "সূরা ত্বা-হা ২০:২৫–২৬"
        ),
        ReligiousTextItem(
            id = "ayah_14",
            type = FavoriteType.AYAH,
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma.",
            translationEn = "My Lord, increase me in knowledge.",
            translationBn = "হে আমার রব, আমার জ্ঞান বৃদ্ধি করে দিন।",
            referenceEn = "Surah Ta-Ha 20:114",
            referenceBn = "সূরা ত্বা-হা ২০:১১৪"
        ),
        ReligiousTextItem(
            id = "ayah_15",
            type = FavoriteType.AYAH,
            arabic = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            transliteration = "Innallaha ma'as-sabirin.",
            translationEn = "Indeed, Allah is with the patient.",
            translationBn = "নিশ্চয়ই আল্লাহ ধৈর্যশীলদের সাথে রয়েছেন।",
            referenceEn = "Surah Al-Baqarah 2:153",
            referenceBn = "সূরা আল-বাকারা ২:১৫৩"
        ),
        ReligiousTextItem(
            id = "ayah_16",
            type = FavoriteType.AYAH,
            arabic = "وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ",
            transliteration = "Wa rahmati wasi'at kulla shay'.",
            translationEn = "And My mercy encompasses all things.",
            translationBn = "আর আমার রহমত প্রতিটি বস্তুকে পরিব্যাপ্ত করে আছে।",
            referenceEn = "Surah Al-A'raf 7:156",
            referenceBn = "সূরা আল-আ'রাফ ৭:১৫৬"
        ),
        ReligiousTextItem(
            id = "ayah_17",
            type = FavoriteType.AYAH,
            arabic = "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ",
            transliteration = "Wa man yattaqillaha yaj'al lahu makhraja, wa yarzuqhu min haythu la yahtasib.",
            translationEn = "And whoever fears Allah — He will make for him a way out and will provide for him from where he does not expect.",
            translationBn = "আর যে ব্যক্তি আল্লাহকে ভয় করে, তিনি তার জন্য উত্তরণের পথ তৈরি করে দেন এবং তাকে এমন উৎস থেকে রিজিক দান করেন যা সে কল্পনাও করে না।",
            referenceEn = "Surah At-Talaq 65:2–3",
            referenceBn = "সূরা আত-তালাক ৬৫:২–৩"
        ),
        ReligiousTextItem(
            id = "ayah_18",
            type = FavoriteType.AYAH,
            arabic = "إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ",
            transliteration = "Innal-hasanati yudh-hibnas-sayyi'at.",
            translationEn = "Indeed, good deeds do away with misdeeds.",
            translationBn = "নিশ্চয়ই সৎকর্মসমূহ মন্দকর্মগুলোকে দূর করে দেয়।",
            referenceEn = "Surah Hud 11:114",
            referenceBn = "সূরা হুদ ১১:১১৪"
        ),
        ReligiousTextItem(
            id = "ayah_19",
            type = FavoriteType.AYAH,
            arabic = "وَقُولُوا لِلنَّاسِ حُسْنًا",
            transliteration = "Wa qulu lin-nasi husna.",
            translationEn = "And speak to people good words.",
            translationBn = "আর মানুষের সাথে উত্তম কথা বলো।",
            referenceEn = "Surah Al-Baqarah 2:83",
            referenceBn = "সূরা আল-বাকারা ২:৮৩"
        ),
        ReligiousTextItem(
            id = "ayah_20",
            type = FavoriteType.AYAH,
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "Hasbunallahu wa ni'mal-wakil.",
            translationEn = "Sufficient for us is Allah, and He is the best Disposer of affairs.",
            translationBn = "আমাদের জন্য আল্লাহই যথেষ্ট এবং তিনি কত উত্তম কর্মবিধায়ক।",
            referenceEn = "Surah Ali 'Imran 3:173",
            referenceBn = "সূরা আলে ইমরান ৩:১৭৩"
        ),
        ReligiousTextItem(
            id = "ayah_21",
            type = FavoriteType.AYAH,
            arabic = "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ",
            transliteration = "Ma wadda'aka rabbuka wa ma qala.",
            translationEn = "Your Lord has not taken leave of you, nor has He detested you.",
            translationBn = "আপনার রব আপনাকে পরিত্যাগ করেননি এবং আপনার প্রতি অসন্তুষ্টও হননি।",
            referenceEn = "Surah Ad-Duha 93:3",
            referenceBn = "সূরা আদ-দুহা ৯৩:৩"
        ),
        ReligiousTextItem(
            id = "ayah_22",
            type = FavoriteType.AYAH,
            arabic = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            transliteration = "Iyyaka na'budu wa iyyaka nasta'in.",
            translationEn = "It is You we worship and You we ask for help.",
            translationBn = "আমরা কেবল আপনারই ইবাদত করি এবং কেবল আপনারই সাহায্য প্রার্থনা করি।",
            referenceEn = "Surah Al-Fatihah 1:5",
            referenceBn = "সূরা আল-ফাতিহা ১:৫"
        ),
        ReligiousTextItem(
            id = "ayah_23",
            type = FavoriteType.AYAH,
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً",
            transliteration = "Rabbana la tuzigh qulubana ba'da idh hadaytana wa hab lana mil-ladunka rahmah.",
            translationEn = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy.",
            translationBn = "হে আমাদের রব, আপনি আমাদের হিদায়াত দেওয়ার পর আমাদের অন্তরকে বক্র করবেন না এবং আপনার পক্ষ থেকে আমাদের রহমত দান করুন।",
            referenceEn = "Surah Ali 'Imran 3:8",
            referenceBn = "সূরা আলে ইমরান ৩:৮"
        ),
        ReligiousTextItem(
            id = "ayah_24",
            type = FavoriteType.AYAH,
            arabic = "وَأَحْسِنُوا إِنَّ اللَّهَ يُحِبُّ الْمُحْسِنِينَ",
            transliteration = "Wa ahsinu, innallaha yuhibbul-muhsinin.",
            translationEn = "And do good; indeed, Allah loves the doers of good.",
            translationBn = "আর সৎকর্ম করো; নিশ্চয়ই আল্লাহ সৎকর্মশীলদের ভালোবাসেন।",
            referenceEn = "Surah Al-Baqarah 2:195",
            referenceBn = "সূরা আল-বাকারা ২:১৯৫"
        ),
        ReligiousTextItem(
            id = "ayah_25",
            type = FavoriteType.AYAH,
            arabic = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            transliteration = "Wa lasawfa yu'tika rabbuka fatarda.",
            translationEn = "And your Lord is going to give you, and you will be satisfied.",
            translationBn = "আর অচিরেই আপনার রব আপনাকে এত দেবেন যে আপনি সন্তুষ্ট হয়ে যাবেন।",
            referenceEn = "Surah Ad-Duha 93:5",
            referenceBn = "সূরা আদ-দুহা ৯৩:৫"
        ),
        ReligiousTextItem(
            id = "ayah_26",
            type = FavoriteType.AYAH,
            arabic = "إِنَّ اللَّهَ يُحِبُّ التَّوَّابِينَ وَيُحِبُّ الْمُتَطَهِّرِينَ",
            transliteration = "Innallaha yuhibbut-tawwabina wa yuhibbul-mutatahhirin.",
            translationEn = "Indeed, Allah loves those who are constantly repentant and loves those who purify themselves.",
            translationBn = "নিশ্চয়ই আল্লাহ তাওবাকারীদের ভালোবাসেন এবং পবিত্রতা অর্জনকারীদের ভালোবাসেন।",
            referenceEn = "Surah Al-Baqarah 2:222",
            referenceBn = "সূরা আল-বাকারা ২:২২২"
        ),
        ReligiousTextItem(
            id = "ayah_27",
            type = FavoriteType.AYAH,
            arabic = "فَاصْبِرْ صَبْرًا جَمِيلًا",
            transliteration = "Fasbir sabran jamila.",
            translationEn = "So be patient with gracious patience.",
            translationBn = "সুতরাং তুমি উত্তম ধৈর্য ধারণ করো।",
            referenceEn = "Surah Al-Ma'arij 70:5",
            referenceBn = "সূরা আল-মাআরিজ ৭০:৫"
        ),
        ReligiousTextItem(
            id = "ayah_28",
            type = FavoriteType.AYAH,
            arabic = "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ",
            transliteration = "Wa ma tawfiqi illa billah, 'alayhi tawakkaltu wa ilayhi unib.",
            translationEn = "And my success is not but through Allah. Upon Him I have relied, and to Him I return.",
            translationBn = "আর আমার সাফল্য কেবল আল্লাহরই সাহায্যে। আমি তাঁর ওপরই ভরসা করেছি এবং তাঁর দিকেই ফিরে যাই।",
            referenceEn = "Surah Hud 11:88",
            referenceBn = "সূরা হুদ ১১:৮৮"
        ),
        ReligiousTextItem(
            id = "ayah_29",
            type = FavoriteType.AYAH,
            arabic = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            transliteration = "Rabbij'alni muqimas-salati wa min dhurriyyati, rabbana wa taqabbal du'a.",
            translationEn = "My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication.",
            translationBn = "হে আমার রব, আমাকে সালাত কায়েমকারী বানান এবং আমার বংশধরদের মধ্য থেকেও। হে আমাদের রব, আমার দোয়া কবুল করুন।",
            referenceEn = "Surah Ibrahim 14:40",
            referenceBn = "সূরা ইবরাহিম ১৪:৪০"
        ),
        ReligiousTextItem(
            id = "ayah_30",
            type = FavoriteType.AYAH,
            arabic = "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ",
            transliteration = "Faman ya'mal mithqala dharratin khayran yarah.",
            translationEn = "So whoever does an atom's weight of good will see it.",
            translationBn = "অতএব, কেউ অণু পরিমাণ সৎকাজ করলেও সে তা দেখতে পাবে।",
            referenceEn = "Surah Az-Zalzalah 99:7",
            referenceBn = "সূরা আয-যালযালাহ ৯৯:৭"
        )
    )

    fun forDate(date: LocalDate): ReligiousTextItem {
        val index = Math.floorMod(date.toEpochDay().toInt(), items.size)
        return items[index]
    }
}
