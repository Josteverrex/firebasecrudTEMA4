package com.example.firebasecrud

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.firebasecrud.models.Persona
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class MainActivityViewModel : ViewModel() {

    var uiState = mutableStateOf(MainActivityUiState())
        private set

    private val databaseReference: DatabaseReference? =
        runCatching { FirebaseDatabase.getInstance().getReference() }.getOrNull()

    val isFirebaseConfigured: Boolean
        get() = databaseReference != null

    fun onNombreChanged(newValue: String) {
        uiState.value = uiState.value.copy(nombre = newValue)
    }

    fun onApellidoChanged(newValue: String) {
        uiState.value = uiState.value.copy(apellido = newValue)
    }

    fun onCorreoChanged(newValue: String) {
        uiState.value = uiState.value.copy(correo = newValue)
    }

    fun onPasswordChanged(newValue: String) {
        uiState.value = uiState.value.copy(password = newValue)
    }

    fun onMensajeMostrado() {
        uiState.value = uiState.value.copy(mensaje = null)
    }

    private fun mostrarMensaje(texto: String) {
        uiState.value = uiState.value.copy(mensaje = texto)
    }

    fun fetchPersonas() {
        val reference = databaseReference ?: run {
            mostrarMensaje("Firebase no configurado")
            return
        }

        reference.child("Personas").addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val listaPersonas = mutableListOf<Persona>()

                for (objSnapshot in snapshot.children) {
                    val persona = objSnapshot.getValue(Persona::class.java)
                    if (persona != null) {
                        listaPersonas.add(persona)
                    }
                }

                uiState.value = uiState.value.copy(personas = listaPersonas)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Alerta", "No se pudo consultar la base de datos", error.toException())
                mostrarMensaje("No se pudo leer la base de datos: ${error.message}")
            }
        })
    }

    private fun ValidarDatos(currentState: MainActivityUiState): Boolean {
        if (currentState.nombre.isBlank()) {
            return false
        }

        if (currentState.apellido.isBlank()) {
            return false
        }

        if (currentState.correo.isBlank()) {
            return false
        }

        if (currentState.password.isBlank()) {
            return false
        }

        return true
    }

    fun YaExiste(): Boolean {
        return uiState.value.id.isNotBlank()
    }

    fun LimpiarCampos() {
        uiState.value = uiState.value.copy(
            id = "",
            nombre = "",
            apellido = "",
            correo = "",
            password = ""
        )
    }

    init {
        fetchPersonas()
    }

    fun onAddClicked() {
        val currentState = uiState.value
        val reference = databaseReference ?: run {
            mostrarMensaje("Firebase no configurado: revisa google-services.json")
            return
        }

        if (currentState.id.isNotBlank()) {
            mostrarMensaje("Esta persona ya existe. Usa Guardar para actualizarla")
            return
        }

        if (!ValidarDatos(currentState)) {
            mostrarMensaje("Faltan datos de persona")
            return
        }

        val persona = Persona(
            id = UUID.randomUUID().toString(),
            nombre = currentState.nombre.trim(),
            apellido = currentState.apellido.trim(),
            correo = currentState.correo.trim(),
            password = currentState.password
        )

        reference.child("Personas").child(persona.id).setValue(persona)
            .addOnSuccessListener {
                LimpiarCampos()
                mostrarMensaje("Persona añadida")
            }
            .addOnFailureListener { error ->
                Log.e("Alerta", "No se pudo guardar la persona", error)
                mostrarMensaje("No se pudo guardar: ${error.message}")
            }
    }

    fun onPersonaSelected(persona: Persona) {
        uiState.value = uiState.value.copy(
            id = persona.id,
            nombre = persona.nombre,
            apellido = persona.apellido,
            correo = persona.correo,
            password = persona.password
        )
    }

    fun onSaveClicked() {
        val currentState = uiState.value
        val reference = databaseReference ?: run {
            mostrarMensaje("Firebase no configurado: revisa google-services.json")
            return
        }

        if (currentState.id.isBlank()) {
            mostrarMensaje("Selecciona una persona de la lista para actualizar")
            return
        }

        if (!ValidarDatos(currentState)) {
            mostrarMensaje("Faltan datos de persona")
            return
        }

        val personaEditada = Persona(
            id = currentState.id,
            nombre = currentState.nombre.trim(),
            apellido = currentState.apellido.trim(),
            correo = currentState.correo.trim(),
            password = currentState.password
        )

        reference.child("Personas").child(currentState.id).setValue(personaEditada)
            .addOnSuccessListener {
                LimpiarCampos()
                mostrarMensaje("Persona actualizada")
            }
            .addOnFailureListener { error ->
                Log.e("Alerta", "No se pudo actualizar la persona", error)
                mostrarMensaje("No se pudo actualizar: ${error.message}")
            }
    }

    fun onDeleteClicked() {
        val currentState = uiState.value
        val reference = databaseReference ?: run {
            mostrarMensaje("Firebase no configurado: revisa google-services.json")
            return
        }

        if (currentState.id.isBlank()) {
            mostrarMensaje("Seleccione una persona para eliminar")
            return
        }

        reference.child("Personas").child(currentState.id).removeValue()
            .addOnSuccessListener {
                LimpiarCampos()
                mostrarMensaje("Persona eliminada")
            }
            .addOnFailureListener { error ->
                Log.e("Alerta", "No se pudo eliminar la persona", error)
                mostrarMensaje("No se pudo eliminar: ${error.message}")
            }
    }
}
