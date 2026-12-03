package es.ieselrincon.saul.rutasgastronomicas.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.ieselrincon.saul.rutasgastronomicas.data.Repositorio
import es.ieselrincon.saul.rutasgastronomicas.data.Resultado
import es.ieselrincon.saul.rutasgastronomicas.model.Usuario
import kotlinx.coroutines.launch

// Lo usan las pantallas de inicio de sesión y de registro.
class LoginViewModel : ViewModel() {
    private val repositorio = Repositorio()

    // Hay dos variables para cada dato.
    // _usuario: aquí el ViewModel guarda el dato.
    // usuario: aquí la pantalla lo lee, pero no puede cambiarlo.
    // Con "error" y "cargando" pasa lo mismo.
    private val _usuario = MutableLiveData<Usuario>()
    val usuario: LiveData<Usuario> = _usuario

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Escribe tu email y tu contraseña"
            return
        }
        _cargando.value = true
        // viewModelScope lanza la llamada en segundo plano sin bloquear la pantalla.
        viewModelScope.launch {
            when (val resultado = repositorio.iniciarSesion(email, password)) {
                is Resultado.Exito -> _usuario.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
            _cargando.value = false
        }
    }

    fun registrar(nombre: String, email: String, password: String) {
        if (nombre.isBlank() || email.isBlank()) {
            _error.value = "Escribe tu nombre y tu email"
            return
        }
        if (password.length < 6) {
            _error.value = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        _cargando.value = true
        viewModelScope.launch {
            when (val resultado = repositorio.registrar(nombre, email, password)) {
                is Resultado.Exito -> _usuario.value = resultado.datos
                is Resultado.Error -> _error.value = resultado.mensaje
            }
            _cargando.value = false
        }
    }
}
