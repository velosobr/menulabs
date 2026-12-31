package io.github.velosobr.menulabs.app.core.data.secret

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEYSTORE = "AndroidKeyStore"
private const val ALGORITHM = "AES/GCM/NoPadding"
private const val IV_BYTES = 12
private const val TAG_BITS = 128
private const val KEY_BITS = 256

internal class KeystoreSecretStore(context: Context, name: String) : SecretStore {

    private val alias = "session-$name"
    private val file = AtomicFile(File(context.noBackupFilesDir, alias))

    override fun read(): String? = protecting {
        val encrypted = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            return null
        }
        val key = findKey() ?: return null
        if (encrypted.size <= IV_BYTES) throw SecretStoreException("The file of the session is incomplete")
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, encrypted, 0, IV_BYTES))
        cipher.doFinal(encrypted, IV_BYTES, encrypted.size - IV_BYTES).decodeToString()
    }

    override fun write(secret: String) = protecting {
        val encrypted = try {
            encrypt(secret)
        } catch (_: GeneralSecurityException) {
            openKeystore().deleteEntry(alias)
            encrypt(secret)
        }
        val output = file.startWrite()
        try {
            output.write(encrypted)
            file.finishWrite(output)
        } catch (ex: IOException) {
            file.failWrite(output)
            throw ex
        }
    }

    override fun delete() = protecting {
        file.delete()
        openKeystore().deleteEntry(alias)
    }

    private fun encrypt(secret: String): ByteArray {
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, findKey() ?: createKey())
        return cipher.iv + cipher.doFinal(secret.encodeToByteArray())
    }

    private fun openKeystore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun findKey(): SecretKey? = openKeystore().getKey(alias, null) as SecretKey?

    private fun createKey(): SecretKey {
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val specification = KeyGenParameterSpec.Builder(alias, purposes)
            .setKeySize(KEY_BITS)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply { init(specification) }.generateKey()
    }

    private inline fun <T> protecting(action: () -> T): T = try {
        action()
    } catch (ex: IOException) {
        throw SecretStoreException("The file of the session failed", ex)
    } catch (ex: GeneralSecurityException) {
        throw SecretStoreException("The Android Keystore refused the session", ex)
    } catch (ex: ProviderException) {
        throw SecretStoreException("The Android Keystore failed", ex)
    }
}
