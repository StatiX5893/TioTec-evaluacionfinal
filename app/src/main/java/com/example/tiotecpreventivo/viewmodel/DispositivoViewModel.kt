package com.example.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.tiotecpreventivo.model.DispositivoErrores
import com.example.tiotecpreventivo.model.DispositivoUiState
import com.example.tiotecpreventivo.model.sistemasOperativosCelular
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DispositivoViewModel : ViewModel() {

    private val _estado = MutableStateFlow(DispositivoUiState())
    val estado = _estado.asStateFlow()

    private val _errores = MutableStateFlow(DispositivoErrores())
    val errores = _errores.asStateFlow()

    fun onNombreChange(nombre: String) {
        _estado.update { actual ->
            actual.copy(nombre = nombre)
        }
    }

    fun onSistemaChange(sistema: String) {
        _estado.update { actual ->
            actual.copy(sistemaOperativo = sistema)
        }
    }

    fun validarFormulario(): Boolean {
        val dispositivo = _estado.value

        val nuevosErrores = DispositivoErrores(
            nombre = if (dispositivo.nombre.trim().length < 3) {
                "Ingresa un nombre de al menos 3 caracteres."
            } else {
                null
            },

            sistemaOperativo = if (dispositivo.sistemaOperativo !in sistemasOperativosCelular) {
                "Selecciona un sistema operativo."
            } else {
                null
            }
        )

        _errores.value = nuevosErrores

        return nuevosErrores.nombre == null &&
                nuevosErrores.sistemaOperativo == null
    }
}
