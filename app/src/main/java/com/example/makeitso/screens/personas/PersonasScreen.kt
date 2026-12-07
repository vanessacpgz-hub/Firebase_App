package com.example.makeitso.screens.personas

import androidx.annotation.StringRes
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.makeitso.model.Persona
import com.example.makeitso.R.string as AppText

@Composable
fun PersonasScreen(viewModel: PersonasViewModel = hiltViewModel()) {
  val personas by viewModel.personas.collectAsStateWithLifecycle(emptyList())
  val form by viewModel.form

  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
      title = { Text(stringResource(AppText.personas)) },
      actions = {
        IconButton(onClick = viewModel::onAgregarClick) {
          Icon(Icons.Filled.Add, contentDescription = stringResource(AppText.agregar))
        }
        IconButton(onClick = viewModel::onEliminarTodasClick) {
          Icon(Icons.Filled.Delete, contentDescription = stringResource(AppText.eliminar))
        }
      }
    )
    Column(modifier = Modifier.padding(16.dp)) {
      CampoPersona(AppText.nombre, form.nombre, form.mostrarErrores, viewModel::onNombreChange)
      CampoPersona(AppText.apellidos, form.apellido, form.mostrarErrores, viewModel::onApellidoChange)
      CampoPersona(AppText.correo, form.correo, form.mostrarErrores, viewModel::onCorreoChange, KeyboardType.Email)
      CampoPersona(AppText.persona_password, form.password, form.mostrarErrores, viewModel::onPasswordChange, KeyboardType.Password)
      Text(
        text = stringResource(AppText.lista_personas),
        style = MaterialTheme.typography.h5,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
      )
      LazyColumn {
        items(personas, key = { it.uid }) { persona ->
          PersonaItem(persona = persona, onDeleteClick = { viewModel.onEliminarClick(it) })
        }
      }
    }
  }
}

@Composable
private fun CampoPersona(
  @StringRes etiqueta: Int,
  valor: String,
  mostrarErrores: Boolean,
  onChange: (String) -> Unit,
  tipo: KeyboardType = KeyboardType.Text
) {
  val conError = mostrarErrores && valor.isBlank()
  OutlinedTextField(
    value = valor,
    onValueChange = onChange,
    label = { Text(stringResource(etiqueta)) },
    isError = conError,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = tipo),
    visualTransformation =
      if (tipo == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
    modifier = Modifier.fillMaxWidth()
  )
  if (conError) {
    Text(stringResource(AppText.requerido), color = MaterialTheme.colors.error, style = MaterialTheme.typography.caption)
  }
}

@Composable
private fun PersonaItem(
  persona: Persona,
  onDeleteClick: (String) -> Unit
) {
  Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), elevation = 2.dp) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("${persona.nombre} ${persona.apellido}", style = MaterialTheme.typography.subtitle1)
        Text(persona.correo, style = MaterialTheme.typography.body2)
      }
      IconButton(onClick = { onDeleteClick(persona.uid) }) {
        Icon(
          Icons.Filled.Delete,
          contentDescription = stringResource(AppText.eliminar),
          tint = MaterialTheme.colors.error
        )
      }
    }
  }
}
