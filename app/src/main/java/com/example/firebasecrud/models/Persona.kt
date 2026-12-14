package com.example.firebasecrud.models

class Persona(
    var id: String = "",
    var nombre: String = "",
    var apellido: String = "",
    var correo: String = "",
    var password: String = ""
) {

    override fun toString(): String {
        return "Persona: $nombre $apellido, correo: $correo"
    }
}
