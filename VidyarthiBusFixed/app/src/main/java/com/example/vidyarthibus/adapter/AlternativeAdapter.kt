package com.example.vidyarthibus.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyarthibus.R
import com.example.vidyarthibus.model.Alternative

class AlternativeAdapter(private var alternatives: List<Alternative>) :
    RecyclerView.Adapter<AlternativeAdapter.AlternativeViewHolder>() {

    class AlternativeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAltName: TextView = view.findViewById(R.id.tvAltName)
        val tvAltArea: TextView = view.findViewById(R.id.tvAltArea)
        val tvAltPhone: TextView = view.findViewById(R.id.tvAltPhone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlternativeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_alternative, parent, false)
        return AlternativeViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlternativeViewHolder, position: Int) {
        val alt = alternatives[position]
        holder.tvAltName.text = alt.name
        holder.tvAltArea.text = alt.area
        holder.tvAltPhone.text = "\uD83D\uDCDE ${alt.phone}"

        holder.tvAltPhone.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${alt.phone}"))
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = alternatives.size

    fun updateData(newAlternatives: List<Alternative>) {
        // Use DiffUtil for efficient updates instead of notifyDataSetChanged()
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = alternatives.size
            override fun getNewListSize() = newAlternatives.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                alternatives[oldPos].phone == newAlternatives[newPos].phone
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                alternatives[oldPos] == newAlternatives[newPos]
        })
        this.alternatives = newAlternatives
        diff.dispatchUpdatesTo(this)
    }
}
