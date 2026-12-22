package com.example.f1merch.data.util

import java.security.MessageDigest

object HashPassword {
    fun hash(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    fun verificar(passwordIngresada: String, hashGuardado: String): Boolean {
        return hash(passwordIngresada) == hashGuardado
    }
}