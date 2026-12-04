package com.example.tiotecpreventivo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiotecpreventivo.viewmodel.ConsejosViewModel
import com.example.tiotecpreventivo.viewmodel.EstadoConsejos

@Composable
fun ConsejosScreen(viewModel: ConsejosViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(viewModel) { viewModel.cargarSiHaceFalta() }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Consejos preventivos",
                    modifier = Modifier.padding(top = 24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            when (val actual = estado) {
                EstadoConsejos.Inicial, EstadoConsejos.Cargando -> item {
                    CircularProgressIndicator()
                }
                EstadoConsejos.SinConfigurar -> item {
                    Text("Falta configurar el servicio de consejos.")
                }
                EstadoConsejos.Error -> item {
                    Text("No pudimos cargar los consejos.")
                    Button(onClick = viewModel::cargar) { Text("Reintentar") }
                }
                is EstadoConsejos.Listo -> {
                    if (actual.consejos.isEmpty()) {
                        item { Text("Por ahora no hay consejos disponibles.") }
                    }
                    items(actual.consejos) { consejo ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(consejo.titulo.orEmpty(), style = MaterialTheme.typography.titleMedium)
                                Text(consejo.descripcion.orEmpty())
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                ) {
                    Text("Volver")
                }
            }
        }
    }
}
