package com.example.tiotecpreventivo.model

internal val sistemasOperativosCelular = listOf("Android", "iOS")

data class DispositivoUiState(
    val nombre: String = "",
    val sistemaOperativo: String = ""
)
