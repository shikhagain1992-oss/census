package com.example.data.sync

import android.content.Context
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

data class CloudSyncResult(
    val usedCloud: Boolean,
    val success: Boolean,
    val syncedCount: Int,
    val message: String
)

/**
 * Syncs training records to Firebase Firestore when a real Firebase project is configured
 * (via google-services.json). Never connects to any official government server and never
 * crashes or fakes cloud success when running purely offline.
 */
class CloudSyncManager(private val context: Context) {

    fun isFirebaseConfigured(): Boolean =
        try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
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
                message = "অফলাইন ট্রেনিং স্টোরেজে ${households.size}টি পরিবার সফলভাবে সিঙ্কড হিসেবে সংরক্ষিত হয়েছে (Firestore কনফিগার করলে ক্লাউডেও সিঙ্ক হবে)।"
            )
        }
        return try {
            val dbIdRes = context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
            val firestore = if (dbIdRes != 0) {
                val dbId = context.getString(dbIdRes)
                if (dbId.isNotBlank()) FirebaseFirestore.getInstance(dbId) else FirebaseFirestore.getInstance()
            } else {
                FirebaseFirestore.getInstance()
            }
            val ebRef = firestore.collection("training_users").document(userId)
                .collection("enumeration_blocks").document(eb.ebId)
            ebRef.set(
                mapOf(
                    "ebNumber" to eb.ebNumber,
                    "subEbNumber" to eb.subEbNumber,
                    "fullCode" to eb.fullCode,
                    "stateName" to eb.stateName,
                    "districtName" to eb.districtName,
                    "isMarkedComplete" to eb.isMarkedComplete,
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()

            var uploaded = 0
            for (hh in households) {
                val hhRef = ebRef.collection("households").document(hh.householdId)
                hhRef.set(
                    mapOf(
                        "buildingNumber" to hh.buildingNumber,
                        "censusHouseNumber" to hh.censusHouseNumber,
                        "householdNumber" to hh.householdNumber,
                        "presentUse" to hh.presentUse,
                        "householdTypeCode" to hh.householdTypeCode,
                        "currentMemberCount" to hh.currentMemberCount,
                        "status" to hh.status,
                        "seId" to hh.seId,
                        "updatedAt" to hh.updatedAt
                    ),
                    SetOptions.merge()
                ).await()
                val members = membersByHousehold[hh.householdId].orEmpty()
                for (m in members) {
                    hhRef.collection("members").document(m.memberId).set(
                        mapOf(
                            "serialNumber" to m.serialNumber,
                            "q1Name" to m.q1Name,
                            "q2RelationshipCode" to m.q2RelationshipCode,
                            "q3GenderCode" to m.q3GenderCode,
                            "q4bAge" to m.q4bAge,
                            "q5MaritalStatusCode" to m.q5MaritalStatusCode,
                            "isComplete" to m.isComplete,
                            "isDeletedInRevisional" to m.isDeletedInRevisional,
                            "updatedAt" to m.updatedAt
                        ),
                        SetOptions.merge()
                    ).await()
                }
                uploaded++
            }
            CloudSyncResult(
                usedCloud = true,
                success = true,
                syncedCount = uploaded,
                message = "Firebase Firestore ক্লাউডে $uploaded টি পরিবার সফলভাবে সিঙ্ক হয়েছে।"
            )
        } catch (e: Exception) {
            CloudSyncResult(
                usedCloud = true,
                success = false,
                syncedCount = 0,
                message = "ক্লাউড সিঙ্ক ব্যর্থ হয়েছে (অফলাইন ডেটা নিরাপদ আছে): ${e.localizedMessage ?: "নেটওয়ার্ক/অনুমতি ত্রুটি"}"
            )
        }
    }
}
