package com.example.appfase1.ui

import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes

//Muestra un Toast con un mensaje de strings.xml
fun mostrarToast(context: Context, @StringRes mensaje: Int) {
    Toast.makeText(context, context.getString(mensaje), Toast.LENGTH_SHORT).show()
}