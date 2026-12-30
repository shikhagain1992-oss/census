package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.reference.CodeOption
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderNeutral
import com.example.ui.theme.CensusBlueLight
import com.example.ui.theme.CensusBluePrimary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrainingBannerBg
import com.example.ui.theme.WarningBg
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningText
import kotlin.random.Random

/** Thin independent simulator banner always visible to avoid any government impersonation. */
@Composable
fun TrainingSimulatorBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TrainingBannerBg
    ) {
        Text(
            text = stringResource(R.string.training_simulator_banner),
            color = SurfaceWhite,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 1.dp)
        )
    }
}

/** Blue app bar matched to Manual screenshots (p.56, 61, 64, 73, 159-161). */
@Composable
fun CensusTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    showMenu: Boolean = false,
    onMenu: (() -> Unit)? = null,
    showHome: Boolean = false,
    onHome: (() -> Unit)? = null,
    showRefresh: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    languageBadge: String? = null,
    includeStatusBarInset: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (includeStatusBarInset) {
            TrainingSimulatorBanner()
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showMenu && onMenu != null) {
                    IconButton(onClick = onMenu, modifier = Modifier.testTag("top_menu_button")) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = SurfaceWhite
                        )
                    }
                } else if (showBack && onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("top_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = SurfaceWhite
                        )
                    }
                } else {
                    Spacer(Modifier.width(12.dp))
                }

                Text(
                    text = title,
                    color = SurfaceWhite,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (!languageBadge.isNullOrBlank()) {
                    Surface(
                        color = SurfaceWhite.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = languageBadge,
                            color = SurfaceWhite,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (showRefresh && onRefresh != null) {
                    IconButton(onClick = onRefresh, modifier = Modifier.testTag("top_refresh_button")) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh),
                            tint = SurfaceWhite
                        )
                    }
                }

                if (showHome && onHome != null) {
                    IconButton(onClick = onHome, modifier = Modifier.testTag("top_home_button")) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = stringResource(R.string.cd_home),
                            tint = SurfaceWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingBadgeRow(subtitle: String = stringResource(R.string.header_subtitle)) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_training_badge),
            contentDescription = stringResource(R.string.cd_training_badge),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(1.dp, CensusBluePrimary, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleMedium,
                color = CensusBluePrimary
            )
            Text(
                text = "প্রশিক্ষণ ও অনুশীলনের জন্য স্বাধীন অ্যাপ",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderNeutral)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CensusBluePrimary
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = BorderNeutral.copy(alpha = 0.7f)
                )
            }
            content()
        }
    }
}

@Composable
fun WarningCalloutBox(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = WarningBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, WarningBorder)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = WarningBorder,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = WarningText
            )
        }
    }
}

@Composable
fun ConfidentialBadge() {
    Text(
        text = "পূরণ করার পর গোপনীয় (ট্রেনিং রেকর্ড)",
        color = AlertRed,
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
fun MemberHeaderStrip(censusHouseNo: String, serialNo: Int, name: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CensusBlueLight,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("সেন্সাস গৃহ নম্বর", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(censusHouseNo.ifBlank { "—" }, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("সদস্য", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    "$serialNo - ${name.ifBlank { "নাম নেই" }}",
                    style = MaterialTheme.typography.titleSmall,
                    color = CensusBluePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ManualOutlinedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLength: Int? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    testTag: String = ""
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) TextPrimary else TextSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = { incoming ->
                if (maxLength == null || incoming.length <= maxLength) {
                    onValueChange(incoming)
                }
            },
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = TextSecondary.copy(alpha = 0.7f)) }
            } else null,
            enabled = enabled,
            singleLine = singleLine,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            supportingText = if (!supportingText.isNullOrBlank()) {
                { Text(supportingText, style = MaterialTheme.typography.labelSmall) }
            } else null,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CensusBluePrimary,
                unfocusedBorderColor = BorderNeutral,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                disabledContainerColor = Color(0xFFF0F2F5)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
        )
    }
}

@Composable
fun ManualDropdown(
    label: String,
    selectedLabel: String,
    options: List<String>,
    onSelected: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "বেছে নিন"
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) TextPrimary else TextSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = enabled) { expanded = true },
                color = if (enabled) SurfaceWhite else Color(0xFFF0F2F5),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (expanded) CensusBluePrimary else BorderNeutral)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedLabel.ifBlank { placeholder },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedLabel.isBlank()) TextSecondary else TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                        onClick = {
                            expanded = false
                            onSelected(index, option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ManualCodeDropdown(
    label: String,
    selectedCode: String,
    options: List<CodeOption>,
    onSelected: (CodeOption) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    searchable: Boolean = false
) {
    val selectedOption = options.firstOrNull { it.code == selectedCode }
    if (!searchable) {
        ManualDropdown(
            label = label,
            selectedLabel = selectedOption?.display.orEmpty(),
            options = options.map { it.display },
            onSelected = { idx, _ -> onSelected(options[idx]) },
            modifier = modifier,
            enabled = enabled
        )
    } else {
        var openDialog by remember { mutableStateOf(false) }
        Column(modifier = modifier.fillMaxWidth()) {
            if (label.isNotBlank()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (enabled) TextPrimary else TextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = enabled) { openDialog = true },
                color = if (enabled) SurfaceWhite else Color(0xFFF0F2F5),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderNeutral)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedOption?.display ?: "বেছে নিন (খুঁজুন)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedOption == null) TextSecondary else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cd_search), tint = TextSecondary)
                }
            }
        }
        if (openDialog) {
            var query by remember { mutableStateOf("") }
            val filtered = remember(query, options) {
                if (query.isBlank()) options
                else options.filter { it.label.contains(query, ignoreCase = true) || it.code.contains(query, ignoreCase = true) }
            }
            AlertDialog(
                onDismissRequest = { openDialog = false },
                title = { Text(label.ifBlank { "তালিকা থেকে নির্বাচন করুন" }, style = MaterialTheme.typography.titleMedium) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("খুঁজুন...") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                            items(filtered) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            onSelected(item)
                                            openDialog = false
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.display, style = MaterialTheme.typography.bodyMedium)
                                }
                                HorizontalDivider(color = BorderNeutral.copy(alpha = 0.5f))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { openDialog = false }) { Text("বন্ধ করুন") }
                }
            )
        }
    }
}

/** Predictive-text picker that also accepts custom free-text entry (for Q9 Other, Q14, Q20, Q21). */
@Composable
fun PredictiveTextField(
    label: String,
    value: String,
    suggestions: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "টাইপ করুন বা তালিকা থেকে বাছুন"
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CensusBluePrimary,
                    unfocusedBorderColor = BorderNeutral,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { showPicker = true },
                modifier = Modifier
                    .border(1.dp, BorderNeutral, RoundedCornerShape(10.dp))
                    .background(SurfaceWhite, RoundedCornerShape(10.dp))
            ) {
                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cd_search), tint = CensusBluePrimary)
            }
        }
        val inlineMatches = remember(value, suggestions) {
            if (value.isBlank()) emptyList()
            else suggestions.filter { it.contains(value, ignoreCase = true) && it != value }.take(4)
        }
        if (inlineMatches.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderNeutral),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column {
                    inlineMatches.forEach { match ->
                        Text(
                            text = match,
                            style = MaterialTheme.typography.bodySmall,
                            color = CensusBluePrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onValueChange(match) }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                        HorizontalDivider(color = BorderNeutral.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
    if (showPicker) {
        var search by remember { mutableStateOf(value) }
        val filtered = remember(search, suggestions) {
            if (search.isBlank()) suggestions else suggestions.filter { it.contains(search, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("প্রস্তাবিত তালিকা", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("খুঁজুন...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(filtered) { item ->
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        onValueChange(item)
                                        showPicker = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp)
                            )
                            HorizontalDivider(color = BorderNeutral.copy(alpha = 0.5f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
fun ManualRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(selectedColor = CensusBluePrimary)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) TextPrimary else TextSecondary
        )
    }
}

@Composable
fun ManualCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = CheckboxDefaults.colors(checkedColor = CensusBluePrimary)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) TextPrimary else TextSecondary
        )
    }
}

/** Exact 3-button bottom bar shown on PE Question screens (Manual p.57, 73, 76, 80, 92, 106, 143). */
@Composable
fun BottomThreeButtonBar(
    onPrevious: () -> Unit,
    onDirectJump: () -> Unit,
    onNext: () -> Unit,
    nextLabel: String = "এগিয়ে যান",
    previousEnabled: Boolean = true
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPrevious,
                enabled = previousEnabled,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_previous_button")
            ) {
                Text("পিছিয়ে যান", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Button(
                onClick = onDirectJump,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_direct_jump_button")
            ) {
                Text("সরাসরি যান", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CensusBluePrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("nav_next_button")
            ) {
                Text(nextLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
}

/** Visual CAPTCHA Canvas matched to Registration screen (Manual p.160). */
@Composable
fun CaptchaBox(code: String, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    val lines = remember(code) {
        val rng = Random(code.hashCode())
        List(5) {
            Pair(
                Offset(rng.nextFloat(), rng.nextFloat()),
                Offset(rng.nextFloat(), rng.nextFloat())
            )
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, BorderNeutral, RoundedCornerShape(6.dp))
                .background(Color(0xFFEEF3FA))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                lines.forEach { (start, end) ->
                    drawLine(
                        color = Color(0xFF90A4AE).copy(alpha = 0.6f),
                        start = Offset(start.x * size.width, start.y * size.height),
                        end = Offset(end.x * size.width, end.y * size.height),
                        strokeWidth = 2f
                    )
                }
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    color = android.graphics.Color.rgb(21, 52, 98)
                    textSize = size.height * 0.56f
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD_ITALIC)
                    letterSpacing = 0.16f
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(
                    code,
                    size.width / 2f,
                    size.height * 0.68f,
                    paint
                )
            }
        }
        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .border(1.dp, BorderNeutral, RoundedCornerShape(6.dp))
                .background(SurfaceWhite, RoundedCornerShape(6.dp))
                .testTag("captcha_refresh_button")
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(R.string.cd_captcha_refresh),
                tint = CensusBluePrimary
            )
        }
    }
}

/** Multi-stroke finger-drawing signature pad matched to Manual p.145 & p.147. */
@Composable
fun SignaturePadCanvas(
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    clearTrigger: Int = 0,
    onSignedChange: (hasInk: Boolean, encoded: String) -> Unit
) {
    val paths = remember(clearTrigger) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(clearTrigger) { mutableStateOf<List<Offset>>(emptyList()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, BorderNeutral, RoundedCornerShape(8.dp))
            .background(SurfaceWhite)
            .pointerInput(clearTrigger) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentStroke = listOf(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentStroke = currentStroke + change.position
                    },
                    onDragEnd = {
                        if (currentStroke.size > 1) {
                            paths.add(currentStroke)
                            val encoded = paths.joinToString("|") { stroke ->
                                stroke.take(30).joinToString(";") { "${it.x.toInt()},${it.y.toInt()}" }
                            }
                            onSignedChange(true, encoded)
                        }
                        currentStroke = emptyList()
                    },
                    onDragCancel = { currentStroke = emptyList() }
                )
            }
    ) {
        if (paths.isEmpty() && currentStroke.isEmpty()) {
            Text(
                text = "এখানে আঙুল দিয়ে স্বাক্ষর করুন",
                color = TextSecondary.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Canvas(modifier = Modifier.matchParentSize()) {
            val allStrokes = if (currentStroke.isNotEmpty()) paths + listOf(currentStroke) else paths
            allStrokes.forEach { pts ->
                if (pts.size > 1) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF1A237E),
                        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

@Composable
fun FooterBranding(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = BorderNeutral.copy(alpha = 0.6f))
        Spacer(Modifier.height(6.dp))
        Text(
            text = "স্বাধীন ট্রেনিং সিমুলেটর • কোনো সরকারি সার্ভারের সাথে সংযুক্ত নয়",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "App Version: 1.0.0-training",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun DirectJumpDialog(
    currentStep: Int,
    onDismiss: () -> Unit,
    onJumpToStep: (Int) -> Unit
) {
    val sections = listOf(
        0 to "প্রশ্ন ৭–৯: স্বামী/স্ত্রী, জাতীয়তা ও ধর্ম",
        1 to "প্রশ্ন ১০: তফশীলি জাতি (SC) / উপজাতি (ST) / জাতি",
        2 to "প্রশ্ন ১১–১২: পিতা ও মাতার বিবরণ",
        3 to "প্রশ্ন ১৩–১৪: প্রতিবন্ধকতা ও ভাষা",
        4 to "প্রশ্ন ১৫–১৭: সাক্ষরতা ও শিক্ষা",
        5 to "প্রশ্ন ১৮–২২: অর্থনৈতিক কাজ, পেশা ও শিল্প",
        6 to "প্রশ্ন ২৩–২৫: অ-অর্থনৈতিক কাজ ও যাতায়াত",
        7 to "প্রশ্ন ২৬–২৯: জন্মস্থান ও স্থানান্তর",
        8 to "প্রশ্ন ৩০: স্থায়ী বাসস্থানের ঠিকানা",
        9 to "প্রশ্ন ৩১–৩৩: প্রজনন সংক্রান্ত তথ্য",
        10 to "প্রশ্ন ৩৪–৩৬: কোভিড-১৯, ব্যাঙ্ক ও মোবাইল",
        11 to "প্রশ্ন ৩৭–৪০: আধার, ভোটার, পাসপোর্ট ও লাইসেন্স"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("সরাসরি যান (প্রশ্ন বিভাগ নির্বাচন)", style = MaterialTheme.typography.titleMedium) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(sections) { (step, title) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(if (step == currentStep) CensusBlueLight else Color.Transparent)
                            .clickable {
                                onJumpToStep(step)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (step == currentStep) CensusBluePrimary else TextPrimary,
                            fontWeight = if (step == currentStep) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    HorizontalDivider(color = BorderNeutral.copy(alpha = 0.5f))
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) { Text("বন্ধ করুন") }
        }
    )
}
