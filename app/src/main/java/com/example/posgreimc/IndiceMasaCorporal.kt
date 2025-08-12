package com.example.posgreimc

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.posgreimc.databinding.ActivityIndiceMasaCorporalBinding
import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import java.io.IOException

class IndiceMasaCorporal : AppCompatActivity() {
    private lateinit var binding: ActivityIndiceMasaCorporalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIndiceMasaCorporalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCalcular.setOnClickListener {
            val cc = binding.etCC.text.toString().trim()
            val nombre = binding.etNombre.text.toString().trim()
            val apellido = binding.etApellido.text.toString().trim()
            val edad = binding.etEdad.text.toString().toIntOrNull()
            val genero = binding.etGenero.text.toString().trim()
            val peso = binding.etPeso.text.toString().toDoubleOrNull()
            val altura = binding.etAltura.text.toString().toDoubleOrNull()

            if (cc.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || edad == null || genero.isEmpty() ||
                peso == null || altura == null || altura <= 0) {
                Toast.makeText(this, "Por favor completa todos los campos correctamente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val generoValido = genero.equals("Femenino", ignoreCase = true) || genero.equals("Masculino", ignoreCase = true)
            if (!generoValido) {
                Toast.makeText(this, "El género debe ser 'Femenino' o 'Masculino'", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imc = peso / (altura * altura)
            binding.tvResultado.text = "IMC: %.2f".format(imc)
            binding.tvClasificacion.text = "Clasificación: ${clasificarIMC(imc)}"

            val registro = RegistroIMC(cc, nombre, apellido, edad, genero, peso, altura)
            enviarRegistroAlBackend(registro)
        }
    }

    private fun clasificarIMC(imc: Double): String {
        return when {
            imc < 18.5 -> "Bajo peso"
            imc < 25.0 -> "Peso normal"
            imc < 30.0 -> "Sobrepeso"
            else -> "Obesidad"
        }
    }

    private fun enviarRegistroAlBackend(registro: RegistroIMC) {
        val gson = Gson()
        val json = gson.toJson(registro)

        val client = OkHttpClient()
        val mediaType = "application/json".toMediaType()
        val body = RequestBody.create(mediaType, json)

        val request = Request.Builder()
            .url("https://posgreimcnube.onrender.com/imc")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@IndiceMasaCorporal, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@IndiceMasaCorporal, "Registro enviado correctamente", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@IndiceMasaCorporal, "Error al enviar: ${response.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}