package com.example.appfase1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appfase1.R
import com.example.appfase1.data.Roles
import com.example.appfase1.data.Usuario
import com.example.appfase1.ui.mostrarToast
import com.example.appfase1.viewmodel.AuthViewModel

@Composable
fun AdminScreen(viewModel: AuthViewModel) {
    val context = LocalContext.current

    //Usuario que el administrador quiere eliminar (null = ningun dialogo abierto)
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }

    //Al abrir la pantalla se carga el listado actualizado
    LaunchedEffect(Unit) {
        viewModel.cargarUsuarios(onError = { mensaje -> mostrarToast(context, mensaje) })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.admin_titulo),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        //Listado de usuarios
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.listaUsuarios) { usuario ->
                val esMiCuenta = usuario.uid == viewModel.usuarioActual?.uid

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (esMiCuenta) {
                                    usuario.nombre + " " + stringResource(R.string.tu_cuenta)
                                } else {
                                    usuario.nombre
                                },
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = usuario.email, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = stringResource(
                                    R.string.rol_etiqueta,
                                    if (usuario.rol == Roles.ADMIN) {
                                        stringResource(R.string.rol_admin)
                                    } else {
                                        stringResource(R.string.rol_usuario)
                                    }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        //El administrador no puede eliminarse a si mismo (no se muestra el boton)
                        if (!esMiCuenta) {
                            IconButton(onClick = { usuarioAEliminar = usuario }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.eliminar_desc),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    //Dialogo de confirmacion antes de eliminar
    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text(stringResource(R.string.dialogo_titulo)) },
            text = { Text(stringResource(R.string.dialogo_texto, usuario.nombre)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarUsuario(
                        uid = usuario.uid,
                        onExito = { mostrarToast(context, R.string.msg_usuario_eliminado) },
                        onError = { mensaje -> mostrarToast(context, mensaje) }
                    )
                    usuarioAEliminar = null
                }) {
                    Text(stringResource(R.string.confirmar_eliminar))
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        )
    }
}