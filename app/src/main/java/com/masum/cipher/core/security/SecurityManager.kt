package com.masum.cipher.core.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

class DatabaseKeyUnavailableException :
    IllegalStateException("The stored database key can no longer be decrypted")

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val keystoreManager: KeystoreManager
) {

    private val passphraseLock = Any()

    private fun getStandardSharedPreferences(): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    fun getDatabasePassphrase(): ByteArray = synchronized(passphraseLock) {
        val sharedPrefs = getStandardSharedPreferences()
        val encryptedPassphraseHex = sharedPrefs.getString(KEY_DB_PASSPHRASE_V2, null)

        if (encryptedPassphraseHex != null) {
            val decryptedBase64 = keystoreManager.decrypt(encryptedPassphraseHex)
                ?: throw DatabaseKeyUnavailableException()
            return@synchronized decodePassphrase(decryptedBase64)
        }

        generateAndSaveNewPassphrase(sharedPrefs)
    }

    fun isDatabaseKeyUnavailable(): Boolean {
        val encryptedPassphraseHex = getStandardSharedPreferences()
            .getString(KEY_DB_PASSPHRASE_V2, null) ?: return false
        return keystoreManager.decrypt(encryptedPassphraseHex) == null
    }

    fun discardDatabaseKey() {
        getStandardSharedPreferences().edit { remove(KEY_DB_PASSPHRASE_V2) }
    }

    private fun generateAndSaveNewPassphrase(sharedPrefs: SharedPreferences): ByteArray {
        val newPassphrase = generateRandomPassphrase()
        val base64Passphrase = encodePassphrase(newPassphrase)
        
        val encryptedHex = keystoreManager.encrypt(base64Passphrase)
        
        sharedPrefs.edit {
            putString(KEY_DB_PASSPHRASE_V2, encryptedHex)
        }
            
        return newPassphrase
    }

    private fun generateRandomPassphrase(): ByteArray {
        val random = SecureRandom()
        val bytes = ByteArray(64)
        random.nextBytes(bytes)
        return bytes
    }

    private fun encodePassphrase(passphrase: ByteArray): String {
        return Base64.encodeToString(passphrase, Base64.DEFAULT)
    }

    private fun decodePassphrase(encoded: String): ByteArray {
        return Base64.decode(encoded, Base64.DEFAULT)
    }

    companion object {
        private const val PREFS_NAME = "cipher_spend_standard_prefs"
        private const val KEY_DB_PASSPHRASE_V2 = "db_passphrase_keystore_v2"
    }
}