package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.TrainingAccountEntity
import com.example.data.reference.CodeDirectories
import com.example.ui.AppRoute
import com.example.ui.components.CensusTopBar
import com.example.ui.components.FooterBranding
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.SectionCard
import com.example.ui.components.TrainingBadgeRow
import com.example.ui.components.WarningCalloutBox
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.tr
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AppBackgroundChoice
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBlueLight
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Navigation Drawer matched to Manual p.159 screenshot + ALL text-listed options:
 * Profile, About, Change Password, Download EB Map, Device Check, Help,
 * Keyboard Language Guide, Supervisor Module (when Supervisor), Logout.
 */
@Composable
fun CensusDrawerContent(
    account: TrainingAccountEntity?,
    downloadedSeCount: Int,
    onNavigate: (AppRoute) -> Unit,
    onLogoutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = SurfaceWhite,
        modifier = Modifier.width(300.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header strip matching p.159 screenshot
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CensusBlueLight
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = CensusBluePrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = account?.username ?: "training_user",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = account?.designation ?: "TRAINING_ENUMERATOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${tr("ডাউনলোড করা SE আইডি", "Downloaded SE IDs", "डाउनलोड की गई SE आईडी")}: $downloadedSeCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = CensusBluePrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                DrawerMenuRow(Icons.Default.Language, account?.language ?: "বাংলা", onClick = {})
                HorizontalDivider(color = BorderNeutral.copy(alpha = 0.6f))
                DrawerMenuRow(Icons.Default.Person, tr("প্রোফাইল (Profile)", "Profile", "प्रोफ़ाइल (Profile)"), testTag = "drawer_profile") {
                    onNavigate(AppRoute.Profile)
                }
                DrawerMenuRow(Icons.Default.Info, tr("অ্যাপটি সম্পর্কে জানুন (About)", "About this App", "ऐप के बारे में (About)"), testTag = "drawer_about") {
                    onNavigate(AppRoute.About)
                }
                DrawerMenuRow(Icons.Default.Password, tr("পাসওয়ার্ড পরিবর্তন করুন (Change Password)", "Change Password", "पासवर्ड बदलें"), testTag = "drawer_change_password") {
                    onNavigate(AppRoute.ChangePassword)
                }
                DrawerMenuRow(Icons.Default.Map, tr("গণনা ব্লকের (EB) মানচিত্র", "Download EB Map", "गणना ब्लॉक (EB) मानचित्र"), testTag = "drawer_eb_map") {
                    onNavigate(AppRoute.DownloadEbMap)
                }
                DrawerMenuRow(Icons.Default.PhoneAndroid, tr("ডিভাইস পরীক্ষা করুন (Device Check)", "Device Check", "डिवाइस जाँच (Device Check)"), testTag = "drawer_device_check") {
                    onNavigate(AppRoute.DeviceCheck)
                }
                DrawerMenuRow(Icons.AutoMirrored.Filled.HelpOutline, tr("হেল্প (Help)", "Help", "सहायता (Help)"), testTag = "drawer_help") {
                    onNavigate(AppRoute.Help)
                }
                DrawerMenuRow(Icons.Default.Keyboard, tr("কী-বোর্ডের ভাষা কীভাবে পরিবর্তন করবেন", "How to change keyboard language", "कीबोर्ड की भाषा कैसे बदलें"), testTag = "drawer_keyboard") {
                    onNavigate(AppRoute.KeyboardLanguageGuide)
                }
                DrawerMenuRow(Icons.Default.SupervisorAccount, tr("সুপারভাইজার মডিউল (২০% যাচাই)", "Supervisor Module (20% check)", "सुपरवाइज़र मॉड्यूल (20% जाँच)"), testTag = "drawer_supervisor") {
                    onNavigate(AppRoute.SupervisorModule)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderNeutral.copy(alpha = 0.6f))
                DrawerMenuRow(Icons.AutoMirrored.Filled.Logout, tr("লগ আউট (Logout)", "Logout", "लॉग आउट (Logout)"), tint = AlertRed, testTag = "drawer_logout") {
                    onLogoutClick()
                }
            }

            FooterBranding()
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color = TextPrimary,
    testTag: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = tint)
    }
}

@Composable
fun LogoutConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("লগ আউট নিশ্চিত করুন", "Confirm Logout", "लॉग आउट की पुष्टि करें"), style = MaterialTheme.typography.titleMedium) },
        text = {
            Text(
                tr(
                    "আপনি কি নিশ্চিতভাবে লগ আউট করতে চান? আপনার সংরক্ষিত অফলাইন ট্রেনিং ডেটা ডিভাইসেই নিরাপদ থাকবে।",
                    "Are you sure you want to log out? Your saved offline training data stays safe on this device.",
                    "क्या आप वाकई लॉग आउट करना चाहते हैं? आपका ऑफ़लाइन प्रशिक्षण डेटा सुरक्षित रहेगा।"
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
            ) { Text(tr("হ্যাঁ, লগ আউট", "Yes, Logout", "हाँ, लॉग आउट")) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(AppStrings.cancel()) }
        }
    )
}

@Composable
fun ProfileScreen(
    account: TrainingAccountEntity?,
    totalEbs: Int,
    totalHouseholds: Int,
    totalMembers: Int,
    onBack: () -> Unit,
    onSave: (fullName: String, mobile: String, role: String, bgTheme: String) -> Unit
) {
    BackHandler { onBack() }
    var fullName by remember(account) { mutableStateOf(account?.fullName.orEmpty()) }
    var mobile by remember(account) { mutableStateOf(account?.mobile.orEmpty()) }
    var role by remember(account) { mutableStateOf(account?.role ?: TrainingAccountEntity.ROLE_ENUMERATOR) }
    var bgChoice by remember(account) { mutableStateOf(AppBackgroundChoice.fromName(account?.bgTheme)) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("প্রোফাইল (Profile)", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "প্রশিক্ষণার্থীর বিবরণ") {
                Text("ইউজার আইডি: ${account?.username.orEmpty()}", style = MaterialTheme.typography.titleSmall, color = CensusBluePrimary)
                Text("নির্বাচিত ভাষা (লকড): ${account?.language ?: "বাংলা"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                ManualOutlinedField("পূর্ণ নাম", fullName, { fullName = it })
                Spacer(Modifier.height(10.dp))
                ManualOutlinedField("মোবাইল নম্বর", mobile, { mobile = it }, keyboardType = KeyboardType.Phone, maxLength = 10)
                Spacer(Modifier.height(10.dp))
                Text("ভূমিকা নির্বাচন (ট্রেনিং অনুশীলন)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                ManualRadioRow("গণনাকারী (Enumerator)", role == TrainingAccountEntity.ROLE_ENUMERATOR, { role = TrainingAccountEntity.ROLE_ENUMERATOR })
                ManualRadioRow("তত্ত্বাবধায়ক (Supervisor)", role == TrainingAccountEntity.ROLE_SUPERVISOR, { role = TrainingAccountEntity.ROLE_SUPERVISOR })
                Spacer(Modifier.height(8.dp))
                ManualDropdown(
                    label = "ব্যাকগ্রাউন্ডের রঙ",
                    selectedLabel = bgChoice.labelBn,
                    options = AppBackgroundChoice.entries.map { it.labelBn },
                    onSelected = { idx, _ -> bgChoice = AppBackgroundChoice.entries[idx] }
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onSave(fullName, mobile, role, bgChoice.name) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("প্রোফাইল সংরক্ষণ করুন") }
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "প্রশিক্ষণ পরিসংখ্যান") {
                Text("মোট ট্রেনিং গণনা ব্লক (EB): $totalEbs", style = MaterialTheme.typography.bodyMedium)
                Text("মোট নথিভুক্ত পরিবার: $totalHouseholds", style = MaterialTheme.typography.bodyMedium)
                Text("মোট নথিভুক্ত সদস্য: $totalMembers", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            FooterBranding()
        }
    }
}

@Composable
fun AboutScreen(isFirebaseConfigured: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("অ্যাপটি সম্পর্কে জানুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            TrainingBadgeRow()
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "স্বাধীন ট্রেনিং সিমুলেটর") {
                Text(
                    "এই অ্যাপটি জনগণনা ২০২৭-এর জনসংখ্যা গণনা (PE) নির্দেশিকা ম্যানুয়াল (২০৪ পৃষ্ঠা) অনুসরণ করে তৈরি একটি সম্পূর্ণ স্বাধীন প্রশিক্ষণ সিমুলেটর।",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                WarningCalloutBox(
                    "এটি কোনো সরকারি অ্যাপ নয়, সরকারি লোগো ব্যবহার করে না এবং কোনো সরকারি সার্ভার বা বাস্তব জনগণনা ডেটাবেসে সংযুক্ত নয়।"
                )
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "স্টোরেজ ও নিরাপত্তা অবস্থা") {
                Text("• লোকাল স্টোরেজ: Room SQLite (সক্রিয় — অফলাইন-ফার্স্ট)", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "• Firebase Firestore ক্লাউড সিঙ্ক: ${if (isFirebaseConfigured) "কনফিগার করা আছে" else "অফলাইন ট্রেনিং মোড (google-services.json যোগ করলে সক্রিয় হবে)"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("• Google Login: সম্পূর্ণ নিষ্ক্রিয় (নির্দেশ অনুযায়ী)", style = MaterialTheme.typography.bodyMedium)
                Text("• অ্যাপ ভার্সন: 1.0.0-training", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "ম্যানুয়াল অডিট নোট (অমীমাংসিত অসঙ্গতিসমূহ)") {
                Text("• নতুন সেন্সাস গৃহ নম্বর: পৃ. ৩৮ ও ৫৮ অনুযায়ী 9001+ ধরা হয়েছে, তবে পৃ. ৩৯-এর উদাহরণ টেবিলে 10/1-এর জন্য 0154, 0155 দেখানো আছে — উভয় তথ্য আলাদাভাবে সংরক্ষিত।", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text("• Q23 বিভাগ সংখ্যা: পৃ. ১২০-এর লেখায় ৭টি বলা হলেও তালিকা ও পরিশিষ্ট-V (পৃ. ১৭০)-এ ৬টি বিভাগ রয়েছে।", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text("• নেভিগেশন ড্রয়ার: পৃ. ১৫৯-এর টেক্সট ও স্ক্রিনশট উভয়ের সমস্ত অপশন (Profile, Device Check, কী-বোর্ড ভাষা ইত্যাদি) যুক্ত রাখা হয়েছে।", style = MaterialTheme.typography.bodySmall)
            }
            FooterBranding()
        }
    }
}

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onChangePassword: (oldPass: String, newPass: String, onResult: (Boolean, String) -> Unit) -> Unit
) {
    BackHandler { onBack() }
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("পাসওয়ার্ড পরিবর্তন করুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "নতুন পাসওয়ার্ড নির্ধারণ করুন") {
                ManualOutlinedField("বর্তমান পাসওয়ার্ড", oldPass, { oldPass = it; statusMsg = null }, keyboardType = KeyboardType.Password)
                Spacer(Modifier.height(10.dp))
                ManualOutlinedField("নতুন পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)", newPass, { newPass = it; statusMsg = null }, keyboardType = KeyboardType.Password)
                Spacer(Modifier.height(10.dp))
                ManualOutlinedField("নতুন পাসওয়ার্ড নিশ্চিত করুন", confirmPass, { confirmPass = it; statusMsg = null }, keyboardType = KeyboardType.Password)
                if (statusMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = statusMsg!!.second,
                        color = if (statusMsg!!.first) SuccessGreen else AlertRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        when {
                            oldPass.isBlank() -> statusMsg = false to "বর্তমান পাসওয়ার্ড লিখুন।"
                            newPass.length < 6 -> statusMsg = false to "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                            newPass != confirmPass -> statusMsg = false to "নতুন পাসওয়ার্ড দুটি মেলেনি।"
                            else -> onChangePassword(oldPass, newPass) { ok, msg ->
                                statusMsg = ok to msg
                                if (ok) {
                                    oldPass = ""
                                    newPass = ""
                                    confirmPass = ""
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("পাসওয়ার্ড আপডেট করুন") }
            }
            FooterBranding()
        }
    }
}

/** Interactive Offline Training EB Map Viewer & Downloader (Manual p.39-47, p.159). */
@Composable
fun DownloadEbMapScreen(
    eb: EnumerationBlockEntity?,
    households: List<HouseholdEntity>,
    onBack: () -> Unit,
    onDownloadMap: (EnumerationBlockEntity) -> Unit
) {
    BackHandler { onBack() }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 3.5f)
        offset = if (scale > 1f) offset + panChange else Offset.Zero
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("গণনা ব্লকের (EB) মানচিত্র", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            WarningCalloutBox(
                "কেবল ট্রেনিং নকশা মানচিত্র (Layout Map) দেখানো হচ্ছে। কোনো সরকারি Restricted মানচিত্র বা বাস্তব লোকেশন ব্যবহার করা হয় না।"
            )
            Spacer(Modifier.height(12.dp))
            if (eb == null) {
                SectionCard {
                    Text("প্রথমে হোম স্ক্রিন থেকে একটি ট্রেনিং গণনা ব্লক (EB) তৈরি বা নির্বাচন করুন।", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                SectionCard(title = "EB নম্বর: ${eb.ebNumber} (উপ-ব্লক: ${eb.subEbNumber})") {
                    Text("${eb.townVillageName}, ${eb.districtName}, ${eb.stateName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (eb.mapDownloaded) "অবস্থা: অফলাইনে ডাউনলোড করা আছে (${CodeDirectories.formatTimestamp(eb.mapDownloadedAt)})" else "অবস্থা: এখনো ডাউনলোড হয়নি",
                        color = if (eb.mapDownloaded) SuccessGreen else AlertRed,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onDownloadMap(eb) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (eb.mapDownloaded) "ট্রেনিং মানচিত্র পুনরায় সংরক্ষণ করুন" else "ট্রেনিং EB মানচিত্র ডাউনলোড করুন")
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (eb.mapDownloaded) {
                    SectionCard(title = "ইন্টারঅ্যাক্টিভ নকশা মানচিত্র (জুম ও প্যান করুন)") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.5.dp, CensusBluePrimary, RoundedCornerShape(8.dp))
                                .background(Color(0xFFFAFBFD))
                                .transformable(state = transformState)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offset.x,
                                        translationY = offset.y
                                    )
                            ) {
                                // EB Dashed Red Boundary (Manual p.45-47 style)
                                drawRect(
                                    color = Color(0xFFD32F2F),
                                    topLeft = Offset(24f, 24f),
                                    size = Size(size.width - 48f, size.height - 48f),
                                    style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)))
                                )
                                // Training Road
                                drawLine(
                                    color = Color(0xFF90A4AE),
                                    start = Offset(30f, size.height * 0.52f),
                                    end = Offset(size.width - 30f, size.height * 0.52f),
                                    strokeWidth = 14f
                                )
                                // North Arrow
                                val northPaint = android.graphics.Paint().apply {
                                    color = android.graphics.Color.BLACK
                                    textSize = 28f
                                    isFakeBoldText = true
                                }
                                drawContext.canvas.nativeCanvas.drawText("N ↑", size.width - 90f, 64f, northPaint)
                                drawContext.canvas.nativeCanvas.drawText("ট্রেনিং রোড →", 46f, size.height * 0.50f, northPaint.apply { textSize = 22f })

                                // Plot actual user-created buildings inside the training block
                                val uniqueBuildings = households.distinctBy { it.buildingNumber }
                                if (uniqueBuildings.isEmpty()) {
                                    drawContext.canvas.nativeCanvas.drawText(
                                        "কোনো বাড়ি যোগ করা হয়নি — বাড়ি যোগ করলে এখানে চিহ্ন দেখাবে",
                                        40f,
                                        size.height * 0.30f,
                                        northPaint.apply { textSize = 21f; color = android.graphics.Color.DKGRAY }
                                    )
                                } else {
                                    uniqueBuildings.take(16).forEachIndexed { idx, hh ->
                                        val col = idx % 4
                                        val row = idx / 4
                                        val x = 58f + col * ((size.width - 140f) / 3.5f)
                                        val y = if (row < 2) 78f + row * 72f else size.height * 0.58f + (row - 2) * 72f
                                        val isNonRes = hh.presentUse in listOf("অ-বাসগৃহ", "খালি", "ধ্বংসপ্রাপ্ত")
                                        if (hh.isNewBuilding) {
                                            val tri = Path().apply {
                                                moveTo(x + 22f, y)
                                                lineTo(x + 44f, y + 36f)
                                                lineTo(x, y + 36f)
                                                close()
                                            }
                                            drawPath(tri, color = if (isNonRes) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                                            drawPath(tri, color = Color(0xFF1565C0), style = Stroke(3f))
                                        } else {
                                            drawRect(
                                                color = if (isNonRes) Color(0xFFE0E0E0) else Color(0xFFE3F2FD),
                                                topLeft = Offset(x, y),
                                                size = Size(44f, 36f)
                                            )
                                            drawRect(
                                                color = Color(0xFF1565C0),
                                                topLeft = Offset(x, y),
                                                size = Size(44f, 36f),
                                                style = Stroke(3f)
                                            )
                                        }
                                        drawContext.canvas.nativeCanvas.drawText(
                                            hh.buildingNumber,
                                            x + 4f,
                                            y + 24f,
                                            northPaint.apply {
                                                textSize = 19f
                                                color = android.graphics.Color.rgb(21, 101, 192)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("□ পাকা বাসগৃহ  △ নতুন/কাঁচা বাড়ি  - - EB সীমানা", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            TextButton(onClick = { scale = 1f; offset = Offset.Zero }) { Text("রিসেট জুম") }
                        }
                    }
                }
            }
            FooterBranding()
        }
    }
}

/** Real Android Device Check against Manual p.16 & p.159 specs (Android 13+, 4GB RAM, 4GB Storage). */
@Composable
fun DeviceCheckScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val deviceInfo = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val stat = StatFs(Environment.getDataDirectory().path)
        val freeStorageGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        Triple(Build.VERSION.SDK_INT, totalRamGb, freeStorageGb)
    }
    val (sdkInt, ramGb, freeGb) = deviceInfo
    val osOk = sdkInt >= Build.VERSION_CODES.TIRAMISU // Android 13 (API 33)
    val ramOk = ramGb >= 3.5
    val storageOk = freeGb >= 4.0

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("ডিভাইস পরীক্ষা করুন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "ম্যানুয়াল অনুযায়ী ন্যূনতম প্রয়োজনীয়তা (পৃ. ১৬ ও ১৫৯)") {
                DeviceCheckRow(
                    title = "Android সংস্করণ (প্রয়োজন: ১৩.০+)",
                    value = "Android ${Build.VERSION.RELEASE} (API $sdkInt)",
                    passed = osOk
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DeviceCheckRow(
                    title = "র‍্যাম / RAM (প্রয়োজন: ৪ GB+)",
                    value = "%.1f GB".format(ramGb),
                    passed = ramOk
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DeviceCheckRow(
                    title = "ফাঁকা স্টোরেজ (প্রয়োজন: ৪ GB+)",
                    value = "%.1f GB ফাঁকা".format(freeGb),
                    passed = storageOk
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DeviceCheckRow(
                    title = "ডিভাইস মডেল",
                    value = "${Build.MANUFACTURER} ${Build.MODEL}",
                    passed = true
                )
            }
            Spacer(Modifier.height(12.dp))
            WarningCalloutBox("এটি আপনার ফোনের প্রকৃত হার্ডওয়্যার ও Android সংস্করণ থেকে সরাসরি যাচাই করা হয়েছে।")
            FooterBranding()
        }
    }
}

@Composable
private fun DeviceCheckRow(title: String, value: String, passed: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (passed) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (passed) SuccessGreen else AlertRed
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        }
        Text(
            text = if (passed) "উপযুক্ত" else "সতর্কতা",
            style = MaterialTheme.typography.labelSmall,
            color = if (passed) SuccessGreen else AlertRed
        )
    }
}

/** Help Screen with Do's & Don'ts + Ready Reckoner 1 & 2 interactive age/year converters (Manual p.8-9, 171-172). */
@Composable
fun HelpScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    var ageInput by remember { mutableStateOf("") }
    var localYearInput by remember { mutableStateOf("") }
    var selectedCal by remember { mutableStateOf("বাংলা") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("হেল্প ও নির্দেশিকা", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "রেডি রেকনার ১ ও ২ (জন্মসাল ক্যালকুলেটর — পৃ. ১৭১–১৭২)") {
                ManualOutlinedField(
                    label = "বয়স থেকে আনুমানিক ইংরেজি জন্মসাল (রেডি রেকনার ২)",
                    value = ageInput,
                    onValueChange = { ageInput = it },
                    keyboardType = KeyboardType.Number,
                    placeholder = "যেমন: ৩৫"
                )
                val approxByAge = CodeDirectories.approxBirthYearFromAge(ageInput)
                if (approxByAge.isNotBlank()) {
                    Text("আনুমানিক ইংরেজি জন্মসাল: $approxByAge", color = CensusBluePrimary, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(Modifier.height(12.dp))
                ManualDropdown(
                    label = "স্থানীয় ক্যালেন্ডার নির্বাচন (রেডি রেকনার ১)",
                    selectedLabel = selectedCal,
                    options = listOf("বাংলা", "শাকা", "বিক্রম সম্বত", "ইসলামিক"),
                    onSelected = { _, v -> selectedCal = v }
                )
                Spacer(Modifier.height(8.dp))
                ManualOutlinedField(
                    label = "স্থানীয় জন্মসাল লিখুন",
                    value = localYearInput,
                    onValueChange = { localYearInput = it },
                    keyboardType = KeyboardType.Number,
                    placeholder = "যেমন: ১৪০০"
                )
                val gregYear = CodeDirectories.localCalendarToGregorianYear(selectedCal, localYearInput)
                if (gregYear != null) {
                    Text("আনুমানিক ইংরেজি জন্মসাল: $gregYear", color = CensusBluePrimary, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "করণীয় ও বর্জনীয় (পৃ. ৮–৯)") {
                Text("করণীয়:", style = MaterialTheme.typography.titleSmall, color = SuccessGreen)
                Text("• প্রতি ৫–৬টি বাড়ি/পরিবারের পর তথ্য সিঙ্ক করুন।\n• কেবল একটি রেজিস্টার্ড ডিভাইসে কাজ করুন।\n• EB সম্পূর্ণ হলে চেকবক্সে টিক দিয়ে স্বাক্ষর করে সেভ করুন।", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Text("বর্জনীয়:", style = MaterialTheme.typography.titleSmall, color = AlertRed)
                Text("• ক্লোনিং/ডুয়াল অ্যাপ ব্যবহার করবেন না।\n• পাসওয়ার্ড বা পিন কারো সাথে শেয়ার করবেন না।\n• অননুমোদিত ব্যক্তি বা শিশুদের ডিভাইস দেবেন না।", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(12.dp))
            SectionCard(title = "গুরুত্বপূর্ণ প্রশ্নাবলী টিপস") {
                Text("• বয়স গণনার রেফারেন্স তারিখ: ০১ মার্চ ২০২৭।\n• Q33 শেষ ১ বছর: ০১ মার্চ ২০২৬ – ২৮ ফেব্রুয়ারি ২০২৭।\n• Q10(a) SC কেবল হিন্দু, শিখ ও বৌদ্ধ ধর্মের জন্য।\n• Q13(b) প্রতিবন্ধকতা সর্বোচ্চ ৩টি।\n• SE ID: 'P' দিয়ে শুরু ১১ অক্ষর।", style = MaterialTheme.typography.bodySmall)
            }
            FooterBranding()
        }
    }
}

/** Keyboard Language Guide (Manual p.159 drawer item). */
@Composable
fun KeyboardLanguageScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CensusTopBar("কী-বোর্ডের ভাষা কীভাবে পরিবর্তন করবেন", showBack = true, onBack = onBack, includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "বাংলা টাইপিং চালু করার ধাপসমূহ") {
                Text("১. নিচের বোতামে চাপ দিয়ে ফোনের Language & Input Settings খুলুন।", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text("২. On-screen keyboard → Gboard নির্বাচন করুন।", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text("৩. Languages → Add Keyboard → বাংলা (ভারত) যুক্ত করুন।", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text("৪. টাইপ করার সময় স্পেসবারের পাশে থাকা গ্লোব (Globe) আইকনে ট্যাপ করে বাংলা কী-বোর্ডে পরিবর্তন করুন।", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            // Ignore on emulators without dedicated IME screen
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Keyboard, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("কী-বোর্ড সেটিংস খুলুন")
                }
            }
            FooterBranding()
        }
    }
}
