package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta
import es.ieselrincon.saul.rutasgastronomicas.model.Valoracion
import es.ieselrincon.saul.rutasgastronomicas.model.ValoracionPeticion
import kotlinx.coroutines.launch

class DetalleRutaViewModel : ViewModel() {
    private val repositorio = Repositorio()
    private var idRuta = -1

    private val _ruta = MutableLiveData<Ruta>()
    val ruta: LiveData<Ruta> = _ruta

    private val _valoraciones = MutableLiveData<List<Valoracion>>(emptyList())
    val valoraciones: LiveData<List<Valoracion>> = _valoraciones

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _eliminada = MutableLiveData(false)
    val eliminada: LiveData<Boolean> = _eliminada

    fun cargar(id: Int) {
        idRuta = id
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerRuta(id)) {
                is Resultado.Exito -> _ruta.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
            when (val resultado = repositorio.listarValoraciones(id)) {
                is Resultado.Exito -> _valoraciones.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun valorar(idUsuario: Int, puntuacion: Int, comentario: String) {
        val datos = ValoracionPeticion(idUsuario, puntuacion, comentario.ifBlank { null })
        viewModelScope.launch {
            when (val resultado = repositorio.crearValoracion(idRuta, datos)) {
                // Se vuelve a cargar para actualizar la lista y la nota media.
                is Resultado.Exito -> cargar(idRuta)
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun editarValoracion(idValoracion: Int, idUsuario: Int, puntuacion: Int, comentario: String) {
        val datos = ValoracionPeticion(idUsuario, puntuacion, comentario.ifBlank { null })
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarValoracion(idValoracion, datos)) {
                is Resultado.Exito -> cargar(idRuta)
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun eliminarValoracion(idValoracion: Int, idUsuario: Int) {
        viewModelScope.launch {
            when (val resultado = repositorio.eliminarValoracion(idValoracion, idUsuario)) {
                is Resultado.Exito -> cargar(idRuta)
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun eliminarRuta() {
        viewModelScope.launch {
            when (val resultado = repositorio.eliminarRuta(idRuta)) {
                is Resultado.Exito -> _eliminada.value = true
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }
}
