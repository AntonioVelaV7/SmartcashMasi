package com.example.smartcash.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcash.R
import com.example.smartcash.data.database.entities.Gasto
import com.example.smartcash.databinding.ItemGastoBinding
import java.text.NumberFormat
import java.util.Locale

class GastoAdapter(
    private val onEliminarClick: (Gasto) -> Unit
) : ListAdapter<Gasto, GastoAdapter.GastoViewHolder>(GastoDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val binding = ItemGastoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GastoViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class GastoViewHolder(
        private val binding: ItemGastoBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(gasto: Gasto) {
            binding.tvDescripcion.text = gasto.descripcion
            binding.tvFecha.text = gasto.fecha
            binding.tvMonto.text = formatearMonto(gasto.monto)
            
            // Establecer icono y fondo según categoría
            val (iconRes, bgRes) = when (gasto.categoria) {
                "Hogar" -> Pair(R.drawable.ic_home_circle, R.drawable.bg_icon_hogar)
                "Transporte" -> Pair(R.drawable.ic_transport_circle, R.drawable.bg_icon_transporte)
                "Comida" -> Pair(R.drawable.ic_food_circle, R.drawable.bg_icon_comida)
                "Cuentas" -> Pair(R.drawable.ic_bills_circle, R.drawable.bg_icon_cuentas)
                else -> Pair(R.drawable.ic_home_circle, R.drawable.bg_icon_hogar)
            }
            binding.ivIcono.setImageResource(iconRes)
            binding.iconBackground.setBackgroundResource(bgRes)
            
            binding.btnEliminar.setOnClickListener {
                onEliminarClick(gasto)
            }
        }
        
        private fun formatearMonto(monto: Double): String {
            val formato = NumberFormat.getNumberInstance(Locale("es", "PE"))
            formato.minimumFractionDigits = 2
            formato.maximumFractionDigits = 2
            return "S/ ${formato.format(monto)}"
        }
    }
    
    class GastoDiffCallback : DiffUtil.ItemCallback<Gasto>() {
        override fun areItemsTheSame(oldItem: Gasto, newItem: Gasto): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Gasto, newItem: Gasto): Boolean {
            return oldItem == newItem
        }
    }
}




