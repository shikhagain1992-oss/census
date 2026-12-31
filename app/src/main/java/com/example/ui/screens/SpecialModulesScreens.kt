package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.local.HouselessRecordEntity
import com.example.data.local.RevisionalLogEntity
import com.example.data.reference.CodeDirectories
import com.example.data.security.AuthCrypto
import com.example.ui.components.CensusTopBar
import com.example.ui.components.ManualCheckboxRow
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.WarningCalloutBox
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBlueLight
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Houseless Households Module (Manual p.62 & p.148). */
@Composable
fun HouselessScreen(
    eb: EnumerationBlockEntity?,
    ownerUserId: String,
    records: List<HouselessRecordEntity>,
    onBack: () -> Unit,
    onSave: (HouselessRecordEntity) -> Unit,
    onDelete: (HouselessRecordEntity) -> Unit
) {
    BackHandler { onBack() }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CensusTopBar(
                title = "গৃহহীন পরিবার (${records.size})",
                showBack = true,
                onBack = onBack,
                includeStatusBarInset = true
            )
        },
        floatingActionButton = {
            if (eb != null) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = CensusBluePrimary,
                    contentColor = SurfaceWhite,
                    modifier = Modifier.testTag("add_houseless_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "নতুন গৃহহীন পরিবার যোগ করুন")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(14.dp)
        ) {
            WarningCalloutBox("২৮ ফেব্রুয়ারি ২০২৭-এর রাতে (সন্ধ্যার পর) গৃহহীন পরিবার গণনার ট্রেনিং মডিউল (পৃ.৬২, ১৪৮)।")
            Spacer(Modifier.height(10.dp))
            if (records.isEmpty()) {
                SectionCard {
                    Text(
                        "কোনো গৃহহীন পরিবার এখনও যোগ করা হয়নি। নিচের '+' বোতামে ট্যাপ করে ট্রেনিং রেকর্ড যোগ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(records, key = { it.recordId }) { rec ->
                        Surface(
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderNeutral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${rec.serialNo}. ${rec.headName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CensusBluePrimary
                                    )
                                    Text("স্থান: ${rec.locationDescription}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "সদস্য: ${rec.approxMemberCount} • শেষ রাতে উপস্থিত: ${rec.presentOnLastNight.ifBlank { "অজানা" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    if (rec.remarks.isNotBlank()) {
                                        Text("মন্তব্য: ${rec.remarks}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                                IconButton(onClick = { onDelete(rec) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "মুছে ফেলুন", tint = AlertRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && eb != null) {
        var location by remember { mutableStateOf("") }
        var headName by remember { mutableStateOf("") }
        var countStr by remember { mutableStateOf("1") }
        var presentLastNight by remember { mutableStateOf("হ্যাঁ") }
        var remarks by remember { mutableStateOf("") }
        var err by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন গৃহহীন পরিবার", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ManualOutlinedField(label = "স্থান / ঠিকানার বিবরণ *", value = location, onValueChange = { location = it })
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(label = "পরিবার প্রধানের নাম *", value = headName, onValueChange = { headName = it })
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = "আনুমানিক সদস্য সংখ্যা",
                        value = countStr,
                        keyboardType = KeyboardType.Number,
                        onValueChange = { countStr = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("শেষ রাতে উপস্থিত ছিলেন?", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    Row {
                        listOf("হ্যাঁ", "না").forEach { opt ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ManualRadioRow(opt, presentLastNight == opt, { presentLastNight = opt })
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(label = "মন্তব্য (ঐচ্ছিক)", value = remarks, onValueChange = { remarks = it })
                    if (err.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        WarningCalloutBox(err)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (location.isBlank() || headName.isBlank()) {
                            err = "স্থান এবং প্রধানের নাম অবশ্যই লিখুন।"
                        } else {
                            val nextSerial = (records.maxOfOrNull { it.serialNo } ?: 0) + 1
                            onSave(
                                HouselessRecordEntity(
                                    ebId = eb.ebId,
                                    ownerUserId = ownerUserId,
                                    serialNo = nextSerial,
                                    locationDescription = location.trim(),
                                    headName = headName.trim(),
                                    approxMemberCount = AuthCrypto.normalizeDigits(countStr).toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                    presentOnLastNight = presentLastNight,
                                    remarks = remarks.trim()
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

/** Revisional Round Module (Manual p.149–150) — preserves serial numbers on death! */
@Composable
fun RevisionalRoundScreen(
    households: List<HouseholdEntity>,
    allMembers: List<HouseholdMemberEntity>,
    logs: List<RevisionalLogEntity>,
    onBack: () -> Unit,
    onAddNewHousehold: () -> Unit,
    onOpenHouseholdMembers: (String) -> Unit,
    onMarkDeceased: (HouseholdMemberEntity, String, String) -> Unit,
    onAddLog: (eventType: String, reason: String, note: String, householdId: String) -> Unit
) {
    BackHandler { onBack() }
    var tab by remember { mutableIntStateOf(0) }
    var selectedMemberForDeath by remember { mutableStateOf<HouseholdMemberEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = "রিভিশনাল রাউন্ড (পুনর্মূল্যায়ন)",
            showBack = true,
            onBack = onBack,
            includeStatusBarInset = true
        )
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("সংশোধন কাজ") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("মৃত্যু নথিভুক্তি") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("লগ (${logs.size})") })
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            WarningCalloutBox(
                "গুরুত্বপূর্ণ নিয়ম (পৃ.১৪৯–১৫০): মৃত্যুর কারণে কোনো সদস্য বাদ পড়লে বাকি সদস্যদের ক্রমিক সংখ্যা (Serial No.) কখনোই পরিবর্তন করা হবে না, প্রধান মারা গেলেও Q2 সম্পর্ক বদলাবে না, এবং মায়ের Q31–Q33 আপডেট করার কথা মনে রাখবেন।"
            )
            Spacer(Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    var selectedReason by remember { mutableStateOf(CodeDirectories.revisionalReasons.first()) }
                    var eventNote by remember { mutableStateOf("") }
                    var selectedHhIdx by remember { mutableIntStateOf(0) }

                    SectionCard(title = "নতুন জন্ম / অতিথি / নতুন পরিবার সংযোজন") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onAddNewHousehold,
                                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("নতুন পরিবার")
                            }
                            if (households.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { onOpenHouseholdMembers(households[selectedHhIdx.coerceIn(0, households.lastIndex)].householdId) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("জন্ম/সদস্য যোগ")
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (households.isNotEmpty()) {
                            ManualDropdown(
                                label = "পরিবার নির্বাচন করুন",
                                selectedLabel = households.getOrNull(selectedHhIdx)?.let { "গৃহ ${it.censusHouseNumber} / পরিবার ${it.householdNumber}" }.orEmpty(),
                                options = households.map { "গৃহ ${it.censusHouseNumber} / পরিবার ${it.householdNumber}" },
                                onSelected = { idx, _ -> selectedHhIdx = idx }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        ManualDropdown(
                            label = "রিভিশনাল কারণ",
                            selectedLabel = selectedReason,
                            options = CodeDirectories.revisionalReasons,
                            onSelected = { _, opt -> selectedReason = opt }
                        )
                        Spacer(Modifier.height(8.dp))
                        ManualOutlinedField(
                            label = "নোট / বিবরণ (যেমন: মায়ের Q31–Q33 আপডেট অনুস্মারক)",
                            value = eventNote,
                            onValueChange = { eventNote = it }
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val hhId = households.getOrNull(selectedHhIdx)?.householdId.orEmpty()
                                onAddLog("BIRTH_OR_GUEST", selectedReason, eventNote.trim(), hhId)
                                eventNote = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("রিভিশনাল লগ সংরক্ষণ করুন")
                        }
                    }
                }
                1 -> {
                    val activeMembers = remember(allMembers, households) {
                        val hhIds = households.map { it.householdId }.toSet()
                        allMembers.filter { it.householdId in hhIds && !it.isDeletedInRevisional }
                    }
                    if (activeMembers.isEmpty()) {
                        SectionCard { Text("এই গণনা ব্লকে কোনো সক্রিয় সদস্য নেই।", color = TextSecondary) }
                    } else {
                        activeMembers.forEach { m ->
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderNeutral),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.serialNumber} - ${m.q1Name}", style = MaterialTheme.typography.titleSmall)
                                        Text("বয়স: ${m.q4bAge} • সম্পর্ক কোড: ${m.q2RelationshipCode}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    OutlinedButton(
                                        onClick = { selectedMemberForDeath = m },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("মৃত্যু চিহ্নিত", color = AlertRed)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (logs.isEmpty()) {
                        SectionCard { Text("কোনো রিভিশনাল লগ এখনও সংরক্ষিত হয়নি।", color = TextSecondary) }
                    } else {
                        logs.forEach { log ->
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderNeutral),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        com.example.ui.i18n.AppStrings.revisionalEventLabel(log.eventType),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CensusBluePrimary
                                    )
                                    Text("কারণ: ${log.reason}", style = MaterialTheme.typography.bodySmall)
                                    if (log.note.isNotBlank()) Text("নোট: ${log.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(CodeDirectories.formatTimestamp(log.timestamp), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedMemberForDeath?.let { target ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selectedMemberForDeath = null },
            title = { Text("মৃত্যু নথিভুক্ত করুন", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    Text("${target.serialNumber} - ${target.q1Name} কে রিভিশনাল রাউন্ডে মৃত হিসেবে চিহ্নিত করবেন?")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "অন্যান্য সদস্যদের ক্রমিক সংখ্যা ও উত্তরদাতার স্বাক্ষর অপরিবর্তিত থাকবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    ManualOutlinedField(label = "মন্তব্য (ঐচ্ছিক)", value = note, onValueChange = { note = it })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMarkDeceased(target, "মৃত্যু (রেফারেন্স তারিখের আগে)", note.trim())
                        selectedMemberForDeath = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMemberForDeath = null }) { Text("বাতিল") }
            }
        )
    }
}

/** Supervisor Verification Module — 20% random sampling (Manual p.146–147). */
@Composable
fun SupervisorModuleScreen(
    eb: EnumerationBlockEntity?,
    households: List<HouseholdEntity>,
    allMembers: List<HouseholdMemberEntity>,
    onBack: () -> Unit,
    onVerifyHousehold: (HouseholdEntity, remark: String, signature: String) -> Unit
) {
    BackHandler { onBack() }
    val sampled = remember(households) {
        households.filter { it.supervisorSampled || it.supervisorVerified }
    }
    var activeHh by remember { mutableStateOf<HouseholdEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusTopBar(
            title = "সুপারভাইজার মডিউল (২০% যাচাই)",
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
            SectionCard(title = "নমুনা যাচাই সারসংক্ষেপ") {
                Text("গণনা ব্লক: ${eb?.fullCode ?: "নির্বাচিত নয়"}", style = MaterialTheme.typography.bodyMedium)
                Text("মোট পরিবার: ${households.size} • ২০% নমুনা: ${sampled.size}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("যাচাই সম্পন্ন: ${sampled.count { it.supervisorVerified }}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
            }
            Spacer(Modifier.height(10.dp))
            if (sampled.isEmpty()) {
                WarningCalloutBox(
                    "এখনও কোনো পরিবার সুপারভাইজার যাচাইয়ের জন্য নির্বাচিত হয়নি। ড্যাশবোর্ড থেকে 'সিঙ্ক' চালালে সিঙ্কড পরিবারগুলোর মধ্যে স্বয়ংক্রিয়ভাবে ২০% পরিবার দৈবচয়নের মাধ্যমে নির্বাচিত হবে।"
                )
            } else {
                sampled.forEach { hh ->
                    val membersCount = allMembers.count { it.householdId == hh.householdId && !it.isDeletedInRevisional }
                    Surface(
                        color = if (hh.supervisorVerified) CensusBlueLight.copy(alpha = 0.4f) else SurfaceWhite,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (hh.supervisorVerified) SuccessGreen else BorderNeutral),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { activeHh = hh }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = if (hh.supervisorVerified) SuccessGreen else CensusBluePrimary
                            )
                            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(
                                    "গৃহ ${hh.censusHouseNumber} / পরিবার ${hh.householdNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    "প্রধান: ${hh.hloHeadName.ifBlank { "—" }} • সদস্য: $membersCount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (hh.supervisorVerified) {
                                    Text("যাচাই সম্পন্ন • মন্তব্য: ${hh.supervisorRemark.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                }
                            }
                            Text("পর্যালোচনা", style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
                        }
                    }
                }
            }
        }
    }

    activeHh?.let { hh ->
        val hhMembers = allMembers.filter { it.householdId == hh.householdId && !it.isDeletedInRevisional }
        var verifiedCheck by remember { mutableStateOf(hh.supervisorVerified) }
        var remark by remember { mutableStateOf(hh.supervisorRemark) }
        var hasInk by remember { mutableStateOf(hh.supervisorSignature.isNotBlank()) }
        var sigData by remember { mutableStateOf(hh.supervisorSignature) }
        var clearTrigger by remember { mutableIntStateOf(0) }
        var err by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { activeHh = null },
            title = { Text("সুপারভাইজার যাচাই: গৃহ ${hh.censusHouseNumber}", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("সদস্য তালিকা (কেবল পাঠযোগ্য):", style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
                    Spacer(Modifier.height(4.dp))
                    hhMembers.forEach { m ->
                        Text("• ${m.serialNumber}. ${m.q1Name} (বয়স: ${m.q4bAge})", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ManualCheckboxRow(
                        label = "সমস্ত সদস্যের তথ্য যাচাই করা হয়েছে",
                        checked = verifiedCheck,
                        onCheckedChange = { verifiedCheck = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(label = "সুপারভাইজারের মন্তব্য", value = remark, onValueChange = { remark = it })
                    Spacer(Modifier.height(8.dp))
                    Text("সুপারভাইজারের স্বাক্ষর:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    SignaturePadCanvas(
                        height = 140.dp,
                        clearTrigger = clearTrigger,
                        onSignedChange = { ink, enc ->
                            hasInk = ink
                            sigData = enc
                        }
                    )
                    TextButton(onClick = {
                        clearTrigger++
                        hasInk = false
                        sigData = ""
                    }) {
                        Text("স্বাক্ষর মুছুন")
                    }
                    if (err.isNotBlank()) WarningCalloutBox(err)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            !verifiedCheck -> err = "অনুগ্রহ করে 'সমস্ত সদস্যের তথ্য যাচাই করা হয়েছে' টিক দিন।"
                            !hasInk && sigData.isBlank() -> err = "অনুগ্রহ করে সুপারভাইজারের স্বাক্ষর করুন।"
                            else -> {
                                onVerifyHousehold(hh, remark.trim(), sigData)
                                activeHh = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary)
                ) {
                    Text("মন্তব্য সিঙ্ক করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeHh = null }) { Text("বন্ধ করুন") }
            }
        )
    }
}
