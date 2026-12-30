package com.example.data.sync

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class CloudSyncResult(
    val usedCloud: Boolean,
    val success: Boolean,
    val syncedCount: Int,
    val message: String
)

/**
 * Syncs training records to the provisioned Firebase Firestore database
 * (R.string.firestore_database_id) once the user connects their Firebase cloud account
 * via Google Sign-In on the Sync screen. Never connects to any government server.
 */
class CloudSyncManager(private val context: Context) {

    fun isFirebaseConfigured(): Boolean =
        try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }

    fun getConnectedCloudEmail(): String? =
        if (!isFirebaseConfigured()) null
        else try {
            Firebase.auth.currentUser?.email ?: Firebase.auth.currentUser?.uid
        } catch (_: Throwable) {
            null
        }

    fun isCloudUserSignedIn(): Boolean =
        if (!isFirebaseConfigured()) false
        else try {
            !Firebase.auth.currentUser?.uid.isNullOrBlank()
        } catch (_: Throwable) {
            false
        }

    private fun getDatabase(): FirebaseFirestore {
        val dbId = context.applicationContext.getString(R.string.firestore_database_id)
        return FirebaseFirestore.getInstance(dbId)
    }

    suspend fun syncTrainingData(
        userId: String,
        eb: EnumerationBlockEntity,
        households: List<HouseholdEntity>,
        membersByHousehold: Map<String, List<HouseholdMemberEntity>>
    ): CloudSyncResult {
        if (!isFirebaseConfigured()) {
            return CloudSyncResult(
                usedCloud = false,
                success = true,
                syncedCount = households.size,
                message = "অফলাইন ট্রেনিং স্টোরেজে ${households.size}টি পরিবার সংরক্ষিত হয়েছে।"
            )
        }

        val cloudUid = try {
            Firebase.auth.currentUser?.uid
        } catch (_: Throwable) {
            null
        }

        if (cloudUid.isNullOrBlank()) {
            return CloudSyncResult(
                usedCloud = false,
                success = true,
                syncedCount = households.size,
                message = "অফলাইন ট্রেনিং স্টোরেজে ${households.size}টি পরিবার সংরক্ষিত হয়েছে। Firebase ক্লাউডে সিঙ্ক করতে এই স্ক্রিন থেকে 'Google দিয়ে ক্লাউড সিঙ্ক সংযুক্ত করুন' বাটনে ট্যাপ করুন।"
            )
        }

        return try {
            val firestore = getDatabase()
            val ebRef = firestore.collection("training_users").document(cloudUid)
                .collection("enumeration_blocks").document(eb.ebId)

            val ebPayload = mapOf(
                "userId" to cloudUid,
                "ebNumber" to eb.ebNumber.take(40),
                "subEbNumber" to eb.subEbNumber.take(20),
                "fullCode" to eb.fullCode.take(80),
                "stateName" to eb.stateName.take(80),
                "districtName" to eb.districtName.take(80),
                "isMarkedComplete" to eb.isMarkedComplete,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ebRef.set(ebPayload, SetOptions.merge()).await()

            var uploaded = 0
            for (hh in households) {
                val validStatus = if (hh.status in setOf("INCOMPLETE", "COMPLETE", "SYNCED", "VERIFIED")) {
                    hh.status
                } else {
                    "SYNCED"
                }
                val hhRef = ebRef.collection("households").document(hh.householdId)
                val hhPayload = mapOf(
                    "userId" to cloudUid,
                    "buildingNumber" to hh.buildingNumber.take(40),
                    "censusHouseNumber" to hh.censusHouseNumber.take(40),
                    "householdNumber" to hh.householdNumber.take(40),
                    "presentUse" to hh.presentUse.take(80),
                    "householdTypeCode" to hh.householdTypeCode.take(10),
                    "currentMemberCount" to hh.currentMemberCount.coerceIn(0, 500),
                    "status" to validStatus,
                    "seId" to hh.seId.take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                hhRef.set(hhPayload, SetOptions.merge()).await()

                val members = membersByHousehold[hh.householdId].orEmpty()
                for (m in members) {
                    val memPayload = mapOf(
                        "userId" to cloudUid,
                        "serialNumber" to m.serialNumber.coerceIn(1, 500),
                        "q1Name" to m.q1Name.take(120),
                        "q2RelationshipCode" to m.q2RelationshipCode.take(10),
                        "q3GenderCode" to m.q3GenderCode.take(10),
                        "q4bAge" to m.q4bAge.take(10),
                        "q5MaritalStatusCode" to m.q5MaritalStatusCode.take(10),
                        "isComplete" to m.isComplete,
                        "isDeletedInRevisional" to m.isDeletedInRevisional,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    hhRef.collection("members").document(m.memberId)
                        .set(memPayload, SetOptions.merge()).await()
                }
                uploaded++
            }
            CloudSyncResult(
                usedCloud = true,
                success = true,
                syncedCount = uploaded,
                message = "Firebase Firestore ক্লাউডে $uploaded টি পরিবার সফলভাবে সিঙ্ক হয়েছে।"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Sync failed for eb=${eb.ebId} localUser=$userId", e)
            CloudSyncResult(
                usedCloud = true,
                success = false,
                syncedCount = 0,
                message = "ক্লাউড সিঙ্ক ব্যর্থ হয়েছে (অফলাইন ডেটা নিরাপদ আছে): ${e.localizedMessage ?: "নেটওয়ার্ক বা অনুমতি ত্রুটি"}"
            )
        }
    }
}
