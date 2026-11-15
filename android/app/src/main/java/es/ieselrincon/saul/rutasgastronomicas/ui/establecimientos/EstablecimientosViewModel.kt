package es.ieselrincon.saul.rutasgastronomicas.ui.establecimientos

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento
import es.ieselrincon.saul.rutasgastronomicas.model.EstablecimientoPeticion
import kotlinx.coroutines.launch

class EstablecimientosViewModel : ViewModel() {
    private val repositorio = Repositorio()

    private val _establecimientos = MutableLiveData<List<Establecimiento>>()
    val establecimientos: LiveData<List<Establecimiento>> = _establecimientos

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun cargar() {
        viewModelScope.launch {
            when (val resultado = repositorio.listarEstablecimientos()) {
                is Resultado.Exito -> _establecimientos.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    // id es null cuando se crea un establecimiento nuevo.
    fun guardar(id: Int?, nombre: String, direccion: String, tipo: String, especialidad: String) {
        if (nombre.isBlank() || direccion.isBlank() || tipo.isBlank()) {
            _error.value = "El nombre, la dirección y el tipo son obligatorios"
            return
        }
        val datos = EstablecimientoPeticion(nombre, direccion, tipo, especialidad.ifBlank { null })
        viewModelScope.launch {
            val resultado = if (id == null) {
                repositorio.crearEstablecimiento(datos)
            } else {
                repositorio.actualizarEstablecimiento(id, datos)
            }
            when (resultado) {
                is Resultado.Exito -> cargar()
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch {
            when (val resultado = repositorio.eliminarEstablecimiento(id)) {
                is Resultado.Exito -> cargar()
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }
}
