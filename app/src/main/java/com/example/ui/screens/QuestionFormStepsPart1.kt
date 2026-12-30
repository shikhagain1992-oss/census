package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdMemberEntity
import com.example.data.reference.CodeDirectories
import com.example.data.reference.CodeOption
import com.example.ui.components.ManualCheckboxRow
import com.example.ui.components.ManualCodeDropdown
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.PredictiveTextField
import com.example.ui.components.SectionCard
import com.example.ui.components.WarningCalloutBox
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun Step0Q7ToQ9(
    draft: HouseholdMemberEntity,
    allMembers: List<HouseholdMemberEntity>,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val canHaveSpouse = draft.q5MaritalStatusCode !in listOf("1", "5")
    var externalSpouse by remember { mutableStateOf("") }
    val selectedSpouses = remember(draft.q7SpouseNames) {
        draft.q7SpouseNames.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }
    val candidateSpouses = remember(allMembers, draft.memberId) {
        allMembers.filter {
            it.memberId != draft.memberId &&
                !it.isDeletedInRevisional &&
                it.q5MaritalStatusCode !in listOf("1", "5")
        }
    }

    SectionCard(title = "প্রশ্ন ৭: স্বামী বা স্ত্রীর নাম কী? (প্রযোজ্য হলে)") {
        if (!canHaveSpouse) {
            WarningCalloutBox("অবিবাহিত (১) বা বিবাহবিচ্ছিন্ন (৫) ব্যক্তির ক্ষেত্রে প্রশ্ন ৭ প্রযোজ্য নয়।")
        } else {
            Text(
                "একই পরিবারের সদস্য হলে নির্বাচন করুন বা বাইরে থাকলে নাম যোগ করুন (একাধিক স্বামী/স্ত্রী সম্ভব)।",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            candidateSpouses.forEach { m ->
                val isChecked = selectedSpouses.contains(m.q1Name)
                ManualCheckboxRow(
                    label = "${m.serialNumber} - ${m.q1Name.ifBlank { "নাম নেই" }}",
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        val updated = if (checked) selectedSpouses + m.q1Name else selectedSpouses - m.q1Name
                        onChange(draft.copy(q7SpouseNames = updated.joinToString(", ")))
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManualOutlinedField(
                    label = "অন্যান্য / বাইরে থাকা স্বামী বা স্ত্রীর নাম",
                    value = externalSpouse,
                    onValueChange = { externalSpouse = it },
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val trimmed = externalSpouse.trim()
                        if (trimmed.isNotBlank()) {
                            onChange(draft.copy(q7SpouseNames = (selectedSpouses + trimmed).joinToString(", ")))
                            externalSpouse = ""
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("যোগ করুন")
                }
            }
            if (selectedSpouses.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "নির্বাচিত: ${selectedSpouses.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CensusBluePrimary
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ৮: এই ব্যক্তির জাতীয়তা কী?") {
        Text(
            "দ্রষ্টব্য: ম্যানুয়ালের পৃষ্ঠা ৭৩–৭৪-এ মুদ্রণজনিত ত্রুটিতে 'প্রশ্ন ৪' ছাপা আছে; এটি আসলে প্রশ্ন ৮ (জাতীয়তা)।",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        ManualCodeDropdown(
            label = "জাতীয়তা নির্বাচন করুন",
            selectedCode = draft.q8NationalityCode.ifBlank { "IN" },
            options = CodeDirectories.countries,
            searchable = true,
            onSelected = { opt ->
                onChange(
                    draft.copy(
                        q8NationalityCode = opt.code,
                        q8NationalityOther = if (opt.code == "99") draft.q8NationalityOther else ""
                    )
                )
            }
        )
        if (draft.q8NationalityCode == "99") {
            Spacer(Modifier.height(8.dp))
            ManualOutlinedField(
                label = "অন্য দেশের নাম উল্লেখ করুন",
                value = draft.q8NationalityOther,
                onValueChange = { onChange(draft.copy(q8NationalityOther = it)) }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ৯: এই ব্যক্তি কোন ধর্মের অনুসারী?") {
        CodeDirectories.religions.forEach { rel ->
            ManualRadioRow(
                label = rel.display,
                selected = draft.q9ReligionCode == rel.code,
                onClick = {
                    val allowSc = rel.code in listOf("1", "4", "5")
                    onChange(
                        draft.copy(
                            q9ReligionCode = rel.code,
                            q9ReligionOther = if (rel.code == "OTHER") draft.q9ReligionOther else "",
                            q10aIsSc = if (allowSc) draft.q10aIsSc else "না",
                            q10aScName = if (allowSc) draft.q10aScName else ""
                        )
                    )
                }
            )
        }
        if (draft.q9ReligionCode == "OTHER") {
            Spacer(Modifier.height(8.dp))
            PredictiveTextField(
                label = "অন্যান্য ধর্মের নাম লিখুন",
                value = draft.q9ReligionOther,
                suggestions = CodeDirectories.religionSuggestions,
                onValueChange = { onChange(draft.copy(q9ReligionOther = it)) }
            )
        }
    }
}

@Composable
internal fun Step1Q10(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val scAllowed = draft.q9ReligionCode in listOf("1", "4", "5")

    SectionCard(title = "প্রশ্ন ১০(ক): এই ব্যক্তি কি তফশীলি জাতি (SC)?") {
        if (!scAllowed) {
            WarningCalloutBox("ম্যানুয়াল নিয়ম: কেবলমাত্র হিন্দু (১), শিখ (৪) অথবা বৌদ্ধ (৫) ধর্মাবলম্বীদের ক্ষেত্রেই তফশীলি জাতি (SC) প্রযোজ্য।")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("হ্যাঁ", "না").forEach { ans ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (draft.q10aIsSc == ans) CensusBluePrimary else BorderNeutral),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(enabled = scAllowed) {
                            onChange(
                                draft.copy(
                                    q10aIsSc = ans,
                                    q10aScName = if (ans == "হ্যাঁ") draft.q10aScName else "",
                                    q10cCasteChoice = if (ans == "হ্যাঁ") "" else draft.q10cCasteChoice,
                                    q10cCasteName = if (ans == "হ্যাঁ") "" else draft.q10cCasteName
                                )
                            )
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        ManualRadioRow(
                            label = ans,
                            selected = if (!scAllowed) ans == "না" else draft.q10aIsSc == ans,
                            enabled = scAllowed,
                            onClick = {
                                onChange(
                                    draft.copy(
                                        q10aIsSc = ans,
                                        q10aScName = if (ans == "হ্যাঁ") draft.q10aScName else "",
                                        q10cCasteChoice = if (ans == "হ্যাঁ") "" else draft.q10cCasteChoice,
                                        q10cCasteName = if (ans == "হ্যাঁ") "" else draft.q10cCasteName
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
        if (scAllowed && draft.q10aIsSc == "হ্যাঁ") {
            Spacer(Modifier.height(8.dp))
            ManualDropdown(
                label = "তফশীলি জাতির নাম (প্রশিক্ষণ নমুনা তালিকা)",
                selectedLabel = draft.q10aScName,
                options = CodeDirectories.scSamples.map { it.label },
                onSelected = { _, label -> onChange(draft.copy(q10aScName = label)) }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ১০(খ): এই ব্যক্তি কি তফশীলি উপজাতি (ST)?") {
        Text(
            "তফশীলি উপজাতি (ST) যেকোনো ধর্মের ব্যক্তির ক্ষেত্রেই (ধর্ম না থাকলেও) প্রযোজ্য।",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        ManualRadioRow(label = "হ্যাঁ", selected = draft.q10bIsSt == "হ্যাঁ", onClick = {
            onChange(draft.copy(q10bIsSt = "হ্যাঁ", q10cCasteChoice = "", q10cCasteName = ""))
        })
        ManualRadioRow(label = "না", selected = draft.q10bIsSt == "না", onClick = {
            onChange(draft.copy(q10bIsSt = "না", q10bStName = ""))
        })
        if (draft.q10bIsSt == "হ্যাঁ") {
            Spacer(Modifier.height(8.dp))
            ManualDropdown(
                label = "তফশীলি উপজাতির নাম (প্রশিক্ষণ নমুনা তালিকা)",
                selectedLabel = draft.q10bStName,
                options = CodeDirectories.stSamples.map { it.label },
                onSelected = { _, label -> onChange(draft.copy(q10bStName = label)) }
            )
        }
    }

    val notScOrSt = !(scAllowed && draft.q10aIsSc == "হ্যাঁ") && draft.q10bIsSt != "হ্যাঁ"
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ১০(গ): যদি এই রাজ্য/কেন্দ্রশাসিত অঞ্চলের তফশীলি জাতি (SC) বা তফশীলি উপজাতি (ST)-এর তালিকাভুক্ত না হন, তবে জাতি কী?") {
        if (!notScOrSt) {
            WarningCalloutBox("ম্যানুয়াল নিয়ম (পৃ. ৭৭): প্রশ্ন ১০(ক) অথবা ১০(খ)-এ 'হ্যাঁ' নির্বাচিত হওয়ায় প্রশ্ন ১০(গ) প্রযোজ্য নয়।")
        } else {
            ManualRadioRow(
                label = "জাতির নাম উল্লেখ করুন",
                selected = draft.q10cCasteChoice == "NAME",
                onClick = { onChange(draft.copy(q10cCasteChoice = "NAME")) }
            )
            ManualRadioRow(
                label = "জাতির নাম নথিভুক্ত করতে চান না",
                selected = draft.q10cCasteChoice == "DECLINED",
                onClick = { onChange(draft.copy(q10cCasteChoice = "DECLINED", q10cCasteName = "")) }
            )
            ManualRadioRow(
                label = "কোনো জাতি নেই",
                selected = draft.q10cCasteChoice == "NONE",
                onClick = { onChange(draft.copy(q10cCasteChoice = "NONE", q10cCasteName = "")) }
            )
            if (draft.q10cCasteChoice == "NAME") {
                Spacer(Modifier.height(6.dp))
                ManualOutlinedField(
                    label = "জাতির নাম লিখুন",
                    value = draft.q10cCasteName,
                    onValueChange = { onChange(draft.copy(q10cCasteName = it)) }
                )
            }
        }
    }
}

@Composable
internal fun Step2Q11ToQ12(
    draft: HouseholdMemberEntity,
    allMembers: List<HouseholdMemberEntity>,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val others = remember(allMembers, draft.memberId) {
        allMembers.filter { it.memberId != draft.memberId && !it.isDeletedInRevisional }
    }

    ParentSection(
        title = "প্রশ্ন ১১: এই ব্যক্তির পিতার বিবরণ কী? (নাম, জন্ম তারিখ, জন্মস্থান ও ধর্ম)",
        inHousehold = draft.q11FatherInHousehold,
        selectedMemberId = draft.q11FatherMemberId,
        name = draft.q11FatherName,
        dob = draft.q11FatherDob,
        birthScope = draft.q11FatherBirthScope,
        stateCode = draft.q11FatherStateCode,
        districtCode = draft.q11FatherDistrictCode,
        placeName = draft.q11FatherPlaceName,
        countryCode = draft.q11FatherCountryCode,
        religionCode = draft.q11FatherReligionCode,
        religionOther = draft.q11FatherReligionOther,
        members = others,
        onInHouseholdToggle = { checked ->
            onChange(draft.copy(q11FatherInHousehold = checked, q11FatherMemberId = if (!checked) "" else draft.q11FatherMemberId))
        },
        onSelectMember = { m ->
            val dob = listOf(m.q4aDobDay, m.q4aDobMonth, m.q4aDobYear).filter { it.isNotBlank() }.joinToString("/")
            onChange(
                draft.copy(
                    q11FatherMemberId = m.memberId,
                    q11FatherName = m.q1Name,
                    q11FatherDob = dob,
                    q11FatherBirthScope = if (m.q26BirthScope == "OUTSIDE") "OUTSIDE" else "INDIA",
                    q11FatherStateCode = m.q26StateCode,
                    q11FatherDistrictCode = m.q26DistrictCode,
                    q11FatherPlaceName = m.q26PlaceName,
                    q11FatherCountryCode = m.q26CountryCode,
                    q11FatherReligionCode = m.q9ReligionCode,
                    q11FatherReligionOther = m.q9ReligionOther
                )
            )
        },
        onUpdateFields = { nm, dob, scope, st, dt, pl, ct, rel, relO ->
            onChange(
                draft.copy(
                    q11FatherName = nm,
                    q11FatherDob = dob,
                    q11FatherBirthScope = scope,
                    q11FatherStateCode = st,
                    q11FatherDistrictCode = dt,
                    q11FatherPlaceName = pl,
                    q11FatherCountryCode = ct,
                    q11FatherReligionCode = rel,
                    q11FatherReligionOther = relO
                )
            )
        }
    )

    Spacer(Modifier.height(12.dp))

    ParentSection(
        title = "প্রশ্ন ১২: এই ব্যক্তির মাতার বিবরণ কী? (নাম, জন্ম তারিখ, জন্মস্থান ও ধর্ম)",
        inHousehold = draft.q12MotherInHousehold,
        selectedMemberId = draft.q12MotherMemberId,
        name = draft.q12MotherName,
        dob = draft.q12MotherDob,
        birthScope = draft.q12MotherBirthScope,
        stateCode = draft.q12MotherStateCode,
        districtCode = draft.q12MotherDistrictCode,
        placeName = draft.q12MotherPlaceName,
        countryCode = draft.q12MotherCountryCode,
        religionCode = draft.q12MotherReligionCode,
        religionOther = draft.q12MotherReligionOther,
        members = others,
        onInHouseholdToggle = { checked ->
            onChange(draft.copy(q12MotherInHousehold = checked, q12MotherMemberId = if (!checked) "" else draft.q12MotherMemberId))
        },
        onSelectMember = { m ->
            val dob = listOf(m.q4aDobDay, m.q4aDobMonth, m.q4aDobYear).filter { it.isNotBlank() }.joinToString("/")
            onChange(
                draft.copy(
                    q12MotherMemberId = m.memberId,
                    q12MotherName = m.q1Name,
                    q12MotherDob = dob,
                    q12MotherBirthScope = if (m.q26BirthScope == "OUTSIDE") "OUTSIDE" else "INDIA",
                    q12MotherStateCode = m.q26StateCode,
                    q12MotherDistrictCode = m.q26DistrictCode,
                    q12MotherPlaceName = m.q26PlaceName,
                    q12MotherCountryCode = m.q26CountryCode,
                    q12MotherReligionCode = m.q9ReligionCode,
                    q12MotherReligionOther = m.q9ReligionOther
                )
            )
        },
        onUpdateFields = { nm, dob, scope, st, dt, pl, ct, rel, relO ->
            onChange(
                draft.copy(
                    q12MotherName = nm,
                    q12MotherDob = dob,
                    q12MotherBirthScope = scope,
                    q12MotherStateCode = st,
                    q12MotherDistrictCode = dt,
                    q12MotherPlaceName = pl,
                    q12MotherCountryCode = ct,
                    q12MotherReligionCode = rel,
                    q12MotherReligionOther = relO
                )
            )
        }
    )
}

@Composable
private fun ParentSection(
    title: String,
    inHousehold: Boolean,
    selectedMemberId: String,
    name: String,
    dob: String,
    birthScope: String,
    stateCode: String,
    districtCode: String,
    placeName: String,
    countryCode: String,
    religionCode: String,
    religionOther: String,
    members: List<HouseholdMemberEntity>,
    onInHouseholdToggle: (Boolean) -> Unit,
    onSelectMember: (HouseholdMemberEntity) -> Unit,
    onUpdateFields: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    SectionCard(title = title) {
        ManualCheckboxRow(
            label = "একই পরিবারে বসবাস করেন (তালিকা থেকে স্বয়ংক্রিয়ভাবে পূরণ)",
            checked = inHousehold,
            onCheckedChange = onInHouseholdToggle
        )
        if (inHousehold && members.isNotEmpty()) {
            val selectedLabel = members.firstOrNull { it.memberId == selectedMemberId }?.let { "${it.serialNumber} - ${it.q1Name}" }.orEmpty()
            ManualDropdown(
                label = "পরিবারের সদস্য নির্বাচন করুন",
                selectedLabel = selectedLabel,
                options = members.map { "${it.serialNumber} - ${it.q1Name}" },
                onSelected = { idx, _ -> onSelectMember(members[idx]) }
            )
            Spacer(Modifier.height(6.dp))
        }
        ManualOutlinedField(
            label = "নাম",
            value = name,
            onValueChange = { onUpdateFields(it, dob, birthScope, stateCode, districtCode, placeName, countryCode, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        ManualOutlinedField(
            label = "জন্ম তারিখ (DD/MM/YYYY বা বছর)",
            value = dob,
            onValueChange = { onUpdateFields(name, it, birthScope, stateCode, districtCode, placeName, countryCode, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        Row {
            ManualRadioRow(
                label = "ভারত",
                selected = birthScope != "OUTSIDE",
                onClick = { onUpdateFields(name, dob, "INDIA", stateCode, districtCode, placeName, "", religionCode, religionOther) }
            )
        }
        ManualRadioRow(
            label = "ভারতের বাইরে",
            selected = birthScope == "OUTSIDE",
            onClick = { onUpdateFields(name, dob, "OUTSIDE", "", "", placeName, countryCode, religionCode, religionOther) }
        )
        if (birthScope != "OUTSIDE") {
            ManualCodeDropdown(
                label = "রাজ্য / কেন্দ্রশাসিত অঞ্চল",
                selectedCode = stateCode,
                options = CodeDirectories.allStateCodes,
                searchable = true,
                onSelected = { st -> onUpdateFields(name, dob, birthScope, st.code, "", placeName, "", religionCode, religionOther) }
            )
            Spacer(Modifier.height(6.dp))
            ManualCodeDropdown(
                label = "জেলা",
                selectedCode = districtCode,
                options = CodeDirectories.districtsForState(stateCode),
                onSelected = { dt -> onUpdateFields(name, dob, birthScope, stateCode, dt.code, placeName, "", religionCode, religionOther) }
            )
        } else {
            ManualCodeDropdown(
                label = "দেশের নাম",
                selectedCode = countryCode,
                options = CodeDirectories.countries.filter { it.code != "IN" },
                searchable = true,
                onSelected = { ct -> onUpdateFields(name, dob, birthScope, "", "", placeName, ct.code, religionCode, religionOther) }
            )
        }
        Spacer(Modifier.height(6.dp))
        ManualOutlinedField(
            label = "গ্রাম / শহরের নাম",
            value = placeName,
            onValueChange = { onUpdateFields(name, dob, birthScope, stateCode, districtCode, it, countryCode, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        ManualCodeDropdown(
            label = "ধর্ম",
            selectedCode = religionCode,
            options = CodeDirectories.religions,
            onSelected = { rel -> onUpdateFields(name, dob, birthScope, stateCode, districtCode, placeName, countryCode, rel.code, if (rel.code == "OTHER") religionOther else "") }
        )
        if (religionCode == "OTHER") {
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = "অন্যান্য ধর্মের নাম",
                value = religionOther,
                onValueChange = { onUpdateFields(name, dob, birthScope, stateCode, districtCode, placeName, countryCode, religionCode, it) }
            )
        }
    }
}

@Composable
internal fun Step3Q13ToQ14(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    var showDisabilityDialog by remember { mutableStateOf(false) }
    val selectedCodes = remember(draft.q13bDisabilityCodes) {
        draft.q13bDisabilityCodes.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    SectionCard(title = "প্রশ্ন ১৩(ক): এই ব্যক্তির কি কোনো ধরনের প্রতিবন্ধকতা আছে?") {
        ManualRadioRow(label = "হ্যাঁ", selected = draft.q13aHasDisability == "হ্যাঁ", onClick = {
            onChange(draft.copy(q13aHasDisability = "হ্যাঁ"))
        })
        ManualRadioRow(label = "না", selected = draft.q13aHasDisability == "না", onClick = {
            onChange(draft.copy(q13aHasDisability = "না", q13bDisabilityCodes = ""))
        })
        if (draft.q13aHasDisability == "হ্যাঁ") {
            Spacer(Modifier.height(6.dp))
            WarningCalloutBox("একাধিক প্রতিবন্ধকতা থাকলে যে প্রতিবন্ধকতার অবস্থা সবচেয়ে গুরুতর, সেই ক্রম অনুসারে সর্বাধিক ৩টি নির্বাচন করুন (পৃ. ৮০)।")
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showDisabilityDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("প্রতিবন্ধকতার ধরন বাছুন (${selectedCodes.size}/৩)")
            }
            if (selectedCodes.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                val labels = CodeDirectories.disabilities.filter { it.code in selectedCodes }.map { it.display }
                Text(labels.joinToString("\n• ", prefix = "• "), style = MaterialTheme.typography.bodySmall, color = CensusBluePrimary)
            }
        }
    }

    if (showDisabilityDialog) {
        var tempError by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDisabilityDialog = false },
            title = { Text("১৩(খ). কোন ধরনের প্রতিবন্ধকতা আছে? (সর্বাধিক ৩টি)", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    if (tempError.isNotBlank()) {
                        WarningCalloutBox(tempError)
                        Spacer(Modifier.height(6.dp))
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(CodeDirectories.disabilities) { item ->
                            val isChecked = item.code in selectedCodes
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        if (isChecked) {
                                            tempError = ""
                                            onChange(draft.copy(q13bDisabilityCodes = (selectedCodes - item.code).joinToString(",")))
                                        } else if (selectedCodes.size >= 3) {
                                            tempError = "সর্বাধিক ৩টি প্রতিবন্ধকতা নির্বাচন করা যাবে।"
                                        } else {
                                            tempError = ""
                                            onChange(draft.copy(q13bDisabilityCodes = (selectedCodes + item.code).joinToString(",")))
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = isChecked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(item.display, style = MaterialTheme.typography.bodyMedium)
                            }
                            HorizontalDivider(color = BorderNeutral.copy(alpha = 0.4f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDisabilityDialog = false }) { Text("সম্পন্ন") }
            }
        )
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ১৪: এই ব্যক্তির মাতৃভাষা ও জানা অন্যান্য ভাষা কী কী?") {
        PredictiveTextField(
            label = "১৪(ক). এই ব্যক্তির মাতৃভাষা কী?",
            value = draft.q14aMotherTongue,
            suggestions = CodeDirectories.motherTongues,
            onValueChange = { onChange(draft.copy(q14aMotherTongue = it)) }
        )
        Spacer(Modifier.height(10.dp))
        PredictiveTextField(
            label = "১৪(খ). এই ব্যক্তি আর কোন ভাষা জানেন? — ১ (ঐচ্ছিক)",
            value = draft.q14bOtherLang1,
            suggestions = CodeDirectories.motherTongues,
            onValueChange = { onChange(draft.copy(q14bOtherLang1 = it)) }
        )
        Spacer(Modifier.height(10.dp))
        PredictiveTextField(
            label = "১৪(গ). এই ব্যক্তি আর কোন ভাষা জানেন? — ২ (ঐচ্ছিক)",
            value = draft.q14cOtherLang2,
            suggestions = CodeDirectories.motherTongues,
            onValueChange = { onChange(draft.copy(q14cOtherLang2 = it)) }
        )
    }
}

@Composable
internal fun Step4Q15ToQ17(
    draft: HouseholdMemberEntity,
    ageYears: Int?,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val isSixOrUnder = ageYears != null && ageYears <= 6
    val effectiveLit = if (isSixOrUnder) "2" else draft.q15aLiteracyCode
    val isLiterate = effectiveLit == "1"
    val eduCodeInt = draft.q17aHighestEduCode.toIntOrNull() ?: -1

    SectionCard(title = "প্রশ্ন ১৫(ক): এই ব্যক্তি কি সাক্ষর (পড়তে ও লিখতে পারেন)?") {
        if (isSixOrUnder) {
            WarningCalloutBox("বয়স ৬ বছর বা তার কম হলে স্বয়ংক্রিয়ভাবে নিরক্ষর (কোড ২) ধরা হয়।")
        }
        CodeDirectories.literacyOptions.forEach { opt ->
            ManualRadioRow(
                label = opt.display,
                selected = effectiveLit == opt.code,
                enabled = !isSixOrUnder,
                onClick = {
                    onChange(
                        draft.copy(
                            q15aLiteracyCode = opt.code,
                            q15bDigitallyLiterate = if (opt.code == "1") draft.q15bDigitallyLiterate else "",
                            q17aHighestEduCode = if (opt.code == "1") draft.q17aHighestEduCode else "",
                            q17bStreamCode = if (opt.code == "1") draft.q17bStreamCode else ""
                        )
                    )
                }
            )
        }
        if (isLiterate) {
            Spacer(Modifier.height(8.dp))
            Text(
                "১৫(খ). যদি সাক্ষর হন, তবে তিনি ডিজিটালভাবে সাক্ষর (কম্পিউটার/ইন্টারনেট ব্যবহারে সক্ষম) কি না?",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            )
            ManualRadioRow(label = "হ্যাঁ (১)", selected = draft.q15bDigitallyLiterate == "1", onClick = {
                onChange(draft.copy(q15bDigitallyLiterate = "1"))
            })
            ManualRadioRow(label = "না (২)", selected = draft.q15bDigitallyLiterate == "2", onClick = {
                onChange(draft.copy(q15bDigitallyLiterate = "2"))
            })
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(title = "প্রশ্ন ১৬: এই ব্যক্তি কি বর্তমানে কোনো শিক্ষা প্রতিষ্ঠানে পড়াশোনা করছেন?") {
        ManualRadioRow(
            label = "বর্তমানে পড়াশোনা করছেন",
            selected = draft.q16AttendanceMode == "ATTENDING",
            onClick = { onChange(draft.copy(q16AttendanceMode = "ATTENDING", q16AttendanceCode = "")) }
        )
        ManualRadioRow(
            label = "বর্তমানে পড়াশোনা করছেন না",
            selected = draft.q16AttendanceMode == "NOT_ATTENDING",
            onClick = { onChange(draft.copy(q16AttendanceMode = "NOT_ATTENDING", q16AttendanceCode = "")) }
        )
        Spacer(Modifier.height(6.dp))
        if (draft.q16AttendanceMode == "ATTENDING") {
            ManualCodeDropdown(
                label = "প্রতিষ্ঠানের ধরন (কোড ১–৭)",
                selectedCode = draft.q16AttendanceCode,
                options = CodeDirectories.q16AttendingOptions,
                onSelected = { onChange(draft.copy(q16AttendanceCode = it.code)) }
            )
        } else if (draft.q16AttendanceMode == "NOT_ATTENDING") {
            ManualCodeDropdown(
                label = "বিস্তারিত অবস্থা (কোড ৮–৯)",
                selectedCode = draft.q16AttendanceCode,
                options = CodeDirectories.q16NotAttendingOptions,
                onSelected = { onChange(draft.copy(q16AttendanceCode = it.code)) }
            )
        }
    }

    if (isLiterate) {
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "প্রশ্ন ১৭: এই ব্যক্তির সর্বোচ্চ অর্জিত শিক্ষাগত যোগ্যতা কী?") {
            ManualCodeDropdown(
                label = "১৭(ক). সর্বোচ্চ অর্জিত শিক্ষাগত স্তর কত? (০–১৯)",
                selectedCode = draft.q17aHighestEduCode,
                options = CodeDirectories.q17aEduLevels,
                onSelected = { opt ->
                    val nextInt = opt.code.toIntOrNull() ?: -1
                    onChange(
                        draft.copy(
                            q17aHighestEduCode = opt.code,
                            q17bStreamCode = if (nextInt >= 11) draft.q17bStreamCode else ""
                        )
                    )
                }
            )
            if (eduCodeInt >= 11) {
                Spacer(Modifier.height(8.dp))
                ManualCodeDropdown(
                    label = "১৭(খ). কোন বিভাগ বা শাখায় পড়াশোনা করেছেন? (১১শ শ্রেণি বা তদূর্ধ্ব)",
                    selectedCode = draft.q17bStreamCode,
                    options = CodeDirectories.q17bStreams,
                    onSelected = { onChange(draft.copy(q17bStreamCode = it.code)) }
                )
            }
        }
    }
}

@Composable
internal fun Step5Q18ToQ22(
    draft: HouseholdMemberEntity,
    onChange: (HouseholdMemberEntity) -> Unit
) {
    val allQ18 = remember {
        CodeDirectories.q18WorkerOptions + CodeOption("4", "অ-কর্মী (গত এক বছরে কোনো অর্থনৈতিক কাজ করেননি)")
    }
    val isWorker = draft.q18WorkStatusCode in listOf("1", "2", "3")
    val showOccInd = isWorker && draft.q19EconomicActivityCode in listOf("3", "4", "5", "6", "7", "8")

    SectionCard(title = "প্রশ্ন ১৮: বিগত এক বছরের মধ্যে কোনো সময় আর্থিক সম্পর্কযুক্ত কাজ করেছেন কি না?") {
        Text("হ্যাঁ (কাজ করেছেন):", style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
        CodeDirectories.q18WorkerOptions.forEach { opt ->
            ManualRadioRow(
                label = opt.display,
                selected = draft.q18WorkStatusCode == opt.code,
                onClick = {
                    onChange(draft.copy(q18WorkStatusCode = opt.code))
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text("না (কাজ করেননি):", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        val nonWorker = allQ18.first { it.code == "4" }
        ManualRadioRow(
            label = nonWorker.display,
            selected = draft.q18WorkStatusCode == "4",
            onClick = {
                onChange(
                    draft.copy(
                        q18WorkStatusCode = "4",
                        q19EconomicActivityCode = "",
                        q20Occupation = "",
                        q21Industry = "",
                        q22ClassOfWorkerCode = ""
                    )
                )
            }
        )
    }

    if (isWorker) {
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "প্রশ্ন ১৯: এই ব্যক্তির অর্থনৈতিক কাজের প্রধান শ্রেণি কী?") {
            CodeDirectories.q19Activities.forEach { opt ->
                ManualRadioRow(
                    label = opt.display,
                    selected = draft.q19EconomicActivityCode == opt.code,
                    onClick = {
                        val needsDetail = opt.code in listOf("3", "4", "5", "6", "7", "8")
                        onChange(
                            draft.copy(
                                q19EconomicActivityCode = opt.code,
                                q20Occupation = if (needsDetail) draft.q20Occupation else "",
                                q21Industry = if (needsDetail) draft.q21Industry else "",
                                q22ClassOfWorkerCode = if (needsDetail) draft.q22ClassOfWorkerCode else ""
                            )
                        )
                    }
                )
            }
            if (draft.q19EconomicActivityCode in listOf("1", "2")) {
                Spacer(Modifier.height(6.dp))
                WarningCalloutBox("কৃষক (১) বা কৃষি শ্রমিক (২) হলে প্রশ্ন ২০–২২ এবং প্রশ্ন ২৫ প্রযোজ্য নয়।")
            }
        }
    }

    if (showOccInd) {
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "প্রশ্ন ২০–২২: পেশা, শিল্প ও কর্মীর শ্রেণি") {
            PredictiveTextField(
                label = "প্রশ্ন ২০: এই ব্যক্তির পেশার বিবরণ কী? (NCO-2015 নমুনা)",
                value = draft.q20Occupation,
                suggestions = CodeDirectories.occupationSuggestions,
                onValueChange = { onChange(draft.copy(q20Occupation = it)) }
            )
            Spacer(Modifier.height(10.dp))
            PredictiveTextField(
                label = "প্রশ্ন ২১: কোন শিল্প/ব্যবসা/প্রতিষ্ঠানে কাজ করেন? (NIC-2025 নমুনা)",
                value = draft.q21Industry,
                suggestions = CodeDirectories.industrySuggestions,
                onValueChange = { onChange(draft.copy(q21Industry = it)) }
            )
            Spacer(Modifier.height(10.dp))
            ManualCodeDropdown(
                label = "প্রশ্ন ২২: কর্মীর শ্রেণি অনুযায়ী এই ব্যক্তির অবস্থা কী? (কোড ১–৪)",
                selectedCode = draft.q22ClassOfWorkerCode,
                options = CodeDirectories.q22WorkerClasses,
                onSelected = { onChange(draft.copy(q22ClassOfWorkerCode = it.code)) }
            )
        }
    }
}
