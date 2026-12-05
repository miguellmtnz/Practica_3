package pit2027;

import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class PersistenciaAlquileresTest {
    @Rule public TemporaryFolder temporal = new TemporaryFolder();
    private final GestorAlquileresApp gestor = new GestorAlquileresApp();
    private Path ruta;
    private Alquiler a;
    private Alquiler b;

    @Before public void preparar() throws IOException {
        ruta = temporal.newFile("alquileres.json").toPath();
        InputStream teclado = System.in;
        Cliente cliente;
        try {
            System.setIn(new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)));
            cliente = gestor.identificarCliente();
        } finally {
            System.setIn(teclado);
        }
        LocalDate dia = LocalDate.of(2026, 10, 28);
        a = new Alquiler(gestor.obtenerVehiculos("Turismo").get(0), cliente, dia, dia.plusDays(2));
        b = new Alquiler(gestor.obtenerVehiculos("Motocicleta").get(0), cliente, dia.plusDays(1), dia.plusDays(1));
    }

    @Test public void dosCargasSustituyenYConservanOrdenRepeticionesYReferencias() throws IOException {
        Alquiler[] esperados = {a, b, a};
        for (Alquiler alquiler : esperados) {
            gestor.agregarAlquiler(alquiler);
        }
        gestor.guardarAlquileres(ruta);
        gestor.agregarAlquiler(b);
        for (int carga = 0; carga < 2; carga++) {
            gestor.recuperarAlquileres(ruta);
            List<Alquiler> actuales = gestor.obtenerAlquileres(a.getCliente());
            assertEquals(esperados.length, actuales.size());
            for (int i = 0; i < esperados.length; i++) {
                assertSame(esperados[i].getCliente(), actuales.get(i).getCliente());
                assertSame(esperados[i].getVehiculo(), actuales.get(i).getVehiculo());
                assertEquals(esperados[i].getFechaInicio(), actuales.get(i).getFechaInicio());
                assertEquals(esperados[i].getFechaFin(), actuales.get(i).getFechaFin());
            }
        }
        gestor.agregarAlquiler(b);
        assertSame(b, gestor.obtenerAlquileres().get(3));
    }

    @Test public void vacioSeGuardaYReemplazaLosDatos() throws IOException {
        gestor.guardarAlquileres(ruta);
        assertEquals("[]", new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8));
        gestor.agregarAlquiler(a);
        gestor.recuperarAlquileres(ruta);
        assertEquals(0, gestor.obtenerAlquileres(a.getCliente()).size());
        gestor.agregarAlquiler(b);
        assertSame(b, gestor.obtenerAlquileres().get(0));
    }

    @Test public void ficheroInexistenteConservaElEstado() {
        gestor.agregarAlquiler(a);
        gestor.agregarAlquiler(b);
        try {
            gestor.recuperarAlquileres(ruta.resolveSibling("ausente.json"));
            fail("Se esperaba un fallo de lectura");
        } catch (IOException esperada) {
            comprobarEstadoAnterior();
        }
    }

    @Test public void matriculaDesconocidaAlFinalConservaElEstado() throws IOException {
        gestor.agregarAlquiler(a);
        gestor.agregarAlquiler(b);
        gestor.guardarAlquileres(ruta);
        String texto = new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
        Files.write(ruta, texto.replace(b.getVehiculo().getMatricula(), "DESCONOCIDA")
                .getBytes(StandardCharsets.UTF_8));
        try {
            gestor.recuperarAlquileres(ruta);
            fail("Se esperaba el rechazo del último registro");
        } catch (IllegalArgumentException esperada) {
            comprobarEstadoAnterior();
        }
    }

    private void comprobarEstadoAnterior() {
        assertEquals(Arrays.asList(a, b), gestor.obtenerAlquileres(a.getCliente()));
        assertSame(a, gestor.obtenerAlquileres().get(0));
        assertSame(b, gestor.obtenerAlquileres().get(1));
        gestor.agregarAlquiler(a);
        assertSame(a, gestor.obtenerAlquileres().get(2));
    }

    @Test(expected = IOException.class)
    public void guardarEnUnDirectorioFalla() throws IOException {
        gestor.guardarAlquileres(temporal.getRoot().toPath());
    }
}
