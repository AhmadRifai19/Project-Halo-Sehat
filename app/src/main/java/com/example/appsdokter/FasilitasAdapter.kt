package com.example.appsdokter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class Fasilitas(
    val nama: String,
    val alamat: String,
    val jarak: String
)

class FasilitasAdapter(
    private val data: List<Fasilitas>,
    private val onSelected: (Fasilitas) -> Unit
) : RecyclerView.Adapter<FasilitasAdapter.ViewHolder>() {

    var selectedPosition = -1

    inner class ViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val card: View = view.findViewById(R.id.cardFasilitas)
        val nama: TextView = view.findViewById(R.id.txtNamaFasilitas)
        val alamat: TextView = view.findViewById(R.id.txtAlamatFasilitas)
        val jarak: TextView = view.findViewById(R.id.txtJarakFasilitas)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fasilitas, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = data[position]

        holder.nama.text = item.nama
        holder.alamat.text = item.alamat
        holder.jarak.text = item.jarak

        // Mengatur warna kartu sesuai pilihan
        holder.card.isSelected = position == selectedPosition

        holder.card.setOnClickListener {

            val newPosition = holder.bindingAdapterPosition

            if (newPosition == RecyclerView.NO_POSITION) {
                return@setOnClickListener
            }

            val oldPosition = selectedPosition
            selectedPosition = newPosition

            if (oldPosition != -1) {
                notifyItemChanged(oldPosition)
            }

            notifyItemChanged(selectedPosition)

            onSelected(data[selectedPosition])
        }
    }

    override fun getItemCount(): Int = data.size
}
