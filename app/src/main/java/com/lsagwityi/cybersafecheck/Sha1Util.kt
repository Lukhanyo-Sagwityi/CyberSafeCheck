package com.lsagwityi.cybersafecheck

import java.security.MessageDigest

object Sha1Util {
    fun hash(input: String): String {
        val digest =MessageDigest.getInstance("SHA-1")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))

        return hashBytes.joinToString("") { byte ->
            "%02X".format(byte.toInt() and 0xFF)
        }
    }
}