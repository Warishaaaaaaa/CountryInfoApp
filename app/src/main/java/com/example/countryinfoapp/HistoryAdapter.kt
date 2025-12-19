package com.example.countryinfoapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class HistoryAdapter(
    private val items: List<RecentItem>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHistoryName: TextView = itemView.findViewById(R.id.tvHistoryName)
        val imgHistoryFlag: ImageView = itemView.findViewById(R.id.imgHistoryFlag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]

        holder.tvHistoryName.text = item.countryName

        Glide.with(holder.itemView.context)
            .load(item.flagUrl)
            .into(holder.imgHistoryFlag)

        holder.itemView.setOnClickListener {
            onClick(item.countryName)
        }
    }

    override fun getItemCount(): Int = items.size
}
