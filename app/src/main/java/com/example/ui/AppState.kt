package com.example.ui

sealed class AppRoute {
    // Auth & Setup (starting from Login/Registration per user instruction — no Splash Screen)
    data object LoginRegister : AppRoute()
    data object OtpVerification : AppRoute()
    data object LanguageSelection : AppRoute()
    data object PasswordVerify : AppRoute()
    data object SetPin : AppRoute()
    data object PinLogin : AppRoute()
    data object ImportantNotice : AppRoute()

    // Home & EB Dashboard
    data object EbLocationHome : AppRoute()
    data object EbDashboard : AppRoute()
    data object HouseholdListUpdate : AppRoute()
    data object EbSummary : AppRoute()
    data object RemainingWorkSummary : AppRoute()
    data object SyncScreen : AppRoute()
    data object MarkComplete : AppRoute()

    // Enumeration Workflow
    data object CensusHouseEntry : AppRoute()
    data object SelfEnumeration : AppRoute()
    data class MemberList(val householdId: String) : AppRoute()
    data class MemberBasicQ1To6(
        val householdId: String,
        val memberId: String?,
        val initialSerial: Int? = null
    ) : AppRoute()
    data class MemberQuestionsQ7To40(
        val householdId: String,
        val memberId: String,
        val initialStep: Int = 0
    ) : AppRoute()
    data class MemberSummary(val householdId: String, val memberId: String) : AppRoute()
    data class RespondentSignature(val householdId: String) : AppRoute()
    data class EnumeratorSignature(val householdId: String) : AppRoute()

    // Special Modules
    data object Houseless : AppRoute()
    data object RevisionalRound : AppRoute()
    data object SupervisorModule : AppRoute()

    // All Navigation Drawer Destinations (Manual p.159)
    data object Profile : AppRoute()
    data object About : AppRoute()
    data object ChangePassword : AppRoute()
    data object DownloadEbMap : AppRoute()
    data object DeviceCheck : AppRoute()
    data object Help : AppRoute()
    data object KeyboardLanguageGuide : AppRoute()
}

data class PendingAuthState(
    val username: String = "",
    val fullName: String = "",
    val mobile: String = "",
    val passwordDraft: String = "",
    val role: String = "ENUMERATOR",
    val bgTheme: String = "DEFAULT",
    val isNewAccount: Boolean = true,
    val otpVerified: Boolean = false
)

data class HouseholdDraft(
    val existingHouseholdId: String? = null,
    val buildingNumber: String = "",
    val localAuthorityBuildingNo: String = "",
    val censusHouseNumber: String = "",
    val lineNumber: String = "",
    val householdNumber: String = "",
    val isNewBuilding: Boolean = false,
    val isNewCensusHouse: Boolean = false,
    val isNewHousehold: Boolean = false,
    val hloActualUse: String = "",
    val hloMemberCount: Int = 0,
    val hloHeadName: String = "",
    val presentUse: String = "বাসগৃহ",
    val institutionalDetails: String = "",
    val currentMemberCount: Int = 1,
    val hamletLocality: String = "",
    val hasSelfEnumerated: Boolean = false,
    val seId: String = ""
)
