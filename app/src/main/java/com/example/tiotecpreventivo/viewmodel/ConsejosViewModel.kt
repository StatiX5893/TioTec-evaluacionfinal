package com.example.tiotecpreventivo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiotecpreventivo.repository.Consejo
import com.example.tiotecpreventivo.repository.ConsejosRepository
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface EstadoConsejos {
    data object Inicial : EstadoConsejos
    data object Cargando : EstadoConsejos
    data object SinConfigurar : EstadoConsejos
    data class Listo(val consejos: List<Consejo>) : EstadoConsejos
    data object Error : EstadoConsejos
}

class ConsejosViewModel : ViewModel() {
    private val repository = ConsejosRepository()
    private val _estado = MutableStateFlow<EstadoConsejos>(EstadoConsejos.Inicial)
    val estado = _estado.asStateFlow()

    fun cargarSiHaceFalta() {
        if (_estado.value == EstadoConsejos.Inicial) cargar()
    }

    fun cargar() {
        if (_estado.value == EstadoConsejos.Cargando) return
        if (!repository.configurado) {
            _estado.value = EstadoConsejos.SinConfigurar
            return
        }
        _estado.value = EstadoConsejos.Cargando
        viewModelScope.launch {
            try {
                val consejos = repository.listar()
                val validos = consejos.filter { !it.titulo.isNullOrBlank() && !it.descripcion.isNullOrBlank() }
                _estado.value = if (consejos.isNotEmpty() && validos.isEmpty()) {
                    EstadoConsejos.Error
                } else {
                    EstadoConsejos.Listo(validos)
                }
            } catch (_: IOException) {
                _estado.value = EstadoConsejos.Error
            } catch (_: HttpException) {
                _estado.value = EstadoConsejos.Error
            } catch (_: JsonParseException) {
                _estado.value = EstadoConsejos.Error
            }
        }
    }
}
