package com.example.tiotecpreventivo.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.model.EvaluacionGuardada
import com.example.tiotecpreventivo.model.EvaluacionUiState
import com.example.tiotecpreventivo.repository.HistorialRepository
import com.example.tiotecpreventivo.repository.PlanRepository
import com.google.gson.JsonParseException
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class HistorialViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = HistorialRepository(application)
    private val planRepository = PlanRepository(application)

    private val _evaluaciones =
        MutableStateFlow<List<EvaluacionGuardada>>(emptyList())

    val evaluaciones = _evaluaciones.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val mutexSincronizacion = Mutex()
    private val _sincronizando = MutableStateFlow(false)
    val sincronizando = _sincronizando.asStateFlow()
    private val _estadoServidor = MutableStateFlow<String?>(null)
    val estadoServidor = _estadoServidor.asStateFlow()
    val servidorConfigurado = repository.servidorConfigurado

    init {
        viewModelScope.launch {
            try {
                repository.evaluaciones.combine(planRepository.progreso) { guardadas, progreso ->
                    guardadas.map { evaluacion ->
                        evaluacion.copy(accionesCompletadas = progreso[evaluacion.id])
                    }
                }.collect { guardadas ->
                    _evaluaciones.value = guardadas
                }
            } catch (excepcion: java.io.IOException) {
                _error.value = "No se pudo leer el historial."
            }
        }
    }

    fun guardarEvaluacion(
        alias: String,
        dispositivo: String,
        respuestas: EvaluacionUiState
    ): String? {
        // Solo guardamos cuestionarios completos.
        val respaldos = respuestas.tieneRespaldos ?: return null
        val actualizaciones = respuestas.tieneActualizaciones ?: return null
        val dobleFactor = respuestas.tieneDobleFactor ?: return null
        val recuperacion = respuestas.tieneRecuperacion ?: return null

        val evaluacion = EvaluacionGuardada(
            id = UUID.randomUUID().toString(),
            fecha = System.currentTimeMillis(),
            aliasFicticio = alias,
            dispositivoFicticio = dispositivo,
            tieneRespaldos = respaldos,
            tieneActualizaciones = actualizaciones,
            tieneDobleFactor = dobleFactor,
            tieneRecuperacion = recuperacion
        )

        viewModelScope.launch {
            try {
                repository.guardar(evaluacion)
                _error.value = null
                sincronizarHistorial()
            } catch (excepcion: IOException) {
                _error.value = "No se pudo guardar la evaluación."
            }
        }
        return evaluacion.id
    }

    fun sincronizarHistorial() {
        if (!servidorConfigurado) return
        if (faltaPermisoDeRedLocal()) {
            _estadoServidor.value = "Pulsa Sincronizar historial para permitir el acceso al servidor local."
            return
        }

        viewModelScope.launch {
            mutexSincronizacion.withLock {
                _sincronizando.value = true
                _estadoServidor.value = null
                try {
                    repository.sincronizar()
                    _estadoServidor.value = "Historial sincronizado con el servidor."
                } catch (excepcion: IOException) {
                    _estadoServidor.value = "Servidor no disponible. El historial local sigue disponible."
                } catch (excepcion: HttpException) {
                    _estadoServidor.value = "El servidor no completó la sincronización. Puedes reintentar."
                } catch (excepcion: JsonParseException) {
                    _estadoServidor.value = "No se pudo leer la respuesta del servidor."
                } finally {
                    _sincronizando.value = false
                }
            }
        }
    }

    fun editarEvaluacion(id: String, alias: String, dispositivo: String) {
        cambiarHistorial("No se pudo guardar la edición.") {
            repository.editar(id, alias.trim(), dispositivo.trim())
        }
    }

    fun eliminarEvaluacion(id: String) {
        cambiarHistorial("No se pudo completar la eliminación.") {
            repository.eliminar(id)
        }
    }

    private fun cambiarHistorial(mensajeError: String, operacion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                mutexSincronizacion.withLock { operacion() }
                _error.value = null
                sincronizarHistorial()
            } catch (_: IOException) {
                _error.value = mensajeError
            }
        }
    }

    fun faltaPermisoDeRedLocal(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            ContextCompat.checkSelfPermission(
                getApplication(),
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED
}
