package com.example.smartcash.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcash.data.repository.SmartCashRepository
import com.example.smartcash.databinding.ActivityLoginBinding
import com.example.smartcash.ui.menu.MenuActivity
import com.example.smartcash.ui.registro.RegistroActivity
import com.example.smartcash.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: SmartCashRepository
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        repository = SmartCashRepository(this)
        sessionManager = SessionManager(this)
        
        // Verificar si ya está logueado
        if (sessionManager.estaLogueado()) {
            irAMenu()
            return
        }
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnIniciar.setOnClickListener {
            val usuario = binding.etUsuario.text.toString().trim()
            val contrasena = binding.etContrasena.text.toString().trim()
            
            if (usuario.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            login(usuario, contrasena)
        }
        
        binding.btnRegistrate.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
    
    private fun login(usuario: String, contrasena: String) {
        lifecycleScope.launch {
            val user = repository.login(usuario, contrasena)
            if (user != null) {
                sessionManager.guardarSesion(user.id, user.nombre, user.usuario)
                sessionManager.resetearFiltrosAFechaActual()
                irAMenu()
            } else {
                Toast.makeText(this@LoginActivity, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun irAMenu() {
        startActivity(Intent(this, MenuActivity::class.java))
        finish()
    }
}




