package com.example.cafemob

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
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
import pedidosadapter

class ver : AppCompatActivity() {

    private lateinit var recy: RecyclerView
    private lateinit var adapter: pedidosadapter
    private lateinit var archivo: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ver)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        archivo = getSharedPreferences("sesion", Context.MODE_PRIVATE)

        recy = findViewById(R.id.rview)
        recy.layoutManager = LinearLayoutManager(this)
        adapter = pedidosadapter(pedidos.listapedidos)
        recy.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        // Se ejecuta al abrir la pantalla y al regresar de otras actividades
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
                } else {
                    val mensaje = response.optString("mensaje", "No se pudieron obtener los pedidos")
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión: $error", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.getItemId() == R.id.opt1) {
            val Registros = Intent(this, MainActivity::class.java)
            startActivity(Registros)
        }
        if (item.getItemId() == R.id.opt2) {
            Toast.makeText(this, "Ya estas en la opcion", Toast.LENGTH_LONG).show()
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