package com.matrusneh.app.ui.kick

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.matrusneh.app.R
import com.matrusneh.app.data.KickEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KickLogAdapter : RecyclerView.Adapter<KickLogAdapter.KickViewHolder>() {

    private var kicks: List<KickEntity> = emptyList()
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    fun submitList(newKicks: List<KickEntity>) {
        kicks = newKicks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KickViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kick_log, parent, false)
        return KickViewHolder(view)
    }

    override fun onBindViewHolder(holder: KickViewHolder, position: Int) {
        val kick = kicks[position]
        // Display as "Kick #N" — position 0 = most recent = highest number
        val kickNumber = kicks.size - position
        holder.tvKickNumber.text = "Kick #$kickNumber"
        holder.tvKickTime.text = timeFormat.format(Date(kick.timestamp))
    }

    override fun getItemCount(): Int = kicks.size

    class KickViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvKickNumber: TextView = view.findViewById(R.id.tv_kick_number)
        val tvKickTime: TextView = view.findViewById(R.id.tv_kick_time)
    }
}
