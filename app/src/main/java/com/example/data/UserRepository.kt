package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

sealed interface HandleAvailability {
    data object Idle : HandleAvailability
    data object Checking : HandleAvailability
    data object Invalid : HandleAvailability
    data object Available : HandleAvailability
    data object Taken : HandleAvailability
}

class UserRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
    }

    fun observeMyProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeFollowing(): Flow<List<FollowingEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/following"
        emitAll(
            db.collection("users").document(uid).collection("following")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FollowingEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun checkHandleAvailability(rawHandle: String, myUid: String): HandleAvailability {
        val handle = normalizeHandle(rawHandle)
        if (!isValidHandleFormat(handle)) return HandleAvailability.Invalid
        val path = "handles/$handle"
        return try {
            requireUserId()
            val doc = db.collection("handles").document(handle).get().await()
            if (!doc.exists() || doc.getString("ownerUid") == myUid) {
                HandleAvailability.Available
            } else {
                HandleAvailability.Taken
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            HandleAvailability.Invalid
        }
    }

    suspend fun createOrUpdateProfile(
        rawHandle: String,
        displayName: String,
        motto: String,
        avatarPreset: String
    ): Result<UserProfile> {
        val cleanHandle = normalizeHandle(rawHandle)
        val cleanName = displayName.trim().take(40)
        val cleanMotto = motto.trim().take(120)
        val cleanPreset = avatarPreset.trim().ifEmpty { "main" }.take(40)

        if (!isValidHandleFormat(cleanHandle)) {
            return Result.failure(IllegalArgumentException("उपनाम ३–२० लघ्वक्षर/अङ्क/अधोरेखा युक्तं स्यात्।"))
        }
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("कृपया स्वनाम लिखतु।"))
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userRef = db.collection("users").document(uid)
        val newHandleRef = db.collection("handles").document(cleanHandle)

        return try {
            val saved = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val newHandleSnap = tx.get(newHandleRef)
                val existingHandle = userSnap.getString("handle")
                val existingHearts = (userSnap.data?.get("heartCount") as? Number)?.toLong() ?: 0L

                if (newHandleSnap.exists() && newHandleSnap.getString("ownerUid") != uid) {
                    throw IllegalStateException("इदम् उपनाम (@$cleanHandle) पूर्वमेव गृहीतम्।")
                }

                if (!newHandleSnap.exists()) {
                    tx.set(
                        newHandleRef,
                        mapOf(
                            "ownerUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (existingHandle != null && existingHandle != cleanHandle) {
                    val oldHandleRef = db.collection("handles").document(existingHandle)
                    val oldHandleSnap = tx.get(oldHandleRef)
                    if (oldHandleSnap.exists() && oldHandleSnap.getString("ownerUid") == uid) {
                        tx.delete(oldHandleRef)
                    }
                }

                if (!userSnap.exists()) {
                    tx.set(
                        userRef,
                        mapOf(
                            "handle" to cleanHandle,
                            "displayName" to cleanName,
                            "displayNameLower" to cleanName.lowercase(),
                            "motto" to cleanMotto,
                            "avatarPreset" to cleanPreset,
                            "heartCount" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.update(
                        userRef,
                        mapOf(
                            "handle" to cleanHandle,
                            "displayName" to cleanName,
                            "displayNameLower" to cleanName.lowercase(),
                            "motto" to cleanMotto,
                            "avatarPreset" to cleanPreset,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                UserProfile(
                    id = uid,
                    handle = cleanHandle,
                    displayName = cleanName,
                    displayNameLower = cleanName.lowercase(),
                    motto = cleanMotto,
                    avatarPreset = cleanPreset,
                    heartCount = if (userSnap.exists()) existingHearts else 1L
                )
            }.await()
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun getProfileByUid(uid: String): Result<UserProfile?> {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return Result.success(null)
        val path = "users/$cleanUid"
        return try {
            requireUserId()
            val snap = db.collection("users").document(cleanUid).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun getProfileByHandle(rawHandle: String): Result<UserProfile?> {
        val cleanHandle = normalizeHandle(rawHandle)
        if (!isValidHandleFormat(cleanHandle)) return Result.success(null)
        val path = "handles/$cleanHandle"
        return try {
            requireUserId()
            val handleSnap = db.collection("handles").document(cleanHandle).get().await()
            val ownerUid = handleSnap.getString("ownerUid") ?: return Result.success(null)
            getProfileByUid(ownerUid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun searchUsers(rawQuery: String): Result<List<UserProfile>> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            return try {
                requireUserId()
                val snap = db.collection("users").limit(15).get().await()
                Result.success(
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, "users")
                Result.failure(e)
            }
        }

        val isHandleSearch = trimmed.startsWith("@")
        val normalized = trimmed.removePrefix("@").lowercase()
        return try {
            requireUserId()
            val results = linkedMapOf<String, UserProfile>()

            // Prefix search on handle
            val handleSnap = db.collection("users")
                .whereGreaterThanOrEqualTo("handle", normalized)
                .whereLessThanOrEqualTo("handle", normalized + "\uf8ff")
                .limit(15)
                .get()
                .await()
            handleSnap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .forEach { results[it.id] = it }

            // Prefix search on displayNameLower unless strictly @handle query
            if (!isHandleSearch) {
                val nameSnap = db.collection("users")
                    .whereGreaterThanOrEqualTo("displayNameLower", normalized)
                    .whereLessThanOrEqualTo("displayNameLower", normalized + "\uf8ff")
                    .limit(15)
                    .get()
                    .await()
                nameSnap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .forEach { results[it.id] = it }

                // Exact UID lookup fallback when query looks like a Firebase UID
                if (trimmed.length >= 16 && trimmed.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                    val uidDoc = db.collection("users").document(trimmed).get().await()
                    if (uidDoc.exists()) {
                        uidDoc.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.let { results[it.id] = it }
                    }
                }
            }

            Result.success(results.values.toList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(target: UserProfile, currentlyFollowing: Boolean): Result<Boolean> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (target.id == uid || target.id.isBlank()) {
            return Result.failure(IllegalArgumentException("स्वयमेव मित्रं कर्तुं न शक्यते।"))
        }
        val ref = db.collection("users").document(uid).collection("following").document(target.id)
        return try {
            if (currentlyFollowing) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    mapOf(
                        "targetUid" to target.id,
                        "targetHandle" to target.handle,
                        "targetDisplayName" to target.displayName.take(40),
                        "targetAvatarPreset" to target.avatarPreset.ifEmpty { "main" }.take(40),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }
}
