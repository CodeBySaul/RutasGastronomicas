# Rutas Gastronómicas

App Android para descubrir rutas gastronómicas de Gran Canaria. Cada ruta tiene una temática y recorre varios establecimientos, y los usuarios registrados las valoran.

El proyecto tiene dos partes:

- `backend/`: API REST con Spring Boot, Spring Data JPA (Hibernate) y MariaDB.
- `android/`: app en Kotlin con arquitectura MVVM. Las pantallas son XML, salvo el detalle de ruta, hecho con Jetpack Compose.

> Pendiente: casos de uso, documentación del ORM y manuales de instalación y de usuario con capturas.

## Modelo de datos

### Esquema entidad-relación

```mermaid
flowchart LR
    U[USUARIO] ---|1| R1{realiza} ---|N| V[VALORACION]
    R[RUTA] ---|1| R2{recibe} ---|N| V
    R ---|N| R3{incluye} ---|M| E[ESTABLECIMIENTO]

    U --- u1([id - clave]) & u2([nombre]) & u3([email]) & u4([password])
    R --- r1([id - clave]) & r2([nombre]) & r3([descripcion]) & r4([ubicacion]) & r5([tematica]) & r6([precio_medio])
    E --- e1([id - clave]) & e2([nombre]) & e3([direccion]) & e4([tipo]) & e5([especialidad])
    V --- v1([id - clave]) & v2([puntuacion]) & v3([comentario]) & v4([fecha])
```

- Un usuario realiza muchas valoraciones y cada valoración es de un solo usuario (1:N).
- Una ruta recibe muchas valoraciones y cada valoración es de una sola ruta (1:N).
- Una ruta incluye varios establecimientos (sus paradas) y un establecimiento puede estar en varias rutas (N:M).

### Diagrama UML de clases

Cada entidad pasa a ser una clase y cada relación, una asociación con su multiplicidad. La relación N:M queda como una colección de establecimientos dentro de `Ruta`.

```mermaid
classDiagram
    class Usuario {
        -Integer id
        -String nombre
        -String email
        -String password
    }
    class Ruta {
        -Integer id
        -String nombre
        -String descripcion
        -String ubicacion
        -String tematica
        -Double precioMedio
        +getValoracionMedia() Double
        +getNumeroValoraciones() int
    }
    class Establecimiento {
        -Integer id
        -String nombre
        -String direccion
        -String tipo
        -String especialidad
    }
    class Valoracion {
        -Integer id
        -Integer puntuacion
        -String comentario
        -LocalDate fecha
    }
    Usuario "1" -- "0..*" Valoracion : realiza
    Ruta "1" -- "0..*" Valoracion : recibe
    Ruta "0..*" -- "0..*" Establecimiento : incluye
```

### Modelo relacional

Cada clase pasa a ser una tabla. Las relaciones 1:N se guardan con una clave ajena en `valoraciones`, y la N:M necesita una tabla intermedia, `ruta_establecimiento`, cuya clave primaria son las dos claves ajenas juntas.

```
usuarios (id, nombre, email, password)
    PK: id          UNIQUE: email

rutas (id, nombre, descripcion, ubicacion, tematica, precio_medio)
    PK: id

establecimientos (id, nombre, direccion, tipo, especialidad)
    PK: id

valoraciones (id, puntuacion, comentario, fecha, usuario_id, ruta_id)
    PK: id          UNIQUE: (usuario_id, ruta_id)
    FK: usuario_id -> usuarios.id
    FK: ruta_id    -> rutas.id

ruta_establecimiento (ruta_id, establecimiento_id)
    PK: (ruta_id, establecimiento_id)
    FK: ruta_id            -> rutas.id
    FK: establecimiento_id -> establecimientos.id
```

```mermaid
erDiagram
    usuarios ||--o{ valoraciones : "usuario_id"
    rutas ||--o{ valoraciones : "ruta_id"
    rutas ||--o{ ruta_establecimiento : "ruta_id"
    establecimientos ||--o{ ruta_establecimiento : "establecimiento_id"
```

### Campos, claves y relaciones

**usuarios**

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| id | INT | PK, autoincremental | Identificador |
| nombre | VARCHAR(80) | NOT NULL | Nombre que se muestra en las valoraciones |
| email | VARCHAR(120) | NOT NULL, UNIQUE | Se usa para iniciar sesión |
| password | VARCHAR(100) | NOT NULL | Contraseña cifrada con BCrypt |

**rutas**

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| id | INT | PK, autoincremental | Identificador |
| nombre | VARCHAR(100) | NOT NULL | Nombre de la ruta |
| descripcion | VARCHAR(500) | | Texto opcional |
| ubicacion | VARCHAR(80) | NOT NULL | Municipio o zona |
| tematica | VARCHAR(40) | NOT NULL | Tapas, quesos, vinos… |
| precio_medio | DOUBLE | NOT NULL | Gasto medio por persona, en euros |

**establecimientos**

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| id | INT | PK, autoincremental | Identificador |
| nombre | VARCHAR(100) | NOT NULL | Nombre del local |
| direccion | VARCHAR(150) | NOT NULL | Dirección |
| tipo | VARCHAR(40) | NOT NULL | Bar, restaurante, bodega… |
| especialidad | VARCHAR(150) | | Lo que se recomienda probar |

**valoraciones**

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| id | INT | PK, autoincremental | Identificador |
| puntuacion | INT | NOT NULL | De 1 a 5 |
| comentario | VARCHAR(300) | | Texto opcional |
| fecha | DATE | NOT NULL | Día en que se hizo |
| usuario_id | INT | NOT NULL, FK a usuarios | Quién valora |
| ruta_id | INT | NOT NULL, FK a rutas | Qué ruta se valora |

La pareja (usuario_id, ruta_id) es única: un usuario solo puede valorar una vez cada ruta.

**ruta_establecimiento**

| Campo | Tipo | Restricciones | Descripción |
|---|---|---|---|
| ruta_id | INT | PK, FK a rutas | Ruta |
| establecimiento_id | INT | PK, FK a establecimientos | Parada de esa ruta |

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
