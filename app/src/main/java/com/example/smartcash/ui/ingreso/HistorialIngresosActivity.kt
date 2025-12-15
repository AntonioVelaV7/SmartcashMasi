package com.example.smartcash.ui.ingreso

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcash.data.database.entities.Ingreso
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityHistorialIngresosBinding
import com.example.smartcash.ui.adapters.IngresoAdapter
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch

class HistorialIngresosActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHistorialIngresosBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: IngresoAdapter
    
    private var anio = 2025
    private var mes = 1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistorialIngresosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        anio = intent.getIntExtra("anio", 2025)
        mes = intent.getIntExtra("mes", 1)
        
        setupRecyclerView()
        setupListeners()
        cargarDatos()
    }
    
    private fun setupRecyclerView() {
        adapter = IngresoAdapter { ingreso ->
            eliminarIngreso(ingreso)
        }
        binding.recyclerIngresos.layoutManager = LinearLayoutManager(this)
        binding.recyclerIngresos.adapter = adapter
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
            val ingresos = repository.obtenerIngresos(usuarioId, mes, anio)
            adapter.submitList(ingresos)
            
            if (ingresos.isEmpty()) {
                binding.tvSinDatos.visibility = View.VISIBLE
                binding.recyclerIngresos.visibility = View.GONE
            } else {
                binding.tvSinDatos.visibility = View.GONE
                binding.recyclerIngresos.visibility = View.VISIBLE
            }
        }
    }
    
    private fun eliminarIngreso(ingreso: Ingreso) {
        lifecycleScope.launch {
            repository.eliminarIngreso(ingreso.id)
            cargarDatos()
        }
    }
    
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}




