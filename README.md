# Rutas Gastronómicas

Mi proyecto es una app Android para descubrir rutas gastronómicas por Gran Canaria. Cada ruta tiene una temática (tapas, quesos, vinos…) y pasa por varios establecimientos, y quien tenga cuenta puede valorarlas.

Lo he dividido en dos partes:

- `backend/`: API REST con Spring Boot, Spring Data JPA (Hibernate) y MariaDB.
- `android/`: app en Kotlin con arquitectura MVVM. Las pantallas son XML, salvo el detalle de ruta, hecho con Jetpack Compose.

## Funcionalidades

El sistema tiene una app Android, una API REST y una base de datos MariaDB. La app pide los datos a la API y la API los lee y los guarda en la base de datos. Desde la app se puede:

- Registrarse, iniciar sesión y cerrar sesión.
- Ver las rutas y buscarlas por nombre, temática o ubicación.
- Ver el detalle de una ruta, con sus paradas y valoraciones.
- Crear, editar y eliminar rutas, y elegir sus paradas.
- Ver, crear, editar y eliminar establecimientos.
- Valorar una ruta de 1 a 5 estrellas, y editar o eliminar la valoración propia.
- Ver, editar y eliminar la cuenta propia.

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
- Google Chrome, para generar los PDF de los manuales.

## Casos de uso

En la app hay dos tipos de actor: el **visitante**, que todavía no ha iniciado sesión, y el **usuario registrado**. Como la sesión se queda guardada en el móvil, no hay que identificarse cada vez que se abre.

![Diagrama de casos de uso](docs/diagramas/casos-de-uso.png)

Las flechas discontinuas «extend» marcan lo que es opcional: se puede buscar o no sobre la lista de rutas, y elegir paradas o no al crear o editar una. Los números del dibujo son los mismos que los de la tabla.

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
| 12 | Editar una valoración | Usuario registrado | El lápiz solo aparece en sus propias valoraciones. Cambia las estrellas o el comentario y la nota media se actualiza. | Si no es su autor, el servidor lo rechaza (403). |
| 13 | Eliminar una valoración | Usuario registrado | La papelera solo aparece en sus propias valoraciones, y el servidor comprueba que sea su autor. | Si no lo es, el servidor lo rechaza (403). |
| 14 | Gestionar establecimientos | Usuario registrado | Con el icono de cubiertos ve la lista y puede crear, editar y eliminar. Al eliminar uno, desaparece de todas las rutas que lo incluían. | Faltan nombre, dirección o tipo: aviso. |
| 15 | Ver y editar mi cuenta | Usuario registrado | Con el icono de persona ve su nombre y su email, los cambia y guarda. La contraseña solo cambia si escribe una nueva. | Datos no válidos o email de otra cuenta: aviso y no se guarda. |
| 16 | Eliminar mi cuenta | Usuario registrado | En «Mi cuenta» pulsa «Eliminar cuenta» y confirma. Se borran la cuenta y sus valoraciones y vuelve a la pantalla de acceso. | |

## Modelo de datos

### Esquema entidad-relación

![Esquema entidad-relación](docs/diagramas/esquema-er.png)

Los rectángulos son las entidades y los rombos, las relaciones. La clave primaria va en negrita y subrayada. El par `(mín,máx)` que hay junto a una entidad dice con cuántas ocurrencias de esa entidad se puede relacionar una sola de la otra, y `(1:N)` o `(N:M)` indica el tipo de relación.

| Relación | Tipo | Cardinalidades | Cómo se lee |
|---|---|---|---|
| Realiza | 1:N | Usuario (1,1), Valoracion (0,n) | Cada valoración la hace un usuario, y un usuario puede hacer de 0 a n valoraciones. |
| Recibe | 1:N | Ruta (1,1), Valoracion (0,n) | Cada valoración es de una ruta, y una ruta puede recibir de 0 a n valoraciones. |
| Incluye | N:M | Ruta (0,n), Establecimiento (0,n) | Una ruta puede tener de 0 a n paradas, y un establecimiento puede estar en de 0 a n rutas. |

### Diagrama UML de clases

Aquí cada entidad es una clase de Java y cada relación, una asociación con su multiplicidad. La relación N:M se convierte en una colección de establecimientos dentro de `Ruta`.

![Diagrama UML de clases](docs/diagramas/uml-clases.png)

### Modelo relacional

En la base de datos cada clase acaba siendo una tabla. Para las relaciones 1:N basta con una clave ajena en `valoraciones`. La N:M necesita una tabla aparte, `ruta_establecimiento`, y su clave primaria son las dos claves ajenas juntas.

![Modelo relacional](docs/diagramas/modelo-relacional.png)

Además, `usuarios.email` es único, y también lo es la pareja (`usuario_id`, `ruta_id`) de `valoraciones`.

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

Como ORM uso Hibernate, a través de Spring Data JPA. Cada clase del paquete `models` es una tabla, y con las anotaciones JPA le digo cómo guardarla. Gracias a `spring.jpa.hibernate.ddl-auto=update` no he tenido que escribir SQL: Hibernate crea las tablas al arrancar a partir de las clases.

### Entidades

| Clase | Tabla | Particularidades |
|---|---|---|
| `Usuario` | `usuarios` | `email` es único. `password` se guarda cifrada y no se envía en el JSON. |
| `Ruta` | `rutas` | Tiene las listas de paradas y de valoraciones. Calcula la nota media. |
| `Establecimiento` | `establecimientos` | Lado inverso de la relación N:M con `Ruta`. |
| `Valoracion` | `valoraciones` | Guarda las dos claves ajenas. La pareja (usuario, ruta) es única. |

Las cuatro siguen el mismo esquema:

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

El lado propietario es el que manda en la base de datos: define la clave ajena (en las 1:N, el de `@ManyToOne`) o la tabla intermedia (en la N:M). El otro lado lleva `mappedBy`, no crea nada y solo sirve para recorrer la relación desde el otro extremo.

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

Tengo un repositorio por entidad en el paquete `repositories`. Son interfaces que extienden `JpaRepository<Entidad, Integer>`, así que `findAll`, `findById`, `save` o `deleteById` vienen hechos. Solo he añadido dos consultas, que Spring construye a partir del nombre del método:

- `UsuarioRepository.findByEmail(email)`: busca un usuario por su email.
- `ValoracionRepository.existsByUsuarioAndRuta(usuario, ruta)`: comprueba si un usuario ya valoró una ruta.

### Decisiones del mapeo

- **No uso `cascade`.** Prefiero borrar a mano lo que depende, para que se vea qué se elimina. `RutaService.eliminar` borra primero las valoraciones de la ruta, `UsuarioService.eliminar` las del usuario, y `EstablecimientoService.eliminar` quita el establecimiento de las rutas donde aparece antes de borrarlo. Los tres métodos son `@Transactional`: o se hace todo o no se hace nada.
- **`Set` en la N:M y `List` en las 1:N.** Así un establecimiento no puede salir dos veces en la misma ruta. Las valoraciones sí son una lista, ordenada en `Ruta` con `@OrderBy("id DESC")` para ver primero las más recientes.
- **`@JsonIgnore`** en `password`, en los lados inversos y en `Valoracion.ruta`. Si no, al generar el JSON la ruta incluiría sus valoraciones, cada valoración su ruta, y así sin parar.
- **Atributos calculados.** `getValoracionMedia()` y `getNumeroValoraciones()` no son columnas de `Ruta`: se calculan con la lista de valoraciones y salen en el JSON.
- **Carga perezosa.** Las listas solo se leen de la base de datos cuando hacen falta. Con `spring.jpa.open-in-view=true` la sesión de Hibernate sigue abierta mientras se genera el JSON y se pueden leer.

## App Android

Está en `android/`, escrita en Kotlin.

| Actividad | Interfaz | Para qué sirve |
|---|---|---|
| `LoginActivity` | XML | Iniciar sesión |
| `RegistroActivity` | XML | Crear una cuenta |
| `RutasActivity` | XML | Listar y buscar rutas |
| `FormularioRutaActivity` | XML | Crear y editar una ruta |
| `DetalleRutaActivity` | Jetpack Compose | Ver una ruta, eliminarla y gestionar la valoración propia |
| `EstablecimientosActivity` | XML | Gestionar los establecimientos |
| `PerfilActivity` | XML | Ver, editar y eliminar la cuenta propia |

**CRUD**

| Datos | Crear | Leer | Modificar | Eliminar |
|---|---|---|---|---|
| Rutas | Sí | Sí | Sí | Sí |
| Establecimientos | Sí | Sí | Sí | Sí |
| Valoraciones | Sí | Sí | Sí | Sí |
| Usuarios | Sí (registro) | Sí | Sí | Sí |

**Arquitectura MVVM**

- `model`: las clases de datos y de las peticiones.
- `ui`: las actividades (la vista) y sus `ViewModel`, que guardan el estado en `LiveData`.
- `data`: `Repositorio`, la interfaz de Retrofit (`ApiService`) y la sesión.

## Pruebas con la base de datos

Las pruebas están en `backend/src/test/java/com/ieselrincon/rutasgastronomicas/PruebasBaseDatosTest.java`. Están hechas con JUnit y van contra mi MariaDB de verdad, la que indica `application.properties`. Las rutas que crean empiezan por `ZZ-PRUEBA` y se borran al acabar cada prueba, para no dejar datos sueltos.

| Prueba | Qué comprueba |
|---|---|
| `conexionConLaBaseDeDatos` | Abre una conexión con MariaDB y comprueba que es válida y que apunta a una base de datos. |
| `insertarYBorrar` | Inserta una ruta, comprueba que existe, la borra y comprueba que ya no existe. |
| `crudCompleto` | Crea una ruta, la lee, cambia su descripción y su precio, vuelve a leerla y la elimina. |

Para lanzarlas, con MariaDB arrancado, abre una terminal en `backend` y escribe `mvnw.cmd test`. Desde IntelliJ también vale hacer clic derecho sobre la clase y **Run**. Esta es la salida de una ejecución:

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

He organizado las tareas en un tablero de GitHub Projects con tres columnas (Todo, In Progress y Done): [Rutas Gastronómicas - Tareas](https://github.com/users/CodeBySaul/projects/1). Cada tarea es una incidencia del repositorio.

## Manual de instalación

Estos son los pasos para instalar y ejecutar la aplicación en un ordenador nuevo. Los he probado en Windows 11.

### Requisitos

- JDK 21.
- MariaDB, con un usuario que pueda crear bases de datos (en clase se usa `root`).
- IntelliJ IDEA, para abrir y ejecutar el backend.
- Android Studio, con un emulador de Android o un móvil con la depuración USB activada.
- Git.

### 1. Descargar el proyecto

Clona el repositorio. La carpeta que se crea contiene `backend/` y `android/`.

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

Así se ve en IntelliJ cuando el backend ya ha arrancado:

![El backend arrancado en IntelliJ](docs/capturas/intellij-backend.png)

En ese primer arranque Hibernate crea las tablas. Se pueden ver desde la consola de MariaDB con `USE rutas_gastronomicas;` y después `SHOW TABLES;`:

![Las tablas de la base de datos en MariaDB](docs/capturas/mariadb-tablas.png)

### 5. Arrancar la app Android

1. En Android Studio, elige **File > Open** y abre la carpeta `android`. Espera a que termine la sincronización de Gradle.
2. Elige un emulador (o tu móvil) en el selector de dispositivos y pulsa **Run**. El backend tiene que estar en marcha.
3. En Android 16 o superior, la primera vez el sistema pregunta si la app puede conectar con dispositivos cercanos. Pulsa **Allow**: sin ese permiso, la app no llega al backend.
4. Aparece la pantalla de inicio de sesión. Entra con un usuario de prueba o crea una cuenta nueva.

En Android Studio, el selector de dispositivos y el botón **Run** están arriba a la derecha:

![La app ejecutándose desde Android Studio](docs/capturas/android-studio.png)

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

Antes de empezar, asegúrate de que el backend está en marcha (se explica en el manual de instalación).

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

Pulsa **Valorar**, toca las estrellas para elegir de 1 a 5, escribe un comentario si quieres y pulsa **Aceptar**. Solo puedes valorar una vez cada ruta. Tu valoración aparece en la lista con un lápiz, para editarla, y una papelera, para eliminarla. Nadie más puede cambiarla ni borrarla.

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

### Mi cuenta

Pulsa el icono de persona de la barra superior de la lista de rutas. Puedes cambiar tu nombre o tu email y pulsar **Guardar**; la contraseña solo cambia si escribes una nueva. Con **Eliminar cuenta**, y tras confirmar, se borran tu cuenta y tus valoraciones.

![Mi cuenta](docs/capturas/mi-cuenta.png)

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/usuarios` | Registra un usuario |
| POST | `/api/usuarios/login` | Inicia sesión |
| GET, PUT, DELETE | `/api/usuarios/{id}` | Consulta, modifica o elimina una cuenta |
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
| PUT | `/api/valoraciones/{id}` | Modifica una valoración; solo puede hacerlo su autor |
| DELETE | `/api/valoraciones/{id}?usuarioId={idUsuario}` | Elimina una valoración; solo puede hacerlo su autor |

Los errores se devuelven como `{"error": "mensaje"}` con el código 400 (datos no válidos), 401 (credenciales incorrectas), 403 (no tiene permiso), 404 (no existe) o 409 (conflicto con datos existentes).

### Permisos

- Solo el autor puede editar o eliminar su valoración. La app envía su id (`usuarioId`) y la API responde 403 si no coincide con el del autor.
- La app solo deja ver, editar y eliminar la cuenta con la que se ha iniciado sesión.
- Las rutas y los establecimientos son un catálogo compartido: cualquier usuario registrado puede crearlos, editarlos y eliminarlos.
- La API no usa tokens: se fía del `usuarioId` que envía la app, así que no puede impedir que alguien se haga pasar por otro usuario, ni que llame a `/api/usuarios/{id}` para cambiar o borrar una cuenta ajena. Es una simplificación de este proyecto; un sistema real usaría Spring Security con tokens (JWT).
