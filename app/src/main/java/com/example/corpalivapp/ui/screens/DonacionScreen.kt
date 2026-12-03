package com.example.corpalivapp.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.ui.components.IconoErrorCampo
import com.example.corpalivapp.ui.components.MensajeFormulario
import com.example.corpalivapp.viewmodel.DonacionViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun DonacionScreen(
    usuarioId: Int?,
    modifier: Modifier = Modifier,
    onVolverClick: () -> Unit,
    donacionViewModel: DonacionViewModel = viewModel()
) {
    val estado by donacionViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var fotoPendiente by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var mensajeCamara by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val tomarFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { confirmada ->
        val ruta = fotoPendiente
        fotoPendiente = null

        if (ruta != null) {
            val archivo = File(ruta)

            if (confirmada && archivo.exists() && archivo.length() > 0) {
                val fotoAnterior = estado.fotoComprobante

                donacionViewModel.actualizarFoto(ruta)
                mensajeCamara = null

                if (fotoAnterior != null && fotoAnterior != ruta) {
                    File(fotoAnterior).delete()
                }
            } else {
                archivo.delete()
                mensajeCamara = "No se adjuntó una nueva foto."
            }
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVolverClick, enabled = !estado.guardando,) {
            Text("Volver")
        }

        Text(
            text = "Aporte personal",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            enabled = !estado.guardando,
            value = estado.nombre,
            onValueChange = donacionViewModel::actualizarNombre,
            label = { Text("Nombre completo") },
            singleLine = true,
            isError = estado.errorNombre != null,
            trailingIcon = { IconoErrorCampo(estado.errorNombre) },
            supportingText = {
                estado.errorNombre?.let { Text(it) }
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            enabled = !estado.guardando,
            value = estado.correo,
            onValueChange = donacionViewModel::actualizarCorreo,
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            isError = estado.errorCorreo != null,
            trailingIcon = { IconoErrorCampo(estado.errorCorreo) },
            supportingText = {
                estado.errorCorreo?.let { Text(it) }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Residencia del aportante",
            style = MaterialTheme.typography.titleMedium
        )

        if (estado.cargandoUbicaciones) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (estado.errorUbicaciones != null) {
            Text(
                text = estado.errorUbicaciones.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        var regionMenuAbierto by remember { mutableStateOf(false) }
        var comunaMenuAbierto by remember { mutableStateOf(false) }

        Box {
            OutlinedButton(
                onClick = { regionMenuAbierto = true },
                enabled = !estado.guardando && estado.regionesDisponibles.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(estado.region.ifBlank { "Seleccionar región" })
            }
            DropdownMenu(
                expanded = regionMenuAbierto,
                onDismissRequest = { regionMenuAbierto = false }
            ) {
                estado.regionesDisponibles.forEach { region ->
                    DropdownMenuItem(
                        text = { Text(region.name) },
                        onClick = {
                            donacionViewModel.seleccionarRegion(region)
                            regionMenuAbierto = false
                        }
                    )
                }
            }
        }

        Box {
            OutlinedButton(
                onClick = { comunaMenuAbierto = true },
                enabled = !estado.guardando && estado.comunasDisponibles.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(estado.comuna.ifBlank { "Seleccionar comuna" })
            }
            DropdownMenu(
                expanded = comunaMenuAbierto,
                onDismissRequest = { comunaMenuAbierto = false }
            ) {
                estado.comunasDisponibles.forEach { comuna ->
                    DropdownMenuItem(
                        text = { Text(comuna.name) },
                        onClick = {
                            donacionViewModel.seleccionarComuna(comuna)
                            comunaMenuAbierto = false
                        }
                    )
                }
            }
        }

        estado.errorComuna?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (estado.comuna.isNotBlank()) {
            Text(
                text = "Comuna seleccionada: ${estado.comuna}"
            )
        }
        OutlinedTextField(
            enabled = !estado.guardando,
            value = estado.monto,
            onValueChange = donacionViewModel::actualizarMonto,
            label = { Text("Monto en pesos") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = estado.errorMonto != null,
            trailingIcon = { IconoErrorCampo(estado.errorMonto) },
            supportingText = {
                estado.errorMonto?.let { Text(it) }
            },
            modifier = Modifier.fillMaxWidth()
        )

        val fechaTexto = estado.fecha?.format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")
        ) ?: "Seleccionar fecha del aporte"

        OutlinedButton(
            enabled = !estado.guardando,
            onClick = {
                val inicial = estado.fecha ?: LocalDate.now()

                DatePickerDialog(
                    context,
                    { _, anio, mes, dia ->
                        donacionViewModel.actualizarFecha(
                            LocalDate.of(anio, mes + 1, dia)
                        )
                    },
                    inicial.year,
                    inicial.monthValue - 1,
                    inicial.dayOfMonth
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(fechaTexto)
        }

        MensajeFormulario(estado.errorFecha, esError = true)

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = estado.aceptaCondiciones,
                enabled = !estado.guardando,
                onCheckedChange =
                    donacionViewModel::actualizarCondiciones
            )

            Text(
                text = "Acepto los terminos y servicios",
                modifier = Modifier.weight(1f)
            )
        }

        MensajeFormulario(estado.errorCondiciones, esError = true)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Deseo recibir seguimiento de este aporte",
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = estado.recibirSeguimiento,
                enabled = !estado.guardando,
                onCheckedChange =
                    donacionViewModel::actualizarSeguimiento
            )
        }

        Text(
            text = "Documento de prueba",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Adjunta una foto de una hoja o documento ficticio. La verificación de identidad es simulada."
        )

        OutlinedButton(
            enabled = !estado.guardando && fotoPendiente == null,
            onClick = {
                var archivoNuevo: File? = null

                try {
                    val carpeta = File(context.filesDir, "comprobantes")

                    check(carpeta.exists() || carpeta.mkdirs()) {
                        "No se pudo crear la carpeta."
                    }

                    val archivo = File.createTempFile(
                        "documento_",
                        ".jpg",
                        carpeta
                    )

                    archivoNuevo = archivo
                    fotoPendiente = archivo.absolutePath

                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        archivo
                    )

                    mensajeCamara = null
                    tomarFoto.launch(uri)
                } catch (error: Exception) {
                    archivoNuevo?.delete()
                    fotoPendiente = null
                    mensajeCamara =
                        "No se pudo abrir la cámara. Comprueba que esté disponible."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (estado.fotoComprobante == null) {
                    "Fotografiar documento"
                } else {
                    "Volver a tomar foto"
                }
            )
        }

        if (estado.fotoComprobante != null) {
            Text(
                text = "Documento adjunto — verificación simulada."
            )
        }

        MensajeFormulario(estado.errorFoto, esError = true)

        mensajeCamara?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                donacionViewModel.guardar(usuarioId)
            },
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.guardando) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                if (estado.guardando) {
                    "Guardando..."
                } else {
                    "Registrar aporte de prueba"
                }
            )
        }

        MensajeFormulario(estado.mensaje, estado.esError)
    }
}
