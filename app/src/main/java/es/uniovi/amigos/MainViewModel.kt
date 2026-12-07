package es.uniovi.amigos

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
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
}