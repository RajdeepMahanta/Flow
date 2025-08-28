package com.rajdeep.flow.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility for performing encryption and decryption.
 *
 * IMPORTANT: This implementation uses a hardcoded secret key and IV.
 * This is NOT secure for production applications. For real-world scenarios,
 * use the Android Keystore system to manage cryptographic keys securely.
 */
@Singleton
class CryptoUtils @Inject constructor() {

    // IMPORTANT: Replace with a securely generated and stored key and IV in a real app.
    // The key should be 16, 24, or 32 bytes for AES-128, AES-192, or AES-256 respectively.
    private val secretKey = "your-32-byte-secret-key-here!!!" // Example for AES-256
    private val iv = "your-16-byte-iv-here!!" // Example for AES (16 bytes for CBC mode)

    private val algorithm = "AES/CBC/PKCS7Padding" // Using CBC with PKCS7Padding
    private val keySpec = SecretKeySpec(secretKey.toByteArray(Charsets.UTF_8), "AES")
    private val ivSpec = IvParameterSpec(iv.toByteArray(Charsets.UTF_8))

    /**
     * Encrypts the given plaintext string.
     *
     * @param plainText The string to encrypt.
     * @return The Base64 encoded encrypted string, or null if encryption fails.
     */
    fun encrypt(plainText: String): String? {
        return try {
            val cipher = Cipher.getInstance(algorithm)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            // In a real app, log this error appropriately
            e.printStackTrace()
            null
        }
    }

    /**
     * Decrypts the given Base64 encoded encrypted string.
     *
     * @param encryptedText The Base64 encoded string to decrypt.
     * @return The decrypted plaintext string, or null if decryption fails.
     */
    fun decrypt(encryptedText: String): String? {
        return try {
            val cipher = Cipher.getInstance(algorithm)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val decodedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            // In a real app, log this error appropriately
            e.printStackTrace()
            null
        }
    }
}