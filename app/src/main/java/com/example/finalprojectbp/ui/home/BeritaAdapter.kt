package com.example.finalprojectbp.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.finalprojectbp.R
import com.example.finalprojectbp.data.entity.Berita

class BeritaAdapter(private var beritaList: List<Berita>, private val loggedInUsername: String) : RecyclerView.Adapter<BeritaAdapter.BeritaViewHolder>() {

    var onDeleteClick: ((Berita) -> Unit)? = null
    var onEditClick: ((Berita) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BeritaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_berita, parent, false)
        return BeritaViewHolder(view)
    }

    override fun onBindViewHolder(holder: BeritaViewHolder, position: Int) {
        val berita = beritaList[position]
        holder.title.text = berita.judul
        holder.description.text = berita.deskripsi

        if (berita.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(Uri.parse(berita.imageUrl))
                .into(holder.image)
        } else {
            holder.image.setImageResource(R.drawable.logo_login)
        }

        // Show edit and delete icons only if the logged-in user is the creator
        if (berita.creatorUsername == loggedInUsername) {
            holder.editIcon.visibility = View.VISIBLE
            holder.deleteIcon.visibility = View.VISIBLE

            holder.editIcon.setOnClickListener {
                onEditClick?.invoke(berita)
            }
            
            holder.deleteIcon.setOnClickListener { view ->
                AlertDialog.Builder(view.context)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_message)
                    .setPositiveButton(R.string.dialog_positive_button) { _, _ ->
                        onDeleteClick?.invoke(berita)
                    }
                    .setNegativeButton(R.string.dialog_negative_button, null)
                    .show()
            }
        } else {
            holder.editIcon.visibility = View.GONE
            holder.deleteIcon.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = beritaList.size

    fun updateData(newBeritaList: List<Berita>) {
        beritaList = newBeritaList
        notifyDataSetChanged()
    }

    class BeritaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.iv_berita_image)
        val title: TextView = itemView.findViewById(R.id.tv_berita_title)
        val description: TextView = itemView.findViewById(R.id.tv_berita_description)
        val editIcon: ImageView = itemView.findViewById(R.id.iv_edit)
        val deleteIcon: ImageView = itemView.findViewById(R.id.iv_delete)
    }
}