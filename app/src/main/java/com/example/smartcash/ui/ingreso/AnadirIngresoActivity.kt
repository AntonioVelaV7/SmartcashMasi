package com.example.smartcash.ui.ingreso

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityAnadirIngresoBinding
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AnadirIngresoActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAnadirIngresoBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    
    private val categorias = listOf("Salario", "Negocio")
    private var categoriaSeleccionada = "Salario"
    private var anio = 2025
    private var mes = 1
    private var diaSeleccionado = 1
    
    private val calendar = Calendar.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnadirIngresoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        // Obtener año y mes del intent
        anio = intent.getIntExtra("anio", 2025)
        mes = intent.getIntExtra("mes", 1)
        
        // Inicializar calendar con la fecha actual (fecha por defecto en el input)
        calendar.timeInMillis = System.currentTimeMillis()
        diaSeleccionado = calendar.get(Calendar.DAY_OF_MONTH)
        anio = calendar.get(Calendar.YEAR)
        mes = calendar.get(Calendar.MONTH) + 1
        
        // Establecer la fecha inicial en el campo con la fecha actual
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
            val intent = Intent(this, HistorialIngresosActivity::class.java)
            intent.putExtra("anio", anio)
            intent.putExtra("mes", mes)
            startActivity(intent)
        }
        
        binding.etFecha.setOnClickListener {
            mostrarDatePicker()
        }
        
        binding.btnAnadir.setOnClickListener {
            agregarIngreso()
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
    
    private fun agregarIngreso() {
        val montoStr = binding.etMonto.text.toString().trim()
        val fecha = binding.etFecha.text.toString().trim()
        categoriaSeleccionada = categorias[binding.spinnerCategoria.selectedItemPosition]
        
        if (montoStr.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        
        val monto = montoStr.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(this, "Ingrese un monto válido", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            val usuarioId = sessionManager.obtenerUserId()
            val id = repository.agregarIngreso(
                usuarioId = usuarioId,
                categoria = categoriaSeleccionada,
                monto = monto,
                fecha = fecha,
                mes = mes,
                anio = anio
            )
            
            if (id > 0) {
                Toast.makeText(this@AnadirIngresoActivity, "Ingreso agregado correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AnadirIngresoActivity, "Error al agregar ingreso", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}




