package com.evmap.mobileapp.core.data.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Szyfruje lokalny zapis sesji przy pomocy klucza z Android Keystore. */
internal class SessionStorage(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "evmap-session"))

    /**
     * Odczytuje plik sesji z katalogu wyłączonego z kopii zapasowych i odszyfrowuje jego treść kluczem Android
     * Keystore.
     *
     * @return treść sesji albo null, gdy plik nie istnieje.
     */
    fun read(): String? {
        val contents = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            return null
        }
        require(contents.size > IV_SIZE)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keyStore().getKey(KEY_ALIAS, null) as SecretKey,
            GCMParameterSpec(128, contents, 0, IV_SIZE))
        return cipher.doFinal(contents, IV_SIZE, contents.size - IV_SIZE).decodeToString()
    }

    /**
     * Szyfruje dane sesji kluczem Android Keystore i zapisuje je atomowo w pliku.
     *
     * @param value tekstowa reprezentacja sesji przeznaczona do zaszyfrowania.
     */
    fun write(value: String) {
        val key = keyStore().getKey(KEY_ALIAS, null) as? SecretKey ?: KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            .apply {
                init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build())
            }.generateKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        check(cipher.iv.size == IV_SIZE)
        val encrypted = cipher.iv + cipher.doFinal(value.encodeToByteArray())
        val output = file.startWrite()
        try {
            output.write(encrypted)
            file.finishWrite(output)
        } catch (error: Exception) {
            file.failWrite(output)
            throw error
        }
    }

    /** Usuwa plik sesji oraz przypisany mu klucz Android Keystore. */
    fun clear() {
        file.delete()
        val keys = keyStore()
        if (keys.containsAlias(KEY_ALIAS)) keys.deleteEntry(KEY_ALIAS)
    }

    /** Otwiera magazyn kluczy Androida używany przy szyfrowaniu sesji. */
    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    /** Definiuje alias klucza, transformację i rozmiar wektora inicjującego dla szyfrowania sesji. */
    private companion object {
        const val KEY_ALIAS = "evmap-session"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
    }
}
