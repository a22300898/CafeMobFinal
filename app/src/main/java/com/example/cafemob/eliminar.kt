package com.example.cafemob

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import datos
import elimadapter
import org.json.JSONArray
import org.json.JSONObject

class eliminar : AppCompatActivity() {

    private lateinit var rview: RecyclerView
    private lateinit var btnElim: Button
    private lateinit var adapter: elimadapter
    private lateinit var archivo: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eliminar)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        archivo = getSharedPreferences("sesion", Context.MODE_PRIVATE)

        rview = findViewById(R.id.rview2)
        btnElim = findViewById(R.id.btnElim)

        adapter = elimadapter(pedidos.listapedidos)
        rview.layoutManager = LinearLayoutManager(this)
        rview.adapter = adapter

        btnElim.setOnClickListener { elimi() }

        cargarPedidosDesdeBD()
    }

    private fun cargarPedidosDesdeBD() {
        val url = "http://192.168.56.1/bd/ver.php"

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                if (response.optBoolean("estado", false)) {
                    val jsonArray = response.getJSONArray("pedidos")
                    pedidos.listapedidos.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val item = datos(
                            nombre = obj.optString("nombre"),
                            correo = obj.optString("correo"),
                            numerotel = obj.optString("numerotel"),
                            costo = obj.optInt("costo", 0).toDouble(),
                            tipobebida = obj.optString("tipobebida"),
                            llevar = obj.optInt("llevar", 0) == 1,
                            size = obj.optString("size"),
                            obser = obj.optString("obser"),
                            fechpe = obj.optString("fechpe"),
                            horape = obj.optString("horape")
                        )
                        pedidos.listapedidos.add(item)
                    }
                    adapter.notifyDataSetChanged()
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión: $error", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun elimi() {
        val seleccionadosArray = JSONArray()
        val itemsAEliminar = mutableListOf<datos>()

        for (item in pedidos.listapedidos) {
            if (item.marcado) {
                val obj = JSONObject().apply {
                    put("nombre", item.nombre)
                    put("fechpe", item.fechpe)
                    put("horape", item.horape)
                }
                seleccionadosArray.put(obj)
                itemsAEliminar.add(item)
            }
        }

        if (itemsAEliminar.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un pedido", Toast.LENGTH_LONG).show()
            return
        }

        val url = "http://192.168.56.1/bd/eliminar.php"
        val jsonBody = JSONObject().apply {
            put("eliminar", seleccionadosArray)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            jsonBody,
            { response ->
                if (response.optBoolean("estado", false)) {
                    pedidos.listapedidos.removeAll(itemsAEliminar)
                    adapter.notifyDataSetChanged()
                    Toast.makeText(
                        this,
                        response.optString("mensaje", "Se eliminaron los pedidos"),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        response.optString("mensaje", "No se pudieron eliminar los pedidos"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error al eliminar: $error", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if(item.itemId == R.id.opt1){
            val registros = Intent(this, MainActivity::class.java)
            startActivity(registros)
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
            Toast.makeText(this, "Ya estas en la opcion", Toast.LENGTH_LONG).show()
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