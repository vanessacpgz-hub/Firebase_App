package com.example.makeitso.model.service

import com.example.makeitso.model.Persona
import kotlinx.coroutines.flow.Flow

interface PersonaService {
  val personas: Flow<List<Persona>>
  suspend fun insertar(persona: Persona)
  suspend fun eliminar(personaId: String)
  suspend fun eliminarTodas()
}
