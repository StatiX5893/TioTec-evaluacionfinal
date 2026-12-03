package com.example.tiotecpreventivo.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tiotecpreventivo.model.AccionPreventiva
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

// Una sola instancia de DataStore para este archivo.
private val Context.planDataStore by preferencesDataStore(
    name = "plan_preventivo"
)

data class PlanGuardado(
    val evaluacionId: String? = null,
    val acciones: List<AccionPreventiva> = emptyList()
)

class PlanRepository(context: Context) {

    private val appContext = context.applicationContext

    private val claveAcciones = stringPreferencesKey("acciones")
    private val claveEvaluacion = stringPreferencesKey("evaluacion_del_plan")
    private val prefijoProgreso = "acciones_completadas_"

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

    suspend fun guardarPlan(evaluacionId: String?, acciones: List<AccionPreventiva>) {
        val arreglo = JSONArray()

        acciones.forEach { accion ->
            val objeto = JSONObject()

            objeto.put("id", accion.id)
            objeto.put("descripcion", accion.descripcion)
            objeto.put("completada", accion.completada)

            arreglo.put(objeto)
        }

        appContext.planDataStore.edit { preferencias ->
            preferencias[claveAcciones] = arreglo.toString()
            if (evaluacionId == null) {
                preferencias.remove(claveEvaluacion)
            } else {
                preferencias[claveEvaluacion] = evaluacionId
                preferencias[stringSetPreferencesKey("$prefijoProgreso$evaluacionId")] =
                    acciones.filter { it.completada }.map { it.id }.toSet()
            }
        }
    }
}
