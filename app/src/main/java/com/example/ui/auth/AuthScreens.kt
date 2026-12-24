package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.HandleAvailability
import com.example.data.isValidHandleFormat
import com.example.data.normalizeHandle
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.RecommendSoftGold
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaCardGray
import com.example.ui.theme.SamvadaChipBorder
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText
import com.example.ui.theme.SamvadaYellow
import com.example.ui.theme.SamvadaYellowDeep
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Google प्रवेशाय Activity संदर्भः न प्राप्तः।")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In व्यवस्था अनुपलब्धा।")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("अमान्यं प्रमाणपत्रम्।")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "प्रवेशः विफलः अभवत्।")
        }
    }
}

fun signOutFromGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}

@Composable
fun AuthWelcomeScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFBE6), SamvadaPureWhite, Color(0xFFF6F7FA))
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Golden emblem badge
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = SamvadaYellow,
                shadowElevation = 10.dp,
                modifier = Modifier.size(96.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_samvada_app),
                        contentDescription = "संवादः चिह्नम्",
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "संवादः",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = SamvadaInk
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RecommendSoftGold
            ) {
                Text(
                    text = "संस्कृतभाषया नूतनयुगस्य संवादमञ्चः",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF6B5600),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "सङ्गच्छध्वं संवदध्वं सं वो मनांसि जानताम्।\nएकक्लिक-Google-प्रवेशेन स्व-UID च उपनाम (@handle) च प्राप्तव्यम्॥",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                color = SamvadaMutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Feature highlights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthFeaturePill(Icons.Filled.AlternateEmail, "उपनाम @", Modifier.weight(1f))
                AuthFeaturePill(Icons.Filled.QrCode2, "QR संकेत", Modifier.weight(1f))
                AuthFeaturePill(Icons.Filled.VerifiedUser, "सुरक्षितम्", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(34.dp))

            // One-click Google Sign-In button
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            errorMessage = "प्रवेशः निरस्तः। कृपया पुनः प्रयतताम्।"
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SamvadaInk,
                    contentColor = SamvadaPureWhite
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_signin_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = SamvadaYellow,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("प्रवेशः प्रचलति...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Surface(
                        shape = CircleShape,
                        color = SamvadaYellow,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "G",
                                color = SamvadaInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Google-द्वारा एकक्लिक-प्रवेशः",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                Surface(
                    color = Color(0xFFFFEFEA),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = SamvadaBadgeOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = SamvadaBadgeOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeaturePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SamvadaCardGray,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = SamvadaInk, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SamvadaInk)
        }
    }
}

@Composable
fun HandleSetupScreen(
    uid: String,
    initialDisplayName: String,
    initialHandle: String = "",
    initialMotto: String = "शान्ताकारं मनः सदैव प्रफुल्लितम्।",
    initialAvatarPreset: String = "main",
    isEditingExisting: Boolean = false,
    onCheckHandle: suspend (String) -> HandleAvailability,
    onSubmit: suspend (handle: String, name: String, motto: String, avatarPreset: String) -> Result<Unit>,
    onCancel: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var displayName by remember { mutableStateOf(initialDisplayName.take(40)) }
    var handleInput by remember { mutableStateOf(initialHandle) }
    var motto by remember { mutableStateOf(initialMotto.take(120)) }
    var selectedPreset by remember { mutableStateOf(initialAvatarPreset) }
    var availability by remember { mutableStateOf<HandleAvailability>(HandleAvailability.Idle) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val normalized = normalizeHandle(handleInput)

    LaunchedEffect(normalized) {
        errorMsg = null
        if (normalized.isEmpty()) {
            availability = HandleAvailability.Idle
            return@LaunchedEffect
        }
        if (!isValidHandleFormat(normalized)) {
            availability = HandleAvailability.Invalid
            return@LaunchedEffect
        }
        availability = HandleAvailability.Checking
        delay(350)
        availability = onCheckHandle(normalized)
    }

    val canSave = !isSaving &&
        displayName.trim().isNotEmpty() &&
        isValidHandleFormat(normalized) &&
        availability == HandleAvailability.Available

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Text(
            text = if (isEditingExisting) "परिचय-संशोधनम्" else "स्व-परिचयः रचयताम्",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = SamvadaInk
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "अद्वितीयम् उपनाम (@handle) चित्वा मित्रैः सह शीघ्रं संयोज्यताम्।",
            style = MaterialTheme.typography.bodyMedium,
            color = SamvadaMutedText
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Permanent UID badge
        Surface(
            color = RecommendSoftGold,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCode2,
                    contentDescription = "UID",
                    tint = SamvadaInk,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "स्थायी परिचय-सङ्ख्या (UID)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B5600)
                    )
                    Text(
                        text = uid.take(24) + if (uid.length > 24) "…" else "",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SamvadaInk
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "रूपचित्रं चिन्वन्तु",
            style = MaterialTheme.typography.labelLarge,
            color = SamvadaInk
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(AvatarPresets.all, key = { it.first }) { (key, source) ->
                val selected = key == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedPreset = key
                        }
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) SamvadaYellowDeep else SamvadaChipBorder,
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(3.dp)
                ) {
                    SquircleAvatar(source = source, size = 56.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = displayName,
            onValueChange = { if (it.length <= 40) displayName = it },
            label = { Text("प्रदर्शन-नाम (Display Name)") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SamvadaInk,
                unfocusedBorderColor = SamvadaChipBorder,
                cursorColor = SamvadaInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_name_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = handleInput,
            onValueChange = { input ->
                val filtered = input.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '@' }
                if (filtered.removePrefix("@").length <= 20) handleInput = filtered
            },
            label = { Text("अद्वितीयम् उपनाम (उदा. soutv)") },
            prefix = { Text("@", fontWeight = FontWeight.Bold, color = SamvadaInk) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            trailingIcon = {
                when (availability) {
                    HandleAvailability.Checking -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = SamvadaInk)
                    HandleAvailability.Available -> Icon(Icons.Filled.CheckCircle, "उपलब्धम्", tint = Color(0xFF1E8E5A))
                    HandleAvailability.Taken, HandleAvailability.Invalid -> Icon(Icons.Filled.ErrorOutline, "अनुपलब्धम्", tint = SamvadaBadgeOrange)
                    HandleAvailability.Idle -> Unit
                }
            },
            supportingText = {
                val (msg, color) = when (availability) {
                    HandleAvailability.Idle -> "३–२० लघ्वक्षराणि, अङ्काः, वा अधोरेखा (_)" to SamvadaSecondaryText
                    HandleAvailability.Checking -> "उपलब्धता परीक्ष्यते..." to SamvadaMutedText
                    HandleAvailability.Available -> "@$normalized उपलब्धम् अस्ति!" to Color(0xFF1E8E5A)
                    HandleAvailability.Taken -> "इदम् उपनाम पूर्वमेव गृहीतम्। अन्यत् चिन्वन्तु।" to SamvadaBadgeOrange
                    HandleAvailability.Invalid -> "केवलं a–z, 0–9, _ (३–२० अक्षराणि) अनुमतानि।" to SamvadaBadgeOrange
                }
                Text(msg, color = color, fontSize = 12.sp)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SamvadaInk,
                unfocusedBorderColor = SamvadaChipBorder,
                cursorColor = SamvadaInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_handle_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = motto,
            onValueChange = { if (it.length <= 120) motto = it },
            label = { Text("ध्येयवाक्यम् / सुभाषितम्") },
            maxLines = 2,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SamvadaInk,
                unfocusedBorderColor = SamvadaChipBorder,
                cursorColor = SamvadaInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_motto_input")
        )

        AnimatedVisibility(visible = errorMsg != null) {
            Text(
                text = errorMsg.orEmpty(),
                color = SamvadaBadgeOrange,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                isSaving = true
                errorMsg = null
                scope.launch {
                    val result = onSubmit(normalized, displayName, motto, selectedPreset)
                    isSaving = false
                    result.onFailure { errorMsg = it.localizedMessage ?: "सुरक्षणं विफलम्।" }
                }
            },
            enabled = canSave,
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SamvadaYellow,
                contentColor = SamvadaInk,
                disabledContainerColor = SamvadaCardGray,
                disabledContentColor = SamvadaSecondaryText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("setup_submit_btn")
        ) {
            if (isSaving) {
                CircularProgressIndicator(Modifier.size(20.dp), color = SamvadaInk, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = if (isEditingExisting) "परिचयं रक्ष" else "संवादे प्रविशतु",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (onCancel != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(contentColor = SamvadaMutedText),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("प्रतिगच्छ")
            }
        }
    }
}
