package com.example.smartcash.ui.gasto

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityAnadirGastoBinding
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AnadirGastoActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAnadirGastoBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    
    private val categorias = listOf("Hogar", "Transporte", "Comida", "Cuentas")
    private var categoriaSeleccionada = "Hogar"
    private var anio = 2025
    private var mes = 1
    private var diaSeleccionado = 1
    
    private val calendar = Calendar.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnadirGastoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        // Obtener año y mes del filtro seleccionado
        val anioFiltro = intent.getIntExtra("anio", -1)
        val mesFiltro = intent.getIntExtra("mes", -1)
        
        // Si se recibieron valores del filtro, usarlos; si no, usar fecha actual
        if (anioFiltro != -1 && mesFiltro != -1) {
            anio = anioFiltro
            mes = mesFiltro
            // Inicializar calendar con el año y mes del filtro seleccionado
            calendar.set(anio, mes - 1, 1) // mes - 1 porque Calendar usa 0-11
            diaSeleccionado = calendar.get(Calendar.DAY_OF_MONTH)
        } else {
            // Si no se recibieron valores, usar fecha actual
            calendar.timeInMillis = System.currentTimeMillis()
            diaSeleccionado = calendar.get(Calendar.DAY_OF_MONTH)
            anio = calendar.get(Calendar.YEAR)
            mes = calendar.get(Calendar.MONTH) + 1
        }
        
        // Establecer la fecha inicial en el campo
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale("es", "PE"))
        binding.etFecha.setText(formato.format(calendar.time))
        
        setupSpinner()
        setupListeners()
    }
    
    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategoria.adapter = adapter
        
        binding.spinnerCategoria.setSelection(0)
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnHome.setOnClickListener {
            irAMenu()
        }
        
        binding.btnHistorial.setOnClickListener {
            val intent = Intent(this, HistorialGastosActivity::class.java)
            intent.putExtra("anio", anio)
            intent.putExtra("mes", mes)
            startActivity(intent)
        }
        
        binding.etFecha.setOnClickListener {
            mostrarDatePicker()
        }
        
        binding.btnAnadir.setOnClickListener {
            agregarGasto()
        }
    }
    
    private fun mostrarDatePicker() {
        // Usar el año y mes actuales del calendar (que pueden haber sido actualizados)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                diaSeleccionado = selectedDay
                
                val formato = SimpleDateFormat("dd/MM/yyyy", Locale("es", "PE"))
                binding.etFecha.setText(formato.format(calendar.time))
                
                // Actualizar año y mes según la fecha seleccionada
                anio = selectedYear
                mes = selectedMonth + 1
            },
            year, month, day
        )
        datePickerDialog.show()
    }
    
    private fun agregarGasto() {
        val descripcion = binding.etDescripcion.text.toString().trim()
        val montoStr = binding.etMonto.text.toString().trim()
        val fecha = binding.etFecha.text.toString().trim()
        categoriaSeleccionada = categorias[binding.spinnerCategoria.selectedItemPosition]
        
        if (descripcion.isEmpty() || montoStr.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        
        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(this, "Ingrese un monto válido", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Extraer año y mes de la fecha seleccionada para asegurar que coincida con la fecha del campo
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale("es", "PE"))
        val fechaSeleccionada = try {
            formato.parse(fecha)
        } catch (e: Exception) {
            Toast.makeText(this, "Fecha inválida", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (fechaSeleccionada == null) {
            Toast.makeText(this, "Fecha inválida", Toast.LENGTH_SHORT).show()
            return
        }
        
        val calendarFecha = Calendar.getInstance()
        calendarFecha.time = fechaSeleccionada
        val mesFinal = calendarFecha.get(Calendar.MONTH) + 1
        val anioFinal = calendarFecha.get(Calendar.YEAR)
        
        lifecycleScope.launch {
            val usuarioId = sessionManager.obtenerUserId()
            val id = repository.agregarGasto(
                usuarioId = usuarioId,
                categoria = categoriaSeleccionada,
                descripcion = descripcion,
                monto = monto,
                fecha = fecha,
                mes = mesFinal,
                anio = anioFinal
            )
            
            if (id > 0) {
                Toast.makeText(this@AnadirGastoActivity, "Gasto agregado correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AnadirGastoActivity, "Error al agregar gasto", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}




