# Rutas Gastronómicas

App Android para descubrir rutas gastronómicas de Gran Canaria. Cada ruta tiene una temática y recorre varios establecimientos, y los usuarios registrados las valoran.

El proyecto tiene dos partes:

- `backend/`: API REST con Spring Boot, Spring Data JPA (Hibernate) y MariaDB.
- `android/`: app en Kotlin con arquitectura MVVM. Las pantallas son XML, salvo el detalle de ruta, hecho con Jetpack Compose.

## Tecnologías

**Backend (`backend/`)**

- Java 21 y Maven.
- Spring Boot 4.1.2, con Spring Web MVC para la API REST.
- Spring Data JPA con Hibernate como ORM.
- MariaDB como base de datos, con su conector JDBC.
- Bean Validation para validar los datos que recibe la API.
- BCrypt (`spring-security-crypto`) para cifrar las contraseñas.
- JUnit para las pruebas con la base de datos.

**App Android (`android/`)**

- Kotlin 2.2, con Android Gradle Plugin 9.4.1 y Gradle 9.6.0.
- Android 7.0 o superior (`minSdk 24`), compilada con el SDK 37.
- Interfaz en XML con Material 3, y una pantalla en Jetpack Compose.
- Arquitectura MVVM con ViewModel y LiveData.
- Retrofit con Gson para llamar a la API.
- SharedPreferences para recordar la sesión.

**Herramientas**

- IntelliJ IDEA y Android Studio.
- Git y GitHub, con GitHub Projects como gestor de tareas.
- Mermaid para los diagramas del README.
- Google Chrome, para generar los PDF de los manuales.

## Casos de uso

Hay dos actores: el **visitante**, que aún no ha iniciado sesión, y el **usuario registrado**. La sesión se guarda en el móvil, así que al abrir la app no hace falta volver a identificarse.

![Diagrama de casos de uso](docs/diagramas/casos-de-uso.png)

Las flechas discontinuas «extend» indican acciones opcionales: buscar sobre la lista de rutas y elegir paradas al crear o editar una ruta. Los números del diagrama son los de la tabla.

| Nº | Caso de uso | Actor | Qué ocurre | Si falla |
|---|---|---|---|---|
| 1 | Registrarse | Visitante | Escribe nombre, email y contraseña (mínimo 6 caracteres). Se crea la cuenta y entra en la app. | El email ya existe: aviso y no se crea. |
| 2 | Iniciar sesión | Visitante | Escribe email y contraseña y ve la lista de rutas. | Datos incorrectos: aviso. |
| 3 | Cerrar sesión | Usuario registrado | Pulsa el icono de salir y vuelve a la pantalla de acceso. | |
| 4 | Ver las rutas | Usuario registrado | La lista muestra de cada ruta su nombre, temática, ubicación, precio medio, número de paradas y nota media. | Sin conexión con el servidor: aviso. |
| 5 | Buscar rutas | Usuario registrado | Extiende el caso 4. Escribe en el buscador y la lista se filtra por nombre, temática o ubicación. | Sin coincidencias: «No hay rutas que mostrar». |
| 6 | Ver el detalle de una ruta | Usuario registrado | Pulsa una ruta y ve su descripción, sus paradas y sus valoraciones. | |
| 7 | Crear una ruta | Usuario registrado | Rellena el formulario y guarda. Las paradas se eligen en el caso 8. | Faltan nombre, ubicación o temática, o el precio es negativo o no es un número: aviso y no se guarda. |
| 8 | Elegir paradas | Usuario registrado | Extiende los casos 7 y 9. Marca los establecimientos que forman la ruta. Si falta alguno, pulsa «Nuevo establecimiento» en el mismo diálogo: lo crea y queda marcado. Es opcional: una ruta puede guardarse sin paradas. | Faltan nombre, dirección o tipo del establecimiento nuevo: aviso. |
| 9 | Editar una ruta | Usuario registrado | Desde el detalle pulsa el lápiz, cambia los datos o las paradas y guarda. | Igual que el caso 7. |
| 10 | Eliminar una ruta | Usuario registrado | Desde el detalle pulsa la papelera y confirma. Se borran la ruta y sus valoraciones; los establecimientos se conservan. | |
| 11 | Valorar una ruta | Usuario registrado | Desde el detalle pulsa «Valorar», elige de 1 a 5 estrellas y escribe un comentario opcional. La nota media se actualiza. | Ya la había valorado: aviso. Solo se puede valorar una vez cada ruta. |
| 12 | Eliminar una valoración | Usuario registrado | La papelera solo aparece en sus propias valoraciones, y el servidor comprueba que sea su autor. | Si no lo es, el servidor lo rechaza (403). |
| 13 | Gestionar establecimientos | Usuario registrado | Con el icono de cubiertos ve la lista y puede crear, editar y eliminar. Al eliminar uno, desaparece de todas las rutas que lo incluían. | Faltan nombre, dirección o tipo: aviso. |

## Modelo de datos

### Esquema entidad-relación

![Esquema entidad-relación](docs/diagramas/esquema-er.png)

Notación: cada rectángulo es una entidad y cada rombo, una relación. El atributo en negrita y subrayado es la clave primaria. El par `(mín,máx)` junto a una entidad indica con cuántas ocurrencias de esa entidad se puede relacionar una sola ocurrencia de la otra, y `(1:N)` o `(N:M)` es el tipo de la relación.

| Relación | Tipo | Cardinalidades | Cómo se lee |
|---|---|---|---|
| Realiza | 1:N | Usuario (1,1), Valoracion (0,n) | Cada valoración la hace un usuario, y un usuario puede hacer de 0 a n valoraciones. |
| Recibe | 1:N | Ruta (1,1), Valoracion (0,n) | Cada valoración es de una ruta, y una ruta puede recibir de 0 a n valoraciones. |
| Incluye | N:M | Ruta (0,n), Establecimiento (0,n) | Una ruta puede tener de 0 a n paradas, y un establecimiento puede estar en de 0 a n rutas. |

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

## Manual de instalación

Este manual explica cómo instalar y ejecutar la aplicación en un ordenador nuevo. Se probó en Windows 11.

### Requisitos

- JDK 21.
- MariaDB, con un usuario que pueda crear bases de datos (en clase se usa `root`).
- IntelliJ IDEA, para abrir y ejecutar el backend.
- Android Studio, con un emulador de Android o un móvil con la depuración USB activada.
- Git.

### 1. Descargar el proyecto

Clona el repositorio. La carpeta que se crea contiene `backend/` y `android/`. El repositorio es privado: hace falta tener acceso a él.

```
git clone https://github.com/CodeBySaul/RutasGastronomicas.git
```

### 2. Crear la base de datos

Abre una consola de MariaDB y crea la base de datos vacía. La primera línea entra en MariaDB (pide la contraseña) y la segunda se escribe ya dentro. Las tablas las crea Hibernate al arrancar el backend, así que no hay que crearlas a mano.

```
mariadb -u root -p
CREATE DATABASE rutas_gastronomicas;
```

### 3. Configurar el backend

1. En `backend/src/main/resources/`, copia el archivo `application.properties.example` con el nombre `application.properties`.
2. Ábrelo y cambia `TU_CONTRASENA` por la contraseña de tu MariaDB. Si tu MariaDB no usa el puerto 3306, cambia también el puerto en la URL.

El archivo `application.properties` no se sube a Git, porque lleva la contraseña.

### 4. Arrancar el backend

1. En IntelliJ, elige **File > Open** y abre la carpeta `backend` (la que contiene `pom.xml`). Espera a que descargue las dependencias de Maven.
2. Abre `RutasGastronomicasApplication.java` y pulsa el triángulo verde junto a `main`, y después **Run**.
3. Cuando termina de arrancar, la consola muestra `Started RutasGastronomicasApplication`. Si la base de datos estaba vacía, el backend crea datos de ejemplo y dos usuarios de prueba; sus credenciales están en `DatosIniciales.java`.
4. Comprueba que funciona abriendo `http://localhost:8080/api/rutas/3` en un navegador. Debe aparecer una ruta en formato JSON:

![El backend responde con una ruta en JSON](docs/capturas/api-rutas.png)

También se puede arrancar desde una terminal abierta en la carpeta `backend`, con `mvnw.cmd spring-boot:run`.

### 5. Arrancar la app Android

1. En Android Studio, elige **File > Open** y abre la carpeta `android`. Espera a que termine la sincronización de Gradle.
2. Elige un emulador (o tu móvil) en el selector de dispositivos y pulsa **Run**. El backend tiene que estar en marcha.
3. En Android 16 o superior, la primera vez el sistema pregunta si la app puede conectar con dispositivos cercanos. Pulsa **Allow**: sin ese permiso, la app no llega al backend.
4. Aparece la pantalla de inicio de sesión. Entra con un usuario de prueba o crea una cuenta nueva.

![Permiso de red local](docs/capturas/permiso-red-local.png) ![Pantalla de inicio de sesión](docs/capturas/login.png)

La app llama a `http://10.0.2.2:8080/api/`, que es el ordenador visto desde el emulador. Para usar un móvil real, cambia `URL_BASE` en `RetrofitClient.kt` por la IP del ordenador y conecta los dos a la misma wifi.

### Problemas frecuentes

| Síntoma | Qué hacer |
|---|---|
| Al arrancar el backend: `Access denied` | El usuario o la contraseña de `application.properties` no coinciden con los de MariaDB. |
| Al arrancar el backend: `Unknown database` | Falta crear la base de datos (paso 2) o el nombre de la URL no coincide con el suyo. |
| Al arrancar el backend: `Connection refused` | El servicio de MariaDB no está iniciado, o el puerto de la URL no es el suyo. |
| El puerto 8080 está ocupado | Hay otro backend u otro programa abierto: ciérralo y vuelve a arrancar. |
| La app muestra «No se puede conectar con el servidor» | El backend no está en marcha, o no se concedió el permiso de red local (paso 5.3). |

## Manual de usuario

Antes de empezar, el backend tiene que estar en marcha (consulta el manual de instalación).

### Iniciar sesión, crear una cuenta y cerrar sesión

Escribe tu email y tu contraseña y pulsa **Entrar**. Si no tienes cuenta, pulsa **Crear una cuenta**, escribe tu nombre, tu email y una contraseña de al menos 6 caracteres, y pulsa **Registrarme**. La app recuerda tu sesión: no tendrás que identificarte cada vez que la abras. Para cerrarla, pulsa el icono de salir de la barra superior de la lista de rutas: volverás a la pantalla de inicio de sesión.

![Inicio de sesión](docs/capturas/login.png) ![Registro](docs/capturas/registro.png)

### Ver y buscar rutas

Al entrar ves la lista de rutas. Cada tarjeta muestra la temática, la nota media, el nombre, la ubicación, el número de paradas y el precio medio. Escribe en el buscador para filtrar por nombre, temática o ubicación. Pulsa una ruta para abrirla.

![Lista de rutas](docs/capturas/lista-rutas.png) ![Búsqueda](docs/capturas/busqueda.png)

### Ver una ruta

La pantalla de detalle muestra la descripción, las paradas (los establecimientos que recorre la ruta) y las valoraciones de los usuarios. Arriba tienes el lápiz para editar la ruta y la papelera para eliminarla.

![Detalle de una ruta](docs/capturas/detalle-ruta.png)

### Valorar una ruta

Pulsa **Valorar**, toca las estrellas para elegir de 1 a 5, escribe un comentario si quieres y pulsa **Aceptar**. Solo puedes valorar una vez cada ruta. Tu valoración aparece en la lista con una papelera: púlsala para eliminarla. Nadie más puede borrar tu valoración.

![Valorar una ruta](docs/capturas/valorar.png) ![Tu valoración](docs/capturas/valoracion-propia.png)

### Crear y editar una ruta

Para crear una ruta, pulsa el botón **+** de la lista de rutas. Para editar una que ya existe, pulsa el lápiz en su detalle. Rellena el nombre, la ubicación, la temática y el precio medio; la descripción es opcional. Pulsa **Elegir paradas** y marca los establecimientos que forman la ruta. Si el sitio por el que pasa tu ruta todavía no existe, pulsa **Nuevo establecimiento** en ese mismo diálogo: lo creas y queda marcado. Cuando termines, pulsa **Aceptar** y después **Guardar**.

![Formulario de ruta](docs/capturas/formulario-ruta.png) ![Elegir paradas](docs/capturas/elegir-paradas.png)

### Eliminar una ruta

Pulsa la papelera en el detalle de la ruta y confirma. Se eliminan también sus valoraciones; los establecimientos se conservan.

![Confirmar el borrado de una ruta](docs/capturas/eliminar-ruta.png)

### Gestionar establecimientos

Pulsa el icono de cubiertos de la barra superior de la lista de rutas para ver todos los establecimientos. Con el botón **+** creas uno nuevo (el nombre, la dirección y el tipo son obligatorios; la especialidad es opcional), con el lápiz lo editas y con la papelera lo eliminas. Al eliminar un establecimiento desaparece de todas las rutas que lo incluían.

![Establecimientos](docs/capturas/establecimientos.png) ![Nuevo establecimiento](docs/capturas/nuevo-establecimiento.png)

## PDF de los manuales

Los dos PDF, `docs/manual-instalacion.pdf` y `docs/manual-usuario.pdf`, se generan a partir de las dos secciones anteriores del README. Si cambias el texto o las capturas, vuelve a generarlos con Chrome instalado: `powershell -ExecutionPolicy Bypass -File docs\generar-pdf.ps1`.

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
