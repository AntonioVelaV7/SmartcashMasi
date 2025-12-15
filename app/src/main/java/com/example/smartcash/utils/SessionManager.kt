package com.example.smartcash.utils

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "smartcash_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_USERNAME = "user_username"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_SELECTED_YEAR = "selected_year"
        private const val KEY_SELECTED_MONTH = "selected_month"
    }
    
    fun guardarSesion(userId: Long, nombre: String, username: String) {
        prefs.edit().apply {
            putLong(KEY_USER_ID, userId)
            putString(KEY_USER_NAME, nombre)
            putString(KEY_USER_USERNAME, username)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }
    
    fun cerrarSesion() {
        prefs.edit().apply {
            clear()
            apply()
        }
    }
    
    fun estaLogueado(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    fun obtenerUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1)
    }
    
    fun obtenerNombre(): String {
        return prefs.getString(KEY_USER_NAME, "") ?: ""
    }
    
    fun obtenerUsername(): String {
        return prefs.getString(KEY_USER_USERNAME, "") ?: ""
    }
    
    fun guardarFiltros(anio: Int, mes: Int) {
        prefs.edit().apply {
            putInt(KEY_SELECTED_YEAR, anio)
            putInt(KEY_SELECTED_MONTH, mes)
            apply()
        }
    }
    
    fun obtenerAnioSeleccionado(): Int {
        val anioActual = Calendar.getInstance().get(Calendar.YEAR)
        return prefs.getInt(KEY_SELECTED_YEAR, anioActual)
    }
    
    fun obtenerMesSeleccionado(): Int {
        // Calendar.MONTH es 0-indexed (Enero = 0), por eso sumamos 1
        val mesActual = Calendar.getInstance().get(Calendar.MONTH) + 1
        return prefs.getInt(KEY_SELECTED_MONTH, mesActual)
    }
    
    fun resetearFiltrosAFechaActual() {
        val calendar = Calendar.getInstance()
        val anioActual = calendar.get(Calendar.YEAR)
        val mesActual = calendar.get(Calendar.MONTH) + 1
        guardarFiltros(anioActual, mesActual)
    }
}




