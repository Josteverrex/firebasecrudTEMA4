package com.example.firebasecrud

import com.example.firebasecrud.models.Persona

data class MainActivityUiState(
    val id: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val password: String = "",
    val personas: List<Persona> = emptyList(),
    val mensaje: String? = null
)
