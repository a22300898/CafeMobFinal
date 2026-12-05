package com.example.cafemob

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.PixelCopy
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.android.volley.Request
import org.json.JSONObject

class iniciosesion : AppCompatActivity() {
    lateinit var usuario: EditText
    lateinit var contra: EditText
    lateinit var inicio: Button
    lateinit var archivo: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iniciosesion)

        usuario = findViewById<EditText>(R.id.edusu)
        contra = findViewById<EditText>(R.id.edcontra)
        inicio = findViewById<Button>(R.id.btninicio)

        inicio.setOnClickListener { iniciar() }

        archivo = getSharedPreferences("sesion",Context.MODE_PRIVATE)


    }

    fun iniciar() {
        val url = "http://192.168.84.2/bd/ingreso2.php"

        val parametros = JSONObject()
        parametros.put("usr", usuario.text.toString())
        parametros.put("pass", contra.text.toString())

        val pet = JsonObjectRequest(
            Request.Method.POST, url,parametros,
            { response -> Log.d("RESPUESTA", response.toString())

                Toast.makeText(this, response.toString(), Toast.LENGTH_LONG).show()

                // Si el campo "usr" de la respuesta es distinto de -1, el login fue correcto
                if (response.getInt("usr") != -1) {
                    // Prepara el paso a la pantalla principal
                    val i = Intent(this,MainActivity::class.java)
                    // Abre el editor del archivo SharedPreferences "sesion"
                    val editor = archivo.edit()
                    // Guarda el id del usuario para usarlo después
                    editor.putInt("id_usuario", response.getInt("usr"))
                    // Confirma el guardado (sin apply no se guarda)
                    editor.apply()

                    startActivity(i)
                    // Cierra la pantalla de login para que no se pueda volver con el botón atrás
                    finish()
                }
            },
            { error ->
                Log.e("ERROR_VALLEY", error.toString())
                Toast.makeText(this, error.toString(), Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(pet)

        /*if (usuario.text.toString() == "Usuario" && contra.text.toString() == "12345") {
            val inicio = Intent(this, MainActivity::class.java)
            val editor = archivo.edit()
            editor.putString("usuario", "Usuario")
            editor.putString("contra", "12345")
            editor.putBoolean("valido", true)
            editor.apply()

            startActivity(inicio)
        } else {
            usuario.setText("")
            contra.setText("")

            Toast.makeText(this, "Usuario o contraseña no valida", Toast.LENGTH_LONG).show()
        }*/
    }
}