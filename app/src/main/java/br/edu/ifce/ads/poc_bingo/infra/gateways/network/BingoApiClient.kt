package br.edu.ifce.ads.poc_bingo.infra.gateways.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object BingoApiClient {

    // Mantenha aqui o endereço do computador que executa o backend.
    // Como você está usando um celular físico, não troque por 10.0.2.2.
    private const val BASE_URL = "http://192.168.1.107:8080"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun createGame(): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$BASE_URL/api/v1/games")
            .post("{}".toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Não foi possível criar a partida. Código: ${response.code}")
            }

            val body = response.body?.string()
                ?: throw IOException("O servidor não retornou os dados da partida.")

            JSONObject(body).getString("gameId")
        }
    }

    suspend fun drawNumber(gameId: String) = withContext(Dispatchers.IO) {
        val json = JSONObject()
            .put("gameId", gameId)
            .toString()

        val request = Request.Builder()
            .url("$BASE_URL/api/v1/games")
            .patch(json.toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Não foi possível realizar o sorteio. Código: ${response.code}")
            }
        }
    }

    fun eventsUrl(gameId: String): String {
        return "$BASE_URL/api/v1/games/$gameId/events"
    }
}