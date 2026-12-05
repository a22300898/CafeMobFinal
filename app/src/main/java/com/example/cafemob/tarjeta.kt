package com.example.cafemob

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class tarjeta : AppCompatActivity() {
    private val REQUEST_CALL = 1
    lateinit var NombreC : TextView
    lateinit var CorreoC: TextView
    lateinit var NumTelC: TextView
    lateinit var Marcar: Button
    lateinit var TipoBC: TextView
    lateinit var SizeC: TextView
    lateinit var LlevarC: TextView
    lateinit var ObsC: TextView
    lateinit var TotalC: TextView
    lateinit var FechaC: TextView
    lateinit var HoraC: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tarjeta)
        NombreC = findViewById<TextView>(R.id.nombreCard)
        CorreoC = findViewById<TextView>(R.id.correoCard)
        NumTelC = findViewById<TextView>(R.id.numtelCard)
        Marcar = findViewById<Button>(R.id.btnMarcar)
        TipoBC = findViewById<TextView>(R.id.tipobebidaCard)
        SizeC = findViewById<TextView>(R.id.sizeCard)
        LlevarC = findViewById<TextView>(R.id.llevarCard)
        ObsC = findViewById<TextView>(R.id.observacionesCard)
        TotalC = findViewById<TextView>(R.id.totalCard)
        FechaC = findViewById<TextView>(R.id.fechapediCard)
        HoraC = findViewById<TextView>(R.id.horapedCard)

        Marcar.setOnClickListener { marcar() }

        val posicion: Int
        posicion=intent.getIntExtra("pos", -1)
        val item=pedidos.listapedidos[posicion]
        NombreC.text=item.nombre
        CorreoC.text=item.correo
        NumTelC.text=item.numerotel
        TipoBC.text=item.tipobebida
        SizeC.text=item.size
        LlevarC.text=if(item.llevar) "Si" else "No"
        ObsC.text=item.obser
        TotalC.text=item.costo.toString()
        FechaC.text=item.fechpe
        HoraC.text=item.horape

    }

    fun marcar() {
        if(ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE)!= PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this,arrayOf(android.Manifest.permission.CALL_PHONE),REQUEST_CALL)
        }
        else{
            val intent = Intent(Intent.ACTION_CALL)
            intent.data=Uri.parse("tel:"+NumTelC.text.toString())
            startActivity(intent)
        }
    }
}