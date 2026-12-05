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

class creadores : AppCompatActivity() {
    lateinit var archivo : SharedPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_creadores)

        val toolbar : Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        archivo = getSharedPreferences(
            "sesion",
            Context.MODE_PRIVATE
        )
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.getItemId() == R.id.opt1) {
            val Registros = Intent(this, MainActivity::class.java)
            startActivity(Registros)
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
        }
        if (item.getItemId() == R.id.opt6){
            Toast.makeText(this, "Ya estas en la opcion", Toast.LENGTH_LONG).show()
        }
        if (item.getItemId() == R.id.opt7){
            val contacto = Intent(this, contacto::class.java)
            startActivity(contacto)
        }
        return super.onOptionsItemSelected(item)
    }
}