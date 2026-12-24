package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.ui.theme.AvatarButter
import com.example.ui.theme.AvatarLavender
import com.example.ui.theme.AvatarMint
import com.example.ui.theme.AvatarPeach
import com.example.ui.theme.AvatarSky
import com.example.ui.theme.SamvadaInk
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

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
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val handle: String = "",
    val displayName: String = "",
    val displayNameLower: String = "",
    val motto: String = "",
    val avatarPreset: String = "main",
    val heartCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowingEntry(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val targetHandle: String = "",
    val targetDisplayName: String = "",
    val targetAvatarPreset: String = "main",
    @ServerTimestamp val createdAt: Timestamp? = null
)

object AvatarPresets {
    val all = listOf(
        "main" to AvatarSource.Photo(R.drawable.img_avatar_main),
        "back" to AvatarSource.Photo(R.drawable.img_aesthetic_lifestyle),
        "sky" to AvatarSource.Photo(R.drawable.img_sky_clouds),
        "puppy" to AvatarSource.Photo(R.drawable.img_fluffy_puppy),
        "tower" to AvatarSource.Photo(R.drawable.img_heritage_landmark),
        "lotus" to AvatarSource.Monogram("क", AvatarPeach, SamvadaInk),
        "sun" to AvatarSource.Monogram("स", AvatarButter, SamvadaInk),
        "forest" to AvatarSource.Monogram("व", AvatarMint, SamvadaInk),
        "moon" to AvatarSource.Monogram("च", AvatarLavender, SamvadaInk),
        "ocean" to AvatarSource.Monogram("नी", AvatarSky, SamvadaInk)
    )

    fun resolve(preset: String): AvatarSource {
        return all.firstOrNull { it.first == preset }?.second ?: all.first().second
    }
}

private val HANDLE_REGEX = Regex("^[a-z0-9_]{3,20}$")

fun normalizeHandle(raw: String): String {
    return raw.trim().removePrefix("@").lowercase()
}

fun isValidHandleFormat(raw: String): Boolean {
    return HANDLE_REGEX.matches(normalizeHandle(raw))
}

fun buildProfileQrPayload(uid: String): String = "samvada://u/$uid"

fun parseScannedQrPayload(raw: String): ScannedQrTarget? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    return when {
        trimmed.startsWith("samvada://u/", ignoreCase = true) -> {
            val uid = trimmed.substringAfter("samvada://u/").substringBefore("?").substringBefore("/").trim()
            if (uid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) ScannedQrTarget.ByUid(uid) else null
        }
        trimmed.startsWith("@") -> {
            val h = normalizeHandle(trimmed)
            if (isValidHandleFormat(h)) ScannedQrTarget.ByHandle(h) else null
        }
        isValidHandleFormat(trimmed) -> ScannedQrTarget.ByHandle(normalizeHandle(trimmed))
        trimmed.matches(Regex("^[a-zA-Z0-9_\\-]{16,128}$")) -> ScannedQrTarget.ByUid(trimmed)
        else -> null
    }
}

sealed interface ScannedQrTarget {
    data class ByUid(val uid: String) : ScannedQrTarget
    data class ByHandle(val handle: String) : ScannedQrTarget
}
