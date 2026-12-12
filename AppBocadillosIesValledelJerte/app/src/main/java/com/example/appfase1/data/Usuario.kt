package com.example.appfase1.data

//Roles posibles de la aplicacion
object Roles {
    const val ADMIN = "admin"
    const val USUARIO = "usuario"
}

//Documento que se guarda en Firestore (coleccion "usuarios", id = uid de Firebase Auth)
//Los valores por defecto son necesarios para que Firestore pueda crear el objeto
data class Usuario(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = Roles.USUARIO
)

//Se lanza cuando el administrador ha eliminado los datos de esa cuenta
class CuentaEliminadaException : Exception()