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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class AiKonsulFragment : Fragment(R.layout.activity_ai_konsul) {

    private val attachmentListKonsul = mutableListOf<Uri>()
    private var attachmentAdapterKonsul: AttachmentAdapter? = null

    // Pilih file/gambar (sama seperti halaman chat AI)
    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            attachmentListKonsul.add(it)
            attachmentAdapterKonsul?.notifyDataSetChanged()
            view?.findViewById<RecyclerView>(R.id.rvAttachmentsKonsul)?.visibility = View.VISIBLE
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pesan = view.findViewById<EditText>(R.id.et_ai_message)
        val kirim = view.findViewById<ImageButton>(R.id.btnKirimChat)
        val lampiran = view.findViewById<ImageView>(R.id.btnLampiran)

        // Lampiran
        val attachmentRecyclerView = view.findViewById<RecyclerView>(R.id.rvAttachmentsKonsul)
        attachmentAdapterKonsul = AttachmentAdapter(attachmentListKonsul) { uri ->
            attachmentListKonsul.remove(uri)
            attachmentAdapterKonsul?.notifyDataSetChanged()
            if (attachmentListKonsul.isEmpty()) {
                attachmentRecyclerView.visibility = View.GONE
            }
        }
        attachmentRecyclerView.adapter = attachmentAdapterKonsul
        attachmentRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        kirim.setOnClickListener {
            val isiPesan = pesan.text.toString().trim()
            if (isiPesan.isNotEmpty()) {
                bukaChat(isiPesan, attachmentListKonsul.toList())
                pesan.text.clear()
                attachmentListKonsul.clear()
                attachmentAdapterKonsul?.notifyDataSetChanged()
                attachmentRecyclerView.visibility = View.GONE
            } else {
                Toast.makeText(requireContext(), "Masukkan pesan terlebih dahulu", Toast.LENGTH_SHORT).show()
            }
        }

        lampiran.setOnClickListener {
            showAttachmentOptions()
        }

        view.findViewById<LinearLayout>(R.id.topic_gejala).setOnClickListener {
            bukaChat("Saya ingin mengenali gejala yang saya alami. Bantu saya memahami kemungkinan penyebabnya dan saran awalnya.")
        }

        view.findViewById<LinearLayout>(R.id.topic_obat).setOnClickListener {
            bukaChat("Saya ingin informasi seputar obat. Bantu jelaskan cara pakai, dosis, dan efek samping yang perlu diperhatikan.")
        }

        view.findViewById<LinearLayout>(R.id.topic_tips).setOnClickListener {
            bukaChat("Berikan tips menjaga kesehatan sehari-hari yang praktis dan mudah dilakukan.")
        }

        view.findViewById<LinearLayout>(R.id.topic_dokter).setOnClickListener {
            bukaChat("Saya ingin persiapan konsultasi dokter. Bantu saya membuat daftar hal yang perlu disiapkan dan ditanyakan.")
        }
    }

    private fun bukaChat(pesanAwal: String, lampiran: List<Uri> = emptyList()) {
        val intent = Intent(requireContext(), AiConversationActivity::class.java)
        intent.putExtra("INITIAL_MESSAGE", pesanAwal)
        intent.putStringArrayListExtra("ATTACHMENTS", lampiran.map { it.toString() }.toCollection(ArrayList()))
        startActivity(intent)
    }

    private fun showAttachmentOptions() {
        val dialog = BottomSheetDialog(requireContext())
        val sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_attachment, null)
        sheetView.findViewById<android.widget.Button>(R.id.btn_option_gallery).setOnClickListener {
            pickFileLauncher.launch("image/*"); dialog.dismiss()
        }
        sheetView.findViewById<android.widget.Button>(R.id.btn_option_file).setOnClickListener {
            pickFileLauncher.launch("application/pdf"); dialog.dismiss()
        }
        dialog.setContentView(sheetView)
        dialog.show()
    }
}