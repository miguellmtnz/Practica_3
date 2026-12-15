package pit2027;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import pit2027.GestorAlquileresAppTest.TecladoSimulado;

/**
 * Opcional RF-O1: comprueba la conexión REAL entre el menú de la consola y SQLite.
 * Cada prueba escribe las respuestas del usuario en un teclado simulado, ejecuta menuPrincipal()
 * y después lee la tabla alquileres directamente con JDBC (sin pasar por BaseDatosAlquileres).
 * Las bases de datos se crean en una carpeta temporal que JUnit borra al terminar.
 */
public class IntegracionSqliteTest {

    // Respuestas del menú (cada elemento es una línea que escribe el usuario).
    // "N" = no salir, "0" = Clara, "1" = registrar alquiler, "1" = Turismo, "1" = categoría Normal,
    // "0" = primer turismo normal (TNA2020), "3" = tres días.
    private static final String[] CLARA_TURISMO_3_DIAS = {"N", "0", "1", "1", "1", "0", "3"};
    // Aitor (1), Motocicleta (2), categoría Normal, primera moto normal (MNA2021), un día.
    private static final String[] AITOR_MOTO_1_DIA = {"N", "1", "1", "2", "1", "0", "1"};
    private static final String SALIR = "S";

    private static final String GUARDADO_OK = "Alquiler guardado en la base de datos SQLite.";
    private static final String NO_GUARDADO = "NO se ha guardado en la base de datos SQLite";

    @Rule public TemporaryFolder temporal = new TemporaryFolder();

    private final InputStream tecladoOriginal = System.in;
    private final PrintStream consolaOriginal = System.out;
    private ByteArrayOutputStream salida;

    @Before
    public void capturarConsola() throws UnsupportedEncodingException {
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, "UTF-8"));
    }

    @After
    public void restaurarConsola() {
        System.setIn(tecladoOriginal);
        System.setOut(consolaOriginal);
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // PRUEBAS

    @Test(timeout = 20000)
    public void registrarDesdeElMenuGuardaUnaFilaConDniMatriculaYFechas() throws Exception {
        Path ruta = rutaBaseDatos("alquileres.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp(ruta);

        usarMenu(gestor, CLARA_TURISMO_3_DIAS, new String[] {SALIR});

        // El alquiler está en memoria y, con las mismas fechas, en SQLite.
        assertEquals(1, gestor.obtenerAlquileres().size());
        Alquiler enMemoria = gestor.obtenerAlquileres().get(0);
        List<String> filas = leerFilas(ruta);
        assertEquals(1, filas.size());
        assertEquals("1|001|TNA2020|" + enMemoria.getFechaInicio() + "|" + enMemoria.getFechaFin(), filas.get(0));
        // Tres días: la fecha final es dos días después de la inicial.
        assertEquals(enMemoria.getFechaInicio().plusDays(2), enMemoria.getFechaFin());
        assertTrue(consola().contains("Tarifa normal"));
        assertTrue(consola().contains("coste = 150"));
        assertTrue(consola().contains(GUARDADO_OK));
        assertFalse(consola().contains(NO_GUARDADO));
    }

    @Test(timeout = 20000)
    public void registrarVariosGuardaLosEsperadosIncluidoElRepetido() throws Exception {
        Path ruta = rutaBaseDatos("alquileres.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp(ruta);

        // Clara, Aitor y otra vez Clara con el mismo turismo y los mismos días.
        usarMenu(gestor, CLARA_TURISMO_3_DIAS, AITOR_MOTO_1_DIA, CLARA_TURISMO_3_DIAS, new String[] {SALIR});

        assertEquals(3, gestor.obtenerAlquileres().size());
        List<String> filas = leerFilas(ruta);
        assertEquals(3, filas.size());
        // Una fila por alquiler, en el orden de registro y con los datos de la lista de memoria.
        for (int i = 0; i < 3; i++) {
            Alquiler enMemoria = gestor.obtenerAlquileres().get(i);
            assertEquals((i + 1) + "|" + enMemoria.getCliente().getDni() + "|" + enMemoria.getVehiculo().getMatricula()
                    + "|" + enMemoria.getFechaInicio() + "|" + enMemoria.getFechaFin(), filas.get(i));
        }
        assertTrue(filas.get(0).startsWith("1|001|TNA2020|"));
        assertTrue(filas.get(1).startsWith("2|002|MNA2021|"));
        assertTrue(filas.get(2).startsWith("3|001|TNA2020|"));
        assertEquals(contar(GUARDADO_OK), 3);
        // Los precios son los de siempre (turismo 3 días 150, moto 1 día 20): SQLite no los cambia.
        assertEquals(2, contar("coste = 150"));
        assertEquals(1, contar("coste = 20"));
    }

    @Test(timeout = 20000)
    public void siSqliteFallaElAlquilerSigueEnMemoriaSeAvisaYLaAplicacionContinua() throws Exception {
        // La carpeta no existe: SQLite no puede abrir el fichero, de forma reproducible en cualquier sistema.
        Path carpetaInexistente = new File(temporal.getRoot(), "no-existe").toPath();
        Path ruta = carpetaInexistente.resolve("alquileres.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp(ruta);

        usarMenu(gestor, CLARA_TURISMO_3_DIAS, new String[] {SALIR});

        // 1) El alquiler sigue registrado en memoria, con su precio y su mensaje de registro.
        assertEquals(1, gestor.obtenerAlquileres().size());
        assertTrue(consola().contains("Alquiler realizado. Tarifa normal."));
        assertTrue(consola().contains("coste = 150"));
        // 2) Se comunica claramente el fallo y no se muestra ningún "guardado" correcto.
        assertTrue(consola().contains("el alquiler se ha registrado en la aplicación"));
        assertTrue(consola().contains(NO_GUARDADO));
        assertFalse(consola().contains(GUARDADO_OK));
        assertFalse(ruta.toFile().exists());
        // 3) La aplicación continúa: llega a la pregunta de salida y termina con normalidad.
        assertTrue(consola().contains("Bye ..."));

        // 4) Se puede seguir usando: con la carpeta ya creada, el siguiente alquiler sí se guarda.
        // El que falló no se reintenta solo: en SQLite solo está el segundo.
        assertTrue(carpetaInexistente.toFile().mkdir());
        usarMenu(gestor, AITOR_MOTO_1_DIA, new String[] {SALIR});
        assertEquals(2, gestor.obtenerAlquileres().size());
        List<String> filas = leerFilas(ruta);
        assertEquals(1, filas.size());
        assertTrue(filas.get(0).startsWith("1|002|MNA2021|"));
    }

    @Test(timeout = 20000)
    public void recuperarUnJsonNoInsertaSusRegistrosEnSqlite() throws Exception {
        Path json = temporal.newFile("alquileres.json").toPath();
        Path ruta = rutaBaseDatos("alquileres.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp(ruta);

        // Se registra un alquiler (queda 1 fila en SQLite) y se guarda un JSON con él.
        usarMenu(gestor, CLARA_TURISMO_3_DIAS, new String[] {"N", "0", "7", json.toString(), SALIR});
        // Se registra otro (2 filas en SQLite, 2 en memoria) y se recupera el JSON, que solo tiene el primero.
        usarMenu(gestor, AITOR_MOTO_1_DIA, new String[] {"N", "0", "8", json.toString(), SALIR});

        assertEquals(1, gestor.obtenerAlquileres().size());
        assertTrue(consola().contains("Alquileres recuperados."));
        assertEquals(2, leerFilas(ruta).size());
    }

    @Test(timeout = 20000)
    public void errorAlRecuperarJsonAvisaYPermiteSeguirUsandoElMenu() throws Exception {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Path rutaInexistente = temporal.getRoot().toPath().resolve("inexistente.json");

        usarMenu(gestor, CLARA_TURISMO_3_DIAS,
                new String[] {"N", "0", "8", rutaInexistente.toString()},
                new String[] {"N", "0", "6", SALIR});

        assertEquals(1, gestor.obtenerAlquileres().size());
        String mensajes = consola();
        int error = mensajes.indexOf("Error al recuperar los alquileres:");
        assertTrue("El menú debe avisar del error", error >= 0);
        int informe = mensajes.indexOf("Total de alquileres: 1", error);
        assertTrue("El informe posterior debe conservar el alquiler", informe > error);
        assertTrue(mensajes.indexOf("Bye ...", informe) > informe);
    }

    @Test(timeout = 20000)
    public void recuperarUnJsonNoCreaNiRellenaLaBaseDeDatos() throws Exception {
        // Un JSON con dos alquileres guardado por otro gestor (sin SQLite).
        GestorAlquileresApp origen = new GestorAlquileresApp();
        usarMenu(origen, CLARA_TURISMO_3_DIAS, AITOR_MOTO_1_DIA, new String[] {SALIR});
        Path json = temporal.newFile("alquileres.json").toPath();
        origen.guardarAlquileres(json);

        Path ruta = rutaBaseDatos("alquileres.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp(ruta);
        usarMenu(gestor, new String[] {"N", "0", "8", json.toString(), SALIR});

        assertEquals(2, gestor.obtenerAlquileres().size());
        assertFalse("Recuperar no debe ni abrir la base de datos", Files.exists(ruta));
        assertFalse(consola().contains("SQLite"));
    }

    @Test(timeout = 20000)
    public void sinRutaDeBaseDeDatosElMenuFuncionaComoAntesYNoUsaSqlite() throws Exception {
        GestorAlquileresApp gestor = new GestorAlquileresApp();

        usarMenu(gestor, CLARA_TURISMO_3_DIAS, new String[] {SALIR});

        assertEquals(1, gestor.obtenerAlquileres().size());
        assertTrue(consola().contains("Alquiler realizado. Tarifa normal."));
        assertTrue(consola().contains("coste = 150"));
        assertFalse(consola().contains("SQLite"));
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // AUXILIARES

    private Path rutaBaseDatos(String nombre) {
        return new File(temporal.getRoot(), nombre).toPath();
    }

    /** Escribe las respuestas, en orden, en el teclado simulado y ejecuta el menú hasta que el usuario sale. */
    private void usarMenu(GestorAlquileresApp gestor, String[]... respuestas) {
        List<String> todas = new ArrayList<>();
        for (String[] grupo : respuestas) {
            for (String linea : grupo) {
                todas.add(linea);
            }
        }
        System.setIn(new TecladoSimulado(todas.toArray(new String[0])));
        gestor.menuPrincipal();
    }

    private String consola() throws UnsupportedEncodingException {
        return salida.toString("UTF-8");
    }

    private int contar(String texto) throws UnsupportedEncodingException {
        String consola = consola();
        int veces = 0;
        for (int i = consola.indexOf(texto); i >= 0; i = consola.indexOf(texto, i + 1)) {
            veces++;
        }
        return veces;
    }

    /** Devuelve cada fila como "id|dni|matricula|fechaInicio|fechaFin", en orden de id. */
    private List<String> leerFilas(Path ruta) throws SQLException {
        List<String> filas = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + ruta);
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(
                     "SELECT id, dni, matricula, fechaInicio, fechaFin FROM alquileres ORDER BY id")) {
            while (resultado.next()) {
                filas.add(resultado.getInt("id") + "|" + resultado.getString("dni") + "|"
                        + resultado.getString("matricula") + "|" + resultado.getString("fechaInicio")
                        + "|" + resultado.getString("fechaFin"));
            }
        }
        return filas;
    }
}
