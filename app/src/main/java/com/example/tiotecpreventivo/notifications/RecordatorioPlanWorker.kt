package com.example.tiotecpreventivo.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tiotecpreventivo.repository.PlanRepository
import kotlinx.coroutines.flow.first

internal const val NOMBRE_RECORDATORIO_PLAN = "recordatorio_plan_preventivo"
internal const val CLAVE_EVALUACION_RECORDATORIO = "evaluacion_id"

class RecordatorioPlanWorker(
    context: Context,
    parametros: WorkerParameters
) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val evaluacionId = inputData.getString(CLAVE_EVALUACION_RECORDATORIO)
            ?: return Result.success()
        val plan = PlanRepository(applicationContext).plan.first()
        if (plan.evaluacionId != evaluacionId) return Result.success()

        val pendientes = plan.acciones.count { !it.completada }

        if (pendientes == 0) return Result.success()

        val mensaje = if (pendientes == 1) {
            "Te queda 1 acción por completar en tu plan preventivo."
        } else {
            "Te quedan $pendientes acciones por completar en tu plan preventivo."
        }
        NotificacionHelper(applicationContext).mostrarRecordatorio("Acciones pendientes", mensaje)
        return Result.success()
    }
}
