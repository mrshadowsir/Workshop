package com.tanu.alarm.security

import com.tanu.alarm.BuildConfig
import java.security.MessageDigest

object PasswordStore {
    private fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(("tanu-salt:" + s).toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun verify(input: String): Boolean = hash(input.trim()) == BuildConfig.PW_HASH

    fun isDefault(): Boolean = BuildConfig.PW_HASH == hash("CHANGE_ME")
}
