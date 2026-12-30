package com.example.data.reference

import com.example.data.security.AuthCrypto
import java.util.Calendar

data class CodeOption(val code: String, val label: String) {
    val display: String get() = if (code.isBlank()) label else "$label ($code)"
}

data class DistrictDirectory(val stateCode: String, val stateName: String, val districts: List<CodeOption>)

object CodeDirectories {
    // Reference Date from Manual p.64 & Q33 p.140
    const val REF_YEAR = 2027
    const val REF_MONTH = 3 // March
    const val REF_DAY = 1

    val appLanguages = listOf("বাংলা", "English", "हिन्दी")

    val presentHouseUses = listOf(
        "বাসগৃহ",
        "বাসগৃহ সহ অন্যান্য ব্যবহার",
        "প্রাতিষ্ঠানিক",
        "অ-বাসগৃহ",
        "খালি",
        "তালাবদ্ধ",
        "ধ্বংসপ্রাপ্ত"
    )

    // Q2: Relationship to Head of Household — ALL 32 codes (Appendix XI, p.183)
    val relationships: List<CodeOption> = listOf(
        CodeOption("01", "প্রধান (পুরুষ/মহিলা)"),
        CodeOption("02", "স্বামী/স্ত্রী"),
        CodeOption("03", "পুত্র/কন্যা"),
        CodeOption("04", "পুত্রবধূ (পুত্রের স্ত্রী)"),
        CodeOption("05", "জামাই (কন্যার স্বামী)"),
        CodeOption("06", "নাতি বা নাতনি (পুত্রের পুত্র/পুত্রের কন্যা)"),
        CodeOption("07", "নাতি বা নাতনি (কন্যার পুত্র/কন্যার কন্যা)"),
        CodeOption("08", "পুত্রের পুত্রের স্ত্রী"),
        CodeOption("09", "কন্যার পুত্রের স্ত্রী"),
        CodeOption("10", "কন্যার পুত্রের স্ত্রী (কোড ১০)"),
        CodeOption("11", "কন্যার কন্যার স্বামী"),
        CodeOption("12", "পিতামাতা (বাবা/মা)"),
        CodeOption("13", "ভাই বা দাদা/বোন বা দিদি"),
        CodeOption("14", "দাদা বা ভাইয়ের স্ত্রী"),
        CodeOption("15", "দিদি বা বোনের স্বামী"),
        CodeOption("16", "দাদা বা ভাইয়ের পুত্র/দাদা বা ভাইয়ের কন্যা"),
        CodeOption("17", "দিদি বা বোনের পুত্র/দিদি বা বোনের কন্যা"),
        CodeOption("18", "পিতামহ/পিতামহী (বাবার বাবা/বাবার মা)"),
        CodeOption("19", "মাতামহ/মাতামহী (মায়ের বাবা/মায়ের মা)"),
        CodeOption("20", "স্বামীর বাবা/স্বামীর মা"),
        CodeOption("21", "স্বামীর ভাই/স্বামীর বোন"),
        CodeOption("22", "স্ত্রীর বাবা/স্ত্রীর মা"),
        CodeOption("23", "স্ত্রীর দাদা বা ভাই/স্ত্রীর দিদি বা বোন"),
        CodeOption("24", "স্বামীর দাদা বা ভাই/স্বামীর দিদি বা বোন"),
        CodeOption("25", "বাবার দাদা বা ভাইয়ের স্ত্রী"),
        CodeOption("26", "বাবার দিদি বা বোনের স্বামী"),
        CodeOption("27", "মায়ের দাদা বা ভাই/মায়ের দিদি বা বোন"),
        CodeOption("28", "মায়ের দাদা বা ভাইয়ের স্ত্রী"),
        CodeOption("29", "মায়ের দিদি বা বোনের স্বামী"),
        CodeOption("30", "অন্যান্য আত্মীয় (পুরুষ/মহিলা)"),
        CodeOption("31", "গৃহভৃত্য (পুরুষ/মহিলা)"),
        CodeOption("32", "অন্যান্য অসম্পর্কিত ব্যক্তি (পুরুষ/মহিলা)")
    )

    // Q3: Gender (Appendix V, p.168)
    val genders = listOf(
        CodeOption("1", "পুরুষ"),
        CodeOption("2", "মহিলা"),
        CodeOption("3", "রূপান্তরকামী ব্যক্তি")
    )

    // Q5: Marital Status (Appendix V, p.168)
    val maritalStatuses = listOf(
        CodeOption("1", "অবিবাহিত"),
        CodeOption("2", "বর্তমানে বিবাহিত"),
        CodeOption("3", "বিধবা/বিপত্নীক"),
        CodeOption("4", "স্বামী-স্ত্রী পৃথক রয়েছেন"),
        CodeOption("5", "বিবাহবিচ্ছিন্ন")
    )

    // Q8/11/12/26/27/30/34: Country Codes (Appendix XI, p.184)
    val countries = listOf(
        CodeOption("IN", "ভারতীয় / ভারত"),
        CodeOption("41", "আফগানিস্তান"),
        CodeOption("42", "অস্ট্রেলিয়া"),
        CodeOption("43", "বাংলাদেশ"),
        CodeOption("44", "ভুটান"),
        CodeOption("45", "কানাডা"),
        CodeOption("46", "চীন"),
        CodeOption("47", "ফিজি"),
        CodeOption("48", "ফ্রান্স"),
        CodeOption("49", "জার্মানি"),
        CodeOption("50", "ইন্দোনেশিয়া"),
        CodeOption("51", "ইরান"),
        CodeOption("52", "ইরাক"),
        CodeOption("53", "জাপান"),
        CodeOption("54", "কাজাখস্তান"),
        CodeOption("55", "কেনিয়া"),
        CodeOption("56", "কুয়েত"),
        CodeOption("57", "মালয়েশিয়া"),
        CodeOption("58", "মালদ্বীপ"),
        CodeOption("59", "মরিশাস"),
        CodeOption("60", "মায়ানমার"),
        CodeOption("61", "নেপাল"),
        CodeOption("62", "নাইজেরিয়া"),
        CodeOption("63", "পাকিস্তান"),
        CodeOption("64", "পর্তুগাল"),
        CodeOption("65", "সৌদি আরব"),
        CodeOption("66", "সিঙ্গাপুর"),
        CodeOption("67", "শ্রীলঙ্কা"),
        CodeOption("68", "তুরস্ক"),
        CodeOption("69", "ইউনাইটেড স্টেটস অফ আমেরিকা (ইউ. এস. এ.)"),
        CodeOption("70", "উগান্ডা"),
        CodeOption("71", "ইংল্যান্ড (ইউ. কে.)"),
        CodeOption("72", "সংযুক্ত আরব আমিরশাহী"),
        CodeOption("73", "ভিয়েতনাম"),
        CodeOption("74", "জাম্বিয়া"),
        CodeOption("99", "অন্য কোনো দেশ (অনুগ্রহ করে উল্লেখ করুন)")
    )

    // Q9: Religion (Appendix V, p.168 + p.74)
    val religions = listOf(
        CodeOption("1", "হিন্দু"),
        CodeOption("2", "মুসলিম"),
        CodeOption("3", "খ্রিস্টান"),
        CodeOption("4", "শিখ"),
        CodeOption("5", "বৌদ্ধ"),
        CodeOption("6", "জৈন"),
        CodeOption("OTHER", "অন্যান্য")
    )

    val religionSuggestions = listOf(
        "হিন্দু", "মুসলিম", "খ্রিস্টান", "শিখ", "বৌদ্ধ", "জৈন",
        "সারনা", "পারসি (জরথুস্ত্রীয়)", "ইহুদি", "বাহাই", "কোনো ধর্ম নেই"
    )

    // Q10: SC/ST training sample choices (Manual p.76 note: actual lists are state/UT notified)
    val scSamples = listOf(
        CodeOption("SC01", "নমঃশূদ্র (নমুনা)"),
        CodeOption("SC02", "রাজবংশী (নমুনা)"),
        CodeOption("SC03", "বাগদি (নমুনা)"),
        CodeOption("SC04", "পৌণ্ড্র (নমুনা)"),
        CodeOption("SC05", "চামার / মুচি (নমুনা)"),
        CodeOption("SC06", "ধোবা (নমুনা)"),
        CodeOption("SC07", "বাউরি (নমুনা)"),
        CodeOption("SC99", "অন্যান্য তফশীলি জাতি (রাজ্য তালিকা)")
    )

    val stSamples = listOf(
        CodeOption("ST01", "সাঁওতাল (নমুনা)"),
        CodeOption("ST02", "ওরাওঁ (নমুনা)"),
        CodeOption("ST03", "মুণ্ডা (নমুনা)"),
        CodeOption("ST04", "ভূমিজ (নমুনা)"),
        CodeOption("ST05", "লোধা / শবর (নমুনা)"),
        CodeOption("ST06", "রাভা (নমুনা)"),
        CodeOption("ST07", "লেপচা (নমুনা)"),
        CodeOption("ST99", "অন্যান্য তফশীলি উপজাতি (রাজ্য তালিকা)")
    )

    // Q13: Disability (Manual p.80 screenshot & Appendix V p.168-169)
    val disabilities = listOf(
        CodeOption("1", "চোখে দেখায়"),
        CodeOption("2", "কানে শোনায়"),
        CodeOption("3", "কথা বলায়"),
        CodeOption("4", "চলাফেরায়"),
        CodeOption("5", "বুদ্ধি সম্বন্ধীয় প্রতিবন্ধকতা"),
        CodeOption("6", "মানসিক অসুস্থতা"),
        CodeOption("7", "অ্যাসিড হামলার শিকার হেতু"),
        CodeOption("8", "দীর্ঘস্থায়ী স্নায়বিক রোগের কারণে"),
        CodeOption("9", "রক্ত সংক্রান্ত জটিল ব্যাধি হেতু")
    )

    // Q14: Mother Tongue & Other Languages (Appendix XI, p.197-200)
    val motherTongues = listOf(
        "বাংলা", "অসমিয়া/অহমিয়া", "হিন্দি", "উর্দু", "সাঁওতালি", "নেপালি",
        "ওড়িয়া", "মৈথিলী", "ইংরাজি", "রাজবংশী", "ভোজপুরি", "কুড়ুখ",
        "মুণ্ডা", "মুণ্ডারী", "ভূমিজ", "রাভা", "লেপচা", "তিব্বতী",
        "ভুটিয়া", "তামিল", "তেলুগু", "মালয়ালম", "কন্নড়", "মারাঠি",
        "গুজরাতি", "পাঞ্জাবি", "কাশ্মীরি", "কোঙ্কনি", "মণিপুরী", "বোড়ো",
        "ডোগরী", "সিন্ধি", "সংস্কৃত", "চাকমা", "খাসি", "গারো",
        "মিজো", "নাগপুরিয়া", "সদন", "খোরঠা", "আওয়াধি", "মগহী",
        "ছত্তিশগড়ি", "হো", "লোধি", "সুর্যাপুরী", "কোক বরক", "টুলু",
        "কুরুম্বা", "পালমুহা", "পাঁচ পরগানিয়া", "গারাসিয়া", "মালটো", "আরবি"
    )

    // Q15: Literacy (Appendix V, p.169)
    val literacyOptions = listOf(
        CodeOption("1", "সাক্ষর"),
        CodeOption("2", "নিরক্ষর")
    )

    // Q16: Attendance Status (Appendix V, p.168)
    val q16AttendingOptions = listOf(
        CodeOption("1", "বিদ্যালয়"),
        CodeOption("2", "কলেজ"),
        CodeOption("3", "বৃত্তিমূলক শিক্ষা প্রতিষ্ঠান"),
        CodeOption("4", "পেশাগত (প্রফেশনাল) প্রতিষ্ঠান"),
        CodeOption("5", "প্রতিবন্ধীদের জন্য বিশেষ প্রতিষ্ঠান"),
        CodeOption("6", "সাক্ষরতা কেন্দ্র"),
        CodeOption("7", "অন্যান্য প্রতিষ্ঠান")
    )

    val q16NotAttendingOptions = listOf(
        CodeOption("8", "আগে কোনো শিক্ষা প্রতিষ্ঠানে পড়াশোনা করেছেন"),
        CodeOption("9", "কখনও কোনো শিক্ষা প্রতিষ্ঠানে পড়াশোনা করেন নি")
    )

    // Q17(a): Highest Educational Level (Manual p.96-97 & Appendix V p.168)
    val q17aEduLevels = listOf(
        CodeOption("0", "প্রাক-প্রাথমিক"),
        CodeOption("1", "১ম শ্রেণী"),
        CodeOption("2", "২য় শ্রেণী"),
        CodeOption("3", "৩য় শ্রেণী"),
        CodeOption("4", "৪র্থ শ্রেণী"),
        CodeOption("5", "৫ম শ্রেণী"),
        CodeOption("6", "৬ষ্ঠ শ্রেণী"),
        CodeOption("7", "৭ম শ্রেণী"),
        CodeOption("8", "৮ম শ্রেণী"),
        CodeOption("9", "৯ম শ্রেণী"),
        CodeOption("10", "১০ম শ্রেণী (মাধ্যমিক)"),
        CodeOption("11", "১১শ শ্রেণী"),
        CodeOption("12", "১২শ শ্রেণী (উচ্চমাধ্যমিক)"),
        CodeOption("13", "আইটিআই (I.T.I)"),
        CodeOption("14", "ডিপ্লোমা / সার্টিফিকেট কোর্স"),
        CodeOption("15", "ব্যাচেলর / স্নাতক"),
        CodeOption("16", "স্নাতকোত্তর ডিপ্লোমা"),
        CodeOption("17", "মাস্টার্স / স্নাতকোত্তর"),
        CodeOption("18", "এম. ফিল"),
        CodeOption("19", "ডক্টরেট ও তদূর্ধ্ব")
    )

    // Q17(b): Stream/Subject — only if Q17(a) >= 11 (Appendix V, p.168-169)
    val q17bStreams = listOf(
        CodeOption("1", "কলা বিভাগ / সমাজ বিজ্ঞান"),
        CodeOption("2", "বিজ্ঞান বিভাগ"),
        CodeOption("3", "বাণিজ্য বিভাগ"),
        CodeOption("4", "ইঞ্জিনিয়ারিং এবং প্রযুক্তিবিদ্যা"),
        CodeOption("5", "তথ্য প্রযুক্তি এবং কম্পিউটার সংক্রান্ত"),
        CodeOption("6", "ভাষা সংক্রান্ত বিষয়"),
        CodeOption("7", "চিকিৎসা বিজ্ঞান"),
        CodeOption("8", "শিক্ষা বিজ্ঞান / এডুকেশন"),
        CodeOption("9", "ম্যানেজমেন্ট"),
        CodeOption("10", "আইন বিভাগ"),
        CodeOption("11", "কৃষি বিজ্ঞান ও তৎসম্পর্কিত বিষয়"),
        CodeOption("12", "অন্যান্য")
    )

    // Q18: Work Status (Appendix V, p.169)
    val q18WorkerOptions = listOf(
        CodeOption("1", "প্রধান কর্মী (৬ মাস বা তার বেশি সময়)"),
        CodeOption("2", "অপ্রধান কর্মী (৩ মাস বা বেশি কিন্তু ৬ মাসের কম)"),
        CodeOption("3", "স্বল্পমেয়াদী অপ্রধান কর্মী (৩ মাসের কম)")
    )

    // Q19: Economic Activity Classification (Appendix V, p.169)
    val q19Activities = listOf(
        CodeOption("1", "কৃষক"),
        CodeOption("2", "কৃষি শ্রমিক / ভাগচাষী"),
        CodeOption("3", "পারিবারিক শিল্পকর্মে নিযুক্ত কর্মী"),
        CodeOption("4", "বাগিচা চাষ/প্ল্যান্টেশন, পশুপালন, বনজ সম্পদ, মাছ ধরা, শিকার বা সংশ্লিষ্ট কাজ"),
        CodeOption("5", "উৎপাদনমূলক (ম্যানুফাকচারিং) কাজ"),
        CodeOption("6", "নির্মাণ ব্যবস্থা (কনস্ট্রাকশন) সংক্রান্ত কাজ"),
        CodeOption("7", "পরিষেবা সংক্রান্ত কাজ"),
        CodeOption("8", "অন্যান্য কার্যকলাপ")
    )

    // Q20: NCO-2015 Training Suggestions (Manual p.111-116)
    val occupationSuggestions = listOf(
        "প্রাথমিক বিদ্যালয়ের শিক্ষক", "মাধ্যমিক বিদ্যালয়ের শিক্ষক", "বিশ্ববিদ্যালয় ও উচ্চশিক্ষার শিক্ষক",
        "অফিস কেরানি", "হিসাবরক্ষক", "ব্যবস্থাপনা পরিচালক", "চিকিৎসক (সাধারণ চিকিৎসক)",
        "নার্স", "ফার্মাসিস্ট", "প্যাথলজি ল্যাবরেটরি টেকনিশিয়ান", "দর্জি / পোশাক প্রস্তুতকারক",
        "বিড়ি তৈরির কর্মী / তামাক প্রস্তুতকারী", "নাপিত / চুল কাটার কর্মী", "রাজমিস্ত্রি",
        "ইলেকট্রিশিয়ান", "প্লাম্বার", "কাঠমিস্ত্রি", "ট্রাক্টর চালক", "ট্যাক্সি চালক",
        "অ্যাম্বুলেন্স চালক", "রিকশাচালক", "সবজি বিক্রেতা", "মুদি দোকানের মালিক / বিক্রেতা",
        "বিশেষ পরিষেবা (প্রতিরক্ষা)", "সাইকেল মেরামতকারী", "মাটির পাত্র প্রস্তুতকারক", "গৃহপরিচারক"
    )

    // Q21: NIC-2025 Training Suggestions (Manual p.113-116)
    val industrySuggestions = listOf(
        "প্রাথমিক শিক্ষা", "মাধ্যমিক ও উচ্চশিক্ষা", "সাধারণ সরকারি প্রশাসনিক কার্যাবলী",
        "হাসপাতাল-সংক্রান্ত কার্যাবলী", "চিনি উৎপাদন", "পোশাক তৈরি",
        "খুচরো বাণিজ্য (মুদিখানা)", "পাইকারি ও খুচরো বাণিজ্য", "অন্যান্য যাত্রী পরিবহন",
        "গুদামজাতকরণ ও সংরক্ষণ", "নির্মাণ কাজ (ভবন ও রাস্তা)", "ব্যাঙ্কিং ও আর্থিক পরিষেবা",
        "তথ্য প্রযুক্তি পরিষেবা", "কৃষি (ধান ও শস্য চাষ)", "দুগ্ধ ও পশুপালন",
        "মৎস্য চাষ", "হোটেল ও রেস্তোরাঁ পরিষেবা", "বিশেষ পরিষেবা (প্রতিরক্ষা)"
    )

    // Q22: Class of Worker (Appendix V, p.169-170)
    val q22WorkerClasses = listOf(
        CodeOption("1", "নিয়োগকর্তা"),
        CodeOption("2", "চাকুরীজীবী"),
        CodeOption("3", "একক কর্মী"),
        CodeOption("4", "পারিবারিক কর্মী")
    )

    // Q23: Non-economic Activity (Appendix V, p.170 — 6 options; text p.120 discrepancy noted)
    val q23NonEconomic = listOf(
        CodeOption("1", "ছাত্র-ছাত্রী"),
        CodeOption("2", "গৃহকর্ম"),
        CodeOption("3", "নির্ভরশীল"),
        CodeOption("4", "পেনশনভোগী"),
        CodeOption("5", "বাড়িভাড়া বা অন্যান্য ভাড়ার উপর নির্ভরশীল"),
        CodeOption("6", "অন্যান্য")
    )

    // Q24: Seeking / Available for Work (Appendix V, p.170)
    val q24SeekingWork = listOf(
        CodeOption("1", "হ্যাঁ - পূর্ণ সময়ের কাজ"),
        CodeOption("2", "হ্যাঁ - আংশিক সময়ের কাজ"),
        CodeOption("3", "না")
    )

    // Q25(b): Mode of Travel to Work (Appendix V, p.169)
    val q25bTravelModes = listOf(
        CodeOption("1", "পায়ে হেঁটে"),
        CodeOption("2", "সাইকেল"),
        CodeOption("3", "মোপেড / স্কুটার / মোটর সাইকেল"),
        CodeOption("4", "কার / জিপ / ভ্যান"),
        CodeOption("5", "টেম্পো / অটো-রিকশা / ট্যাক্সি"),
        CodeOption("6", "বাস"),
        CodeOption("7", "ট্রেন / মেট্রো রেল"),
        CodeOption("8", "জলপথ পরিবহন"),
        CodeOption("9", "অন্যান্য"),
        CodeOption("0", "যাতায়াতের প্রয়োজন হয় না")
    )

    // Q27(b): Rural / Urban (Appendix V, p.169)
    val q27bRuralUrban = listOf(
        CodeOption("1", "গ্রাম"),
        CodeOption("2", "শহর")
    )

    // Q28: Reason for Migration (Appendix V, p.169-170)
    val q28MigrationReasons = listOf(
        CodeOption("1", "কাজ / চাকরির কারণে"),
        CodeOption("2", "ব্যবসার কারণে"),
        CodeOption("3", "পড়াশোনার কারণে"),
        CodeOption("4", "বিবাহের কারণে"),
        CodeOption("5", "জন্মের পর স্থান পরিবর্তন"),
        CodeOption("6", "পরিবারের সঙ্গে স্থান পরিবর্তন"),
        CodeOption("7", "প্রাকৃতিক বিপর্যয়"),
        CodeOption("8", "অন্য কোনো কারণে")
    )

    // Revisional Round Reasons (Manual p.149-150)
    val revisionalReasons = listOf(
        "নতুন জন্ম (রেফারেন্স তারিখের আগে)",
        "মৃত্যু (রেফারেন্স তারিখের আগে)",
        "নতুন অতিথি (অন্য কোথাও গণনা হয়নি)",
        "নতুন পরিবার আগমন",
        "আগের রাউন্ডে বাদ পড়া পরিবার/সদস্য"
    )

    // States/UTs & District Directory (Appendix XI, p.185-196) — exact codes
    val stateDistricts: List<DistrictDirectory> = listOf(
        DistrictDirectory(
            "20", "পশ্চিমবঙ্গ", listOf(
                CodeOption("01", "দার্জিলিং"), CodeOption("02", "কালিম্পং"),
                CodeOption("03", "জলপাইগুড়ি"), CodeOption("04", "আলিপুরদুয়ার"),
                CodeOption("05", "কোচবিহার"), CodeOption("06", "উত্তর দিনাজপুর"),
                CodeOption("07", "দক্ষিণ দিনাজপুর"), CodeOption("08", "মালদা"),
                CodeOption("09", "মুর্শিদাবাদ"), CodeOption("10", "বীরভূম"),
                CodeOption("11", "পূর্ব বর্ধমান"), CodeOption("12", "পশ্চিম বর্ধমান"),
                CodeOption("13", "নদীয়া"), CodeOption("14", "উত্তর ২৪ পরগনা"),
                CodeOption("15", "হুগলি"), CodeOption("16", "বাঁকুড়া"),
                CodeOption("17", "পুরুলিয়া"), CodeOption("18", "হাওড়া"),
                CodeOption("19", "কলকাতা"), CodeOption("20", "দক্ষিণ ২৪ পরগনা"),
                CodeOption("21", "পশ্চিম মেদিনীপুর"), CodeOption("22", "ঝাড়গ্রাম"),
                CodeOption("23", "পূর্ব মেদিনীপুর")
            )
        ),
        DistrictDirectory(
            "19", "অসম", listOf(
                CodeOption("01", "কোকরাঝাড়"), CodeOption("02", "ধুবড়ি"),
                CodeOption("24", "কাছাড়"), CodeOption("29", "কামরূপ"),
                CodeOption("30", "কামরূপ মেট্রোপলিটান"), CodeOption("14", "তিনসুকিয়া")
            )
        ),
        DistrictDirectory(
            "17", "ত্রিপুরা", listOf(
                CodeOption("01", "পশ্চিম ত্রিপুরা"), CodeOption("02", "সিপাহীজলা"),
                CodeOption("03", "খোয়াই"), CodeOption("04", "দক্ষিণ ত্রিপুরা"),
                CodeOption("05", "গোমতী"), CodeOption("06", "ধলাই"),
                CodeOption("07", "উত্তর ত্রিপুরা"), CodeOption("08", "ঊনাকোটি")
            )
        ),
        DistrictDirectory(
            "21", "ঝাড়খণ্ড", listOf(
                CodeOption("09", "ধানবাদ"), CodeOption("10", "বোকারো"),
                CodeOption("12", "সিংভূম (পূর্ব)"), CodeOption("19", "রাঁচী"),
                CodeOption("17", "দুমকা"), CodeOption("07", "সাহেবগঞ্জ")
            )
        ),
        DistrictDirectory(
            "11", "বিহার", listOf(
                CodeOption("01", "পশ্চিম চম্পারণ"), CodeOption("08", "কিষণগঞ্জ"),
                CodeOption("09", "পূর্ণিয়া"), CodeOption("17", "সারন"),
                CodeOption("28", "পাটনা"), CodeOption("34", "গয়া")
            )
        ),
        DistrictDirectory(
            "22", "ওড়িশা/উড়িষ্যা", listOf(
                CodeOption("07", "ময়ূরভঞ্জ"), CodeOption("08", "বালেশ্বর"),
                CodeOption("12", "কটক"), CodeOption("17", "খোরধা"), CodeOption("18", "পুরী")
            )
        ),
        DistrictDirectory(
            "12", "সিকিম", listOf(
                CodeOption("01", "মাঙ্গান"), CodeOption("02", "গ্যালশিং"),
                CodeOption("03", "সোরেং"), CodeOption("04", "নামচি"),
                CodeOption("05", "গ্যাংটক"), CodeOption("06", "পাকিয়ং")
            )
        ),
        DistrictDirectory(
            "08", "দিল্লি - জাতীয় রাজধানী রাজ্যক্ষেত্র", listOf(
                CodeOption("04", "উত্তর"), CodeOption("08", "মধ্য"),
                CodeOption("09", "পশ্চিম"), CodeOption("11", "নতুন দিল্লি"),
                CodeOption("13", "দক্ষিণ")
            )
        ),
        DistrictDirectory(
            "34", "তামিলনাড়ু", listOf(
                CodeOption("01", "তিরুভাল্লুর"), CodeOption("02", "চেন্নাই"),
                CodeOption("17", "কোয়েম্বাটোর"), CodeOption("31", "মাদুরাই")
            )
        ),
        DistrictDirectory(
            "27", "মহারাষ্ট্র", listOf(
                CodeOption("24", "মুম্বাই"), CodeOption("26", "পুনে"),
                CodeOption("09", "নাগপুর")
            )
        ),
        DistrictDirectory(
            "10", "উত্তর প্রদেশ", listOf(
                CodeOption("31", "লক্ষ্ণৌ"), CodeOption("49", "প্রয়াগরাজ"),
                CodeOption("72", "বারাণসী"), CodeOption("20", "আগ্রা")
            )
        ),
        DistrictDirectory(
            "36", "আন্দামান ও নিকোবর দ্বীপপুঞ্জ", listOf(
                CodeOption("01", "নিকোবর"), CodeOption("02", "উত্তর ও মধ্য আন্দামান"),
                CodeOption("03", "দক্ষিণ আন্দামান")
            )
        )
    )

    val allStateCodes: List<CodeOption> = listOf(
        CodeOption("36", "আন্দামান ও নিকোবর দ্বীপপুঞ্জ"), CodeOption("28", "অন্ধ্র প্রদেশ"),
        CodeOption("13", "অরুণাচল প্রদেশ"), CodeOption("19", "অসম"),
        CodeOption("11", "বিহার"), CodeOption("05", "চণ্ডীগড়"),
        CodeOption("23", "ছত্তিশগড়"), CodeOption("26", "দাদরা ও নগর হাভেলি এবং দমন ও দিউ"),
        CodeOption("07", "হরিয়ানা"), CodeOption("03", "হিমাচল প্রদেশ"),
        CodeOption("01", "জম্মু ও কাশ্মীর"), CodeOption("21", "ঝাড়খণ্ড"),
        CodeOption("30", "কর্ণাটক"), CodeOption("33", "কেরালা"),
        CodeOption("02", "লাদাখ"), CodeOption("32", "লাক্ষাদ্বীপ"),
        CodeOption("24", "মধ্য প্রদেশ"), CodeOption("27", "মহারাষ্ট্র"),
        CodeOption("15", "মণিপুর"), CodeOption("18", "মেঘালয়"),
        CodeOption("16", "মিজোরাম"), CodeOption("14", "নাগাল্যান্ড"),
        CodeOption("08", "দিল্লি - জাতীয় রাজধানী রাজ্যক্ষেত্র"), CodeOption("22", "ওড়িশা/উড়িষ্যা"),
        CodeOption("35", "পুদুচেরি"), CodeOption("04", "পাঞ্জাব"),
        CodeOption("09", "রাজস্থান"), CodeOption("12", "সিকিম"),
        CodeOption("34", "তামিলনাড়ু"), CodeOption("29", "তেলেঙ্গানা"),
        CodeOption("17", "ত্রিপুরা"), CodeOption("10", "উত্তর প্রদেশ"),
        CodeOption("06", "উত্তরাখণ্ড"), CodeOption("20", "পশ্চিমবঙ্গ"),
        CodeOption("31", "গোয়া"), CodeOption("25", "গুজরাট")
    ).sortedBy { it.label }

    fun districtsForState(stateCode: String): List<CodeOption> =
        stateDistricts.firstOrNull { it.stateCode == stateCode }?.districts
            ?: listOf(CodeOption("01", "অন্যান্য জেলা (রাজ্য তালিকা অনুযায়ী)"))

    /** Computes completed age as of 01 March 2027 (Manual p.64, p.69-70). */
    fun computeAgeFromDob(dayStr: String, monthStr: String, yearStr: String): Int? {
        val year = AuthCrypto.normalizeDigits(yearStr).toIntOrNull() ?: return null
        if (year !in 1900..REF_YEAR) return null
        val month = AuthCrypto.normalizeDigits(monthStr).toIntOrNull()?.takeIf { it in 1..12 } ?: 1
        val day = AuthCrypto.normalizeDigits(dayStr).toIntOrNull()?.takeIf { it in 1..31 } ?: 1
        var age = REF_YEAR - year
        if (month > REF_MONTH || (month == REF_MONTH && day > REF_DAY)) {
            age -= 1
        }
        return age.coerceAtLeast(0)
    }

    /** Ready Reckoner 2 approximation (Manual p.172): age -> birth year (2026 baseline). */
    fun approxBirthYearFromAge(ageStr: String): String {
        val age = AuthCrypto.normalizeDigits(ageStr).toIntOrNull() ?: return ""
        return if (age in 0..120) (2026 - age).toString() else ""
    }

    /** Ready Reckoner 1 offsets (Manual p.171): convert local calendar year to approx Gregorian year. */
    fun localCalendarToGregorianYear(calendarType: String, localYearStr: String): Int? {
        val y = AuthCrypto.normalizeDigits(localYearStr).toIntOrNull() ?: return null
        return when (calendarType) {
            "বাংলা" -> y + 593
            "শাকা" -> y + 78
            "বিক্রম সম্বত" -> y - 57
            "ইসলামিক" -> (y * 0.970224 + 621.5774).toInt()
            else -> y
        }
    }

    fun formatTimestamp(ms: Long): String {
        if (ms <= 0L) return "—"
        val cal = Calendar.getInstance().apply { timeInMillis = ms }
        return "%02d/%02d/%04d %02d:%02d".format(
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }
}
