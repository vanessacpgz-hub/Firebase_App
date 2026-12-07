package com.example.makeitso.screens.personas

import androidx.compose.runtime.mutableStateOf
import com.example.makeitso.common.snackbar.SnackbarManager
import com.example.makeitso.model.Persona
import com.example.makeitso.model.service.LogService
import com.example.makeitso.model.service.PersonaService
import com.example.makeitso.screens.MakeItSoViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.example.makeitso.R.string as AppText

data class PersonaForm(
  val nombre: String = "",
  val apellido: String = "",
  val correo: String = "",
  val password: String = "",
  val mostrarErrores: Boolean = false
)

@HiltViewModel
class PersonasViewModel @Inject constructor(
  logService: LogService,
  private val personaService: PersonaService
) : MakeItSoViewModel(logService) {

  val personas = personaService.personas
  val form = mutableStateOf(PersonaForm())

  fun onNombreChange(valor: String) { form.value = form.value.copy(nombre = valor) }
  fun onApellidoChange(valor: String) { form.value = form.value.copy(apellido = valor) }
  fun onCorreoChange(valor: String) { form.value = form.value.copy(correo = valor) }
  fun onPasswordChange(valor: String) { form.value = form.value.copy(password = valor) }

  fun onAgregarClick() {
    val datos = form.value
    val incompleto = listOf(datos.nombre, datos.apellido, datos.correo, datos.password).any { it.isBlank() }
    if (incompleto) {
      form.value = datos.copy(mostrarErrores = true) // marca "Requerido" en los campos vacíos
      return
    }
    launchCatching {
      personaService.insertar(
        Persona(nombre = datos.nombre, apellido = datos.apellido, correo = datos.correo, password = datos.password)
      )
      form.value = PersonaForm() // limpiar cajas
      SnackbarManager.showMessage(AppText.persona_agregada)
    }
  }

  fun onEliminarClick(personaId: String) {
    launchCatching {
      personaService.eliminar(personaId)
      SnackbarManager.showMessage(AppText.persona_eliminada)
    }
  }

  fun onEliminarTodasClick() {
    launchCatching {
      personaService.eliminarTodas()
      SnackbarManager.showMessage(AppText.personas_eliminadas)
    }
  }
}
