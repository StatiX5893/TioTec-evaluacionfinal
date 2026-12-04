package com.example.tiotecpreventivo.repository

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tiotecpreventivo.model.AccionPreventiva
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException

// Una sola instancia de DataStore para este archivo.
private val Context.planDataStore by preferencesDataStore(
    name = "plan_preventivo"
)
private val mutexEnviosPlan = Mutex()

data class PlanGuardado(
    val evaluacionId: String? = null,
    val acciones: List<AccionPreventiva> = emptyList()
)

class PlanRepository(context: Context) {

    private val appContext = context.applicationContext

    private val claveAcciones = stringPreferencesKey("acciones")
    private val claveEvaluacion = stringPreferencesKey("evaluacion_del_plan")
    private val prefijoProgreso = "acciones_completadas_"
    private val prefijoEnvio = "plan_pendiente_"
    private val api = crearPlanApi()
    val servidorConfigurado = api != null

    // Lee los datos guardados y los convierte en acciones.
    val plan: Flow<PlanGuardado> =
        appContext.planDataStore.data.map { preferencias ->
            val texto = preferencias[claveAcciones] ?: "[]"
            val arreglo = JSONArray(texto)
            val lista = mutableListOf<AccionPreventiva>()

            for (indice in 0 until arreglo.length()) {
                val objeto = arreglo.getJSONObject(indice)

                lista.add(
                    AccionPreventiva(
                        id = objeto.getString("id"),
                        descripcion = objeto.getString("descripcion"),
                        completada = objeto.getBoolean("completada")
                    )
                )
            }

            PlanGuardado(preferencias[claveEvaluacion], lista)
        }

    val progreso: Flow<Map<String, Set<String>>> = appContext.planDataStore.data.map { preferencias ->
        preferencias.asMap().keys
            .filter { it.name.startsWith(prefijoProgreso) }
            .associate { clave ->
                clave.name.removePrefix(prefijoProgreso) to
                    preferencias[stringSetPreferencesKey(clave.name)].orEmpty()
            }
    }

    suspend fun guardarPlan(
        evaluacionId: String?,
        acciones: List<AccionPreventiva>,
        soloSiEsActivo: Boolean = false
    ) {
        val arreglo = JSONArray()

        acciones.forEach { accion ->
            val objeto = JSONObject()

            objeto.put("id", accion.id)
            objeto.put("descripcion", accion.descripcion)
            objeto.put("completada", accion.completada)

            arreglo.put(objeto)
        }

        appContext.planDataStore.edit { preferencias ->
            if (soloSiEsActivo && preferencias[claveEvaluacion] != evaluacionId) return@edit
            preferencias[claveAcciones] = arreglo.toString()
            if (evaluacionId == null) {
                preferencias.remove(claveEvaluacion)
            } else {
                preferencias[claveEvaluacion] = evaluacionId
                preferencias[stringSetPreferencesKey("$prefijoProgreso$evaluacionId")] =
                    acciones.filter { it.completada }.map { it.id }.toSet()
                if (servidorConfigurado) prepararEnvio(preferencias, evaluacionId, arreglo)
            }
        }
    }

    suspend fun descartar(evaluacionId: String) {
        appContext.planDataStore.edit { preferencias ->
            if (preferencias[claveEvaluacion] == evaluacionId) {
                preferencias.remove(claveEvaluacion)
                preferencias.remove(claveAcciones)
            }
            preferencias.remove(stringSetPreferencesKey("$prefijoProgreso$evaluacionId"))
            preferencias.remove(stringPreferencesKey("$prefijoEnvio$evaluacionId"))
            preferencias.remove(claveRevision(evaluacionId))
        }
    }

    suspend fun eliminarEnServidor(evaluacionId: String) = mutexEnviosPlan.withLock {
        descartar(evaluacionId)
        val servidor = api ?: return@withLock
        val respuesta = servidor.eliminar(evaluacionId)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    suspend fun sincronizar() = mutexEnviosPlan.withLock {
        val servidor = api ?: return@withLock

        // Incluye el plan que ya existía cuando se instaló la sincronización.
        appContext.planDataStore.edit { preferencias ->
            val evaluacionId = preferencias[claveEvaluacion] ?: return@edit
            if (preferencias[claveRevision(evaluacionId)] == null) {
                prepararEnvio(preferencias, evaluacionId, JSONArray(preferencias[claveAcciones] ?: "[]"))
            }
        }

        val preferencias = appContext.planDataStore.data.first()
        for (clave in preferencias.asMap().keys) {
            if (!clave.name.startsWith(prefijoEnvio)) continue
            val claveEnvio = stringPreferencesKey(clave.name)
            val mensaje = preferencias[claveEnvio] ?: continue
            val id = clave.name.removePrefix(prefijoEnvio)
            val cuerpo = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), mensaje)
            val respuesta = servidor.guardar(id, cuerpo)
            if (!respuesta.isSuccessful) throw HttpException(respuesta)

            appContext.planDataStore.edit { actuales ->
                // Conserva un check que se hizo mientras se enviaba la versión anterior.
                if (actuales[claveEnvio] == mensaje) actuales.remove(claveEnvio)
            }
        }
    }

    private fun prepararEnvio(preferencias: MutablePreferences, evaluacionId: String, acciones: JSONArray) {
        val claveRevision = claveRevision(evaluacionId)
        val revision = (preferencias[claveRevision] ?: 0L) + 1L
        preferencias[claveRevision] = revision
        preferencias[stringPreferencesKey("$prefijoEnvio$evaluacionId")] = JSONObject()
            .put("revision", revision)
            .put("acciones", acciones)
            .toString()
    }

    private fun claveRevision(evaluacionId: String) = longPreferencesKey("revision_plan_$evaluacionId")
}
