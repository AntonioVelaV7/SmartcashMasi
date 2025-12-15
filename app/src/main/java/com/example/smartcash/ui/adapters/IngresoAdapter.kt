package com.example.smartcash.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcash.R
import com.example.smartcash.data.database.entities.Ingreso
import com.example.smartcash.databinding.ItemIngresoBinding
import java.text.NumberFormat
import java.util.Locale

class IngresoAdapter(
    private val onEliminarClick: (Ingreso) -> Unit
) : ListAdapter<Ingreso, IngresoAdapter.IngresoViewHolder>(IngresoDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngresoViewHolder {
        val binding = ItemIngresoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IngresoViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: IngresoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class IngresoViewHolder(
        private val binding: ItemIngresoBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(ingreso: Ingreso) {
            binding.tvCategoria.text = ingreso.categoria
            binding.tvFecha.text = ingreso.fecha
            binding.tvMonto.text = formatearMonto(ingreso.monto)
            
            // Establecer icono y fondo según categoría
            val (iconRes, bgRes) = when (ingreso.categoria) {
                "Salario" -> Pair(R.drawable.ic_salary_circle, R.drawable.bg_icon_salario)
                "Negocio" -> Pair(R.drawable.ic_business_circle, R.drawable.bg_icon_negocio)
                else -> Pair(R.drawable.ic_salary_circle, R.drawable.bg_icon_salario)
            }
            binding.ivIcono.setImageResource(iconRes)
            binding.iconBackground.setBackgroundResource(bgRes)
            
            binding.btnEliminar.setOnClickListener {
                onEliminarClick(ingreso)
            }
        }
        
        private fun formatearMonto(monto: Double): String {
            val formato = NumberFormat.getNumberInstance(Locale("es", "PE"))
            formato.minimumFractionDigits = 2
            formato.maximumFractionDigits = 2
            return "S/ ${formato.format(monto)}"
        }
    }
    
    class IngresoDiffCallback : DiffUtil.ItemCallback<Ingreso>() {
        override fun areItemsTheSame(oldItem: Ingreso, newItem: Ingreso): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Ingreso, newItem: Ingreso): Boolean {
            return oldItem == newItem
        }
    }
}




