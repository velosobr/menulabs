package io.github.velosobr.menulabs.app.core.data.secret

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference

private const val SUCCESS = 0
private const val ITEM_NOT_FOUND = -25300

@Suppress("FunctionName", "LongParameterList")
private interface Security : Library {
    fun SecKeychainAddGenericPassword(
        keychain: Pointer?, serviceLength: Int, service: ByteArray, accountLength: Int, account: ByteArray,
        passwordLength: Int, password: ByteArray, item: PointerByReference?,
    ): Int

    fun SecKeychainFindGenericPassword(
        keychain: Pointer?, serviceLength: Int, service: ByteArray, accountLength: Int, account: ByteArray,
        passwordLength: IntByReference?, password: PointerByReference?, item: PointerByReference?,
    ): Int

    fun SecKeychainItemModifyAttributesAndData(item: Pointer, attributes: Pointer?, length: Int, data: ByteArray): Int
    fun SecKeychainItemDelete(item: Pointer): Int
    fun SecKeychainItemFreeContent(attributes: Pointer?, data: Pointer): Int
}

private interface CoreFoundation : Library {
    @Suppress("FunctionName")
    fun CFRelease(reference: Pointer)
}

private val security by lazy { Native.load("Security", Security::class.java) }
private val coreFoundation by lazy { Native.load("CoreFoundation", CoreFoundation::class.java) }

internal class KeychainSecretStore(name: String) : SecretStore {

    private val service = SECRET_LABEL.encodeToByteArray()
    private val account = name.encodeToByteArray()

    override fun read(): String? = usingSystemLibrary {
        val length = IntByReference()
        val password = PointerByReference()
        val status = security.SecKeychainFindGenericPassword(null, service.size, service, account.size, account, length, password, null)
        if (!wasFound(status)) return null
        try {
            password.value.getByteArray(0, length.value).decodeToString()
        } finally {
            security.SecKeychainItemFreeContent(null, password.value)
        }
    }

    override fun write(secret: String) = usingSystemLibrary {
        val data = secret.encodeToByteArray()
        val wasReplaced = withItem { check(security.SecKeychainItemModifyAttributesAndData(it, null, data.size, data)) }
        if (!wasReplaced) {
            check(security.SecKeychainAddGenericPassword(null, service.size, service, account.size, account, data.size, data, null))
        }
    }

    override fun delete() = usingSystemLibrary {
        withItem { check(security.SecKeychainItemDelete(it)) }
        Unit
    }

    private fun withItem(action: (Pointer) -> Unit): Boolean {
        val item = PointerByReference()
        if (!wasFound(security.SecKeychainFindGenericPassword(null, service.size, service, account.size, account, null, null, item))) return false
        try {
            action(item.value)
        } finally {
            coreFoundation.CFRelease(item.value)
        }
        return true
    }

    private fun wasFound(status: Int): Boolean {
        if (status == ITEM_NOT_FOUND) return false
        check(status)
        return true
    }

    private fun check(status: Int) {
        if (status != SUCCESS) throw SecretStoreException("The Keychain answered $status")
    }
}
