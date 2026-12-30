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
import com.example.ui.theme.TextSecondary

@Composable
internal fun Step6Q23ToQ25(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val showNonEconomic = draft.q18WorkStatusCode in listOf("2", "3", "4", "")
    val showCommute = draft.q18WorkStatusCode in listOf("1", "2", "3") &&
        draft.q19EconomicActivityCode in listOf("4", "5", "6", "7", "8")

    if (showNonEconomic) {
        SectionCard(title = "প্রশ্ন ২৩: কাজ না করে থাকলে প্রধানত কোন অ-অর্থনৈতিক কাজে যুক্ত?") {
            Text(
                "দ্রষ্টব্য: ম্যানুয়ালের পৃষ্ঠা ১২০-এর লেখায় 'সাতটি বিভাগের' উল্লেখ থাকলেও তালিকা ও পরিশিষ্ট V-তে ৬টি অপশন রয়েছে।",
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
        SectionCard(title = "প্রশ্ন ২৪: এই ব্যক্তি কি কাজের সন্ধান করছেন বা কাজের জন্য প্রস্তুত?") {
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
        SectionCard(title = "প্রশ্ন ২৫: কর্মস্থলে যাতায়াতের দূরত্ব, সময় ও মাধ্যম কী?") {
            ManualOutlinedField(
                label = "২৫(ক). বাড়ি থেকে কর্মস্থলের একমুখী দূরত্ব কত? (কিমি)",
                value = draft.q25aDistanceKm,
                keyboardType = KeyboardType.Number,
                onValueChange = { onChange(draft.copy(q25aDistanceKm = it)) }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = "ঘণ্টা (HH)",
                    value = draft.q25aTravelHours,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q25aTravelHours = it)) }
                )
                ManualOutlinedField(
                    label = "মিনিট (MM)",
                    value = draft.q25aTravelMinutes,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q25aTravelMinutes = it)) }
                )
            }
            Spacer(Modifier.height(8.dp))
            ManualCodeDropdown(
                label = "২৫(খ). কর্মস্থলে যাতায়াতের প্রধান মাধ্যম কী?",
                selectedCode = draft.q25bTravelModeCode,
                options = CodeDirectories.q25bTravelModes,
                onSelected = { onChange(draft.copy(q25bTravelModeCode = it.code)) }
            )
        }
    }

    if (!showNonEconomic && !showCommute) {
        SectionCard(title = "প্রশ্ন ২৩–২৫") {
            WarningCalloutBox("প্রধান কর্মী (কোড ১) এবং কৃষি/পারিবারিক শিল্পকর্ম (কোড ১–৩)-এর জন্য এই ধাপ প্রযোজ্য নয়।")
        }
    }
}

@Composable
internal fun Step7Q26ToQ29(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    SectionCard(title = "প্রশ্ন ২৬: এই ব্যক্তির জন্মস্থান কোথায়?") {
        ManualCheckboxRow(
            label = "বর্তমান গ্রাম/শহরের বাইরে জন্মগ্রহণ করেছেন?",
            checked = draft.q26BornOutside,
            onCheckedChange = { onChange(draft.copy(q26BornOutside = it)) }
        )
        if (draft.q26BornOutside) {
            ManualRadioRow("ভারতের মধ্যে", draft.q26BirthScope == "INDIA", {
                onChange(draft.copy(q26BirthScope = "INDIA", q26CountryCode = "", q26CountryOther = ""))
            })
            ManualRadioRow("ভারতের বাইরে", draft.q26BirthScope == "OUTSIDE", {
                onChange(draft.copy(q26BirthScope = "OUTSIDE", q26StateCode = "", q26DistrictCode = ""))
            })
            ManualRadioRow("সমুদ্রপথে জন্ম", draft.q26BirthScope == "SEA", {
                onChange(draft.copy(q26BirthScope = "SEA", q26StateCode = "", q26DistrictCode = "", q26CountryCode = ""))
            })
            if (draft.q26BirthScope == "INDIA") {
                ManualCodeDropdown(
                    label = "রাজ্য / কেন্দ্রশাসিত অঞ্চল",
                    selectedCode = draft.q26StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q26StateCode = it.code, q26DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = "জেলা",
                    selectedCode = draft.q26DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q26StateCode),
                    onSelected = { onChange(draft.copy(q26DistrictCode = it.code)) }
                )
            } else if (draft.q26BirthScope == "OUTSIDE") {
                ManualCodeDropdown(
                    label = "দেশের নাম",
                    selectedCode = draft.q26CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = { onChange(draft.copy(q26CountryCode = it.code)) }
                )
                if (draft.q26CountryCode == "99") {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = "অন্য দেশের নাম",
                        value = draft.q26CountryOther,
                        onValueChange = { onChange(draft.copy(q26CountryOther = it)) }
                    )
                }
            }
            if (draft.q26BirthScope != "SEA") {
                Spacer(Modifier.height(6.dp))
                ManualOutlinedField(
                    label = "গ্রাম / শহরের নাম",
                    value = draft.q26PlaceName,
                    onValueChange = { onChange(draft.copy(q26PlaceName = it)) }
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ২৭–২৯: পূর্ববর্তী বাসস্থান ও স্থানান্তরের বিবরণ কী?") {
        ManualCheckboxRow(
            label = "অন্য স্থান থেকে এখানে এসে বসবাস করছেন?",
            checked = draft.q27CameFromOutside,
            onCheckedChange = { onChange(draft.copy(q27CameFromOutside = it)) }
        )
        if (draft.q27CameFromOutside) {
            ManualRadioRow("ভারতের মধ্যে", draft.q27aScope != "OUTSIDE", {
                onChange(draft.copy(q27aScope = "INDIA", q27aCountryCode = ""))
            })
            ManualRadioRow("ভারতের বাইরে", draft.q27aScope == "OUTSIDE", {
                onChange(draft.copy(q27aScope = "OUTSIDE", q27aStateCode = "", q27aDistrictCode = ""))
            })
            if (draft.q27aScope != "OUTSIDE") {
                ManualCodeDropdown(
                    label = "২৭(ক) পূর্ববর্তী রাজ্য",
                    selectedCode = draft.q27aStateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q27aStateCode = it.code, q27aDistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = "জেলা",
                    selectedCode = draft.q27aDistrictCode,
                    options = CodeDirectories.districtsForState(draft.q27aStateCode),
                    onSelected = { onChange(draft.copy(q27aDistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = "২৭(ক) পূর্ববর্তী দেশ",
                    selectedCode = draft.q27aCountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = { onChange(draft.copy(q27aCountryCode = it.code)) }
                )
            }
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "পূর্ববর্তী গ্রাম / শহরের নাম",
                value = draft.q27aPlaceName,
                onValueChange = { onChange(draft.copy(q27aPlaceName = it)) }
            )
            Spacer(Modifier.height(8.dp))
            Text("২৭(খ) পূর্ববর্তী বাসস্থানটি গ্রাম না শহর?", style = MaterialTheme.typography.bodySmall)
            CodeDirectories.q27bRuralUrban.forEach { opt ->
                ManualRadioRow(opt.display, draft.q27bRuralUrbanCode == opt.code, {
                    onChange(draft.copy(q27bRuralUrbanCode = opt.code))
                })
            }
            Spacer(Modifier.height(6.dp))
            ManualCodeDropdown(
                label = "প্রশ্ন ২৮: এই স্থানে স্থানান্তরের প্রধান কারণ কী? (কোড ১–৮)",
                selectedCode = draft.q28MigrationReasonCode,
                options = CodeDirectories.q28MigrationReasons,
                onSelected = { onChange(draft.copy(q28MigrationReasonCode = it.code)) }
            )
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "প্রশ্ন ২৯: বর্তমান স্থানে কত বছর ধরে বসবাস করছেন? (০–৯৯)",
                value = draft.q29DurationYears,
                keyboardType = KeyboardType.Number,
                maxLength = 2,
                onValueChange = { onChange(draft.copy(q29DurationYears = it)) }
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
    SectionCard(title = "প্রশ্ন ৩০: এই ব্যক্তির স্থায়ী বাসস্থানের ঠিকানা কী?") {
        ManualCheckboxRow(
            label = "বর্তমান ঠিকানার মতোই",
            checked = draft.q30SameAsCurrent,
            onCheckedChange = { checked ->
                onChange(draft.copy(q30SameAsCurrent = checked, q30SameAsHead = if (checked) false else draft.q30SameAsHead))
            }
        )
        if (headMember != null && headMember.memberId != draft.memberId) {
            ManualCheckboxRow(
                label = "পরিবার প্রধানের স্থায়ী ঠিকানার মতোই (${headMember.q1Name})",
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
        if (!draft.q30SameAsCurrent) {
            Spacer(Modifier.height(6.dp))
            ManualCheckboxRow(
                label = "ভারতের বাইরে অবস্থিত",
                checked = draft.q30OutsideIndia,
                onCheckedChange = { onChange(draft.copy(q30OutsideIndia = it)) }
            )
            if (!draft.q30OutsideIndia) {
                ManualCodeDropdown(
                    label = "রাজ্য / কেন্দ্রশাসিত অঞ্চল",
                    selectedCode = draft.q30StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q30StateCode = it.code, q30DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = "জেলা",
                    selectedCode = draft.q30DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q30StateCode),
                    onSelected = { onChange(draft.copy(q30DistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = "দেশ",
                    selectedCode = draft.q30CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = { onChange(draft.copy(q30CountryCode = it.code)) }
                )
            }
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "গ্রাম / শহরের নাম",
                value = draft.q30PlaceName,
                onValueChange = { onChange(draft.copy(q30PlaceName = it)) }
            )
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "বাড়ি নং / পাড়া / এলাকা",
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

    SectionCard(title = "প্রশ্ন ৩১–৩৩: প্রজনন সংক্রান্ত তথ্য") {
        if (!everMarriedFemale) {
            WarningCalloutBox("প্রশ্ন ৩১–৩৩ কেবলমাত্র বিবাহিত / বিধবা / পৃথক / বিবাহবিচ্ছিন্ন মহিলাদের জন্য প্রযোজ্য।")
        } else {
            Text("প্রশ্ন ৩১: বর্তমানে জীবিত থাকা সন্তানের মোট সংখ্যা কত?", style = MaterialTheme.typography.titleSmall)
            Text(
                "বর্তমানে এই পরিবারে থাকছে না এমন জীবিত কন্যা ও পুত্রকেও অন্তর্ভুক্ত করুন। দত্তক সন্তান বা স্বামীর পূর্ববর্তী বিবাহের সন্তান অন্তর্ভুক্ত হবে না (পৃ. ১৩৮)।",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = "কন্যা",
                    value = draft.q31SurvivingDaughters,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q31SurvivingDaughters = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() })) }
                )
                ManualOutlinedField(
                    label = "পুত্র",
                    value = draft.q31SurvivingSons,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q31SurvivingSons = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() })) }
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("প্রশ্ন ৩২: কতজন সন্তান জীবিত অবস্থায় জন্মগ্রহণ করেছে তার সংখ্যা কত? (প্রশ্ন ৩১-এর সমান বা বেশি)", style = MaterialTheme.typography.titleSmall)
            Text(
                "জীবিত ও পরে মারা যাওয়া সন্তানসহ মোট জীবিত জন্ম লিখুন। মৃত প্রসব (Stillbirth) অন্তর্ভুক্ত নয় (পৃ. ১৩৯)।",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = "কন্যা",
                    value = draft.q32EverBornDaughters,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q32EverBornDaughters = it)) }
                )
                ManualOutlinedField(
                    label = "পুত্র",
                    value = draft.q32EverBornSons,
                    keyboardType = KeyboardType.Number,
                    maxLength = 2,
                    modifier = Modifier.weight(1f),
                    onValueChange = { onChange(draft.copy(q32EverBornSons = it)) }
                )
            }
            if (currentlyMarriedFemale) {
                Spacer(Modifier.height(12.dp))
                Text("প্রশ্ন ৩৩: গত এক বছরে (১ মার্চ ২০২৬ – ২৮ ফেব্রুয়ারি ২০২৭) কোনো জীবিত সন্তান জন্মগ্রহণ করেছে কি?", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManualOutlinedField(
                        label = "কন্যা",
                        value = draft.q33LastYearDaughters,
                        keyboardType = KeyboardType.Number,
                        maxLength = 2,
                        modifier = Modifier.weight(1f),
                        onValueChange = { onChange(draft.copy(q33LastYearDaughters = it)) }
                    )
                    ManualOutlinedField(
                        label = "পুত্র",
                        value = draft.q33LastYearSons,
                        keyboardType = KeyboardType.Number,
                        maxLength = 2,
                        modifier = Modifier.weight(1f),
                        onValueChange = { onChange(draft.copy(q33LastYearSons = it)) }
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
                WarningCalloutBox("প্রশ্ন ৩৩ কেবলমাত্র বর্তমানে বিবাহিত মহিলাদের জন্য প্রযোজ্য।")
            }
        }
    }
}

@Composable
internal fun Step10Q34ToQ36(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    SectionCard(title = "প্রশ্ন ৩৪: এই ব্যক্তি কি কোভিড-১৯ টিকা নিয়েছেন?") {
        ManualRadioRow("হ্যাঁ", draft.q34CovidVaccinated == "হ্যাঁ", {
            onChange(draft.copy(q34CovidVaccinated = "হ্যাঁ"))
        })
        ManualRadioRow("না", draft.q34CovidVaccinated == "না", {
            onChange(draft.copy(q34CovidVaccinated = "না", q34StateCode = "", q34DistrictCode = "", q34CountryCode = ""))
        })
        if (draft.q34CovidVaccinated == "হ্যাঁ") {
            ManualRadioRow("ভারতের মধ্যে", draft.q34VaccScope != "OUTSIDE", {
                onChange(draft.copy(q34VaccScope = "INDIA", q34CountryCode = ""))
            })
            ManualRadioRow("ভারতের বাইরে", draft.q34VaccScope == "OUTSIDE", {
                onChange(draft.copy(q34VaccScope = "OUTSIDE", q34StateCode = "", q34DistrictCode = ""))
            })
            if (draft.q34VaccScope != "OUTSIDE") {
                ManualCodeDropdown(
                    label = "টিকা গ্রহণের রাজ্য",
                    selectedCode = draft.q34StateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = { onChange(draft.copy(q34StateCode = it.code, q34DistrictCode = "")) }
                )
                Spacer(Modifier.height(6.dp))
                ManualCodeDropdown(
                    label = "জেলা",
                    selectedCode = draft.q34DistrictCode,
                    options = CodeDirectories.districtsForState(draft.q34StateCode),
                    onSelected = { onChange(draft.copy(q34DistrictCode = it.code)) }
                )
            } else {
                ManualCodeDropdown(
                    label = "দেশ",
                    selectedCode = draft.q34CountryCode,
                    options = CodeDirectories.countries.filter { it.code != "IN" },
                    searchable = true,
                    onSelected = { onChange(draft.copy(q34CountryCode = it.code)) }
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ৩৫: এই ব্যক্তির কতটি সক্রিয় ব্যাঙ্ক অ্যাকাউন্ট রয়েছে?") {
        ManualOutlinedField(
            label = "সক্রিয় ব্যাঙ্ক অ্যাকাউন্টের সংখ্যা (০ বা তার বেশি)",
            value = draft.q35BankAccounts,
            keyboardType = KeyboardType.Number,
            maxLength = 2,
            onValueChange = { onChange(draft.copy(q35BankAccounts = it)) }
        )
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ৩৬: এই ব্যক্তির কি নিজস্ব মোবাইল নম্বর আছে?") {
        ManualRadioRow("হ্যাঁ (মোবাইল আছে)", draft.q36HasMobile == "হ্যাঁ", {
            onChange(draft.copy(q36HasMobile = "হ্যাঁ"))
        })
        ManualRadioRow("না", draft.q36HasMobile == "না", {
            onChange(draft.copy(q36HasMobile = "না", q36MobileNumber = ""))
        })
        if (draft.q36HasMobile == "হ্যাঁ") {
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "১০ সংখ্যার মোবাইল নম্বর (ট্রেনিং নম্বর)",
                value = draft.q36MobileNumber,
                keyboardType = KeyboardType.Phone,
                maxLength = 10,
                onValueChange = { onChange(draft.copy(q36MobileNumber = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() })) }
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

    SectionCard(title = "প্রশ্ন ৩৭–৪০: পরিচয়পত্র সংক্রান্ত তথ্য (ঐচ্ছিক)") {
        WarningCalloutBox(
            "ম্যানুয়াল নোট (পৃ.১৪৩–১৪৪): স্ক্রিনশটে Q37–Q40 চেকবক্স হিসেবে দেখানো হয়েছে এবং টেক্সটে Q37–Q39 এর জন্য নম্বর ইনপুট ও Q40 এর জন্য শুধু চেকবক্স উল্লেখ আছে। এই সিমুলেটরে ট্রেনিং-এর জন্য কেবল নকল/কাল্পনিক নম্বর ব্যবহার করুন।"
        )
        Spacer(Modifier.height(8.dp))

        ManualCheckboxRow(
            label = "প্রশ্ন ৩৭: এই ব্যক্তির কি আধার নম্বর আছে? (১২ সংখ্যা)",
            checked = draft.q37HasAadhaar,
            onCheckedChange = { onChange(draft.copy(q37HasAadhaar = it, q37AadhaarNumber = if (!it) "" else draft.q37AadhaarNumber)) }
        )
        if (draft.q37HasAadhaar) {
            ManualOutlinedField(
                label = "আধার নম্বর (১২ সংখ্যার ট্রেনিং নম্বর)",
                value = draft.q37AadhaarNumber,
                keyboardType = KeyboardType.Number,
                maxLength = 12,
                onValueChange = { onChange(draft.copy(q37AadhaarNumber = it)) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = "প্রশ্ন ৩৮: এই ব্যক্তির কি ভোটার আইডি কার্ড (EPIC) আছে? (বয়স ≥ ১৮)",
            checked = draft.q38HasVoterId && voterEligible,
            enabled = voterEligible,
            onCheckedChange = { onChange(draft.copy(q38HasVoterId = it, q38VoterIdNumber = if (!it) "" else draft.q38VoterIdNumber)) }
        )
        if (!voterEligible) {
            Text("বয়স ১৮ বছরের কম হওয়ায় ভোটার আইডি প্রযোজ্য নয়।", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        } else if (draft.q38HasVoterId) {
            ManualOutlinedField(
                label = "ভোটার আইডি নম্বর (EPIC)",
                value = draft.q38VoterIdNumber,
                maxLength = 16,
                onValueChange = { onChange(draft.copy(q38VoterIdNumber = it.uppercase())) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = "প্রশ্ন ৩৯: এই ব্যক্তির কি পাসপোর্ট আছে? (১টি অক্ষর + ৭টি সংখ্যা)",
            checked = draft.q39HasPassport,
            onCheckedChange = { onChange(draft.copy(q39HasPassport = it, q39PassportNumber = if (!it) "" else draft.q39PassportNumber)) }
        )
        if (draft.q39HasPassport) {
            ManualOutlinedField(
                label = "পাসপোর্ট নম্বর (যেমন: A1234567)",
                value = draft.q39PassportNumber,
                maxLength = 8,
                onValueChange = { onChange(draft.copy(q39PassportNumber = it.uppercase())) }
            )
        }

        Spacer(Modifier.height(8.dp))
        ManualCheckboxRow(
            label = "প্রশ্ন ৪০: এই ব্যক্তির কি ড্রাইভিং লাইসেন্স আছে? (বয়স ≥ ১৬, শুধুমাত্র চেকবক্স)",
            checked = draft.q40HasDrivingLicense && dlEligible,
            enabled = dlEligible,
            onCheckedChange = { onChange(draft.copy(q40HasDrivingLicense = it)) }
        )
        if (!dlEligible) {
            Text("বয়স ১৬ বছরের কম হওয়ায় ড্রাইভিং লাইসেন্স প্রযোজ্য নয়।", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
