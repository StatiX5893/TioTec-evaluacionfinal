package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.EvaluacionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluacionPreventivaTest {
    @Test
    fun cadaPreguntaEsObligatoriaYResponderNoEsValido() {
        repeat(4) { preguntaPendiente ->
            val evaluacion = EvaluacionViewModel()
            val responder = respuestas(evaluacion)
            responder.forEachIndexed { indice, actualizar ->
                if (indice != preguntaPendiente) actualizar(false)
            }
            assertFalse("Pregunta pendiente: $preguntaPendiente", evaluacion.validarEvaluacion())
            assertNotNull(evaluacion.estado.value.error)

            responder[preguntaPendiente](false)
            assertNull(evaluacion.estado.value.error)
            assertTrue(evaluacion.validarEvaluacion())
        }
    }

    @Test
    fun cuentaLasMedidasYRecomiendaUnaAccionPorCadaNo() {
        repeat(16) { combinacion ->
            val evaluacion = EvaluacionViewModel()
            respuestas(evaluacion).forEachIndexed { indice, responder ->
                responder(combinacion and (1 shl indice) != 0)
            }
            val medidasEsperadas = Integer.bitCount(combinacion)
            assertEquals(medidasEsperadas, evaluacion.contarMedidasActivas())
            assertEquals(4 - medidasEsperadas, evaluacion.obtenerRecomendaciones().size)
        }
    }

    @Test
    fun orientaSegunLaCantidadDeMedidasActivas() {
        val evaluacion = EvaluacionViewModel()
        val responder = respuestas(evaluacion)
        responder.forEach { it(false) }
        assertEquals("Prioriza las medidas pendientes", evaluacion.obtenerOrientacion())

        responder[0](true)
        responder[1](true)
        assertEquals("Hay medidas por mejorar", evaluacion.obtenerOrientacion())

        responder[2](true)
        assertEquals("Hay medidas por mejorar", evaluacion.obtenerOrientacion())

        responder[3](true)
        assertEquals("Mantén tus hábitos preventivos", evaluacion.obtenerOrientacion())
    }

    @Test
    fun recomiendaSoloLasMedidasQueSeRespondieronConNo() {
        val evaluacion = EvaluacionViewModel()
        evaluacion.onDobleFactorChange(false)
        assertEquals(
            listOf("Activa la autenticación de dos factores en tus cuentas."),
            evaluacion.obtenerRecomendaciones()
        )
    }

    private fun respuestas(evaluacion: EvaluacionViewModel) = listOf(
        evaluacion::onRespaldosChange,
        evaluacion::onActualizacionesChange,
        evaluacion::onDobleFactorChange,
        evaluacion::onRecuperacionChange
    )
}
