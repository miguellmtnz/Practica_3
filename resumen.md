# Entrega · Práctica 3

| Integrante | Aportación |
|---|---|
| Miguel Martínez Peña | Consultas por cliente, tipo e inicio, ordenación e informe con Streams. Interfaz Swing e integración del proyecto. |
| Ismael García-Estañ Hernández | Guardado y recuperación en JSON. Integración de SQLite en el alta del menú, tratamiento de errores y comprobación con DBeaver. |
| Cristóbal | Migración a listas y conservación de los catálogos. Conexión JDBC, tabla SQLite, inserción parametrizada y pruebas. |

La parte obligatoria llegó a `main` mediante la [PR #4](https://github.com/miguellmtnz/Practica_3/pull/4) y los opcionales mediante la [PR #8](https://github.com/miguellmtnz/Practica_3/pull/8). El [README](README.md) contiene los comandos de compilación, pruebas y arranque con todas las dependencias en el classpath.

## Demostración integrada

Arranca la consola con una base nueva, por ejemplo `entrega-demo.db`. Introduce cada respuesta cuando el programa la solicite. En la tabla, `N` continúa, y el siguiente número identifica al cliente (`0` Clara, `1` Aitor).

| Acción | Respuestas | Resultado esperado |
|---|---|---|
| Alta de Clara | `N 0 1 1 1 0 3` | Turismo TNA2020 durante tres días. Coste 150 y confirmación de SQLite. |
| Guardar JSON | `N 0 7 entrega-demo.json` | El archivo contiene un alquiler. |
| Alta de Aitor | `N 1 1 2 1 0 1` | Motocicleta MNA2021 durante un día. Coste 20 y confirmación de SQLite. |
| Filtrar, ordenar e informar | `N 0 4 4 1`, luego `N 0 5` y `N 0 6` | El filtro de Clara y Turismo devuelve TNA2020. La ordenación muestra ambos por inicio. El informe suma 2. |
| Recuperar JSON | `N 0 8 entrega-demo.json`, luego `N 0 6` | El informe vuelve a 1. SQLite conserva las dos altas. |
| Recuperar una ruta inexistente | `N 0 8 ruta-que-no-existe.json`, luego `N 0 6` y `S` | Aparece un aviso, el informe sigue en 1 y se puede salir con normalidad. |

Las altas del menú comienzan el día de la ejecución. La prueba JUnit de ordenación usa fechas distintas para comprobar el orden cronológico.

**SQLite (RF-O1).** El POM incorpora `org.xerial:sqlite-jdbc:3.55.0.0`, que permite a Java conectar con SQLite mediante JDBC. Abre en DBeaver el mismo archivo indicado al arrancar y ejecuta `SELECT id, dni, matricula, fechaInicio, fechaFin FROM alquileres ORDER BY id;`. En la demostración se esperan las dos altas, con DNI 001 y 002 y matrículas TNA2020 y MNA2021. Ismael verificó una sesión anterior de tres altas con DBeaver. Si SQLite falla durante un alta, la consola avisa y conserva ese alquiler en memoria. Recuperar JSON sustituye la lista en memoria tras validar todo el fichero y no inserta filas en SQLite.

**Swing (RF-O2).** Arranca con `--demo`, pulsa «Informe» para ver el total 0, después «Añadir ejemplos», «Actualizar» e «Informe». Se esperan dos filas y un alquiler de cada tipo. Se comprobó visualmente esa secuencia y el cierre en el escritorio con JDK 25. La ventana se compila con JDK 8 como parte del proyecto.

La propuesta de IA para Swing se limitó a una tabla y un informe. Al revisar el diseño se reutilizó `ConsultasAlquileres.contarPorTipo` para aplicar la misma regla que en la consola. Los ejemplos se añaden solo en modo demostración para que el resultado sea predecible. La ventana tiene un gestor propio y no representa el contenido de SQLite ni del JSON de otra ejecución. Tras añadir ejemplos, el informe ya ve los nuevos registros y la tabla los muestra al pulsar «Actualizar».

## Verificación

La revisión integrada de los opcionales pasó 66 pruebas con Java 8 y las dependencias reales del POM. En la entrega se reforzó la prueba de apertura de SQLite para exigir `SQLITE_CANTOPEN` y se añadió una comprobación del error de recuperación JSON a través del menú, con informe posterior y salida normal.

Verificación de cierre: **67 pruebas superadas el 16 de diciembre de 2026** con Azul Zulu JDK 8u452 y JUnitCore 4.11, usando las dependencias Maven reales del POM, incluido SQLite JDBC 3.55.0.0. La ejecución de cierre se hizo con `javac` y JUnitCore. El comando de Maven del README queda como procedimiento de reproducción.
