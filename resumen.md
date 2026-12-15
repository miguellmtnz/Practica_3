## Cristóbal — Colecciones y funcionamiento previo

RF-01 y RF-02. `GestorAlquileresApp` guarda los alquileres en un `List<Alquiler>` (`ArrayList`) y los catálogos en `List<Cliente>` y `List<Vehiculo>`. `agregarAlquiler` usa `add` y el tamaño de la lista sustituye al contador: desaparecen el límite de 1000 y los huecos nulos. `obtenerAlquileres()` devuelve una copia de la lista en orden de registro, con los mismos objetos; las variantes por cliente y por vehículo, y los filtros de vehículos por tipo y por tipo y categoría, devuelven listas, vacías si no hay coincidencias. El histórico, el listado y el cliente frecuente (umbral 3) recorren solo los alquileres registrados.

Los catálogos conservan los seis clientes y nueve vehículos en el mismo orden. La identificación y la selección usan `size()` y `get(i)`: el número mostrado es la posición en la lista y un número igual a `size()` se rechaza. Se añaden `obtenerClientes()` y `obtenerVehiculos()`, copias con los mismos objetos del catálogo.

### Pruebas

Con Apache Maven 3.9.16 y Eclipse Temurin 1.8.0_514, desde la raíz del proyecto. El POM compila con nivel 1.8 y la ejecución también se hizo sobre Java 8.

- Antes del cambio, `mvn clean test`: 31 pruebas, 0 fallos.
- Tras migrar los catálogos (primer commit): 39 pruebas, 0 fallos.
- Tras migrar los alquileres: 44 pruebas, 0 fallos. `GestorAlquileresAppTest` pasa de 5 a 18 pruebas.

Las cinco pruebas heredadas del gestor se adaptan a `List` sin perder sus comprobaciones. Las nuevas cubren cero, uno, varios y 1.001 alquileres (`registraMasDeMilAlquileresSinLimite`), orden, contenido y referencias con `assertSame`, consultas por cliente y vehículo sin coincidencias, los catálogos y sus filtros, la identificación válida (0 y 5) e inválida (6, -2, -1 y texto) y la selección de vehículos válida, inválida (número 3 con tres turismos) y no disponible. Para la selección, la prueba simula el teclado entregando una respuesta en cada lectura, porque `KeyBoard` crea un lector nuevo en cada pregunta.

### Comprobación de consola

Ejecutar el main de `GestorAlquileresApp` con el classpath Maven e introducir cada respuesta cuando aparezca su pregunta. Cada fila comienza en la pregunta de salida.

| Entradas sucesivas | Resultado observado |
| --- | --- |
| N 0 1 1 1 0 3 (tres veces) | Clara alquila TNA2020 tres días: costes 150, 150 y 120 (tarifa normal, normal y cliente frecuente) |
| N 0 3 | Tres alquileres de Clara, todos TNA2020 |
| N 6 | Número de cliente inválido; vuelve a la pregunta de salida |
| N 1 1 1 4 3 | Aitor, Turismo, cualquier categoría, número 3: «Número de vehículo no válido» y vuelve a pedir el tipo |
| 1 4 0 2 | TNA2020 durante dos días, coste 100 |
| N 1 3 | Un alquiler de Aitor |
| S | Bye ... |

### Integración local con las ramas de Miguel e Ismael

Se combinaron en local esta rama, `miguel/consultas-informes` e `ismael/persistencia-json`, sin publicar la combinación. Ajustes necesarios al fusionar: `alquileresRegistrados()` devuelve `obtenerAlquileres()` sin `subList`; `guardarAlquileres` serializa la lista; `recuperarAlquileres` pasa los catálogos al conversor y asigna la lista recuperada; desaparece `elementosOcupados`; la selección usa `leerTipo()` con `List<Vehiculo>`; el menú muestra las opciones 1–8 en orden; y las pruebas de persistencia usan `get(i)` y `size()`. Resultado: 55 pruebas, 0 fallos.

Sesión con la combinación: Clara registra TNA2020 y se guarda con 7; Aitor registra MNA2021 y el informe (6) da total 2. Al recuperar con 8, el informe da total 1, el filtro de Clara (4, 1) muestra TNA2020 y el de Aitor queda vacío. Recuperar un JSON truncado y una ruta inexistente muestra el error y vuelve al menú; el informe sigue en 1 y Clara conserva TNA2020.

## Miguel — consultas e informes

Las opciones 4, 5 y 6 permiten filtrar por el cliente identificado, tipo o fechas de inicio (también por parejas), ordenar por inicio y contar los alquileres por tipo. El método alquileresRegistrados obtiene una copia de la lista actual del gestor para las consultas.

Con JUnit 4 pasaron las 31 pruebas iniciales, las 6 de `mvn -Dtest=ConsultasAlquileresTest test` y las 37 de `mvn clean test`. Se comprobaron los registros concretos, los límites inclusivos, el solapamiento, el orden original y los recuentos con registros repetidos del mismo vehículo.

### Sesión del 5 de diciembre de 2026

Ejecutar el main de GestorAlquileresApp con el classpath Maven. Introducir cada respuesta cuando aparezca su pregunta. Cada fila comienza en la pregunta de salida.

| Entradas sucesivas | Resultado observado |
| --- | --- |
| N 0 6 | Informe vacío, total 0 |
| N 0 1 1 1 0 2 | Clara alquila TNA2020 durante dos días, coste 100 |
| N 1 1 2 1 0 1 | Aitor alquila MNA2021 durante un día, coste 20 |
| N 0 4 4 1 | Cliente Clara y tipo Turismo devuelven únicamente TNA2020 |
| N 0 5 | TNA2020 seguido de MNA2021. Ambos empiezan el 5 de diciembre porque la consola registra con la fecha del día. El test de ordenación usa fechas distintas. |
| N 0 6 | Total 2, Turismo 1 y Motocicleta 1 |
| S | Bye ... |

## Ismael — Persistencia JSON

Las opciones 7 y 8 del menú guardan y recuperan los alquileres del gestor en UTF-8. La ruta puede ser absoluta o relativa al directorio de ejecución. El guardado serializa la lista actual. La recuperación pasa los catálogos al conversor y espera su resultado completo antes de sustituir la lista de alquileres. Si falla la lectura o la conversión, se conserva la lista anterior.

### Pruebas

Con Maven 3.9.9 y JDK 8, desde la raíz del proyecto:

- Antes del cambio, 31 pruebas pasaron con `mvn clean test`.
- `mvn -Dtest=PersistenciaAlquileresTest test` ejecutó las cinco pruebas del bloque. Cubren orden, fechas, identidad, repetidos, doble carga, lista vacía, errores de lectura, escritura y fallo en el último registro.
- Tras el cambio, las 36 pruebas pasaron con `mvn clean test`. En este ordenador se usó una caché escribible con `-Dmaven.repo.local=<ruta-a-la-cache>` y se seleccionó un JDK 8 con `JAVA_HOME`, porque el Java predeterminado era un JRE.

### Comprobación de consola

Ejecutar el main de GestorAlquileresApp. En cada vuelta responder N e identificarse como cliente 0. Introducir cada respuesta cuando la solicite el menú.

1. Registrar con la opción 1 el turismo normal 0 por tres días (TNA2020). Guardar con 7 en un fichero JSON temporal.
2. Registrar con 1 la motocicleta normal 0 por tres días (MNA2021). La opción 3 mostró ambos alquileres.
3. Recuperar con 8 el fichero guardado. La opción 3 mostró un solo alquiler, el del turismo.
4. Recuperar con 8 una ruta inexistente. La consola mostró el error de recuperación y volvió al menú. La opción 3 volvió a mostrar solo el turismo. Salir con S.

## Integración de las tres partes — comprobación en este ordenador

Referencias integradas desde `main` (`3a9ce5a25d8abec5e053e2af5918f77d8b7c1ecf`): Cristóbal `d9b032f69bbc564386711d4f0ca74cdce6f7ca69`, Miguel `adfc5cf6d325cb803f33737d545e08c1fa9905d7` e Ismael `cbbc2ebce4950130ececba006d60f99506899900`. Las fusiones conservan sus commits. Se adaptaron consultas y persistencia a listas, la selección de vehículos y las pruebas de persistencia; el conversor del profesor no se modificó. El test de tipo y fechas busca Turismo del 9 al 10 de diciembre de 2026: solo devuelve el turismo de Aitor, excluyendo el turismo del día 15 y la moto del día 9.

El 5 de diciembre de 2026 se ejecutó:

```sh
JAVA_HOME=/home/miguel/.jdk/jdk-25.0.2 /home/miguel/.maven/maven-3.9.15/bin/mvn clean test
```

Resultado: 55 pruebas, 0 fallos, 0 errores y 0 omitidas. Maven 3.9.15 y OpenJDK 25.0.2; el proyecto compila con `source` y `target` 1.8. No se ejecutó con un JDK 8 en este ordenador.

### Sesión de consola reproducible

Tras compilar, ejecutar desde la raíz (ajustar la ruta del JDK y del JAR JSON si es necesario):

```sh
/home/miguel/.jdk/jdk-25.0.2/bin/java -cp 'target/classes:/home/miguel/.m2/repository/org/json/json/20230227/json-20230227.jar' pit2027.GestorAlquileresApp
```

Introducir cada valor cuando se solicite; cada línea de la tabla empieza respondiendo `N` y seleccionando cliente (0 Clara, 1 Aitor). No pegar todas las entradas a la vez: `KeyBoard` crea un lector nuevo en cada lectura.

| Entradas sucesivas | Resultado observado |
| --- | --- |
| `N 0 1 1 1 0 2` | Clara registra TNA2020 durante dos días. |
| `N 0 7 /tmp/practica3-sesion.json` | Fichero guardado. |
| `N 1 1 2 1 0 1` | Aitor registra MNA2021 durante un día. |
| `N 0 6` | Total 2: Turismo 1 y Motocicleta 1. |
| `N 0 5` | Ordenación muestra TNA2020 y MNA2021; ambos comienzan el día de la ejecución. |
| `N 0 4 4 1` | Consulta combinada de Clara y Turismo muestra TNA2020. |
| `N 0 8 /tmp/practica3-sesion.json` | Recuperación correcta. |
| `N 0 6` | Total 1, Turismo 1. |
| `N 0 4 1` | Filtro de Clara muestra TNA2020. |
| `N 1 4 1` | Filtro de Aitor: `Sin alquileres.` |
| `N 0 8 /tmp/practica3-no-existe-765432.json` | Error comunicado y vuelta al menú (usar una ruta inexistente). |
| `N 0 6`, `N 0 4 1`, `S` | Total 1, Clara conserva TNA2020 y la aplicación termina normalmente. |

## Opcional RF-O1 (SQLite) — Cristóbal: base de acceso

Parte completada por Cristóbal en la rama `cristobal/sqlite-base`: controlador JDBC, conexión, tabla e inserción de un `Alquiler`. La sección siguiente describe cómo Ismael conectó este código con el menú.

### Dependencia

`org.xerial:sqlite-jdbc:3.55.0.0`, añadida en `pom.xml` solo para este opcional. Es el controlador JDBC de SQLite más usado en Java; incluye el motor SQLite nativo (Windows, Linux y macOS), así que no hay que instalar SQLite. Su POM compila con `<release>8</release>` y sus clases son de versión 52 (Java 8); la única dependencia que declara para ejecución, slf4j, es opcional, por lo que `mvn dependency:tree` solo muestra `sqlite-jdbc`. Se registra sola en `DriverManager` (JDBC 4), sin `Class.forName`.

### Clase y métodos

`pit2027.BaseDatosAlquileres`:

| Elemento | Qué hace |
| --- | --- |
| `new BaseDatosAlquileres(Path ruta)` | Guarda la URL `jdbc:sqlite:<ruta>`. Si el fichero no existe, SQLite lo crea al conectar; la carpeta debe existir. Sin rutas fijas: la decide quien crea el objeto. |
| `void crearTabla() throws SQLException` | `CREATE TABLE IF NOT EXISTS`: se puede llamar al arrancar o antes de cada inserción; si la tabla existe, no cambia nada. |
| `void insertarAlquiler(Alquiler alquiler) throws SQLException` | Inserta una fila con `PreparedStatement` y cuatro parámetros `?`. Requiere que la tabla exista. |

Cada método abre su propia conexión y la cierra con try-with-resources, también si hay error. Si falla, lanza `SQLException` y no se guarda la fila; la clase no escribe mensajes: **quien llama decide cómo informar al usuario**.

### Esquema

```sql
CREATE TABLE IF NOT EXISTS alquileres (
  id          INTEGER PRIMARY KEY,  -- lo asigna SQLite (1, 2, 3...)
  dni         TEXT NOT NULL,        -- alquiler.getCliente().getDni()
  matricula   TEXT NOT NULL,        -- alquiler.getVehiculo().getMatricula()
  fechaInicio TEXT NOT NULL,        -- alquiler.getFechaInicio().toString(), yyyy-MM-dd
  fechaFin    TEXT NOT NULL         -- alquiler.getFechaFin().toString(), yyyy-MM-dd
)
```

Son los mismos cuatro datos que el JSON (`CONTRATO-JSON.md`): identifican cliente y vehículo del catálogo sin copiar catálogos, precios ni disponibilidad. El `id` permite guardar dos alquileres con los mismos datos, igual que el JSON admite repetidos, y da el orden de inserción. Las fechas se guardan como texto ISO porque SQLite no tiene tipo fecha propio; así se leen igual en DBeaver y se ordenan bien. No hay claves ajenas porque clientes y vehículos no están en la base, sino en las listas del gestor.

### Pruebas

Con Apache Maven 3.9.16 y Eclipse Temurin 1.8.0_514 (Java 8), el 14 de diciembre de 2026:

- Antes del cambio, `mvn clean test` sobre `main` (`105f9ba`): 55 pruebas, 0 fallos.
- Después: 60 pruebas, 0 fallos, 0 errores, 0 omitidas. `BaseDatosAlquileresTest` añade 5, sobre un fichero en `TemporaryFolder` y leyendo la tabla directamente con JDBC:
  - `crearTabla` deja la tabla vacía y repetirla no borra filas.
  - Una inserción guarda `1|001|TNA2020|2026-12-14|2026-12-16`.
  - Tres inserciones (A, B, A) dan tres filas en orden con ids 1, 2 y 3; las repetidas se conservan.
  - Insertar sin tabla lanza `SQLException` («no such table») y no guarda nada.
  - Una ruta en una carpeta inexistente lanza `SQLException` en `crearTabla` e `insertarAlquiler`, sin crear el fichero.

Demostración separada del menú (crea la tabla e inserta dos alquileres de Clara con la fecha del día). En PowerShell, desde la raíz:

```powershell
mvn -q compile dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"
java -cp "target/classes;$(Get-Content target/cp.txt)" pit2027.BaseDatosAlquileres alquileres-demo.db
```

Resultado: `Dos alquileres guardados en ...alquileres-demo.db`; leído con JDBC, filas `1 001 TNA2020` y `2 001 MNA2021`. Con una carpeta inexistente muestra `No se pudo guardar en SQLite: [SQLITE_CANTOPEN] ...`. Los ficheros `*.db` están en `.gitignore`.

## Ismael — Integración de SQLite

Rama `ismael/sqlite-integracion`, creada sobre `cristobal/sqlite-base` (`83a9653`). Los commits de Cristóbal se conservan. **Cristóbal** hizo la dependencia, `BaseDatosAlquileres`, la tabla y `insertarAlquiler`; **Ismael** conecta esa clase con el registro de la consola, gestiona el error y comprueba que los alquileres nuevos se guardan.

### Cuándo se guarda
Solo al registrar un alquiler con la opción 1 del menú. Orden: se crea el `Alquiler`, se añade a la lista de memoria (`agregarAlquiler`), se calcula y se muestra la tarifa y, después, `guardarEnBaseDatos` llama a `crearTabla()` y `insertarAlquiler(alquiler)` de Cristóbal. La tabla se crea justo antes de cada inserción (`CREATE TABLE IF NOT EXISTS`), así que sirve con una base nueva y con una que ya tiene datos. **Recuperar un JSON (opción 8) no inserta nada en SQLite**: el opcional guarda los alquileres nuevos, y reinsertar un JSON duplicaría filas.

### Dónde queda el fichero
`GestorAlquileresApp.RUTA_BASE_DATOS_POR_DEFECTO = "alquileres.db"`, ruta relativa a la carpeta desde la que se ejecuta la aplicación (la raíz del proyecto al lanzar desde ahí). Se cambia sin tocar el código con el primer argumento de `main`. Al arrancar se imprime la ruta absoluta. `new GestorAlquileresApp()` (pruebas y Swing) no usa SQLite; `new GestorAlquileresApp(Path)` sí. Los `*.db` están en `.gitignore`.

### Qué ocurre si falla el guardado
El alquiler **permanece registrado en memoria**, con su tarifa y su mensaje. La consola avisa: «AVISO: el alquiler se ha registrado en la aplicación, pero NO se ha guardado en la base de datos SQLite: …». No se muestra el mensaje de guardado correcto, no se reintenta ni se quita de la lista, y el usuario puede seguir. Sin transacción conjunta memoria + SQLite. Se puede guardar igualmente en JSON con la opción 7.

### Compilar y ejecutar (dependencia JDBC)
La dependencia `org.xerial:sqlite-jdbc:3.55.0.0` está en `pom.xml` (la añadió Cristóbal); Maven la descarga la primera vez. En PowerShell, desde la raíz:

```powershell
mvn -q compile dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"
java -cp "target/classes;$(Get-Content target/cp.txt)" pit2027.GestorAlquileresApp
# otra ruta: ... pit2027.GestorAlquileresApp C:\ruta\mi.db
```

### Pruebas
`IntegracionSqliteTest` (6 pruebas, bases temporales con `TemporaryFolder`) ejecuta `menuPrincipal()` con teclado simulado y lee la tabla directamente con JDBC: una fila con DNI, matrícula y fechas; varios alquileres con uno repetido; fallo de SQLite (carpeta inexistente: el alquiler sigue en memoria, hay aviso y la aplicación continúa; con la carpeta creada el siguiente sí se guarda); recuperar un JSON no inserta ni crea la base; gestor sin ruta no usa SQLite. `TecladoSimulado` de `GestorAlquileresAppTest` pasa de `private` a accesible desde el paquete para reutilizarlo.

Comando y resultado reales, el 15 de diciembre de 2026, desde la raíz de la rama (`mvn clean test`):
- Apache Maven 3.9.9 y OpenJDK Temurin 25.0.4.1 (el de la extensión Java de VS Code; el `java` del PATH es un JRE 1.8.0_361 sin compilador). El proyecto compila con `source`/`target` 1.8, pero **no se ha ejecutado con un JDK 8**.
- **66 pruebas, 0 fallos, 0 errores, 0 omitidas, BUILD SUCCESS**: 55 anteriores, 5 de Cristóbal (`BaseDatosAlquileresTest`) y 6 nuevas.
- Comprobación adicional: al romper el código a propósito (no llamar a `guardarEnBaseDatos`, quitar el alquiler de la lista al fallar SQLite, insertar al recuperar), las pruebas nuevas fallaron.

### Sesión real de consola (15-12-2026)
Se ejecutó `pit2027.GestorAlquileresApp` en un proceso Java real con una herramienta auxiliar (no incluida en el repositorio) que entrega cada respuesta cuando aparece su pregunta, porque `KeyBoard` crea un lector nuevo en cada lectura. Se pueden teclear a mano las mismas entradas.

| Entradas sucesivas | Resultado observado |
| --- | --- |
| `N 0 1 1 1 0 3` | Clara, TNA2020, tres días: «Tarifa normal. coste = 150» y «Alquiler guardado en la base de datos SQLite.» |
| `N 1 1 2 1 0 1` | Aitor, MNA2021, un día: coste 20, guardado |
| `N 0 1 1 1 0 3` | Clara repite TNA2020: coste 150, guardado (fila repetida) |
| `N 0 7 <ruta>.json`, `N 0 6` | JSON guardado; informe: total 3, Motocicleta 1, Turismo 2 |
| `S` | Bye ... |

Contenido de la tabla leído con JDBC: `1 | 001 | TNA2020 | 2026-12-15 | 2026-12-17`, `2 | 002 | MNA2021 | 2026-12-15 | 2026-12-15`, `3 | 001 | TNA2020 | 2026-12-15 | 2026-12-17` (3 filas).

Fallo de SQLite (base en una carpeta inexistente): `N 0 1 1 1 0 3` muestra «Alquiler realizado. Tarifa normal. coste = 150» y después «AVISO: … NO se ha guardado … [SQLITE_CANTOPEN] Unable to open the database file». `N 0 3` sigue mostrando el alquiler de Clara, el informe da total 1, `S` termina con normalidad y no se crea el fichero.

Recuperar (opción 8) el JSON de la primera sesión sobre la misma base: informe con total 3 y la tabla sigue con **3 filas** (si insertara, habría 6).

### Comprobación en DBeaver
**Hecha el 15-12-2026** con DBeaver 26.3.0 (Community, instalado ese día con winget). Se creó una conexión SQLite sobre el fichero `.db` de la sesión real de consola y se ejecutó `SELECT * FROM alquileres;`: devolvió **3 filas** (3 filas obtenidas) con las columnas `id`, `dni`, `matricula`, `fechaInicio` y `fechaFin`, iguales a las leídas con JDBC: `1 | 001 | TNA2020 | 2026-12-15 | 2026-12-17`, `2 | 002 | MNA2021 | 2026-12-15 | 2026-12-15`, `3 | 001 | TNA2020 | 2026-12-15 | 2026-12-17`. Para repetirlo: Nueva conexión → SQLite → Path: el fichero `.db` que imprime la aplicación → Finalizar → Tablas → `alquileres` → pestaña Datos, o `SELECT * FROM alquileres;`. Si DBeaver deja una transacción abierta, una inserción desde Java puede fallar con `SQLITE_BUSY`: desconectar antes de registrar de nuevo.

### Para revisar con Miguel y Cristóbal
- Política de error: alquiler en memoria + aviso, sin reintento ni rollback.
- Tabla creada antes de cada inserción frente a una sola vez al arrancar.
- El constructor por defecto no usa SQLite (así Swing y las pruebas no crean ficheros).
- Cambio mínimo de visibilidad de `TecladoSimulado` en `GestorAlquileresAppTest`.
- Resultados con JDK 25 (compilando a 1.8), sin ejecución en Java 8.

## Miguel — Opcional Swing

`VentanaAlquileres` muestra cliente, matrícula, tipo y fechas; «Actualizar» vuelve a consultar el gestor y «Informe» muestra el total y los recuentos por tipo mediante `ConsultasAlquileres`. Si no hay registros, aparece un aviso y el informe da total cero. La aplicación de consola sigue disponible.

Desde la raíz, con Maven y Java instalados:

```sh
mvn clean test
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" pit2027.VentanaAlquileres
java -cp "target/classes:$(cat target/classpath.txt)" pit2027.VentanaAlquileres --demo
```

En VS Code también se puede ejecutar el `main` de `VentanaAlquileres` con el classpath Maven; para la demostración hay que pasar `--demo` como argumento. En ese modo, «Añadir ejemplos» registra en memoria un turismo de Clara y una motocicleta de Aitor, usando el catálogo; después se pulsa «Actualizar». Cada pulsación añade otros dos ejemplos. No se lee ningún archivo.

Comprobación en este ordenador: antes y después de la ampliación, `mvn clean test` ejecutó 55 pruebas sin fallos, errores ni omisiones con Maven 3.9.15 y Microsoft OpenJDK 25.0.2 (`source` y `target` 1.8). Se abrió la ventana en el escritorio y se comprobaron mediante acciones automatizadas el estado vacío y el informe 0, la incorporación de ejemplos, la actualización a dos filas, el informe total 2 con Turismo 1 y Motocicleta 1, y el cierre. La consola arrancó y salió con `S`. No se ha ejecutado esta versión con JDK 8; queda pendiente esa comprobación.

Limitaciones: la ventana arranca con un gestor propio vacío, no comparte automáticamente datos con otra ejecución de la consola y no carga ni guarda ficheros. Solo consulta e informa; el botón de ejemplos es exclusivo de demostración. Los datos se pierden al cerrar. No integra SQLite.


## Verificación de la entrega integrada

La integración reúne Swing (PR #5) y SQLite (PR #6, incluida en la rama de la PR #7). Para reproducir la suite completa con el entorno de la asignatura, seleccionar un JDK 8 con `JAVA_HOME` y ejecutar `mvn clean test` desde la raíz.

En la revisión final se compilaron todos los fuentes y tests con `javac` de Azul Zulu 8u452 y se ejecutaron con JUnitCore 4.11, usando las dependencias reales del POM, incluido SQLite JDBC 3.55.0.0. Resultado: **66 pruebas superadas**. Maven no pudo resolver sus plugins en ese entorno, por lo que esta verificación se ejecutó directamente. Swing se compiló con JDK 8 y la comprobación gráfica previa se hizo con JDK 25.

También se ejecutó la consola integrada con JDK 8 sobre una base temporal: alta de Clara y guardado JSON, alta de Aitor, informe de 2, recuperación del JSON e informe de 1. Recuperar una ruta inexistente conservó el total de 1. Una consulta SQL sobre la base confirmó las dos altas originales (001/TNA2020 y 002/MNA2021). La revisión previa de Ismael en DBeaver está descrita arriba.

La propuesta de IA para Swing se limitó a una tabla de consulta, actualización explícita y un informe que reutiliza los recuentos existentes. El modo de demostración permite probar esos controles sin introducir datos persistentes de ejemplo. Su alcance es una vista de consulta con un gestor en memoria. Si se pulsa «Añadir ejemplos», el informe ya ve los nuevos registros y la tabla los muestra al pulsar «Actualizar».
