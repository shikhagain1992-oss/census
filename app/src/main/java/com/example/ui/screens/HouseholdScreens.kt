package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.local.SelfEnumerationEntity
import com.example.data.reference.CodeDirectories
import com.example.data.security.AuthCrypto
import com.example.ui.HouseholdDraft
import com.example.ui.components.CensusTopBar
import com.example.ui.components.ConfidentialBadge
import com.example.ui.components.ManualCodeDropdown
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.SectionCard
import com.example.ui.components.WarningCalloutBox
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBlueLight
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.UUID

/** Census House Entry Screen matched closely to Manual p.61 screenshot. */
@Composable
fun CensusHouseEntryScreen(
    eb: EnumerationBlockEntity?,
    existingHouseholds: List<HouseholdEntity>,
    draft: HouseholdDraft,
    onDraftChange: ((HouseholdDraft) -> HouseholdDraft) -> Unit,
    onGetNextNewCensusHouse: suspend () -> String,
    onBack: () -> Unit,
    onSaveNonResidential: (HouseholdDraft) -> Unit,
    onProceedToSelfEnum: () -> Unit
) {
    BackHandler { onBack() }
    val scope = rememberCoroutineScope()
    var searchHead by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var hamletMode by remember { mutableStateOf("নতুন") }
    var showHloSetup by remember { mutableStateOf(false) }

    val existingBuildings = remember(existingHouseholds) { existingHouseholds.map { it.buildingNumber }.distinct().sorted() }
    val existingLineNumbers = remember(existingHouseholds) {
        existingHouseholds.map { it.lineNumber }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val existingHamlets = remember(existingHouseholds) { existingHouseholds.map { it.hamletLocality }.filter { it.isNotBlank() }.distinct() }
    val isNonResidentialState = draft.presentUse in listOf("অ-বাসগৃহ", "খালি", "তালাবদ্ধ", "ধ্বংসপ্রাপ্ত")

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("সেন্সাস গৃহের গণনা", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(14.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("গণনা ব্লক (EB) নম্বর : ${eb?.ebNumber ?: "—"}", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = { onDraftChange { HouseholdDraft() }; searchHead = ""; errorMsg = null },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("রিসেট করুন") }
            }
            Spacer(Modifier.height(8.dp))

            SectionCard {
                val existingCensusHouses = remember(existingHouseholds) {
                    existingHouseholds.map { it.censusHouseNumber }.filter { it.isNotBlank() }.distinct().sorted()
                }
                fun applyMatchedHousehold(found: HouseholdEntity) {
                    onDraftChange {
                        it.copy(
                            existingHouseholdId = found.householdId,
                            buildingNumber = found.buildingNumber,
                            censusHouseNumber = found.censusHouseNumber,
                            lineNumber = found.lineNumber,
                            householdNumber = found.householdNumber,
                            hloActualUse = found.hloActualUse,
                            hloMemberCount = found.hloMemberCount,
                            hloHeadName = found.hloHeadName,
                            presentUse = found.presentUse,
                            currentMemberCount = found.currentMemberCount.coerceAtLeast(1),
                            localAuthorityBuildingNo = found.localAuthorityBuildingNo,
                            hamletLocality = found.hamletLocality
                        )
                    }
                    errorMsg = null
                }

                // Search Method 1 (Manual p.61): By Head of Household Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchHead,
                        onValueChange = { searchHead = it },
                        placeholder = { Text("পরিবারের প্রধানের নাম খুঁজুন") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("search_head_input")
                    )
                    IconButton(onClick = {
                        val found = existingHouseholds.firstOrNull {
                            it.hloHeadName.contains(searchHead.trim(), ignoreCase = true) && searchHead.isNotBlank()
                        }
                        if (found != null) {
                            applyMatchedHousehold(found)
                        } else {
                            errorMsg = "এই নামে কোনো পূর্ববর্তী রেকর্ড পাওয়া যায়নি।"
                        }
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "খুঁজুন", tint = CensusBluePrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Search Method 2 (Manual p.61): Building Number (Dropdown if existing + manual input)
                if (existingBuildings.isNotEmpty()) {
                    ManualDropdown(
                        label = "পূর্ববর্তী বাড়ির নম্বর থেকে খুঁজুন (ঐচ্ছিক)",
                        selectedLabel = if (draft.buildingNumber in existingBuildings) draft.buildingNumber else "নির্বাচন করুন",
                        options = existingBuildings,
                        onSelected = { _, selectedBld ->
                            val matches = existingHouseholds.filter { it.buildingNumber == selectedBld }
                            if (matches.size == 1) {
                                applyMatchedHousehold(matches.first())
                            } else {
                                onDraftChange { it.copy(buildingNumber = selectedBld, isNewBuilding = false) }
                                errorMsg = null
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    ManualOutlinedField(
                        label = "বাড়ির নম্বর",
                        value = draft.buildingNumber,
                        onValueChange = { v -> onDraftChange { it.copy(buildingNumber = v) }; errorMsg = null },
                        placeholder = "যেমন: 001 বা 10/1",
                        modifier = Modifier.weight(1f),
                        testTag = "building_no_input"
                    )
                    Button(
                        onClick = {
                            val next = ((existingBuildings.mapNotNull { it.toIntOrNull() }.maxOrNull() ?: 0) + 1)
                                .toString().padStart(3, '0')
                            onDraftChange { it.copy(buildingNumber = next, isNewBuilding = true) }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) { Text("নতুন বাড়ি") }
                }
                Spacer(Modifier.height(10.dp))

                // Search Method 3 (Manual p.61): Census House Number (Dropdown if existing + manual input)
                if (existingCensusHouses.isNotEmpty()) {
                    ManualDropdown(
                        label = "পূর্ববর্তী সেন্সাস গৃহ নম্বর থেকে খুঁজুন (ঐচ্ছিক)",
                        selectedLabel = if (draft.censusHouseNumber in existingCensusHouses) draft.censusHouseNumber else "নির্বাচন করুন",
                        options = existingCensusHouses,
                        onSelected = { _, selectedCh ->
                            val matches = existingHouseholds.filter { it.censusHouseNumber == selectedCh }
                            if (matches.size == 1) {
                                applyMatchedHousehold(matches.first())
                            } else {
                                onDraftChange { it.copy(censusHouseNumber = selectedCh, isNewCensusHouse = false) }
                                errorMsg = null
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    ManualOutlinedField(
                        label = "সেন্সাস গৃহ নম্বর",
                        value = draft.censusHouseNumber,
                        onValueChange = { v -> onDraftChange { it.copy(censusHouseNumber = v) }; errorMsg = null },
                        placeholder = "যেমন: 0001 বা 9001",
                        modifier = Modifier.weight(1f),
                        testTag = "census_house_no_input"
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                val nextNew = onGetNextNewCensusHouse()
                                onDraftChange { it.copy(censusHouseNumber = nextNew, isNewCensusHouse = true) }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) { Text("নতুন গৃহ") }
                }
                Spacer(Modifier.height(6.dp))
                WarningCalloutBox(
                    "ম্যানুয়াল নোট (অসঙ্গতি চিহ্নিত): পৃ. ৩৮ ও ৫৮ অনুযায়ী নতুন সেন্সাস গৃহ নম্বর 9001+ থেকে শুরু হয়। তবে পৃ. ৩৯-এর টেবিলে 10/1-এর জন্য 0154, 0155 দেখানো হয়েছে।"
                )
                Spacer(Modifier.height(10.dp))

                // Separate Field 1: Line Number (লাইন নম্বর নির্বাচন করুন)
                Text(
                    text = "লাইন নম্বর নির্বাচন করুন",
                    style = MaterialTheme.typography.titleSmall,
                    color = CensusBluePrimary
                )
                Spacer(Modifier.height(4.dp))
                if (existingLineNumbers.isNotEmpty()) {
                    ManualDropdown(
                        label = "পূর্ববর্তী লাইন নম্বর থেকে বেছে নিন (ঐচ্ছিক)",
                        selectedLabel = draft.lineNumber.ifBlank { "নির্বাচন করুন" },
                        options = existingLineNumbers,
                        onSelected = { _, selectedLine ->
                            onDraftChange { it.copy(lineNumber = selectedLine) }
                            val match = existingHouseholds.firstOrNull { it.lineNumber == selectedLine }
                            if (match != null) {
                                onDraftChange {
                                    it.copy(
                                        lineNumber = selectedLine,
                                        buildingNumber = it.buildingNumber.ifBlank { match.buildingNumber },
                                        censusHouseNumber = it.censusHouseNumber.ifBlank { match.censusHouseNumber },
                                        householdNumber = it.householdNumber.ifBlank { match.householdNumber },
                                        hloActualUse = it.hloActualUse.ifBlank { match.hloActualUse },
                                        hloMemberCount = if (it.hloMemberCount == 0) match.hloMemberCount else it.hloMemberCount,
                                        hloHeadName = it.hloHeadName.ifBlank { match.hloHeadName }
                                    )
                                }
                            }
                            errorMsg = null
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                }
                ManualOutlinedField(
                    label = "লাইন নম্বর (ম্যানুয়াল উদাহরণ: 40)",
                    value = draft.lineNumber,
                    onValueChange = { v -> onDraftChange { it.copy(lineNumber = v) }; errorMsg = null },
                    placeholder = "যেমন: 40",
                    keyboardType = KeyboardType.Number,
                    testTag = "line_number_input"
                )
                Spacer(Modifier.height(12.dp))

                // Separate Field 2: Household Number as per HLO (গৃহ তালিকা প্রস্তুতকরণ এবং গণনা অনুযায়ী পরিবার নম্বর)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    ManualOutlinedField(
                        label = "গৃহ তালিকা প্রস্তুতকরণ ও গণনা অনুযায়ী পরিবার নম্বর",
                        value = draft.householdNumber,
                        onValueChange = { v -> onDraftChange { it.copy(householdNumber = v) }; errorMsg = null },
                        placeholder = "যেমন: 12 বা 001",
                        modifier = Modifier.weight(1f),
                        testTag = "household_no_input"
                    )
                    Button(
                        onClick = {
                            val maxHh = existingHouseholds.mapNotNull { it.householdNumber.toIntOrNull() }.maxOrNull() ?: 0
                            onDraftChange {
                                it.copy(
                                    householdNumber = (maxHh + 1).toString().padStart(3, '0'),
                                    isNewHousehold = true
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) { Text("নতুন পরিবার") }
                }
                Spacer(Modifier.height(6.dp))
                WarningCalloutBox(
                    "ট্রেনিং নোট: ম্যানুয়ালের ছবিতে লাইন নম্বর '40' ও পরিবার নম্বর '12' কেবল পূর্ববর্তী HLO তালিকার উদাহরণ। এখানে আগে থেকে কোনো সংখ্যা ফিক্সড নেই—আপনি দুটো আলাদাভাবে লিখতে বা আগের রেকর্ড থেকে বেছে নিতে পারবেন।"
                )
                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showHloSetup = !showHloSetup },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("toggle_hlo_setup_button")
                ) {
                    Text(
                        if (showHloSetup) "গৃহ তালিকা (AHL/HLO) তথ্য লুকান"
                        else "গৃহ তালিকা (AHL/HLO) পূর্ববর্তী তথ্য সেটআপ করুন (ঐচ্ছিক)"
                    )
                }

                if (showHloSetup) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CensusBlueLight.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "পূর্ববর্তী গৃহ তালিকা (HLO/AHL) অনুশীলনের তথ্য",
                                style = MaterialTheme.typography.labelLarge,
                                color = CensusBluePrimary
                            )
                            ManualOutlinedField(
                                label = "HLO অনুযায়ী পরিবারের প্রধানের নাম",
                                value = draft.hloHeadName,
                                onValueChange = { v -> onDraftChange { it.copy(hloHeadName = v) } },
                                placeholder = "যেমন: অনুশীলন প্রধানের নাম"
                            )
                            ManualDropdown(
                                label = "HLO অনুযায়ী প্রকৃত ব্যবহার",
                                selectedLabel = draft.hloActualUse.ifBlank { "নির্বাচন করুন" },
                                options = CodeDirectories.presentHouseUses,
                                onSelected = { _, v -> onDraftChange { it.copy(hloActualUse = v) } }
                            )
                            ManualOutlinedField(
                                label = "HLO অনুযায়ী সদস্য সংখ্যা",
                                value = if (draft.hloMemberCount == 0) "" else draft.hloMemberCount.toString(),
                                onValueChange = { raw ->
                                    val n = AuthCrypto.normalizeDigits(raw).filter { it.isDigit() }.toIntOrNull() ?: 0
                                    onDraftChange { it.copy(hloMemberCount = n) }
                                },
                                placeholder = "যেমন: 4",
                                keyboardType = KeyboardType.Number
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (!showHloSetup && (draft.hloHeadName.isNotBlank() || draft.hloActualUse.isNotBlank())) {
                    Surface(color = CensusBlueLight.copy(alpha = 0.5f), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp)) {
                            Text("গৃহ তালিকা (AHL) অনুযায়ী:", style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
                            Text("প্রকৃত ব্যবহার: ${draft.hloActualUse.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                            Text("সদস্যের সংখ্যা: ${draft.hloMemberCount}", style = MaterialTheme.typography.bodySmall)
                            Text("পরিবারের প্রধান: ${draft.hloHeadName.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text("জনসংখ্যা গণনা (PE) অনুযায়ী", style = MaterialTheme.typography.titleSmall, color = CensusBluePrimary)
                Spacer(Modifier.height(8.dp))

                ManualDropdown(
                    label = "সেন্সাস গৃহের বর্তমান ব্যবহার",
                    selectedLabel = draft.presentUse,
                    options = CodeDirectories.presentHouseUses,
                    onSelected = { _, v -> onDraftChange { it.copy(presentUse = v) } }
                )

                if (draft.presentUse == "প্রাতিষ্ঠানিক") {
                    Spacer(Modifier.height(8.dp))
                    ManualOutlinedField(
                        label = "প্রতিষ্ঠানের সংক্ষিপ্ত বিবরণ (পৃ. ৫৮, ১৬৪)",
                        value = draft.institutionalDetails,
                        onValueChange = { v -> onDraftChange { it.copy(institutionalDetails = v) } },
                        placeholder = "যেমন: ছাত্রাবাস, বৃদ্ধাশ্রম, হোটেল"
                    )
                }

                if (!isNonResidentialState) {
                    Spacer(Modifier.height(8.dp))
                    ManualOutlinedField(
                        label = "পরিবারে বর্তমানে সদস্যের সংখ্যা",
                        value = draft.currentMemberCount.toString(),
                        onValueChange = { raw ->
                            val n = AuthCrypto.normalizeDigits(raw).filter { it.isDigit() }.toIntOrNull() ?: 0
                            onDraftChange { it.copy(currentMemberCount = n) }
                        },
                        keyboardType = KeyboardType.Number,
                        testTag = "member_count_input"
                    )
                }

                Spacer(Modifier.height(8.dp))
                ManualOutlinedField(
                    label = "স্থানীয় কর্তৃপক্ষ দ্বারা প্রদত্ত বাড়ির নম্বর",
                    value = draft.localAuthorityBuildingNo,
                    onValueChange = { v -> onDraftChange { it.copy(localAuthorityBuildingNo = v) } },
                    placeholder = "যদি থাকে"
                )
                Spacer(Modifier.height(8.dp))
                if (existingHamlets.isNotEmpty()) {
                    ManualDropdown(
                        label = "হ্যামলেট/পাড়া/এলাকা নির্বাচন (পুনরাবৃত্তি বা নতুন — পৃ. ৬০)",
                        selectedLabel = hamletMode,
                        options = listOf("নতুন") + existingHamlets.map { "পুনরাবৃত্তি: $it" },
                        onSelected = { idx, label ->
                            hamletMode = label
                            if (idx > 0) onDraftChange { it.copy(hamletLocality = existingHamlets[idx - 1]) }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                }
                ManualOutlinedField(
                    label = "হ্যামলেট/পাড়া/এলাকা/অঞ্চলের নাম",
                    value = draft.hamletLocality,
                    onValueChange = { v -> onDraftChange { it.copy(hamletLocality = v) } },
                    placeholder = "পাড়া/মহল্লার নাম লিখুন"
                )

                if (!errorMsg.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        when {
                            draft.buildingNumber.isBlank() -> errorMsg = "বাড়ির নম্বর লিখুন।"
                            draft.censusHouseNumber.isBlank() -> errorMsg = "সেন্সাস গৃহ নম্বর লিখুন।"
                            !isNonResidentialState && draft.householdNumber.isBlank() -> errorMsg = "পরিবার নম্বর লিখুন।"
                            !isNonResidentialState && draft.currentMemberCount < 1 -> errorMsg = "পরিবারের সদস্য সংখ্যা কমপক্ষে ১ হতে হবে।"
                            isNonResidentialState -> onSaveNonResidential(draft)
                            else -> onProceedToSelfEnum()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("census_house_next_button")
                ) {
                    Text(if (isNonResidentialState) "সদস্যের বিবরণ সেভ করুন" else "এগিয়ে যান")
                }
            }
        }
    }
}

/** Self-Enumeration Screen matched to Manual p.63 screenshot. */
@Composable
fun SelfEnumerationScreen(
    draft: HouseholdDraft,
    seList: List<SelfEnumerationEntity>,
    onBack: () -> Unit,
    onContinue: (hasSe: Boolean, seId: String) -> Unit,
    onConfirmMatchedSe: (seId: String) -> Unit = { seId -> onContinue(true, seId) }
) {
    BackHandler { onBack() }
    var hasSe by remember { mutableStateOf(draft.hasSelfEnumerated) }
    var seId by remember { mutableStateOf(draft.seId) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val matched = remember(seId, seList) {
        seList.firstOrNull { it.seId.equals(seId.trim(), true) }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("স্ব-গণনা (Self-Enumeration)", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard {
                Text("পরিবারটি কি স্ব-গণনা করেছে?", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { hasSe = true; errorMsg = null },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasSe) CensusBluePrimary else Color(0xFFE0E6EE),
                            contentColor = if (hasSe) SurfaceWhite else TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("se_yes_button")
                    ) { Text("হ্যাঁ") }
                    Button(
                        onClick = { hasSe = false; errorMsg = null },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!hasSe) CensusBluePrimary else Color(0xFFE0E6EE),
                            contentColor = if (!hasSe) SurfaceWhite else TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("se_no_button")
                    ) { Text("না") }
                }

                if (hasSe) {
                    Spacer(Modifier.height(16.dp))
                    ManualOutlinedField(
                        label = "আপনার স্ব-গণনা আইডি (SE ID) লিখুন",
                        value = seId,
                        onValueChange = { seId = it.uppercase(); errorMsg = null },
                        placeholder = "PXXXXXXXXXX (১১ অক্ষর)",
                        maxLength = 11,
                        testTag = "se_id_input"
                    )
                    Spacer(Modifier.height(6.dp))
                    WarningCalloutBox("নিয়ম (পৃ. ৬৩): SE ID অবশ্যই 'P' অক্ষর দিয়ে শুরু হওয়া ১১ অক্ষরের হতে হবে।")
                    if (matched != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = CensusBlueLight,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CensusBluePrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SE রেকর্ড পাওয়া গেছে: ${matched.seId}", style = MaterialTheme.typography.titleSmall, color = CensusBluePrimary)
                                Text("বাড়ি: ${matched.buildingNumber} | গৃহ: ${matched.censusHouseNumber}", style = MaterialTheme.typography.bodySmall)
                                Text("প্রধান: ${matched.headName} • সদস্য: ${matched.memberCount}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "অবস্থা: ${if (matched.verified) "যাচাইকৃত ✓" else "যাচাই অপেক্ষমাণ"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (matched.verified) SuccessGreen else CensusBluePrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = { onConfirmMatchedSe(matched.seId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("se_confirm_submit_button")
                                ) {
                                    Text("তথ্য নিশ্চিত ও সাবমিট করুন (পৃ. ৬৩)")
                                }
                            }
                        }
                    } else if (AuthCrypto.isValidSeId(seId)) {
                        Spacer(Modifier.height(8.dp))
                        WarningCalloutBox("এই SE ID-টি ডাউনলোড করা তালিকায় মেলেনি — এগিয়ে গেলে নতুন SE রেকর্ড হিসেবে নথিভুক্ত হবে।")
                    }
                }

                if (!errorMsg.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Surface(color = SurfaceWhite, shadowElevation = 6.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("পিছিয়ে যান") }
                Button(
                    onClick = {
                        if (hasSe && !AuthCrypto.isValidSeId(seId)) {
                            errorMsg = "SE ID অবশ্যই 'P' দিয়ে শুরু হওয়া ১১ অক্ষরের হতে হবে।"
                        } else {
                            onContinue(hasSe, seId)
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("se_continue_button")
                ) { Text(if (hasSe && matched != null) "সম্পাদনা / Q1–Q6" else "এগিয়ে যান") }
            }
        }
    }
}

/** Member List Screen matched closely to Manual p.72 screenshot. */
@Composable
fun MemberListScreen(
    household: HouseholdEntity?,
    members: List<HouseholdMemberEntity>,
    onBack: () -> Unit,
    onAddMember: () -> Unit,
    onEditBasic: (String) -> Unit,
    onOpenQuestions: (String) -> Unit,
    onDeleteMember: (HouseholdMemberEntity) -> Unit,
    onOpenSummaryAndSign: () -> Unit
) {
    BackHandler { onBack() }
    val activeMembers = remember(members) { members.filter { !it.isDeletedInRevisional } }
    val allComplete = activeMembers.isNotEmpty() && activeMembers.all { it.isComplete }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("তথ্য আপডেট করুন (সদস্য তালিকা)", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(modifier = Modifier.weight(1f).padding(14.dp).widthIn(max = 580.dp).align(Alignment.CenterHorizontally)) {
            Button(
                onClick = onAddMember,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_member_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("+ নতুন সদস্য যোগ করুন")
            }
            Spacer(Modifier.height(10.dp))
            if (household != null) {
                val linePart = if (household.lineNumber.isNotBlank()) "লাইন: ${household.lineNumber} | " else ""
                Text(
                    "${linePart}বাড়ি: ${household.buildingNumber} | সেন্সাস গৃহ: ${household.censusHouseNumber} | পরিবার: ${household.householdNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                val expected = household.currentMemberCount
                if (expected > 0) {
                    Text(
                        "সদস্য যোগ হয়েছে: ${activeMembers.size} / $expected জন",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activeMembers.size >= expected) SuccessGreen else CensusBluePrimary
                    )
                    if (activeMembers.size < expected) {
                        Spacer(Modifier.height(6.dp))
                        WarningCalloutBox("আরও ${expected - activeMembers.size} জন সদস্য যোগ করতে উপরের '+ নতুন সদস্য যোগ করুন' বাটনে ট্যাপ করুন।")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (members.isEmpty()) {
                SectionCard {
                    Text("প্রথমে পরিবারের প্রধানের (ক্রমিক সংখ্যা ১) তথ্য যোগ করুন।", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(members, key = { it.memberId }) { member ->
                        val relLabel = CodeDirectories.relationships.firstOrNull { it.code == member.q2RelationshipCode }?.label ?: "নির্বাচিত নয়"
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (member.isDeletedInRevisional) Color(0xFFF3F3F3) else SurfaceWhite,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderNeutral)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ক্রমিক সংখ্যা : ${member.serialNumber}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text("নাম : ${member.q1Name}", style = MaterialTheme.typography.titleSmall)
                                    Text("পরিবারের প্রধানের সাথে সম্পর্ক : $relLabel", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    val statusText = when {
                                        member.isDeletedInRevisional -> "রিভিশনাল রাউন্ডে মৃত (${member.deletionReason})"
                                        member.isComplete -> "সম্পূর্ণ"
                                        else -> "অসম্পূর্ণ"
                                    }
                                    val statusColor = when {
                                        member.isDeletedInRevisional -> TextSecondary
                                        member.isComplete -> SuccessGreen
                                        else -> AlertRed
                                    }
                                    Text("অবস্থা : $statusText", style = MaterialTheme.typography.labelLarge, color = statusColor)
                                }
                                if (!member.isDeletedInRevisional) {
                                    IconButton(onClick = { onDeleteMember(member) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "মুছে ফেলুন", tint = AlertRed)
                                    }
                                    IconButton(onClick = { onEditBasic(member.memberId) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "এডিট করুন", tint = CensusBluePrimary)
                                    }
                                    IconButton(onClick = { onOpenQuestions(member.memberId) }, modifier = Modifier.testTag("member_forward_${member.serialNumber}")) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "প্রশ্ন ৭ থেকে পূরণ করুন", tint = CensusBluePrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (activeMembers.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onOpenSummaryAndSign,
                    colors = ButtonDefaults.buttonColors(containerColor = if (allComplete) SuccessGreen else CensusBluePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("proceed_signature_button")
                ) {
                    Text(if (allComplete) "স্বাক্ষর করুন ও পরিবার সেভ করুন" else "উত্তরদাতা ও গণনাকারীর স্বাক্ষরে যান")
                }
            }
        }
    }
}

/** Q1-Q6 General Information Screen matched closely to Manual p.64 screenshot & workflow. */
@Composable
fun MemberBasicQ1To6Screen(
    household: HouseholdEntity?,
    householdId: String,
    ownerUserId: String,
    existingMember: HouseholdMemberEntity?,
    allMembers: List<HouseholdMemberEntity>,
    initialSerial: Int? = null,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSave: (HouseholdMemberEntity) -> Unit,
    onSaveAndReturnToList: (HouseholdMemberEntity) -> Unit = onSave,
    onProceedToList: () -> Unit = onBack,
    onNotify: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val activeMembers = remember(allMembers) {
        allMembers.filter { !it.isDeletedInRevisional }.sortedBy { it.serialNumber }
    }
    val expectedCount = (household?.currentMemberCount ?: 1).coerceAtLeast(1)
    val maxSerial = maxOf(
        expectedCount,
        (activeMembers.maxOfOrNull { it.serialNumber } ?: 0) + 1
    ).coerceAtLeast(1)
    val serialSlots = remember(maxSerial) { (1..maxSerial).toList() }

    val startSerial = remember(existingMember?.memberId, initialSerial) {
        existingMember?.serialNumber
            ?: initialSerial?.coerceIn(1, maxSerial)
            ?: (1..expectedCount).firstOrNull { slot -> activeMembers.none { it.serialNumber == slot } }
            ?: ((activeMembers.maxOfOrNull { it.serialNumber } ?: 0) + 1)
    }

    var selectedSerial by remember(existingMember?.memberId, initialSerial) { mutableStateOf(startSerial) }
    val currentMember = remember(activeMembers, selectedSerial) {
        activeMembers.firstOrNull { it.serialNumber == selectedSerial }
    }

    var name by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q1Name.orEmpty()) }
    var relCode by remember(selectedSerial, currentMember?.memberId) {
        mutableStateOf(currentMember?.q2RelationshipCode ?: if (selectedSerial == 1) "01" else "")
    }
    var genderCode by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q3GenderCode.orEmpty()) }
    var dobDay by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q4aDobDay.orEmpty()) }
    var dobMonth by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q4aDobMonth.orEmpty()) }
    var dobYear by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q4aDobYear.orEmpty()) }
    var age by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q4bAge.orEmpty()) }
    var maritalCode by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q5MaritalStatusCode.orEmpty()) }
    var marriageAge by remember(selectedSerial, currentMember?.memberId) { mutableStateOf(currentMember?.q6AgeAtMarriage.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val isUnmarried = maritalCode == "1"
    val savedExpectedCount = (1..expectedCount).count { slot -> activeMembers.any { it.serialNumber == slot } }
    val allExpectedBasicSaved = savedExpectedCount >= expectedCount

    // Auto-calculate age as of 01 March 2027 whenever DOB changes
    LaunchedEffect(dobDay, dobMonth, dobYear) {
        if (dobYear.length == 4) {
            CodeDirectories.computeAgeFromDob(dobDay, dobMonth, dobYear)?.let { computed ->
                age = computed.toString()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("সাধারণ তথ্য", showBack = true, onBack = onBack, showHome = true, onHome = onHome, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(14.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            ConfidentialBadge()
            SectionCard {
                // Exact PE Manual p.64 Serial Number Dropdown
                val serialOptions = serialSlots.map { slot ->
                    val existing = activeMembers.firstOrNull { it.serialNumber == slot }
                    when {
                        existing != null -> "$slot — ${existing.q1Name} (সংরক্ষিত ✓)"
                        slot == 1 -> "$slot — পরিবারের প্রধান (নতুন)"
                        else -> "$slot — নতুন সদস্য"
                    }
                }
                val selectedIdx = (selectedSerial - 1).coerceIn(0, (serialOptions.size - 1).coerceAtLeast(0))
                ManualDropdown(
                    label = "সদস্যের ক্রমিক সংখ্যা",
                    selectedLabel = serialOptions.getOrElse(selectedIdx) { selectedSerial.toString() },
                    options = serialOptions,
                    onSelected = { idx, _ ->
                        selectedSerial = serialSlots[idx]
                        errorMsg = null
                    }
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "পরিবারের মোট সদস্য: $expectedCount জন • সাধারণ তথ্য (১–৬) সংরক্ষিত: $savedExpectedCount / $expectedCount জন",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (allExpectedBasicSaved) SuccessGreen else CensusBluePrimary
                )
                if (selectedSerial == 1 && currentMember == null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "ম্যানুয়াল নিয়ম (পৃ. ৬৫): সবার প্রথমে পরিবারের প্রধানের (ক্রমিক ১) তথ্য নথিভুক্ত করুন।",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(10.dp))

                ManualOutlinedField(
                    label = "১. ব্যক্তির পূর্ণ নাম কী? (Mr./Mrs./শ্রী/শ্রীমতী লিখবেন না)",
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    placeholder = "পূর্ণ নাম লিখুন",
                    testTag = "q1_name_input"
                )
                Spacer(Modifier.height(10.dp))

                ManualCodeDropdown(
                    label = "২. পরিবারের প্রধানের সাথে এই ব্যক্তির সম্পর্ক কী?",
                    selectedCode = relCode,
                    options = CodeDirectories.relationships,
                    searchable = true,
                    onSelected = { relCode = it.code; errorMsg = null }
                )
                Spacer(Modifier.height(10.dp))

                Text("৩. এই ব্যক্তির লিঙ্গ কী?", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                CodeDirectories.genders.forEach { g ->
                    ManualRadioRow(g.label, genderCode == g.code, { genderCode = g.code; errorMsg = null })
                }
                Spacer(Modifier.height(8.dp))

                Text("৪(ক). এই ব্যক্তির জন্ম তারিখ কত? (DD / MM / YYYY — দিন অজানা হলে 00)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManualOutlinedField("", dobDay, { dobDay = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(2) }, placeholder = "DD", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    ManualOutlinedField("", dobMonth, { dobMonth = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(2) }, placeholder = "MM", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    ManualOutlinedField("", dobYear, { dobYear = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(4) }, placeholder = "YYYY", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1.4f))
                }
                Spacer(Modifier.height(10.dp))

                ManualOutlinedField(
                    label = "৪(খ). ০১ মার্চ ২০২৭ তারিখে এই ব্যক্তির বয়স কত? (পূর্ণ হওয়া বছরে; <১ বছর হলে 0)",
                    value = age,
                    onValueChange = { raw ->
                        age = AuthCrypto.normalizeDigits(raw).filter { it.isDigit() }.take(3)
                        if (dobYear.isBlank() && age.isNotBlank()) {
                            dobYear = CodeDirectories.approxBirthYearFromAge(age)
                        }
                        errorMsg = null
                    },
                    keyboardType = KeyboardType.Number,
                    testTag = "q4b_age_input"
                )
                Spacer(Modifier.height(6.dp))
                WarningCalloutBox("বয়স ০১ মার্চ ২০২৭ তারিখ অনুযায়ী গণনা করা হয়েছে।")
                Spacer(Modifier.height(10.dp))

                ManualCodeDropdown(
                    label = "৫. এই ব্যক্তির বর্তমান বৈবাহিক অবস্থা কী?",
                    selectedCode = maritalCode,
                    options = CodeDirectories.maritalStatuses,
                    onSelected = {
                        maritalCode = it.code
                        if (it.code == "1") marriageAge = ""
                        errorMsg = null
                    }
                )
                Spacer(Modifier.height(10.dp))

                ManualOutlinedField(
                    label = "৬. বিবাহের সময় এই ব্যক্তির বয়স কত ছিল? (যাদের কখনো বিয়ে হয়নি তাদের জন্য প্রযোজ্য নয়)",
                    value = marriageAge,
                    onValueChange = {
                        marriageAge = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(2)
                        errorMsg = null
                    },
                    enabled = maritalCode.isNotBlank() && !isUnmarried,
                    keyboardType = KeyboardType.Number,
                    placeholder = if (isUnmarried) "প্রযোজ্য নয়" else "বয়স লিখুন"
                )

                if (!errorMsg.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(16.dp))

                fun buildSavedMemberIfValid(): HouseholdMemberEntity? {
                    val lower = name.trim().lowercase()
                    val ageInt = age.toIntOrNull()
                    val marAgeInt = marriageAge.toIntOrNull()
                    return when {
                        name.trim().isBlank() -> { errorMsg = "১. ব্যক্তির নাম লিখুন।"; null }
                        lower.startsWith("mr.") || lower.startsWith("mrs.") || lower.startsWith("ms.") ||
                            lower.startsWith("shri ") || name.trim().startsWith("শ্রী ") ||
                            name.trim().startsWith("শ্রীমতী ") || name.trim().startsWith("ডাঃ") -> {
                            errorMsg = "নামের আগে Mr./Mrs./শ্রী/শ্রীমতী/ডাঃ উপাধি ব্যবহার করবেন না (পৃ. ৬৫)।"
                            null
                        }
                        relCode.isBlank() -> { errorMsg = "২. পরিবারের প্রধানের সাথে সম্পর্ক নির্বাচন করুন।"; null }
                        genderCode.isBlank() -> { errorMsg = "৩. লিঙ্গ নির্বাচন করুন।"; null }
                        age.isBlank() || ageInt == null -> { errorMsg = "৪(খ). বয়স লিখুন অথবা জন্মসাল দিন।"; null }
                        maritalCode.isBlank() -> { errorMsg = "৫. বর্তমান বৈবাহিক অবস্থা নির্বাচন করুন।"; null }
                        !isUnmarried && marAgeInt != null && marAgeInt > ageInt -> {
                            errorMsg = "৬. বিবাহের সময় বয়স ($marAgeInt) বর্তমান বয়সের ($ageInt) চেয়ে বেশি হতে পারে না।"
                            null
                        }
                        else -> {
                            (currentMember ?: HouseholdMemberEntity(
                                memberId = UUID.randomUUID().toString(),
                                householdId = householdId,
                                ownerUserId = ownerUserId,
                                serialNumber = selectedSerial
                            )).copy(
                                serialNumber = selectedSerial,
                                q1Name = name.trim(),
                                q2RelationshipCode = relCode,
                                q3GenderCode = genderCode,
                                q4aDobDay = dobDay,
                                q4aDobMonth = dobMonth,
                                q4aDobYear = dobYear,
                                q4bAge = age,
                                q5MaritalStatusCode = maritalCode,
                                q6AgeAtMarriage = if (isUnmarried) "" else marriageAge,
                                q15aLiteracyCode = if (ageInt <= 6) "2" else (currentMember?.q15aLiteracyCode.orEmpty())
                            )
                        }
                    }
                }

                // Exact Manual p.64 button: Save current member (auto-advances to next unsaved serial)
                Button(
                    onClick = {
                        buildSavedMemberIfValid()?.let { saved ->
                            val nextUnsaved = (1..expectedCount).firstOrNull { slot ->
                                slot != saved.serialNumber && activeMembers.none { it.serialNumber == slot }
                            }
                            if (nextUnsaved != null) {
                                onSaveAndReturnToList(saved)
                                selectedSerial = nextUnsaved
                                onNotify("সদস্য ${saved.serialNumber} (${saved.q1Name}) সংরক্ষিত হয়েছে। এখন সদস্য $nextUnsaved-এর তথ্য লিখুন।")
                            } else {
                                onSaveAndReturnToList(saved)
                                onNotify("সদস্য ${saved.serialNumber} (${saved.q1Name}) সংরক্ষিত হয়েছে। এবার ৭ নম্বর প্রশ্ন থেকে পূরণ করুন।")
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("q1_6_save_button")
                ) {
                    val hasMoreToFill = (1..expectedCount).any { slot ->
                        slot != selectedSerial && activeMembers.none { it.serialNumber == slot }
                    }
                    Text(
                        if (hasMoreToFill) "সেভ করুন (পরবর্তী সদস্য পূরণ করুন)"
                        else "সেভ করুন"
                    )
                }

                Spacer(Modifier.height(8.dp))
                // Exact Manual p.64 second action: "7 নম্বর প্রশ্ন থেকে সদস্যের বিবরণ লিখুন"
                if (activeMembers.isNotEmpty() || currentMember != null) {
                    Button(
                        onClick = {
                            if (allExpectedBasicSaved && name.isNotBlank() && currentMember != null) {
                                val built = buildSavedMemberIfValid()
                                if (built != null) {
                                    onSaveAndReturnToList(built)
                                    onProceedToList()
                                }
                            } else {
                                onProceedToList()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (allExpectedBasicSaved) SuccessGreen else CensusBluePrimary.copy(alpha = 0.88f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("q1_6_go_q7_list_button")
                    ) {
                        Text("৭ নম্বর প্রশ্ন থেকে সদস্যের বিবরণ লিখুন")
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { buildSavedMemberIfValid()?.let { onSave(it) } },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("q1_6_direct_q7_button")
                ) {
                    Text("এই সদস্যের প্রশ্ন ৭–৪০ এখনই শুরু করুন")
                }
            }
        }
    }
}
