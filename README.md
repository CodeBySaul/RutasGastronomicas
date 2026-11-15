# Rutas Gastronómicas

App Android para descubrir rutas gastronómicas de Gran Canaria. Cada ruta tiene una temática y recorre varios establecimientos, y los usuarios registrados las valoran.

El proyecto tiene dos partes:

- `backend/`: API REST con Spring Boot, Spring Data JPA (Hibernate) y MariaDB.
- `android/`: app en Kotlin con arquitectura MVVM. Las pantallas son XML, salvo el detalle de ruta, hecho con Jetpack Compose.

> Pendiente: documentación del modelo de datos (E/R, UML y relacional), casos de uso y manuales de instalación y de usuario con capturas.

## Requisitos

- JDK 21
- MariaDB
- IntelliJ IDEA (backend) y Android Studio (app)

## Arrancar el backend

1. Crea la base de datos en MariaDB:

   ```sql
   CREATE DATABASE rutas_gastronomicas;
   ```

2. En `backend/src/main/resources`, copia `application.properties.example` como `application.properties` y escribe tu contraseña de MariaDB. Ese archivo no se sube a Git.
3. Abre la carpeta `backend` con IntelliJ y ejecuta `RutasGastronomicasApplication`. También se puede arrancar desde una terminal en `backend` con `mvnw.cmd spring-boot:run`.

Hibernate crea las tablas al arrancar. Si la base de datos está vacía, `DatosIniciales` inserta rutas, establecimientos y valoraciones de ejemplo (los establecimientos son inventados) y dos usuarios de prueba; sus credenciales están en `DatosIniciales.java`.

La API queda en `http://localhost:8080/api`.

## Arrancar la app Android

1. Abre la carpeta `android` con Android Studio.
2. Con el backend en marcha, ejecuta la app en el emulador.
3. En Android 16 o superior, la app pide permiso para acceder a la red local. Hay que aceptarlo: sin él no puede conectar con el backend.

La app llama a `http://10.0.2.2:8080/api/`, que es el ordenador visto desde el emulador. Para usar un móvil real, cambia `URL_BASE` en `RetrofitClient.kt` por la IP del ordenador.

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/usuarios` | Registra un usuario |
| POST | `/api/usuarios/login` | Inicia sesión |
| GET | `/api/rutas` | Lista las rutas |
| GET | `/api/rutas/{id}` | Devuelve una ruta |
| POST | `/api/rutas` | Crea una ruta |
| PUT | `/api/rutas/{id}` | Modifica una ruta |
| DELETE | `/api/rutas/{id}` | Elimina una ruta y sus valoraciones |
| GET | `/api/rutas/{id}/establecimientos` | Lista las paradas de una ruta |
| POST | `/api/rutas/{id}/establecimientos/{idEstablecimiento}` | Añade una parada |
| PUT | `/api/rutas/{id}/establecimientos` | Sustituye todas las paradas (lista de ids) |
| DELETE | `/api/rutas/{id}/establecimientos/{idEstablecimiento}` | Quita una parada |
| GET, POST | `/api/establecimientos` | Lista o crea establecimientos |
| GET, PUT, DELETE | `/api/establecimientos/{id}` | Consulta, modifica o elimina un establecimiento |
| GET, POST | `/api/rutas/{id}/valoraciones` | Lista las valoraciones de una ruta o añade una |
| DELETE | `/api/valoraciones/{id}` | Elimina una valoración |

Los errores se devuelven como `{"error": "mensaje"}` con el código 400 (datos no válidos), 401 (credenciales incorrectas), 404 (no existe) o 409 (conflicto con datos existentes).
