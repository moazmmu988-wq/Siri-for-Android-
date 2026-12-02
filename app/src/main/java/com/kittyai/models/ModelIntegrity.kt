package com.kittyai.models

import java.io.File
import java.security.MessageDigest

object ModelIntegrity {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count <= 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun matches(file: File, expectedSha256: String?): Boolean {
        if (!file.isFile || file.length() <= 0) return false
        if (expectedSha256.isNullOrBlank()) return true
        return sha256(file).equals(expectedSha256.trim(), ignoreCase = true)
    }
}
