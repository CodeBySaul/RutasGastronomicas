package es.ieselrincon.saul.rutasgastronomicas.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// La app se dibuja de borde a borde. Esta función deja espacio para la barra
// de estado, la de navegación y el teclado, para que no tapen el contenido.
fun ajustarABarrasDelSistema(raiz: View) {
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
}
