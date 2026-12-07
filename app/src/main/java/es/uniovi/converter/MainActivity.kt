package es.uniovi.converter

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.widget.EditText
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URL
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var editTextEuros: EditText
    private lateinit var editTextDollars: EditText

    // Nueva declaración: el viewModel
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        editTextEuros = findViewById(R.id.editTextEuros)
        editTextDollars = findViewById(R.id.editTextDollars)
        viewModel.fetchExchangeRate()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Se llama cuando el usuario pulsa el botón
    fun onClickToDollars(view: View) {
        // Hacer algo en respuesta a la pulsación
        val factor = viewModel.euroToDollar
        convert(editTextEuros, editTextDollars, factor)
    }

    fun onClickToEuros(view: View) {
        // Hacer algo en respuesta a la pulsación
        val factor = viewModel.euroToDollar
        convert(editTextDollars, editTextEuros, 1/factor)
    }

    private fun convert(source: EditText, destination: EditText, factor: Double) {
        val text = source.text.toString()
        val value = text.toDoubleOrNull()
        if (value == null) {
            destination.setText("")
            return
        }
        destination.setText((value * factor).toString())
    }

}

