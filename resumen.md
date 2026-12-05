## Miguel — consultas e informes

Las opciones 4, 5 y 6 permiten filtrar por el cliente identificado, tipo o fechas de inicio (también por parejas), ordenar por inicio y contar los alquileres por tipo. El método alquileresRegistrados adapta las posiciones ocupadas del array a la lista que reciben las consultas.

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
