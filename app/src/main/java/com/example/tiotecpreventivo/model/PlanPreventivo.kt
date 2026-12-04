package com.example.tiotecpreventivo.model

internal object PlanPreventivo {
    fun generar(evaluacion: EvaluacionUiState): List<AccionPreventiva> = buildList {
        if (evaluacion.tieneRespaldos == false) {
            add(AccionPreventiva("respaldos", "Configura respaldos periódicos."))
        }
        if (evaluacion.tieneActualizaciones == false) {
            add(AccionPreventiva("actualizaciones", "Revisa las actualizaciones disponibles."))
        }
        if (evaluacion.tieneDobleFactor == false) {
            add(AccionPreventiva("dobleFactor", "Activa la autenticación de dos factores."))
        }
        if (evaluacion.tieneRecuperacion == false) {
            add(AccionPreventiva("recuperacion", "Configura la recuperación de tus cuentas."))
        }
    }

    fun cambiarEstado(
        acciones: List<AccionPreventiva>,
        id: String,
        completada: Boolean
    ): List<AccionPreventiva> = acciones.map { accion ->
        if (accion.id == id) accion.copy(completada = completada) else accion
    }
}
