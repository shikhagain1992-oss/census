package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CensusDao {
    // Accounts
    @Query("SELECT * FROM training_accounts WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getAccountByUsername(username: String): TrainingAccountEntity?

    @Query("SELECT * FROM training_accounts WHERE userId = :userId LIMIT 1")
    fun observeAccount(userId: String): Flow<TrainingAccountEntity?>

    @Query("SELECT * FROM training_accounts ORDER BY createdAt DESC")
    suspend fun getAllAccounts(): List<TrainingAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: TrainingAccountEntity)

    // Enumeration Blocks
    @Query("SELECT * FROM enumeration_blocks WHERE ownerUserId = :userId ORDER BY ebNumber ASC")
    fun observeEbs(userId: String): Flow<List<EnumerationBlockEntity>>

    @Query("SELECT * FROM enumeration_blocks WHERE ebId = :ebId AND ownerUserId = :userId LIMIT 1")
    suspend fun getEb(ebId: String, userId: String): EnumerationBlockEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEb(eb: EnumerationBlockEntity)

    // Self-Enumeration
    @Query("SELECT * FROM self_enumerations WHERE ebId = :ebId AND ownerUserId = :userId ORDER BY seId ASC")
    fun observeSelfEnumerations(ebId: String, userId: String): Flow<List<SelfEnumerationEntity>>

    @Query("SELECT * FROM self_enumerations WHERE UPPER(seId) = UPPER(:seId) AND ownerUserId = :userId LIMIT 1")
    suspend fun getSelfEnumeration(seId: String, userId: String): SelfEnumerationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSelfEnumeration(se: SelfEnumerationEntity)

    // Households
    @Query("SELECT * FROM households WHERE ebId = :ebId AND ownerUserId = :userId ORDER BY buildingNumber ASC, censusHouseNumber ASC, householdNumber ASC")
    fun observeHouseholds(ebId: String, userId: String): Flow<List<HouseholdEntity>>

    @Query("SELECT * FROM households WHERE ownerUserId = :userId ORDER BY updatedAt DESC")
    fun observeAllUserHouseholds(userId: String): Flow<List<HouseholdEntity>>

    @Query("SELECT * FROM households WHERE householdId = :householdId AND ownerUserId = :userId LIMIT 1")
    suspend fun getHousehold(householdId: String, userId: String): HouseholdEntity?

    @Query("SELECT * FROM households WHERE ebId = :ebId AND ownerUserId = :userId")
    suspend fun getHouseholdsOnce(ebId: String, userId: String): List<HouseholdEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHousehold(household: HouseholdEntity)

    @Query("DELETE FROM households WHERE householdId = :householdId AND ownerUserId = :userId")
    suspend fun deleteHousehold(householdId: String, userId: String)

    // Members
    @Query("SELECT * FROM household_members WHERE householdId = :householdId AND ownerUserId = :userId ORDER BY serialNumber ASC")
    fun observeMembers(householdId: String, userId: String): Flow<List<HouseholdMemberEntity>>

    @Query("SELECT * FROM household_members WHERE ownerUserId = :userId")
    fun observeAllUserMembers(userId: String): Flow<List<HouseholdMemberEntity>>

    @Query("SELECT * FROM household_members WHERE householdId = :householdId AND ownerUserId = :userId ORDER BY serialNumber ASC")
    suspend fun getMembersOnce(householdId: String, userId: String): List<HouseholdMemberEntity>

    @Query("SELECT * FROM household_members WHERE memberId = :memberId AND ownerUserId = :userId LIMIT 1")
    suspend fun getMember(memberId: String, userId: String): HouseholdMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: HouseholdMemberEntity)

    @Update
    suspend fun updateMember(member: HouseholdMemberEntity)

    @Query("DELETE FROM household_members WHERE memberId = :memberId AND ownerUserId = :userId")
    suspend fun deleteMember(memberId: String, userId: String)

    @Query("DELETE FROM household_members WHERE householdId = :householdId AND ownerUserId = :userId")
    suspend fun deleteMembersForHousehold(householdId: String, userId: String)

    // Houseless
    @Query("SELECT * FROM houseless_records WHERE ebId = :ebId AND ownerUserId = :userId ORDER BY serialNo ASC")
    fun observeHouseless(ebId: String, userId: String): Flow<List<HouselessRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHouseless(record: HouselessRecordEntity)

    @Query("DELETE FROM houseless_records WHERE recordId = :recordId AND ownerUserId = :userId")
    suspend fun deleteHouseless(recordId: String, userId: String)

    // Revisional Logs
    @Query("SELECT * FROM revisional_logs WHERE ebId = :ebId AND ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeRevisionalLogs(ebId: String, userId: String): Flow<List<RevisionalLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisionalLog(log: RevisionalLogEntity)

    // Sync Logs
    @Query("SELECT * FROM sync_logs WHERE ebId = :ebId AND ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeSyncLogs(ebId: String, userId: String): Flow<List<SyncLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncLog(log: SyncLogEntity)
}
