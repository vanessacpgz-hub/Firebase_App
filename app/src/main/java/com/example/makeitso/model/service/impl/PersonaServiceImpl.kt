package com.example.makeitso.model.service.impl

import com.example.makeitso.model.Persona
import com.example.makeitso.model.service.PersonaService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PersonaServiceImpl @Inject constructor(database: FirebaseDatabase) : PersonaService {

  private val referencia = database.reference.child(PERSONA_NODE)

  // Listar: escucha el nodo "Persona" y emite la lista cada vez que cambia
  override val personas: Flow<List<Persona>>
    get() = callbackFlow {
      val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
          trySend(snapshot.children.mapNotNull { it.getValue(Persona::class.java) })
        }

        override fun onCancelled(error: DatabaseError) {
          close(error.toException())
        }
      }
      referencia.addValueEventListener(listener)
      awaitClose { referencia.removeEventListener(listener) }
    }

  // Insertar: cada persona se guarda bajo un uid único (UUID)
  override suspend fun insertar(persona: Persona) {
    val uid = UUID.randomUUID().toString()
    referencia.child(uid).setValue(persona.copy(uid = uid)).await()
  }

  // Eliminar una persona por su ID
  override suspend fun eliminar(personaId: String) {
    referencia.child(personaId).removeValue().await()
  }

  // Eliminar todas las personas
  override suspend fun eliminarTodas() {
    referencia.removeValue().await()
  }

  companion object {
    private const val PERSONA_NODE = "Persona"
  }
}
