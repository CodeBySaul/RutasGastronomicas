package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta
import es.ieselrincon.saul.rutasgastronomicas.model.Valoracion
import es.ieselrincon.saul.rutasgastronomicas.ui.theme.Borde
import es.ieselrincon.saul.rutasgastronomicas.ui.theme.Estrella
import es.ieselrincon.saul.rutasgastronomicas.ui.theme.Tarjeta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    viewModel: DetalleRutaViewModel,
    idUsuario: Int,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    // observeAsState conecta los LiveData del ViewModel con Compose:
    // cuando cambian, la pantalla se vuelve a dibujar sola.
    val ruta by viewModel.ruta.observeAsState()
    val valoraciones by viewModel.valoraciones.observeAsState(emptyList())

    // Estado propio de la pantalla: qué diálogo está abierto.
    var mostrarValorar by remember { mutableStateOf(false) }
    var mostrarEliminar by remember { mutableStateOf(false) }
    var valoracionEditada by remember { mutableStateOf<Valoracion?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = ruta?.nombre ?: "",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            painter = painterResource(R.drawable.ic_volver),
                            contentDescription = stringResource(R.string.volver)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEditar) {
                        Icon(
                            painter = painterResource(R.drawable.ic_editar),
                            contentDescription = stringResource(R.string.editar)
                        )
                    }
                    IconButton(onClick = { mostrarEliminar = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_eliminar),
                            contentDescription = stringResource(R.string.eliminar)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { relleno ->
        val rutaActual = ruta
        if (rutaActual == null) {
            // Mientras llegan los datos se muestra un indicador de carga.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { CabeceraRuta(rutaActual) }

                item { TituloSeccion(stringResource(R.string.paradas)) }
                if (rutaActual.establecimientos.isEmpty()) {
                    item { TextoSecundario(stringResource(R.string.sin_paradas)) }
                }
                items(rutaActual.establecimientos) { establecimiento ->
                    TarjetaEstablecimiento(establecimiento)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TituloSeccion(stringResource(R.string.valoraciones))
                        }
                        Button(onClick = { mostrarValorar = true }) {
                            Text(stringResource(R.string.valorar))
                        }
                    }
                }
                if (valoraciones.isEmpty()) {
                    item { TextoSecundario(stringResource(R.string.aun_sin_valoraciones)) }
                }
                items(valoraciones) { valoracion ->
                    TarjetaValoracion(
                        valoracion = valoracion,
                        esMia = valoracion.usuario.id == idUsuario,
                        onEditar = { valoracionEditada = valoracion },
                        onEliminar = { viewModel.eliminarValoracion(valoracion.id, idUsuario) }
                    )
                }
            }
        }
    }

    if (mostrarValorar) {
        DialogoValorar(
            onCancelar = { mostrarValorar = false },
            onAceptar = { puntuacion, comentario ->
                viewModel.valorar(idUsuario, puntuacion, comentario)
                mostrarValorar = false
            }
        )
    }

    // El mismo diálogo sirve para editar: se abre con los datos actuales.
    valoracionEditada?.let { valoracion ->
        DialogoValorar(
            titulo = stringResource(R.string.editar_valoracion),
            puntuacionInicial = valoracion.puntuacion,
            comentarioInicial = valoracion.comentario ?: "",
            onCancelar = { valoracionEditada = null },
            onAceptar = { puntuacion, comentario ->
                viewModel.editarValoracion(valoracion.id, idUsuario, puntuacion, comentario)
                valoracionEditada = null
            }
        )
    }

    if (mostrarEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarEliminar = false },
            title = { Text(stringResource(R.string.eliminar_ruta)) },
            text = { Text(stringResource(R.string.confirmar_eliminar_ruta)) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarEliminar = false
                    viewModel.eliminarRuta()
                }) {
                    Text(stringResource(R.string.eliminar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEliminar = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        )
    }
}

@Composable
fun CabeceraRuta(ruta: Ruta) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = ruta.tematica,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (ruta.valoracionMedia != null) {
                Text(
                    text = stringResource(
                        R.string.valoracion_media,
                        ruta.valoracionMedia,
                        ruta.numeroValoraciones
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = Estrella
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_lugar),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = ruta.ubicacion, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(4.dp))
        TextoSecundario(stringResource(R.string.precio_medio_valor, ruta.precioMedio))
        if (!ruta.descripcion.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = ruta.descripcion, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun TextoSecundario(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun TarjetaEstablecimiento(establecimiento: Establecimiento) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Tarjeta),
        border = BorderStroke(1.dp, Borde)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = establecimiento.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = establecimiento.tipo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextoSecundario(establecimiento.direccion)
            if (!establecimiento.especialidad.isNullOrBlank()) {
                TextoSecundario(stringResource(R.string.probar, establecimiento.especialidad))
            }
        }
    }
}

@Composable
fun TarjetaValoracion(
    valoracion: Valoracion,
    esMia: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Tarjeta),
        border = BorderStroke(1.dp, Borde)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = valoracion.usuario.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Estrellas(puntuacion = valoracion.puntuacion)
                if (!valoracion.comentario.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = valoracion.comentario, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextoSecundario(valoracion.fecha)
            }
            // Solo el autor puede modificar o borrar su valoración.
            if (esMia) {
                IconButton(onClick = onEditar) {
                    Icon(
                        painter = painterResource(R.drawable.ic_editar),
                        contentDescription = stringResource(R.string.editar_valoracion),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        painter = painterResource(R.drawable.ic_eliminar),
                        contentDescription = stringResource(R.string.eliminar_valoracion),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Dibuja 5 estrellas: las primeras en amarillo y el resto en gris.
// Si se pasa onElegir, se pueden pulsar para elegir la puntuación.
@Composable
fun Estrellas(puntuacion: Int, grande: Boolean = false, onElegir: ((Int) -> Unit)? = null) {
    Row {
        for (numero in 1..5) {
            val color = if (numero <= puntuacion) Estrella else Color.LightGray
            if (onElegir == null) {
                Icon(
                    painter = painterResource(R.drawable.ic_estrella),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(if (grande) 36.dp else 18.dp)
                )
            } else {
                IconButton(onClick = { onElegir(numero) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_estrella),
                        contentDescription = numero.toString(),
                        tint = color,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DialogoValorar(
    titulo: String = stringResource(R.string.valorar_ruta),
    puntuacionInicial: Int = 5,
    comentarioInicial: String = "",
    onCancelar: () -> Unit,
    onAceptar: (Int, String) -> Unit
) {
    var puntuacion by remember { mutableIntStateOf(puntuacionInicial) }
    var comentario by remember { mutableStateOf(comentarioInicial) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Estrellas(puntuacion = puntuacion, grande = true, onElegir = { puntuacion = it })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = comentario,
                    // El backend admite como máximo 300 caracteres.
                    onValueChange = { if (it.length <= 300) comentario = it },
                    label = { Text(stringResource(R.string.comentario)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAceptar(puntuacion, comentario.trim()) }) {
                Text(stringResource(R.string.aceptar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(stringResource(R.string.cancelar))
            }
        }
    )
}
