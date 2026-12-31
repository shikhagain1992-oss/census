package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.security.AuthCrypto
import com.example.ui.components.BottomThreeButtonBar
import com.example.ui.components.CensusTopBar
import com.example.ui.components.ConfidentialBadge
import com.example.ui.components.DirectJumpDialog
import com.example.ui.components.MemberHeaderStrip
import com.example.ui.components.WarningCalloutBox
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.tr
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QuestionFormScreen(
    household: HouseholdEntity?,
    initialMember: HouseholdMemberEntity?,
    allMembers: List<HouseholdMemberEntity>,
    initialStep: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSaveMember: (HouseholdMemberEntity, () -> Unit) -> Unit,
    onOpenSummary: (String, String) -> Unit
) {
    BackHandler { onBack() }

    if (initialMember == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            CensusTopBar(
                title = tr("জনগণনা প্রশ্নমালা", "Population Questionnaire", "जनगणना प्रश्नावली"),
                showBack = true,
                onBack = onBack,
                includeStatusBarInset = true
            )
            WarningCalloutBox(
                tr("সদস্যের তথ্য পাওয়া যায়নি।", "Member not found.", "सदस्य का विवरण नहीं मिला।"),
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    var draft by remember(initialMember.memberId) { mutableStateOf(initialMember) }
    var currentStep by remember(initialMember.memberId) { mutableIntStateOf(initialStep.coerceIn(0, 11)) }
    var errorMsg by remember { mutableStateOf("") }
    var showJumpDialog by remember { mutableStateOf(false) }
    var missingStepsDialog by remember { mutableStateOf<List<Pair<Int, String>>>(emptyList()) }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentStep) {
        scrollState.scrollTo(0)
        errorMsg = ""
    }

    val ageYears = remember(draft.q4bAge) {
        AuthCrypto.normalizeDigits(draft.q4bAge).toIntOrNull()
    }
    val headMember = remember(allMembers) {
        allMembers.firstOrNull { it.q2RelationshipCode == "01" && !it.isDeletedInRevisional }
    }

    fun isStepApplicable(step: Int, m: HouseholdMemberEntity): Boolean = when (step) {
        6 -> !(m.q18WorkStatusCode == "1" && m.q19EconomicActivityCode in listOf("1", "2", "3"))
        9 -> m.q3GenderCode == "2" && m.q5MaritalStatusCode in listOf("2", "3", "4", "5")
        else -> true
    }

    fun findMissingRequiredSteps(m: HouseholdMemberEntity): List<Pair<Int, String>> {
        val list = mutableListOf<Pair<Int, String>>()
        if (m.q9ReligionCode.isBlank()) list.add(0 to "Q9 (ধর্ম / Religion)")
        if (m.q13aHasDisability.isBlank()) list.add(3 to "Q13(ক) (প্রতিবন্ধকতা / Disability)")
        if (m.q14aMotherTongue.isBlank()) list.add(3 to "Q14(ক) (মাতৃভাষা / Mother Tongue)")
        val effLit = if (ageYears != null && ageYears <= 6) "2" else m.q15aLiteracyCode
        if (effLit.isBlank()) list.add(4 to "Q15(ক) (সাক্ষরতা / Literacy)")
        if (m.q18WorkStatusCode.isBlank()) list.add(5 to "Q18 (কাজের অবস্থা / Work Status)")
        return list
    }

    fun validateCurrentStep(): String? = when (currentStep) {
        9 -> {
            val d31 = AuthCrypto.normalizeDigits(draft.q31SurvivingDaughters).toIntOrNull() ?: 0
            val s31 = AuthCrypto.normalizeDigits(draft.q31SurvivingSons).toIntOrNull() ?: 0
            val d32 = AuthCrypto.normalizeDigits(draft.q32EverBornDaughters).toIntOrNull() ?: 0
            val s32 = AuthCrypto.normalizeDigits(draft.q32EverBornSons).toIntOrNull() ?: 0
            val d33 = AuthCrypto.normalizeDigits(draft.q33LastYearDaughters).toIntOrNull() ?: 0
            val s33 = AuthCrypto.normalizeDigits(draft.q33LastYearSons).toIntOrNull() ?: 0
            when {
                d32 < d31 -> "প্রশ্ন ৩২ (মোট জন্ম কন্যা) অবশ্যই প্রশ্ন ৩১ (জীবিত কন্যা)-এর সমান বা বেশি হতে হবে।"
                s32 < s31 -> "প্রশ্ন ৩২ (মোট জন্ম পুত্র) অবশ্যই প্রশ্ন ৩১ (জীবিত পুত্র)-এর সমান বা বেশি হতে হবে।"
                draft.q5MaritalStatusCode == "2" && d33 > d32 -> "প্রশ্ন ৩৩ (গত ১ বছরে জন্ম কন্যা) প্রশ্ন ৩২ (মোট জন্ম কন্যা)-এর চেয়ে বেশি হতে পারে না।"
                draft.q5MaritalStatusCode == "2" && s33 > s32 -> "প্রশ্ন ৩৩ (গত ১ বছরে জন্ম পুত্র) প্রশ্ন ৩২ (মোট জন্ম পুত্র)-এর চেয়ে বেশি হতে পারে না।"
                else -> null
            }
        }
        10 -> {
            if (draft.q36HasMobile == "হ্যাঁ") {
                val norm = AuthCrypto.normalizeDigits(draft.q36MobileNumber)
                if (norm.length != 10) "সঠিক ১০ সংখ্যার মোবাইল নম্বর দিন।" else null
            } else null
        }
        11 -> {
            val aadhaarNorm = AuthCrypto.normalizeDigits(draft.q37AadhaarNumber)
            val epicNorm = draft.q38VoterIdNumber.trim().uppercase()
            val passportNorm = draft.q39PassportNumber.trim().uppercase()
            when {
                draft.q37HasAadhaar && aadhaarNorm.length != 12 -> "আধার নম্বর অবশ্যই ১২ সংখ্যার হতে হবে।"
                draft.q38HasVoterId && epicNorm.isNotBlank() && !epicNorm.matches(Regex("^[A-Z0-9/]{6,16}$")) ->
                    "ভোটার আইডি (EPIC) নম্বরটি সঠিক ফরম্যাটে দিন (৬–১৬টি ইংরেজি অক্ষর/সংখ্যা)।"
                draft.q39HasPassport && !passportNorm.matches(Regex("^[A-Z][0-9]{7}$")) ->
                    "পাসপোর্ট নম্বর অবশ্যই ১টি ইংরেজি অক্ষর ও ৭টি সংখ্যা (যেমন A1234567) হতে হবে।"
                else -> null
            }
        }
        else -> null
    }

    fun sanitizeDraft(m: HouseholdMemberEntity): HouseholdMemberEntity {
        val isSixOrUnder = ageYears != null && ageYears <= 6
        val scAllowed = m.q9ReligionCode in listOf("1", "4", "5")
        val isScYes = scAllowed && m.q10aIsSc == "হ্যাঁ"
        val isStYes = !isScYes && m.q10bIsSt == "হ্যাঁ"
        val effLit = if (isSixOrUnder) "2" else m.q15aLiteracyCode
        val isWorker = m.q18WorkStatusCode in listOf("1", "2", "3")
        val isMainWorker = m.q18WorkStatusCode == "1"
        val needsOccInd = isWorker && m.q19EconomicActivityCode in listOf("3", "4", "5", "6", "7", "8")
        val needsCommute = isWorker && m.q19EconomicActivityCode in listOf("4", "5", "6", "7", "8")
        val everMarriedFemale = m.q3GenderCode == "2" && m.q5MaritalStatusCode in listOf("2", "3", "4", "5")
        val currentlyMarriedFemale = m.q3GenderCode == "2" && m.q5MaritalStatusCode == "2"
        val isUnmarried = m.q5MaritalStatusCode == "1"
        val noSpouse = m.q5MaritalStatusCode in listOf("1", "5")

        return m.copy(
            q6AgeAtMarriage = if (isUnmarried) "" else m.q6AgeAtMarriage,
            q7SpouseNames = if (noSpouse) "" else m.q7SpouseNames,
            q8NationalityOther = if (m.q8NationalityCode == "99") m.q8NationalityOther else "",
            q9ReligionOther = if (m.q9ReligionCode == "OTHER") m.q9ReligionOther else "",
            q10aIsSc = if (!scAllowed) "না" else if (isStYes) "না" else m.q10aIsSc,
            q10aScName = if (!isScYes) "" else m.q10aScName,
            q10bIsSt = if (isScYes) "না" else m.q10bIsSt,
            q10bStName = if (!isStYes) "" else m.q10bStName,
            q10cCasteChoice = if (isScYes || isStYes) "" else m.q10cCasteChoice,
            q10cCasteName = if (isScYes || isStYes || m.q10cCasteChoice != "NAME") "" else m.q10cCasteName,
            q11FatherCountryOther = if (m.q11FatherBirthScope == "OUTSIDE" && m.q11FatherCountryCode == "99") m.q11FatherCountryOther else "",
            q12MotherCountryOther = if (m.q12MotherBirthScope == "OUTSIDE" && m.q12MotherCountryCode == "99") m.q12MotherCountryOther else "",
            q13bDisabilityCodes = if (m.q13aHasDisability == "হ্যাঁ") m.q13bDisabilityCodes else "",
            q15aLiteracyCode = effLit,
            q15bDigitallyLiterate = if (effLit == "1") m.q15bDigitallyLiterate else "",
            q17aHighestEduCode = if (effLit == "1") m.q17aHighestEduCode else "",
            q17bStreamCode = if (effLit == "1" && (m.q17aHighestEduCode.toIntOrNull() ?: -1) >= 11) m.q17bStreamCode else "",
            q19EconomicActivityCode = if (isWorker) m.q19EconomicActivityCode else "",
            q20Occupation = if (needsOccInd) m.q20Occupation else "",
            q21Industry = if (needsOccInd) m.q21Industry else "",
            q22ClassOfWorkerCode = if (needsOccInd) m.q22ClassOfWorkerCode else "",
            q23NonEconomicCode = if (isMainWorker) "" else m.q23NonEconomicCode,
            q24SeekingWorkCode = if (isMainWorker) "" else m.q24SeekingWorkCode,
            q25aDistanceKm = if (needsCommute) m.q25aDistanceKm else "",
            q25aTravelHours = if (needsCommute) m.q25aTravelHours else "",
            q25aTravelMinutes = if (needsCommute) m.q25aTravelMinutes else "",
            q25bTravelModeCode = if (needsCommute) m.q25bTravelModeCode else "",
            q26CountryOther = if (m.q26BornOutside && m.q26BirthScope == "OUTSIDE" && m.q26CountryCode == "99") m.q26CountryOther else "",
            q27aCountryOther = if (m.q27CameFromOutside && m.q27aScope == "OUTSIDE" && m.q27aCountryCode == "99") m.q27aCountryOther else "",
            q30CountryOther = if (!m.q30SameAsCurrent && m.q30OutsideIndia && m.q30CountryCode == "99") m.q30CountryOther else "",
            q31SurvivingDaughters = if (everMarriedFemale) m.q31SurvivingDaughters else "0",
            q31SurvivingSons = if (everMarriedFemale) m.q31SurvivingSons else "0",
            q32EverBornDaughters = if (everMarriedFemale) m.q32EverBornDaughters else "0",
            q32EverBornSons = if (everMarriedFemale) m.q32EverBornSons else "0",
            q33LastYearDaughters = if (currentlyMarriedFemale) m.q33LastYearDaughters else "0",
            q33LastYearSons = if (currentlyMarriedFemale) m.q33LastYearSons else "0",
            q34CountryOther = if (m.q34CovidVaccinated == "হ্যাঁ" && m.q34VaccScope == "OUTSIDE" && m.q34CountryCode == "99") m.q34CountryOther else "",
            q38VoterIdNumber = if (ageYears != null && ageYears < 18) "" else m.q38VoterIdNumber,
            q38HasVoterId = if (ageYears != null && ageYears < 18) false else m.q38HasVoterId,
            q40HasDrivingLicense = if (ageYears != null && ageYears < 16) false else m.q40HasDrivingLicense
        )
    }

    fun movePrevious() {
        val cleaned = sanitizeDraft(draft)
        onSaveMember(cleaned) {
            var prev = currentStep - 1
            while (prev >= 0 && !isStepApplicable(prev, cleaned)) prev--
            if (prev < 0) onBack() else currentStep = prev
        }
    }

    fun moveNext() {
        val validationError = validateCurrentStep()
        if (validationError != null) {
            errorMsg = validationError
            return
        }
        val cleaned = sanitizeDraft(draft)
        var next = currentStep + 1
        while (next <= 11 && !isStepApplicable(next, cleaned)) next++
        if (next > 11) {
            val missing = findMissingRequiredSteps(cleaned)
            if (missing.isNotEmpty()) {
                draft = cleaned
                onSaveMember(cleaned.copy(isComplete = false, updatedAt = System.currentTimeMillis())) {
                    missingStepsDialog = missing
                }
            } else {
                val completed = cleaned.copy(isComplete = true, updatedAt = System.currentTimeMillis())
                onSaveMember(completed) {
                    onOpenSummary(completed.householdId, completed.memberId)
                }
            }
        } else {
            onSaveMember(cleaned) {
                draft = cleaned
                currentStep = next
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = "${tr("জনগণনা প্রশ্নমালা", "Questionnaire", "प्रश्नावली")} (${tr("ধাপ", "Step", "चरण")} ${currentStep + 1}/12)",
            showBack = true,
            onBack = { movePrevious() },
            showHome = true,
            onHome = onHome,
            includeStatusBarInset = true
        )
        MemberHeaderStrip(
            censusHouseNo = household?.censusHouseNumber.orEmpty(),
            serialNo = draft.serialNumber,
            name = draft.q1Name
        )
        LinearProgressIndicator(
            progress = { (currentStep + 1) / 12f },
            color = CensusBluePrimary,
            modifier = Modifier.padding(horizontal = 0.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(14.dp)
        ) {
            ConfidentialBadge()
            Text(
                text = AppStrings.stepSubtitle(currentStep),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            if (errorMsg.isNotBlank()) {
                WarningCalloutBox(errorMsg)
                Spacer(Modifier.height(10.dp))
            }

            when (currentStep) {
                0 -> Step0Q7ToQ9(draft, allMembers) { draft = it }
                1 -> Step1Q10(draft) { draft = it }
                2 -> Step2Q11ToQ12(draft, allMembers) { draft = it }
                3 -> Step3Q13ToQ14(draft) { draft = it }
                4 -> Step4Q15ToQ17(draft, ageYears) { draft = it }
                5 -> Step5Q18ToQ22(draft) { draft = it }
                6 -> Step6Q23ToQ25(draft) { draft = it }
                7 -> Step7Q26ToQ29(draft) { draft = it }
                8 -> Step8Q30(draft, headMember) { draft = it }
                9 -> Step9Q31ToQ33(draft) { draft = it }
                10 -> Step10Q34ToQ36(draft) { draft = it }
                11 -> Step11Q37ToQ40(draft, ageYears) { draft = it }
            }
            Spacer(Modifier.height(16.dp))
        }

        BottomThreeButtonBar(
            onPrevious = { movePrevious() },
            onDirectJump = {
                val cleaned = sanitizeDraft(draft)
                onSaveMember(cleaned) { showJumpDialog = true }
            },
            onNext = { moveNext() },
            nextLabel = if (currentStep == 11) AppStrings.viewSummary() else AppStrings.next()
        )
    }

    if (showJumpDialog) {
        DirectJumpDialog(
            currentStep = currentStep,
            onDismiss = { showJumpDialog = false },
            onJumpToStep = { target -> currentStep = target.coerceIn(0, 11) }
        )
    }

    if (missingStepsDialog.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { missingStepsDialog = emptyList() },
            title = {
                Text(
                    tr("কিছু আবশ্যিক প্রশ্ন ফাঁকা রয়েছে", "Some required questions are unanswered", "कुछ अनिवार्य प्रश्न खाली हैं"),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text(
                        tr(
                            "নিচের প্রশ্নগুলো এখনো পূরণ হয়নি। তাই সদস্যটিকে এখনই 'সম্পূর্ণ' হিসেবে চিহ্নিত করা যায়নি:",
                            "The following questions are unanswered, so this member cannot be marked Complete yet:",
                            "निम्नलिखित प्रश्न अभी खाली हैं, इसलिए सदस्य को 'पूर्ण' चिह्नित नहीं किया जा सकता:"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    missingStepsDialog.forEach { (_, label) ->
                        Text("• $label", style = MaterialTheme.typography.bodySmall, color = CensusBluePrimary)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val firstStep = missingStepsDialog.first().first
                    missingStepsDialog = emptyList()
                    currentStep = firstStep
                }) {
                    Text(tr("ফিরে গিয়ে পূরণ করুন", "Go back & fill", "वापस जाकर भरें"))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    val incomplete = sanitizeDraft(draft).copy(isComplete = false, updatedAt = System.currentTimeMillis())
                    missingStepsDialog = emptyList()
                    onSaveMember(incomplete) {
                        onOpenSummary(incomplete.householdId, incomplete.memberId)
                    }
                }) {
                    Text(tr("অসম্পূর্ণ রেখে সারাংশ", "Summary (Incomplete)", "अपूर्ण सारांश"))
                }
            }
        )
    }
}
