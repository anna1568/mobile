package com.example.myapplication1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PhoneDataAdapter(
    val items: MutableList<PhoneData>
) : RecyclerView.Adapter<PhoneDataAdapter.PhoneViewHolder>() {

    var longClickPosition = -1

    inner class PhoneViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvBattery: TextView = itemView.findViewById(R.id.tvBattery)
        val tvScreenHours: TextView = itemView.findViewById(R.id.tvScreenHours)

        init {
            itemView.setOnLongClickListener {
                longClickPosition = adapterPosition
                false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhoneViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_phone_data, parent, false)
        return PhoneViewHolder(v)
    }

    override fun onBindViewHolder(holder: PhoneViewHolder, position: Int) {
        val item = items[position]
        holder.tvLocation.text = item.location
        holder.tvBattery.text = "${item.battery}%"
        holder.tvScreenHours.text = "${item.screenHours} ч"
    }

    override fun getItemCount(): Int = items.size
}
