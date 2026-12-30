package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "training_accounts")
data class TrainingAccountEntity(
    @PrimaryKey val userId: String = UUID.randomUUID().toString(),
    val username: String,
    val fullName: String = "",
    val mobile: String = "",
    val designation: String = "TRAINING_ENUMERATOR",
    val role: String = ROLE_ENUMERATOR, // ENUMERATOR or SUPERVISOR
    val passwordHash: String,
    val passwordSalt: String,
    val pinHash: String = "",
    val pinSalt: String = "",
    val language: String = "বাংলা",
    val languageLocked: Boolean = false,
    val bgTheme: String = "DEFAULT",
    val noticeAccepted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_ENUMERATOR = "ENUMERATOR"
        const val ROLE_SUPERVISOR = "SUPERVISOR"
    }
}

@Entity(tableName = "enumeration_blocks")
data class EnumerationBlockEntity(
    @PrimaryKey val ebId: String = UUID.randomUUID().toString(),
    val ownerUserId: String,
    val ebNumber: String,
    val subEbNumber: String = "00",
    val fullCode: String,
    val stateName: String,
    val stateCode: String,
    val districtName: String,
    val districtCode: String,
    val subDistrictName: String,
    val subDistrictCode: String,
    val townVillageName: String,
    val townVillageCode: String,
    val wardCode: String = "0000",
    val ahlPopulation: Int = 0,
    val ahlCensusHouses: Int = 0,
    val ahlHouseholds: Int = 0,
    val mapDownloaded: Boolean = false,
    val mapDownloadedAt: Long = 0L,
    val isMarkedComplete: Boolean = false,
    val enumeratorCompleteSignature: String = "",
    val completedAt: Long = 0L
)

@Entity(tableName = "self_enumerations")
data class SelfEnumerationEntity(
    @PrimaryKey val seId: String,
    val ebId: String,
    val ownerUserId: String,
    val buildingNumber: String,
    val censusHouseNumber: String,
    val headName: String,
    val memberCount: Int,
    val verified: Boolean = false,
    val editedByEnumerator: Boolean = false,
    val flaggedForSupervisor: Boolean = false,
    val remarks: String = ""
)

@Entity(tableName = "households")
data class HouseholdEntity(
    @PrimaryKey val householdId: String = UUID.randomUUID().toString(),
    val ebId: String,
    val ownerUserId: String,
    val buildingNumber: String,
    val localAuthorityBuildingNo: String = "",
    val censusHouseNumber: String,
    val lineNumber: String = "",
    val householdNumber: String,
    val isNewBuilding: Boolean = false,
    val isNewCensusHouse: Boolean = false,
    val isNewHousehold: Boolean = false,
    val hloActualUse: String = "",
    val hloMemberCount: Int = 0,
    val hloHeadName: String = "",
    val presentUse: String = "বাসগৃহ",
    val institutionalDetails: String = "",
    val householdTypeCode: String = "1", // 1=Normal, 2=Institutional, 3=Houseless
    val currentMemberCount: Int = 0,
    val hamletLocality: String = "",
    val hasSelfEnumerated: Boolean = false,
    val seId: String = "",
    val status: String = STATUS_INCOMPLETE, // INCOMPLETE, COMPLETE, SYNCED, VERIFIED
    val respondentName: String = "",
    val respondentSerialNo: Int = 1,
    val respondentIsWitness: Boolean = false,
    val respondentSignature: String = "",
    val respondentSignatureNote: String = "",
    val enumeratorSignature: String = "",
    val supervisorSampled: Boolean = false,
    val supervisorVerified: Boolean = false,
    val supervisorRemark: String = "",
    val supervisorSignature: String = "",
    val revisionalFlag: Boolean = false,
    val revisionalReason: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_INCOMPLETE = "INCOMPLETE"
        const val STATUS_COMPLETE = "COMPLETE"
        const val STATUS_SYNCED = "SYNCED"
        const val STATUS_VERIFIED = "VERIFIED"
    }
}

@Entity(tableName = "household_members")
data class HouseholdMemberEntity(
    @PrimaryKey val memberId: String = UUID.randomUUID().toString(),
    val householdId: String,
    val ownerUserId: String,
    val serialNumber: Int,
    val isComplete: Boolean = false,
    val isDeletedInRevisional: Boolean = false,
    val deletionReason: String = "",
    val isNewBirthInRevisional: Boolean = false,

    // Q1 - Q6 (General Information, p.64-71)
    val q1Name: String = "",
    val q2RelationshipCode: String = "",
    val q3GenderCode: String = "", // 1=পুরুষ, 2=মহিলা, 3=রূপান্তরকামী ব্যক্তি
    val q4aDobDay: String = "",
    val q4aDobMonth: String = "",
    val q4aDobYear: String = "",
    val q4bAge: String = "",
    val q5MaritalStatusCode: String = "", // 1..5
    val q6AgeAtMarriage: String = "",

    // Q7 - Q10 (p.72-78)
    val q7SpouseNames: String = "", // comma-separated for multiple spouses
    val q8NationalityCode: String = "IN",
    val q8NationalityOther: String = "",
    val q9ReligionCode: String = "", // 1..6 or OTHER
    val q9ReligionOther: String = "",
    val q10aIsSc: String = "", // হ্যাঁ / না
    val q10aScName: String = "",
    val q10bIsSt: String = "", // হ্যাঁ / না
    val q10bStName: String = "",
    val q10cCasteChoice: String = "", // NAME / DECLINED / NONE
    val q10cCasteName: String = "",

    // Q11 - Q12 (Father & Mother, p.78-79)
    val q11FatherInHousehold: Boolean = false,
    val q11FatherMemberId: String = "",
    val q11FatherName: String = "",
    val q11FatherDob: String = "",
    val q11FatherBirthScope: String = "INDIA", // INDIA / OUTSIDE
    val q11FatherStateCode: String = "",
    val q11FatherDistrictCode: String = "",
    val q11FatherPlaceName: String = "",
    val q11FatherCountryCode: String = "",
    val q11FatherCountryOther: String = "",
    val q11FatherReligionCode: String = "",
    val q11FatherReligionOther: String = "",

    val q12MotherInHousehold: Boolean = false,
    val q12MotherMemberId: String = "",
    val q12MotherName: String = "",
    val q12MotherDob: String = "",
    val q12MotherBirthScope: String = "INDIA",
    val q12MotherStateCode: String = "",
    val q12MotherDistrictCode: String = "",
    val q12MotherPlaceName: String = "",
    val q12MotherCountryCode: String = "",
    val q12MotherCountryOther: String = "",
    val q12MotherReligionCode: String = "",
    val q12MotherReligionOther: String = "",

    // Q13 - Q14 (Disability & Languages, p.80-91)
    val q13aHasDisability: String = "", // হ্যাঁ / না
    val q13bDisabilityCodes: String = "", // comma-separated up to 3 codes (1..9)
    val q14aMotherTongue: String = "",
    val q14bOtherLang1: String = "",
    val q14cOtherLang2: String = "",

    // Q15 - Q17 (Literacy & Education, p.92-99)
    val q15aLiteracyCode: String = "", // 1=সাক্ষর, 2=নিরক্ষর
    val q15bDigitallyLiterate: String = "", // 1=হ্যাঁ, 2=না
    val q16AttendanceMode: String = "", // ATTENDING / NOT_ATTENDING
    val q16AttendanceCode: String = "", // 1..9
    val q17aHighestEduCode: String = "", // 0..19
    val q17bStreamCode: String = "", // 1..12

    // Q18 - Q25 (Work & Commute, p.99-127)
    val q18WorkStatusCode: String = "", // 1..4
    val q19EconomicActivityCode: String = "", // 1..8
    val q20Occupation: String = "",
    val q21Industry: String = "",
    val q22ClassOfWorkerCode: String = "", // 1..4
    val q23NonEconomicCode: String = "", // 1..6
    val q24SeekingWorkCode: String = "", // 1..3
    val q25aDistanceKm: String = "",
    val q25aTravelHours: String = "",
    val q25aTravelMinutes: String = "",
    val q25bTravelModeCode: String = "", // 0..9

    // Q26 - Q30 (Migration & Permanent Address, p.128-137)
    val q26BornOutside: Boolean = false,
    val q26BirthScope: String = "INDIA", // INDIA / OUTSIDE / SEA
    val q26StateCode: String = "",
    val q26DistrictCode: String = "",
    val q26PlaceName: String = "",
    val q26CountryCode: String = "",
    val q26CountryOther: String = "",

    val q27CameFromOutside: Boolean = false,
    val q27aScope: String = "INDIA",
    val q27aStateCode: String = "",
    val q27aDistrictCode: String = "",
    val q27aPlaceName: String = "",
    val q27aCountryCode: String = "",
    val q27aCountryOther: String = "",
    val q27bRuralUrbanCode: String = "", // 1=গ্রাম, 2=শহর
    val q28MigrationReasonCode: String = "", // 1..8
    val q29DurationYears: String = "",

    val q30SameAsCurrent: Boolean = true,
    val q30SameAsHead: Boolean = false,
    val q30OutsideIndia: Boolean = false,
    val q30StateCode: String = "",
    val q30DistrictCode: String = "",
    val q30PlaceName: String = "",
    val q30HouseLocality: String = "",
    val q30CountryCode: String = "",
    val q30CountryOther: String = "",

    // Q31 - Q33 (Fertility, p.137-141)
    val q31SurvivingDaughters: String = "0",
    val q31SurvivingSons: String = "0",
    val q32EverBornDaughters: String = "0",
    val q32EverBornSons: String = "0",
    val q33LastYearDaughters: String = "0",
    val q33LastYearSons: String = "0",

    // Q34 - Q40 (Vaccination, Banking & IDs, p.141-144)
    val q34CovidVaccinated: String = "", // হ্যাঁ / না
    val q34VaccScope: String = "INDIA",
    val q34StateCode: String = "",
    val q34DistrictCode: String = "",
    val q34CountryCode: String = "",
    val q34CountryOther: String = "",
    val q35BankAccounts: String = "0",
    val q36HasMobile: String = "", // হ্যাঁ / না
    val q36MobileNumber: String = "",
    val q37HasAadhaar: Boolean = false,
    val q37AadhaarNumber: String = "",
    val q38HasVoterId: Boolean = false,
    val q38VoterIdNumber: String = "",
    val q39HasPassport: Boolean = false,
    val q39PassportNumber: String = "",
    val q40HasDrivingLicense: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "houseless_records")
data class HouselessRecordEntity(
    @PrimaryKey val recordId: String = UUID.randomUUID().toString(),
    val ebId: String,
    val ownerUserId: String,
    val serialNo: Int,
    val locationDescription: String,
    val headName: String,
    val approxMemberCount: Int,
    val presentOnLastNight: String = "", // হ্যাঁ / না / ""
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "revisional_logs")
data class RevisionalLogEntity(
    @PrimaryKey val logId: String = UUID.randomUUID().toString(),
    val ebId: String,
    val ownerUserId: String,
    val householdId: String = "",
    val memberId: String = "",
    val eventType: String, // BIRTH, DEATH, GUEST, NEW_HH, MISSED_HH
    val reason: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_logs")
data class SyncLogEntity(
    @PrimaryKey val syncId: String = UUID.randomUUID().toString(),
    val ebId: String,
    val ownerUserId: String,
    val syncedRecordsCount: Int,
    val modeLabel: String,
    val status: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
