package com.example.smartcash.ui.ajustes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcash.databinding.ActivityAjustesBinding
import com.example.smartcash.ui.login.LoginActivity
import com.example.smartcash.utils.SessionManager

class AjustesActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAjustesBinding
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAjustesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnCerrarSesion.setOnClickListener {
            cerrarSesion()
        }
        
        binding.btnHome.setOnClickListener {
            finish()
        }
    }
    
    private fun cerrarSesion() {
        sessionManager.cerrarSesion()
        
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}




