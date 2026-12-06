package com.example.makeitso.model

// Valores por defecto: Realtime Database necesita un constructor vacío para leer los datos
data class Persona(
  val uid: String = "",
  val nombre: String = "",
  val apellido: String = "",
  val correo: String = "",
  val password: String = ""
)
