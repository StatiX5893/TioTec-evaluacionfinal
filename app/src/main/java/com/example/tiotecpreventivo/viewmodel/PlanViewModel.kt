package com.example.tiotecpreventivo.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.model.AccionPreventiva
import com.example.tiotecpreventivo.model.EvaluacionUiState
import com.example.tiotecpreventivo.repository.PlanRepository
import com.example.tiotecpreventivo.repository.PlanGuardado
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class PlanViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = PlanRepository(application)

    private val _plan = MutableStateFlow(PlanGuardado())
    val plan = _plan.asStateFlow()
    private val _estadoServidor = MutableStateFlow<String?>(null)
    val estadoServidor = _estadoServidor.asStateFlow()
    private val _sincronizando = MutableStateFlow(false)
    val sincronizando = _sincronizando.asStateFlow()
    val servidorConfigurado = repository.servidorConfigurado

    // Ejecuta los cambios de guardado uno por uno.
    private val mutex = Mutex()
    private val mutexSincronizacion = Mutex()

    init {
        viewModelScope.launch {
            repository.plan.collect { guardado ->
                _plan.value = guardado
            }
        }
    }

    fun generarPlan(evaluacionId: String, evaluacion: EvaluacionUiState) {
        viewModelScope.launch {
            mutex.withLock {
                val nuevas = mutableListOf<AccionPreventiva>()

                if (evaluacion.tieneRespaldos == false) {
                    nuevas.add(
                        AccionPreventiva(
                            id = "respaldos",
                            descripcion =
                                "Configura respaldos periódicos."
                        )
                    )
                }

                if (evaluacion.tieneActualizaciones == false) {
                    nuevas.add(
                        AccionPreventiva(
                            id = "actualizaciones",
                            descripcion =
                                "Revisa las actualizaciones disponibles."
                        )
                    )
                }

                if (evaluacion.tieneDobleFactor == false) {
                    nuevas.add(
                        AccionPreventiva(
                            id = "dobleFactor",
                            descripcion =
                                "Activa la autenticación de dos factores."
                        )
                    )
                }

                if (evaluacion.tieneRecuperacion == false) {
                    nuevas.add(
                        AccionPreventiva(
                            id = "recuperacion",
                            descripcion =
                                "Configura la recuperación de tus cuentas."
                        )
                    )
                }

                repository.guardarPlan(evaluacionId, nuevas)
            }
            sincronizarPlan()
        }
    }

    fun cambiarEstado(evaluacionId: String?, id: String, completada: Boolean) {
        viewModelScope.launch {
            mutex.withLock {
                val actual = repository.plan.first()
                if (actual.evaluacionId != evaluacionId) return@launch

                val actualizadas = actual.acciones.map { accion ->
                    if (accion.id == id) {
                        accion.copy(completada = completada)
                    } else {
                        accion
                    }
                }

                repository.guardarPlan(evaluacionId, actualizadas)
            }
            sincronizarPlan()
        }
    }

    fun faltaPermisoDeRedLocal(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            ContextCompat.checkSelfPermission(
                getApplication(),
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED

    fun sincronizarPlan() {
        if (!servidorConfigurado) return
        if (faltaPermisoDeRedLocal()) {
            _estadoServidor.value = "Pulsa Sincronizar plan para permitir el acceso a la red local."
            return
        }

        viewModelScope.launch {
            mutexSincronizacion.withLock {
                _sincronizando.value = true
                _estadoServidor.value = null
                try {
                    repository.sincronizar()
                    _estadoServidor.value = "Plan guardado en el servidor."
                } catch (excepcion: IOException) {
                    _estadoServidor.value = "Cambios guardados en el celular. Servidor del plan no disponible."
                } catch (excepcion: HttpException) {
                    _estadoServidor.value = "El servidor no completó el guardado. Puedes volver a sincronizar."
                } finally {
                    _sincronizando.value = false
                }
            }
        }
    }
}
