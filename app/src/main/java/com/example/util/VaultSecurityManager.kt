package com.example.util

import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.fragment.app.FragmentActivity
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.security.SecureRandom

data class VaultSecurityState(
    val isLockEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val passwordHint: String = "",
    val recoveryEmail: String? = null
)

enum class BiometricAvailability {
    AVAILABLE,
    NOT_ENROLLED,
    UNAVAILABLE
}

/**
 * Manages Digital Vault password security (salted SHA-256 hash), password hint,
 * native Android BiometricPrompt authentication, and account-gated Google email recovery.
 */
object VaultSecurityManager {
    private const val PREFS_NAME = "hawiyati_vault_security_prefs"
    private const val KEY_LOCK_ENABLED = "vault_lock_enabled"
    private const val KEY_PASSWORD_HASH = "vault_password_hash"
    private const val KEY_PASSWORD_SALT = "vault_password_salt"
    private const val KEY_PASSWORD_HINT = "vault_password_hint"
    private const val KEY_BIOMETRIC_ENABLED = "vault_biometric_enabled"
    private const val KEY_RECOVERY_EMAIL = "vault_recovery_email"

    fun loadState(context: Context): VaultSecurityState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasHash = !prefs.getString(KEY_PASSWORD_HASH, null).isNullOrBlank()
        val enabled = prefs.getBoolean(KEY_LOCK_ENABLED, false) && hasHash
        return VaultSecurityState(
            isLockEnabled = enabled,
            isBiometricEnabled = enabled && prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false),
            passwordHint = prefs.getString(KEY_PASSWORD_HINT, "") ?: "",
            recoveryEmail = prefs.getString(KEY_RECOVERY_EMAIL, null)
        )
    }

    fun setVaultPassword(
        context: Context,
        password: String,
        hint: String,
        biometricEnabled: Boolean,
        recoveryEmail: String?
    ): VaultSecurityState {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hashBytes = sha256Salted(password, saltBytes)
        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hashBytes, Base64.NO_WRAP)
        val cleanHint = hint.trim()

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_LOCK_ENABLED, true)
            .putString(KEY_PASSWORD_SALT, saltB64)
            .putString(KEY_PASSWORD_HASH, hashB64)
            .putString(KEY_PASSWORD_HINT, cleanHint)
            .putBoolean(KEY_BIOMETRIC_ENABLED, biometricEnabled)
            .putString(KEY_RECOVERY_EMAIL, recoveryEmail)
            .apply()

        return loadState(context)
    }

    fun verifyPassword(context: Context, candidate: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saltB64 = prefs.getString(KEY_PASSWORD_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_PASSWORD_HASH, null) ?: return false
        val saltBytes = runCatching { Base64.decode(saltB64, Base64.NO_WRAP) }.getOrNull() ?: return false
        val storedHash = runCatching { Base64.decode(hashB64, Base64.NO_WRAP) }.getOrNull() ?: return false
        val computedHash = sha256Salted(candidate, saltBytes)
        return MessageDigest.isEqual(storedHash, computedHash)
    }

    fun updateBiometricEnabled(context: Context, enabled: Boolean): VaultSecurityState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
            .apply()
        return loadState(context)
    }

    fun updatePasswordHint(context: Context, hint: String): VaultSecurityState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_PASSWORD_HINT, hint.trim())
            .apply()
        return loadState(context)
    }

    fun updateRecoveryEmail(context: Context, email: String?): VaultSecurityState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_RECOVERY_EMAIL, email)
            .apply()
        return loadState(context)
    }

    fun disableVaultLock(context: Context): VaultSecurityState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_LOCK_ENABLED, false)
            .remove(KEY_PASSWORD_HASH)
            .remove(KEY_PASSWORD_SALT)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .apply()
        return loadState(context)
    }

    private fun sha256Salted(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }

    fun checkBiometricAvailability(context: Context): BiometricAvailability {
        val manager = BiometricManager.from(context)
        val result = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        return when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NOT_ENROLLED
            else -> BiometricAvailability.UNAVAILABLE
        }
    }

    fun launchVaultBiometricPrompt(
        activity: FragmentActivity,
        title: String = "فتح الحافظة الرقمية",
        subtitle: String = "استخدم بصمة الإصبع أو المقاييس الحيوية للوصول إلى مستمسكاتك",
        onSuccess: () -> Unit,
        onError: (String?) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                    errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                    errorCode == BiometricPrompt.ERROR_CANCELED
                ) {
                    onError(null)
                } else {
                    onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                // Let the system prompt allow retries without closing
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .setNegativeButtonText("استخدام كلمة المرور")
            .build()

        runCatching {
            prompt.authenticate(promptInfo)
        }.onFailure { err ->
            Log.e("VaultSecurity", "BiometricPrompt failed to start", err)
            onError("تعذّر تشغيل مستشعر البصمة حالياً، يرجى إدخال كلمة المرور")
        }
    }

    /**
     * Account-gated email recovery verification:
     * 1. Dispatches a real Firebase Auth security email to the linked account email when enabled.
     * 2. Re-authenticates live ownership of that exact Google account email via Credential Manager
     *    so nobody else holding the phone can reset the vault password.
     */
    suspend fun verifyLinkedAccountAndSendRecoveryEmail(
        activityContext: Context,
        credentialManager: CredentialManager,
        clientId: String,
        expectedEmail: String
    ): Result<String> {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            ?: return Result.failure(IllegalStateException("يرجى ربط حساب Google أولاً لتفعيل هذه الميزة"))

        // Dispatch real Firebase Auth email notice if supported for this account
        val emailSent = runCatching {
            Firebase.auth.sendPasswordResetEmail(expectedEmail).await()
            true
        }.getOrDefault(false)

        // Require live Google Account ownership verification matching the linked account email
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val verifiedEmail = googleCred.id
                if (!verifiedEmail.equals(expectedEmail, ignoreCase = true)) {
                    return Result.failure(
                        IllegalArgumentException("البريد المختار ($verifiedEmail) لا يطابق الحساب المربوط بالحافظة ($expectedEmail)")
                    )
                }
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                currentUser.reauthenticate(firebaseCred).await()
                val msg = if (emailSent) {
                    "تم إرسال رسالة التحقق إلى $expectedEmail وتأكيد ملكية بريدك بنجاح — يمكنك الآن تعيين كلمة مرور جديدة."
                } else {
                    "تم تأكيد ملكية بريدك الإلكتروني المربوط ($expectedEmail) عبر مصادقة Google الآمنة — يمكنك الآن تعيين كلمة مرور جديدة."
                }
                Result.success(msg)
            } else {
                Result.failure(IllegalStateException("تعذّر التحقق من بيانات حساب Google"))
            }
        } catch (_: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("تم إلغاء التحقق من البريد الإلكتروني"))
        } catch (e: GetCredentialException) {
            Log.e("VaultSecurity", "Re-auth failed", e)
            Result.failure(IllegalStateException("تعذّر التحقق من حساب Google: تأكد من الاتصال بالإنترنت"))
        } catch (e: Exception) {
            Log.e("VaultSecurity", "Email recovery verification error", e)
            Result.failure(IllegalStateException("فشل تأكيد الهوية عبر البريد الإلكتروني: ${e.localizedMessage ?: ""}"))
        }
    }
}

fun Context.findFragmentActivity(): FragmentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is FragmentActivity) return current
        current = current.baseContext
    }
    return current as? FragmentActivity
}
