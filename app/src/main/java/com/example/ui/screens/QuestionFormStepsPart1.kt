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
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.tr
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

    SectionCard(
        title = tr(
            "প্রশ্ন ৭: স্বামী বা স্ত্রীর নাম কী? (প্রযোজ্য হলে)",
            "Q7: Name of Spouse? (if applicable)",
            "प्रश्न 7: जीवनसाथी का नाम क्या है? (यदि लागू हो)"
        )
    ) {
        if (!canHaveSpouse) {
            WarningCalloutBox(
                tr(
                    "অবিবাহিত (১) বা বিবাহবিচ্ছিন্ন (৫) ব্যক্তির ক্ষেত্রে প্রশ্ন ৭ প্রযোজ্য নয়।",
                    "Q7 is not applicable for Never Married (1) or Divorced (5) persons.",
                    "अविवाहित (1) या तलाकशुदा (5) व्यक्ति के लिए प्रश्न 7 लागू नहीं है।"
                )
            )
        } else {
            Text(
                tr(
                    "একই পরিবারের সদস্য হলে নির্বাচন করুন বা বাইরে থাকলে নাম যোগ করুন (একাধিক স্বামী/স্ত্রী সম্ভব)।",
                    "Select spouse(s) from the household or add an external name (multiple spouses allowed).",
                    "यदि उसी परिवार का सदस्य है तो चुनें या बाहर रहने पर नाम जोड़ें (एक से अधिक संभव)।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            candidateSpouses.forEach { m ->
                val isChecked = selectedSpouses.contains(m.q1Name)
                ManualCheckboxRow(
                    label = "${m.serialNumber} - ${m.q1Name.ifBlank { tr("নাম নেই", "No Name", "नाम नहीं") }}",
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
                    label = tr(
                        "অন্যান্য / বাইরে থাকা স্বামী বা স্ত্রীর নাম",
                        "Other / external spouse name",
                        "अन्य / बाहर रहने वाले जीवनसाथी का नाम"
                    ),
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
                    Text(tr("যোগ করুন", "Add", "जोड़ें"))
                }
            }
            if (selectedSpouses.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${tr("নির্বাচিত", "Selected", "चयनित")}: ${selectedSpouses.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CensusBluePrimary
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ৮: এই ব্যক্তির জাতীয়তা কী?",
            "Q8: What is the nationality of this person?",
            "प्रश्न 8: इस व्यक्ति की राष्ट्रीयता क्या है?"
        )
    ) {
        Text(
            tr(
                "দ্রষ্টব্য: ম্যানুয়ালের পৃষ্ঠা ৭৩–৭৪-এ মুদ্রণজনিত ত্রুটিতে 'প্রশ্ন ৪' ছাপা আছে; এটি আসলে প্রশ্ন ৮ (জাতীয়তা)।",
                "Note: Manual p.73–74 misprints 'Q4'; this is actually Q8 (Nationality).",
                "नोट: मैनुअल के पृष्ठ 73–74 में मुद्रण त्रुटि से 'प्रश्न 4' छपा है; यह वास्तव में प्रश्न 8 (राष्ट्रीयता) है।"
            ),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        ManualCodeDropdown(
            label = tr("জাতীয়তা নির্বাচন করুন", "Select nationality", "राष्ट्रीयता चुनें"),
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
                label = AppStrings.otherCountryLabel(),
                value = draft.q8NationalityOther,
                onValueChange = { onChange(draft.copy(q8NationalityOther = it)) }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ৯: এই ব্যক্তি কোন ধর্মের অনুসারী?",
            "Q9: What is this person's religion?",
            "प्रश्न 9: यह व्यक्ति किस धर्म का अनुयायी है?"
        )
    ) {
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
                label = tr("অন্যান্য ধর্মের নাম লিখুন", "Specify other religion", "अन्य धर्म का नाम लिखें"),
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
    val isScYes = scAllowed && draft.q10aIsSc == "হ্যাঁ"
    val stAllowed = !isScYes
    val isStYes = stAllowed && draft.q10bIsSt == "হ্যাঁ"

    SectionCard(
        title = tr(
            "প্রশ্ন ১০(ক): এই ব্যক্তি কি তফশীলি জাতি (SC)?",
            "Q10(a): Is this person Scheduled Caste (SC)?",
            "प्रश्न 10(क): क्या यह व्यक्ति अनुसूचित जाति (SC) है?"
        )
    ) {
        if (!scAllowed) {
            WarningCalloutBox(
                tr(
                    "ম্যানুয়াল নিয়ম (পৃ. ৭৬): কেবলমাত্র হিন্দু (১), শিখ (৪) অথবা বৌদ্ধ (৫) ধর্মাবলম্বীদের ক্ষেত্রেই তফশীলি জাতি (SC) প্রযোজ্য।",
                    "Manual rule (p.76): Scheduled Caste (SC) applies only to Hindu (1), Sikh (4), or Buddhist (5).",
                    "मैनुअल नियम (पृ. 76): अनुसूचित जाति (SC) केवल हिंदू (1), सिख (4) या बौद्ध (5) के लिए लागू है।"
                )
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("হ্যাঁ" to AppStrings.yes(), "না" to AppStrings.no()).forEach { (ans, displayLabel) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if ((if (!scAllowed) "না" else draft.q10aIsSc) == ans) CensusBluePrimary else BorderNeutral
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    ManualRadioRow(
                        label = displayLabel,
                        selected = if (!scAllowed) ans == "না" else draft.q10aIsSc == ans,
                        enabled = scAllowed,
                        onClick = {
                            onChange(
                                if (ans == "হ্যাঁ") {
                                    // Per Manual p.76: Q10(b) is only asked if Q10(a) is No; clear ST & caste when SC=Yes
                                    draft.copy(
                                        q10aIsSc = "হ্যাঁ",
                                        q10bIsSt = "না",
                                        q10bStName = "",
                                        q10cCasteChoice = "",
                                        q10cCasteName = ""
                                    )
                                } else {
                                    draft.copy(
                                        q10aIsSc = "না",
                                        q10aScName = ""
                                    )
                                }
                            )
                        }
                    )
                }
            }
        }
        if (isScYes) {
            Spacer(Modifier.height(8.dp))
            ManualDropdown(
                label = tr(
                    "তফশীলি জাতির নাম (প্রশিক্ষণ নমুনা তালিকা)",
                    "Scheduled Caste Name (Training sample list)",
                    "अनुसूचित जाति का नाम (प्रशिक्षण नमूना सूची)"
                ),
                selectedLabel = draft.q10aScName,
                options = CodeDirectories.scSamples.map { it.label },
                onSelected = { _, label -> onChange(draft.copy(q10aScName = label)) }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SectionCard(
        title = tr(
            "প্রশ্ন ১০(খ): এই ব্যক্তি কি তফশীলি উপজাতি (ST)?",
            "Q10(b): Is this person Scheduled Tribe (ST)?",
            "प्रश्न 10(ख): क्या यह व्यक्ति अनुसूचित जनजाति (ST) है?"
        )
    ) {
        if (!stAllowed) {
            WarningCalloutBox(
                tr(
                    "ম্যানুয়াল নিয়ম (পৃ. ৭৬): প্রশ্ন ১০(ক)-তে 'হ্যাঁ' (SC) নির্বাচিত হওয়ায় প্রশ্ন ১০(খ) (ST) প্রযোজ্য নয়।",
                    "Manual rule (p.76): Since Q10(a) is 'Yes' (SC), Q10(b) (ST) is not applicable.",
                    "मैनुअल नियम (पृ. 76): प्रश्न 10(क) में 'हाँ' (SC) चुनने के कारण प्रश्न 10(ख) (ST) लागू नहीं है।"
                )
            )
        } else {
            Text(
                tr(
                    "তফশীলি উপজাতি (ST) যেকোনো ধর্মের ব্যক্তির ক্ষেত্রেই (ধর্ম না থাকলেও) প্রযোজ্য।",
                    "Scheduled Tribe (ST) applies to persons of any religion (including no religion).",
                    "अनुसूचित जनजाति (ST) किसी भी धर्म (या कोई धर्म नहीं) के व्यक्ति पर लागू है।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(Modifier.height(6.dp))
        ManualRadioRow(
            label = AppStrings.yes(),
            selected = isStYes,
            enabled = stAllowed,
            onClick = {
                onChange(
                    draft.copy(
                        q10aIsSc = "না",
                        q10aScName = "",
                        q10bIsSt = "হ্যাঁ",
                        q10cCasteChoice = "",
                        q10cCasteName = ""
                    )
                )
            }
        )
        ManualRadioRow(
            label = AppStrings.no(),
            selected = !stAllowed || draft.q10bIsSt == "না",
            enabled = stAllowed,
            onClick = {
                onChange(draft.copy(q10bIsSt = "না", q10bStName = ""))
            }
        )
        if (isStYes) {
            Spacer(Modifier.height(8.dp))
            ManualDropdown(
                label = tr(
                    "তফশীলি উপজাতির নাম (প্রশিক্ষণ নমুনা তালিকা)",
                    "Scheduled Tribe Name (Training sample list)",
                    "अनुसूचित जनजाति का नाम (प्रशिक्षण नमूना सूची)"
                ),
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
        title = tr(
            "প্রশ্ন ১১: এই ব্যক্তির পিতার বিবরণ কী? (নাম, জন্ম তারিখ, জন্মস্থান ও ধর্ম)",
            "Q11: Father's Details (Name, DOB, Birthplace & Religion)",
            "प्रश्न 11: पिता का विवरण (नाम, जन्म तिथि, जन्मस्थान और धर्म)"
        ),
        inHousehold = draft.q11FatherInHousehold,
        selectedMemberId = draft.q11FatherMemberId,
        name = draft.q11FatherName,
        dob = draft.q11FatherDob,
        birthScope = draft.q11FatherBirthScope,
        stateCode = draft.q11FatherStateCode,
        districtCode = draft.q11FatherDistrictCode,
        placeName = draft.q11FatherPlaceName,
        countryCode = draft.q11FatherCountryCode,
        countryOther = draft.q11FatherCountryOther,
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
                    q11FatherCountryOther = m.q26CountryOther,
                    q11FatherReligionCode = m.q9ReligionCode,
                    q11FatherReligionOther = m.q9ReligionOther
                )
            )
        },
        onUpdateFields = { nm, dob, scope, st, dt, pl, ct, ctO, rel, relO ->
            onChange(
                draft.copy(
                    q11FatherName = nm,
                    q11FatherDob = dob,
                    q11FatherBirthScope = scope,
                    q11FatherStateCode = st,
                    q11FatherDistrictCode = dt,
                    q11FatherPlaceName = pl,
                    q11FatherCountryCode = ct,
                    q11FatherCountryOther = ctO,
                    q11FatherReligionCode = rel,
                    q11FatherReligionOther = relO
                )
            )
        }
    )

    Spacer(Modifier.height(12.dp))

    ParentSection(
        title = tr(
            "প্রশ্ন ১২: এই ব্যক্তির মাতার বিবরণ কী? (নাম, জন্ম তারিখ, জন্মস্থান ও ধর্ম)",
            "Q12: Mother's Details (Name, DOB, Birthplace & Religion)",
            "प्रश्न 12: माता का विवरण (नाम, जन्म तिथि, जन्मस्थान और धर्म)"
        ),
        inHousehold = draft.q12MotherInHousehold,
        selectedMemberId = draft.q12MotherMemberId,
        name = draft.q12MotherName,
        dob = draft.q12MotherDob,
        birthScope = draft.q12MotherBirthScope,
        stateCode = draft.q12MotherStateCode,
        districtCode = draft.q12MotherDistrictCode,
        placeName = draft.q12MotherPlaceName,
        countryCode = draft.q12MotherCountryCode,
        countryOther = draft.q12MotherCountryOther,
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
                    q12MotherCountryOther = m.q26CountryOther,
                    q12MotherReligionCode = m.q9ReligionCode,
                    q12MotherReligionOther = m.q9ReligionOther
                )
            )
        },
        onUpdateFields = { nm, dob, scope, st, dt, pl, ct, ctO, rel, relO ->
            onChange(
                draft.copy(
                    q12MotherName = nm,
                    q12MotherDob = dob,
                    q12MotherBirthScope = scope,
                    q12MotherStateCode = st,
                    q12MotherDistrictCode = dt,
                    q12MotherPlaceName = pl,
                    q12MotherCountryCode = ct,
                    q12MotherCountryOther = ctO,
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
    countryOther: String,
    religionCode: String,
    religionOther: String,
    members: List<HouseholdMemberEntity>,
    onInHouseholdToggle: (Boolean) -> Unit,
    onSelectMember: (HouseholdMemberEntity) -> Unit,
    onUpdateFields: (String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    SectionCard(title = title) {
        ManualCheckboxRow(
            label = tr(
                "একই পরিবারে বসবাস করেন (তালিকা থেকে স্বয়ংক্রিয়ভাবে পূরণ)",
                "Lives in same household (auto-fill from list)",
                "इसी परिवार में रहते हैं (सूची से स्वतः भरें)"
            ),
            checked = inHousehold,
            onCheckedChange = onInHouseholdToggle
        )
        if (inHousehold && members.isNotEmpty()) {
            val selectedLabel = members.firstOrNull { it.memberId == selectedMemberId }?.let { "${it.serialNumber} - ${it.q1Name}" }.orEmpty()
            ManualDropdown(
                label = tr("পরিবারের সদস্য নির্বাচন করুন", "Select household member", "परिवार का सदस्य चुनें"),
                selectedLabel = selectedLabel,
                options = members.map { "${it.serialNumber} - ${it.q1Name}" },
                onSelected = { idx, _ -> onSelectMember(members[idx]) }
            )
            Spacer(Modifier.height(6.dp))
        }
        ManualOutlinedField(
            label = tr("নাম", "Name", "नाम"),
            value = name,
            onValueChange = { onUpdateFields(it, dob, birthScope, stateCode, districtCode, placeName, countryCode, countryOther, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        ManualOutlinedField(
            label = tr("জন্ম তারিখ (DD/MM/YYYY বা বছর)", "Date of Birth (DD/MM/YYYY or Year)", "जन्म तिथि (DD/MM/YYYY या वर्ष)"),
            value = dob,
            onValueChange = { onUpdateFields(name, it, birthScope, stateCode, districtCode, placeName, countryCode, countryOther, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        Row {
            ManualRadioRow(
                label = tr("ভারত", "India", "भारत"),
                selected = birthScope != "OUTSIDE",
                onClick = { onUpdateFields(name, dob, "INDIA", stateCode, districtCode, placeName, "", "", religionCode, religionOther) }
            )
        }
        ManualRadioRow(
            label = tr("ভারতের বাইরে", "Outside India", "भारत के बाहर"),
            selected = birthScope == "OUTSIDE",
            onClick = { onUpdateFields(name, dob, "OUTSIDE", "", "", placeName, countryCode, countryOther, religionCode, religionOther) }
        )
        if (birthScope != "OUTSIDE") {
            ManualCodeDropdown(
                label = tr("রাজ্য / কেন্দ্রশাসিত অঞ্চল", "State / UT", "राज्य / केंद्रशासित प्रदेश"),
                selectedCode = stateCode,
                options = CodeDirectories.allStateCodes,
                searchable = true,
                onSelected = { st -> onUpdateFields(name, dob, birthScope, st.code, "", placeName, "", "", religionCode, religionOther) }
            )
            Spacer(Modifier.height(6.dp))
            ManualCodeDropdown(
                label = tr("জেলা", "District", "ज़िला"),
                selectedCode = districtCode,
                options = CodeDirectories.districtsForState(stateCode),
                onSelected = { dt -> onUpdateFields(name, dob, birthScope, stateCode, dt.code, placeName, "", "", religionCode, religionOther) }
            )
        } else {
            ManualCodeDropdown(
                label = tr("দেশের নাম", "Country", "देश का नाम"),
                selectedCode = countryCode,
                options = CodeDirectories.countries.filter { it.code != "IN" },
                searchable = true,
                onSelected = { ct ->
                    onUpdateFields(
                        name, dob, birthScope, "", "", placeName, ct.code,
                        if (ct.code == "99") countryOther else "",
                        religionCode, religionOther
                    )
                }
            )
            if (countryCode == "99") {
                Spacer(Modifier.height(6.dp))
                ManualOutlinedField(
                    label = AppStrings.otherCountryLabel(),
                    value = countryOther,
                    onValueChange = { onUpdateFields(name, dob, birthScope, "", "", placeName, countryCode, it, religionCode, religionOther) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        ManualOutlinedField(
            label = tr("গ্রাম / শহরের নাম", "Village / Town name", "गाँव / शहर का नाम"),
            value = placeName,
            onValueChange = { onUpdateFields(name, dob, birthScope, stateCode, districtCode, it, countryCode, countryOther, religionCode, religionOther) }
        )
        Spacer(Modifier.height(6.dp))
        ManualCodeDropdown(
            label = tr("ধর্ম", "Religion", "धर्म"),
            selectedCode = religionCode,
            options = CodeDirectories.religions,
            onSelected = { rel ->
                onUpdateFields(
                    name, dob, birthScope, stateCode, districtCode, placeName, countryCode, countryOther,
                    rel.code, if (rel.code == "OTHER") religionOther else ""
                )
            }
        )
        if (religionCode == "OTHER") {
            Spacer(Modifier.height(6.dp))
            ManualOutlinedField(
                label = tr("অন্যান্য ধর্মের নাম", "Specify other religion", "अन्य धर्म का नाम"),
                value = religionOther,
                onValueChange = { onUpdateFields(name, dob, birthScope, stateCode, districtCode, placeName, countryCode, countryOther, religionCode, it) }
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
    // Preserve exact user selection order (most severe first per Manual p.80)
    val selectedCodesList = remember(draft.q13bDisabilityCodes) {
        draft.q13bDisabilityCodes.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct()
    }

    SectionCard(
        title = tr(
            "প্রশ্ন ১৩(ক): এই ব্যক্তির কি কোনো ধরনের প্রতিবন্ধকতা আছে?",
            "Q13(a): Does this person have any disability?",
            "प्रश्न 13(क): क्या इस व्यक्ति को कोई दिव्यांगता है?"
        )
    ) {
        ManualRadioRow(AppStrings.yes(), draft.q13aHasDisability == "হ্যাঁ", onClick = {
            onChange(draft.copy(q13aHasDisability = "হ্যাঁ"))
        })
        ManualRadioRow(AppStrings.no(), draft.q13aHasDisability == "না", onClick = {
            onChange(draft.copy(q13aHasDisability = "না", q13bDisabilityCodes = ""))
        })
        if (draft.q13aHasDisability == "হ্যাঁ") {
            Spacer(Modifier.height(6.dp))
            WarningCalloutBox(
                tr(
                    "একাধিক প্রতিবন্ধকতা থাকলে যে প্রতিবন্ধকতার অবস্থা সবচেয়ে গুরুতর, সেই ক্রম অনুসারে সর্বাধিক ৩টি নির্বাচন করুন (পৃ. ৮০)।",
                    "If multiple disabilities exist, select up to 3 in order of severity (p.80).",
                    "एक से अधिक दिव्यांगता होने पर गंभीरता के क्रम में अधिकतम 3 चुनें (पृ. 80)।"
                )
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showDisabilityDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("${tr("প্রতিবন্ধকতার ধরন বাছুন", "Select disabilities", "दिव्यांगता चुनें")} (${selectedCodesList.size}/3)")
            }
            if (selectedCodesList.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                val orderedText = selectedCodesList.mapIndexedNotNull { idx, code ->
                    CodeDirectories.disabilities.firstOrNull { it.code == code }?.let { "${idx + 1}. ${it.display}" }
                }.joinToString("\n")
                Text(orderedText, style = MaterialTheme.typography.bodySmall, color = CensusBluePrimary)
            }
        }
    }

    if (showDisabilityDialog) {
        var tempError by remember { mutableStateOf("") }
        val maxDisErr = tr(
            "সর্বাধিক ৩টি প্রতিবন্ধকতা নির্বাচন করা যাবে।",
            "Maximum 3 disabilities allowed.",
            "अधिकतम 3 दिव्यांगता चुनी जा सकती हैं।"
        )
        AlertDialog(
            onDismissRequest = { showDisabilityDialog = false },
            title = {
                Text(
                    tr("১৩(খ). কোন ধরনের প্রতিবন্ধকতা আছে? (সর্বাধিক ৩টি)", "13(b). Type of disability (Max 3, in severity order)", "13(ख). दिव्यांगता का प्रकार (अधिकतम 3)"),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    if (tempError.isNotBlank()) {
                        WarningCalloutBox(tempError)
                        Spacer(Modifier.height(6.dp))
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(CodeDirectories.disabilities) { item ->
                            val rankIdx = selectedCodesList.indexOf(item.code)
                            val isChecked = rankIdx >= 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        if (isChecked) {
                                            tempError = ""
                                            onChange(draft.copy(q13bDisabilityCodes = (selectedCodesList - item.code).joinToString(",")))
                                        } else if (selectedCodesList.size >= 3) {
                                            tempError = maxDisErr
                                        } else {
                                            tempError = ""
                                            onChange(draft.copy(q13bDisabilityCodes = (selectedCodesList + item.code).joinToString(",")))
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = isChecked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isChecked) "[#${rankIdx + 1}] ${item.display}" else item.display,
                                    style = MaterialTheme.typography.bodyMedium
                                )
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

    SectionCard(
        title = tr(
            "প্রশ্ন ১৮: বিগত এক বছরের মধ্যে কোনো সময় আর্থিক সম্পর্কযুক্ত কাজ করেছেন কি না?",
            "Q18: Did this person work at any time during the last one year?",
            "प्रश्न 18: क्या इस व्यक्ति ने पिछले एक वर्ष में कभी कोई आर्थिक कार्य किया?"
        )
    ) {
        Text(tr("হ্যাঁ (কাজ করেছেন):", "Yes (Worked):", "हाँ (काम किया):"), style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
        CodeDirectories.q18WorkerOptions.forEach { opt ->
            ManualRadioRow(
                label = opt.display,
                selected = draft.q18WorkStatusCode == opt.code,
                onClick = {
                    val isMain = opt.code == "1"
                    onChange(
                        draft.copy(
                            q18WorkStatusCode = opt.code,
                            q23NonEconomicCode = if (isMain) "" else draft.q23NonEconomicCode,
                            q24SeekingWorkCode = if (isMain) "" else draft.q24SeekingWorkCode
                        )
                    )
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(tr("না (কাজ করেননি):", "No (Did not work):", "नहीं (काम नहीं किया):"), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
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
                        q22ClassOfWorkerCode = "",
                        q25aDistanceKm = "",
                        q25aTravelHours = "",
                        q25aTravelMinutes = "",
                        q25bTravelModeCode = ""
                    )
                )
            }
        )
    }

    if (isWorker) {
        Spacer(Modifier.height(12.dp))
        SectionCard(
            title = tr(
                "প্রশ্ন ১৯: এই ব্যক্তির অর্থনৈতিক কাজের প্রধান শ্রেণি কী?",
                "Q19: Broad category of economic activity?",
                "प्रश्न 19: आर्थिक गतिविधि की मुख्य श्रेणी क्या है?"
            )
        ) {
            CodeDirectories.q19Activities.forEach { opt ->
                ManualRadioRow(
                    label = opt.display,
                    selected = draft.q19EconomicActivityCode == opt.code,
                    onClick = {
                        val needsDetail = opt.code in listOf("3", "4", "5", "6", "7", "8")
                        val needsCommute = opt.code in listOf("4", "5", "6", "7", "8")
                        onChange(
                            draft.copy(
                                q19EconomicActivityCode = opt.code,
                                q20Occupation = if (needsDetail) draft.q20Occupation else "",
                                q21Industry = if (needsDetail) draft.q21Industry else "",
                                q22ClassOfWorkerCode = if (needsDetail) draft.q22ClassOfWorkerCode else "",
                                q25aDistanceKm = if (needsCommute) draft.q25aDistanceKm else "",
                                q25aTravelHours = if (needsCommute) draft.q25aTravelHours else "",
                                q25aTravelMinutes = if (needsCommute) draft.q25aTravelMinutes else "",
                                q25bTravelModeCode = if (needsCommute) draft.q25bTravelModeCode else ""
                            )
                        )
                    }
                )
            }
            if (draft.q19EconomicActivityCode in listOf("1", "2")) {
                Spacer(Modifier.height(6.dp))
                WarningCalloutBox(
                    tr(
                        "কৃষক (১) বা কৃষি শ্রমিক (২) হলে প্রশ্ন ২০–২২ এবং প্রশ্ন ২৫ প্রযোজ্য নয়।",
                        "Q20–Q22 and Q25 are not applicable for Cultivators (1) or Agricultural Labourers (2).",
                        "किसान (1) या कृषि श्रमिक (2) के लिए प्रश्न 20–22 और प्रश्न 25 लागू नहीं हैं।"
                    )
                )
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
