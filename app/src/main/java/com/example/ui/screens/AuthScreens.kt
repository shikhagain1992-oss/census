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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TrainingAccountEntity
import com.example.data.reference.CodeDirectories
import com.example.data.security.AuthCrypto
import com.example.ui.components.CaptchaBox
import com.example.ui.components.CensusTopBar
import com.example.ui.components.FooterBranding
import com.example.ui.components.ManualDropdown
import com.example.ui.components.ManualOutlinedField
import com.example.ui.components.ManualRadioRow
import com.example.ui.components.SectionCard
import com.example.ui.components.TrainingBadgeRow
import com.example.ui.components.WarningCalloutBox
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AppBackgroundChoice
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/** Registration / Login screen matched closely to Manual p.160 screenshot (NO Google Login!). */
@Composable
fun LoginRegisterScreen(
    currentBgChoice: AppBackgroundChoice,
    onBgChoiceChanged: (AppBackgroundChoice) -> Unit,
    onSubmit: (
        username: String,
        fullName: String,
        mobile: String,
        password: String,
        role: String,
        bgTheme: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isNewUserExpanded by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(TrainingAccountEntity.ROLE_ENUMERATOR) }
    var captchaCode by remember { mutableStateOf(AuthCrypto.generateCaptcha(6)) }
    var captchaInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TrainingBadgeRow(subtitle = "জনসংখ্যা গণনা (Training Login)")
            Spacer(Modifier.height(6.dp))
            WarningCalloutBox(
                text = "এটি একটি স্বাধীন Training Simulator। কোনো সরকারি সার্ভার বা Google Login ব্যবহার করা হয় না। আপনার নিজস্ব ট্রেনিং ইউজার আইডি ও পাসওয়ার্ড তৈরি বা লগইন করুন।"
            )
            Spacer(Modifier.height(14.dp))

            SectionCard {
                ManualOutlinedField(
                    label = "ইউজার আইডি (Username)",
                    value = username,
                    onValueChange = {
                        username = it
                        errorMsg = null
                    },
                    placeholder = "উদাহরণ: tr_enum_01",
                    testTag = "username_input"
                )
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "ক্যাপচা কোড",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                CaptchaBox(
                    code = captchaCode,
                    onRefresh = {
                        captchaCode = AuthCrypto.generateCaptcha(6)
                        captchaInput = ""
                        errorMsg = null
                    }
                )
                Spacer(Modifier.height(8.dp))
                ManualOutlinedField(
                    label = "ক্যাপচা লিখুন",
                    value = captchaInput,
                    onValueChange = {
                        captchaInput = it
                        errorMsg = null
                    },
                    placeholder = "উপরের কোডটি লিখুন",
                    testTag = "captcha_input"
                )
                Spacer(Modifier.height(12.dp))

                ManualDropdown(
                    label = "ব্যাকগ্রাউন্ডের রঙ সেট করুন",
                    selectedLabel = currentBgChoice.labelBn,
                    options = AppBackgroundChoice.entries.map { it.labelBn },
                    onSelected = { idx, _ -> onBgChoiceChanged(AppBackgroundChoice.entries[idx]) }
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { isNewUserExpanded = !isNewUserExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isNewUserExpanded) "নতুন ট্রেনিং অ্যাকাউন্ট তথ্য (লুকান)" else "নতুন ট্রেনিং অ্যাকাউন্ট সেটআপ করবেন?",
                        style = MaterialTheme.typography.labelLarge,
                        color = CensusBluePrimary
                    )
                    Text(
                        text = if (isNewUserExpanded) "−" else "+",
                        style = MaterialTheme.typography.titleMedium,
                        color = CensusBluePrimary
                    )
                }

                if (isNewUserExpanded) {
                    Spacer(Modifier.height(6.dp))
                    ManualOutlinedField(
                        label = "প্রশিক্ষণার্থীর পূর্ণ নাম",
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = "আপনার নাম লিখুন"
                    )
                    Spacer(Modifier.height(8.dp))
                    ManualOutlinedField(
                        label = "মোবাইল নম্বর (ঐচ্ছিক)",
                        value = mobile,
                        onValueChange = { mobile = it },
                        keyboardType = KeyboardType.Phone,
                        maxLength = 10,
                        placeholder = "১০ সংখ্যার নম্বর"
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "প্রশিক্ষণ ভূমিকা",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    ManualRadioRow(
                        label = "গণনাকারী (Enumerator)",
                        selected = role == TrainingAccountEntity.ROLE_ENUMERATOR,
                        onClick = { role = TrainingAccountEntity.ROLE_ENUMERATOR }
                    )
                    ManualRadioRow(
                        label = "তত্ত্বাবধায়ক (Supervisor)",
                        selected = role == TrainingAccountEntity.ROLE_SUPERVISOR,
                        onClick = { role = TrainingAccountEntity.ROLE_SUPERVISOR }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "নতুন পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMsg = null
                        },
                        placeholder = { Text("নতুন পাসওয়ার্ড সেট করুন") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "পাসওয়ার্ড দেখান বা লুকান"
                                )
                            }
                        },
                        shape = RoundedCornerShape(6.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CensusBluePrimary,
                            unfocusedBorderColor = BorderNeutral
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("register_password_input")
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMsg!!,
                        color = AlertRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        when {
                            username.trim().length < 4 ->
                                errorMsg = "অনুগ্রহ করে কমপক্ষে ৪ অক্ষরের ইউজার আইডি লিখুন।"
                            !captchaInput.trim().equals(captchaCode, ignoreCase = false) -> {
                                errorMsg = "ক্যাপচা কোড সঠিক নয়! অনুগ্রহ করে আবার লিখুন।"
                                captchaCode = AuthCrypto.generateCaptcha(6)
                                captchaInput = ""
                            }
                            else -> onSubmit(
                                username,
                                fullName,
                                mobile,
                                password,
                                role,
                                currentBgChoice.name
                            ) { err ->
                                errorMsg = err
                                if (err.contains("পাসওয়ার্ড")) isNewUserExpanded = true
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("register_login_button")
                ) {
                    Text("রেজিস্টার / লগইন", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
            Spacer(Modifier.height(16.dp))
            FooterBranding()
        }
    }
}

/** OTP Verification screen matched to Manual p.160 screenshot (accepts ANY valid 6-digit Training OTP). */
@Composable
fun OtpVerificationScreen(
    username: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    BackHandler { onBack() }
    var otpValue by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember { mutableIntStateOf(59) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            showBack = true,
            onBack = onBack,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TrainingBadgeRow()
            Spacer(Modifier.height(12.dp))
            Text("ওটিপি লিখুন", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "ইউজার আইডি: $username",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            WarningCalloutBox(
                text = "ট্রেনিং OTP নিয়ম: এটি সম্পূর্ণ লোকাল যাচাইকরণ। কোনো আসল SMS পাঠানো হয় না। সঠিক ফরম্যাটের যেকোনো ৬ সংখ্যার OTP গ্রহণযোগ্য।"
            )
            Spacer(Modifier.height(20.dp))

            // 6 visual digit boxes overlapping one accessible numeric text field
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(6) { idx ->
                        val ch = otpValue.getOrNull(idx)?.toString().orEmpty()
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                width = if (otpValue.length == idx) 2.dp else 1.dp,
                                color = if (otpValue.length == idx) CensusBluePrimary else BorderNeutral
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = otpValue,
                    onValueChange = { raw ->
                        val cleaned = AuthCrypto.normalizeDigits(raw).filter { it.isDigit() }.take(6)
                        otpValue = cleaned
                        errorMsg = null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedTextColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedTextColor = androidx.compose.ui.graphics.Color.Transparent,
                        cursorColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("otp_input")
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (AuthCrypto.isValidTrainingOtp(otpValue)) {
                        onVerified()
                    } else {
                        errorMsg = "অনুগ্রহ করে সঠিক ৬ সংখ্যার ট্রেনিং OTP লিখুন।"
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("verify_otp_button")
            ) {
                Text("ওটিপি যাচাই করুন", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(12.dp))
            if (secondsLeft > 0) {
                val formatted = "০:%02d".format(secondsLeft).let { AuthCrypto.toBengaliDigits(it) }
                Text(
                    text = "$formatted-এর মধ্যে আবার ওটিপি পাঠানো যাবে",
                    style = MaterialTheme.typography.bodySmall,
                    color = CensusBluePrimary
                )
            } else {
                TextButton(onClick = { secondsLeft = 59 }) {
                    Text("পুনরায় ট্রেনিং OTP টাইমার চালু করুন", color = CensusBluePrimary)
                }
            }
        }
        FooterBranding()
    }
}

/** Language Selection screen with Manual p.160 warning notice & live preview. */
@Composable
fun LanguageSelectionScreen(
    onBack: () -> Unit,
    onConfirmLanguage: (String) -> Unit
) {
    BackHandler { onBack() }
    var selected by remember { mutableStateOf("বাংলা") }
    val previewLang = remember(selected) { com.example.ui.i18n.AppLang.fromLabel(selected) }
    androidx.compose.runtime.CompositionLocalProvider(com.example.ui.i18n.LocalAppLanguage provides previewLang) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CensusTopBar(
                title = com.example.ui.i18n.tr("ভাষা নির্বাচন করুন", "Select Language", "भाषा चुनें"),
                showBack = true,
                onBack = onBack,
                includeStatusBarInset = true
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
                    .widthIn(max = 480.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                TrainingBadgeRow()
                Spacer(Modifier.height(10.dp))
                WarningCalloutBox(
                    com.example.ui.i18n.tr(
                        "সতর্কবার্তা (ম্যানুয়াল পৃ. ১৬০): একবার ভাষা নির্বাচন করলে তা আর পরিবর্তন করা যাবে না। সাবধানে নির্বাচন করুন।",
                        "Warning (Manual p.160): Once selected, the app language cannot be changed. Please choose carefully.",
                        "चेतावनी (मैनुअल पृ. 160): एक बार भाषा चुनने के बाद उसे बदला नहीं जा सकता। कृपया ध्यान से चुनें।"
                    )
                )
                Spacer(Modifier.height(16.dp))
                SectionCard(
                    title = com.example.ui.i18n.tr("অ্যাপের ভাষা বেছে নিন", "Choose App Language", "ऐप की भाषा चुनें")
                ) {
                    CodeDirectories.appLanguages.forEach { lang ->
                        ManualRadioRow(
                            label = lang,
                            selected = selected == lang,
                            onClick = { selected = lang }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { onConfirmLanguage(selected) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("confirm_language_button")
                ) {
                    Text(
                        com.example.ui.i18n.tr("নিশ্চিত করুন ও এগিয়ে যান", "Confirm & Continue", "पुष्टि करें और आगे बढ़ें"),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            FooterBranding()
        }
    }
}

/** Password Verification screen matched to Manual p.161 top screenshot. */
@Composable
fun PasswordVerifyScreen(
    languageBadge: String,
    onCancel: () -> Unit,
    onVerify: (password: String, onError: (String) -> Unit) -> Unit
) {
    BackHandler { onCancel() }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            showBack = true,
            onBack = onCancel,
            languageBadge = languageBadge,
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TrainingBadgeRow()
            Spacer(Modifier.height(16.dp))
            Text("পাসওয়ার্ড যাচাইকরণ", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMsg = null
                },
                label = { Text("পাসওয়ার্ড") },
                singleLine = true,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "পাসওয়ার্ড দেখান বা লুকান"
                        )
                    }
                },
                shape = RoundedCornerShape(6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CensusBluePrimary,
                    unfocusedBorderColor = BorderNeutral,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier.fillMaxWidth().testTag("verify_password_input")
            )
            if (!errorMsg.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("বাতিল করুন")
                }
                Button(
                    onClick = {
                        if (password.isBlank()) {
                            errorMsg = "পাসওয়ার্ড লিখুন।"
                        } else {
                            onVerify(password) { errorMsg = it }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("submit_password_button")
                ) {
                    Text("সাবমিট করুন")
                }
            }
        }
        FooterBranding()
    }
}

/** Set Phone PIN screen matched to Manual p.161 bottom screenshot. */
@Composable
fun SetPinScreen(
    onCancel: () -> Unit,
    onSavePin: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TrainingBadgeRow()
            Spacer(Modifier.height(14.dp))
            Text("পিন সেট করুন", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(14.dp))
            ManualOutlinedField(
                label = "পিন সেট করুন (৪ সংখ্যা)",
                value = pin,
                onValueChange = {
                    pin = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(4)
                    errorMsg = null
                },
                keyboardType = KeyboardType.NumberPassword,
                placeholder = "••••",
                testTag = "set_pin_input"
            )
            Spacer(Modifier.height(12.dp))
            ManualOutlinedField(
                label = "পিন নিশ্চিত করুন",
                value = confirmPin,
                onValueChange = {
                    confirmPin = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(4)
                    errorMsg = null
                },
                keyboardType = KeyboardType.NumberPassword,
                placeholder = "••••",
                testTag = "confirm_pin_input"
            )
            Spacer(Modifier.height(14.dp))
            WarningCalloutBox(
                text = "অনুগ্রহ করে আপনার পছন্দসই ৪ সংখ্যার পিন সেট করুন। এটি পরবর্তী লগইনের জন্য ব্যবহৃত হবে। তথ্য নিরাপদ রাখতে আপনার পিন কাউকে দেবেন না।"
            )
            if (!errorMsg.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("বাতিল করুন")
                }
                Button(
                    onClick = {
                        when {
                            !AuthCrypto.isValidPin(pin) -> errorMsg = "৪ সংখ্যার সঠিক পিন লিখুন।"
                            pin != confirmPin -> errorMsg = "উভয় পিন মেলেনি।"
                            else -> onSavePin(pin)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_pin_button")
                ) {
                    Text("সাবমিট করুন")
                }
            }
        }
        FooterBranding()
    }
}

/** Returning user PIN unlock screen (Manual p.161 flow). */
@Composable
fun PinLoginScreen(
    username: String,
    onUnlock: (pin: String, onError: (String) -> Unit) -> Unit,
    onSwitchAccount: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(
            title = "জনসংখ্যা গণনা প্রশিক্ষণ - ২০২৭",
            includeStatusBarInset = true
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TrainingBadgeRow()
            Spacer(Modifier.height(16.dp))
            Text("ফোনের পিন দিয়ে আনলক করুন", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text("ইউজার আইডি: $username", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(18.dp))
            ManualOutlinedField(
                label = "৪ সংখ্যার পিন লিখুন",
                value = pin,
                onValueChange = {
                    pin = AuthCrypto.normalizeDigits(it).filter { c -> c.isDigit() }.take(4)
                    errorMsg = null
                },
                keyboardType = KeyboardType.NumberPassword,
                placeholder = "••••",
                testTag = "pin_login_input"
            )
            if (!errorMsg.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg!!, color = AlertRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    if (!AuthCrypto.isValidPin(pin)) errorMsg = "৪ সংখ্যার সঠিক পিন লিখুন।"
                    else onUnlock(pin) { errorMsg = it }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pin_unlock_button")
            ) {
                Text("প্রবেশ করুন", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onSwitchAccount) {
                Text("অন্য অ্যাকাউন্ট দিয়ে লগইন করুন", color = CensusBluePrimary)
            }
        }
        FooterBranding()
    }
}

/** First-time 9-point Important Notice screen matched to Manual p.55. */
@Composable
fun ImportantNoticeScreen(onAccepted: () -> Unit) {
    var checked by remember { mutableStateOf(false) }
    val points = listOf(
        "১. একজন গণনাকারী হিসেবে আপনি একটি অত্যন্ত গুরুত্বপূর্ণ প্রশিক্ষণ অনুশীলন সম্পন্ন করছেন।",
        "২. জনগণনার জন্য সঠিক তথ্য পাওয়া অত্যন্ত জরুরি।",
        "৩. উত্তরদাতারা যে উত্তর দেবেন, তা সততা ও নিষ্ঠার সাথে হুবহু নথিভুক্ত করুন।",
        "৪. উত্তরদাতার সাথে কোনোভাবেই তর্কে জড়াবেন না এবং তাদের যথাযথ সম্মান দিন।",
        "৫. মানুষের দেওয়া উত্তর সঠিকভাবে নথিভুক্ত করার নিয়ম অনুশীলন করুন।",
        "৬. প্রতিটি পরিবারকে জিজ্ঞেস করুন যে তারা অনলাইনে স্ব-গণনা (SE) করেছেন কি না।",
        "৭. বাস্তব জনগণনার কোনো তথ্য অন্য কারোর কাছে প্রকাশ করা যাবে না।",
        "৮. উত্তরদাতাকে আশ্বস্ত করুন যে Census Act 1948 অনুযায়ী তথ্য সম্পূর্ণ গোপন রাখা হয়।",
        "৯. এই অ্যাপটি কেবল স্বাধীন Training Simulator; কোনো সরকারি সার্ভারের সাথে সংযুক্ত নয়।"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CensusTopBar(title = "গুরুত্বপূর্ণ নোটিশ", includeStatusBarInset = true)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            SectionCard(title = "গুরুত্বপূর্ণ নির্দেশনা (ম্যানুয়াল পৃ. ৫৫)") {
                points.forEach { p ->
                    Text(
                        text = p,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .border(1.dp, CensusBluePrimary, RoundedCornerShape(6.dp))
                        .clickable { checked = !checked }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        colors = CheckboxDefaults.colors(checkedColor = CensusBluePrimary),
                        modifier = Modifier.testTag("notice_accept_checkbox")
                    )
                    Text(
                        text = "আমি পড়েছি এবং বুঝেছি",
                        style = MaterialTheme.typography.titleSmall,
                        color = CensusBluePrimary
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAccepted,
                enabled = checked,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("notice_continue_button")
            ) {
                Text("এগিয়ে যান", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(12.dp))
            FooterBranding()
        }
    }
}
