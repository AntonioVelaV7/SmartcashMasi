package com.example.smartcash.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcash.R
import com.example.smartcash.data.model.RegistroReciente
import com.example.smartcash.data.model.TipoRegistro
import com.example.smartcash.databinding.ItemRecienteBinding
import java.text.NumberFormat
import java.util.Locale

class RecientesAdapter : ListAdapter<RegistroReciente, RecientesAdapter.RecienteViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecienteViewHolder {
        val binding = ItemRecienteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecienteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecienteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecienteViewHolder(
        private val binding: ItemRecienteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(registro: RegistroReciente) {
            val context = binding.root.context
            
            // Descripción
            binding.tvDescripcion.text = registro.descripcion
            binding.tvFecha.text = registro.fecha
            
            // Formato de monto
            val formato = NumberFormat.getNumberInstance(Locale("es", "PE"))
            formato.minimumFractionDigits = 2
            formato.maximumFractionDigits = 2
            
            when (registro.tipo) {
                TipoRegistro.INGRESO -> {
                    binding.tvMonto.text = "S/ ${formato.format(registro.monto)}"
                    binding.tvMonto.setTextColor(ContextCompat.getColor(context, R.color.cat_salario))
                    
                    // Icono y fondo según categoría de ingreso
                    when (registro.categoria) {
                        "Salario" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_salary)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_salario)
                        }
                        "Negocio" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_business)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_negocio)
                        }
                    }
                }
                TipoRegistro.GASTO -> {
                    // Prefijo negativo para diferenciar gastos
                    binding.tvMonto.text = "- S/ ${formato.format(registro.monto)}"
                    binding.tvMonto.setTextColor(ContextCompat.getColor(context, R.color.cat_cuentas))
                    
                    // Icono y fondo según categoría de gasto
                    when (registro.categoria) {
                        "Hogar" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_home_category)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_hogar)
                        }
                        "Transporte" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_transport)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_transporte)
                        }
                        "Comida" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_food)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_comida)
                        }
                        "Cuentas" -> {
                            binding.ivIcono.setImageResource(R.drawable.ic_bills)
                            binding.flIconBackground.setBackgroundResource(R.drawable.bg_icon_cuentas)
                        }
                    }
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<RegistroReciente>() {
        override fun areItemsTheSame(oldItem: RegistroReciente, newItem: RegistroReciente): Boolean {
            return oldItem.id == newItem.id && oldItem.tipo == newItem.tipo
        }

        override fun areContentsTheSame(oldItem: RegistroReciente, newItem: RegistroReciente): Boolean {
            return oldItem == newItem
        }
    }
}

