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
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import datos
import org.json.JSONObject

class modificar : AppCompatActivity() {

    private lateinit var NombreMOD: EditText
    private lateinit var CorreoMOD: EditText
    private lateinit var NumTelMOD: EditText
    private lateinit var SaveChMOD: Button
    private lateinit var NextMOD: Button
    private lateinit var PrevMOD: Button
    private lateinit var TipoBMOD: Spinner
    private lateinit var SizeMOD: Spinner
    private lateinit var LlevarMOD: CheckBox
    private lateinit var ObsMOD: EditText
    private lateinit var TotalMOD: EditText
    private lateinit var FechapedMOD: EditText
    private lateinit var HorapedMOD: EditText

    private var currentNode: Node? = null
    private lateinit var archivo: SharedPreferences

    private val tipob = arrayOf("Espresso", "Americano", "Cappuccino", "Latte")
    private val size = arrayOf("Small", "Medium", "Big")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_modificar)

        NombreMOD = findViewById(R.id.nombreMod)
        CorreoMOD = findViewById(R.id.correoMod)
        NumTelMOD = findViewById(R.id.numtelMod)
        SaveChMOD = findViewById(R.id.btnSaveCh)
        NextMOD = findViewById(R.id.btnNext)
        PrevMOD = findViewById(R.id.btnPrev)
        TipoBMOD = findViewById(R.id.tipobebidaMod)
        SizeMOD = findViewById(R.id.sizeMod)
        LlevarMOD = findViewById(R.id.llevarcheckMod)
        ObsMOD = findViewById(R.id.observacionesMod)
        TotalMOD = findViewById(R.id.totalMod)
        FechapedMOD = findViewById(R.id.fechpedMod)
        HorapedMOD = findViewById(R.id.horapedMod)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        archivo = getSharedPreferences("sesion", Context.MODE_PRIVATE)

        TipoBMOD.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipob)
        SizeMOD.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, size)

        NextMOD.setOnClickListener { moveToNextNode() }
        PrevMOD.setOnClickListener { moveToPreviousNode() }
        SaveChMOD.setOnClickListener { saveCurrentNode() }

        cargarPedidosDesdeBD()
    }

    class Node(var itemData: datos) {
        var next: Node? = null
        var prev: Node? = null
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

                    val headNode = buildCircularLinkedList(pedidos.listapedidos)
                    if (headNode != null) {
                        currentNode = headNode
                        displayCurrentNode()
                    } else {
                        Toast.makeText(this, "No hay pedidos para modificar", Toast.LENGTH_LONG).show()
                    }
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión: $error", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun buildCircularLinkedList(list: MutableList<datos>): Node? {
        if (list.isEmpty()) return null

        val head = Node(list[0])
        var currentPointer = head

        for (i in 1 until list.size) {
            val newNode = Node(list[i])
            currentPointer.next = newNode
            newNode.prev = currentPointer
            currentPointer = newNode
        }

        currentPointer.next = head
        head.prev = currentPointer

        return head
    }

    private fun validarCampos(): Boolean {
        val hayVacios = NombreMOD.text.isEmpty() ||
                CorreoMOD.text.isEmpty() ||
                NumTelMOD.text.isEmpty() ||
                TotalMOD.text.isEmpty() ||
                FechapedMOD.text.isEmpty() ||
                HorapedMOD.text.isEmpty()

        if (hayVacios) {
            Toast.makeText(this, "Faltan datos", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }
    private fun displayCurrentNode() {
        currentNode?.let { node ->
            val data = node.itemData
            NombreMOD.setText(data.nombre)
            CorreoMOD.setText(data.correo)
            NumTelMOD.setText(data.numerotel)
            LlevarMOD.isChecked = data.llevar
            ObsMOD.setText(data.obser)
            TotalMOD.setText(data.costo.toInt().toString())
            FechapedMOD.setText(data.fechpe)
            HorapedMOD.setText(data.horape)

            val tipoIndex = tipob.indexOf(data.tipobebida)
            if (tipoIndex >= 0) TipoBMOD.setSelection(tipoIndex)

            val cantIndex = size.indexOf(data.size)
            if (cantIndex >= 0) SizeMOD.setSelection(cantIndex)
        }
    }

    private fun moveToNextNode() {
        currentNode = currentNode?.next
        displayCurrentNode()
    }

    private fun moveToPreviousNode() {
        currentNode = currentNode?.prev
        displayCurrentNode()
    }

    private fun saveCurrentNode() {
        if (!validarCampos()) return
        currentNode?.let { node ->
            val nombreOrig = node.itemData.nombre
            val fechpeOrig = node.itemData.fechpe
            val horapeOrig = node.itemData.horape

            val updatedData = datos(
                nombre = NombreMOD.text.toString(),
                correo = CorreoMOD.text.toString(),
                numerotel = NumTelMOD.text.toString(),
                costo = TotalMOD.text.toString().toDoubleOrNull() ?: 0.0,
                tipobebida = TipoBMOD.selectedItem.toString(),
                llevar = LlevarMOD.isChecked,
                size = SizeMOD.selectedItem.toString(),
                obser = ObsMOD.text.toString(),
                fechpe = FechapedMOD.text.toString(),
                horape = HorapedMOD.text.toString()
            )

            val url = "http://192.168.56.1/bd/modificar.php"
            val jsonObject = JSONObject().apply {
                put("nombre", updatedData.nombre)
                put("correo", updatedData.correo)
                put("numerotel", updatedData.numerotel)
                put("costo", updatedData.costo.toInt())
                put("tipobebida", updatedData.tipobebida)
                put("llevar", if (updatedData.llevar) 1 else 0)
                put("size", updatedData.size)
                put("obser", updatedData.obser)
                put("fechpe", updatedData.fechpe)
                put("horape", updatedData.horape)
                put("nombre_orig", nombreOrig)
                put("fechpe_orig", fechpeOrig)
                put("horape_orig", horapeOrig)
            }

            val request = JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonObject,
                { response ->
                    if (response.optBoolean("estado", false)) {
                        val index = pedidos.listapedidos.indexOfFirst { it == node.itemData }
                        if (index != -1) {
                            pedidos.listapedidos[index] = updatedData
                        }
                        node.itemData = updatedData
                        Toast.makeText(
                            this,
                            response.optString("mensaje", "Cambios guardados"),
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            this,
                            response.optString("mensaje", "No se pudo modificar"),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Error al modificar: $error", Toast.LENGTH_LONG).show()
                }
            )
            Volley.newRequestQueue(this).add(request)
        }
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
        if(item.itemId == R.id.opt3){
            Toast.makeText(this, "Ya estas en la opcion", Toast.LENGTH_LONG).show()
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