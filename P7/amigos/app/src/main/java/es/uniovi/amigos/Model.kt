package es.uniovi.amigos

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

class Model {

    // Información de un amigo. Los nombres de los atributos deben coincidir con
    // los del JSON ("name", "lati", "longi"). El resto de campos (id, device)
    // se ignoran por ahora.
    data class Amigo(
        val id: Int,
        val name: String,
        val lati: Double,
        val longi: Double
    )

    //Crea una interfaz AmigosApiService que defina el método getAmigos(),
    //que hará una petición GET a la URL /api/amigos y devolverá una
    // Response<List<Amigo>>
    interface AmigosApiService {
        @GET("api/amigos")
        suspend fun getAmigos(): Response<List<Amigo>>

        // Ejercicio 10
        @PUT("api/amigo/{id}")
        suspend fun updateAmigoPosition(
            @Path("id") amigoId: Int,
            @Body payload: LocationPayload
        ): Response<Amigo>

        // Ejercicio 11
        @GET("api/amigo/byName/{name}")
        suspend fun getAmigoByName(@Path("name") name: String): Response<Amigo>

        // Ejercicio 17
        @PUT("api/amigo/{id}")
        suspend fun updateAmigoDeviceToken(
            @Path("id") amigoId: Int,
            @Body payload: DeviceTokenPayload
        ): Response<Amigo>
    }

    data class LocationPayload(val lati: Double, val longi: Double)

    data class DeviceTokenPayload(val device: String)

    //Crea un object RetrofitClient basándote en el que escribiste
    // en la sesión anterior para el conversor de divisas, pero ahora
    // la URL base será la que te proporciona ngrok, y el campo api
    // hará uso de AmigosApiService.
    // Singleton con el cliente Retrofit, igual que en el conversor de divisas
    object RetrofitClient {
        // URL que te da ngrok (cámbiala cada vez que lances ngrok). Debe acabar en "/"
        private const val BASE_URL = "https://headroom-barometer-overload.ngrok-free.dev/"

        private val retrofit by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        val api: AmigosApiService by lazy {
            retrofit.create(AmigosApiService::class.java)
        }
    }

}