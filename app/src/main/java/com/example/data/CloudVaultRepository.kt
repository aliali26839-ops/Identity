package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String?
): String {
    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", exception.message ?: exception.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val vaultDocCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class CloudVaultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberName: String = "",
    val docSpecId: String = "",
    val docTitle: String = "",
    val categoryName: String = "",
    val widthMm: Double = 85.0,
    val heightMm: Double = 55.0,
    val twoSided: Boolean = true,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class AiGenerationRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prompt: String = "",
    val mode: String = "edit",
    val modelName: String = "gemini-nano-banana-2.1",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class CloudVaultRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    suspend fun saveUserProfile(
        uid: String,
        displayName: String,
        email: String?,
        photoUrl: String?,
        vaultDocCount: Int = 0
    ): Result<Unit> = runCatching {
        val path = "users/$uid"
        val docRef = db.collection("users").document(uid)
        val snapshot = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        val cleanName = displayName.take(120).ifBlank { "مستخدم" }
        val cleanEmail = email?.take(200)?.takeIf { it.isNotBlank() }
        val cleanPhoto = photoUrl?.take(1000)?.takeIf { it.isNotBlank() }
        val safeCount = vaultDocCount.coerceIn(0, 10000)

        if (snapshot != null && snapshot.exists()) {
            val updates = mapOf<String, Any?>(
                "displayName" to cleanName,
                "email" to cleanEmail,
                "photoUrl" to cleanPhoto,
                "vaultDocCount" to safeCount,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            try {
                docRef.update(updates).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, path)
                throw e
            }
        } else {
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "displayName" to cleanName,
                "email" to cleanEmail,
                "photoUrl" to cleanPhoto,
                "vaultDocCount" to safeCount,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, path)
                throw e
            }
        }
    }

    suspend fun getUserProfile(uid: String): Result<UserProfile?> = runCatching {
        val path = "users/$uid"
        try {
            val snap = db.collection("users").document(uid).get().await()
            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            throw e
        }
    }

    suspend fun createCloudVaultRecord(
        uid: String,
        recordId: String,
        memberName: String,
        docSpecId: String,
        docTitle: String,
        categoryName: String,
        widthMm: Float = 85f,
        heightMm: Float = 55f,
        twoSided: Boolean = true,
        notes: String? = null
    ): Result<Unit> = runCatching {
        val path = "users/$uid/vault_records/$recordId"
        val docRef = db.collection("users")
            .document(uid)
            .collection("vault_records")
            .document(recordId)

        val cleanMember = memberName.take(120).ifBlank { "أنا" }
        val cleanSpecId = docSpecId.take(100).ifBlank { "national_id" }
        val cleanTitle = docTitle.take(160).ifBlank { "البطاقة الوطنية" }
        val cleanCategory = categoryName.take(60).ifBlank { "IDS" }
        val cleanW = widthMm.toDouble().coerceIn(10.0, 600.0)
        val cleanH = heightMm.toDouble().coerceIn(10.0, 600.0)
        val cleanNotes = notes?.take(500)?.takeIf { it.isNotBlank() }

        val existingSnap = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        if (existingSnap != null && existingSnap.exists()) {
            val updates = mapOf<String, Any?>(
                "memberName" to cleanMember,
                "docSpecId" to cleanSpecId,
                "docTitle" to cleanTitle,
                "categoryName" to cleanCategory,
                "widthMm" to cleanW,
                "heightMm" to cleanH,
                "twoSided" to twoSided,
                "notes" to cleanNotes,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            try {
                docRef.update(updates).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, path)
                throw e
            }
        } else {
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "memberName" to cleanMember,
                "docSpecId" to cleanSpecId,
                "docTitle" to cleanTitle,
                "categoryName" to cleanCategory,
                "widthMm" to cleanW,
                "heightMm" to cleanH,
                "twoSided" to twoSided,
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            try {
                docRef.set(payload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, path)
                throw e
            }
        }
    }

    suspend fun getCloudVaultRecords(uid: String): Result<List<CloudVaultRecord>> = runCatching {
        val path = "users/$uid/vault_records"
        try {
            val snap = db.collection("users")
                .document(uid)
                .collection("vault_records")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            snap.toObjects(CloudVaultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            throw e
        }
    }

    suspend fun deleteCloudVaultRecord(uid: String, recordId: String): Result<Unit> = runCatching {
        val path = "users/$uid/vault_records/$recordId"
        try {
            db.collection("users")
                .document(uid)
                .collection("vault_records")
                .document(recordId)
                .delete()
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            throw e
        }
    }

    fun observeCloudVaultRecords(uid: String): Flow<List<CloudVaultRecord>> = callbackFlow {
        val path = "users/$uid/vault_records"
        val registration = db.collection("users")
            .document(uid)
            .collection("vault_records")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.toObjects(
                    CloudVaultRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveAiGenerationRecord(
        uid: String,
        genId: String,
        prompt: String,
        mode: String,
        modelName: String = "gemini-nano-banana-2.1"
    ): Result<Unit> = runCatching {
        val path = "users/$uid/ai_generations/$genId"
        val docRef = db.collection("users")
            .document(uid)
            .collection("ai_generations")
            .document(genId)

        val cleanPrompt = prompt.trim().take(1000).ifBlank { "تحسين صورة الهوية الرسمية" }
        val cleanMode = if (mode == "create") "create" else "edit"
        val cleanModel = modelName.take(100).ifBlank { "gemini-nano-banana-2.1" }

        val payload = mapOf(
            "userId" to uid,
            "prompt" to cleanPrompt,
            "mode" to cleanMode,
            "modelName" to cleanModel,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            throw e
        }
    }

    fun observeAiGenerations(uid: String): Flow<List<AiGenerationRecord>> = callbackFlow {
        val path = "users/$uid/ai_generations"
        val registration = db.collection("users")
            .document(uid)
            .collection("ai_generations")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.toObjects(
                    AiGenerationRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }
}
