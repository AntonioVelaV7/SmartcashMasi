package com.example.smartcash.ui.registro

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityRegistroBinding
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegistroBinding
    private lateinit var repository: SmartCashRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnRegistrarse.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val usuario = binding.etUsuario.text.toString().trim()
            val contrasena = binding.etContrasena.text.toString().trim()
            
            if (nombre.isEmpty() || usuario.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            registrar(nombre, usuario, contrasena)
        }
    }
    
    private fun registrar(nombre: String, usuario: String, contrasena: String) {
        lifecycleScope.launch {
            // Verificar si el usuario ya existe
            if (repository.existeUsuario(usuario)) {
                Toast.makeText(this@RegistroActivity, "El usuario ya existe", Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            // Registrar nuevo usuario
            val id = repository.registrarUsuario(nombre, usuario, contrasena)
            if (id > 0) {
                Toast.makeText(this@RegistroActivity, "Registro exitoso", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@RegistroActivity, "Error al registrar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}






