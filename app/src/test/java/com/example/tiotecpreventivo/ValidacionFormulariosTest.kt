package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.viewmodel.DispositivoViewModel
import com.example.tiotecpreventivo.viewmodel.PerfilViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionFormulariosTest {
    @Test
    fun perfilRechazaAliasCortoYAceptaElMinimo() {
        val perfil = PerfilViewModel()
        perfil.onNivelChange("Básico")
        perfil.onAliasChange("  AB  ")
        assertFalse(perfil.validarFormulario())
        assertNotNull(perfil.errores.value.alias)

        perfil.onAliasChange("  ABC  ")
        assertTrue(perfil.validarFormulario())
        assertNull(perfil.errores.value.alias)
    }

    @Test
    fun perfilRequiereUnNivelDeExperienciaValido() {
        val perfil = PerfilViewModel()
        perfil.onAliasChange("Demo")
        perfil.onNivelChange("Experto")
        assertFalse(perfil.validarFormulario())
        assertNotNull(perfil.errores.value.nivelExperiencia)

        perfil.onNivelChange("Intermedio")
        assertTrue(perfil.validarFormulario())
        assertNull(perfil.errores.value.nivelExperiencia)
    }

    @Test
    fun dispositivoRechazaNombreCortoYAceptaElMinimo() {
        val dispositivo = DispositivoViewModel()
        dispositivo.onSistemaChange("Android")
        dispositivo.onNombreChange("  AB ")
        assertFalse(dispositivo.validarFormulario())
        assertNotNull(dispositivo.errores.value.nombre)

        dispositivo.onNombreChange(" ABC ")
        assertTrue(dispositivo.validarFormulario())
        assertNull(dispositivo.errores.value.nombre)
    }

    @Test
    fun dispositivoRequiereUnSistemaOperativoValido() {
        val dispositivo = DispositivoViewModel()
        dispositivo.onNombreChange("Celular de prueba")
        dispositivo.onSistemaChange("Desconocido")
        assertFalse(dispositivo.validarFormulario())
        assertNotNull(dispositivo.errores.value.sistemaOperativo)

        dispositivo.onSistemaChange("iOS")
        assertTrue(dispositivo.validarFormulario())
        assertNull(dispositivo.errores.value.sistemaOperativo)
    }
}
