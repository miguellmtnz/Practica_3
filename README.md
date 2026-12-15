# Práctica 3 · Programación para Ingeniería Telemática

Aplicación Java para registrar, consultar y persistir alquileres. Incluye la práctica obligatoria y las ampliaciones de SQLite y Swing. El [resumen de entrega](resumen.md) recoge el reparto, la verificación y los pasos de demostración.

## Ejecutar desde la raíz del repositorio

Requisitos: JDK 8 y Maven. Comprueba con `mvn -version` que Maven usa ese JDK. Maven resuelve las dependencias del POM, incluidos JSON, SQLite JDBC y JUnit 4. Swing requiere un escritorio gráfico.

**Linux o macOS (Bash)**

```bash
mvn clean test dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
cp_app="target/classes:$(cat target/classpath.txt)"
java -cp "$cp_app" pit2027.GestorAlquileresApp entrega-demo.db
# En otra ejecución, con el mismo classpath:
java -cp "$cp_app" pit2027.VentanaAlquileres --demo
```

**Windows (PowerShell)**

```powershell
mvn clean test dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt"
$cpApp = "target/classes;$(Get-Content -Raw target/classpath.txt)"
java -cp $cpApp pit2027.GestorAlquileresApp entrega-demo.db
# En otra ejecución, con el mismo classpath:
java -cp $cpApp pit2027.VentanaAlquileres --demo
```

## Cómo se guardan y consultan los datos

La consola trabaja sobre una lista de alquileres en memoria. Las opciones 7 y 8 guardan esa lista en JSON y la restauran, respectivamente. SQLite registra las nuevas altas del menú en la base indicada al arrancar (por defecto, `alquileres.db`). La ventana consulta su propio gestor en memoria. Con `--demo` permite añadir ejemplos para comprobar la tabla y el informe.
