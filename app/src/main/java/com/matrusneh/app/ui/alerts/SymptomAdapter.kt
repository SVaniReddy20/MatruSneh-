package com.matrusneh.app.ui.alerts

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.matrusneh.app.R

data class Symptom(
    val english: String,
    val kannada: String,
    val level: DangerLevel
)

enum class DangerLevel { HIGH, MEDIUM, LOW }

class SymptomAdapter(
    private val symptoms: List<Symptom>,
    private val onSymptomClicked: (Symptom) -> Unit
) : RecyclerView.Adapter<SymptomAdapter.SymptomViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SymptomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_symptom, parent, false)
        return SymptomViewHolder(view)
    }

    override fun onBindViewHolder(holder: SymptomViewHolder, position: Int) {
        val symptom = symptoms[position]
        holder.tvEnglish.text = symptom.english
        holder.tvKannada.text = symptom.kannada

        val dotColor = when (symptom.level) {
            DangerLevel.HIGH   -> Color.parseColor("#C0392B")
            DangerLevel.MEDIUM -> Color.parseColor("#E67E22")
            DangerLevel.LOW    -> Color.parseColor("#27AE60")
        }
        holder.dotView.background.setTint(dotColor)

        holder.itemView.setOnClickListener { onSymptomClicked(symptom) }
    }

    override fun getItemCount(): Int = symptoms.size

    class SymptomViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEnglish: TextView = view.findViewById(R.id.tv_symptom_english)
        val tvKannada: TextView = view.findViewById(R.id.tv_symptom_kannada)
        val dotView: View = view.findViewById(R.id.v_severity_dot)
    }
}