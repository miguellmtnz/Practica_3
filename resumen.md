## Ismael — Persistencia JSON

Las opciones 7 y 8 del menú guardan y recuperan los alquileres del gestor en UTF-8. La ruta puede ser absoluta o relativa al directorio de ejecución. El guardado incluye los registros hasta el contador. La recuperación pasa los objetos ocupados de ambos catálogos al conversor y espera su resultado completo antes de sustituir el array y actualizar el contador. Al integrar las listas se podrán pasar los catálogos directamente y asignar la lista recuperada.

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
