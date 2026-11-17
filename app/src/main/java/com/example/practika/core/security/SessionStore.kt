package com.example.practika.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val Context.sessionDataStore by preferencesDataStore("practika_session", corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() })

/** Keeps the login token encrypted with the Android Keystore. */
class SessionStore(private val context: Context) {
    private val ordinaryKey = stringPreferencesKey("encrypted_token")
    private val mutex = Mutex()
    private val current = MutableStateFlow<String?>(null)
    val token = current.asStateFlow()

    private fun key(): SecretKey {
        val alias = "practika_token"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            .apply { init(spec.build()) }.generateKey()
    }

    private fun encrypt(cipher: Cipher, value: String) = Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" +
        Base64.encodeToString(cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    private fun decrypt(cipher: Cipher, value: String) = cipher.doFinal(Base64.decode(value.substringAfter(':'), Base64.NO_WRAP)).toString(Charsets.UTF_8)
    private fun decryptCipher(value: String) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        require(':' in value)
        init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, Base64.decode(value.substringBefore(':'), Base64.NO_WRAP)))
    }

    suspend fun restore() = withContext(Dispatchers.IO) { mutex.withLock {
        val value = context.sessionDataStore.data.first()[ordinaryKey]
        // Drop retired session preferences. Previously protected sessions sign in again.
        context.sessionDataStore.edit { preferences ->
            preferences.asMap().keys.filter { it != ordinaryKey }.forEach { preferences.remove(it) }
        }
        current.value = if (value == null) null else try { decrypt(decryptCipher(value), value) }
            catch (_: java.security.GeneralSecurityException) { context.sessionDataStore.edit { it.remove(ordinaryKey) }; null }
            catch (_: IllegalArgumentException) { context.sessionDataStore.edit { it.remove(ordinaryKey) }; null }
    } }

    suspend fun save(value: String) = withContext(Dispatchers.IO) { mutex.withLock {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key()) }
        context.sessionDataStore.edit { it.clear(); it[ordinaryKey] = encrypt(cipher, value) }
        current.value = value
    } }

    suspend fun clear(expected: String? = null) = withContext(Dispatchers.IO) { mutex.withLock {
        if (expected != null && current.value != expected) return@withLock
        context.sessionDataStore.edit { it.clear() }
        current.value = null
    } }
}
