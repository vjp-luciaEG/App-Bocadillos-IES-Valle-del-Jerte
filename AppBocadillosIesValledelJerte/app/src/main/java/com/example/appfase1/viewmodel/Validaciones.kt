package com.example.appfase1.viewmodel

import android.util.Patterns
import com.example.appfase1.R

//Cada funcion devuelve el id del mensaje de error, o null si el dato es correcto
object Validaciones {

    fun nombre(nombre: String): Int? {
        return if (nombre.isBlank()) R.string.error_nombre_vacio else null
    }

    fun email(email: String): Int? {
        return if (email.isBlank()) {
            R.string.error_email_vacio
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            R.string.error_email_formato
        } else if (!email.trim().endsWith("@educarex.es", ignoreCase = true)) {
            R.string.error_email_dominio}
        else {
            null
        }
    }

    fun password(password: String): Int? {
        return if (password.isBlank()) {
            R.string.error_password_vacio
        } else if (password.length < 6) {
            R.string.error_password_corta
        } else {
            null
        }
    }
}