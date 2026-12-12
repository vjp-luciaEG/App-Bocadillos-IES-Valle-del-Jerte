package com.example.appfase1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appfase1.data.Roles
import com.example.appfase1.ui.navigation.AdminRoute
import com.example.appfase1.ui.navigation.InicioRoute
import com.example.appfase1.ui.navigation.LoginRoute
import com.example.appfase1.ui.navigation.NavGraph
import com.example.appfase1.ui.navigation.PerfilRoute
import com.example.appfase1.viewmodel.AuthViewModel
import com.example.appfase1.ui.theme.AppBocadillosIesValledelJerteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppBocadillosIesValledelJerteTheme {
                AppPrincipal()
            }
        }
    }
}

@Composable
fun AppPrincipal(viewModel: AuthViewModel = viewModel()) {
    //Mientras se comprueba si ya habia una sesion abierta se muestra un indicador de carga
    if (viewModel.cargandoSesion) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        ContenidoApp(viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoApp(viewModel: AuthViewModel) {
    //Creamos el control de navegación
    val navController = rememberNavController()

    //Si al abrir la app ya hay sesión iniciada se empieza en "Inicio"
    val sesionIniciada = remember { viewModel.usuarioActual != null }

    //Se obtiene el destino actual de la navegación
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    //Se comprueba en qué pantalla estamos
    val isInicio = navBackStackEntry.value
        ?.destination
        ?.hasRoute<InicioRoute>() == true
    val isPerfil = navBackStackEntry.value
        ?.destination
        ?.hasRoute<PerfilRoute>() == true
    val isAdmin = navBackStackEntry.value
        ?.destination
        ?.hasRoute<AdminRoute>() == true

    //Las barras solo se muestran con la sesión iniciada (no en Login ni Registro)
    val mostrarBarras = isInicio || isPerfil || isAdmin

    //Solo los administradores ven la opción de administración
    val esAdministrador = viewModel.usuarioActual?.rol == Roles.ADMIN

    //Scaffold que contiene las barras y el NavGraph
    Scaffold(
        topBar = {
            if (mostrarBarras) {
                TopAppBar(
                    //Título de la barra superior (cambia según la pantalla)
                    title = {
                        Text(
                            if (isInicio) {
                                stringResource(R.string.inicio_text)
                            } else if (isPerfil) {
                                stringResource(R.string.perfil_text)
                            } else {
                                stringResource(R.string.admin_text)
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    //Icono para cerrar sesión
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.cerrarSesion()
                                navController.navigate(LoginRoute) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.cerrar_sesion_desc)
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (mostrarBarras) {
                NavigationBar {
                    NavigationBarItem(
                        selected = isInicio,
                        onClick = {
                            navController.navigate(InicioRoute) { launchSingleTop = true }
                        },
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = stringResource(R.string.inicio_text)
                            )
                        },
                        label = { Text(stringResource(R.string.inicio_text)) }
                    )

                    NavigationBarItem(
                        selected = isPerfil,
                        onClick = {
                            navController.navigate(PerfilRoute) { launchSingleTop = true }
                        },
                        icon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = stringResource(R.string.perfil_text)
                            )
                        },
                        label = { Text(stringResource(R.string.perfil_text)) }
                    )

                    //Opción solo visible para administradores
                    if (esAdministrador) {
                        NavigationBarItem(
                            selected = isAdmin,
                            onClick = {
                                navController.navigate(AdminRoute) { launchSingleTop = true }
                            },
                            icon = {
                                Icon(
                                    Icons.Default.AdminPanelSettings,
                                    contentDescription = stringResource(R.string.admin_text)
                                )
                            },
                            label = { Text(stringResource(R.string.admin_text)) }
                        )
                    }
                }
            }
        }
        //Contenido del Scaffold
    ) { paddingValues ->

        NavGraph(
            navController = navController,
            viewModel = viewModel,
            sesionIniciada = sesionIniciada,
            modifier = Modifier.padding(paddingValues)
        )
    }
}