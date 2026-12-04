package com.example.tiotecpreventivo.repository

import com.example.tiotecpreventivo.BuildConfig
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path

internal interface PlanApi {
    @PUT("api/plans/mobile/{id}")
    suspend fun guardar(@Path("id") id: String, @Body plan: RequestBody): Response<Void>

    @DELETE("api/plans/mobile/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Void>
}

internal fun crearPlanApi(): PlanApi? = BuildConfig.PLAN_URL.takeIf { it.isNotBlank() }
    ?.let { url -> Retrofit.Builder().baseUrl(url).build().create(PlanApi::class.java) }
