package com.example.cafemob

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import datos
import com.android.volley.Request
import org.json.JSONException
import org.json.JSONObject
import pedidos.listapedidos

class MainActivity : AppCompatActivity() {

    lateinit var Nombre : EditText
    lateinit var Correo: EditText
    lateinit var NumTel: EditText
    lateinit var Guardar: Button
    lateinit var Ver: Button
    lateinit var TipoB: Spinner
    lateinit var Size: Spinner
    lateinit var Llevar: CheckBox
    lateinit var Obs: EditText
    lateinit var Total : EditText
    lateinit var Fechaped: EditText
    lateinit var Horaped: EditText
    lateinit var archivo : SharedPreferences


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        Nombre = findViewById<EditText>(R.id.nombreMain)
        Correo = findViewById<EditText>(R.id.correoMain)
        NumTel = findViewById<EditText>(R.id.numtelMain)
        Guardar = findViewById<Button>(R.id.guardarMain)
        Ver = findViewById<Button>(R.id.verMain)
        TipoB = findViewById<Spinner>(R.id.tipobebidaMain)
        Size = findViewById<Spinner>(R.id.sizeMain)
        Llevar = findViewById<CheckBox>(R.id.llevarcheckMain)
        Obs = findViewById<EditText>(R.id.observacionesMain)
        Total = findViewById<EditText>(R.id.totalMain)
        Fechaped = findViewById<EditText>(R.id.fechpedMain)
        Horaped = findViewById<EditText>(R.id.horapedMain)
        val toolbar : Toolbar=findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        archivo = getSharedPreferences(
            "sesion",
            Context.MODE_PRIVATE
        )

        val tipob = arrayOf("Espresso", "Americano", "Cappuccino", "Latte")
        val size = arrayOf("Small", "Medium", "Big")

        Guardar.setOnClickListener{ guardar() }
        Ver.setOnClickListener { ver() }

        TipoB.adapter= ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipob)
        Size.adapter= ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, size)
    }

    fun ver() {
        var mostrar= Intent(this, ver::class.java)
        startActivity(mostrar)
    }

    fun guardar() {
        if (Nombre.text.toString().isEmpty() ||
            Correo.text.toString().isEmpty() ||
            NumTel.text.toString().isEmpty() ||
            Fechaped.text.toString().isEmpty() ||
            Horaped.text.toString().isEmpty() ||
            Total.text.toString().isEmpty()
        ) {
            Toast.makeText(this, "Faltan datos", Toast.LENGTH_SHORT).show()
            return
        }
        val info = datos(
            nombre = Nombre.text.toString(),
            correo = Correo.text.toString(),
            numerotel = NumTel.text.toString(),
            costo = Total.text.toString().toDoubleOrNull()?:0.0,
            tipobebida = TipoB.selectedItem.toString(),
            llevar = Llevar.isChecked,
            size = Size.selectedItem.toString(),
            obser = Obs.text.toString(),
            fechpe = Fechaped.text.toString(),
            horape = Horaped.text.toString()
        )
        listapedidos.add(info)

        val url = "http://192.168.56.1/bd/agregar.php"

        val jsonObject = JSONObject()
        try {
            jsonObject.put("nombre", info.nombre)
            jsonObject.put("correo", info.correo)
            jsonObject.put("numerotel", info.numerotel)
            jsonObject.put("costo", info.costo)
            jsonObject.put("tipobebida", info.tipobebida)
            jsonObject.put("llevar", info.llevar)
            jsonObject.put("size", info.size)
            jsonObject.put("obser", info.obser)
            jsonObject.put("fechpe", info.fechpe)
            jsonObject.put("horape", info.horape)
        } catch (e: JSONException) {
            e.printStackTrace()
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            jsonObject,
            { response ->
                Toast.makeText(
                    this,
                    response.optString("mensaje", "Pedido agregado correctamente"),
                    Toast.LENGTH_LONG
                ).show()
            },
            { error ->
                val codigo = error.networkResponse?.statusCode
                val respuesta = error.networkResponse?.data?.let {
                    String(it, Charsets.UTF_8)
                }

                Toast.makeText(
                    this,
                    "Codigo: $codigo\nRespuesta: $respuesta\nError: $error",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
        val queue = Volley.newRequestQueue(this)
        queue.add(request)
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.getItemId() == R.id.opt1) {
            Toast.makeText(this, "Ya estas en la opcion", Toast.LENGTH_LONG).show()
        }
        if (item.getItemId() == R.id.opt2) {
            val ver = Intent(this, ver::class.java)
            startActivity(ver)
        }
        if (item.getItemId() == R.id.opt3) {
            val modificar = Intent(this, modificar::class.java)
            startActivity(modificar)
        }
        if (item.getItemId() == R.id.opt4){
            val eliminar = Intent(this, eliminar::class.java)
            startActivity(eliminar)
        }
        if(item.itemId == R.id.opt5){
            if(archivo.contains("id_usuario")){
                val editor = archivo.edit()
                editor.remove("id_usuario")
                editor.commit()

                val x = Intent(this, iniciosesion::class.java)
                startActivity(x)
                finish()
            }
            /*val Logout = Intent(this, iniciosesion::class.java)
            startActivity(Logout)*/
        }
        if (item.getItemId() == R.id.opt6){
            val creadores = Intent(this, creadores::class.java)
            startActivity(creadores)
        }
        if (item.getItemId() == R.id.opt7){
            val contacto = Intent(this, contacto::class.java)
            startActivity(contacto)
        }
        return super.onOptionsItemSelected(item)
    }
}