package com.pureguard.blocker.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PassphraseHasher @Inject constructor() {
    private val random = SecureRandom()

    fun generateSaltHex(bytes: Int = 16): String = ByteArray(bytes).also { random.nextBytes(it) }.toHex()

    fun hash(passphrase: String, saltHex: String): String {
        val spec = PBEKeySpec(passphrase.toCharArray(), saltHex.hexToBytes(), 120_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.toHex()
    }

    fun verify(candidate: String, saltHex: String?, expectedHashHex: String?): Boolean {
        if (saltHex.isNullOrBlank() || expectedHashHex.isNullOrBlank()) return false
        return MessageDigest.isEqual(hash(candidate, saltHex).hexToBytes(), expectedHashHex.hexToBytes())
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
