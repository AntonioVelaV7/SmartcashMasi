package com.example.smartcash.ui.gasto

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcash.data.database.entities.Gasto
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityHistorialGastosBinding
import com.example.smartcash.ui.adapters.GastoAdapter
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch

class HistorialGastosActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHistorialGastosBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: GastoAdapter
    
    private val filtros = listOf("Todos", "Hogar", "Transporte", "Comida", "Cuentas")
    private var filtroSeleccionado = "Todos"
    private var anio = 2025
    private var mes = 1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistorialGastosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        anio = intent.getIntExtra("anio", 2025)
        mes = intent.getIntExtra("mes", 1)
        
        setupSpinner()
        setupRecyclerView()
        setupListeners()
        cargarDatos()
    }
    
    private fun setupSpinner() {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, filtros)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFiltro.adapter = spinnerAdapter
        
        binding.spinnerFiltro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filtroSeleccionado = filtros[position]
                cargarDatos()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun setupRecyclerView() {
        adapter = GastoAdapter { gasto ->
            eliminarGasto(gasto)
        }
        binding.recyclerGastos.layoutManager = LinearLayoutManager(this)
        binding.recyclerGastos.adapter = adapter
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnHome.setOnClickListener {
            irAMenu()
        }
        
        binding.btnEstadisticas.setOnClickListener {
            val intent = Intent(this, EstadisticasActivity::class.java)
            intent.putExtra("anio", anio)
            intent.putExtra("mes", mes)
            startActivity(intent)
        }
    }
    
    private fun cargarDatos() {
        val usuarioId = sessionManager.obtenerUserId()
        
        lifecycleScope.launch {
            val gastos = if (filtroSeleccionado == "Todos") {
                repository.obtenerGastos(usuarioId, mes, anio)
            } else {
                repository.obtenerGastosPorCategoria(usuarioId, mes, anio, filtroSeleccionado)
            }
            
            adapter.submitList(gastos)
            
            if (gastos.isEmpty()) {
                binding.tvSinDatos.visibility = View.VISIBLE
                binding.recyclerGastos.visibility = View.GONE
            } else {
                binding.tvSinDatos.visibility = View.GONE
                binding.recyclerGastos.visibility = View.VISIBLE
            }
        }
    }
    
    private fun eliminarGasto(gasto: Gasto) {
        lifecycleScope.launch {
            repository.eliminarGasto(gasto.id)
            cargarDatos()
        }
    }
    
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}




