package com.example.data.sync

import android.content.Context
import com.example.R
import com.example.data.local.EnumerationBlockEntity
import com.example.data.local.HouseholdEntity
import com.example.data.local.HouseholdMemberEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

data class CloudSyncResult(
    val usedCloud: Boolean,
    val success: Boolean,
    val syncedCount: Int,
    val message: String
)

/**
 * Manages training record sync status alongside the provisioned Firebase Firestore
 * database (R.string.firestore_database_id).
 *
 * Google Sign-In (which requires google-services.json and default_web_client_id)
 * has been removed so the Training Simulator builds cleanly and operates reliably
 * with local Username/Password + OTP + PIN authentication and Room offline storage.
 * Unauthenticated or anonymous writes to private Firestore collections are intentionally
 * NOT performed to preserve zero-trust Firestore security rules.
 */
class CloudSyncManager(private val context: Context) {

    fun isFirebaseConfigured(): Boolean =
        try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }

    fun getConfiguredDatabaseId(): String? =
        try {
            context.applicationContext.getString(R.string.firestore_database_id).takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        }

    fun getDatabaseOrNull(): FirebaseFirestore? =
        if (!isFirebaseConfigured()) null
        else try {
            val dbId = getConfiguredDatabaseId() ?: return null
            FirebaseFirestore.getInstance(dbId)
        } catch (_: Throwable) {
            null
        }

    suspend fun syncTrainingData(
        userId: String,
        eb: EnumerationBlockEntity,
        households: List<HouseholdEntity>,
        membersByHousehold: Map<String, List<HouseholdMemberEntity>>
    ): CloudSyncResult {
        val dbReady = isFirebaseConfigured() && getConfiguredDatabaseId() != null
        val message = if (dbReady) {
            "অফলাইন ট্রেনিং স্টোরেজে ${households.size}টি পরিবার সংরক্ষিত হয়েছে। নিরাপদ Firebase Firestore ক্লাউড সিঙ্কের জন্য Google OAuth / Auth কনফিগারেশন প্রয়োজন (অনুমোদনহীন ক্লাউড লেখা বন্ধ রাখা হয়েছে)।"
        } else {
            "অফলাইন ট্রেনিং স্টোরেজে ${households.size}টি পরিবার সফলভাবে সংরক্ষিত হয়েছে।"
        }
        return CloudSyncResult(
            usedCloud = false,
            success = true,
            syncedCount = households.size,
            message = message
        )
    }
}
