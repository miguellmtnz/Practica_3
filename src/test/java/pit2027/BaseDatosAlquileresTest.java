package pit2027;

import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Pruebas de BaseDatosAlquileres sobre un fichero SQLite temporal que JUnit borra al terminar.
 * Las comprobaciones leen la tabla directamente con JDBC, sin pasar por la clase probada.
 */
public class BaseDatosAlquileresTest {
    @Rule public TemporaryFolder temporal = new TemporaryFolder();
    private Path ruta;
    private BaseDatosAlquileres baseDatos;
    private Alquiler a;
    private Alquiler b;

    @Before public void preparar() {
        ruta = new File(temporal.getRoot(), "alquileres.db").toPath();
        baseDatos = new BaseDatosAlquileres(ruta);
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        Cliente aitor = gestor.obtenerClientes().get(1);
        LocalDate dia = LocalDate.of(2026, 12, 14);
        a = new Alquiler(gestor.obtenerVehiculos("Turismo").get(0), clara, dia, dia.plusDays(2));
        b = new Alquiler(gestor.obtenerVehiculos("Motocicleta").get(0), aitor, dia.plusDays(1), dia.plusDays(1));
    }

    /** Devuelve cada fila como "id|dni|matricula|fechaInicio|fechaFin", en orden de id. */
    private List<String> leerFilas() throws SQLException {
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

    @Test public void crearTablaDejaLaTablaVaciaYSePuedeRepetirSinBorrarFilas() throws SQLException {
        baseDatos.crearTabla();
        assertTrue(leerFilas().isEmpty());
        baseDatos.insertarAlquiler(a);
        baseDatos.crearTabla();
        assertEquals(1, leerFilas().size());
    }

    @Test public void insertaUnAlquilerConSuDniMatriculaYFechas() throws SQLException {
        baseDatos.crearTabla();
        baseDatos.insertarAlquiler(a);
        List<String> filas = leerFilas();
        assertEquals(1, filas.size());
        assertEquals("1|001|TNA2020|2026-12-14|2026-12-16", filas.get(0));
    }

    @Test public void insertaVariosEnOrdenYConservaLosRepetidos() throws SQLException {
        baseDatos.crearTabla();
        baseDatos.insertarAlquiler(a);
        baseDatos.insertarAlquiler(b);
        baseDatos.insertarAlquiler(a);
        List<String> filas = leerFilas();
        assertEquals(3, filas.size());
        assertEquals("1|001|TNA2020|2026-12-14|2026-12-16", filas.get(0));
        assertEquals("2|002|MNA2021|2026-12-15|2026-12-15", filas.get(1));
        assertEquals("3|001|TNA2020|2026-12-14|2026-12-16", filas.get(2));
    }

    @Test public void insertarSinTablaLanzaSQLExceptionYNoGuardaNada() throws SQLException {
        try {
            baseDatos.insertarAlquiler(a);
            fail("Se esperaba SQLException: la tabla no existe");
        } catch (SQLException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("no such table"));
        }
        baseDatos.crearTabla();
        assertTrue(leerFilas().isEmpty());
    }

    @Test public void carpetaInexistenteLanzaSQLException() throws IOException {
        Path sinCarpeta = new File(temporal.getRoot(), "no-existe/alquileres.db").toPath();
        BaseDatosAlquileres inaccesible = new BaseDatosAlquileres(sinCarpeta);
        try {
            inaccesible.crearTabla();
            fail("Se esperaba SQLException: la carpeta no existe");
        } catch (SQLException e) {
            assertEquals("SQLite debe indicar SQLITE_CANTOPEN", 14, e.getErrorCode());
            assertFalse(sinCarpeta.toFile().exists());
        }
        try {
            inaccesible.insertarAlquiler(a);
            fail("Se esperaba SQLException: la carpeta no existe");
        } catch (SQLException e) {
            assertEquals("SQLite debe indicar SQLITE_CANTOPEN", 14, e.getErrorCode());
            assertFalse(sinCarpeta.toFile().exists());
        }
    }
}
