package com.example.tiotecpreventivo.repository

import com.example.tiotecpreventivo.BuildConfig
import com.google.gson.annotations.SerializedName
import java.net.URI
import java.net.URISyntaxException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

data class Consejo(
    @SerializedName("titulo") val titulo: String?,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("categoria") val categoria: String?
)

internal interface ConsejosApi {
    @GET
    suspend fun listar(@Url endpoint: String): List<Consejo?>
}

internal class ConsejosRepository {
    private val categoriasPreventivas = setOf("respaldos", "actualizaciones", "autenticación", "recuperación")
    private val endpoint = try {
        URI(BuildConfig.CONSEJOS_URL).takeIf {
            it.scheme.equals("https", ignoreCase = true) && it.host != null && it.userInfo == null
        }
    } catch (_: URISyntaxException) {
        null
    }
    val configurado = endpoint != null

    private val api by lazy {
        Retrofit.Builder()
            .baseUrl(requireNotNull(endpoint).resolve("/").toASCIIString())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ConsejosApi::class.java)
    }

    suspend fun listar(): List<Consejo> =
        api.listar(requireNotNull(endpoint).toASCIIString())
            .filterNotNull()
            .filter { it.categoria.orEmpty().trim().lowercase() in categoriasPreventivas }
}
