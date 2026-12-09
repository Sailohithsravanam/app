package com.example.security

import java.security.MessageDigest

object SecurityUtils {
    private const val SALT = "FinoraaxStaticSaltKey#2026"
    private const val WEB_SALT = "finoraax-salt-premium"

    fun hashPin(pin: String): String = sha256(pin + SALT)

    fun hashPinUniversal(pin: String): String = sha256(pin + WEB_SALT)

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
