package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.model.EvaluacionUiState
import com.example.tiotecpreventivo.model.PlanPreventivo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanPreventivoTest {
    @Test
    fun generaCuatroAccionesPendientesSiTodasLasRespuestasSonNo() {
        val acciones = PlanPreventivo.generar(EvaluacionUiState(false, false, false, false))

        assertEquals(listOf("respaldos", "actualizaciones", "dobleFactor", "recuperacion"), acciones.map { it.id })
        assertTrue(acciones.all { it.descripcion.isNotBlank() && !it.completada })
    }

    @Test
    fun generaAccionesSoloParaLasMedidasQueFaltan() {
        val acciones = PlanPreventivo.generar(EvaluacionUiState(true, false, true, false))
        assertEquals(listOf("actualizaciones", "recuperacion"), acciones.map { it.id })
    }

    @Test
    fun noGeneraAccionesParaRespuestasAfirmativasONoContestadas() {
        assertTrue(PlanPreventivo.generar(EvaluacionUiState(true, true, true, true)).isEmpty())
        assertTrue(PlanPreventivo.generar(EvaluacionUiState()).isEmpty())
    }

    @Test
    fun marcaYDesmarcaSoloLaAccionElegida() {
        val acciones = PlanPreventivo.generar(EvaluacionUiState(true, false, true, false))
        val marcadas = PlanPreventivo.cambiarEstado(acciones, "actualizaciones", true)

        assertTrue(marcadas.first().completada)
        assertFalse(marcadas.last().completada)
        assertFalse(acciones.first().completada)
        assertEquals(acciones, PlanPreventivo.cambiarEstado(marcadas, "actualizaciones", false))
        assertEquals(marcadas, PlanPreventivo.cambiarEstado(marcadas, "inexistente", false))
    }
}
