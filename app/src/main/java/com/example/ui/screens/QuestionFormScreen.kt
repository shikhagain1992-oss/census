package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
            CensusTopBar(title = "জনগণনা প্রশ্নমালা", showBack = true, onBack = onBack, includeStatusBarInset = true)
            WarningCalloutBox("সদস্যের তথ্য পাওয়া যায়নি।", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var draft by remember(initialMember.memberId) { mutableStateOf(initialMember) }
    var currentStep by remember(initialMember.memberId) { mutableIntStateOf(initialStep.coerceIn(0, 11)) }
    var errorMsg by remember { mutableStateOf("") }
    var showJumpDialog by remember { mutableStateOf(false) }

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
            val passportNorm = draft.q39PassportNumber.trim().uppercase()
            when {
                draft.q37HasAadhaar && aadhaarNorm.length != 12 -> "আধার নম্বর অবশ্যই ১২ সংখ্যার হতে হবে।"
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
        return m.copy(
            q15aLiteracyCode = if (isSixOrUnder) "2" else m.q15aLiteracyCode,
            q10aIsSc = if (!scAllowed) "না" else m.q10aIsSc,
            q10aScName = if (!scAllowed) "" else m.q10aScName,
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
            val completed = cleaned.copy(isComplete = true, updatedAt = System.currentTimeMillis())
            onSaveMember(completed) {
                onOpenSummary(completed.householdId, completed.memberId)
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
            title = "জনগণনা প্রশ্নমালা (ধাপ ${currentStep + 1}/১২)",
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
                text = stepSubtitle(currentStep),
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
            nextLabel = if (currentStep == 11) "সারাংশ দেখুন" else "এগিয়ে যান"
        )
    }

    if (showJumpDialog) {
        DirectJumpDialog(
            currentStep = currentStep,
            onDismiss = { showJumpDialog = false },
            onJumpToStep = { target -> currentStep = target.coerceIn(0, 11) }
        )
    }
}

private fun stepSubtitle(step: Int): String = when (step) {
    0 -> "প্রশ্ন ৭–৯: স্বামী/স্ত্রী, জাতীয়তা ও ধর্ম"
    1 -> "প্রশ্ন ১০: তফশীলি জাতি (SC), উপজাতি (ST) ও জাতি"
    2 -> "প্রশ্ন ১১–১২: পিতা ও মাতার বিবরণ"
    3 -> "প্রশ্ন ১৩–১৪: প্রতিবন্ধকতা ও ভাষা"
    4 -> "প্রশ্ন ১৫–১৭: সাক্ষরতা ও শিক্ষা"
    5 -> "প্রশ্ন ১৮–২২: অর্থনৈতিক কাজ, পেশা ও শিল্প"
    6 -> "প্রশ্ন ২৩–২৫: অ-অর্থনৈতিক কাজ ও কর্মস্থলে যাতায়াত"
    7 -> "প্রশ্ন ২৬–২৯: জন্মস্থান ও স্থানান্তর"
    8 -> "প্রশ্ন ৩০: স্থায়ী বাসস্থানের ঠিকানা"
    9 -> "প্রশ্ন ৩১–৩৩: প্রজনন সংক্রান্ত তথ্য"
    10 -> "প্রশ্ন ৩৪–৩৬: কোভিড-১৯ টিকা, ব্যাঙ্ক ও মোবাইল"
    else -> "প্রশ্ন ৩৭–৪০: পরিচয়পত্র সংক্রান্ত তথ্য"
}
