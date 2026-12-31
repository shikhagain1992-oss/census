package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

enum class AppLang(val label: String) {
    BN("বাংলা"),
    EN("English"),
    HI("हिन्दी");

    companion object {
        fun fromLabel(raw: String?): AppLang = when (raw?.trim()) {
            "English", "EN", "en" -> EN
            "हिन्दी", "HI", "hi" -> HI
            else -> BN
        }
    }
}

val LocalAppLanguage = compositionLocalOf { AppLang.BN }

@Composable
fun tr(bn: String, en: String, hi: String): String = when (LocalAppLanguage.current) {
    AppLang.BN -> bn
    AppLang.EN -> en
    AppLang.HI -> hi
}

fun trLang(lang: AppLang, bn: String, en: String, hi: String): String = when (lang) {
    AppLang.BN -> bn
    AppLang.EN -> en
    AppLang.HI -> hi
}

object AppStrings {
    @Composable
    fun appHeaderTitle() = tr(
        "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
        "Population Enumeration Training - 2027",
        "जनसंख्या गणना प्रशिक्षण - 2027"
    )

    @Composable
    fun simBanner() = tr(
        "প্রশিক্ষণ অ্যাপ • সরকারি নয়",
        "Training Simulator • Not Official Govt. App",
        "प्रशिक्षण ऐप • सरकारी नहीं"
    )

    @Composable
    fun footerLine() = tr(
        "স্বাধীন ট্রেনিং সিমুলেটর • কোনো সরকারি সার্ভারের সাথে সংযুক্ত নয়",
        "Independent Training Simulator • Not connected to any govt. server",
        "स्वतंत्र प्रशिक्षण सिम्युलेटर • किसी सरकारी सर्वर से जुड़ा नहीं"
    )

    @Composable
    fun confidentialBadge() = tr(
        "পূরণ করার পর গোপনীয় (ট্রেনিং রেকর্ড)",
        "Confidential when filled (Training Record)",
        "भरने के बाद गोपनीय (प्रशिक्षण रिकॉर्ड)"
    )

    @Composable
    fun previous() = tr("পিছিয়ে যান", "Previous", "पीछे जाएं")

    @Composable
    fun directJump() = tr("সরাসরি যান", "Direct Jump", "सीधे जाएं")

    @Composable
    fun next() = tr("এগিয়ে যান", "Next", "आगे बढ़ें")

    @Composable
    fun save() = tr("সেভ করুন", "Save", "सेव करें")

    @Composable
    fun cancel() = tr("বাতিল করুন", "Cancel", "रद्द करें")

    @Composable
    fun clear() = tr("মুছে ফেলুন", "Clear", "साफ़ करें")

    @Composable
    fun close() = tr("বন্ধ করুন", "Close", "बंद करें")

    @Composable
    fun yes() = tr("হ্যাঁ", "Yes", "हाँ")

    @Composable
    fun no() = tr("না", "No", "नहीं")

    @Composable
    fun selectPlaceholder() = tr("বেছে নিন", "Select", "चुनें")

    @Composable
    fun searchPlaceholder() = tr("খুঁজুন...", "Search...", "खोजें...")

    @Composable
    fun viewSummary() = tr("সারাংশ দেখুন", "View Summary", "सारांश देखें")

    @Composable
    fun otherCountryLabel() = tr(
        "অন্য দেশের নাম উল্লেখ করুন",
        "Specify other country name",
        "अन्य देश का नाम लिखें"
    )

    @Composable
    fun stepSubtitle(step: Int): String = when (step) {
        0 -> tr(
            "প্রশ্ন ৭–৯: স্বামী/স্ত্রী, জাতীয়তা ও ধর্ম",
            "Q7–Q9: Spouse, Nationality & Religion",
            "प्रश्न 7–9: जीवनसाथी, राष्ट्रीयता और धर्म"
        )
        1 -> tr(
            "প্রশ্ন ১০: তফশীলি জাতি (SC), উপজাতি (ST) ও জাতি",
            "Q10: SC, ST & Caste",
            "प्रश्न 10: अनुसूचित जाति (SC), जनजाति (ST) और जाति"
        )
        2 -> tr(
            "প্রশ্ন ১১–১২: পিতা ও মাতার বিবরণ",
            "Q11–Q12: Father & Mother Details",
            "प्रश्न 11–12: पिता और माता का विवरण"
        )
        3 -> tr(
            "প্রশ্ন ১৩–১৪: প্রতিবন্ধকতা ও ভাষা",
            "Q13–Q14: Disability & Languages",
            "प्रश्न 13–14: दिव्यांगता और भाषाएँ"
        )
        4 -> tr(
            "প্রশ্ন ১৫–১৭: সাক্ষরতা ও শিক্ষা",
            "Q15–Q17: Literacy & Education",
            "प्रश्न 15–17: साक्षरता और शिक्षा"
        )
        5 -> tr(
            "প্রশ্ন ১৮–২২: অর্থনৈতিক কাজ, পেশা ও শিল্প",
            "Q18–Q22: Economic Activity, Occupation & Industry",
            "प्रश्न 18–22: आर्थिक गतिविधि, व्यवसाय और उद्योग"
        )
        6 -> tr(
            "প্রশ্ন ২৩–২৫: অ-অর্থনৈতিক কাজ ও কর্মস্থলে যাতায়াত",
            "Q23–Q25: Non-economic Activity & Commute",
            "प्रश्न 23–25: गैर-आर्थिक कार्य और यात्रा"
        )
        7 -> tr(
            "প্রশ্ন ২৬–২৯: জন্মস্থান ও স্থানান্তর",
            "Q26–Q29: Birthplace & Migration",
            "प्रश्न 26–29: जन्मस्थान और प्रवासन"
        )
        8 -> tr(
            "প্রশ্ন ৩০: স্থায়ী বাসস্থানের ঠিকানা",
            "Q30: Permanent Residence Address",
            "प्रश्न 30: स्थायी निवास का पता"
        )
        9 -> tr(
            "প্রশ্ন ৩১–৩৩: প্রজনন সংক্রান্ত তথ্য",
            "Q31–Q33: Fertility Details",
            "प्रश्न 31–33: प्रजनन विवरण"
        )
        10 -> tr(
            "প্রশ্ন ৩৪–৩৬: কোভিড-১৯ টিকা, ব্যাঙ্ক ও মোবাইল",
            "Q34–Q36: COVID-19 Vaccine, Bank & Mobile",
            "प्रश्न 34–36: कोविड-19 टीका, बैंक और मोबाइल"
        )
        else -> tr(
            "প্রশ্ন ৩৭–৪০: পরিচয়পত্র সংক্রান্ত তথ্য",
            "Q37–Q40: Identity Document Details",
            "प्रश्न 37–40: पहचान पत्र विवरण"
        )
    }

    @Composable
    fun revisionalEventLabel(eventType: String): String = when (eventType) {
        "DEATH" -> tr("মৃত্যু", "Death", "मृत्यु")
        "BIRTH" -> tr("নতুন জন্ম", "New Birth", "नया जन्म")
        "GUEST" -> tr("নতুন অতিথি", "New Guest", "नया अतिथि")
        "NEW_HH" -> tr("নতুন পরিবার", "New Household", "नया परिवार")
        "MISSED_HH" -> tr("বাদ পড়া পরিবার/সদস্য", "Missed Household/Member", "छूटा परिवार/सदस्य")
        "BIRTH_OR_GUEST" -> tr("জন্ম / অতিথি / সংযোজন", "Birth / Guest / Addition", "जन्म / अतिथि / जोड़")
        else -> eventType
    }

    @Composable
    fun householdStatusLabel(status: String): String = when (status) {
        "VERIFIED" -> tr("যাচাইকৃত", "Verified", "सत्यापित")
        "SYNCED" -> tr("সিঙ্কড", "Synced", "सिंक किया गया")
        "COMPLETE" -> tr("সম্পূর্ণ", "Complete", "पूर्ण")
        else -> tr("অসম্পূর্ণ", "Incomplete", "अपूर्ण")
    }
}
