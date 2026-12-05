package pit2027;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.junit.After;
import org.junit.Test;

public class GestorAlquileresAppTest {

    private final InputStream tecladoOriginal = System.in;

    @After
    public void restaurarTeclado() {
        System.setIn(tecladoOriginal);
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // PRUEBAS HEREDADAS DE P2, ADAPTADAS A LISTAS

    @Test
    public void obtieneVehiculosPorTipo() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();

        List<Vehiculo> vehiculos = gestor.obtenerVehiculos("Turismo");

        assertEquals(3, vehiculos.size());
        for (Vehiculo vehiculo : vehiculos) {
            assertEquals("Turismo", vehiculo.getTipo());
        }
    }

    @Test
    public void obtieneVehiculosPorTipoYCategoria() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();

        List<Vehiculo> vehiculos = gestor.obtenerVehiculos("Motocicleta", Categoria.SUPERIOR);

        assertEquals(1, vehiculos.size());
        assertEquals("MSA2021", vehiculos.get(0).getMatricula());
        assertEquals(Categoria.SUPERIOR, vehiculos.get(0).getCategoria());
    }

    @Test
    public void agregaYObtieneTodosLosAlquileres() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente cliente = new Cliente("Cliente de prueba", "999");
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        Alquiler alquiler = crearAlquiler(vehiculo, cliente);

        gestor.agregarAlquiler(alquiler);

        // Antes se leía la posición 0 del array; ahora además no hay huecos detrás.
        assertEquals(1, gestor.obtenerAlquileres().size());
        assertSame(alquiler, gestor.obtenerAlquileres().get(0));
    }

    @Test
    public void obtieneAlquileresPorCliente() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente cliente = new Cliente("Cliente de prueba", "999");
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        Alquiler alquiler = crearAlquiler(vehiculo, cliente);
        gestor.agregarAlquiler(alquiler);

        List<Alquiler> alquileres = gestor.obtenerAlquileres(cliente);

        assertEquals(1, alquileres.size());
        assertSame(alquiler, alquileres.get(0));
    }

    @Test
    public void obtieneAlquileresPorVehiculo() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente cliente = new Cliente("Cliente de prueba", "999");
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        Alquiler alquiler = crearAlquiler(vehiculo, cliente);
        gestor.agregarAlquiler(alquiler);

        List<Alquiler> alquileres = gestor.obtenerAlquileres(vehiculo);

        assertEquals(1, alquileres.size());
        assertSame(alquiler, alquileres.get(0));
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // RF-01: COLECCIÓN DE ALQUILERES

    @Test
    public void sinAlquileresLasListasEstanVacias() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        Vehiculo turismo = gestor.obtenerVehiculos().get(0);

        assertTrue(gestor.obtenerAlquileres().isEmpty());
        assertTrue(gestor.obtenerAlquileres(clara).isEmpty());
        assertTrue(gestor.obtenerAlquileres(turismo).isEmpty());
    }

    @Test
    public void variosAlquileresConservanOrdenContenidoYReferencias() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        Cliente aitor = gestor.obtenerClientes().get(1);
        Vehiculo turismo = gestor.obtenerVehiculos().get(0);
        Vehiculo moto = gestor.obtenerVehiculos().get(1);
        Alquiler primero = crearAlquiler(turismo, clara);
        Alquiler segundo = new Alquiler(moto, aitor,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 3));
        Alquiler tercero = crearAlquiler(moto, clara);

        gestor.agregarAlquiler(primero);
        gestor.agregarAlquiler(segundo);
        gestor.agregarAlquiler(tercero);

        List<Alquiler> todos = gestor.obtenerAlquileres();
        assertEquals(3, todos.size());
        assertSame(primero, todos.get(0));
        assertSame(segundo, todos.get(1));
        assertSame(tercero, todos.get(2));
        // Cada alquiler sigue apuntando a los objetos del catálogo.
        assertSame(aitor, todos.get(1).getCliente());
        assertSame(moto, todos.get(1).getVehiculo());
        assertEquals(LocalDate.of(2026, 9, 1), todos.get(1).getFechaInicio());
        assertEquals(LocalDate.of(2026, 9, 3), todos.get(1).getFechaFin());
    }

    @Test
    public void laListaDevueltaNoModificaLosRegistrosDelGestor() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Alquiler alquiler = crearAlquiler(gestor.obtenerVehiculos().get(0), gestor.obtenerClientes().get(0));
        gestor.agregarAlquiler(alquiler);

        gestor.obtenerAlquileres().clear();

        assertEquals(1, gestor.obtenerAlquileres().size());
    }

    @Test
    public void registraMasDeMilAlquileresSinLimite() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        Vehiculo turismo = gestor.obtenerVehiculos().get(0);
        Alquiler primero = null;
        Alquiler ultimo = null;

        for (int i = 0; i < 1001; i++) {
            ultimo = crearAlquiler(turismo, clara);
            if (i == 0) {
                primero = ultimo;
            }
            gestor.agregarAlquiler(ultimo);
        }

        // Con el array de 1000 posiciones el registro 1.001 se perdía.
        List<Alquiler> todos = gestor.obtenerAlquileres();
        assertEquals(1001, todos.size());
        assertSame(primero, todos.get(0));
        assertSame(ultimo, todos.get(1000));
        assertEquals(1001, gestor.obtenerAlquileres(clara).size());
    }

    @Test
    public void consultasPorClienteYVehiculoFiltranYMantienenElOrden() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        Cliente aitor = gestor.obtenerClientes().get(1);
        Cliente lola = gestor.obtenerClientes().get(2);
        Vehiculo turismo = gestor.obtenerVehiculos().get(0);
        Vehiculo moto = gestor.obtenerVehiculos().get(1);
        Vehiculo industrial = gestor.obtenerVehiculos().get(2);
        Alquiler claraTurismo = crearAlquiler(turismo, clara);
        Alquiler aitorMoto = crearAlquiler(moto, aitor);
        Alquiler claraMoto = crearAlquiler(moto, clara);
        gestor.agregarAlquiler(claraTurismo);
        gestor.agregarAlquiler(aitorMoto);
        gestor.agregarAlquiler(claraMoto);

        List<Alquiler> deClara = gestor.obtenerAlquileres(clara);
        assertEquals(2, deClara.size());
        assertSame(claraTurismo, deClara.get(0));
        assertSame(claraMoto, deClara.get(1));

        List<Alquiler> deLaMoto = gestor.obtenerAlquileres(moto);
        assertEquals(2, deLaMoto.size());
        assertSame(aitorMoto, deLaMoto.get(0));
        assertSame(claraMoto, deLaMoto.get(1));

        // Sin coincidencias: lista vacía, no nula.
        assertTrue(gestor.obtenerAlquileres(lola).isEmpty());
        assertTrue(gestor.obtenerAlquileres(industrial).isEmpty());
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // RF-02: CATÁLOGOS, FILTROS, IDENTIFICACIÓN Y SELECCIÓN

    @Test
    public void conservaLosSeisClientesEnSuOrden() {
        List<Cliente> clientes = new GestorAlquileresApp().obtenerClientes();

        String[] nombres = {"Clara Videncia", "Aitor Menta", "Lola Mento",
                "Armando Guerra", "Ana Lítica", "Carmelo Cotón"};
        assertEquals(6, clientes.size());
        for (int i = 0; i < nombres.length; i++) {
            assertEquals(nombres[i], clientes.get(i).getNombre());
            assertEquals("00" + (i + 1), clientes.get(i).getDni());
        }
    }

    @Test
    public void conservaLosNueveVehiculosConSuTipoYCategoria() {
        List<Vehiculo> vehiculos = new GestorAlquileresApp().obtenerVehiculos();

        String[] matriculas = {"TNA2020", "MNA2021", "CNA2019", "TSA2024", "MSA2021",
                "CSA2025", "TEA2026", "MEA2026", "CEA2025"};
        String[] tipos = {"Turismo", "Motocicleta", "VehiculoIndustrial"};
        Categoria[] categorias = {Categoria.NORMAL, Categoria.SUPERIOR, Categoria.ESPECIAL};
        assertEquals(9, vehiculos.size());
        for (int i = 0; i < matriculas.length; i++) {
            assertEquals(matriculas[i], vehiculos.get(i).getMatricula());
            assertEquals(tipos[i % 3], vehiculos.get(i).getTipo());
            assertEquals(categorias[i / 3], vehiculos.get(i).getCategoria());
            assertTrue(vehiculos.get(i).isDisponible());
        }
    }

    @Test
    public void losFiltrosDevuelvenLosObjetosDelCatalogoEnSuOrden() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        List<Vehiculo> catalogo = gestor.obtenerVehiculos();

        List<Vehiculo> turismos = gestor.obtenerVehiculos("Turismo");
        assertEquals(3, turismos.size());
        assertSame(catalogo.get(0), turismos.get(0));
        assertSame(catalogo.get(3), turismos.get(1));
        assertSame(catalogo.get(6), turismos.get(2));

        List<Vehiculo> industrialesEspeciales =
                gestor.obtenerVehiculos("VehiculoIndustrial", Categoria.ESPECIAL);
        assertEquals(1, industrialesEspeciales.size());
        assertSame(catalogo.get(8), industrialesEspeciales.get(0));

        assertTrue(gestor.obtenerVehiculos("Patinete").isEmpty());
        assertTrue(gestor.obtenerVehiculos("Patinete", Categoria.NORMAL).isEmpty());
    }

    @Test
    public void identificaClientesValidosPorSuPosicion() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        List<Cliente> clientes = gestor.obtenerClientes();

        assertSame(clientes.get(0), identificarCon(gestor, "0"));
        assertSame(clientes.get(5), identificarCon(gestor, "5"));
    }

    @Test
    public void rechazaIdentificacionesInvalidas() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();

        // 6 es igual a size(): ya está fuera de la lista.
        assertNull(identificarCon(gestor, "6"));
        assertNull(identificarCon(gestor, "-2"));
        assertNull(identificarCon(gestor, "-1"));
        assertNull(identificarCon(gestor, "abc"));
    }

    @Test(timeout = 5000)
    public void seleccionaElVehiculoMostradoConElNumeroElegido() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        List<Vehiculo> catalogo = gestor.obtenerVehiculos();

        // Turismo, categoría Normal, número 0 -> TNA2020.
        System.setIn(new TecladoSimulado("1", "1", "0"));
        assertSame(catalogo.get(0), gestor.seleccionarVehiculo(clara));

        // Motocicleta, cualquier categoría, número 2 -> MEA2026.
        System.setIn(new TecladoSimulado("2", "4", "2"));
        assertSame(catalogo.get(7), gestor.seleccionarVehiculo(clara));
    }

    @Test(timeout = 5000)
    public void repiteLaSeleccionAnteOpcionesInvalidas() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        List<Vehiculo> catalogo = gestor.obtenerVehiculos();

        System.setIn(new TecladoSimulado(
                "9",            // tipo inválido
                "1", "7",       // categoría inválida
                "1", "4", "3",  // hay 3 turismos: el número 3 es size() y ya no es válido
                "1", "4", "2"));  // selección válida: TEA2026
        assertSame(catalogo.get(6), gestor.seleccionarVehiculo(clara));
    }

    @Test(timeout = 5000)
    public void noSeleccionaVehiculosNoDisponibles() {
        GestorAlquileresApp gestor = new GestorAlquileresApp();
        Cliente clara = gestor.obtenerClientes().get(0);
        List<Vehiculo> catalogo = gestor.obtenerVehiculos();
        catalogo.get(0).setDisponible(false);

        System.setIn(new TecladoSimulado("1", "4", "0", "1", "4", "1"));
        assertSame(catalogo.get(3), gestor.seleccionarVehiculo(clara));
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // AUXILIARES

    private Alquiler crearAlquiler(Vehiculo vehiculo, Cliente cliente) {
        return new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 9, 20), LocalDate.of(2026, 9, 22));
    }

    private Cliente identificarCon(GestorAlquileresApp gestor, String respuesta) {
        System.setIn(new TecladoSimulado(respuesta));
        return gestor.identificarCliente();
    }

    /**
     * Simula el teclado entregando una respuesta en cada lectura, como la consola.
     * Hace falta porque KeyBoard crea un lector nuevo para cada pregunta: si se
     * entregara todo el texto de golpe, el primer lector se quedaría con todas
     * las respuestas.
     */
    private static class TecladoSimulado extends InputStream {
        private final Deque<byte[]> respuestas = new ArrayDeque<>();
        private byte[] actual = new byte[0];
        private int posicion = 0;

        TecladoSimulado(String... lineas) {
            for (String linea : lineas) {
                respuestas.add((linea + "\n").getBytes(StandardCharsets.UTF_8));
            }
        }

        private boolean hayDatos() {
            if (posicion == actual.length) {
                if (respuestas.isEmpty()) {
                    return false;
                }
                actual = respuestas.poll();
                posicion = 0;
            }
            return true;
        }

        @Override
        public int read() {
            return hayDatos() ? actual[posicion++] : -1;
        }

        @Override
        public int read(byte[] destino, int desde, int cantidad) {
            if (cantidad == 0) {
                return 0;
            }
            if (!hayDatos()) {
                return -1;
            }
            // Nunca entrega más de la respuesta actual.
            int n = Math.min(cantidad, actual.length - posicion);
            System.arraycopy(actual, posicion, destino, desde, n);
            posicion += n;
            return n;
        }
    }
}
