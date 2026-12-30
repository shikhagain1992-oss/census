package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.CensusDao
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.example.data.local.HouselessRecordEntity
import com.example.data.local.RevisionalLogEntity
import com.example.data.local.SelfEnumerationEntity
import com.example.data.local.SyncLogEntity
import com.example.data.local.TrainingAccountEntity
import com.example.data.security.AuthCrypto
import com.example.data.sync.CloudSyncManager
import com.example.data.sync.CloudSyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.sessionStore by preferencesDataStore(name = "training_session_prefs")

class TrainingRepository(
    private val context: Context,
    private val dao: CensusDao,
    private val cloudSyncManager: CloudSyncManager
) {
    private val keyLastUserId = stringPreferencesKey("last_user_id")
    private val keyLastEbId = stringPreferencesKey("last_eb_id")

    val lastUserIdFlow: Flow<String> = context.sessionStore.data.map { it[keyLastUserId].orEmpty() }
    val lastEbIdFlow: Flow<String> = context.sessionStore.data.map { it[keyLastEbId].orEmpty() }

    suspend fun saveSession(userId: String) {
        context.sessionStore.edit { it[keyLastUserId] = userId }
    }

    suspend fun clearSession() {
        context.sessionStore.edit {
            it.remove(keyLastUserId)
            it.remove(keyLastEbId)
        }
    }

    suspend fun saveSelectedEb(ebId: String) {
        context.sessionStore.edit { it[keyLastEbId] = ebId }
    }

    suspend fun findAccountByUsername(username: String): TrainingAccountEntity? =
        dao.getAccountByUsername(username.trim())

    fun observeAccount(userId: String): Flow<TrainingAccountEntity?> = dao.observeAccount(userId)

    /** Creates a brand-new local training account without any hardcoded passwords. */
    suspend fun registerTrainingAccount(
        username: String,
        password: String,
        fullName: String,
        mobile: String,
        role: String,
        bgTheme: String
    ): Result<TrainingAccountEntity> {
        val cleanUser = username.trim()
        if (cleanUser.length < 4) {
            return Result.failure(IllegalArgumentException("ইউজার আইডি কমপক্ষে ৪ অক্ষরের হতে হবে।"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"))
        }
        if (dao.getAccountByUsername(cleanUser) != null) {
            return Result.failure(IllegalArgumentException("এই ইউজার আইডি আগে থেকেই নিবন্ধিত আছে। লগইন করুন।"))
        }
        val salt = AuthCrypto.generateSaltHex()
        val account = TrainingAccountEntity(
            userId = UUID.randomUUID().toString(),
            username = cleanUser,
            fullName = fullName.trim().ifBlank { cleanUser },
            mobile = AuthCrypto.normalizeDigits(mobile.trim()),
            designation = if (role == TrainingAccountEntity.ROLE_SUPERVISOR) "TRAINING_SUPERVISOR" else "TRAINING_ENUMERATOR",
            role = role,
            passwordHash = AuthCrypto.hashSecret(password, salt),
            passwordSalt = salt,
            bgTheme = bgTheme,
            language = "বাংলা",
            languageLocked = false,
            noticeAccepted = false
        )
        dao.upsertAccount(account)
        return Result.success(account)
    }

    suspend fun verifyPassword(account: TrainingAccountEntity, password: String): Boolean =
        AuthCrypto.verifySecret(password, account.passwordSalt, account.passwordHash)

    suspend fun updatePassword(account: TrainingAccountEntity, newPassword: String): TrainingAccountEntity {
        val salt = AuthCrypto.generateSaltHex()
        val updated = account.copy(
            passwordSalt = salt,
            passwordHash = AuthCrypto.hashSecret(newPassword, salt)
        )
        dao.upsertAccount(updated)
        return updated
    }

    suspend fun setPin(account: TrainingAccountEntity, pin: String): TrainingAccountEntity {
        val salt = AuthCrypto.generateSaltHex()
        val normalized = AuthCrypto.normalizeDigits(pin.trim())
        val updated = account.copy(
            pinSalt = salt,
            pinHash = AuthCrypto.hashSecret(normalized, salt)
        )
        dao.upsertAccount(updated)
        return updated
    }

    suspend fun verifyPin(account: TrainingAccountEntity, pin: String): Boolean {
        if (account.pinHash.isBlank() || account.pinSalt.isBlank()) return false
        return AuthCrypto.verifySecret(AuthCrypto.normalizeDigits(pin.trim()), account.pinSalt, account.pinHash)
    }

    suspend fun lockLanguage(account: TrainingAccountEntity, language: String): TrainingAccountEntity {
        val updated = account.copy(language = language, languageLocked = true)
        dao.upsertAccount(updated)
        return updated
    }

    suspend fun acceptNotice(account: TrainingAccountEntity): TrainingAccountEntity {
        val updated = account.copy(noticeAccepted = true)
        dao.upsertAccount(updated)
        return updated
    }

    suspend fun updateProfile(
        account: TrainingAccountEntity,
        fullName: String,
        mobile: String,
        role: String,
        bgTheme: String
    ): TrainingAccountEntity {
        val updated = account.copy(
            fullName = fullName.trim(),
            mobile = AuthCrypto.normalizeDigits(mobile.trim()),
            role = role,
            designation = if (role == TrainingAccountEntity.ROLE_SUPERVISOR) "TRAINING_SUPERVISOR" else "TRAINING_ENUMERATOR",
            bgTheme = bgTheme
        )
        dao.upsertAccount(updated)
        return updated
    }

    // Enumeration Blocks (No fake government data auto-populated; user creates their own Training EB!)
    fun observeEbs(userId: String): Flow<List<EnumerationBlockEntity>> = dao.observeEbs(userId)

    suspend fun upsertEb(eb: EnumerationBlockEntity) = dao.upsertEb(eb)

    suspend fun markEbMapDownloaded(eb: EnumerationBlockEntity): EnumerationBlockEntity {
        val updated = eb.copy(mapDownloaded = true, mapDownloadedAt = System.currentTimeMillis())
        dao.upsertEb(updated)
        return updated
    }

    suspend fun markEbComplete(eb: EnumerationBlockEntity, signature: String): EnumerationBlockEntity {
        val updated = eb.copy(
            isMarkedComplete = true,
            enumeratorCompleteSignature = signature,
            completedAt = System.currentTimeMillis()
        )
        dao.upsertEb(updated)
        return updated
    }

    // Self-Enumeration
    fun observeSelfEnumerations(ebId: String, userId: String): Flow<List<SelfEnumerationEntity>> =
        dao.observeSelfEnumerations(ebId, userId)

    suspend fun getSelfEnumeration(seId: String, userId: String): SelfEnumerationEntity? =
        dao.getSelfEnumeration(seId.trim(), userId)

    suspend fun upsertSelfEnumeration(se: SelfEnumerationEntity) = dao.upsertSelfEnumeration(se)

    // Households
    fun observeHouseholds(ebId: String, userId: String): Flow<List<HouseholdEntity>> =
        dao.observeHouseholds(ebId, userId)

    fun observeAllUserHouseholds(userId: String): Flow<List<HouseholdEntity>> =
        dao.observeAllUserHouseholds(userId)

    suspend fun getHousehold(householdId: String, userId: String): HouseholdEntity? =
        dao.getHousehold(householdId, userId)

    suspend fun upsertHousehold(household: HouseholdEntity) {
        dao.upsertHousehold(household.copy(updatedAt = System.currentTimeMillis()))
        refreshEbAhlCounts(household.ebId, household.ownerUserId)
    }

    suspend fun deleteHousehold(householdId: String, ebId: String, userId: String) {
        dao.deleteMembersForHousehold(householdId, userId)
        dao.deleteHousehold(householdId, userId)
        refreshEbAhlCounts(ebId, userId)
    }

    /** Generates next 9001+ census house number per manual p.38 & p.58 (note: p.39 10/1 discrepancy kept flagged in UI). */
    suspend fun nextNewCensusHouseNumber(ebId: String, userId: String): String {
        val existing = dao.getHouseholdsOnce(ebId, userId)
            .mapNotNull { it.censusHouseNumber.toIntOrNull() }
            .filter { it >= 9001 }
        return ((existing.maxOrNull() ?: 9000) + 1).toString()
    }

    private suspend fun refreshEbAhlCounts(ebId: String, userId: String) {
        val eb = dao.getEb(ebId, userId) ?: return
        val households = dao.getHouseholdsOnce(ebId, userId)
        val distinctCh = households.map { it.censusHouseNumber }.distinct().size
        val activeHh = households.count { it.presentUse !in listOf("অ-বাসগৃহ", "খালি", "তালাবদ্ধ", "ধ্বংসপ্রাপ্ত") }
        val totalMembers = households.sumOf { hh ->
            if (hh.presentUse in listOf("অ-বাসগৃহ", "খালি", "তালাবদ্ধ", "ধ্বংসপ্রাপ্ত")) 0
            else dao.getMembersOnce(hh.householdId, userId).count { !it.isDeletedInRevisional }
        }
        dao.upsertEb(
            eb.copy(
                ahlCensusHouses = distinctCh,
                ahlHouseholds = activeHh,
                ahlPopulation = totalMembers
            )
        )
    }

    // Members
    fun observeMembers(householdId: String, userId: String): Flow<List<HouseholdMemberEntity>> =
        dao.observeMembers(householdId, userId)

    fun observeAllUserMembers(userId: String): Flow<List<HouseholdMemberEntity>> =
        dao.observeAllUserMembers(userId)

    suspend fun getMembersOnce(householdId: String, userId: String): List<HouseholdMemberEntity> =
        dao.getMembersOnce(householdId, userId)

    suspend fun getMember(memberId: String, userId: String): HouseholdMemberEntity? =
        dao.getMember(memberId, userId)

    suspend fun upsertMember(member: HouseholdMemberEntity, ebId: String) {
        dao.upsertMember(member.copy(updatedAt = System.currentTimeMillis()))
        refreshEbAhlCounts(ebId, member.ownerUserId)
    }

    suspend fun deleteMemberHard(member: HouseholdMemberEntity, ebId: String) {
        dao.deleteMember(member.memberId, member.ownerUserId)
        refreshEbAhlCounts(ebId, member.ownerUserId)
    }

    /** Revisional Round death rule (Manual p.149-150): NEVER renumber remaining members' serial numbers! */
    suspend fun markMemberDeceasedRevisional(
        member: HouseholdMemberEntity,
        ebId: String,
        reason: String,
        note: String
    ) {
        dao.upsertMember(
            member.copy(
                isDeletedInRevisional = true,
                deletionReason = reason,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertRevisionalLog(
            RevisionalLogEntity(
                ebId = ebId,
                ownerUserId = member.ownerUserId,
                householdId = member.householdId,
                memberId = member.memberId,
                eventType = "DEATH",
                reason = reason,
                note = note
            )
        )
        refreshEbAhlCounts(ebId, member.ownerUserId)
    }

    // Houseless
    fun observeHouseless(ebId: String, userId: String): Flow<List<HouselessRecordEntity>> =
        dao.observeHouseless(ebId, userId)

    suspend fun upsertHouseless(record: HouselessRecordEntity) = dao.upsertHouseless(record)

    suspend fun deleteHouseless(recordId: String, userId: String) = dao.deleteHouseless(recordId, userId)

    // Revisional logs
    fun observeRevisionalLogs(ebId: String, userId: String): Flow<List<RevisionalLogEntity>> =
        dao.observeRevisionalLogs(ebId, userId)

    suspend fun insertRevisionalLog(log: RevisionalLogEntity) = dao.insertRevisionalLog(log)

    // Sync & Supervisor 20% random sample (Manual p.146)
    fun observeSyncLogs(ebId: String, userId: String): Flow<List<SyncLogEntity>> =
        dao.observeSyncLogs(ebId, userId)

    suspend fun syncCompletedHouseholds(eb: EnumerationBlockEntity, userId: String): CloudSyncResult {
        val allHh = dao.getHouseholdsOnce(eb.ebId, userId)
        val pending = allHh.filter { it.status == HouseholdEntity.STATUS_COMPLETE || it.status == HouseholdEntity.STATUS_SYNCED }
        if (pending.isEmpty()) {
            return CloudSyncResult(
                usedCloud = cloudSyncManager.isFirebaseConfigured(),
                success = false,
                syncedCount = 0,
                message = "সিঙ্ক করার জন্য কোনো সম্পূর্ণ পরিবার পাওয়া যায়নি।"
            )
        }
        val membersMap = pending.associate { hh ->
            hh.householdId to dao.getMembersOnce(hh.householdId, userId)
        }
        val result = cloudSyncManager.syncTrainingData(userId, eb, pending, membersMap)
        if (result.success) {
            val targetSampleCount = kotlin.math.max(1, kotlin.math.ceil(pending.size * 0.20).toInt())
            val alreadySampled = pending.count { it.supervisorSampled }
            val candidates = pending.filter { !it.supervisorSampled }.shuffled()
            val newlySampledIds = candidates.take((targetSampleCount - alreadySampled).coerceAtLeast(0))
                .map { it.householdId }.toSet()

            for (hh in pending) {
                val updated = hh.copy(
                    status = if (hh.supervisorVerified) HouseholdEntity.STATUS_VERIFIED else HouseholdEntity.STATUS_SYNCED,
                    supervisorSampled = hh.supervisorSampled || hh.householdId in newlySampledIds,
                    updatedAt = System.currentTimeMillis()
                )
                dao.upsertHousehold(updated)
            }
        }
        dao.insertSyncLog(
            SyncLogEntity(
                ebId = eb.ebId,
                ownerUserId = userId,
                syncedRecordsCount = result.syncedCount,
                modeLabel = if (result.usedCloud) "Firebase Firestore" else "অফলাইন ট্রেনিং স্টোরেজ",
                status = if (result.success) "সফল" else "ব্যর্থ",
                message = result.message
            )
        )
        return result
    }

    suspend fun getLastSessionUser(): TrainingAccountEntity? {
        val uid = lastUserIdFlow.first()
        if (uid.isBlank()) return null
        return dao.getAllAccounts().firstOrNull { it.userId == uid }
    }
}
