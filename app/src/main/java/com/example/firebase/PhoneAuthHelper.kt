package com.example.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Normalizes a Turkish or international phone input into E.164 format (+905XXXXXXXXX).
 * Returns null if the number does not look valid.
 */
fun normalizePhoneNumber(rawInput: String): String? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return null

    // If user explicitly entered international format starting with +
    if (trimmed.startsWith("+")) {
        val digits = trimmed.substring(1).filter { it.isDigit() }
        return if (digits.length in 10..15) "+$digits" else null
    }

    val digits = trimmed.filter { it.isDigit() }
    return when {
        // 5XXXXXXXXX (10 digits, Turkish mobile)
        digits.length == 10 && digits.startsWith("5") -> "+90$digits"
        // 05XXXXXXXXX (11 digits, Turkish mobile with leading 0)
        digits.length == 11 && digits.startsWith("05") -> "+90${digits.substring(1)}"
        // 905XXXXXXXXX (12 digits, Turkish mobile with country code)
        digits.length == 12 && digits.startsWith("905") -> "+$digits"
        // 00905XXXXXXXXX (14 digits)
        digits.length == 14 && digits.startsWith("00905") -> "+${digits.substring(2)}"
        else -> null
    }
}

fun formatPhoneDisplay(e164: String): String {
    if (e164.startsWith("+90") && e164.length == 13) {
        val local = e164.substring(3)
        return "+90 ${local.substring(0, 3)} ${local.substring(3, 6)} ${local.substring(6, 8)} ${local.substring(8, 10)}"
    }
    return e164
}

fun startPhoneNumberVerification(
    context: Context,
    rawPhoneNumber: String,
    scope: CoroutineScope,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken, formattedPhone: String) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onError("Giriş penceresi başlatılamadı. Lütfen tekrar dene.")
        return
    }
    val formattedPhone = normalizePhoneNumber(rawPhoneNumber) ?: run {
        onError("Geçerli bir telefon numarası gir (örn. 5XX XXX XX XX).")
        return
    }

    val auth = Firebase.auth
    auth.setLanguageCode("tr")

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    auth.signInWithCredential(credential).await()
                    onAutoVerified()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("PhoneAuth", "Auto verification sign-in failed", e)
                    onError(mapPhoneAuthError(e))
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("PhoneAuth", "Phone verification failed", e)
            onError(mapPhoneAuthError(e))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token, formattedPhone)
        }
    }

    val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(formattedPhone)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)

    if (resendToken != null) {
        optionsBuilder.setForceResendingToken(resendToken)
    }

    PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
}

fun verifyPhoneAuthCode(
    verificationId: String,
    code: String,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val cleanCode = code.filter { it.isDigit() }
    if (cleanCode.length != 6) {
        onAuthError("Lütfen 6 haneli kodu eksiksiz gir.")
        return
    }
    val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
    scope.launch {
        try {
            Firebase.auth.signInWithCredential(credential).await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("PhoneAuth", "Code verification failed", e)
            onAuthError(mapPhoneAuthError(e))
        }
    }
}

private fun mapPhoneAuthError(e: Exception): String = when (e) {
    is FirebaseAuthInvalidCredentialsException ->
        "Numara veya girilen kod hatalı. Lütfen kontrol edip tekrar dene."
    is FirebaseTooManyRequestsException ->
        "Çok fazla deneme yapıldı. Lütfen biraz bekleyip tekrar dene."
    is FirebaseAuthMissingActivityForRecaptchaException ->
        "Doğrulama penceresi açılamadı. Lütfen tekrar dene."
    else -> e.localizedMessage?.takeIf { it.isNotBlank() }
        ?: "Telefon ile giriş sırasında bir hata oluştu."
}
