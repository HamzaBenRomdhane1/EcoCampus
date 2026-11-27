package com.example.espritapplication.data.local

import java.security.MessageDigest

object PasswordHasher {
    private const val SALT = "EcoCampusEspritSalt2025!"

    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val saltedPassword = password + SALT
        val hashBytes = digest.digest(saltedPassword.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val hashOfInput = hashPassword(password)
        return hashOfInput.equals(storedHash, ignoreCase = true)
    }
}
