package com.example.appsdokter

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView

class IdentitasAlamatActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_identitas_alamat)

        StatusBars.apply(this, findViewById(android.R.id.content))

        findViewById<ImageView>(R.id.btnBackIdentitas).setOnClickListener {
            finish()
        }
    }
}