package com.example.tiotecpreventivo.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tiotecpreventivo.ui.screens.ConsejosScreen
import com.example.tiotecpreventivo.ui.screens.DispositivoScreen
import com.example.tiotecpreventivo.ui.screens.EvaluacionScreen
import com.example.tiotecpreventivo.ui.screens.HistorialScreen
import com.example.tiotecpreventivo.ui.screens.InicioScreen
import com.example.tiotecpreventivo.ui.screens.PerfilScreen
import com.example.tiotecpreventivo.ui.screens.PlanScreen
import com.example.tiotecpreventivo.ui.screens.ResultadoScreen
import com.example.tiotecpreventivo.viewmodel.DispositivoViewModel
import com.example.tiotecpreventivo.viewmodel.ConsejosViewModel
import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel
import com.example.tiotecpreventivo.viewmodel.HistorialViewModel
import com.example.tiotecpreventivo.viewmodel.PerfilViewModel
import com.example.tiotecpreventivo.viewmodel.PlanViewModel

@Composable
fun AppNavigation(
    perfilViewModel: PerfilViewModel,
    dispositivoViewModel: DispositivoViewModel,
    evaluacionViewModel: EvaluacionViewModel,
    planViewModel: PlanViewModel,
    historialViewModel: HistorialViewModel,
    consejosViewModel: ConsejosViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {
        composable("inicio") {
            InicioScreen(
                onComenzar = {
                    navController.navigate("perfil")
                },
                onVerPlan = {
                    navController.navigate("plan")
                },
                onVerHistorial = {
                    navController.navigate("historial")
                },
                onVerConsejos = {
                    navController.navigate("consejos")
                }
            )
        }

        composable("consejos") {
            ConsejosScreen(
                viewModel = consejosViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable("perfil") {
            PerfilScreen(
                viewModel = perfilViewModel,
                onContinuar = {
                    navController.navigate("dispositivo")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("dispositivo") {
            DispositivoScreen(
                viewModel = dispositivoViewModel,
                onContinuar = {
                    navController.navigate("evaluacion")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("evaluacion") {
            EvaluacionScreen(
                viewModel = evaluacionViewModel,
                onVerResultado = {
                    val respuestas = evaluacionViewModel.estado.value

                    val evaluacionId = historialViewModel.guardarEvaluacion(
                        alias = perfilViewModel.estado.value.alias,
                        dispositivo =
                            dispositivoViewModel.estado.value.nombre,
                        respuestas = respuestas
                    ) ?: return@EvaluacionScreen

                    planViewModel.generarPlan(evaluacionId, respuestas)
                    navController.navigate("resultado")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("resultado") {
            ResultadoScreen(
                viewModel = evaluacionViewModel,
                onVolverAlInicio = {
                    navController.popBackStack("inicio", inclusive = false)
                }
            )
        }

        composable("plan") {
            PlanScreen(
                viewModel = planViewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("historial") {
            HistorialScreen(
                viewModel = historialViewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
