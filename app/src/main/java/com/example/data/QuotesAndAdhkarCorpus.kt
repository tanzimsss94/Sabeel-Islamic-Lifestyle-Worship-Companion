package com.example.data

import com.example.domain.AmalCategory
import com.example.domain.AsrMadhab
import com.example.domain.CityPreset
import com.example.domain.DhikrItem
import com.example.domain.FavoriteType
import com.example.domain.NaflItem
import com.example.domain.PrayerCalculationMethod
import com.example.domain.ReligiousTextItem
import java.time.LocalDate

object QuotesAndAdhkarCorpus {

    val quotes: List<ReligiousTextItem> = listOf(
        ReligiousTextItem(
            id = "quote_01",
            type = FavoriteType.QUOTE,
            arabic = "حَاسِبُوا أَنْفُسَكُمْ قَبْلَ أَنْ تُحَاسَبُوا",
            transliteration = "Hasibu anfusakum qabla an tuhasabu.",
            translationEn = "Hold yourselves accountable before you are held accountable.",
            translationBn = "তোমাদের হিসাব নেওয়া হওয়ার আগেই নিজেরা নিজেদের হিসাব নিয়ে নাও।",
            referenceEn = "Umar ibn al-Khattab (RA) — Sunan at-Tirmidhi, Kitab Sifat al-Qiyamah",
            referenceBn = "উমর ইবনুল খাত্তাব (রা.) — সুনান তিরমিযি"
        ),
        ReligiousTextItem(
            id = "quote_02",
            type = FavoriteType.QUOTE,
            arabic = "إِنَّمَا يَنْتَفِعُ بِالذِّكْرِ قَلْبٌ حَاضِرٌ",
            transliteration = "Innama yantafi'u bidh-dhikri qalbun hadir.",
            translationEn = "Remembrance truly nourishes the heart when the heart is present.",
            translationBn = "জিকির তখনই অন্তরকে সজীব করে, যখন অন্তর উপস্থিত থাকে।",
            referenceEn = "Ibn al-Qayyim — Al-Wabil as-Sayyib",
            referenceBn = "ইবনুল কাইয়্যিম (রহ.) — আল-ওয়াবিলুস সাইয়্যিব"
        ),
        ReligiousTextItem(
            id = "quote_03",
            type = FavoriteType.QUOTE,
            arabic = "الذِّكْرُ لِلْقَلْبِ مِثْلُ الْمَاءِ لِلسَّمَكِ",
            transliteration = "Adh-dhikru lil-qalbi mithlul-ma'i lis-samak.",
            translationEn = "Remembrance of Allah is to the heart what water is to a fish.",
            translationBn = "অন্তরের জন্য আল্লাহর জিকির তেমনই, যেমন মাছের জন্য পানি।",
            referenceEn = "Ibn Taymiyyah — Al-Wabil as-Sayyib",
            referenceBn = "ইবনে তাইমিয়্যাহ (রহ.) — আল-ওয়াবিলুস সাইয়্যিব"
        ),
        ReligiousTextItem(
            id = "quote_04",
            type = FavoriteType.QUOTE,
            arabic = "تَعَاهَدُوا قُلُوبَكُمْ فِي ثَلَاثَةِ مَوَاطِنَ: عِنْدَ سَمَاعِ الْقُرْآنِ، وَفِي مَجَالِسِ الذِّكْرِ، وَفِي أَوْقَاتِ الْخَلْوَةِ",
            transliteration = "Ta'ahadu qulubakum fi thalathati mawatin: 'inda sama'il-Qur'an, wa fi majalisidh-dhikr, wa fi awqatil-khalwah.",
            translationEn = "Seek your heart in three places: when listening to the Quran, in gatherings of remembrance, and in moments of quiet solitude.",
            translationBn = "তিনটি স্থানে নিজের অন্তরকে খুঁজে নাও: কুরআন তিলাওয়াতের সময়, জিকিরের মজলিসে এবং নির্জন একাকীত্বে।",
            referenceEn = "Hasan al-Basri (RH) — Al-Fawa'id",
            referenceBn = "হাসান আল-বসরি (রহ.) — আল-ফাওয়াইদ"
        ),
        ReligiousTextItem(
            id = "quote_05",
            type = FavoriteType.QUOTE,
            arabic = "لَوْ طَهُرَتْ قُلُوبُكُمْ مَا شَبِعْتُمْ مِنْ كَلَامِ رَبِّكُمْ",
            transliteration = "Law tahurat qulubukum ma shabi'tum min kalami rabbikum.",
            translationEn = "If our hearts were truly pure, we would never have enough of the words of our Lord.",
            translationBn = "আমাদের অন্তরগুলো যদি সত্যিই পবিত্র হতো, তবে আমরা কখনো আমাদের রবের কালাম পাঠে তৃপ্ত হতাম না।",
            referenceEn = "Uthman ibn Affan (RA) — Al-Bidayah wan-Nihayah",
            referenceBn = "উসমান ইবনে আফফান (রা.) — আল-বিদায়া ওয়ান-নিহায়া"
        ),
        ReligiousTextItem(
            id = "quote_06",
            type = FavoriteType.QUOTE,
            arabic = "مَا نَدِمْتُ عَلَى شَيْءٍ نَدَمِي عَلَى يَوْمٍ غَرَبَتْ شَمْسُهُ نَقَصَ فِيهِ أَجَلِي وَلَمْ يَزِدْ فِيهِ عَمَلِي",
            transliteration = "Ma nadimtu 'ala shay'in nadami 'ala yawmin gharabat shamsuhu naqasa fihi ajali wa lam yazid fihi 'amali.",
            translationEn = "I have never regretted anything as much as a day whose sun set while my lifespan decreased and my good deeds did not increase.",
            translationBn = "আমি এমন কোনো দিনের চেয়ে বেশি অনুতপ্ত হইনি, যার সূর্য অস্ত গেছে—আমার আয়ু কমেছে অথচ নেক আমল বাড়েনি।",
            referenceEn = "Abdullah ibn Mas'ud (RA) — Qimatuz-Zaman",
            referenceBn = "আব্দুল্লাহ ইবনে মাসউদ (রা.)"
        ),
        ReligiousTextItem(
            id = "quote_07",
            type = FavoriteType.QUOTE,
            arabic = "نَفْسُكَ إِنْ لَمْ تَشْغَلْهَا بِالْحَقِّ شَغَلَتْكَ بِالْبَاطِلِ",
            transliteration = "Nafsuka in lam tashghalha bil-haqqi shaghalatka bil-batil.",
            translationEn = "If you do not occupy your soul with truth, it will occupy you with falsehood.",
            translationBn = "তুমি যদি নিজের নফসকে সত্য ও ভালো কাজে ব্যস্ত না রাখো, তবে সে তোমাকে অনর্থক কাজে ব্যস্ত করে দেবে।",
            referenceEn = "Imam al-Shafi'i (RH) — Al-Jawab al-Kafi",
            referenceBn = "ইমাম শাফেয়ি (রহ.) — আল-জাওয়াবুল কাফি"
        ),
        ReligiousTextItem(
            id = "quote_08",
            type = FavoriteType.QUOTE,
            arabic = "مَا أَكْثَرَ عَبْدٌ مِنَ الِاسْتِغْفَارِ إِلَّا جَعَلَ اللَّهُ لَهُ مِنْ كُلِّ هَمٍّ فَرَجًا",
            transliteration = "Ma akthara 'abdum-minal-istighfari illa ja'alallahu lahu min kulli hammin faraja.",
            translationEn = "Constant seeking of forgiveness opens doors of relief from worry and sorrow.",
            translationBn = "নিয়মিত ইস্তিগফার অন্তরের দুশ্চিন্তা দূর করে এবং প্রশান্তির দরজা খুলে দেয়।",
            referenceEn = "Hasan al-Basri (RH) — Tafsir al-Qurtubi",
            referenceBn = "হাসান আল-বসরি (রহ.) — তাফসির আল-কুরতুবি"
        ),
        ReligiousTextItem(
            id = "quote_09",
            type = FavoriteType.QUOTE,
            arabic = "الْإِخْلَاصُ أَنْ تَسْتَوِيَ أَعْمَالُ الْعَبْدِ فِي الظَّاهِرِ وَالْبَاطِنِ",
            transliteration = "Al-ikhlasu an tastawiya a'malul-'abdi fiz-zahiri wal-batin.",
            translationEn = "Sincerity is when a person's outward deeds and inward intentions are in harmony.",
            translationBn = "ইখলাস হলো মানুষের প্রকাশ্য ও গোপন আমলের মধ্যে পূর্ণ সামঞ্জস্য থাকা।",
            referenceEn = "Fudayl ibn Iyad (RH) — Hilyat al-Awliya",
            referenceBn = "ফুযাইল ইবনে ইয়ায (রহ.) — হিলয়াতুল আওলিয়া"
        ),
        ReligiousTextItem(
            id = "quote_10",
            type = FavoriteType.QUOTE,
            arabic = "مَنْ أَصْلَحَ سَرِيرَتَهُ أَصْلَحَ اللَّهُ عَلَانِيَتَهُ",
            transliteration = "Man aslaha sariratahu aslahallahu 'alaniyatah.",
            translationEn = "Whoever rectifies his inner state, Allah will rectify his outward affairs.",
            translationBn = "যে ব্যক্তি নিজের গোপন অবস্থা সুন্দর করে, আল্লাহ তার প্রকাশ্য জীবনকেও সুন্দর করে দেন।",
            referenceEn = "Umar ibn al-Khattab (RA) — Musannaf Ibn Abi Shaybah",
            referenceBn = "উমর ইবনুল খাত্তাব (রা.) — মুসান্নাফ ইবনে আবি শাইবাহ"
        ),
        ReligiousTextItem(
            id = "quote_11",
            type = FavoriteType.QUOTE,
            arabic = "إِنَّ لِلْحَسَنَةِ ضِيَاءً فِي الْوَجْهِ وَنُورًا فِي الْقَلْبِ",
            transliteration = "Inna lil-hasanati diya'an fil-wajhi wa nuran fil-qalb.",
            translationEn = "Truly, a good deed brings radiance to the face and light to the heart.",
            translationBn = "নিশ্চয়ই নেক আমল চেহারায় উজ্জ্বলতা এবং অন্তরে নূর সৃষ্টি করে।",
            referenceEn = "Abdullah ibn Abbas (RA) — Al-Jawab al-Kafi",
            referenceBn = "আব্দুল্লাহ ইবনে আব্বাস (রা.)"
        ),
        ReligiousTextItem(
            id = "quote_12",
            type = FavoriteType.QUOTE,
            arabic = "الصَّبْرُ نِصْفُ الْإِيمَانِ وَالشُّكْرُ نِصْفُهُ الْآخَرُ",
            transliteration = "As-sabru nisful-iman wash-shukru nisfuhul-akhar.",
            translationEn = "Patience is one half of faith, and gratitude is the other half.",
            translationBn = "ধৈর্য ঈমানের এক অর্ধেক, আর কৃতজ্ঞতা এর অপর অর্ধেক।",
            referenceEn = "Abdullah ibn Mas'ud (RA) — Shu'ab al-Iman",
            referenceBn = "আব্দুল্লাহ ইবনে মাসউদ (রা.) — শুআবুল ঈমান"
        ),
        ReligiousTextItem(
            id = "quote_13",
            type = FavoriteType.QUOTE,
            arabic = "اعْمَلْ لِدُنْيَاكَ كَأَنَّكَ تَعِيشُ أَبَدًا، وَاعْمَلْ لِآخِرَتِكَ كَأَنَّكَ تَمُوتُ غَدًا",
            transliteration = "I'mal lidunyaka ka-annaka ta'ishu abada, wa'mal li-akhiratika ka-annaka tamutu ghada.",
            translationEn = "Strive with steady purpose in this world, and prepare for the Hereafter with sincerity today.",
            translationBn = "দুনিয়ার কাজে অবিচল থাকো এবং আখিরাতের প্রস্তুতি আজ থেকেই আন্তরিকভাবে গ্রহণ করো।",
            referenceEn = "Abdullah ibn Amr (RA) — Shu'ab al-Iman",
            referenceBn = "আব্দুল্লাহ ইবনে আমর (রা.)"
        ),
        ReligiousTextItem(
            id = "quote_14",
            type = FavoriteType.QUOTE,
            arabic = "رَأْسُ الْحِكْمَةِ مَخَافَةُ اللَّهِ",
            transliteration = "Ra'sul-hikmati makhafatullah.",
            translationEn = "The pinnacle of wisdom is reverent mindfulness of Allah.",
            translationBn = "প্রজ্ঞার মূল ভিত্তি হলো আল্লাহর প্রতি সচেতন ভয় ও ভালোবাসা।",
            referenceEn = "Abdullah ibn Mas'ud (RA) — Az-Zuhd",
            referenceBn = "আব্দুল্লাহ ইবনে মাসউদ (রা.)"
        ),
        ReligiousTextItem(
            id = "quote_15",
            type = FavoriteType.QUOTE,
            arabic = "الدُّنْيَا سَاعَةٌ فَاجْعَلْهَا طَاعَةً",
            transliteration = "Ad-dunya sa'atun faj'alha ta'ah.",
            translationEn = "This worldly life is but a brief moment — make it a moment of devotion.",
            translationBn = "দুনিয়ার জীবন এক ক্ষণস্থায়ী মুহূর্ত মাত্র—একে আল্লাহর আনুগত্যে সাজিয়ে তোলো।",
            referenceEn = "Imam al-Shafi'i (RH) — Siyar A'lam an-Nubala",
            referenceBn = "ইমাম শাফেয়ি (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_16",
            type = FavoriteType.QUOTE,
            arabic = "مَا عَالَجْتُ شَيْئًا أَشَدَّ عَلَيَّ مِنْ نِيَّتِي، لِأَنَّهَا تَتَقَلَّبُ عَلَيَّ",
            transliteration = "Ma 'alajtu shay'an ashadda 'alayya min niyyati, li-annaha tataqallabu 'alayya.",
            translationEn = "Nothing has been harder for me to tend to than my own intention, because it keeps shifting.",
            translationBn = "নিজের নিয়তকে ঠিক রাখার চেয়ে কঠিন কোনো সাধনা আমার কাছে ছিল না, কারণ তা বারবার বদলে যায়।",
            referenceEn = "Sufyan al-Thawri (RH) — Jami' al-Ulum wal-Hikam",
            referenceBn = "সুফিয়ান আস-সাওরি (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_17",
            type = FavoriteType.QUOTE,
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ قَلْبًا سَلِيمًا وَلِسَانًا صَادِقًا",
            transliteration = "Allahumma inni as'aluka qalban saliman wa lisanan sadiqa.",
            translationEn = "A sound heart and a truthful tongue are among the greatest gifts a servant can seek.",
            translationBn = "সুস্থ নির্মল অন্তর ও সত্যবাদী জিহ্বা আল্লাহর অন্যতম শ্রেষ্ঠ অনুগ্রহ।",
            referenceEn = "Shaddad ibn Aws (RA) — Sunan an-Nasa'i 1304",
            referenceBn = "শাদ্দাদ ইবনে আওস (রা.) — সুনান নাসাঈ ১৩০৪"
        ),
        ReligiousTextItem(
            id = "quote_18",
            type = FavoriteType.QUOTE,
            arabic = "إِذَا أَحَبَّ اللَّهُ عَبْدًا أَلْهَمَهُ ذِكْرَهُ",
            transliteration = "Idha ahabballahu 'abdan alhamahu dhikrah.",
            translationEn = "When Allah loves a servant, He inspires him to remember Him.",
            translationBn = "আল্লাহ যখন কোনো বান্দাকে ভালোবাসেন, তখন তাকে নিজের স্মরণের তাওফিক দান করেন।",
            referenceEn = "Imam al-Ghazali (RH) — Ihya Ulum ad-Din",
            referenceBn = "ইমাম গাজ্জালি (রহ.) — ইহইয়া উলুমিদ্দীন"
        ),
        ReligiousTextItem(
            id = "quote_19",
            type = FavoriteType.QUOTE,
            arabic = "مَنْ حَفِظَ صَلَاتَهُ حَفِظَ دِينَهُ",
            transliteration = "Man hafiza salatahu hafiza dinah.",
            translationEn = "Whoever safeguards his prayers safeguards his entire faith.",
            translationBn = "যে ব্যক্তি তার সালাতের হেফাজত করে, সে তার সম্পূর্ণ দ্বীনের হেফাজত করে।",
            referenceEn = "Umar ibn al-Khattab (RA) — Muwatta Imam Malik",
            referenceBn = "উমর ইবনুল খাত্তাব (রা.) — মুয়াত্তা ইমাম মালিক"
        ),
        ReligiousTextItem(
            id = "quote_20",
            type = FavoriteType.QUOTE,
            arabic = "لَيْسَ الْعِلْمُ بِكَثْرَةِ الرِّوَايَةِ، إِنَّمَا الْعِلْمُ نُورٌ يَقْذِفُهُ اللَّهُ فِي الْقَلْبِ",
            transliteration = "Laysal-'ilmu bikathratir-riwayah, innamal-'ilmu nurun yaqdhifuhullahu fil-qalb.",
            translationEn = "True knowledge is not mere abundance of narration; it is a light Allah places in the heart.",
            translationBn = "প্রকৃত জ্ঞান কেবল বেশি তথ্য জানা নয়; তা হলো এক নূর যা আল্লাহ অন্তরে প্রজ্বলিত করেন।",
            referenceEn = "Imam Malik (RH) — Hilyat al-Awliya",
            referenceBn = "ইমাম মালিক (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_21",
            type = FavoriteType.QUOTE,
            arabic = "إِنَّ اللَّهَ يَعْلَمُ الْقَلْبَ النَّقِيَّ، وَيَسْمَعُ الصَّوْتَ الْخَفِيَّ",
            transliteration = "Innallaha ya'lamul-qalban-naqiyya wa yasma'us-sawtal-khafiyy.",
            translationEn = "Allah knows the sincere heart and hears the quietest whispered prayer.",
            translationBn = "আল্লাহ নির্মল অন্তরের খবর জানেন এবং নিঃশব্দ ফরিয়াদও শোনেন।",
            referenceEn = "Umar ibn Abd al-Aziz (RH)",
            referenceBn = "উমর ইবনে আব্দুল আজিজ (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_22",
            type = FavoriteType.QUOTE,
            arabic = "تَزَوَّدُوا فَإِنَّ خَيْرَ الزَّادِ التَّقْوَى",
            transliteration = "Tazawwadu fa-inna khayraz-zadit-taqwa.",
            translationEn = "Gather provisions for your journey, and know that the finest provision is mindful consciousness of Allah.",
            translationBn = "পাথেয় সংগ্রহ করো; আর নিশ্চয়ই সর্বোত্তম পাথেয় হলো তাকওয়া।",
            referenceEn = "Quranic Maxim — Surah Al-Baqarah 2:197",
            referenceBn = "কুরআনিক নির্দেশনা — সূরা আল-বাকারা ২:১৯৭"
        ),
        ReligiousTextItem(
            id = "quote_23",
            type = FavoriteType.QUOTE,
            arabic = "رِضَا النَّاسِ غَايَةٌ لَا تُدْرَكُ، وَرِضَا اللَّهِ غَايَةٌ لَا تُتْرَكُ",
            transliteration = "Ridan-nasi ghayatun la tudrak, wa ridallahi ghayatun la tutrak.",
            translationEn = "Pleasing all people is an unattainable goal; pleasing Allah is a goal never to be abandoned.",
            translationBn = "সকল মানুষের সন্তুষ্টি অর্জন অসম্ভব, কিন্তু আল্লাহর সন্তুষ্টি এমন লক্ষ্য যা কখনো ছাড়া যায় না।",
            referenceEn = "Imam al-Shafi'i (RH)",
            referenceBn = "ইমাম শাফেয়ি (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_24",
            type = FavoriteType.QUOTE,
            arabic = "لَا تَسْتَوْحِشُوا طَرِيقَ الْحَقِّ لِقِلَّةِ سَالِكِيهِ",
            transliteration = "La tastawhishu tariqal-haqqi liqillati salikih.",
            translationEn = "Do not feel lonely on the path of truth because few walk it.",
            translationBn = "সত্যের পথে পথিকের সংখ্যা কম দেখে কখনো একাকী বা বিচলিত হয়ো না।",
            referenceEn = "Ali ibn Abi Talib (RA) — Al-I'tisam",
            referenceBn = "আলি ইবনে আবি তালিব (রা.)"
        ),
        ReligiousTextItem(
            id = "quote_25",
            type = FavoriteType.QUOTE,
            arabic = "مَنْ تَوَاضَعَ لِلَّهِ رَفَعَهُ اللَّهُ",
            transliteration = "Man tawada'a lillahi rafa'ahullah.",
            translationEn = "Whoever humbles himself for the sake of Allah, Allah elevates him.",
            translationBn = "যে ব্যক্তি আল্লাহর জন্য বিনয়ী হয়, আল্লাহ তাকে মর্যাদায় উন্নীত করেন।",
            referenceEn = "Sahih Muslim 2588 — Prophetic Maxim",
            referenceBn = "সহিহ মুসলিম ২৫৮৮"
        ),
        ReligiousTextItem(
            id = "quote_26",
            type = FavoriteType.QUOTE,
            arabic = "أَفْضَلُ الْجِهَادِ جِهَادُ النَّفْسِ وَالْهَوَى",
            transliteration = "Afdalul-jihadi jihadun-nafsi wal-hawa.",
            translationEn = "The noblest struggle is striving patiently against one's own lower desires.",
            translationBn = "শ্রেষ্ঠ সাধনা হলো নিজের নফস ও প্রবৃত্তির ওপর সংযম অর্জন করা।",
            referenceEn = "Ibn al-Qayyim — Zad al-Ma'ad",
            referenceBn = "ইবনুল কাইয়্যিম (রহ.) — যাদুল মাআদ"
        ),
        ReligiousTextItem(
            id = "quote_27",
            type = FavoriteType.QUOTE,
            arabic = "كُونُوا لِلْعَمَلِ أَشَدَّ اهْتِمَامًا مِنْكُمْ بِقَبُولِهِ",
            transliteration = "Kunu lil-'amali ashaddahtimaman minkum biqabulih.",
            translationEn = "Care deeply about the acceptance and sincerity of your deeds, not merely their outward form.",
            translationBn = "আমল করার চেয়েও বেশি গুরুত্ব দাও আমলের আন্তরিকতা ও কবুল হওয়ার প্রতি।",
            referenceEn = "Ali ibn Abi Talib (RA) — Tafsir Ibn Kathir",
            referenceBn = "আলি ইবনে আবি তালিব (রা.) — তাফসির ইবনে কাসির"
        ),
        ReligiousTextItem(
            id = "quote_28",
            type = FavoriteType.QUOTE,
            arabic = "الشُّكْرُ قَيْدُ النِّعَمِ الْمَوْجُودَةِ وَصَيْدُ النِّعَمِ الْمَفْقُودَةِ",
            transliteration = "Ash-shukru qaydun-ni'amil-mawjudati wa saydun-ni'amil-mafqudah.",
            translationEn = "Gratitude secures the blessings you hold and invites blessings yet to arrive.",
            translationBn = "শুকরিয়া বর্তমান নিয়ামতকে সুরক্ষিত রাখে এবং আগামী কল্যাণকে আহ্বান করে।",
            referenceEn = "Umar ibn Abd al-Aziz (RH) — Uddat as-Sabirin",
            referenceBn = "উমর ইবনে আব্দুল আজিজ (রহ.)"
        ),
        ReligiousTextItem(
            id = "quote_29",
            type = FavoriteType.QUOTE,
            arabic = "إِنَّ اللَّهَ يَقْبَلُ الْقَلِيلَ الدَّائِمَ وَلَا يَمَلُّ حَتَّى تَمَلُّوا",
            transliteration = "Innallaha yaqbalul-qalilad-da'ima wa la yamallu hatta tamallu.",
            translationEn = "Take on what you can sustain with peace; consistency with gentleness outlasts sudden bursts.",
            translationBn = "যতটুকু শান্তভাবে নিয়মিত চালিয়ে যাওয়া যায় ততটুকুই গ্রহণ করো—অল্প হলেও ধারাবাহিকতাই টেকসই।",
            referenceEn = "Derived from Sahih al-Bukhari 5861",
            referenceBn = "সহিহ বুখারি ৫৮৬১-এর শিক্ষা"
        ),
        ReligiousTextItem(
            id = "quote_30",
            type = FavoriteType.QUOTE,
            arabic = "يَا ابْنَ آدَمَ، إِنَّمَا أَنْتَ أَيَّامٌ، كُلَّمَا ذَهَبَ يَوْمٌ ذَهَبَ بَعْضُكَ",
            transliteration = "Yabna Adama, innama anta ayyamun, kullama dhahaba yawmun dhahaba ba'duk.",
            translationEn = "O child of Adam, you are only a collection of days; whenever a day passes, a part of you has passed.",
            translationBn = "হে আদম সন্তান, তুমি তো কেবল কিছু দিনের সমষ্টি; প্রতিটি দিন চলে যাওয়ার সাথে তোমার একটি অংশ চলে যায়।",
            referenceEn = "Hasan al-Basri (RH) — Hilyat al-Awliya",
            referenceBn = "হাসান আল-বসরি (রহ.) — হিলয়াতুল আওলিয়া"
        )
    )

    fun quoteForDate(date: LocalDate): ReligiousTextItem {
        val index = Math.floorMod((date.toEpochDay() + 13).toInt(), quotes.size)
        return quotes[index]
    }

    val morningAdhkar: List<DhikrItem> = listOf(
        DhikrItem(
            id = "morning_ayat_kursi",
            category = AmalCategory.MORNING,
            titleEn = "Ayat al-Kursi",
            titleBn = "আয়াতুল কুরসি",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum, la ta'khudhuhu sinatun wa la nawm...",
            meaningEn = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Whoever recites it in the morning is protected until evening.",
            meaningBn = "আল্লাহ—তিনি ব্যতীত কোনো সত্য উপাস্য নেই, তিনি চিরঞ্জীব, সর্বসত্তার ধারক। সকালে পাঠ করলে সন্ধ্যা পর্যন্ত আল্লাহর হেফাজতে থাকবে।",
            referenceEn = "Surah Al-Baqarah 2:255; Al-Hakim 1/562",
            referenceBn = "সূরা আল-বাকারা ২:২৫৫; মুসতাদরাক হাকিম ১/৫৬২",
            targetCount = 1
        ),
        DhikrItem(
            id = "morning_three_quls",
            category = AmalCategory.MORNING,
            titleEn = "Surah Al-Ikhlas, Al-Falaq & An-Nas",
            titleBn = "সূরা ইখলাস, ফালাক ও নাস",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            transliteration = "Qul Huwallahu Ahad; Qul a'udhu birabbil-falaq; Qul a'udhu birabbin-nas.",
            meaningEn = "Reciting these three surahs three times in the morning suffices for protection against every harm.",
            meaningBn = "সকালে এই তিনটি সূরা ৩ বার করে পাঠ করলে সব অনিষ্ট থেকে সুরক্ষার জন্য যথেষ্ট হয়।",
            referenceEn = "Sunan Abi Dawud 5082; Jami' at-Tirmidhi 3575",
            referenceBn = "সুনান আবু দাউদ ৫০৮২; জামে তিরমিযি ৩৫৭৫",
            targetCount = 3
        ),
        DhikrItem(
            id = "morning_sayyid_istighfar",
            category = AmalCategory.MORNING,
            titleEn = "Sayyid al-Istighfar",
            titleBn = "সাইয়্যিদুল ইস্তিগফার",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastata'tu, a'udhu bika min sharri ma sana'tu, abu'u laka bini'matika 'alayya, wa abu'u bidhanbi faghfir li fa-innahu la yaghfirudh-dhunuba illa Anta.",
            meaningEn = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant... Forgive me, for none forgives sins except You.",
            meaningBn = "হে আল্লাহ, আপনি আমার রব, আপনি ব্যতীত কোনো সত্য উপাস্য নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা... আমাকে ক্ষমা করুন, কারণ আপনি ছাড়া গুনাহ ক্ষমা করার কেউ নেই।",
            referenceEn = "Sahih al-Bukhari 6306",
            referenceBn = "সহিহ বুখারি ৬৩০৬",
            targetCount = 1
        ),
        DhikrItem(
            id = "morning_bismillah_protection",
            category = AmalCategory.MORNING,
            titleEn = "Protection by Allah's Name",
            titleBn = "সুরক্ষার দোয়া (বিসমিল্লাহিল্লাযী)",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            meaningEn = "In the name of Allah, with whose name nothing in earth or heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            meaningBn = "আল্লাহর নামে, যাঁর নামের সাথে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না; আর তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
            referenceEn = "Sunan Abi Dawud 5088; Jami' at-Tirmidhi 3388",
            referenceBn = "সুনান আবু দাউদ ৫০৮৮; জামে তিরমিযি ৩৩৮৮",
            targetCount = 3
        ),
        DhikrItem(
            id = "morning_raditu",
            category = AmalCategory.MORNING,
            titleEn = "Contentment with Allah",
            titleBn = "আল্লাহর প্রতি সন্তুষ্টির দোয়া",
            arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا",
            transliteration = "Raditu billahi Rabban, wa bil-Islami dinan, wa bi-Muhammadin (SAW) nabiyya.",
            meaningEn = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (SAW) as my Prophet.",
            meaningBn = "আমি আল্লাহকে রব হিসেবে, ইসলামকে দ্বীন হিসেবে এবং মুহাম্মদ (সা.)-কে নবী হিসেবে পেয়ে সন্তুষ্ট।",
            referenceEn = "Sunan Abi Dawud 5072; Musnad Ahmad 18967",
            referenceBn = "সুনান আবু দাউদ ৫০৭২",
            targetCount = 3
        ),
        DhikrItem(
            id = "morning_subhanallah",
            category = AmalCategory.MORNING,
            titleEn = "SubhanAllahi wa bihamdihi",
            titleBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi.",
            meaningEn = "Glory be to Allah and praise be to Him. Whoever says it 100 times in morning and evening will have his sins forgiven even if like the foam of the sea.",
            meaningBn = "আল্লাহর পবিত্রতা ও প্রশংসা ঘোষণা করছি। সকালে ১০০ বার পাঠ করলে সমুদ্রের ফেনার সমান গুনাহও মাফ হয়ে যায়।",
            referenceEn = "Sahih Muslim 2692",
            referenceBn = "সহিহ মুসলিম ২৬৯২",
            targetCount = 100
        )
    )

    val eveningAdhkar: List<DhikrItem> = listOf(
        DhikrItem(
            id = "evening_ayat_kursi",
            category = AmalCategory.EVENING,
            titleEn = "Ayat al-Kursi",
            titleBn = "আয়াতুল কুরসি",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum...",
            meaningEn = "Whoever recites Ayat al-Kursi in the evening is protected by Allah until morning.",
            meaningBn = "সন্ধ্যায় আয়াতুল কুরসি পাঠ করলে সকাল পর্যন্ত আল্লাহর সুরক্ষায় থাকবে।",
            referenceEn = "Surah Al-Baqarah 2:255; Al-Hakim 1/562",
            referenceBn = "সূরা আল-বাকারা ২:২৫৫",
            targetCount = 1
        ),
        DhikrItem(
            id = "evening_three_quls",
            category = AmalCategory.EVENING,
            titleEn = "Surah Al-Ikhlas, Al-Falaq & An-Nas",
            titleBn = "সূরা ইখলাস, ফালাক ও নাস",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            transliteration = "Qul Huwallahu Ahad; Qul a'udhu birabbil-falaq; Qul a'udhu birabbin-nas.",
            meaningEn = "Reciting these three surahs three times in the evening suffices against every harm.",
            meaningBn = "সন্ধ্যায় ৩ বার করে পাঠ করলে রাতের সমস্ত অনিষ্ট থেকে সুরক্ষার জন্য যথেষ্ট হয়।",
            referenceEn = "Sunan Abi Dawud 5082; Jami' at-Tirmidhi 3575",
            referenceBn = "সুনান আবু দাউদ ৫০৮২; জামে তিরমিযি ৩৫৭৫",
            targetCount = 3
        ),
        DhikrItem(
            id = "evening_amsayna",
            category = AmalCategory.EVENING,
            titleEn = "Amsayna wa Amsal-Mulku Lillah",
            titleBn = "সন্ধ্যার শুকরিয়া ও দোয়া",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Amsayna wa amsal-mulku lillah, wal-hamdulillahi, la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa Huwa 'ala kulli shay'in Qadir.",
            meaningEn = "We have reached the evening and unto Allah belongs all sovereignty, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
            meaningBn = "আমরা সন্ধ্যায় উপনীত হয়েছি এবং সমস্ত রাজত্ব আল্লাহরই, সমস্ত প্রশংসা আল্লাহর জন্য। এক আল্লাহ ব্যতীত কোনো উপাস্য নেই।",
            referenceEn = "Sahih Muslim 2723",
            referenceBn = "সহিহ মুসলিম ২৭২৩",
            targetCount = 1
        ),
        DhikrItem(
            id = "evening_sayyid_istighfar",
            category = AmalCategory.EVENING,
            titleEn = "Sayyid al-Istighfar",
            titleBn = "সাইয়্যিদুল ইস্তিগফার",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta...",
            meaningEn = "The master supplication for seeking forgiveness in the evening.",
            meaningBn = "সন্ধ্যাবেলায় ক্ষমা প্রার্থনার সর্বশ্রেষ্ঠ দোয়া।",
            referenceEn = "Sahih al-Bukhari 6306",
            referenceBn = "সহিহ বুখারি ৬৩০৬",
            targetCount = 1
        ),
        DhikrItem(
            id = "evening_bismillah_protection",
            category = AmalCategory.EVENING,
            titleEn = "Protection by Allah's Name",
            titleBn = "রাতের সুরক্ষার দোয়া",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            meaningEn = "In the name of Allah, with whose name nothing can cause harm in earth or heaven.",
            meaningBn = "আল্লাহর নামে, যাঁর নামের সাথে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না।",
            referenceEn = "Sunan Abi Dawud 5088; Jami' at-Tirmidhi 3388",
            referenceBn = "সুনান আবু দাউদ ৫০৮৮; জামে তিরমিযি ৩৩৮৮",
            targetCount = 3
        ),
        DhikrItem(
            id = "evening_subhanallah",
            category = AmalCategory.EVENING,
            titleEn = "SubhanAllahi wa bihamdihi",
            titleBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi.",
            meaningEn = "Glory be to Allah and praise be to Him.",
            meaningBn = "আল্লাহর পবিত্রতা ও প্রশংসা ঘোষণা করছি।",
            referenceEn = "Sahih Muslim 2692",
            referenceBn = "সহিহ মুসলিম ২৬৯২",
            targetCount = 100
        )
    )

    val afterPrayerAdhkar: List<DhikrItem> = listOf(
        DhikrItem(
            id = "after_istighfar",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "Astaghfirullah",
            titleBn = "আস্তাগফিরুল্লাহ",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah.",
            meaningEn = "I seek the forgiveness of Allah (3 times immediately after salam).",
            meaningBn = "আমি আল্লাহর কাছে ক্ষমা প্রার্থনা করছি (সালাম ফেরানোর পর ৩ বার)।",
            referenceEn = "Sahih Muslim 591",
            referenceBn = "সহিহ মুসলিম ৫৯১",
            targetCount = 3
        ),
        DhikrItem(
            id = "after_antas_salam",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "Allahumma Antas-Salam",
            titleBn = "আল্লাহুম্মা আনতাস-সালাম",
            arabic = "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Allahumma Antas-Salamu wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram.",
            meaningEn = "O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
            meaningBn = "হে আল্লাহ, আপনিই শান্তিদাতা এবং আপনার থেকেই শান্তি আসে। আপনি বরকতময়, হে মহিমা ও সম্মানের অধিকারী।",
            referenceEn = "Sahih Muslim 591",
            referenceBn = "সহিহ মুসলিম ৫৯১",
            targetCount = 1
        ),
        DhikrItem(
            id = "after_ayat_kursi",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "Ayat al-Kursi",
            titleBn = "আয়াতুল কুরসি",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum...",
            meaningEn = "Whoever recites Ayat al-Kursi after every obligatory prayer, nothing prevents him from entering Paradise except death.",
            meaningBn = "প্রত্যেক ফরজ নামাজের পর আয়াতুল কুরসি পাঠকারীর জান্নাতে প্রবেশে মৃত্যু ছাড়া আর কোনো বাধা থাকে না।",
            referenceEn = "Sunan an-Nasa'i al-Kubra 9928",
            referenceBn = "সুনান নাসাঈ কুবরা ৯৯২৮",
            targetCount = 1
        ),
        DhikrItem(
            id = "after_subhanallah",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "SubhanAllah",
            titleBn = "সুবহানাল্লাহ",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah.",
            meaningEn = "Glory be to Allah (33 times after each fard prayer).",
            meaningBn = "আল্লাহ অতি পবিত্র (প্রত্যেক ফরজ নামাজের পর ৩৩ বার)।",
            referenceEn = "Sahih Muslim 597",
            referenceBn = "সহিহ মুসলিম ৫৯৭",
            targetCount = 33
        ),
        DhikrItem(
            id = "after_alhamdulillah",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "Alhamdulillah",
            titleBn = "আলহামদুলিল্লাহ",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah.",
            meaningEn = "All praise is due to Allah (33 times after each fard prayer).",
            meaningBn = "সমস্ত প্রশংসা আল্লাহর জন্য (প্রত্যেক ফরজ নামাজের পর ৩৩ বার)।",
            referenceEn = "Sahih Muslim 597",
            referenceBn = "সহিহ মুসলিম ৫৯৭",
            targetCount = 33
        ),
        DhikrItem(
            id = "after_allahuakbar",
            category = AmalCategory.AFTER_PRAYER,
            titleEn = "Allahu Akbar",
            titleBn = "আল্লাহু আকবার",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar.",
            meaningEn = "Allah is the Greatest (33 times, completing 99, followed by La ilaha illallah wahdahu...).",
            meaningBn = "আল্লাহ সর্বশ্রেষ্ঠ (৩৩ বার, এরপর লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু... পড়ে ১০০ পূর্ণ করা)।",
            referenceEn = "Sahih Muslim 597",
            referenceBn = "সহিহ মুসলিম ৫৯৭",
            targetCount = 33
        )
    )

    val allDhikr: List<DhikrItem> = morningAdhkar + eveningAdhkar + afterPrayerAdhkar

    val naflActs: List<NaflItem> = listOf(
        NaflItem(
            id = "nafl_tahajjud",
            titleEn = "Tahajjud (Night Prayer)",
            titleBn = "তাহাজ্জুদ নামাজ",
            subtitleEn = "Prayed in the quiet last third of the night",
            subtitleBn = "রাতের শেষ তৃতীয়াংশের শান্ত মুহূর্তে নফল সালাত",
            referenceEn = "Sahih Muslim 1163",
            referenceBn = "সহিহ মুসলিম ১১৬৩"
        ),
        NaflItem(
            id = "nafl_duha",
            titleEn = "Ishraq / Duha Prayer",
            titleBn = "ইশরাক / চাশত (দুহা) নামাজ",
            subtitleEn = "2 to 8 rak'ahs after sunrise as gratitude for every joint",
            subtitleBn = "সূর্যোদয়ের পর ২ থেকে ৮ রাকাত নফল নামাজ",
            referenceEn = "Sahih Muslim 720",
            referenceBn = "সহিহ মুসলিম ৭২০"
        ),
        NaflItem(
            id = "nafl_awwabin",
            titleEn = "Awwabin Prayer",
            titleBn = "আওয়াবিন নামাজ",
            subtitleEn = "Voluntary prayer between Maghrib and Isha",
            subtitleBn = "মাগরিব ও এশার মধ্যবর্তী নফল সালাত",
            referenceEn = "Jami' at-Tirmidhi 435",
            referenceBn = "জামে তিরমিযি ৪৩৫"
        ),
        NaflItem(
            id = "nafl_sadaqah",
            titleEn = "Daily Sadaqah (Charity)",
            titleBn = "দৈনিক সদকা",
            subtitleEn = "Even a small charity or kindness given sincerely",
            subtitleBn = "সামান্য হলেও আন্তরিক দান বা কল্যাণমূলক সহযোগিতা",
            referenceEn = "Sahih al-Bukhari 1417",
            referenceBn = "সহিহ বুখারি ১৪১৭"
        ),
        NaflItem(
            id = "nafl_istighfar",
            titleEn = "100x Daily Istighfar",
            titleBn = "দৈনিক ১০০ বার ইস্তিগফার",
            subtitleEn = "Quietly seeking forgiveness throughout the day",
            subtitleBn = "সারা দিনে শান্ত মনে ১০০ বার ক্ষমা প্রার্থনা",
            referenceEn = "Sahih Muslim 2702",
            referenceBn = "সহিহ মুসলিম ২৭০২"
        ),
        NaflItem(
            id = "nafl_durood",
            titleEn = "Durood / Salawat on Prophet (SAW)",
            titleBn = "নবী (সা.)-এর ওপর দরুদ পাঠ",
            subtitleEn = "Sending peace and blessings upon the Messenger of Allah",
            subtitleBn = "রাসূলুল্লাহ (সা.)-এর ওপর দরুদ ও সালাম পাঠ করা",
            referenceEn = "Sahih Muslim 384",
            referenceBn = "সহিহ মুসলিম ৩৮৪"
        ),
        NaflItem(
            id = "nafl_custom",
            titleEn = "Custom Voluntary Act",
            titleBn = "নিজের নির্ধারিত নফল আমল",
            subtitleEn = "Tap edit to personalize (e.g. Surah Al-Mulk before sleep)",
            subtitleBn = "পছন্দমতো সম্পাদনা করুন (যেমন: ঘুমানোর আগে সূরা মূলক)",
            referenceEn = "Consistent small deeds — Sahih al-Bukhari 6464",
            referenceBn = "নিয়মিত ছোট আমল — সহিহ বুখারি ৬৪৬৪",
            isCustom = true
        )
    )

    val goodDeedSuggestionsEn: List<String> = listOf(
        "Called or helped parents",
        "Gave quiet charity",
        "Spoke gently & avoided anger",
        "Made du'a for someone",
        "Removed harm or helped someone"
    )

    val goodDeedSuggestionsBn: List<String> = listOf(
        "মা-বাবার খোঁজ নিয়েছি",
        "গোপনে সদকা করেছি",
        "রাগ সংবরণ ও নরম কথা বলেছি",
        "অন্যের জন্য দোয়া করেছি",
        "কাউকে নিঃস্বার্থ সহযোগিতা করেছি"
    )

    val presetCities: List<CityPreset> = listOf(
        CityPreset("dhaka", "Dhaka", "ঢাকা", "Bangladesh", "বাংলাদেশ", 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("chattogram", "Chattogram", "চট্টগ্রাম", "Bangladesh", "বাংলাদেশ", 22.3569, 91.7832, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("sylhet", "Sylhet", "সিলেট", "Bangladesh", "বাংলাদেশ", 24.8949, 91.8687, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("rajshahi", "Rajshahi", "রাজশাহী", "Bangladesh", "বাংলাদেশ", 24.3745, 88.6042, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("khulna", "Khulna", "খুলনা", "Bangladesh", "বাংলাদেশ", 22.8456, 89.5403, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("barishal", "Barishal", "বরিশাল", "Bangladesh", "বাংলাদেশ", 22.7010, 90.3535, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("rangpur", "Rangpur", "রংপুর", "Bangladesh", "বাংলাদেশ", 25.7439, 89.2752, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("mymensingh", "Mymensingh", "ময়মনসিংহ", "Bangladesh", "বাংলাদেশ", 24.7471, 90.4203, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("kolkata", "Kolkata", "কলকাতা", "India", "ভারত", 22.5726, 88.3639, 330, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI),
        CityPreset("makkah", "Makkah", "মক্কা", "Saudi Arabia", "সৌদি আরব", 21.4225, 39.8262, 180, PrayerCalculationMethod.UMM_AL_QURA, AsrMadhab.SHAFII),
        CityPreset("madinah", "Madinah", "মদিনা", "Saudi Arabia", "সৌদি আরব", 24.4672, 39.6111, 180, PrayerCalculationMethod.UMM_AL_QURA, AsrMadhab.SHAFII),
        CityPreset("riyadh", "Riyadh", "রিয়াদ", "Saudi Arabia", "সৌদি আরব", 24.7136, 46.6753, 180, PrayerCalculationMethod.UMM_AL_QURA, AsrMadhab.SHAFII),
        CityPreset("dubai", "Dubai", "দুবাই", "UAE", "সংযুক্ত আরব আমিরাত", 25.2048, 55.2708, 240, PrayerCalculationMethod.MWL, AsrMadhab.SHAFII),
        CityPreset("kuala_lumpur", "Kuala Lumpur", "কুয়ালালামপুর", "Malaysia", "মালয়েশিয়া", 3.1390, 101.6869, 480, PrayerCalculationMethod.MWL, AsrMadhab.SHAFII),
        CityPreset("jakarta", "Jakarta", "জাকার্তা", "Indonesia", "ইন্দোনেশিয়া", -6.2088, 106.8456, 420, PrayerCalculationMethod.MWL, AsrMadhab.SHAFII),
        CityPreset("istanbul", "Istanbul", "ইস্তাম্বুল", "Turkey", "তুরস্ক", 41.0082, 28.9784, 180, PrayerCalculationMethod.MWL, AsrMadhab.HANAFI),
        CityPreset("cairo", "Cairo", "কায়রো", "Egypt", "মিশর", 30.0444, 31.2357, 120, PrayerCalculationMethod.EGYPTIAN, AsrMadhab.SHAFII),
        CityPreset("london", "London", "লন্ডন", "United Kingdom", "যুক্তরাজ্য", 51.5072, -0.1276, 0, PrayerCalculationMethod.MWL, AsrMadhab.HANAFI),
        CityPreset("new_york", "New York", "নিউ ইয়র্ক", "USA", "যুক্তরাষ্ট্র", 40.7128, -74.0060, -300, PrayerCalculationMethod.ISNA, AsrMadhab.SHAFII),
        CityPreset("toronto", "Toronto", "টরন্টো", "Canada", "কানাডা", 43.6532, -79.3832, -300, PrayerCalculationMethod.ISNA, AsrMadhab.SHAFII)
    )

    fun findReligiousItem(id: String): ReligiousTextItem? =
        AyatCorpus.items.firstOrNull { it.id == id }
            ?: HadithCorpus.items.firstOrNull { it.id == id }
            ?: quotes.firstOrNull { it.id == id }

    fun findDhikrItem(id: String): DhikrItem? = allDhikr.firstOrNull { it.id == id }
}
