package com.example.appfase1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appfase1.R
import com.example.appfase1.ui.mostrarToast
import com.example.appfase1.viewmodel.AuthViewModel

@Composable
fun PerfilScreen(viewModel: AuthViewModel) {
    val context = LocalContext.current
    val usuario = viewModel.usuarioActual

    var nombre by rememberSaveable { mutableStateOf(usuario?.nombre ?: "") }
    var passwordActual by rememberSaveable { mutableStateOf("") }
    var passwordNueva by rememberSaveable { mutableStateOf("") }
    var repetirPassword by rememberSaveable { mutableStateOf("") }

    //Column principal de la pantalla
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.perfil_datos),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        //El email no se puede modificar
        OutlinedTextField(
            value = usuario?.email ?: "",
            onValueChange = { },
            label = { Text(stringResource(R.string.label_email)) },
            enabled = false,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(R.string.label_nombre)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.actualizarNombre(
                    nombre = nombre,
                    onExito = { mostrarToast(context, R.string.msg_nombre_actualizado) },
                    onError = { mensaje -> mostrarToast(context, mensaje) }
                )
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.guardar_cambios).uppercase())
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.cambiar_password_titulo),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = passwordActual,
            onValueChange = { passwordActual = it },
            label = { Text(stringResource(R.string.password_actual)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = passwordNueva,
            onValueChange = { passwordNueva = it },
            label = { Text(stringResource(R.string.password_nueva)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = repetirPassword,
            onValueChange = { repetirPassword = it },
            label = { Text(stringResource(R.string.label_repetir_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.cambiarPassword(
                    passwordActual = passwordActual,
                    passwordNueva = passwordNueva,
                    repetirPassword = repetirPassword,
                    onExito = {
                        //Se vacian las cajas tras cambiar la contraseña
                        passwordActual = ""
                        passwordNueva = ""
                        repetirPassword = ""
                        mostrarToast(context, R.string.msg_password_actualizada)
                    },
                    onError = { mensaje -> mostrarToast(context, mensaje) }
                )
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.boton_cambiar_password).uppercase())
        }
    }
}