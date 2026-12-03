package com.example.proyectointegrador.data

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Cifrado de contraseñas con PBKDF2 y una sal aleatoria por usuario (RNF01)
object Cifrado {
    private const val ITERACIONES = 10000
    private const val LARGO = 256

    fun nuevaSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hash(contrasena: String, sal: String): String {
        val spec = PBEKeySpec(contrasena.toCharArray(), Base64.decode(sal, Base64.NO_WRAP), ITERACIONES, LARGO)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
