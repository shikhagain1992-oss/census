package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdMemberEntity
import com.example.data.reference.CodeDirectories
import com.example.data.security.AuthCrypto
import com.example.ui.components.ManualCheckboxRow
import com.example.ui.components.ManualCodeDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.SectionCard
import com.example.ui.components.WarningCalloutBox
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.tr
import com.example.ui.theme.TextSecondary

private fun normalizeDigitsOnly(raw: String): String =
    AuthCrypto.normalizeDigits(raw).filter { it.isDigit() }

private fun normalizeDecimal(raw: String): String {
    val norm = AuthCrypto.normalizeDigits(raw)
    var seenDot = false
    return buildString(norm.length) {
        for (ch in norm) {
            if (ch.isDigit()) append(ch)
            else if (ch == '.' && !seenDot) {
                append(ch)
                seenDot = true
            }
        }
    }
}

@Composable
internal fun Step6Q23ToQ25(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val showNonEconomic = draft.q18WorkStatusCode in listOf("2", "3", "4", "")
    val showCommute = draft.q18WorkStatusCode in listOf("1", "2", "3") &&
        draft.q19EconomicActivityCode in listOf("4", "5", "6", "7", "8")

    if (showNonEconomic) {
        SectionCard(
            title = tr(
                "প্রশ্ন ২৩: কাজ না করে থাকলে প্রধানত কোন অ-অর্থনৈতিক কাজে যুক্ত?",
                "Q23: If non-working/marginal, main non-economic activity?",
                "प्रश्न 23: मुख्य गैर-आर्थिक गतिविधि क्या है?"
            )
        ) {
            Text(
                tr(
                    "দ্রষ্টব্য: ম্যানুয়ালের পৃষ্ঠা ১২০-এর লেখায় 'সাতটি বিভাগের' উল্লেখ থাকলেও তালিকা ও পরিশিষ্ট V-তে ৬টি অপশন রয়েছে।",
                    "Note: Manual p.120 text mentions '7 categories', while the list & Appendix V have 6 options.",
                    "नोट: मैनुअल पृ. 120 के पाठ में '7 श्रेणियाँ' लिखा है, जबकि सूची व परिशिष्ट V में 6 विकल्प हैं।"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            CodeDirectories.q23NonEconomic.forEach { opt ->
                ManualRadioRow(
                    label = opt.display,
                    selected = draft.q23NonEconomicCode == opt.code,
                    onClick = { onChange(draft.copy(q23NonEconomicCode = opt.code)) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard(
            title = tr(
                "প্রশ্ন ২৪: এই ব্যক্তি কি কাজের সন্ধান করছেন বা কাজের জন্য প্রস্তুত?",
                "Q24: Is this person seeking / available for work?",
                "प्रश्न 24: क्या यह व्यक्ति काम की तलाश कर रहा है या काम के लिए उपलब्ध है?"
            )
        ) {
            CodeDirectories.q24SeekingWork.forEach { opt ->
                ManualRadioRow(
                    label = opt.display,
                    selected = draft.q24SeekingWorkCode == opt.code,
                    onClick = { onChange(draft.copy(q24SeekingWorkCode = opt.code)) }
                )
            }
        }
    }

    if (showCommute) {
        if (showNonEconomic) Spacer(Modifier.height(12.dp))
        SectionCard(
            title = tr(
                "প্রশ্ন ২৫: কর্মস্থলে যাতায়াতের দূরত্ব, সময় ও মাধ্যম কী?",
                "Q25: One-way distance, travel time & mode to workplace?",
                "प्रश्न 25: कार्यस्थल की एकतरफा दूरी, समय और यात्रा का साधन?"
            )
        ) {
            ManualOutlinedField(
                label = tr(
                    "২৫(ক). বাড়ি থেকে কর্মস্থলের একমুখী দূরত্ব কত? (কিমি)",
                    "25(a). One-way distance from residence to workplace (km)",
                    "25(क). घर से कार्यस्थल की एकतरफा दूरी (किमी)"
                ),
                value = draft.q25aDistanceKm,
                keyboardType = KeyboardType.Decimal,
                onValueChange = { onChange(draft.copy(q25aDistanceKm = normalizeDecimal(it))) }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = tr("ঘণ্টা (HH)", "Hours (HH)", "घंटे (HH)"),
                    value = draft.q25aTravelHours,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q25aTravelHours = normalizeDigitsOnly(it))) }
                )
                ManualOutlinedField(
                    label = tr("মিনিট (MM)", "Minutes (MM)", "मिनट (MM)"),
                    value = draft.q25aTravelMinutes,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q25aTravelMinutes = normalizeDigitsOnly(it))) }
                )
            }
            Spacer(Modifier.height(8.dp))
            ManualCodeDropdown(
                label = tr(
                    "২৫(খ). কর্মস্থলে যাতায়াতের প্রধান মাধ্যম কী?",
                    "25(b). Main mode of travel to workplace",
                    "25(ख). कार्यस्थल जाने का मुख्य साधन"
                ),
                selectedCode = draft.q25bTravelModeCode,
                options = CodeDirectories.q25bTravelModes,
                onSelected = { onChange(draft.copy(q25bTravelModeCode = it.code)) }
            )
        }
    }

    if (!showNonEconomic && !showCommute) {
        SectionCard(title = tr("প্রশ্ন ২৩–২৫", "Q23–Q25", "प्रश्न 23–25")) {
            WarningCalloutBox(
                tr(
                    "প্রধান কর্মী (কোড ১) এবং কৃষি/পারিবারিক শিল্পকর্ম (কোড ১–৩)-এর জন্য এই ধাপ প্রযোজ্য নয়।",
                    "Not applicable for Main Workers (1) in cultivation/agricultural labour/household industry (1–3).",
                    "मुख्य कर्मियों (1) और कृषि/घरेलू उद्योग (1–3) के लिए यह चरण लागू नहीं है।"
                )
            )
        }
    }
}

@Composable
internal fun Step7Q26ToQ29(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    SectionCard(
        title = tr(
            "প্রশ্ন ২৬: এই ব্যক্তির জন্মস্থান কোথায়?",
            "Q26: Birthplace of this person",
            "प्रश्न 26: इस व्यक्ति का जन्मस्थान कहाँ है?"
        )
    ) {
        ManualCheckboxRow(
            label = tr(
                "বর্তমান গ্রাম/শহরের বাইরে জন্মগ্রহণ করেছেন?",
                "Born outside this village/town?",
                "क्या वर्तमान गाँव/शहर के बाहर जन्म हुआ?"
            ),
            checked = draft.q26BornOutside,
            onCheckedChange = { checked ->
                onChange(
                    if (checked) draft.copy(q26BornOutside = true)
                    else draft.copy(
                        q26BornOutside = false,
                        q26BirthScope = "INDIA",
                        q26StateCode = "",
                        q26DistrictCode = "",
                        q26PlaceName = "",
                        q26CountryCode = "",
                        q26CountryOther = ""
                    )
                )
            }
        )
        if (draft.q26BornOutside) {
            ManualRadioRow(tr("ভারতের মধ্যে", "Within India", "भारत के भीतर"), draft.q26BirthScope == "INDIA", {
                onChange(draft.copy(q26BirthScope = "INDIA", q26CountryCode = "", q26CountryOther = ""))
            })
            ManualRadioRow(tr("ভারতের বাইরে", "Outside India", "भारत के बाहर"), draft.q26BirthScope == "OUTSIDE", {
                onChange(draft.copy(q26BirthScope = "OUTSIDE", q26StateCode = "", q26DistrictCode = ""))
            })
            ManualRadioRow(tr("সমুদ্রপথে জন্ম", "Born at sea", "समुद्र मार्ग में जन्म"), draft.q26BirthScope == "SEA", {
                onChange(
                    draft.copy(
                        q26BirthScope = "SEA",
                        q26StateCode = "",
                        q26DistrictCode = "",
                        q26CountryCode = "",
                        q26CountryOther = "",
                        q26PlaceName = ""
                    )
                )
            })
            if (draft.q26BirthScope == "INDIA") {
                ManualCodeDropdown(
                    label = tr("রাজ্য / কেন্দ্রশাসিত অঞ্চল", "State / UT", "राज्य / केंद्रशासित प्रदेश"),
                    selectedCode = draft.q26StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q26StateCode = it.code, q26DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = tr("জেলা", "District", "ज़िला"),
                    selectedCode = draft.q26DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q26StateCode),
                    onSelected = { onChange(draft.copy(q26DistrictCode = it.code)) }
                )
            } else if (draft.q26BirthScope == "OUTSIDE") {
                ManualCodeDropdown(
                    label = tr("দেশের নাম", "Country", "देश का नाम"),
                    selectedCode = draft.q26CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = {
                        onChange(
                            draft.copy(
                                q26CountryCode = it.code,
                                q26CountryOther = if (it.code == "99") draft.q26CountryOther else ""
                            )
                        )
                    }
                )
                if (draft.q26CountryCode == "99") {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = AppStrings.otherCountryLabel(),
                        value = draft.q26CountryOther,
                        onValueChange = { onChange(draft.copy(q26CountryOther = it)) }
                    )
                }
            }
            if (draft.q26BirthScope != "SEA") {
                Spacer(Modifier.height(6.dp))
                ManualOutlinedField(
                    label = tr("গ্রাম / শহরের নাম", "Village / Town name", "गाँव / शहर का नाम"),
                    value = draft.q26PlaceName,
                    onValueChange = { onChange(draft.copy(q26PlaceName = it)) }
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ২৭–২৯: পূর্ববর্তী বাসস্থান ও স্থানান্তরের বিবরণ কী?",
            "Q27–Q29: Previous residence & migration details",
            "प्रश्न 27–29: पिछला निवास और प्रवासन विवरण"
        )
    ) {
        ManualCheckboxRow(
            label = tr(
                "অন্য স্থান থেকে এখানে এসে বসবাস করছেন?",
                "Moved here from another place?",
                "क्या किसी अन्य स्थान से यहाँ आए हैं?"
            ),
            checked = draft.q27CameFromOutside,
            onCheckedChange = { checked ->
                onChange(
                    if (checked) draft.copy(q27CameFromOutside = true)
                    else draft.copy(
                        q27CameFromOutside = false,
                        q27aScope = "INDIA",
                        q27aStateCode = "",
                        q27aDistrictCode = "",
                        q27aPlaceName = "",
                        q27aCountryCode = "",
                        q27aCountryOther = "",
                        q27bRuralUrbanCode = "",
                        q28MigrationReasonCode = "",
                        q29DurationYears = ""
                    )
                )
            }
        )
        if (draft.q27CameFromOutside) {
            ManualRadioRow(tr("ভারতের মধ্যে", "Within India", "भारत के भीतर"), draft.q27aScope != "OUTSIDE", {
                onChange(draft.copy(q27aScope = "INDIA", q27aCountryCode = "", q27aCountryOther = ""))
            })
            ManualRadioRow(tr("ভারতের বাইরে", "Outside India", "भारत के बाहर"), draft.q27aScope == "OUTSIDE", {
                onChange(draft.copy(q27aScope = "OUTSIDE", q27aStateCode = "", q27aDistrictCode = ""))
            })
            if (draft.q27aScope != "OUTSIDE") {
                ManualCodeDropdown(
                    label = tr("২৭(ক) পূর্ববর্তী রাজ্য", "27(a) Previous State / UT", "27(क) पिछला राज्य"),
                    selectedCode = draft.q27aStateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q27aStateCode = it.code, q27aDistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = tr("জেলা", "District", "ज़िला"),
                    selectedCode = draft.q27aDistrictCode,
                    options = CodeDirectories.districtsForState(draft.q27aStateCode),
                    onSelected = { onChange(draft.copy(q27aDistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = tr("২৭(ক) পূর্ববর্তী দেশ", "27(a) Previous Country", "27(क) पिछला देश"),
                    selectedCode = draft.q27aCountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = {
                        onChange(
                            draft.copy(
                                q27aCountryCode = it.code,
                                q27aCountryOther = if (it.code == "99") draft.q27aCountryOther else ""
                            )
                        )
                    }
                )
                if (draft.q27aCountryCode == "99") {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = AppStrings.otherCountryLabel(),
                        value = draft.q27aCountryOther,
                        onValueChange = { onChange(draft.copy(q27aCountryOther = it)) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr("পূর্ববর্তী গ্রাম / শহরের নাম", "Previous village / town name", "पिछले गाँव / शहर का नाम"),
                value = draft.q27aPlaceName,
                onValueChange = { onChange(draft.copy(q27aPlaceName = it)) }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                tr("২৭(খ) পূর্ববর্তী বাসস্থানটি গ্রাম না শহর?", "27(b) Was previous residence Rural or Urban?", "27(ख) पिछला निवास ग्रामीण था या शहरी?"),
                style = MaterialTheme.typography.bodySmall
            )
            CodeDirectories.q27bRuralUrban.forEach { opt ->
                ManualRadioRow(opt.display, draft.q27bRuralUrbanCode == opt.code, {
                    onChange(draft.copy(q27bRuralUrbanCode = opt.code))
                })
            }
            Spacer(Modifier.height(6.dp))
            ManualCodeDropdown(
                label = tr(
                    "প্রশ্ন ২৮: এই স্থানে স্থানান্তরের প্রধান কারণ কী? (কোড ১–৮)",
                    "Q28: Reason for migration? (Codes 1–8)",
                    "प्रश्न 28: प्रवासन का मुख्य कारण? (कोड 1–8)"
                ),
                selectedCode = draft.q28MigrationReasonCode,
                options = CodeDirectories.q28MigrationReasons,
                onSelected = { onChange(draft.copy(q28MigrationReasonCode = it.code)) }
            )
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr(
                    "প্রশ্ন ২৯: বর্তমান স্থানে কত বছর ধরে বসবাস করছেন? (০–৯৯)",
                    "Q29: Duration of stay here (years, 0–99)",
                    "प्रश्न 29: इस स्थान पर निवास की अवधि (वर्ष, 0–99)"
                ),
                value = draft.q29DurationYears,
                keyboardType = KeyboardType.Number,
                maxLength = 2,
                onValueChange = { onChange(draft.copy(q29DurationYears = normalizeDigitsOnly(it))) }
            )
        }
    }
}

@Composable
internal fun Step8Q30(
    draft: HouseholdMemberEntity,
    headMember: HouseholdMemberEntity?,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    SectionCard(
        title = tr(
            "প্রশ্ন ৩০: এই ব্যক্তির স্থায়ী বাসস্থানের ঠিকানা কী?",
            "Q30: Permanent residence address of this person",
            "प्रश्न 30: इस व्यक्ति का स्थायी निवास पता क्या है?"
        )
    ) {
        ManualCheckboxRow(
            label = tr("বর্তমান ঠিকানার মতোই", "Same as current address", "वर्तमान पते के समान"),
            checked = draft.q30SameAsCurrent,
            onCheckedChange = { checked ->
                onChange(
                    draft.copy(
                        q30SameAsCurrent = checked,
                        q30SameAsHead = if (checked) false else draft.q30SameAsHead
                    )
                )
            }
        )
        if (headMember != null && headMember.memberId != draft.memberId) {
            ManualCheckboxRow(
                label = "${tr("পরিবার প্রধানের স্থায়ী ঠিকানার মতোই", "Same as Head's permanent address", "परिवार के मुखिया के स्थायी पते के समान")} (${headMember.q1Name})",
                checked = draft.q30SameAsHead,
                onCheckedChange = { checked ->
                    onChange(
                        if (checked) {
                            draft.copy(
                                q30SameAsCurrent = false,
                                q30SameAsHead = true,
                                q30OutsideIndia = headMember.q30OutsideIndia,
                                q30StateCode = headMember.q30StateCode,
                                q30DistrictCode = headMember.q30DistrictCode,
                                q30PlaceName = headMember.q30PlaceName,
                                q30HouseLocality = headMember.q30HouseLocality,
                                q30CountryCode = headMember.q30CountryCode,
                                q30CountryOther = headMember.q30CountryOther
                            )
                        } else {
                            draft.copy(q30SameAsHead = false)
                        }
                    )
                }
            )
        }
        // Per Manual p.137: when either checkbox is ticked, no extra address entry is needed
        if (draft.q30SameAsHead) {
            Spacer(Modifier.height(6.dp))
            WarningCalloutBox(
                tr(
                    "পরিবার প্রধানের স্থায়ী ঠিকানার মতোই সংরক্ষিত হবে — আলাদাভাবে ঠিকানা লেখার প্রয়োজন নেই (ম্যানুয়াল পৃ. ১৩৭)।",
                    "Saved as same as Head's permanent address — no separate entry required (Manual p.137).",
                    "मुखिया के स्थायी पते के समान सुरक्षित किया जाएगा — अलग से लिखने की आवश्यकता नहीं (मैनुअल पृ. 137)।"
                )
            )
        } else if (!draft.q30SameAsCurrent) {
            Spacer(Modifier.height(6.dp))
            ManualCheckboxRow(
                label = tr("ভারতের বাইরে অবস্থিত", "Located outside India", "भारत के बाहर स्थित"),
                checked = draft.q30OutsideIndia,
                onCheckedChange = { outside ->
                    onChange(
                        if (outside) draft.copy(
                            q30OutsideIndia = true,
                            q30StateCode = "",
                            q30DistrictCode = ""
                        ) else draft.copy(
                            q30OutsideIndia = false,
                            q30CountryCode = "",
                            q30CountryOther = ""
                        )
                    )
                }
            )
            if (!draft.q30OutsideIndia) {
                ManualCodeDropdown(
                    label = tr("রাজ্য / কেন্দ্রশাসিত অঞ্চল", "State / UT", "राज्य / केंद्रशासित प्रदेश"),
                    selectedCode = draft.q30StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q30StateCode = it.code, q30DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = tr("জেলা", "District", "ज़िला"),
                    selectedCode = draft.q30DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q30StateCode),
                    onSelected = { onChange(draft.copy(q30DistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = tr("দেশ", "Country", "देश"),
                    selectedCode = draft.q30CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = {
                        onChange(
                            draft.copy(
                                q30CountryCode = it.code,
                                q30CountryOther = if (it.code == "99") draft.q30CountryOther else ""
                            )
                        )
                    }
                )
                if (draft.q30CountryCode == "99") {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = AppStrings.otherCountryLabel(),
                        value = draft.q30CountryOther,
                        onValueChange = { onChange(draft.copy(q30CountryOther = it)) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr("গ্রাম / শহরের নাম", "Village / Town name", "गाँव / शहर का नाम"),
                value = draft.q30PlaceName,
                onValueChange = { onChange(draft.copy(q30PlaceName = it)) }
            )
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr("বাড়ি নং / পাড়া / এলাকা", "House No. / Locality", "मकान नं. / मोहल्ला / क्षेत्र"),
                value = draft.q30HouseLocality,
                onValueChange = { onChange(draft.copy(q30HouseLocality = it)) }
            )
        }
    }
}

@Composable
internal fun Step9Q31ToQ33(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val everMarriedFemale = draft.q3GenderCode == "2" && draft.q5MaritalStatusCode in listOf("2", "3", "4", "5")
    val currentlyMarriedFemale = draft.q3GenderCode == "2" && draft.q5MaritalStatusCode == "2"

    SectionCard(
        title = tr(
            "প্রশ্ন ৩১–৩৩: প্রজনন সংক্রান্ত তথ্য",
            "Q31–Q33: Fertility Details",
            "प्रश्न 31–33: प्रजनन विवरण"
        )
    ) {
        if (!everMarriedFemale) {
            WarningCalloutBox(
                tr(
                    "প্রশ্ন ৩১–৩৩ কেবলমাত্র বিবাহিত / বিধবা / পৃথক / বিবাহবিচ্ছিন্ন মহিলাদের জন্য প্রযোজ্য।",
                    "Q31–Q33 apply only to ever-married females (currently married / widowed / separated / divorced).",
                    "प्रश्न 31–33 केवल विवाहित / विधवा / अलग / तलाकशुदा महिलाओं के लिए लागू हैं।"
                )
            )
        } else {
            Text(
                tr("প্রশ্ন ৩১: বর্তমানে জীবিত থাকা সন্তানের মোট সংখ্যা কত?", "Q31: Number of children surviving at present?", "प्रश्न 31: वर्तमान में जीवित बच्चों की संख्या?"),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                tr(
                    "বর্তমানে এই পরিবারে থাকছে না এমন জীবিত কন্যা ও পুত্রকেও অন্তর্ভুক্ত করুন। দত্তক সন্তান বা স্বামীর পূর্ববর্তী বিবাহের সন্তান অন্তর্ভুক্ত হবে না (পৃ. ১৩৮)।",
                    "Include surviving daughters/sons living elsewhere; exclude adopted or husband's previous-marriage children (p.138).",
                    "बाहर रह रहे जीवित बच्चों को शामिल करें; गोद लिए बच्चे शामिल न करें (पृ. 138)।"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = tr("কন্যা", "Daughters", "पुत्री"),
                    value = draft.q31SurvivingDaughters,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q31SurvivingDaughters = normalizeDigitsOnly(it))) }
                )
                ManualOutlinedField(
                    label = tr("পুত্র", "Sons", "पुत्र"),
                    value = draft.q31SurvivingSons,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q31SurvivingSons = normalizeDigitsOnly(it))) }
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                tr(
                    "প্রশ্ন ৩২: কতজন সন্তান জীবিত অবস্থায় জন্মগ্রহণ করেছে তার সংখ্যা কত? (প্রশ্ন ৩১-এর সমান বা বেশি)",
                    "Q32: Total children ever born alive? (Must be ≥ Q31)",
                    "प्रश्न 32: कुल कितने बच्चे जीवित पैदा हुए? (प्रश्न 31 के बराबर या अधिक)"
                ),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                tr(
                    "জীবিত ও পরে মারা যাওয়া সন্তানসহ মোট জীবিত জন্ম লিখুন। মৃত প্রসব (Stillbirth) অন্তর্ভুক্ত নয় (পৃ. ১৩৯)।",
                    "Include children born alive who later died. Exclude stillbirths (p.139).",
                    "जीवित जन्म के बाद मृत बच्चों को शामिल करें; मृत जन्म शामिल नहीं (पृ. 139)।"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = tr("কন্যা", "Daughters", "पुत्री"),
                    value = draft.q32EverBornDaughters,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q32EverBornDaughters = normalizeDigitsOnly(it))) }
                )
                ManualOutlinedField(
                    label = tr("পুত্র", "Sons", "पुत्र"),
                    value = draft.q32EverBornSons,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q32EverBornSons = normalizeDigitsOnly(it))) }
                )
            }
            if (currentlyMarriedFemale) {
                Spacer(Modifier.height(12.dp))
                Text(
                    tr(
                        "প্রশ্ন ৩৩: গত এক বছরে (১ মার্চ ২০২৬ – ২৮ ফেব্রুয়ারি ২০২৭) কোনো জীবিত সন্তান জন্মগ্রহণ করেছে কি?",
                        "Q33: Any child born alive during last one year (1 Mar 2026 – 28 Feb 2027)?",
                        "प्रश्न 33: पिछले एक वर्ष (1 मार्च 2026 – 28 फ़रवरी 2027) में कोई जीवित शिशु जन्मा?"
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManualOutlinedField(
                        label = tr("কন্যা", "Daughters", "पुत्री"),
                        value = draft.q33LastYearDaughters,
                        keyboardType = KeyboardType.Number,
                        maxLength = 2,
                        modifier = Modifier.weight(1f),
                        onValueChange = { onChange(draft.copy(q33LastYearDaughters = normalizeDigitsOnly(it))) }
                    )
                    ManualOutlinedField(
                        label = tr("পুত্র", "Sons", "पुत्र"),
                        value = draft.q33LastYearSons,
                        keyboardType = KeyboardType.Number,
                        maxLength = 2,
                        modifier = Modifier.weight(1f),
                        onValueChange = { onChange(draft.copy(q33LastYearSons = normalizeDigitsOnly(it))) }
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
                WarningCalloutBox(
                    tr(
                        "প্রশ্ন ৩৩ কেবলমাত্র বর্তমানে বিবাহিত মহিলাদের জন্য প্রযোজ্য।",
                        "Q33 applies only to currently married women.",
                        "प्रश्न 33 केवल वर्तमान में विवाहित महिलाओं के लिए लागू है।"
                    )
                )
            }
        }
    }
}

@Composable
internal fun Step10Q34ToQ36(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    SectionCard(
        title = tr(
            "প্রশ্ন ৩৪: এই ব্যক্তি কি কোভিড-১৯ টিকা নিয়েছেন?",
            "Q34: Has this person received COVID-19 vaccination?",
            "प्रश्न 34: क्या इस व्यक्ति ने कोविड-19 का टीका लगवाया है?"
        )
    ) {
        ManualRadioRow(AppStrings.yes(), draft.q34CovidVaccinated == "হ্যাঁ", {
            onChange(draft.copy(q34CovidVaccinated = "হ্যাঁ"))
        })
        ManualRadioRow(AppStrings.no(), draft.q34CovidVaccinated == "না", {
            onChange(
                draft.copy(
                    q34CovidVaccinated = "না",
                    q34VaccScope = "INDIA",
                    q34StateCode = "",
                    q34DistrictCode = "",
                    q34CountryCode = "",
                    q34CountryOther = ""
                )
            )
        })
        if (draft.q34CovidVaccinated == "হ্যাঁ") {
            ManualRadioRow(tr("ভারতের মধ্যে", "Within India", "भारत के भीतर"), draft.q34VaccScope != "OUTSIDE", {
                onChange(draft.copy(q34VaccScope = "INDIA", q34CountryCode = "", q34CountryOther = ""))
            })
            ManualRadioRow(tr("ভারতের বাইরে", "Outside India", "भारत के बाहर"), draft.q34VaccScope == "OUTSIDE", {
                onChange(draft.copy(q34VaccScope = "OUTSIDE", q34StateCode = "", q34DistrictCode = ""))
            })
            if (draft.q34VaccScope != "OUTSIDE") {
                ManualCodeDropdown(
                    label = tr("টিকা গ্রহণের রাজ্য", "Vaccination State / UT", "टीकाकरण का राज्य"),
                    selectedCode = draft.q34StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q34StateCode = it.code, q34DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = tr("জেলা", "District", "ज़िला"),
                    selectedCode = draft.q34DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q34StateCode),
                    onSelected = { onChange(draft.copy(q34DistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = tr("দেশ", "Country", "देश"),
                    selectedCode = draft.q34CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = {
                        onChange(
                            draft.copy(
                                q34CountryCode = it.code,
                                q34CountryOther = if (it.code == "99") draft.q34CountryOther else ""
                            )
                        )
                    }
                )
                if (draft.q34CountryCode == "99") {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = AppStrings.otherCountryLabel(),
                        value = draft.q34CountryOther,
                        onValueChange = { onChange(draft.copy(q34CountryOther = it)) }
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ৩৫: এই ব্যক্তির কতটি সক্রিয় ব্যাঙ্ক অ্যাকাউন্ট রয়েছে?",
            "Q35: How many active bank accounts does this person have?",
            "प्रश्न 35: इस व्यक्ति के कितने सक्रिय बैंक खाते हैं?"
        )
    ) {
        ManualOutlinedField(
            label = tr("সক্রিয় ব্যাঙ্ক অ্যাকাউন্টের সংখ্যা (০ বা তার বেশি)", "Number of active bank accounts (0+)", "सक्रिय बैंक खातों की संख्या (0 या अधिक)"),
            value = draft.q35BankAccounts,
            keyboardType = KeyboardType.Number,
            maxLength = 2,
            onValueChange = { onChange(draft.copy(q35BankAccounts = normalizeDigitsOnly(it))) }
        )
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ৩৬: এই ব্যক্তির কি নিজস্ব মোবাইল নম্বর আছে?",
            "Q36: Does this person have a mobile number?",
            "प्रश्न 36: क्या इस व्यक्ति के पास मोबाइल नंबर है?"
        )
    ) {
        ManualRadioRow(tr("হ্যাঁ (মোবাইল আছে)", "Yes (Has mobile)", "हाँ (मोबाइल है)"), draft.q36HasMobile == "হ্যাঁ", {
            onChange(draft.copy(q36HasMobile = "হ্যাঁ"))
        })
        ManualRadioRow(AppStrings.no(), draft.q36HasMobile == "না", {
            onChange(draft.copy(q36HasMobile = "না", q36MobileNumber = ""))
        })
        if (draft.q36HasMobile == "হ্যাঁ") {
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr("১০ সংখ্যার মোবাইল নম্বর (ট্রেনিং নম্বর)", "10-digit mobile number (Training)", "10 अंकों का मोबाइल नंबर (प्रशिक्षण)"),
                value = draft.q36MobileNumber,
                keyboardType = KeyboardType.Phone,
                maxLength = 10,
                onValueChange = { onChange(draft.copy(q36MobileNumber = normalizeDigitsOnly(it))) }
            )
        }
    }
}

@Composable
internal fun Step11Q37ToQ40(
    draft: HouseholdMemberEntity,
    ageYears: Int?,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val voterEligible = ageYears == null || ageYears >= 18
    val dlEligible = ageYears == null || ageYears >= 16

    SectionCard(
        title = tr(
            "প্রশ্ন ৩৭–৪০: পরিচয়পত্র সংক্রান্ত তথ্য (ঐচ্ছিক)",
            "Q37–Q40: Identity Document Details (Optional)",
            "प्रश्न 37–40: पहचान पत्र विवरण (वैकल्पिक)"
        )
    ) {
        WarningCalloutBox(
            tr(
                "ম্যানুয়াল নোট (পৃ.১৪৩–১৪৪): স্ক্রিনশটে Q37–Q40 চেকবক্স হিসেবে দেখানো হয়েছে এবং টেক্সটে Q37–Q39 এর জন্য নম্বর ইনপুট ও Q40 এর জন্য শুধু চেকবক্স উল্লেখ আছে। এই সিমুলেটরে ট্রেনিং-এর জন্য কেবল নকল/কাল্পনিক নম্বর ব্যবহার করুন।",
                "Manual note (p.143–144): Use dummy/training numbers only in this simulator. Q37–Q39 accept numbers; Q40 is checkbox-only.",
                "मैनुअल नोट (पृ. 143–144): इस सिम्युलेटर में केवल डमी/प्रशिक्षण नंबर उपयोग करें।"
            )
        )
        Spacer(Modifier.height(8.dp))

        ManualCheckboxRow(
            label = tr("প্রশ্ন ৩৭: এই ব্যক্তির কি আধার নম্বর আছে? (১২ সংখ্যা)", "Q37: Has Aadhaar number? (12 digits)", "प्रश्न 37: क्या आधार नंबर है? (12 अंक)"),
            checked = draft.q37HasAadhaar,
            onCheckedChange = { onChange(draft.copy(q37HasAadhaar = it, q37AadhaarNumber = if (!it) "" else draft.q37AadhaarNumber)) }
        )
        if (draft.q37HasAadhaar) {
            ManualOutlinedField(
                label = tr("আধার নম্বর (১২ সংখ্যার ট্রেনিং নম্বর)", "Aadhaar Number (12-digit training)", "आधार नंबर (12 अंकों का प्रशिक्षण)"),
                value = draft.q37AadhaarNumber,
                keyboardType = KeyboardType.Number,
                maxLength = 12,
                onValueChange = { onChange(draft.copy(q37AadhaarNumber = normalizeDigitsOnly(it))) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = tr("প্রশ্ন ৩৮: এই ব্যক্তির কি ভোটার আইডি কার্ড (EPIC) আছে? (বয়স ≥ ১৮)", "Q38: Has Voter ID (EPIC)? (Age ≥ 18)", "प्रश्न 38: क्या वोटर आईडी (EPIC) है? (आयु ≥ 18)"),
            checked = draft.q38HasVoterId && voterEligible,
            enabled = voterEligible,
            onCheckedChange = { onChange(draft.copy(q38HasVoterId = it, q38VoterIdNumber = if (!it) "" else draft.q38VoterIdNumber)) }
        )
        if (!voterEligible) {
            Text(
                tr("বয়স ১৮ বছরের কম হওয়ায় ভোটার আইডি প্রযোজ্য নয়।", "Voter ID is not applicable for age below 18.", "18 वर्ष से कम आयु के लिए वोटर आईडी लागू नहीं है।"),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        } else if (draft.q38HasVoterId) {
            ManualOutlinedField(
                label = tr("ভোটার আইডি নম্বর (EPIC)", "Voter ID Number (EPIC)", "वोटर आईडी नंबर (EPIC)"),
                value = draft.q38VoterIdNumber,
                maxLength = 16,
                onValueChange = { onChange(draft.copy(q38VoterIdNumber = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '/' })) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = tr("প্রশ্ন ৩৯: এই ব্যক্তির কি পাসপোর্ট আছে? (১টি অক্ষর + ৭টি সংখ্যা)", "Q39: Has Indian Passport? (1 letter + 7 digits)", "प्रश्न 39: क्या भारतीय पासपोर्ट है? (1 अक्षर + 7 अंक)"),
            checked = draft.q39HasPassport,
            onCheckedChange = { onChange(draft.copy(q39HasPassport = it, q39PassportNumber = if (!it) "" else draft.q39PassportNumber)) }
        )
        if (draft.q39HasPassport) {
            ManualOutlinedField(
                label = tr("পাসপোর্ট নম্বর (যেমন: A1234567)", "Passport Number (e.g. A1234567)", "पासपोर्ट नंबर (जैसे A1234567)"),
                value = draft.q39PassportNumber,
                maxLength = 8,
                onValueChange = { onChange(draft.copy(q39PassportNumber = it.uppercase().filter { c -> c.isLetterOrDigit() })) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = tr("প্রশ্ন ৪০: এই ব্যক্তির কি ড্রাইভিং লাইসেন্স আছে? (বয়স ≥ ১৬, শুধুমাত্র চেকবক্স)", "Q40: Has Driving Licence? (Age ≥ 16, checkbox only)", "प्रश्न 40: क्या ड्राइविंग लाइसेंस है? (आयु ≥ 16, केवल चेकबॉक्स)"),
            checked = draft.q40HasDrivingLicense && dlEligible,
            enabled = dlEligible,
            onCheckedChange = { onChange(draft.copy(q40HasDrivingLicense = it)) }
        )
        if (!dlEligible) {
            Text(
                tr("বয়স ১৬ বছরের কম হওয়ায় ড্রাইভিং লাইসেন্স প্রযোজ্য নয়।", "Driving Licence is not applicable for age below 16.", "16 वर्ष से कम आयु के लिए ड्राइविंग लाइसेंस लागू नहीं है।"),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
