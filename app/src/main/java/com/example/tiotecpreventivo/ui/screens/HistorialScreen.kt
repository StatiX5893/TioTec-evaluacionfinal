package com.example.tiotecpreventivo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiotecpreventivo.viewmodel.HistorialViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistorialScreen(
    viewModel: HistorialViewModel,
    onVolver: () -> Unit
) {
    val evaluaciones by viewModel.evaluaciones.collectAsState()
    val error by viewModel.error.collectAsState()
    val sincronizando by viewModel.sincronizando.collectAsState()
    val estadoServidor by viewModel.estadoServidor.collectAsState()
    var detalleAbiertoId by rememberSaveable { mutableStateOf<String?>(null) }

    val solicitarRedLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.sincronizarHistorial()
    }

    LaunchedEffect(viewModel) { viewModel.sincronizarHistorial() }

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Historial de evaluaciones",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            error?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (viewModel.servidorConfigurado) {
                OutlinedButton(
                    onClick = {
                        if (viewModel.faltaPermisoDeRedLocal()) {
                            solicitarRedLocal.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
                        } else {
                            viewModel.sincronizarHistorial()
                        }
                    },
                    enabled = !sincronizando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (sincronizando) "Sincronizando…" else "Sincronizar historial")
                }
                estadoServidor?.let { Text(it) }
            }

            if (evaluaciones.isEmpty()) {
                Text("Todavía no hay evaluaciones guardadas.")
            }

            evaluaciones.forEach { evaluacion ->
                val respuestas = listOf(
                    Triple("respaldos", "Copias de seguridad", evaluacion.tieneRespaldos),
                    Triple("actualizaciones", "Actualizaciones del celular", evaluacion.tieneActualizaciones),
                    Triple("dobleFactor", "Verificación en dos pasos", evaluacion.tieneDobleFactor),
                    Triple("recuperacion", "Recuperación de cuentas", evaluacion.tieneRecuperacion)
                )
                val medidasActivas = respuestas.count { (_, _, respuesta) -> respuesta }
                val accionesDelPlan = respuestas.filterNot { (_, _, respuesta) -> respuesta }
                val completadas = evaluacion.accionesCompletadas
                val detalleAbierto = detalleAbiertoId == evaluacion.id

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = evaluacion.dispositivoFicticio,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Perfil: ${evaluacion.aliasFicticio}")

                        Text(
                            text = formatoFecha.format(
                                Date(evaluacion.fecha)
                            )
                        )

                        Text("Al evaluar · $medidasActivas de ${respuestas.size} medidas ya activas")
                        when (evaluacion.sincronizada) {
                            true -> Text("Guardada en el servidor", style = MaterialTheme.typography.bodySmall)
                            false -> Text("Pendiente de sincronizar", style = MaterialTheme.typography.bodySmall)
                            null -> Unit
                        }

                        if (completadas != null && accionesDelPlan.isNotEmpty()) {
                            val totalCompletadas = accionesDelPlan.count { (id, _, _) -> id in completadas }
                            Text("Después de evaluar · $totalCompletadas de ${accionesDelPlan.size} acciones completadas")
                        }

                        if (detalleAbierto) {
                            HorizontalDivider()
                            respuestas.forEach { (id, medida, activaAlEvaluar) ->
                                val estado = when {
                                    activaAlEvaluar -> "Ya estaba activa al evaluar"
                                    completadas == null -> "Estaba pendiente al evaluar"
                                    id in completadas -> "Completada después de la evaluación"
                                    else -> "Pendiente en el plan"
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(medida, style = MaterialTheme.typography.titleSmall)
                                    Text(estado, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        TextButton(onClick = {
                            detalleAbiertoId = if (detalleAbierto) null else evaluacion.id
                        }) {
                            Text(if (detalleAbierto) "Ocultar detalle" else "Ver detalle")
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}
