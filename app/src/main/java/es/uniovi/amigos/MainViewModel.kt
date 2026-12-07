package es.uniovi.amigos

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private var userName: String? = null

    // Id del usuario. Es Int? porque al principio no tiene valor (null).
    // No es private porque la Activity necesitará leerla más adelante.
    var userId: Int? = null

    private val locationFlow = application.createLocationFlow()

    // Privada: Solo el ViewModel puede modificar esta lista
    private val _amigosList = MutableLiveData<List<Model.Amigo>>()

    // Pública: La Activity la "verá", pero no podrá modificarla
    val amigosList: LiveData<List<Model.Amigo>> = _amigosList

    init {
        Log.d("MainViewModel", "MainViewModel created")
        startPolling() // Empezamos el polling
    }

    fun getAmigosList() {
        viewModelScope.launch {
            try {
                // Código que usa retrofit para inicializar amigosList

                //Declare una variable response que reciba la
                // respuesta de la llamada a RetrofitClient.api.getAmigos()
                val response = Model.RetrofitClient.api.getAmigos()

                //Compruebe si response.isSuccessful (imprime por el logcat un
                // mensaje de error si no, y retorna), o asigna a amigosList
                // el cuerpo de la respuesta (response.body()) si hubo éxito.
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error al obtener amigos: ${response.code()}")
                    return@launch
                }

                // Ejercicio 5: ya no se asigna a amigosList (es de solo lectura);
                // se publica el valor en el MutableLiveData, lo que notifica a los observadores
                val body = response.body()

                //Mira si amigosList es nula (imprime un mensaje de error si lo es,
                // y retorna), o imprime por el logcat la lista de amigos recibida
                // si no es nula. Para imprimir la lista desde Kotlin no necesitas
                // iterar por ella, basta algo como Log.d("MainViewModel", "Amigos: $amigosList")
                if (body == null) {
                    Log.e("MainViewModel", "La lista de amigos recibida es nula: ${response.code()}")
                    return@launch
                }

                _amigosList.setValue(body)
                Log.d("MainViewModel", "Amigos $body")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error al obtener amigos", e)
            }
        }
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                Log.d("Polling", "Timer disparado, pidiendo amigos...")
                getAmigosList()
                delay(5000)
            }
        }
    }

    fun startLocationUpdates() {
        // Lanzamos una corutina para consumir asíncronamente del Flow
        viewModelScope.launch {
            locationFlow.collect { result ->
                // Este bloque se llamará cada vez que el Flow emita un valor
                if (result is LocationResult.NewLocation) {
                    val location = result.location
                    Log.d("GPS", "Nueva ubicación: ${location.latitude}, ${location.longitude}")

                    // Ejercicio 14: usar userId en lugar del id=1 fijo.
                    // Si todavía no tenemos el id del usuario, no se hace el PUT.
                    userId?.let { idNoNulo ->
                        try {
                            val payload = Model.LocationPayload(location.latitude, location.longitude)
                            val response = Model.RetrofitClient.api.updateAmigoPosition(idNoNulo, payload)
                            if (response.isSuccessful) {
                                Log.d("GPS", "Posición actualizada en el backend")
                            } else {
                                Log.e("GPS", "Error al actualizar posición: ${response.code()}")
                            }
                        } catch (e: Exception) {
                            Log.e("GPS", "Excepción al actualizar posición", e)
                        }
                    }
                } else if (result is LocationResult.ProviderDisabled) {
                    Log.w("GPS", "El proveedor de GPS está desactivado.")
                } else if (result is LocationResult.PermissionDenied) {
                    Log.e("GPS", "Permiso de ubicación denegado.")
                }
            }
        }
    }

    fun setUserName(name: String) {
        userName = name
        Log.d("MainViewModel", "Nombre de usuario establecido: $userName")

        // Esta función se ejecuta desde el hilo GUI, así que la llamada
        // a la API REST va dentro de un viewModelScope.launch
        viewModelScope.launch {
            try {
                val response = Model.RetrofitClient.api.getAmigoByName(name)
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error al obtener el amigo $name: ${response.code()}")
                    return@launch
                }
                val amigo = response.body()
                if (amigo == null) {
                    Log.e("MainViewModel", "La respuesta para $name no tiene cuerpo")
                    return@launch
                }
                // Extraer el id del objeto Amigo y guardarlo en userId
                userId = amigo.id
                Log.d("MainViewModel", "Id del usuario $name: $userId")

                // Ejercicio 16: obtener el token del dispositivo (pausa hasta recibirlo)
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d("MainViewModel", "Usuario: $userName, Id: $userId, Token: $token")

            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al obtener el id de $name", e)
            }
        }
    }
}