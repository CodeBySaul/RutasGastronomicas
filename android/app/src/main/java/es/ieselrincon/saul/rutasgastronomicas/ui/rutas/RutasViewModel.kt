package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta
import kotlinx.coroutines.launch

class RutasViewModel : ViewModel() {
    private val repositorio = Repositorio()

    // Todas las rutas que ha devuelto el backend, sin filtrar.
    private var todas: List<Ruta> = emptyList()
    private var textoBusqueda = ""

    // Las rutas que se muestran: las que coinciden con la búsqueda.
    private val _rutas = MutableLiveData<List<Ruta>>()
    val rutas: LiveData<List<Ruta>> = _rutas

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    fun cargar() {
        _cargando.value = true
        viewModelScope.launch {
            when (val resultado = repositorio.listarRutas()) {
                is Resultado.Exito -> {
                    todas = resultado.datos
                    filtrar()
                }
                is Resultado.Error -> _error.value = resultado.mensaje
            }
            _cargando.value = false
        }
    }

    fun buscar(texto: String) {
        textoBusqueda = texto.trim()
        filtrar()
    }

    private fun filtrar() {
        _rutas.value = todas.filter { ruta ->
            ruta.nombre.contains(textoBusqueda, ignoreCase = true) ||
                ruta.tematica.contains(textoBusqueda, ignoreCase = true) ||
                ruta.ubicacion.contains(textoBusqueda, ignoreCase = true)
        }
    }
}
