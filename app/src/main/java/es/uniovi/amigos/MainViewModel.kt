package es.uniovi.amigos

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private var amigosList: List<Model.Amigo>? = null // Por defecto es nula

    init {
        Log.d("MainViewModel", "MainViewModel created")
    }

    fun getAmigosList() {
        viewModelScope.launch {
            // Código que usa retrofit para inicializar amigosList

            //Declare una variable response que reciba la
            // respuesta de la llamada a RetrofitClient.api.getAmigos()
            val response = Model.RetrofitClient.api.getAmigos()

            //Compruebe si response.isSuccessful (imprime por el logcat un
            // mensaje de error si no, y retorna), o asigna a amigosList
            // el cuerpo de la respuesta (response.body()) si hubo éxito.
            if (!response.isSuccessful){
                Log.e("MainViewModel", "Error al obtener amigos: ${response.code()}")
                return@launch
            }

            amigosList = response.body()

            //Mira si amigosList es nula (imprime un mensaje de error si lo es,
            // y retorna), o imprime por el logcat la lista de amigos recibida
            // si no es nula. Para imprimir la lista desde Kotlin no necesitas
            // iterar por ella, basta algo como Log.d("MainViewModel", "Amigos: $amigosList")
            if(amigosList == null){
                Log.e("MainViewModel", "La lista de amigos recibida es nula: ${response.code()}")
                return@launch
            }

            Log.d("MainViewModel", "Amigos $amigosList")
        }
    }
}