package com.example.appsdokter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BantuanTentangActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bantuan_tentang)

        StatusBars.apply(this, findViewById(android.R.id.content))

        // TOMBOL KEMBALI
        findViewById<ImageView>(R.id.btnBackBantuan).setOnClickListener {
            finish()
        }

        // DATA FAQ
        val faqData = listOf(
            Triple(R.id.faq1, R.id.faqQuestion1, R.id.faqAnswer1),
            Triple(R.id.faq2, R.id.faqQuestion2, R.id.faqAnswer2),
            Triple(R.id.faq3, R.id.faqQuestion3, R.id.faqAnswer3),
            Triple(R.id.faq4, R.id.faqQuestion4, R.id.faqAnswer4)
        )

        // MENGATUR FAQ AGAR BISA DIBUKA DAN DITUTUP
        faqData.forEach { (rowId, questionId, answerId) ->

            val row = findViewById<LinearLayout>(rowId)
            val question = findViewById<LinearLayout>(questionId)
            val answer = findViewById<TextView>(answerId)

            val arrow = question.getChildAt(1) as TextView

            question.setOnClickListener {
                val sedangTerbuka = answer.visibility == View.VISIBLE

                answer.visibility = if (sedangTerbuka) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

                arrow.text = if (sedangTerbuka) "⌄" else "⌃"
            }
        }

        // PENCARIAN FAQ
        val etCari = findViewById<EditText>(R.id.etCariBantuan)

        etCari.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                val kataKunci = s.toString().trim()

                faqData.forEach { (rowId, questionId, answerId) ->

                    val row = findViewById<LinearLayout>(rowId)
                    val question = findViewById<LinearLayout>(questionId)
                    val answer = findViewById<TextView>(answerId)

                    val judulPertanyaan =
                        (question.getChildAt(0) as TextView).text.toString()

                    val cocok = judulPertanyaan.contains(
                        kataKunci,
                        ignoreCase = true
                    )

                    row.visibility = if (cocok) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                    // Tutup jawaban ketika pencarian berubah
                    answer.visibility = View.GONE
                    (question.getChildAt(1) as TextView).text = "⌄"
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        // KEBIJAKAN PRIVASI
        findViewById<LinearLayout>(R.id.btnKebijakanPrivasi)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Halaman Kebijakan Privasi belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // SYARAT DAN KETENTUAN
        findViewById<LinearLayout>(R.id.btnSyaratKetentuan)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Halaman Syarat dan Ketentuan belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
