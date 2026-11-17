# Rutas Gastronómicas

App Android para descubrir rutas gastronómicas de Gran Canaria. Cada ruta tiene una temática y recorre varios establecimientos, y los usuarios registrados las valoran.

El proyecto tiene dos partes:

- `backend/`: API REST con Spring Boot, Spring Data JPA (Hibernate) y MariaDB.
- `android/`: app en Kotlin con arquitectura MVVM. Las pantallas son XML, salvo el detalle de ruta, hecho con Jetpack Compose.

> Pendiente: manuales de instalación y de usuario con capturas.

## Casos de uso

Hay dos actores: el **visitante**, que aún no ha iniciado sesión, y el **usuario registrado**. La sesión se guarda en el móvil, así que al abrir la app no hace falta volver a identificarse.

| Nº | Caso de uso | Actor | Qué ocurre | Si falla |
|---|---|---|---|---|
| 1 | Registrarse | Visitante | Escribe nombre, email y contraseña (mínimo 6 caracteres). Se crea la cuenta y entra en la app. | El email ya existe: aviso y no se crea. |
| 2 | Iniciar sesión | Visitante | Escribe email y contraseña y ve la lista de rutas. | Datos incorrectos: aviso. |
| 3 | Cerrar sesión | Usuario | Pulsa el icono de salir y vuelve a la pantalla de acceso. | |
| 4 | Ver las rutas | Usuario | La lista muestra de cada ruta su nombre, temática, ubicación, precio medio, número de paradas y nota media. | Sin conexión con el servidor: aviso. |
| 5 | Buscar rutas | Usuario | Escribe en el buscador y la lista se filtra por nombre, temática o ubicación. | Sin coincidencias: «No hay rutas que mostrar». |
| 6 | Ver el detalle de una ruta | Usuario | Pulsa una ruta y ve su descripción, sus paradas y sus valoraciones. | |
| 7 | Crear una ruta | Usuario | Rellena el formulario, elige las paradas entre los establecimientos y guarda. | Faltan nombre, ubicación o temática, o el precio es negativo o no es un número: aviso y no se guarda. |
| 8 | Editar una ruta | Usuario | Desde el detalle pulsa el lápiz, cambia los datos o las paradas y guarda. | Igual que el caso 7. |
| 9 | Eliminar una ruta | Usuario | Desde el detalle pulsa la papelera y confirma. Se borran la ruta y sus valoraciones; los establecimientos se conservan. | |
| 10 | Gestionar establecimientos | Usuario | Con el icono de cubiertos ve la lista y puede crear, editar y eliminar. Al eliminar uno, desaparece de todas las rutas que lo incluían. | Faltan nombre, dirección o tipo: aviso. |
| 11 | Valorar una ruta | Usuario | Desde el detalle pulsa «Valorar», elige de 1 a 5 estrellas y escribe un comentario opcional. La nota media se actualiza. | Ya la había valorado: aviso. Solo se puede valorar una vez cada ruta. |
| 12 | Eliminar una valoración | Usuario | La papelera solo aparece en sus propias valoraciones, y el servidor comprueba que sea su autor. | Si no lo es, el servidor lo rechaza (403). |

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

## ORM

El ORM es Hibernate, que usamos a través de Spring Data JPA. Cada clase del paquete `models` representa una tabla y sus anotaciones JPA dicen cómo se guarda. Con `spring.jpa.hibernate.ddl-auto=update`, Hibernate crea las tablas al arrancar a partir de las clases, sin escribir SQL.

### Entidades

| Clase | Tabla | Particularidades |
|---|---|---|
| `Usuario` | `usuarios` | `email` es único. `password` se guarda cifrada y no se envía en el JSON. |
| `Ruta` | `rutas` | Tiene las listas de paradas y de valoraciones. Calcula la nota media. |
| `Establecimiento` | `establecimientos` | Lado inverso de la relación N:M con `Ruta`. |
| `Valoracion` | `valoraciones` | Guarda las dos claves ajenas. La pareja (usuario, ruta) es única. |

Todas siguen el mismo patrón:

- `@Entity` y `@Table(name = "...")` para indicar la tabla.
- `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)` en `id`: la clave la genera MariaDB con AUTO_INCREMENT.
- `@Column(length = ..., nullable = ...)` en los demás atributos.
- Constructor vacío (lo exige JPA), constructor con datos, getters y setters.

### Relaciones mapeadas

| Relación | Tipo | Lado propietario | Lado inverso |
|---|---|---|---|
| `Usuario` y `Valoracion` | 1:N | `Valoracion.usuario` | `Usuario.valoraciones` |
| `Ruta` y `Valoracion` | 1:N | `Valoracion.ruta` | `Ruta.valoraciones` |
| `Ruta` y `Establecimiento` | N:M | `Ruta.establecimientos` | `Establecimiento.rutas` |

El lado propietario es el que define la clave ajena (en las 1:N, el de `@ManyToOne`) o la tabla intermedia (en la N:M). El lado inverso lleva `mappedBy` y no crea nada en la base de datos: solo lee la relación desde el otro extremo.

**1:N entre `Usuario` y `Valoracion`** (la de `Ruta` y `Valoracion` es igual, con `ruta_id`):

```java
// Valoracion: crea la columna usuario_id
@ManyToOne
@JoinColumn(name = "usuario_id", nullable = false)
private Usuario usuario;

// Usuario: lista de sus valoraciones
@OneToMany(mappedBy = "usuario")
private List<Valoracion> valoraciones = new ArrayList<>();
```

**N:M entre `Ruta` y `Establecimiento`**, que necesita la tabla intermedia `ruta_establecimiento`:

```java
// Ruta: define la tabla intermedia
@ManyToMany
@JoinTable(
        name = "ruta_establecimiento",
        joinColumns = @JoinColumn(name = "ruta_id"),
        inverseJoinColumns = @JoinColumn(name = "establecimiento_id"))
private Set<Establecimiento> establecimientos = new HashSet<>();

// Establecimiento: lado inverso
@ManyToMany(mappedBy = "establecimientos")
private Set<Ruta> rutas = new HashSet<>();
```

### Repositorios

Hay un repositorio por entidad, en el paquete `repositories`. Cada uno es una interfaz que extiende `JpaRepository<Entidad, Integer>`, y Spring genera `findAll`, `findById`, `save`, `deleteById`… sin escribir código. Solo hay dos consultas añadidas, que Spring crea a partir del nombre del método:

- `UsuarioRepository.findByEmail(email)`: busca un usuario por su email.
- `ValoracionRepository.existsByUsuarioAndRuta(usuario, ruta)`: comprueba si un usuario ya valoró una ruta.

### Decisiones del mapeo

- **Sin `cascade`.** Al eliminar hay que borrar a mano lo que depende. `RutaService.eliminar` borra primero las valoraciones de la ruta. `EstablecimientoService.eliminar` quita el establecimiento de las rutas que lo incluyen antes de borrarlo. Ambos métodos son `@Transactional`, así que se hacen juntos o no se hace ninguno.
- **`Set` en la N:M y `List` en las 1:N.** Un establecimiento no puede repetirse en la misma ruta. Las valoraciones sí forman una lista, y en `Ruta` se ordenan con `@OrderBy("id DESC")`, las más recientes primero.
- **`@JsonIgnore`** en `password`, en los lados inversos y en `Valoracion.ruta`. Sin él, al convertir a JSON la ruta contendría sus valoraciones, y cada valoración su ruta, en un bucle sin fin.
- **Atributos calculados.** `getValoracionMedia()` y `getNumeroValoraciones()` de `Ruta` no son columnas: se calculan con la lista de valoraciones y aparecen en el JSON.
- **Carga perezosa.** Las listas se leen de la base de datos solo cuando se usan. `spring.jpa.open-in-view=true` mantiene la sesión de Hibernate abierta hasta generar el JSON, para poder leerlas.

## Pruebas con la base de datos

Las pruebas están en `backend/src/test/java/com/ieselrincon/rutasgastronomicas/PruebasBaseDatosTest.java`. Usan JUnit y se ejecutan contra la MariaDB real, la de `application.properties`. Todas las rutas de prueba empiezan por `ZZ-PRUEBA` y se borran al terminar cada prueba, así que no quedan datos.

| Prueba | Qué comprueba |
|---|---|
| `conexionConLaBaseDeDatos` | Abre una conexión con MariaDB y comprueba que es válida y que apunta a una base de datos. |
| `insertarYBorrar` | Inserta una ruta, comprueba que existe, la borra y comprueba que ya no existe. |
| `crudCompleto` | Crea una ruta, la lee, cambia su descripción y su precio, vuelve a leerla y la elimina. |

Para ejecutarlas, con MariaDB en marcha, abre una terminal en `backend` y escribe `mvnw.cmd test`. En IntelliJ también se pueden lanzar con clic derecho sobre la clase y **Run**. La salida de la última ejecución fue:

```
CONECTAR: MariaDB, base de datos rutas_gastronomicas
INSERTAR: ruta con id 8
BORRAR: ¿sigue existiendo? false
CREAR: id 7, precio 12.5
LEER: ZZ-PRUEBA crud
ACTUALIZAR: precio 15.0, descripción 'Descripción cambiada'
ELIMINAR: ¿sigue existiendo? false
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

## Gestión de tareas

Las tareas se siguen en un tablero de GitHub Projects con las columnas Todo, In Progress y Done: [Rutas Gastronómicas - Tareas](https://github.com/users/CodeBySaul/projects/1). Cada tarea es una incidencia del repositorio y, cuando se termina, se cierra indicando el commit que la cubre.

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
| DELETE | `/api/valoraciones/{id}?usuarioId={idUsuario}` | Elimina una valoración; solo puede hacerlo su autor |

Los errores se devuelven como `{"error": "mensaje"}` con el código 400 (datos no válidos), 401 (credenciales incorrectas), 403 (no tiene permiso), 404 (no existe) o 409 (conflicto con datos existentes).

### Permisos

- Solo el autor puede eliminar su valoración. La app envía su id (`usuarioId`) y la API responde 403 si no coincide con el del autor.
- Las rutas y los establecimientos son un catálogo compartido: cualquier usuario registrado puede crearlos, editarlos y eliminarlos.
- La API no usa tokens: se fía del `usuarioId` que envía la app, así que no puede impedir que alguien se haga pasar por otro usuario. Es una simplificación de este proyecto; un sistema real usaría Spring Security con tokens (JWT).
