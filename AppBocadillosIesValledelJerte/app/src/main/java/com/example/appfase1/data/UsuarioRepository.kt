package com.example.appfase1.data

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UsuarioRepository {
    private val auth = FirebaseAuth.getInstance()
    private val coleccion = FirebaseFirestore.getInstance().collection("usuarios")

    //Crea la cuenta en Authentication (la contraseña la cifra Firebase) y guarda el perfil en Firestore
    suspend fun registrar(nombre: String, email: String, password: String) {
        val resultado = auth.createUserWithEmailAndPassword(email, password).await()
        val usuarioFirebase = resultado.user!!
        val usuario = Usuario(usuarioFirebase.uid, nombre, email, Roles.USUARIO)

        try {
            coleccion.document(usuarioFirebase.uid).set(usuario).await()
        } catch (e: Exception) {
            //Si falla el guardado se borra la cuenta para no dejar una cuenta sin perfil
            usuarioFirebase.delete().await()
            throw e
        }
    }

    //Inicia sesion y devuelve el perfil del usuario
    suspend fun iniciarSesion(email: String, password: String): Usuario {
        val resultado = auth.signInWithEmailAndPassword(email, password).await()
        val usuarioFirebase = resultado.user!!

        val usuario = coleccion.document(usuarioFirebase.uid).get().await()
            .toObject(Usuario::class.java)

        if (usuario == null) {
            //El administrador elimino a este usuario: se libera la cuenta y se impide el acceso
            try {
                usuarioFirebase.delete().await()
            } catch (e: Exception) {
                auth.signOut()
            }
            throw CuentaEliminadaException()
        }
        return usuario
    }

    //Devuelve el perfil del usuario con sesion abierta (null si no hay sesion o fue eliminado)
    suspend fun cargarUsuarioActual(): Usuario? {
        val usuarioFirebase = auth.currentUser ?: return null

        val usuario = coleccion.document(usuarioFirebase.uid).get().await()
            .toObject(Usuario::class.java)

        if (usuario == null) {
            try {
                usuarioFirebase.delete().await()
            } catch (e: Exception) {
                auth.signOut()
            }
        }
        return usuario
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun actualizarNombre(uid: String, nombre: String) {
        coleccion.document(uid).update("nombre", nombre).await()
    }

    //Para cambiar la contraseña Firebase exige confirmar la actual (reautenticacion)
    suspend fun cambiarPassword(passwordActual: String, passwordNueva: String) {
        val usuarioFirebase = auth.currentUser!!
        val credencial = EmailAuthProvider.getCredential(usuarioFirebase.email!!, passwordActual)
        usuarioFirebase.reauthenticate(credencial).await()
        usuarioFirebase.updatePassword(passwordNueva).await()
    }

    //Solo para administradores (las reglas de Firestore lo comprueban tambien en el servidor)
    suspend fun obtenerUsuarios(): List<Usuario> {
        return coleccion.get().await().documents.mapNotNull { it.toObject(Usuario::class.java) }
    }

    suspend fun eliminarUsuario(uid: String) {
        coleccion.document(uid).delete().await()
    }
}