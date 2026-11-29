package com.example.appsdokter

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent

class ActivityPilihFasilitas : AppCompatActivity() {

    private lateinit var recyclerFasilitas: RecyclerView
    private lateinit var btnLanjut: Button
    private lateinit var adapter: FasilitasAdapter

    private var fasilitasTerpilih: Fasilitas? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_fasilitas)

        recyclerFasilitas = findViewById(R.id.recyclerFasilitas)
        btnLanjut = findViewById(R.id.btnLanjut)

        val daftarFasilitas = listOf(
            Fasilitas(
                "RS Soegaten",
                "Jl. Sogaten Manguharjo, Kota Madiun",
                "1.2 km"
            ),
            Fasilitas(
                "RS Soedono",
                "Jl. Dr. Soetomo Manguharjo, Kota Madiun",
                "1.7 km"
            ),
            Fasilitas(
                "Puskesmas Tawang",
                "Jl. Tawangrejo Kartoharjo, Kota Madiun",
                "2.1 km"
            ),
            Fasilitas(
                "Klinik Handi",
                "Jl. Merbabu Kartoharjo, Kota Madiun",
                "2.5 km"
            )
        )

        adapter = FasilitasAdapter(daftarFasilitas) { fasilitas ->
            fasilitasTerpilih = fasilitas
            btnLanjut.isEnabled = true
        }

        recyclerFasilitas.layoutManager = LinearLayoutManager(this)
        recyclerFasilitas.adapter = adapter

        btnLanjut.isEnabled = false

        btnLanjut.setOnClickListener {
            fasilitasTerpilih?.let { fasilitas ->

                val intent = Intent(
                    this,
                    BuatJanjiPoliActivity::class.java
                )

                intent.putExtra("NAMA_FASILITAS", fasilitas.nama)

                startActivity(intent)
            }
        }

        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }
    }
}
