package com.example.data

import com.example.domain.FavoriteType
import com.example.domain.ReligiousTextItem
import java.time.LocalDate

object HadithCorpus {

    val items: List<ReligiousTextItem> = listOf(
        ReligiousTextItem(
            id = "hadith_01",
            type = FavoriteType.HADITH,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            transliteration = "Innamal-a'malu bin-niyyat, wa innama likullimri-in ma nawa.",
            translationEn = "Actions are judged only by intentions, and every person shall have what they intended.",
            translationBn = "নিশ্চয়ই সমস্ত আমল নিয়তের ওপর নির্ভরশীল, আর প্রত্যেক ব্যক্তি তাই পাবে যা সে নিয়ত করবে।",
            referenceEn = "Sahih al-Bukhari 1; Sahih Muslim 1907",
            referenceBn = "সহিহ বুখারি ১; সহিহ মুসলিম ১৯০৭"
        ),
        ReligiousTextItem(
            id = "hadith_02",
            type = FavoriteType.HADITH,
            arabic = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            transliteration = "Ahabbul-a'mali ilallahi adwamuha wa in qall.",
            translationEn = "The most beloved deeds to Allah are those done consistently, even if they are small.",
            translationBn = "আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো যা নিয়মিত করা হয়, তা পরিমাণে অল্প হলেও।",
            referenceEn = "Sahih al-Bukhari 6464; Sahih Muslim 783",
            referenceBn = "সহিহ বুখারি ৬৪৬৪; সহিহ মুসলিম ৭৮৩"
        ),
        ReligiousTextItem(
            id = "hadith_03",
            type = FavoriteType.HADITH,
            arabic = "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا",
            transliteration = "Yassiru wa la tu'assiru, wa bashshiru wa la tunaffiru.",
            translationEn = "Make things easy and do not make them difficult; give glad tidings and do not drive people away.",
            translationBn = "তোমরা সহজ করো, কঠিন কোরো না; সুসংবাদ দাও, ঘৃণা বা বিমুখতা সৃষ্টি কোরো না।",
            referenceEn = "Sahih al-Bukhari 69; Sahih Muslim 1734",
            referenceBn = "সহিহ বুখারি ৬৯; সহিহ মুসলিম ১৭৩৪"
        ),
        ReligiousTextItem(
            id = "hadith_04",
            type = FavoriteType.HADITH,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            transliteration = "Khayrukum man ta'allamal-Qur'ana wa 'allamah.",
            translationEn = "The best among you are those who learn the Quran and teach it.",
            translationBn = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যে নিজে কুরআন শিখে এবং অন্যকে শেখায়।",
            referenceEn = "Sahih al-Bukhari 5027",
            referenceBn = "সহিহ বুখারি ৫০২৭"
        ),
        ReligiousTextItem(
            id = "hadith_05",
            type = FavoriteType.HADITH,
            arabic = "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ",
            transliteration = "At-tuhuru shatrul-iman, wal-hamdulillahi tamla'ul-mizan.",
            translationEn = "Purity is half of faith, and Alhamdulillah fills the scales.",
            translationBn = "পবিত্রতা ঈমানের অর্ধেক, আর আলহামদুলিল্লাহ (আমলের) পাল্লা পূর্ণ করে দেয়।",
            referenceEn = "Sahih Muslim 223",
            referenceBn = "সহিহ মুসলিম ২২৩"
        ),
        ReligiousTextItem(
            id = "hadith_06",
            type = FavoriteType.HADITH,
            arabic = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            transliteration = "Ad-du'a'u huwal-'ibadah.",
            translationEn = "Supplication (du'a) is worship itself.",
            translationBn = "দোয়াই হলো ইবাদত।",
            referenceEn = "Sunan Abi Dawud 1479; Jami' at-Tirmidhi 2969",
            referenceBn = "সুনান আবু দাউদ ১৪৭৯; জামে তিরমিযি ২৯৬৯"
        ),
        ReligiousTextItem(
            id = "hadith_07",
            type = FavoriteType.HADITH,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            transliteration = "Tabassumuka fi wajhi akhika laka sadaqah.",
            translationEn = "Your smiling in the face of your brother is an act of charity for you.",
            translationBn = "তোমার ভাইয়ের মুখের দিকে মুচকি হাসাও তোমার জন্য একটি সদকা।",
            referenceEn = "Jami' at-Tirmidhi 1956",
            referenceBn = "জামে তিরমিযি ১৯৫৬"
        ),
        ReligiousTextItem(
            id = "hadith_08",
            type = FavoriteType.HADITH,
            arabic = "صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً",
            transliteration = "Salatul-jama'ati tafdulu salatal-fadhdhi bisab'in wa 'ishrina darajah.",
            translationEn = "Prayer in congregation is superior to praying alone by twenty-seven degrees.",
            translationBn = "জামাতের সাথে সালাত আদায় করা একাকী সালাতের চেয়ে সাতাশ গুণ বেশি মর্যাদাপূর্ণ।",
            referenceEn = "Sahih al-Bukhari 645; Sahih Muslim 650",
            referenceBn = "সহিহ বুখারি ৬৪৫; সহিহ মুসলিম ৬৫০"
        ),
        ReligiousTextItem(
            id = "hadith_09",
            type = FavoriteType.HADITH,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "Kalimatani khafifatani 'alal-lisan, thaqilatani fil-mizan, habibatani ilar-Rahman: SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            translationEn = "Two words are light on the tongue, heavy on the scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            translationBn = "দুটি বাক্য জিহ্বায় উচ্চারণে হালকা, মিজানের পাল্লায় ভারী এবং দয়াময় আল্লাহর কাছে অত্যন্ত প্রিয়: সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আজিম।",
            referenceEn = "Sahih al-Bukhari 6406; Sahih Muslim 2694",
            referenceBn = "সহিহ বুখারি ৬৪০৬; সহিহ মুসলিম ২৬৯৪"
        ),
        ReligiousTextItem(
            id = "hadith_10",
            type = FavoriteType.HADITH,
            arabic = "مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ",
            transliteration = "Man sallal-bardayni dakhalal-jannah.",
            translationEn = "Whoever prays the two cool prayers (Fajr and Asr) will enter Paradise.",
            translationBn = "যে ব্যক্তি দুই শীতল সময়ের নামাজ (ফজর ও আসর) নিয়মিত আদায় করে, সে জান্নাতে প্রবেশ করবে।",
            referenceEn = "Sahih al-Bukhari 574; Sahih Muslim 635",
            referenceBn = "সহিহ বুখারি ৫৭৪; সহিহ মুসলিম ৬৩৫"
        ),
        ReligiousTextItem(
            id = "hadith_11",
            type = FavoriteType.HADITH,
            arabic = "رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا",
            transliteration = "Rak'atal-fajri khayrum-minad-dunya wa ma fiha.",
            translationEn = "The two rak'ahs before the Dawn (Fajr) prayer are better than this world and all it contains.",
            translationBn = "ফজরের দুই রাকাত সুন্নত দুনিয়া ও এর মধ্যকার সমস্ত কিছুর চেয়ে উত্তম।",
            referenceEn = "Sahih Muslim 725",
            referenceBn = "সহিহ মুসলিম ৭২৫"
        ),
        ReligiousTextItem(
            id = "hadith_12",
            type = FavoriteType.HADITH,
            arabic = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ",
            transliteration = "Mathalul-ladhi yadhkur rabbahu wal-ladhi la yadhkur rabbahu mathalul-hayyi wal-mayyit.",
            translationEn = "The likeness of one who remembers his Lord and one who does not is like that of the living and the dead.",
            translationBn = "যে ব্যক্তি তার রবকে স্মরণ করে এবং যে করে না, তাদের উদাহরণ হলো জীবিত ও মৃতের মতো।",
            referenceEn = "Sahih al-Bukhari 6407",
            referenceBn = "সহিহ বুখারি ৬৪০৭"
        ),
        ReligiousTextItem(
            id = "hadith_13",
            type = FavoriteType.HADITH,
            arabic = "الْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ",
            transliteration = "Al-kalimatut-tayyibatu sadaqah.",
            translationEn = "A good word is an act of charity.",
            translationBn = "উত্তম ও সুন্দর কথা বলাও একটি সদকা।",
            referenceEn = "Sahih al-Bukhari 2989; Sahih Muslim 1009",
            referenceBn = "সহিহ বুখারি ২৯৮৯; সহিহ মুসলিম ১০০৯"
        ),
        ReligiousTextItem(
            id = "hadith_14",
            type = FavoriteType.HADITH,
            arabic = "لَا تَحْقِرَنَّ مِنَ الْمَعْرُوفِ شَيْئًا، وَلَوْ أَنْ تَلْقَى أَخَاكَ بِوَجْهٍ طَلْقٍ",
            transliteration = "La tahqiranna minal-ma'rufi shay'an, wa law an talqa akhaka biwajhin talq.",
            translationEn = "Do not belittle any good deed, even meeting your brother with a cheerful face.",
            translationBn = "কোনো ভালো কাজকেই তুচ্ছ মনে কোরো না, যদিও তা তোমার ভাইয়ের সাথে হাসিমুখে সাক্ষাৎ করা হয়।",
            referenceEn = "Sahih Muslim 2626",
            referenceBn = "সহিহ মুসলিম ২৬২৬"
        ),
        ReligiousTextItem(
            id = "hadith_15",
            type = FavoriteType.HADITH,
            arabic = "أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ، فَأَكْثِرُوا الدُّعَاءَ",
            transliteration = "Aqrabu ma yakunul-'abdu mir-rabbihi wa huwa sajid, fa-akthirud-du'a.",
            translationEn = "The closest a servant comes to his Lord is while prostrating, so increase your supplication then.",
            translationBn = "বান্দা তার রবের সবচেয়ে নিকটবর্তী হয় সিজদারত অবস্থায়; সুতরাং তখন তোমরা বেশি বেশি দোয়া করো।",
            referenceEn = "Sahih Muslim 482",
            referenceBn = "সহিহ মুসলিম ৪৮২"
        ),
        ReligiousTextItem(
            id = "hadith_16",
            type = FavoriteType.HADITH,
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            transliteration = "Man salaka tariqan yaltamisu fihi 'ilman, sahhalallahu lahu bihi tariqan ilal-jannah.",
            translationEn = "Whoever treads a path in search of knowledge, Allah will make easy for him a path to Paradise.",
            translationBn = "যে ব্যক্তি জ্ঞান অর্জনের পথে চলে, আল্লাহ তার জন্য জান্নাতের পথ সহজ করে দেন।",
            referenceEn = "Sahih Muslim 2699",
            referenceBn = "সহিহ মুসলিম ২৬৯৯"
        ),
        ReligiousTextItem(
            id = "hadith_17",
            type = FavoriteType.HADITH,
            arabic = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
            transliteration = "Ma naqasat sadaqatum-min mal.",
            translationEn = "Charity does not decrease wealth in the slightest.",
            translationBn = "সদকা কখনো সম্পদ কমায় না।",
            referenceEn = "Sahih Muslim 2588",
            referenceBn = "সহিহ মুসলিম ২৫৮৮"
        ),
        ReligiousTextItem(
            id = "hadith_18",
            type = FavoriteType.HADITH,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            transliteration = "Ar-rahimuna yarhamuhumur-Rahman; irhamu man fil-ardi yarhamkum man fis-sama.",
            translationEn = "The merciful are shown mercy by the Most Merciful. Show mercy to those on earth, and the One above the heavens will show mercy to you.",
            translationBn = "দয়াশীলদের প্রতি দয়াময় আল্লাহ দয়া করেন। তোমরা পৃথিবীবাসীর প্রতি দয়া করো, আসমানের অধিপতি তোমাদের প্রতি দয়া করবেন।",
            referenceEn = "Sunan Abi Dawud 4941; Jami' at-Tirmidhi 1924",
            referenceBn = "সুনান আবু দাউদ ৪৯৪১; জামে তিরমিযি ১৯২৪"
        ),
        ReligiousTextItem(
            id = "hadith_19",
            type = FavoriteType.HADITH,
            arabic = "مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا",
            transliteration = "Man salla 'alayya salatan sallallahu 'alayhi biha 'ashra.",
            translationEn = "Whoever sends blessings upon me once, Allah will send blessings upon him tenfold.",
            translationBn = "যে ব্যক্তি আমার ওপর একবার দরুদ পাঠ করে, আল্লাহ তার ওপর দশবার রহমত বর্ষণ করেন।",
            referenceEn = "Sahih Muslim 384",
            referenceBn = "সহিহ মুসলিম ৩৮৪"
        ),
        ReligiousTextItem(
            id = "hadith_20",
            type = FavoriteType.HADITH,
            arabic = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ",
            transliteration = "'Ajaban li-amril-mu'min, inna amrahu kullahu khayr.",
            translationEn = "Wondrous is the affair of the believer, for there is good for him in every matter.",
            translationBn = "মুমিনের বিষয়টি কতই না বিস্ময়কর! তার প্রতিটি কাজেই তার জন্য কল্যাণ রয়েছে।",
            referenceEn = "Sahih Muslim 2999",
            referenceBn = "সহিহ মুসলিম ২৯৯৯"
        ),
        ReligiousTextItem(
            id = "hadith_21",
            type = FavoriteType.HADITH,
            arabic = "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ",
            transliteration = "Man yuridillahu bihi khayran yufaqqihhu fid-din.",
            translationEn = "Whomever Allah intends goodness for, He grants him understanding of the religion.",
            translationBn = "আল্লাহ যার কল্যাণ চান, তাকে দ্বীনের সঠিক বুঝ দান করেন।",
            referenceEn = "Sahih al-Bukhari 71; Sahih Muslim 1037",
            referenceBn = "সহিহ বুখারি ৭১; সহিহ মুসলিম ১০৩৭"
        ),
        ReligiousTextItem(
            id = "hadith_22",
            type = FavoriteType.HADITH,
            arabic = "إِنَّ اللَّهَ رَفِيقٌ يُحِبُّ الرِّفْقَ فِي الأَمْرِ كُلِّهِ",
            transliteration = "Innallaha rafiqun yuhibbur-rifqa fil-amri kullih.",
            translationEn = "Indeed, Allah is gentle and loves gentleness in all matters.",
            translationBn = "নিশ্চয়ই আল্লাহ কোমল ও দয়ালু; তিনি প্রতিটি বিষয়ে কোমলতা পছন্দ করেন।",
            referenceEn = "Sahih al-Bukhari 6927; Sahih Muslim 2165",
            referenceBn = "সহিহ বুখারি ৬৯২৭; সহিহ মুসলিম ২১৬৫"
        ),
        ReligiousTextItem(
            id = "hadith_23",
            type = FavoriteType.HADITH,
            arabic = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            transliteration = "Ittaqillaha haythuma kunt, wa atbi'is-sayyi'atal-hasanata tamhuha, wa khaliqin-nasa bikhuluqin hasan.",
            translationEn = "Be mindful of Allah wherever you are, follow up a bad deed with a good deed and it will wipe it out, and treat people with noble character.",
            translationBn = "তুমি যেখানেই থাকো আল্লাহকে ভয় করো, মন্দের পরপরই ভালো কাজ করো—তা মন্দকে মুছে দেবে, আর মানুষের সাথে উত্তম আচরণ করো।",
            referenceEn = "Jami' at-Tirmidhi 1987",
            referenceBn = "জামে তিরমিযি ১৯৮৭"
        ),
        ReligiousTextItem(
            id = "hadith_24",
            type = FavoriteType.HADITH,
            arabic = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            transliteration = "La yu'minu ahadukum hatta yuhibba li-akhihi ma yuhibbu linafsih.",
            translationEn = "None of you truly believes until he loves for his brother what he loves for himself.",
            translationBn = "তোমাদের কেউ প্রকৃত মুমিন হতে পারবে না, যতক্ষণ না সে নিজের জন্য যা পছন্দ করে তার ভাইয়ের জন্যও তাই পছন্দ করে।",
            referenceEn = "Sahih al-Bukhari 13; Sahih Muslim 45",
            referenceBn = "সহিহ বুখারি ১৩; সহিহ মুসলিম ৪৫"
        ),
        ReligiousTextItem(
            id = "hadith_25",
            type = FavoriteType.HADITH,
            arabic = "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            transliteration = "Innallaha la yanzuru ila suwarikum wa amwalikum, walakin yanzuru ila qulubikum wa a'malikum.",
            translationEn = "Indeed, Allah does not look at your outward appearance or wealth, rather He looks at your hearts and your deeds.",
            translationBn = "নিশ্চয়ই আল্লাহ তোমাদের বাহ্যিক আকৃতি ও সম্পদের দিকে তাকান না; বরং তিনি দেখেন তোমাদের অন্তর ও আমলের দিকে।",
            referenceEn = "Sahih Muslim 2564",
            referenceBn = "সহিহ মুসলিম ২৫৬৪"
        ),
        ReligiousTextItem(
            id = "hadith_26",
            type = FavoriteType.HADITH,
            arabic = "اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ",
            transliteration = "Iqra'ul-Qur'ana fa-innahu ya'ti yawmal-qiyamati shafi'an li-ashabih.",
            translationEn = "Recite the Quran, for it will come as an intercessor on the Day of Resurrection for its companions.",
            translationBn = "তোমরা কুরআন তিলাওয়াত করো; কেননা তা কিয়ামতের দিন তার পাঠকারীদের জন্য সুপারিশকারী হয়ে আসবে।",
            referenceEn = "Sahih Muslim 804",
            referenceBn = "সহিহ মুসলিম ৮০৪"
        ),
        ReligiousTextItem(
            id = "hadith_27",
            type = FavoriteType.HADITH,
            arabic = "الْوِتْرُ حَقٌّ، فَمَنْ أَحَبَّ أَنْ يُوتِرَ بِخَمْسٍ فَلْيَفْعَلْ، وَمَنْ أَحَبَّ أَنْ يُوتِرَ بِثَلَاثٍ فَلْيَفْعَلْ، وَمَنْ أَحَبَّ أَنْ يُوتِرَ بِوَاحِدَةٍ فَلْيَفْعَلْ",
            transliteration = "Al-witru haqq, faman ahabba an yutira bikhamsin falyaf'al, wa man ahabba an yutira bithalathin falyaf'al, wa man ahabba an yutira biwahidatin falyaf'al.",
            translationEn = "Witr is a duty; whoever wishes to pray five rak'ahs may do so, whoever wishes three may do so, and whoever wishes one may do so.",
            translationBn = "বিতর একটি প্রতিষ্ঠিত বিধান; যে পাঁচ রাকাত, তিন রাকাত কিংবা এক রাকাত পড়তে চায় সে যেন তাই আদায় করে।",
            referenceEn = "Sunan Abi Dawud 1422; Sunan an-Nasa'i 1710",
            referenceBn = "সুনান আবু দাউদ ১৪২২; সুনান নাসাঈ ১৭১০"
        ),
        ReligiousTextItem(
            id = "hadith_28",
            type = FavoriteType.HADITH,
            arabic = "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            transliteration = "Man sama Ramadana imanan wahtisaban ghufira lahu ma taqaddama min dhanbih.",
            translationEn = "Whoever fasts Ramadan out of faith and hoping for reward, his previous sins will be forgiven.",
            translationBn = "যে ব্যক্তি ঈমান ও সওয়াবের আশায় রমজানের রোজা রাখে, তার পূর্ববর্তী গুনাহসমূহ ক্ষমা করে দেওয়া হয়।",
            referenceEn = "Sahih al-Bukhari 38; Sahih Muslim 760",
            referenceBn = "সহিহ বুখারি ৩৮; সহিহ মুসলিম ৭৬০"
        ),
        ReligiousTextItem(
            id = "hadith_29",
            type = FavoriteType.HADITH,
            arabic = "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ",
            transliteration = "Min husni islamil-mar'i tarkuhu ma la ya'nih.",
            translationEn = "Part of the perfection of a person's Islam is leaving that which does not concern him.",
            translationBn = "ব্যক্তির ইসলামের সৌন্দর্যের অংশ হলো অনর্থক বিষয় পরিত্যাগ করা।",
            referenceEn = "Jami' at-Tirmidhi 2317; Sunan Ibn Majah 3976",
            referenceBn = "জামে তিরমিযি ২৩১৭; সুনান ইবনে মাজাহ ৩৯৭৬"
        ),
        ReligiousTextItem(
            id = "hadith_30",
            type = FavoriteType.HADITH,
            arabic = "يَقُولُ اللَّهُ تَعَالَى: أَنَا عِنْدَ ظَنِّ عَبْدِي بِي، وَأَنَا مَعَهُ إِذَا ذَكَرَنِي",
            transliteration = "Yaqulullahu Ta'ala: Ana 'inda zanni 'abdi bi, wa ana ma'ahu idha dhakarani.",
            translationEn = "Allah the Exalted says: I am as My servant thinks of Me, and I am with him whenever he remembers Me.",
            translationBn = "আল্লাহ তাআলা বলেন: আমার বান্দা আমার প্রতি যেমন ধারণা পোষণ করে, আমি তার সাথে তেমনই আচরণ করি; আর সে যখন আমাকে স্মরণ করে আমি তার সাথেই থাকি।",
            referenceEn = "Sahih al-Bukhari 7405; Sahih Muslim 2675",
            referenceBn = "সহিহ বুখারি ৭৪০৫; সহিহ মুসলিম ২৬৭৫"
        )
    )

    fun forDate(date: LocalDate): ReligiousTextItem {
        val index = Math.floorMod((date.toEpochDay() + 7).toInt(), items.size)
        return items[index]
    }
}
