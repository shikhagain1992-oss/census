package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.reference.CodeDirectories
import com.example.data.reference.CodeOption
import com.example.ui.components.CensusTopBar
import com.example.ui.components.ManualCheckboxRow
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.MemberHeaderStrip
import com.example.ui.components.SectionCard
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.WarningCalloutBox
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.tr
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Member Q1-Q40 Summary screen matched to Manual p.144. */
@Composable
fun MemberSummaryScreen(
    household: HouseholdEntity?,
    member: HouseholdMemberEntity?,
    allMembers: List<HouseholdMemberEntity>,
    onBack: () -> Unit,
    onEditMember: () -> Unit,
    onAddNextMember: () -> Unit,
    onOpenMemberList: () -> Unit,
    onOpenIncompleteMember: (String) -> Unit,
    onProceedToSignature: () -> Unit,
    onSwitchMember: (String) -> Unit = {}
) {
    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = tr("সদস্যের তথ্য সারাংশ", "Member Summary", "सदस्य विवरण सारांश"),
            showBack = true,
            onBack = onBack,
            includeStatusBarInset = true
        )
        if (member == null) {
            WarningCalloutBox(
                tr("সদস্যের তথ্য পাওয়া যায়নি।", "Member not found.", "सदस्य का विवरण नहीं मिला।"),
                modifier = Modifier.padding(16.dp)
            )
            return@Column
        }
        MemberHeaderStrip(
            censusHouseNo = household?.censusHouseNumber.orEmpty(),
            serialNo = member.serialNumber,
            name = member.q1Name
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            // Exact Manual p.144 member switcher dropdown inside Summary screen
            val switchableMembers = remember(allMembers) {
                allMembers.filter { !it.isDeletedInRevisional }.sortedBy { it.serialNumber }
            }
            if (switchableMembers.size > 1) {
                ManualDropdown(
                    label = tr("সদস্য নির্বাচন করুন (সারাংশ)", "Switch member (Summary)", "सदस्य चुनें (सारांश)"),
                    selectedLabel = "${member.serialNumber} - ${member.q1Name}",
                    options = switchableMembers.map { "${it.serialNumber} - ${it.q1Name}" },
                    onSelected = { idx, _ -> onSwitchMember(switchableMembers[idx].memberId) }
                )
                Spacer(Modifier.height(10.dp))
            }

            SectionCard(title = tr("সাধারণ তথ্য (প্রশ্ন ১–১০)", "General Information (Q1–Q10)", "सामान्य जानकारी (प्रश्न 1–10)")) {
                SummaryRow("১. নাম", member.q1Name)
                SummaryRow("২. প্রধানের সাথে সম্পর্ক", lookupLabel(CodeDirectories.relationships, member.q2RelationshipCode))
                SummaryRow("৩. লিঙ্গ", lookupLabel(CodeDirectories.genders, member.q3GenderCode))
                val dob = listOf(member.q4aDobDay, member.q4aDobMonth, member.q4aDobYear).filter { it.isNotBlank() }.joinToString("/")
                SummaryRow("৪(ক). জন্ম তারিখ", dob.ifBlank { "—" })
                SummaryRow("৪(খ). বয়স", member.q4bAge)
                SummaryRow("৫. বৈবাহিক অবস্থা", lookupLabel(CodeDirectories.maritalStatuses, member.q5MaritalStatusCode))
                SummaryRow("৬. বিবাহের বয়স", member.q6AgeAtMarriage)
                SummaryRow("৭. স্বামী/স্ত্রীর নাম", member.q7SpouseNames)
                SummaryRow(
                    "৮. জাতীয়তা",
                    if (member.q8NationalityCode == "99") member.q8NationalityOther.ifBlank { "অন্যান্য দেশ" }
                    else lookupLabel(CodeDirectories.countries, member.q8NationalityCode)
                )
                SummaryRow(
                    "৯. ধর্ম",
                    if (member.q9ReligionCode == "OTHER") member.q9ReligionOther
                    else lookupLabel(CodeDirectories.religions, member.q9ReligionCode)
                )
                SummaryRow("১০(ক). তফশীলি জাতি (SC)", "${member.q10aIsSc} ${member.q10aScName}".trim())
                SummaryRow("১০(খ). তফশীলি উপজাতি (ST)", "${member.q10bIsSt} ${member.q10bStName}".trim())
                SummaryRow("১০(গ). অন্যান্য জাতি", when (member.q10cCasteChoice) {
                    "NAME" -> member.q10cCasteName
                    "DECLINED" -> "উল্লেখ করতে অনিচ্ছুক"
                    "NONE" -> "কোনো জাতি নেই"
                    else -> "—"
                })
            }

            Spacer(Modifier.height(10.dp))
            SectionCard(title = tr("পিতামাতা, প্রতিবন্ধকতা ও ভাষা (প্রশ্ন ১১–১৪)", "Parents, Disability & Language (Q11–Q14)", "माता-पिता, दिव्यांगता और भाषा (प्रश्न 11–14)")) {
                SummaryRow(
                    "১১. পিতার বিবরণ",
                    formatParentSummary(
                        member.q11FatherName, member.q11FatherDob, member.q11FatherBirthScope,
                        member.q11FatherStateCode, member.q11FatherDistrictCode, member.q11FatherPlaceName,
                        member.q11FatherCountryCode, member.q11FatherCountryOther,
                        member.q11FatherReligionCode, member.q11FatherReligionOther
                    )
                )
                SummaryRow(
                    "১২. মাতার বিবরণ",
                    formatParentSummary(
                        member.q12MotherName, member.q12MotherDob, member.q12MotherBirthScope,
                        member.q12MotherStateCode, member.q12MotherDistrictCode, member.q12MotherPlaceName,
                        member.q12MotherCountryCode, member.q12MotherCountryOther,
                        member.q12MotherReligionCode, member.q12MotherReligionOther
                    )
                )
                val disText = if (member.q13aHasDisability == "হ্যাঁ") {
                    val labels = member.q13bDisabilityCodes.split(",")
                        .mapNotNull { code -> CodeDirectories.disabilities.firstOrNull { it.code == code.trim() }?.label }
                    "হ্যাঁ (${labels.joinToString(", ")})"
                } else member.q13aHasDisability
                SummaryRow("১৩. প্রতিবন্ধকতা", disText)
                SummaryRow("১৪(ক). মাতৃভাষা", member.q14aMotherTongue)
                SummaryRow("১৪(খ/গ). অন্যান্য ভাষা", listOf(member.q14bOtherLang1, member.q14cOtherLang2).filter { it.isNotBlank() }.joinToString(", "))
            }

            Spacer(Modifier.height(10.dp))
            SectionCard(title = tr("শিক্ষা ও কর্মসংস্থান (প্রশ্ন ১৫–২৫)", "Education & Work (Q15–Q25)", "शिक्षा और कार्य (प्रश्न 15–25)")) {
                SummaryRow("১৫(ক). সাক্ষরতা", lookupLabel(CodeDirectories.literacyOptions, member.q15aLiteracyCode))
                SummaryRow("১৫(খ). ডিজিটালি সাক্ষর", when (member.q15bDigitallyLiterate) { "1" -> "হ্যাঁ"; "2" -> "না"; else -> "—" })
                val q16Opts = CodeDirectories.q16AttendingOptions + CodeDirectories.q16NotAttendingOptions
                SummaryRow("১৬. শিক্ষা প্রতিষ্ঠানে উপস্থিতি", lookupLabel(q16Opts, member.q16AttendanceCode))
                SummaryRow("১৭(ক). সর্বোচ্চ শিক্ষা", lookupLabel(CodeDirectories.q17aEduLevels, member.q17aHighestEduCode))
                SummaryRow("১৭(খ). বিভাগ/শাখা", lookupLabel(CodeDirectories.q17bStreams, member.q17bStreamCode))
                val q18All = CodeDirectories.q18WorkerOptions + CodeOption("4", "অ-কর্মী")
                SummaryRow("১৮. কাজের অবস্থা", lookupLabel(q18All, member.q18WorkStatusCode))
                SummaryRow("১৯. অর্থনৈতিক কাজ", lookupLabel(CodeDirectories.q19Activities, member.q19EconomicActivityCode))
                SummaryRow("২০. পেশা", member.q20Occupation)
                SummaryRow("২১. শিল্প", member.q21Industry)
                SummaryRow("২২. কর্মীর শ্রেণি", lookupLabel(CodeDirectories.q22WorkerClasses, member.q22ClassOfWorkerCode))
                SummaryRow("২৩. অ-অর্থনৈতিক কাজ", lookupLabel(CodeDirectories.q23NonEconomic, member.q23NonEconomicCode))
                SummaryRow("২৪. কাজের সন্ধান", lookupLabel(CodeDirectories.q24SeekingWork, member.q24SeekingWorkCode))
                val commuteStr = listOfNotNull(
                    member.q25aDistanceKm.takeIf { it.isNotBlank() }?.let { "$it কিমি" },
                    if (member.q25aTravelHours.isNotBlank() || member.q25aTravelMinutes.isNotBlank())
                        "${member.q25aTravelHours.ifBlank { "0" }}ঘ ${member.q25aTravelMinutes.ifBlank { "0" }}মি" else null,
                    lookupLabel(CodeDirectories.q25bTravelModes, member.q25bTravelModeCode).takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                SummaryRow("২৫. যাতায়াত", commuteStr)
            }

            Spacer(Modifier.height(10.dp))
            SectionCard(title = tr("স্থানান্তর, প্রজনন ও পরিচয়পত্র (প্রশ্ন ২৬–৪০)", "Migration, Fertility & IDs (Q26–Q40)", "प्रवासन, प्रजनन और पहचान पत्र (प्रश्न 26–40)")) {
                val birthSummary = if (!member.q26BornOutside) "একই গ্রাম/শহর"
                else when (member.q26BirthScope) {
                    "SEA" -> "সমুদ্রপথে জন্ম"
                    "OUTSIDE" -> listOf(
                        if (member.q26CountryCode == "99") member.q26CountryOther else lookupLabel(CodeDirectories.countries, member.q26CountryCode),
                        member.q26PlaceName
                    ).filter { it.isNotBlank() }.joinToString(", ")
                    else -> formatIndiaLocation(member.q26StateCode, member.q26DistrictCode, member.q26PlaceName)
                }
                SummaryRow("২৬. জন্মস্থান", birthSummary)
                val migPlace = if (!member.q27CameFromOutside) "না"
                else {
                    val loc = if (member.q27aScope == "OUTSIDE") {
                        listOf(
                            if (member.q27aCountryCode == "99") member.q27aCountryOther else lookupLabel(CodeDirectories.countries, member.q27aCountryCode),
                            member.q27aPlaceName
                        ).filter { it.isNotBlank() }.joinToString(", ")
                    } else formatIndiaLocation(member.q27aStateCode, member.q27aDistrictCode, member.q27aPlaceName)
                    val ru = lookupLabel(CodeDirectories.q27bRuralUrban, member.q27bRuralUrbanCode)
                    listOfNotNull(
                        loc.takeIf { it.isNotBlank() },
                        ru.takeIf { it.isNotBlank() },
                        member.q29DurationYears.takeIf { it.isNotBlank() }?.let { "$it বছর" }
                    ).joinToString(" • ").ifBlank { "হ্যাঁ" }
                }
                SummaryRow("২৭/২৯. পূর্ববর্তী বাসস্থান", migPlace)
                if (member.q27CameFromOutside) {
                    SummaryRow("২৮. স্থানান্তরের কারণ", lookupLabel(CodeDirectories.q28MigrationReasons, member.q28MigrationReasonCode))
                }
                val permAddr = when {
                    member.q30SameAsCurrent -> "বর্তমান ঠিকানার মতোই"
                    member.q30SameAsHead -> "পরিবার প্রধানের স্থায়ী ঠিকানার মতোই"
                    member.q30OutsideIndia -> listOf(
                        if (member.q30CountryCode == "99") member.q30CountryOther else lookupLabel(CodeDirectories.countries, member.q30CountryCode),
                        member.q30PlaceName,
                        member.q30HouseLocality
                    ).filter { it.isNotBlank() }.joinToString(", ")
                    else -> listOf(
                        member.q30HouseLocality,
                        formatIndiaLocation(member.q30StateCode, member.q30DistrictCode, member.q30PlaceName)
                    ).filter { it.isNotBlank() }.joinToString(", ")
                }
                SummaryRow("৩০. স্থায়ী ঠিকানা", permAddr)
                if (member.q3GenderCode == "2" && member.q5MaritalStatusCode in listOf("2", "3", "4", "5")) {
                    SummaryRow("৩১. জীবিত সন্তান (কন্যা/পুত্র)", "${member.q31SurvivingDaughters} / ${member.q31SurvivingSons}")
                    SummaryRow("৩২. মোট জন্ম (কন্যা/পুত্র)", "${member.q32EverBornDaughters} / ${member.q32EverBornSons}")
                    if (member.q5MaritalStatusCode == "2") {
                        SummaryRow("৩৩. গত বছরে জন্ম", "${member.q33LastYearDaughters} / ${member.q33LastYearSons}")
                    }
                }
                val vaccSummary = if (member.q34CovidVaccinated == "হ্যাঁ") {
                    val vLoc = if (member.q34VaccScope == "OUTSIDE") {
                        if (member.q34CountryCode == "99") member.q34CountryOther else lookupLabel(CodeDirectories.countries, member.q34CountryCode)
                    } else formatIndiaLocation(member.q34StateCode, member.q34DistrictCode, "")
                    if (vLoc.isNotBlank()) "হ্যাঁ ($vLoc)" else "হ্যাঁ"
                } else member.q34CovidVaccinated
                SummaryRow("৩৪. কোভিড-১৯ টিকা", vaccSummary)
                SummaryRow("৩৫. ব্যাঙ্ক অ্যাকাউন্ট", member.q35BankAccounts)
                SummaryRow("৩৬. মোবাইল", if (member.q36HasMobile == "হ্যাঁ") member.q36MobileNumber else member.q36HasMobile)
                SummaryRow("৩৭. আধার", if (member.q37HasAadhaar) member.q37AadhaarNumber.ifBlank { "হ্যাঁ" } else "না")
                SummaryRow("৩৮. ভোটার আইডি", if (member.q38HasVoterId) member.q38VoterIdNumber.ifBlank { "হ্যাঁ" } else "না")
                SummaryRow("৩৯. পাসপোর্ট", if (member.q39HasPassport) member.q39PassportNumber.ifBlank { "হ্যাঁ" } else "না")
                SummaryRow("৪০. ড্রাইভিং লাইসেন্স", if (member.q40HasDrivingLicense) "হ্যাঁ" else "না")
            }

            Spacer(Modifier.height(14.dp))
            val activeMembers = remember(allMembers) { allMembers.filter { !it.isDeletedInRevisional } }
            val expectedCount = household?.currentMemberCount ?: activeMembers.size
            val remainingToAdd = (expectedCount - activeMembers.size).coerceAtLeast(0)
            val incompleteMembers = remember(activeMembers) { activeMembers.filter { !it.isComplete } }
            val nextIncomplete = incompleteMembers.firstOrNull()

            if (remainingToAdd > 0) {
                WarningCalloutBox(
                    "এই পরিবারে মোট $expectedCount জন সদস্যের মধ্যে ${activeMembers.size} জন যোগ করা হয়েছে। আরও $remainingToAdd জন সদস্যের তথ্য নেওয়া বাকি আছে।"
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onAddNextMember,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("summary_add_next_member_button")
                ) {
                    Text("পরবর্তী সদস্য যোগ করুন (${activeMembers.size + 1}/$expectedCount)")
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenMemberList,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_member_list_button")
                    ) {
                        Text("সদস্য তালিকা")
                    }
                    OutlinedButton(
                        onClick = onEditMember,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_edit_button")
                    ) {
                        Text("এডিট করুন")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onProceedToSignature,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("summary_sign_button")
                ) {
                    Text("স্বাক্ষর করুন ও পরিবার সেভ করুন")
                }
            } else if (nextIncomplete != null) {
                WarningCalloutBox(
                    "এই পরিবারে এখনও ${incompleteMembers.size} জন সদস্যের তথ্য অসম্পূর্ণ রয়েছে।"
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onOpenIncompleteMember(nextIncomplete.memberId) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("summary_next_incomplete_button")
                ) {
                    Text("পরবর্তী অসম্পূর্ণ সদস্য (${nextIncomplete.serialNumber}: ${nextIncomplete.q1Name})")
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenMemberList,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_member_list_button")
                    ) {
                        Text("সদস্য তালিকা")
                    }
                    OutlinedButton(
                        onClick = onEditMember,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_edit_button")
                    ) {
                        Text("এডিট করুন")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onProceedToSignature,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("summary_sign_button")
                ) {
                    Text("স্বাক্ষর করুন ও পরিবার সেভ করুন")
                }
            } else {
                Button(
                    onClick = onProceedToSignature,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("summary_sign_button")
                ) {
                    Text("স্বাক্ষর করুন ও পরিবার সেভ করুন")
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onAddNextMember,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_add_next_member_button")
                    ) {
                        Text("আরও সদস্য যোগ")
                    }
                    OutlinedButton(
                        onClick = onEditMember,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("summary_edit_button")
                    ) {
                        Text("এডিট করুন")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
    HorizontalDivider(color = BorderNeutral.copy(alpha = 0.35f))
}

private fun lookupLabel(list: List<CodeOption>, code: String): String =
    list.firstOrNull { it.code == code }?.label ?: ""

private fun formatIndiaLocation(stateCode: String, districtCode: String, placeName: String): String {
    val state = lookupLabel(CodeDirectories.allStateCodes, stateCode)
    val district = if (stateCode.isNotBlank() && districtCode.isNotBlank()) {
        lookupLabel(CodeDirectories.districtsForState(stateCode), districtCode)
    } else ""
    return listOf(placeName, district, state).filter { it.isNotBlank() }.joinToString(", ")
}

private fun formatParentSummary(
    name: String,
    dob: String,
    birthScope: String,
    stateCode: String,
    districtCode: String,
    placeName: String,
    countryCode: String,
    countryOther: String,
    religionCode: String,
    religionOther: String
): String {
    val loc = if (birthScope == "OUTSIDE") {
        listOf(
            if (countryCode == "99") countryOther else lookupLabel(CodeDirectories.countries, countryCode),
            placeName
        ).filter { it.isNotBlank() }.joinToString(", ")
    } else formatIndiaLocation(stateCode, districtCode, placeName)
    val rel = if (religionCode == "OTHER") religionOther else lookupLabel(CodeDirectories.religions, religionCode)
    return listOfNotNull(
        name.takeIf { it.isNotBlank() },
        dob.takeIf { it.isNotBlank() }?.let { "জন্ম: $it" },
        loc.takeIf { it.isNotBlank() },
        rel.takeIf { it.isNotBlank() }
    ).joinToString(" • ")
}

/** Respondent Signature Screen matched to Manual p.145 (left). */
@Composable
fun RespondentSignatureScreen(
    household: HouseholdEntity?,
    members: List<HouseholdMemberEntity>,
    onBack: () -> Unit,
    onSave: (respondentName: String, respondentSerial: Int, isWitness: Boolean, signature: String, unableNote: String) -> Unit
) {
    BackHandler { onBack() }

    val activeMembers = remember(members) { members.filter { !it.isDeletedInRevisional } }
    var ackRead by remember { mutableStateOf(false) }
    var ackConsent by remember { mutableStateOf(false) }
    var isWitness by remember { mutableStateOf(household?.respondentIsWitness ?: false) }
    var unableToSign by remember { mutableStateOf(!household?.respondentSignatureNote.isNullOrBlank()) }
    var unableNote by remember { mutableStateOf(household?.respondentSignatureNote.orEmpty()) }
    var selectedIdx by remember(activeMembers) {
        val initial = activeMembers.indexOfFirst { it.serialNumber == (household?.respondentSerialNo ?: 1) }
        mutableIntStateOf(if (initial >= 0) initial else 0)
    }
    var witnessName by remember { mutableStateOf(if (household?.respondentIsWitness == true) household.respondentName else "") }
    var hasInk by remember { mutableStateOf(false) }
    var sigData by remember { mutableStateOf(household?.respondentSignature.orEmpty()) }
    var clearTrigger by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = "উত্তরদাতার স্বাক্ষর",
            showBack = true,
            onBack = onBack,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            SectionCard(title = "উত্তরদাতার ঘোষণা ও স্বাক্ষর (ট্রেনিং)") {
                ManualCheckboxRow(
                    label = "আমি ঘোষণা করছি যে প্রদত্ত সমস্ত তথ্য আমার জানা মতে সঠিক ও সত্য।",
                    checked = ackRead,
                    onCheckedChange = { ackRead = it }
                )
                ManualCheckboxRow(
                    label = "আমি এই ট্রেনিং সিমুলেটরে নমুনা স্বাক্ষর সংরক্ষণে সম্মত আছি।",
                    checked = ackConsent,
                    onCheckedChange = { ackConsent = it }
                )
                Spacer(Modifier.height(6.dp))
                ManualCheckboxRow(
                    label = "উত্তরদাতা অনুপস্থিত বা নিরক্ষর হওয়ায় সাক্ষী স্বাক্ষর করছেন",
                    checked = isWitness,
                    onCheckedChange = { isWitness = it }
                )
                Spacer(Modifier.height(8.dp))
                if (isWitness) {
                    ManualOutlinedField(
                        label = "সাক্ষীর নাম",
                        value = witnessName,
                        onValueChange = { witnessName = it }
                    )
                } else if (activeMembers.isNotEmpty()) {
                    ManualDropdown(
                        label = "উত্তরদাতা নির্বাচন করুন",
                        selectedLabel = activeMembers.getOrNull(selectedIdx)?.let { "${it.serialNumber} - ${it.q1Name}" }.orEmpty(),
                        options = activeMembers.map { "${it.serialNumber} - ${it.q1Name}" },
                        onSelected = { idx, _ -> selectedIdx = idx }
                    )
                }
                Spacer(Modifier.height(10.dp))
                ManualCheckboxRow(
                    label = "স্বাক্ষর করতে অক্ষম / অস্বীকার করেছেন (কারণ লিখুন)",
                    checked = unableToSign,
                    onCheckedChange = { unableToSign = it }
                )
                if (unableToSign) {
                    ManualOutlinedField(
                        label = "কারণ / মন্তব্য",
                        value = unableNote,
                        onValueChange = { unableNote = it }
                    )
                } else {
                    Text("স্বাক্ষর প্যানেলে আঙুল দিয়ে স্বাক্ষর করুন:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    SignaturePadCanvas(
                        clearTrigger = clearTrigger,
                        onSignedChange = { ink, encoded ->
                            hasInk = ink
                            sigData = encoded
                        }
                    )
                }
                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    WarningCalloutBox(errorMsg)
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            clearTrigger++
                            hasInk = false
                            sigData = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("মুছে ফেলুন")
                    }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("বাতিল করুন")
                    }
                    Button(
                        onClick = {
                            when {
                                !ackRead || !ackConsent -> errorMsg = "অনুগ্রহ করে উভয় ঘোষণায় টিক দিন।"
                                unableToSign && unableNote.isBlank() -> errorMsg = "স্বাক্ষর না করার কারণ লিখুন।"
                                !unableToSign && !hasInk && sigData.isBlank() -> errorMsg = "অনুগ্রহ করে স্বাক্ষর করুন।"
                                isWitness && witnessName.isBlank() -> errorMsg = "সাক্ষীর নাম লিখুন।"
                                else -> {
                                    errorMsg = ""
                                    val chosen = activeMembers.getOrNull(selectedIdx)
                                    val finalName = if (isWitness) witnessName.trim() else chosen?.q1Name.orEmpty()
                                    val finalSerial = if (isWitness) 0 else chosen?.serialNumber ?: 1
                                    onSave(finalName, finalSerial, isWitness, if (unableToSign) "" else sigData, if (unableToSign) unableNote.trim() else "")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("respondent_sig_save_button")
                    ) {
                        Text("সেভ করুন")
                    }
                }
            }
        }
    }
}

/** Enumerator Signature Screen matched to Manual p.145 (right). */
@Composable
fun EnumeratorSignatureScreen(
    household: HouseholdEntity?,
    onBack: () -> Unit,
    onComplete: (signature: String) -> Unit
) {
    BackHandler { onBack() }

    var certified by remember { mutableStateOf(false) }
    var hasInk by remember { mutableStateOf(false) }
    var sigData by remember { mutableStateOf(household?.enumeratorSignature.orEmpty()) }
    var clearTrigger by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = "গণনাকারীর স্বাক্ষর",
            showBack = true,
            onBack = onBack,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            SectionCard(title = "গণনাকারীর প্রত্যয়ন ও স্বাক্ষর (ট্রেনিং)") {
                Text(
                    "পরিবার নং: ${household?.householdNumber.orEmpty()} • সেন্সাস গৃহ নং: ${household?.censusHouseNumber.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                ManualCheckboxRow(
                    label = "আমি প্রত্যয়ন করছি যে নির্দেশিকা অনুযায়ী এই পরিবারের সমস্ত সদস্যের তথ্য যথাযথভাবে সংগ্রহ করা হয়েছে।",
                    checked = certified,
                    onCheckedChange = { certified = it }
                )
                Spacer(Modifier.height(8.dp))
                SignaturePadCanvas(
                    clearTrigger = clearTrigger,
                    onSignedChange = { ink, encoded ->
                        hasInk = ink
                        sigData = encoded
                    }
                )
                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    WarningCalloutBox(errorMsg)
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            clearTrigger++
                            hasInk = false
                            sigData = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("মুছে ফেলুন")
                    }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("বাতিল করুন")
                    }
                    Button(
                        onClick = {
                            when {
                                !certified -> errorMsg = "অনুগ্রহ করে প্রত্যয়ন চেকবক্সে টিক দিন।"
                                !hasInk && sigData.isBlank() -> errorMsg = "অনুগ্রহ করে গণনাকারীর স্বাক্ষর করুন।"
                                else -> onComplete(sigData)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("enumerator_sig_save_button")
                    ) {
                        Text("সেভ করুন")
                    }
                }
            }
        }
    }
}
