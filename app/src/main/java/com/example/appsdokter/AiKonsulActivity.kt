package com.example.appsdokter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class AiKonsulActivity : AppCompatActivity() {

    private val attachmentListKonsul = mutableListOf<Uri>()
    private var attachmentAdapterKonsul: AttachmentAdapter? = null

    // Pilih file/gambar (sama seperti halaman chat AI)
    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            attachmentListKonsul.add(it)
            attachmentAdapterKonsul?.notifyDataSetChanged()
            findViewById<RecyclerView>(R.id.rvAttachmentsKonsul).visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_konsul)

        val pesan = findViewById<EditText>(R.id.et_ai_message)
        val kirim = findViewById<ImageButton>(R.id.btnKirimChat)
        val lampiran = findViewById<ImageView>(R.id.btnLampiran)
        val scroll = findViewById<ScrollView>(R.id.konsulScrollView)

        // Scroll ke kolom input saat fokus (agar tidak tertutup keyboard)
        pesan.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                scroll.postDelayed({ scroll.fullScroll(View.FOCUS_DOWN) }, 250)
            }
        }
        val attachmentRecyclerView = findViewById<RecyclerView>(R.id.rvAttachmentsKonsul)
        attachmentAdapterKonsul = AttachmentAdapter(attachmentListKonsul) { uri ->
            attachmentListKonsul.remove(uri)
            attachmentAdapterKonsul?.notifyDataSetChanged()
            if (attachmentListKonsul.isEmpty()) {
                findViewById<RecyclerView>(R.id.rvAttachmentsKonsul).visibility = View.GONE
            }
        }
        attachmentRecyclerView.adapter = attachmentAdapterKonsul
        attachmentRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        kirim.setOnClickListener {
            val isiPesan = pesan.text.toString().trim()

            if (isiPesan.isNotEmpty()) {
                bukaChat(isiPesan, attachmentListKonsul.toList())
                pesan.text.clear()
                attachmentListKonsul.clear()
                attachmentAdapterKonsul?.notifyDataSetChanged()
                findViewById<RecyclerView>(R.id.rvAttachmentsKonsul).visibility = View.GONE
            } else {
                Toast.makeText(
                    this,
                    "Masukkan pesan terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        lampiran.setOnClickListener {
            showAttachmentOptions()
        }

        // --- QUICK CHAT: klik topik langsung buka percakapan dengan AI ---
        findViewById<LinearLayout>(R.id.topic_gejala).setOnClickListener {
            bukaChat("Saya ingin mengenali gejala yang saya alami. Bantu saya memahami kemungkinan penyebabnya dan saran awalnya.")
        }

        findViewById<LinearLayout>(R.id.topic_obat).setOnClickListener {
            bukaChat("Saya ingin informasi seputar obat. Bantu jelaskan cara pakai, dosis, dan efek samping yang perlu diperhatikan.")
        }

        findViewById<LinearLayout>(R.id.topic_tips).setOnClickListener {
            bukaChat("Berikan tips menjaga kesehatan sehari-hari yang praktis dan mudah dilakukan.")
        }

        findViewById<LinearLayout>(R.id.topic_dokter).setOnClickListener {
            bukaChat("Saya ingin persiapan konsultasi dokter. Bantu saya membuat daftar hal yang perlu disiapkan dan ditanyakan.")
        }

        setupBottomNav(R.id.navAiKonsul)
    }

    private fun bukaChat(pesanAwal: String, lampiran: List<Uri> = emptyList()) {
        val intent = Intent(this, AiConversationActivity::class.java)
        intent.putExtra("INITIAL_MESSAGE", pesanAwal)
        intent.putStringArrayListExtra("ATTACHMENTS", lampiran.map { it.toString() }.toCollection(ArrayList()))
        startActivity(intent)
        applyTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun showAttachmentOptions() {
        val dialog = BottomSheetDialog(this)
        val view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_attachment, null)
        view.findViewById<android.widget.Button>(R.id.btn_option_gallery).setOnClickListener {
            pickFileLauncher.launch("image/*"); dialog.dismiss()
        }
        view.findViewById<android.widget.Button>(R.id.btn_option_file).setOnClickListener {
            pickFileLauncher.launch("application/pdf"); dialog.dismiss()
        }
        dialog.setContentView(view)
        dialog.show()
    }
}