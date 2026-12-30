package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Census PE Training palette matched to Manual screenshots (pages 56, 61, 64, 159-161)
val CensusBluePrimary = Color(0xFF1565C0)
val CensusBlueHeader = Color(0xFF1976D2)
val CensusBlueLight = Color(0xFFE8F1FB)
val CensusBlueBorder = Color(0xFFBBDEFB)

val SurfaceWhite = Color(0xFFFFFFFF)
val BgDefault = Color(0xFFF5F7FB)
val BgSoftGreen = Color(0xFFF1F8F2)
val BgSoftYellow = Color(0xFFFFFBF0)
val BgSoftGrey = Color(0xFFF2F3F5)

val BorderNeutral = Color(0xFFD0D7E2)
val TextPrimary = Color(0xFF1C2430)
val TextSecondary = Color(0xFF526071)

val WarningBg = Color(0xFFFFF8E1)
val WarningBorder = Color(0xFFF5A623)
val WarningText = Color(0xFF6D4C00)

val AlertRed = Color(0xFFC62828)
val AlertRedBg = Color(0xFFFFEBEE)
val SuccessGreen = Color(0xFF2E7D32)
val SuccessGreenBg = Color(0xFFE8F5E9)

val TrainingBannerBg = Color(0xFF0D47A1)
val TrainingAccentAmber = Color(0xFFF59E0B)

enum class AppBackgroundChoice(val labelBn: String, val color: Color) {
    DEFAULT("ডিফল্ট (সাদা/হালকা নীল)", BgDefault),
    SOFT_GREEN("হালকা সবুজ", BgSoftGreen),
    SOFT_YELLOW("হালকা হলুদ", BgSoftYellow),
    SOFT_GREY("হালকা ধূসর", BgSoftGrey);

    companion object {
        fun fromName(name: String?): AppBackgroundChoice =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
