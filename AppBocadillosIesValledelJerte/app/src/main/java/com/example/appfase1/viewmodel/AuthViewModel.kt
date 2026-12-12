package com.example.appfase1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appfase1.R
import com.example.appfase1.data.CuentaEliminadaException
import com.example.appfase1.data.Roles
import com.example.appfase1.data.Usuario
import com.example.appfase1.data.UsuarioRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repositorio = UsuarioRepository()

    //Usuario con sesion iniciada (null si no hay sesion)
    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    //true mientras se comprueba si ya habia una sesion abierta al arrancar la app
    var cargandoSesion by mutableStateOf(true)
        private set

    //true mientras se espera la respuesta de Firebase (se usa para desactivar los botones)
    var cargando by mutableStateOf(false)
        private set

    //Lista de usuarios que ve el administrador
    val listaUsuarios = mutableStateListOf<Usuario>()

    init {
        //Control de sesion: Firebase recuerda la sesion, aqui se recupera el perfil
        viewModelScope.launch {
            try {
                usuarioActual = repositorio.cargarUsuarioActual()
            } catch (e: Exception) {
                usuarioActual = null
            }
            cargandoSesion = false
        }
    }

    //Ejecuta una operacion de Firebase controlando el estado "cargando" y los errores
    private fun ejecutar(
        onError: (Int) -> Unit,
        enPerfil: Boolean = false,
        operacion: suspend () -> Unit
    ) {
        viewModelScope.launch {
            cargando = true
            try {
                operacion()
            } catch (e: Exception) {
                onError(mensajeError(e, enPerfil))
            }
            cargando = false
        }
    }

    //Convierte la excepcion de Firebase en un mensaje para el usuario
    private fun mensajeError(e: Exception, enPerfil: Boolean): Int {
        return when (e) {
            is FirebaseAuthUserCollisionException -> R.string.error_email_duplicado
            is FirebaseAuthWeakPasswordException -> R.string.error_password_debil
            is FirebaseAuthInvalidCredentialsException ->
                if (enPerfil) R.string.error_password_actual else R.string.error_credenciales
            is FirebaseAuthInvalidUserException -> R.string.error_credenciales
            is CuentaEliminadaException -> R.string.error_cuenta_eliminada
            is FirebaseNetworkException -> R.string.error_red
            else -> R.string.error_generico
        }
    }

    // ---------------------------------------------------------- Registro y login

    fun registrar(
        nombre: String,
        email: String,
        password: String,
        repetirPassword: String,
        onExito: () -> Unit,
        onError: (Int) -> Unit
    ) {
        val error = Validaciones.nombre(nombre)
            ?: Validaciones.email(email)
            ?: Validaciones.password(password)
            ?: if (password != repetirPassword) R.string.error_password_no_coincide else null

        if (error != null) {
            onError(error)
            return
        }

        ejecutar(onError) {
            repositorio.registrar(nombre.trim(), email.trim(), password)
            usuarioActual = repositorio.cargarUsuarioActual()
            onExito()
        }
    }

    fun iniciarSesion(
        email: String,
        password: String,
        onExito: () -> Unit,
        onError: (Int) -> Unit
    ) {
        val error = Validaciones.email(email)
            ?: if (password.isBlank()) R.string.error_password_vacio else null

        if (error != null) {
            onError(error)
            return
        }

        ejecutar(onError) {
            usuarioActual = repositorio.iniciarSesion(email.trim(), password)
            onExito()
        }
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
        usuarioActual = null
        listaUsuarios.clear()
    }

    // ---------------------------------------------------------- Perfil

    fun actualizarNombre(nombre: String, onExito: () -> Unit, onError: (Int) -> Unit) {
        val error = Validaciones.nombre(nombre)
        if (error != null) {
            onError(error)
            return
        }

        ejecutar(onError) {
            val usuario = usuarioActual ?: return@ejecutar
            repositorio.actualizarNombre(usuario.uid, nombre.trim())
            usuarioActual = usuario.copy(nombre = nombre.trim())
            onExito()
        }
    }

    fun cambiarPassword(
        passwordActual: String,
        passwordNueva: String,
        repetirPassword: String,
        onExito: () -> Unit,
        onError: (Int) -> Unit
    ) {
        val error = (if (passwordActual.isBlank()) R.string.error_password_vacio else null)
            ?: Validaciones.password(passwordNueva)
            ?: if (passwordNueva != repetirPassword) R.string.error_password_no_coincide else null

        if (error != null) {
            onError(error)
            return
        }

        ejecutar(onError, enPerfil = true) {
            repositorio.cambiarPassword(passwordActual, passwordNueva)
            onExito()
        }
    }

    // ---------------------------------------------------------- Administracion

    fun cargarUsuarios(onError: (Int) -> Unit) {
        if (usuarioActual?.rol != Roles.ADMIN) {
            onError(R.string.sin_permisos)
            return
        }

        ejecutar(onError) {
            val usuarios = repositorio.obtenerUsuarios()
            listaUsuarios.clear()
            listaUsuarios.addAll(usuarios.sortedBy { it.nombre.lowercase() })
        }
    }

    fun eliminarUsuario(uid: String, onExito: () -> Unit, onError: (Int) -> Unit) {
        if (usuarioActual?.rol != Roles.ADMIN) {
            onError(R.string.sin_permisos)
            return
        }
        //Bloqueo para evitar el autoborrado
        if (uid == usuarioActual?.uid) {
            onError(R.string.error_autoborrado)
            return
        }

        ejecutar(onError) {
            repositorio.eliminarUsuario(uid)
            listaUsuarios.removeAll { it.uid == uid }
            onExito()
        }
    }
}