package com.example.tiotecpreventivo.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tiotecpreventivo.model.EvaluacionGuardada
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException

private val Context.historialDataStore by preferencesDataStore(
    name = "historial_evaluaciones"
)

class HistorialRepository(context: Context) {

    private val appContext = context.applicationContext
    private val claveHistorial = stringPreferencesKey("evaluaciones")
    private val claveEliminaciones = stringSetPreferencesKey("evaluaciones_por_eliminar")
    private val planes = PlanRepository(context)
    private val api = crearEvaluacionesApi()
    val servidorConfigurado = api != null

    val evaluaciones: Flow<List<EvaluacionGuardada>> =
        appContext.historialDataStore.data.map { preferencias ->
            leerEvaluaciones(preferencias[claveHistorial] ?: "[]")
        }

    suspend fun guardar(evaluacion: EvaluacionGuardada) {
        actualizarHistorial { anteriores ->
            // El registro nuevo aparece primero.
            listOf(evaluacion.copy(sincronizada = if (servidorConfigurado) false else null)) +
                anteriores.filterNot { it.id == evaluacion.id }
        }
    }

    suspend fun editar(id: String, alias: String, dispositivo: String) {
        actualizarHistorial { registros ->
            registros.map { evaluacion ->
                if (evaluacion.id == id) evaluacion.copy(
                    aliasFicticio = alias,
                    dispositivoFicticio = dispositivo,
                    sincronizada = if (servidorConfigurado) false else null
                ) else evaluacion
            }
        }
    }

    suspend fun eliminar(id: String) {
        appContext.historialDataStore.edit { preferencias ->
            val registros = leerEvaluaciones(preferencias[claveHistorial] ?: "[]")
            preferencias[claveHistorial] = convertirATexto(registros.filterNot { it.id == id })
            if (servidorConfigurado) {
                preferencias[claveEliminaciones] = preferencias[claveEliminaciones].orEmpty() + id
            }
        }
        planes.descartar(id)
    }

    suspend fun sincronizar() {
        val servidor = api ?: return
        val eliminaciones = appContext.historialDataStore.data.first()[claveEliminaciones].orEmpty()
        for (id in eliminaciones) {
            val respuesta = servidor.eliminar(id)
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
            planes.eliminarEnServidor(id)
            appContext.historialDataStore.edit { preferencias ->
                preferencias[claveEliminaciones] = preferencias[claveEliminaciones].orEmpty() - id
            }
        }

        evaluaciones.first().filter { it.sincronizada == false }.forEach { pendiente ->
            val respuesta = servidor.guardar(pendiente.id, EvaluacionRemota(pendiente))
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
            actualizarHistorial { locales ->
                locales.map { registro ->
                    if (registro.id == pendiente.id) registro.copy(sincronizada = true) else registro
                }
            }
        }

        val remotas = servidor.listar().mapNotNull { it.paraHistorial() }
        actualizarHistorial { locales ->
            val porId = remotas.associateBy { it.id }.toMutableMap()
            for (local in locales) {
                if (local.sincronizada != true) porId[local.id] = local
            }
            porId.values.sortedByDescending { it.fecha }
        }
    }

    private suspend fun actualizarHistorial(
        actualizar: (List<EvaluacionGuardada>) -> List<EvaluacionGuardada>
    ) {
        appContext.historialDataStore.edit { preferencias ->
            val anteriores = leerEvaluaciones(preferencias[claveHistorial] ?: "[]")
            preferencias[claveHistorial] = convertirATexto(actualizar(anteriores))
        }
    }

    private fun leerEvaluaciones(
        texto: String
    ): List<EvaluacionGuardada> {
        val arreglo = JSONArray(texto)
        val lista = mutableListOf<EvaluacionGuardada>()

        for (indice in 0 until arreglo.length()) {
            val objeto = arreglo.getJSONObject(indice)

            lista.add(
                EvaluacionGuardada(
                    id = objeto.getString("id"),
                    fecha = objeto.getLong("fecha"),
                    aliasFicticio = objeto.getString("alias"),
                    dispositivoFicticio = objeto.getString("dispositivo"),
                    tieneRespaldos = objeto.getBoolean("respaldos"),
                    tieneActualizaciones =
                        objeto.getBoolean("actualizaciones"),
                    tieneDobleFactor = objeto.getBoolean("dobleFactor"),
                    tieneRecuperacion = objeto.getBoolean("recuperacion"),
                    sincronizada = if (objeto.has("sincronizada")) objeto.getBoolean("sincronizada") else null
                )
            )
        }

        return lista
    }

    private fun convertirATexto(
        evaluaciones: List<EvaluacionGuardada>
    ): String {
        val arreglo = JSONArray()

        evaluaciones.forEach { evaluacion ->
            val objeto = JSONObject()

            objeto.put("id", evaluacion.id)
            objeto.put("fecha", evaluacion.fecha)
            objeto.put("alias", evaluacion.aliasFicticio)
            objeto.put("dispositivo", evaluacion.dispositivoFicticio)
            objeto.put("respaldos", evaluacion.tieneRespaldos)
            objeto.put(
                "actualizaciones",
                evaluacion.tieneActualizaciones
            )
            objeto.put("dobleFactor", evaluacion.tieneDobleFactor)
            objeto.put("recuperacion", evaluacion.tieneRecuperacion)
            evaluacion.sincronizada?.let { objeto.put("sincronizada", it) }

            arreglo.put(objeto)
        }

        return arreglo.toString()
    }
}
