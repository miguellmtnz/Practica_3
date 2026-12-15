package pit2027;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Opcional RF-O1: guarda alquileres en una base de datos SQLite.
 *
 * Cada alquiler es una fila de la tabla alquileres con los mismos datos que usa el JSON:
 * DNI del cliente, matrícula del vehículo y fechas de inicio y fin (texto yyyy-MM-dd).
 * La columna id la asigna SQLite y permite guardar alquileres repetidos.
 *
 * Los métodos lanzan SQLException si no se puede abrir la base o ejecutar la sentencia;
 * quien llama decide cómo informar al usuario. Cada operación abre su propia conexión
 * y la cierra al terminar, así que no hay que cerrar nada desde fuera.
 */
public class BaseDatosAlquileres {

    private static final String CREAR_TABLA =
            "CREATE TABLE IF NOT EXISTS alquileres ("
            + "id INTEGER PRIMARY KEY, "
            + "dni TEXT NOT NULL, "
            + "matricula TEXT NOT NULL, "
            + "fechaInicio TEXT NOT NULL, "
            + "fechaFin TEXT NOT NULL)";

    private static final String INSERTAR =
            "INSERT INTO alquileres (dni, matricula, fechaInicio, fechaFin) VALUES (?, ?, ?, ?)";

    private final String url;

    /**
     * @param ruta fichero de la base de datos. Si no existe, SQLite lo crea al conectar;
     *             la carpeta que lo contiene sí debe existir.
     */
    public BaseDatosAlquileres(Path ruta) {
        this.url = "jdbc:sqlite:" + ruta;
    }

    /**
     * Abre una conexión nueva con el fichero indicado en el constructor.
     * El controlador sqlite-jdbc se registra solo al estar en el classpath (JDBC 4).
     */
    private Connection abrirConexion() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Crea la tabla alquileres si todavía no existe. Puede llamarse varias veces:
     * si la tabla ya está creada no cambia nada ni borra filas.
     */
    public void crearTabla() throws SQLException {
        try (Connection conexion = abrirConexion();
             Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(CREAR_TABLA);
        }
    }

    /**
     * Inserta un alquiler como una fila nueva. La tabla debe existir (ver crearTabla).
     *
     * @param alquiler alquiler ya creado, con su cliente y su vehículo.
     * @throws SQLException si no se puede abrir la base o falla la inserción;
     *                      en ese caso la fila no se guarda.
     */
    public void insertarAlquiler(Alquiler alquiler) throws SQLException {
        try (Connection conexion = abrirConexion();
             PreparedStatement sentencia = conexion.prepareStatement(INSERTAR)) {
            sentencia.setString(1, alquiler.getCliente().getDni());
            sentencia.setString(2, alquiler.getVehiculo().getMatricula());
            sentencia.setString(3, alquiler.getFechaInicio().toString());
            sentencia.setString(4, alquiler.getFechaFin().toString());
            sentencia.executeUpdate();
        }
    }

    /**
     * Demostración independiente del menú: guarda dos alquileres de ejemplo para
     * revisarlos en DBeaver. Uso: BaseDatosAlquileres [ruta.db] (por defecto alquileres-demo.db).
     */
    public static void main(String[] args) {
        Path ruta = Paths.get(args.length > 0 ? args[0] : "alquileres-demo.db");
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        LocalDate hoy = LocalDate.now();
        Alquiler turismo = new Alquiler(gestor.obtenerVehiculos("Turismo").get(0), clara, hoy, hoy.plusDays(2));
        Alquiler moto = new Alquiler(gestor.obtenerVehiculos("Motocicleta").get(0), clara, hoy, hoy);

        BaseDatosAlquileres baseDatos = new BaseDatosAlquileres(ruta);
        try {
            baseDatos.crearTabla();
            baseDatos.insertarAlquiler(turismo);
            baseDatos.insertarAlquiler(moto);
            System.out.println("Dos alquileres guardados en " + ruta.toAbsolutePath());
        } catch (SQLException e) {
            System.out.println("No se pudo guardar en SQLite: " + e.getMessage());
        }
    }
}
