package com.shefo511.iosweather.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.SecretKeyFactory

/** PIN verifier protected by an Android Keystore AES-GCM key. The PIN is never persisted. */
class PinVault(private val prefs: android.content.SharedPreferences) {
    companion object {
        private const val ALIAS = "ios_weather_pin_verifier_v1"
        private const val ITERATIONS = 210_000
    }
    fun isConfigured() = prefs.contains("pin_ciphertext")

    fun setPin(pin: CharArray) {
        require(pin.size in 4..8)
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val derived = derive(pin, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(derived)
        prefs.edit().putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("pin_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("pin_ciphertext", Base64.encodeToString(encrypted, Base64.NO_WRAP)).apply()
        derived.fill(0); pin.fill('\u0000')
    }

    fun verify(pin: CharArray): Boolean = try {
        if (!isConfigured()) false else {
            val salt = Base64.decode(prefs.getString("pin_salt", "")!!, Base64.NO_WRAP)
            val iv = Base64.decode(prefs.getString("pin_iv", "")!!, Base64.NO_WRAP)
            val encrypted = Base64.decode(prefs.getString("pin_ciphertext", "")!!, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            val expected = cipher.doFinal(encrypted)
            val actual = derive(pin, salt)
            val result = java.security.MessageDigest.isEqual(expected, actual)
            expected.fill(0); actual.fill(0); pin.fill('\u0000')
            result
        }
    } catch (_: Exception) { pin.fill('\u0000'); false }

    private fun derive(pin: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin, salt, ITERATIONS, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }

    /** Verification with lockout; blocking, call off the main thread. */
    fun tryPin(prefs: android.content.SharedPreferences, pin: String): Boolean {
        if (System.currentTimeMillis() < prefs.getLong("until", 0)) return false
        val ok = verify(pin.toCharArray())
        val fails = if (ok) 0 else prefs.getInt("fails", 0) + 1
        prefs.edit().putInt("fails", fails)
            .putLong("until", System.currentTimeMillis() + Throttle.delayMs(fails)).apply()
        return ok
    }
}
