package com.example.smartcash.ui.gasto

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.smartcash.R
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityEstadisticasBinding
import com.example.smartcash.ui.custom.PieChartView
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch

class EstadisticasActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEstadisticasBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    
    private var anio = 2025
    private var mes = 1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEstadisticasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        anio = intent.getIntExtra("anio", 2025)
        mes = intent.getIntExtra("mes", 1)
        
        setupListeners()
        cargarDatos()
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnHome.setOnClickListener {
            irAMenu()
        }
    }
    
    private fun cargarDatos() {
        val usuarioId = sessionManager.obtenerUserId()
        
        lifecycleScope.launch {
            val hogar = repository.obtenerTotalGastosPorCategoria(usuarioId, mes, anio, "Hogar")
            val comida = repository.obtenerTotalGastosPorCategoria(usuarioId, mes, anio, "Comida")
            val transporte = repository.obtenerTotalGastosPorCategoria(usuarioId, mes, anio, "Transporte")
            val cuentas = repository.obtenerTotalGastosPorCategoria(usuarioId, mes, anio, "Cuentas")
            
            val datos = mutableListOf<PieChartView.PieSlice>()
            
            if (hogar > 0) {
                datos.add(PieChartView.PieSlice(
                    valor = hogar,
                    color = ContextCompat.getColor(this@EstadisticasActivity, R.color.chart_hogar),
                    etiqueta = "Hogar"
                ))
            }
            
            if (comida > 0) {
                datos.add(PieChartView.PieSlice(
                    valor = comida,
                    color = ContextCompat.getColor(this@EstadisticasActivity, R.color.chart_comida),
                    etiqueta = "Comida"
                ))
            }
            
            if (transporte > 0) {
                datos.add(PieChartView.PieSlice(
                    valor = transporte,
                    color = ContextCompat.getColor(this@EstadisticasActivity, R.color.chart_transporte),
                    etiqueta = "Transporte"
                ))
            }
            
            if (cuentas > 0) {
                datos.add(PieChartView.PieSlice(
                    valor = cuentas,
                    color = ContextCompat.getColor(this@EstadisticasActivity, R.color.chart_cuentas),
                    etiqueta = "Cuentas"
                ))
            }
            
            binding.pieChart.setDatos(datos)
        }
    }
    
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}




