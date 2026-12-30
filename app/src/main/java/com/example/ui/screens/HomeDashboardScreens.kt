package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.NightShelter
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.local.SyncLogEntity
import com.example.data.local.TrainingAccountEntity
import com.example.data.reference.CodeDirectories
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.data.sync.CloudSyncResult
import com.example.data.sync.connectFirebaseCloudAccount
import com.example.data.sync.disconnectFirebaseCloudAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.AppRoute
import com.example.ui.components.CensusTopBar
import com.example.ui.components.FooterBranding
import com.example.ui.components.ManualCheckboxRow
import com.example.ui.components.ManualCodeDropdown
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.SectionCard
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.TrainingBadgeRow
import com.example.ui.components.WarningCalloutBox
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBg
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBlueLight
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.UUID

/** EB Location Home Screen matched closely to Manual p.56 top screenshot. */
@Composable
fun EbLocationHomeScreen(
    account: TrainingAccountEntity?,
    ebs: List<EnumerationBlockEntity>,
    selectedEb: EnumerationBlockEntity?,
    onOpenMenu: () -> Unit,
    onRefresh: () -> Unit,
    onSelectEb: (String) -> Unit,
    onCreateEb: (EnumerationBlockEntity) -> Unit,
    onStartEnumeration: () -> Unit
) {
    var showAddEbDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            showMenu = true,
            onMenu = onOpenMenu,
            showRefresh = true,
            onRefresh = onRefresh,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            TrainingBadgeRow(subtitle = "জনসংখ্যা গণনা")
            Spacer(Modifier.height(6.dp))

            if (ebs.isEmpty()) {
                WarningCalloutBox(
                    "কোনো ট্রেনিং গণনা ব্লক (EB) এখনো তৈরি করা হয়নি। কাল্পনিক সরকারি তথ্য স্বয়ংক্রিয়ভাবে দেখানো হয় না — নিচের বোতামে আপনার নিজস্ব ট্রেনিং EB যোগ করুন।"
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { showAddEbDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_eb_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("নতুন ট্রেনিং গণনা ব্লক (EB) যোগ করুন")
                }
            } else {
                val activeIndex = ebs.indexOfFirst { it.ebId == selectedEb?.ebId }.coerceAtLeast(0)
                SectionCard(title = "স্থানের বিবরণ - গণনা ব্লক (EB) (${activeIndex + 1}/${ebs.size})") {
                    ManualDropdown(
                        label = "গণনা ব্লক (EB) নির্বাচন করুন",
                        selectedLabel = selectedEb?.let { "${it.ebNumber} - ${it.fullCode}" }.orEmpty(),
                        options = ebs.map { "${it.ebNumber} - ${it.fullCode}" },
                        onSelected = { idx, _ -> onSelectEb(ebs[idx].ebId) }
                    )
                    Spacer(Modifier.height(10.dp))
                    if (selectedEb != null) {
                        LocationInfoRow("রাজ্য/কেন্দ্রশাসিত অঞ্চল", "${selectedEb.stateName} - ${selectedEb.stateCode}")
                        LocationInfoRow("জেলা", "${selectedEb.districtName} - ${selectedEb.districtCode}")
                        LocationInfoRow("সমষ্টি উন্নয়ন ব্লক/সাব-ডিস্ট্রিক্ট", "${selectedEb.subDistrictName} - ${selectedEb.subDistrictCode}")
                        LocationInfoRow("শহর/গ্রাম", "${selectedEb.townVillageName} - ${selectedEb.townVillageCode}")
                        LocationInfoRow("ওয়ার্ড কোড", selectedEb.wardCode)
                        LocationInfoRow("গণনা ব্লক (EB) নম্বর", selectedEb.ebNumber)
                        LocationInfoRow("উপ-গণনা ব্লক (Sub-EB) নম্বর", selectedEb.subEbNumber)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showAddEbDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("আরেকটি ট্রেনিং EB যোগ করুন")
                    }
                }

                Spacer(Modifier.height(12.dp))
                SectionCard(title = "সংক্ষিপ্ত গৃহ তালিকা (AHL) অনুযায়ী") {
                    AhlStatBox("জনসংখ্যা", (selectedEb?.ahlPopulation ?: 0).toString())
                    Spacer(Modifier.height(8.dp))
                    AhlStatBox("সেন্সাস গৃহের সংখ্যা", (selectedEb?.ahlCensusHouses ?: 0).toString())
                    Spacer(Modifier.height(8.dp))
                    AhlStatBox("পরিবার সংখ্যা", (selectedEb?.ahlHouseholds ?: 0).toString())
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onStartEnumeration,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("start_enumeration_button")
                ) {
                    Text("জনসংখ্যা গণনা শুরু করুন", style = MaterialTheme.typography.titleSmall)
                }
            }
            Spacer(Modifier.height(12.dp))
            FooterBranding()
        }
    }

    if (showAddEbDialog && account != null) {
        AddTrainingEbDialog(
            ownerUserId = account.userId,
            onDismiss = { showAddEbDialog = false },
            onSave = {
                onCreateEb(it)
                showAddEbDialog = false
            }
        )
    }
}

@Composable
private fun LocationInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(":  ", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AhlStatBox(label: String, count: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CensusBlueLight.copy(alpha = 0.45f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, BorderNeutral)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(count, style = MaterialTheme.typography.titleMedium, color = CensusBluePrimary)
        }
    }
}

@Composable
private fun AddTrainingEbDialog(
    ownerUserId: String,
    onDismiss: () -> Unit,
    onSave: (EnumerationBlockEntity) -> Unit
) {
    var stateCode by remember { mutableStateOf("20") }
    var districtCode by remember { mutableStateOf("19") }
    var subDistrictName by remember { mutableStateOf("") }
    var subDistrictCode by remember { mutableStateOf("001") }
    var townName by remember { mutableStateOf("") }
    var townCode by remember { mutableStateOf("0001") }
    var wardCode by remember { mutableStateOf("0000") }
    var ebNumber by remember { mutableStateOf("000100") }
    var subEbNumber by remember { mutableStateOf("00") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val districts = remember(stateCode) { CodeDirectories.districtsForState(stateCode) }
    val stateName = CodeDirectories.allStateCodes.firstOrNull { it.code == stateCode }?.label.orEmpty()
    val districtName = districts.firstOrNull { it.code == districtCode }?.label.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন ট্রেনিং EB তৈরি করুন", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                ManualCodeDropdown(
                    label = "রাজ্য/কেন্দ্রশাসিত অঞ্চল",
                    selectedCode = stateCode,
                    options = CodeDirectories.allStateCodes,
                    searchable = true,
                    onSelected = {
                        stateCode = it.code
                        districtCode = CodeDirectories.districtsForState(it.code).firstOrNull()?.code ?: "01"
                    }
                )
                Spacer(Modifier.height(8.dp))
                ManualCodeDropdown(
                    label = "জেলা",
                    selectedCode = districtCode,
                    options = districts,
                    searchable = true,
                    onSelected = { districtCode = it.code }
                )
                Spacer(Modifier.height(8.dp))
                ManualOutlinedField("ব্লক/সাব-ডিস্ট্রিক্টের নাম", subDistrictName, { subDistrictName = it }, placeholder = "ট্রেনিং ব্লকের নাম")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManualOutlinedField("ব্লক কোড", subDistrictCode, { subDistrictCode = it }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number, maxLength = 5)
                    ManualOutlinedField("ওয়ার্ড কোড", wardCode, { wardCode = it }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number, maxLength = 4)
                }
                Spacer(Modifier.height(8.dp))
                ManualOutlinedField("গ্রাম/শহরের নাম", townName, { townName = it }, placeholder = "ট্রেনিং এলাকা")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ManualOutlinedField("গ্রাম/শহর কোড", townCode, { townCode = it }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number, maxLength = 6)
                    ManualOutlinedField("EB নম্বর", ebNumber, { ebNumber = it }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number, maxLength = 6)
                }
                Spacer(Modifier.height(8.dp))
                ManualOutlinedField("উপ-EB নম্বর", subEbNumber, { subEbNumber = it }, keyboardType = KeyboardType.Number, maxLength = 2)
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (ebNumber.isBlank() || townName.isBlank()) {
                        errorMsg = "EB নম্বর এবং গ্রাম/শহরের নাম দিন।"
                        return@Button
                    }
                    val full = "$stateCode$districtCode$subDistrictCode$townCode$wardCode$ebNumber"
                    onSave(
                        EnumerationBlockEntity(
                            ebId = UUID.randomUUID().toString(),
                            ownerUserId = ownerUserId,
                            ebNumber = ebNumber.trim(),
                            subEbNumber = subEbNumber.trim().ifBlank { "00" },
                            fullCode = full,
                            stateName = stateName,
                            stateCode = stateCode,
                            districtName = districtName,
                            districtCode = districtCode,
                            subDistrictName = subDistrictName.trim().ifBlank { "ট্রেনিং ব্লক" },
                            subDistrictCode = subDistrictCode.trim().ifBlank { "001" },
                            townVillageName = townName.trim(),
                            townVillageCode = townCode.trim().ifBlank { "0001" },
                            wardCode = wardCode.trim().ifBlank { "0000" }
                        )
                    )
                }
            ) { Text("সংরক্ষণ করুন") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

/** 2x4 EB Action Dashboard matched closely to Manual p.56 bottom screenshot. */
@Composable
fun EbDashboardScreen(
    eb: EnumerationBlockEntity?,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onNewHousehold: () -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    BackHandler { onBack() }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা",
            showBack = true,
            onBack = onBack,
            showMenu = false,
            showHome = true,
            onHome = onOpenMenu,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            TrainingBadgeRow(subtitle = "জনসংখ্যা গণনা")
            Spacer(Modifier.height(6.dp))

            // EB Banner strip matching p.56 yellow-tinted band
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF8E1),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFFF5A623))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "গণনা ব্লক (EB) নম্বর : ${eb?.ebNumber ?: "—"}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    if (eb?.isMarkedComplete == true) {
                        Text("সম্পূর্ণ", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Exact 2x4 Grid from p.56 screenshot
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(Icons.Default.GroupAdd, "পরিবারের তথ্য পূরণ", Color(0xFF1565C0), Modifier.weight(1f).testTag("dash_add_hh"), onNewHousehold)
                DashboardGridCard(Icons.Default.EditNote, "তথ্য আপডেট করুন", Color(0xFFEF6C00), Modifier.weight(1f).testTag("dash_update_data")) { onNavigate(AppRoute.HouseholdListUpdate) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(Icons.Default.Summarize, "সারাংশ দেখুন", Color(0xFF2E7D32), Modifier.weight(1f).testTag("dash_summary")) { onNavigate(AppRoute.EbSummary) }
                DashboardGridCard(Icons.Default.PendingActions, "বাকি থাকা কাজের সারাংশ", Color(0xFF6A1B9A), Modifier.weight(1f).testTag("dash_pending")) { onNavigate(AppRoute.RemainingWorkSummary) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(Icons.Default.Sync, "সিঙ্ক করুন", Color(0xFF00838F), Modifier.weight(1f).testTag("dash_sync")) { onNavigate(AppRoute.SyncScreen) }
                DashboardGridCard(Icons.Default.TaskAlt, "সম্পূর্ণ হিসেবে চিহ্নিত করুন", Color(0xFF558B2F), Modifier.weight(1f).testTag("dash_mark_complete")) { onNavigate(AppRoute.MarkComplete) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardGridCard(Icons.Default.NightShelter, "গৃহহীন পরিবারের গণনা", Color(0xFFD84315), Modifier.weight(1f).testTag("dash_houseless")) { onNavigate(AppRoute.Houseless) }
                DashboardGridCard(Icons.Default.PublishedWithChanges, "সংশোধনী পর্বের গণনা", Color(0xFF4527A0), Modifier.weight(1f).testTag("dash_revisional")) { onNavigate(AppRoute.RevisionalRound) }
            }
            Spacer(Modifier.height(16.dp))
            FooterBranding()
        }
    }
}

@Composable
private fun DashboardGridCard(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clickable(onClick = onClick),
        color = SurfaceWhite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderNeutral),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Household List & Update Screen (Manual p.57). */
@Composable
fun HouseholdListUpdateScreen(
    households: List<HouseholdEntity>,
    onBack: () -> Unit,
    onAddNew: () -> Unit,
    onEditHousehold: (HouseholdEntity) -> Unit,
    onOpenMembers: (String) -> Unit,
    onDeleteHousehold: (HouseholdEntity) -> Unit
) {
    BackHandler { onBack() }
    var search by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<HouseholdEntity?>(null) }

    val filtered = remember(households, search) {
        if (search.isBlank()) households
        else households.filter {
            it.buildingNumber.contains(search, true) ||
                it.censusHouseNumber.contains(search, true) ||
                it.hloHeadName.contains(search, true) ||
                it.respondentName.contains(search, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("তথ্য আপডেট করুন (পরিবার তালিকা)", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(modifier = Modifier.weight(1f).padding(14.dp).widthIn(max = 600.dp).align(Alignment.CenterHorizontally)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ManualOutlinedField(
                    label = "",
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "বাড়ি/সেন্সাস গৃহ/প্রধানের নাম খুঁজুন",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAddNew,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.heightIn(min = 52.dp)
                ) { Text("+ নতুন") }
            }
            Spacer(Modifier.height(10.dp))
            if (filtered.isEmpty()) {
                SectionCard {
                    Text("কোনো পরিবার নথিভুক্ত নেই। \"পরিবারের তথ্য পূরণ\" থেকে নতুন পরিবার যোগ করুন।", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.householdId }) { hh ->
                        val statusColor = when (hh.status) {
                            HouseholdEntity.STATUS_VERIFIED, HouseholdEntity.STATUS_SYNCED -> SuccessGreen
                            HouseholdEntity.STATUS_COMPLETE -> CensusBluePrimary
                            else -> AlertRed
                        }
                        val statusText = when (hh.status) {
                            HouseholdEntity.STATUS_VERIFIED -> "যাচাইকৃত"
                            HouseholdEntity.STATUS_SYNCED -> "সিঙ্কড"
                            HouseholdEntity.STATUS_COMPLETE -> "সম্পূর্ণ"
                            else -> "অসম্পূর্ণ"
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderNeutral)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("বাড়ি: ${hh.buildingNumber} | গৃহ: ${hh.censusHouseNumber} | পরিবার: ${hh.householdNumber}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Surface(color = statusColor.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                                        Text(statusText, color = statusColor, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("ব্যবহার: ${hh.presentUse} • সদস্য: ${hh.currentMemberCount}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                if (hh.hloHeadName.isNotBlank()) {
                                    Text("প্রধান: ${hh.hloHeadName}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                }
                                if (hh.seId.isNotBlank()) {
                                    Text("SE ID: ${hh.seId}", style = MaterialTheme.typography.labelSmall, color = CensusBluePrimary)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onEditHousehold(hh) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("গৃহ বিবরণ")
                                    }
                                    if (hh.presentUse !in listOf("অ-বাসগৃহ", "খালি", "তালাবদ্ধ", "ধ্বংসপ্রাপ্ত")) {
                                        Button(onClick = { onOpenMembers(hh.householdId) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                            Text("সদস্য (${hh.currentMemberCount})")
                                        }
                                    }
                                    IconButton(onClick = { deleteTarget = hh }) {
                                        Icon(Icons.Default.Delete, contentDescription = "মুছে ফেলুন", tint = AlertRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("পরিবার মুছে ফেলবেন?") },
            text = { Text("বাড়ি ${deleteTarget!!.buildingNumber}, গৃহ ${deleteTarget!!.censusHouseNumber}-এর সমস্ত সদস্য তথ্য মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHousehold(deleteTarget!!)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) { Text("মুছে ফেলুন") }
            },
            dismissButton = { OutlinedButton(onClick = { deleteTarget = null }) { Text("বাতিল") } }
        )
    }
}

@Composable
fun EbSummaryScreen(
    eb: EnumerationBlockEntity?,
    households: List<HouseholdEntity>,
    members: List<HouseholdMemberEntity>,
    houselessCount: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val ebHhIds = remember(households) { households.map { it.householdId }.toSet() }
    val activeMembers = remember(members, ebHhIds) {
        members.filter { it.householdId in ebHhIds && !it.isDeletedInRevisional }
    }
    val males = activeMembers.count { it.q3GenderCode == "1" }
    val females = activeMembers.count { it.q3GenderCode == "2" }
    val transgender = activeMembers.count { it.q3GenderCode == "3" }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("সারাংশ দেখুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "EB নম্বর: ${eb?.ebNumber ?: "—"} — সারসংক্ষেপ") {
                AhlStatBox("মোট বাড়ি", households.distinctBy { it.buildingNumber }.size.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("মোট সেন্সাস গৃহ", households.distinctBy { it.censusHouseNumber }.size.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("মোট পরিবার", households.count { it.presentUse !in listOf("অ-বাসগৃহ", "খালি", "তালাবদ্ধ", "ধ্বংসপ্রাপ্ত") }.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("গৃহহীন পরিবার রেকর্ড", houselessCount.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("মোট জনসংখ্যা", activeMembers.size.toString())
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "লিঙ্গভিত্তিক জনসংখ্যা (Q3)") {
                AhlStatBox("পুরুষ (১)", males.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("মহিলা (২)", females.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("রূপান্তরকামী ব্যক্তি (৩)", transgender.toString())
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "স্ট্যাটাস অনুযায়ী পরিবার") {
                AhlStatBox("অসম্পূর্ণ", households.count { it.status == HouseholdEntity.STATUS_INCOMPLETE }.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("সম্পূর্ণ (সিঙ্ক বাকি)", households.count { it.status == HouseholdEntity.STATUS_COMPLETE }.toString())
                Spacer(Modifier.height(6.dp))
                AhlStatBox("সিঙ্কড / যাচাইকৃত", households.count { it.status == HouseholdEntity.STATUS_SYNCED || it.status == HouseholdEntity.STATUS_VERIFIED }.toString())
            }
            FooterBranding()
        }
    }
}

@Composable
fun RemainingWorkSummaryScreen(
    households: List<HouseholdEntity>,
    onBack: () -> Unit,
    onOpenHousehold: (String) -> Unit
) {
    BackHandler { onBack() }
    val pending = remember(households) {
        households.filter { it.status == HouseholdEntity.STATUS_INCOMPLETE || it.status == HouseholdEntity.STATUS_COMPLETE }
    }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("বাকি থাকা কাজের সারাংশ", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(modifier = Modifier.weight(1f).padding(16.dp).widthIn(max = 580.dp).align(Alignment.CenterHorizontally)) {
            SectionCard(title = "অসমাপ্ত ও আনসিঙ্কড তালিকা") {
                Text("অসম্পূর্ণ পরিবার: ${households.count { it.status == HouseholdEntity.STATUS_INCOMPLETE }}", color = AlertRed, style = MaterialTheme.typography.titleSmall)
                Text("সম্পূর্ণ কিন্তু সিঙ্ক হয়নি: ${households.count { it.status == HouseholdEntity.STATUS_COMPLETE }}", color = CensusBluePrimary, style = MaterialTheme.typography.titleSmall)
            }
            Spacer(Modifier.height(10.dp))
            if (pending.isEmpty()) {
                SectionCard { Text("কোনো বাকি থাকা কাজ নেই!", color = SuccessGreen, style = MaterialTheme.typography.titleSmall) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pending, key = { it.householdId }) { hh ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenHousehold(hh.householdId) },
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderNeutral)
                        ) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("বাড়ি ${hh.buildingNumber} / গৃহ ${hh.censusHouseNumber} / পরিবার ${hh.householdNumber}", style = MaterialTheme.typography.titleSmall)
                                    Text(if (hh.status == HouseholdEntity.STATUS_INCOMPLETE) "অসম্পূর্ণ — ক্লিক করে সম্পূর্ণ করুন" else "সিঙ্ক বাকি", style = MaterialTheme.typography.bodySmall, color = if (hh.status == HouseholdEntity.STATUS_INCOMPLETE) AlertRed else CensusBluePrimary)
                                }
                                Text("খুলুন →", color = CensusBluePrimary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyncScreen(
    isCloudConfigured: Boolean,
    isSyncing: Boolean,
    pendingCount: Int,
    lastResult: CloudSyncResult?,
    logs: List<SyncLogEntity>,
    onBack: () -> Unit,
    onTriggerSync: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cloudEmail by remember {
        mutableStateOf(
            if (isCloudConfigured) {
                try { com.google.firebase.Firebase.auth.currentUser?.email ?: com.google.firebase.Firebase.auth.currentUser?.uid } catch (_: Throwable) { null }
            } else null
        )
    }
    var cloudAuthLoading by remember { mutableStateOf(false) }
    var cloudAuthError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("সিঙ্ক করুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (isCloudConfigured) {
                SectionCard(title = "Firebase ক্লাউড সিঙ্ক অ্যাকাউন্ট") {
                    Text(
                        text = if (!cloudEmail.isNullOrBlank()) {
                            "ক্লাউড সিঙ্ক সংযুক্ত: $cloudEmail"
                        } else {
                            "আপনার ট্রেনিং লগইন Username/Password দিয়েই চলবে। ডেটা Firebase Firestore ক্লাউডে ব্যাকআপ রাখতে নিচের বোতাম থেকে সংযুক্ত করুন।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!cloudEmail.isNullOrBlank()) SuccessGreen else TextSecondary
                    )
                    if (!cloudAuthError.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(cloudAuthError!!, style = MaterialTheme.typography.labelSmall, color = AlertRed)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (cloudEmail.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                cloudAuthError = null
                                cloudAuthLoading = true
                                connectFirebaseCloudAccount(
                                    context = context,
                                    scope = scope,
                                    onSuccess = { email ->
                                        cloudAuthLoading = false
                                        cloudEmail = email
                                    },
                                    onCancelled = { cloudAuthLoading = false },
                                    onError = { msg ->
                                        cloudAuthLoading = false
                                        cloudAuthError = msg
                                    }
                                )
                            },
                            enabled = !cloudAuthLoading,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("connect_firebase_cloud_button")
                        ) {
                            if (cloudAuthLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("সংযুক্ত হচ্ছে...")
                            } else {
                                Text("Google দিয়ে ক্লাউড সিঙ্ক সংযুক্ত করুন")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                disconnectFirebaseCloudAccount(context, scope) {
                                    cloudEmail = null
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("disconnect_firebase_cloud_button")
                        ) {
                            Text("ক্লাউড সিঙ্ক বিচ্ছিন্ন করুন", color = AlertRed)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            SectionCard(title = "সিঙ্ক সংযোগ অবস্থা") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isCloudConfigured && !cloudEmail.isNullOrBlank()) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (isCloudConfigured && !cloudEmail.isNullOrBlank()) SuccessGreen else CensusBluePrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isCloudConfigured && !cloudEmail.isNullOrBlank() -> "Firebase Firestore ক্লাউড সিঙ্ক সক্রিয়"
                            isCloudConfigured -> "অফলাইন স্টোরেজ সক্রিয় (ক্লাউড সংযোগ ঐচ্ছিক)"
                            else -> "অফলাইন ট্রেনিং স্টোরেজ মোড"
                        },
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("সিঙ্কের জন্য প্রস্তুত সম্পূর্ণ পরিবার: $pendingCount টি", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onTriggerSync,
                    enabled = !isSyncing && pendingCount > 0,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sync_now_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("সিঙ্ক হচ্ছে...")
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("এখনই সিঙ্ক করুন")
                    }
                }
                if (lastResult != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = if (lastResult.success) SuccessGreenBg else AlertRedBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lastResult.message,
                            color = if (lastResult.success) SuccessGreen else AlertRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "সিঙ্ক ইতিহাস") {
                if (logs.isEmpty()) {
                    Text("এখনো কোনো সিঙ্ক লগ নেই।", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else {
                    logs.forEach { log ->
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Text("${log.modeLabel} • ${log.status} (${log.syncedRecordsCount} টি)", style = MaterialTheme.typography.labelLarge, color = CensusBluePrimary)
                            Text(log.message, style = MaterialTheme.typography.bodySmall)
                            Text(CodeDirectories.formatTimestamp(log.timestamp), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        HorizontalDivider(color = BorderNeutral.copy(alpha = 0.5f))
                    }
                }
            }
            FooterBranding()
        }
    }
}

@Composable
fun MarkCompleteScreen(
    eb: EnumerationBlockEntity?,
    incompleteCount: Int,
    onBack: () -> Unit,
    onCompleteEb: (String) -> Unit
) {
    BackHandler { onBack() }
    var checked by remember { mutableStateOf(false) }
    var clearTrigger by remember { mutableIntStateOf(0) }
    var hasSignature by remember { mutableStateOf(false) }
    var sigData by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("সম্পূর্ণ হিসেবে চিহ্নিত করুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (incompleteCount > 0) {
                WarningCalloutBox("সতর্কতা: এখনো $incompleteCount টি অসম্পূর্ণ পরিবার রয়েছে। সম্পূর্ণ করার আগে সব পরিবার যাচাই করুন।")
                Spacer(Modifier.height(10.dp))
            }
            SectionCard(title = "সম্পূর্ণ অন্তর্ভুক্তির শংসাপত্র (AHL অনুচ্ছেদ ৬)") {
                Text("গণনা ব্লক (EB): ${eb?.ebNumber ?: "—"}", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                ManualCheckboxRow(
                    label = "আমি নিশ্চিত করছি যে, আমার নির্ধারিত ট্রেনিং গণনা ব্লকের সমস্ত বাড়ি, সেন্সাস গৃহ ও পরিবারের তথ্য সঠিকভাবে নথিভুক্ত করেছি।",
                    checked = checked,
                    onCheckedChange = { checked = it }
                )
                Spacer(Modifier.height(10.dp))
                Text("গণনাকারীর স্বাক্ষর:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(6.dp))
                SignaturePadCanvas(clearTrigger = clearTrigger) { ink, encoded ->
                    hasSignature = ink
                    sigData = encoded
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { clearTrigger++; hasSignature = false; sigData = "" }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("মুছে ফেলুন")
                    }
                    Button(
                        onClick = { onCompleteEb(sigData) },
                        enabled = checked && hasSignature,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("সেভ করুন") }
                }
            }
            FooterBranding()
        }
    }
}
