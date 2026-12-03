package es.ieselrincon.saul.rutasgastronomicas.ui.perfil

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.PerfilPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.Usuario
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {
    private val repositorio = Repositorio()

    private val _usuario = MutableLiveData<Usuario>()
    val usuario: LiveData<Usuario> = _usuario

    private val _guardado = MutableLiveData<Usuario>()
    val guardado: LiveData<Usuario> = _guardado

    private val _eliminado = MutableLiveData(false)
    val eliminado: LiveData<Boolean> = _eliminado

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun cargar(id: Int) {
        // Si ya está cargado (por ejemplo al girar el móvil) no se vuelve a pedir.
        if (_usuario.value != null) return
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerUsuario(id)) {
                is Resultado.Exito -> _usuario.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun guardar(id: Int, nombre: String, email: String, password: String) {
        if (nombre.isBlank() || email.isBlank()) {
            _error.value = "Escribe tu nombre y tu email"
            return
        }
        if (password.isNotEmpty() && password.length < 6) {
            _error.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        val datos = PerfilPeticion(nombre, email, password.ifEmpty { null })
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarUsuario(id, datos)) {
                is Resultado.Exito -> _guardado.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch {
            when (val resultado = repositorio.eliminarUsuario(id)) {
                is Resultado.Exito -> _eliminado.value = true
                is Resultado.Error -> _error.value = resultado.mensaje
            }
        }
    }
}
