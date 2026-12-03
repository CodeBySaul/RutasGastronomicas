package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento
import es.ieselrincon.saul.rutasgastronomicas.model.EstablecimientoPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta
import es.ieselrincon.saul.rutasgastronomicas.model.RutaPeticion
import kotlinx.coroutines.launch

class FormularioRutaViewModel : ViewModel() {
    private val repositorio = Repositorio()
    private var yaCargado = false

    // La ruta que se está editando (no se usa al crear una nueva).
    private val _ruta = MutableLiveData<Ruta>()
    val ruta: LiveData<Ruta> = _ruta

    // Todos los establecimientos, para poder elegir las paradas.
    private val _establecimientos = MutableLiveData<List<Establecimiento>>(emptyList())
    val establecimientos: LiveData<List<Establecimiento>> = _establecimientos

    // Ids de los establecimientos marcados como paradas de la ruta.
    private val _idsParadas = MutableLiveData<List<Int>>(emptyList())
    val idsParadas: LiveData<List<Int>> = _idsParadas

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _guardado = MutableLiveData(false)
    val guardado: LiveData<Boolean> = _guardado

    // Pasa a true cuando se acaba de crear un establecimiento desde el diálogo de paradas.
    private val _establecimientoCreado = MutableLiveData(false)
    val establecimientoCreado: LiveData<Boolean> = _establecimientoCreado

    // idRuta es null cuando se crea una ruta nueva.
    fun cargar(idRuta: Int?) {
        if (yaCargado) {
            return
        }
        yaCargado = true
        viewModelScope.launch {
            when (val resultado = repositorio.listarEstablecimientos()) {
                is Resultado.Exito -> _establecimientos.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
            if (idRuta != null) {
                when (val resultado = repositorio.obtenerRuta(idRuta)) {
                    is Resultado.Exito -> {
                        _ruta.value = resultado.datos
                        _idsParadas.value = resultado.datos.establecimientos.map { it.id }
                    }
                    is Resultado.Error -> _error.value = resultado.mensaje
                }
            }
        }
    }

    fun cambiarParadas(ids: List<Int>) {
        _idsParadas.value = ids
    }

    // Crea un establecimiento sin salir del formulario de la ruta. Si sale bien,
    // se añade a la lista y queda marcado como parada.
    fun crearEstablecimiento(nombre: String, direccion: String, tipo: String, especialidad: String) {
        if (nombre.isBlank() || direccion.isBlank() || tipo.isBlank()) {
            _error.value = "El nombre, la dirección y el tipo son obligatorios"
            return
        }
        val datos = EstablecimientoPeticion(nombre, direccion, tipo, especialidad.ifBlank { null })
        viewModelScope.launch {
            when (val resultado = repositorio.crearEstablecimiento(datos)) {
                is Resultado.Exito -> {
                    val nuevo = resultado.datos
                    _establecimientos.value = (_establecimientos.value ?: emptyList()) + nuevo
                    _idsParadas.value = (_idsParadas.value ?: emptyList()) + nuevo.id
                    _establecimientoCreado.value = true
                }
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    // La pantalla llama a esta función después de volver a abrir el diálogo
    // de paradas, para que no se abra otra vez (por ejemplo al girar el móvil).
    fun establecimientoCreadoAtendido() {
        _establecimientoCreado.value = false
    }

    fun guardar(
        idRuta: Int?,
        nombre: String,
        descripcion: String,
        ubicacion: String,
        tematica: String,
        precioTexto: String
    ) {
        // Las mismas comprobaciones que hace el backend, para avisar antes de enviar.
        if (nombre.isBlank() || ubicacion.isBlank() || tematica.isBlank()) {
            _error.value = "El nombre, la ubicación y la temática son obligatorios"
            return
        }
        val precio = precioTexto.replace(',', '.').toDoubleOrNull()
        if (precio == null || precio < 0) {
            _error.value = "El precio medio debe ser un número que no sea negativo"
            return
        }

        val datos = RutaPeticion(nombre, descripcion.ifBlank { null }, ubicacion, tematica, precio)
        viewModelScope.launch {
            // Primero se guarda la ruta (POST si es nueva, PUT si se edita)...
            val resultado = if (idRuta == null) {
                repositorio.crearRuta(datos)
            } else {
                repositorio.actualizarRuta(idRuta, datos)
            }
            when (resultado) {
                is Resultado.Error -> _error.value = resultado.mensaje
                is Resultado.Exito -> {
                    // ...y después sus paradas, con el id que ha devuelto el backend.
                    val ids = _idsParadas.value ?: emptyList()
                    when (val paradas = repositorio.cambiarEstablecimientos(resultado.datos.id, ids)) {
                        is Resultado.Exito -> _guardado.value = true
                        is Resultado.Error -> _error.value = paradas.mensaje
                    }
                }
            }
        }
    }
}
