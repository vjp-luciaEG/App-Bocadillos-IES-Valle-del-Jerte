package com.example.appfase1.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.appfase1.data.Roles
import com.example.appfase1.ui.screens.AdminScreen
import com.example.appfase1.ui.screens.InicioScreen
import com.example.appfase1.ui.screens.LoginScreen
import com.example.appfase1.ui.screens.PerfilScreen
import com.example.appfase1.ui.screens.RegistroScreen
import com.example.appfase1.ui.screens.SinPermisosScreen
import com.example.appfase1.viewmodel.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: AuthViewModel,
    sesionIniciada: Boolean, //true si al abrir la app ya habia una sesion abierta
    modifier: Modifier = Modifier
) {
    //Pantallas de la app (se reutilizan en los dos NavHost de abajo)
    val pantallas: NavGraphBuilder.() -> Unit = {

        //Comportamiento de la pantalla "LoginRoute"
        composable<LoginRoute> {
            LoginScreen(
                viewModel = viewModel,
                onLoginCorrecto = {
                    navController.navigate(InicioRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onIrARegistro = { navController.navigate(RegistroRoute) }
            )
        }

        //Comportamiento de la pantalla "RegistroRoute"
        composable<RegistroRoute> {
            RegistroScreen(
                viewModel = viewModel,
                onRegistroCorrecto = {
                    navController.navigate(InicioRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        //Comportamiento de la pantalla "InicioRoute"
        composable<InicioRoute> {
            InicioScreen(usuario = viewModel.usuarioActual)
        }

        //Comportamiento de la pantalla "PerfilRoute"
        composable<PerfilRoute> {
            PerfilScreen(viewModel = viewModel)
        }

        //Comportamiento de la pantalla "AdminRoute": solo si el usuario es administrador
        composable<AdminRoute> {
            if (viewModel.usuarioActual?.rol == Roles.ADMIN) {
                AdminScreen(viewModel = viewModel)
            } else {
                SinPermisosScreen()
            }
        }
    }

    //Grafo de navegación: si ya hay sesión se empieza en Inicio, si no, en Login
    if (sesionIniciada) {
        NavHost(
            navController = navController,
            startDestination = InicioRoute,
            modifier = modifier,
            builder = pantallas
        )
    } else {
        NavHost(
            navController = navController,
            startDestination = LoginRoute,
            modifier = modifier,
            builder = pantallas
        )
    }
}