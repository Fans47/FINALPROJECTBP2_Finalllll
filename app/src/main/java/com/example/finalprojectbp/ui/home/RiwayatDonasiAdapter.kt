package com.example.finalprojectbp.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.entity.Donasi

class RiwayatDonasiAdapter(private var historyList: List<Donasi>) : RecyclerView.Adapter<RiwayatDonasiAdapter.HistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_riwayat_donasi, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val historyItem = historyList[position]
        holder.header.text = "${android.text.format.DateFormat.format("dd MMM yyyy", historyItem.tanggal)}, Donasi"
        holder.body.text = "Anda berdonasi sebesar Rp ${historyItem.jumlahDonasi}. Pesan: '${historyItem.pesan}'"
    }

    override fun getItemCount(): Int = historyList.size

    fun updateData(newList: List<Donasi>) {
        historyList = newList
        notifyDataSetChanged()
    }

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val header: TextView = itemView.findViewById(R.id.tv_history_header)
        val body: TextView = itemView.findViewById(R.id.tv_history_body)
    }
}