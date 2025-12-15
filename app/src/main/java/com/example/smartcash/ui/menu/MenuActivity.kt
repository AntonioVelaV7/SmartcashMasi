package com.example.smartcash.ui.menu

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcash.R
import com.example.smartcash.data.model.RegistroReciente
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityMenuBinding
import com.example.smartcash.ui.adapters.RecientesAdapter
import com.example.smartcash.ui.ajustes.AjustesActivity
import com.example.smartcash.ui.gasto.AnadirGastoActivity
import com.example.smartcash.ui.gasto.EstadisticasActivity
import com.example.smartcash.ui.gasto.HistorialGastosActivity
import com.example.smartcash.ui.ingreso.AnadirIngresoActivity
import com.example.smartcash.ui.ingreso.HistorialIngresosActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MenuActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMenuBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var recientesAdapter: RecientesAdapter
    
    private val anios = listOf("2020", "2021", "2022", "2023", "2024", "2025")
    private val meses = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )
    
    private var anioSeleccionado = 2025
    private var mesSeleccionado = 1
    
    // Filtro de recientes: "ingresos", "gastos"
    private var filtroRecientes = "ingresos"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        setupUI()
        setupSpinners()
        setupRecyclerView()
        setupListeners()
    }
    
    override fun onResume() {
        super.onResume()
        // Restaurar filtros guardados por si cambiaron en otra pantalla
        anioSeleccionado = sessionManager.obtenerAnioSeleccionado()
        mesSeleccionado = sessionManager.obtenerMesSeleccionado()
        
        // Actualizar los spinners para reflejar los valores guardados
        val indexAnio = anios.indexOf(anioSeleccionado.toString())
        if (indexAnio >= 0) {
            binding.spinnerAnio.setSelection(indexAnio, false) // false para no disparar el listener
        }
        binding.spinnerMes.setSelection(mesSeleccionado - 1, false) // false para no disparar el listener
        
        cargarDatos()
        cargarRecientes()
    }
    
    private fun setupUI() {
        binding.tvNombreUsuario.text = sessionManager.obtenerNombre()
        
        // Restaurar filtros guardados
        anioSeleccionado = sessionManager.obtenerAnioSeleccionado()
        mesSeleccionado = sessionManager.obtenerMesSeleccionado()
        
        // Estado inicial de los filtros de recientes
        actualizarEstadoFiltros()
    }
    
    private fun setupRecyclerView() {
        recientesAdapter = RecientesAdapter()
        binding.rvRecientes.apply {
            layoutManager = LinearLayoutManager(this@MenuActivity)
            adapter = recientesAdapter
        }
    }
    
    private fun setupSpinners() {
        // Adapter para años
        val anioAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, anios)
        anioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerAnio.adapter = anioAdapter
        
        // Seleccionar año guardado
        val indexAnio = anios.indexOf(anioSeleccionado.toString())
        if (indexAnio >= 0) {
            binding.spinnerAnio.setSelection(indexAnio)
        }
        
        // Adapter para meses
        val mesAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, meses)
        mesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMes.adapter = mesAdapter
        
        // Seleccionar mes guardado (mes - 1 porque el índice empieza en 0)
        binding.spinnerMes.setSelection(mesSeleccionado - 1)
        
        // Listeners de cambio
        binding.spinnerAnio.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                anioSeleccionado = anios[position].toInt()
                sessionManager.guardarFiltros(anioSeleccionado, mesSeleccionado)
                cargarDatos()
                cargarRecientes()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        binding.spinnerMes.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                mesSeleccionado = position + 1
                sessionManager.guardarFiltros(anioSeleccionado, mesSeleccionado)
                cargarDatos()
                cargarRecientes()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun setupListeners() {
        binding.btnAjustes.setOnClickListener {
            startActivity(Intent(this, AjustesActivity::class.java))
        }
        
        binding.btnAnadirIngreso.setOnClickListener {
            val intent = Intent(this, AnadirIngresoActivity::class.java)
            intent.putExtra("anio", anioSeleccionado)
            intent.putExtra("mes", mesSeleccionado)
            startActivity(intent)
        }
        
        binding.btnHistorialIngreso.setOnClickListener {
            val intent = Intent(this, HistorialIngresosActivity::class.java)
            intent.putExtra("anio", anioSeleccionado)
            intent.putExtra("mes", mesSeleccionado)
            startActivity(intent)
        }
        
        binding.btnAnadirGasto.setOnClickListener {
            val intent = Intent(this, AnadirGastoActivity::class.java)
            intent.putExtra("anio", anioSeleccionado)
            intent.putExtra("mes", mesSeleccionado)
            startActivity(intent)
        }
        
        binding.btnHistorialGasto.setOnClickListener {
            val intent = Intent(this, HistorialGastosActivity::class.java)
            intent.putExtra("anio", anioSeleccionado)
            intent.putExtra("mes", mesSeleccionado)
            startActivity(intent)
        }
        
        // Navegación inferior
        binding.btnNavEstadisticas.setOnClickListener {
            val intent = Intent(this, EstadisticasActivity::class.java)
            intent.putExtra("anio", anioSeleccionado)
            intent.putExtra("mes", mesSeleccionado)
            startActivity(intent)
        }
        
        binding.btnNavHome.setOnClickListener {
            // Ya estamos en el menú, no hace nada
        }
        
        binding.btnNavAjustes.setOnClickListener {
            startActivity(Intent(this, AjustesActivity::class.java))
        }
        
        // Filtros de recientes
        binding.btnFiltroIngresos.setOnClickListener {
            filtroRecientes = "ingresos"
            actualizarEstadoFiltros()
            cargarRecientes()
        }
        
        binding.btnFiltroGastos.setOnClickListener {
            filtroRecientes = "gastos"
            actualizarEstadoFiltros()
            cargarRecientes()
        }
    }
    
    private fun actualizarEstadoFiltros() {
        // Resetear todos los filtros
        resetFiltro(binding.btnFiltroIngresos)
        resetFiltro(binding.btnFiltroGastos)
        
        // Activar el filtro seleccionado
        when (filtroRecientes) {
            "ingresos" -> activarFiltro(binding.btnFiltroIngresos)
            "gastos" -> activarFiltro(binding.btnFiltroGastos)
        }
    }
    
    private fun resetFiltro(textView: TextView) {
        textView.setBackgroundResource(R.drawable.bg_filter_item)
        textView.setTextColor(ContextCompat.getColor(this, R.color.text_gray))
    }
    
    private fun activarFiltro(textView: TextView) {
        textView.setBackgroundResource(R.drawable.bg_filter_item_selected)
        textView.setTextColor(ContextCompat.getColor(this, R.color.white))
    }
    
    private fun cargarDatos() {
        val usuarioId = sessionManager.obtenerUserId()
        
        lifecycleScope.launch {
            val totalIngresos = repository.obtenerTotalIngresos(usuarioId, mesSeleccionado, anioSeleccionado)
            val totalGastos = repository.obtenerTotalGastos(usuarioId, mesSeleccionado, anioSeleccionado)
            val saldoTotal = totalIngresos - totalGastos
            
            binding.tvIngresoTotal.text = formatearMonto(totalIngresos)
            binding.tvGastoTotal.text = formatearMonto(totalGastos)
            binding.tvSaldoTotal.text = formatearMonto(saldoTotal)
        }
    }
    
    private fun cargarRecientes() {
        val usuarioId = sessionManager.obtenerUserId()
        
        lifecycleScope.launch {
            val registros: List<RegistroReciente> = when (filtroRecientes) {
                "ingresos" -> {
                    repository.obtenerUltimosIngresos(usuarioId, mesSeleccionado, anioSeleccionado, 2)
                }
                "gastos" -> {
                    repository.obtenerUltimosGastos(usuarioId, mesSeleccionado, anioSeleccionado, 2)
                }
                else -> emptyList()
            }
            
            if (registros.isEmpty()) {
                binding.rvRecientes.visibility = View.GONE
                binding.tvNoRecientes.visibility = View.VISIBLE
            } else {
                binding.rvRecientes.visibility = View.VISIBLE
                binding.tvNoRecientes.visibility = View.GONE
                recientesAdapter.submitList(registros)
            }
        }
    }
    
    private fun formatearMonto(monto: Double): String {
        val formato = NumberFormat.getNumberInstance(Locale("es", "PE"))
        formato.minimumFractionDigits = 2
        formato.maximumFractionDigits = 2
        return "S/ ${formato.format(monto)}"
    }
}
