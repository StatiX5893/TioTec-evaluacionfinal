package com.example.tiotecpreventivo.repository

import com.example.tiotecpreventivo.BuildConfig
import com.example.tiotecpreventivo.model.EvaluacionGuardada
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

internal interface EvaluacionesApi {
    @GET("api/evaluations/mobile")
    suspend fun listar(): List<EvaluacionRemota>

    @PUT("api/evaluations/mobile/{id}")
    suspend fun guardar(@Path("id") id: String, @Body evaluacion: EvaluacionRemota): Response<Void>

    @DELETE("api/evaluations/mobile/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Void>
}

internal fun crearEvaluacionesApi(): EvaluacionesApi? = BuildConfig.EVALUACIONES_URL
    .takeIf { it.isNotBlank() }
    ?.let { url ->
        Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EvaluacionesApi::class.java)
    }

internal data class EvaluacionRemota(
    @SerializedName("id") val id: String,
    @SerializedName("fecha") val fecha: Long,
    @SerializedName("alias") val alias: String,
    @SerializedName("dispositivo") val dispositivo: String,
    @SerializedName("respuestas") val respuestas: List<Boolean>
) {
    constructor(evaluacion: EvaluacionGuardada) : this(
        evaluacion.id,
        evaluacion.fecha,
        evaluacion.aliasFicticio,
        evaluacion.dispositivoFicticio,
        listOf(
            evaluacion.tieneRespaldos,
            evaluacion.tieneActualizaciones,
            evaluacion.tieneDobleFactor,
            evaluacion.tieneRecuperacion
        )
    )

    fun paraHistorial(): EvaluacionGuardada? {
        if (respuestas.size != 4) return null

        return EvaluacionGuardada(
            id = id,
            fecha = fecha,
            aliasFicticio = alias,
            dispositivoFicticio = dispositivo,
            tieneRespaldos = respuestas[0],
            tieneActualizaciones = respuestas[1],
            tieneDobleFactor = respuestas[2],
            tieneRecuperacion = respuestas[3],
            sincronizada = true
        )
    }
}
