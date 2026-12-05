package pit2027;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ConsultasAlquileresTest {
    private final Cliente clara = new Cliente("Clara Videncia", "001");
    private final Cliente aitor = new Cliente("Aitor Menta", "002");
    private final Vehiculo turismo = new Turismo("TNA2020", Categoria.NORMAL, 2020, 5, 450);
    private final Vehiculo moto = new Motocicleta("MNA2021", Categoria.NORMAL, 2021, 200);
    private final LocalDate diez = LocalDate.of(2026, 12, 10);
    private final LocalDate quince = diez.plusDays(5);
    private final Alquiler claraTurismo = new Alquiler(turismo, clara, quince, quince);
    private final Alquiler aitorTurismo = new Alquiler(turismo, aitor, diez, diez);
    private final Alquiler claraMoto = new Alquiler(moto, clara, diez.minusDays(1), diez.plusDays(2));
    private final List<Alquiler> registros = Arrays.asList(claraTurismo, aitorTurismo, claraMoto);

    @Test
    public void filtraPorUnCriterio() {
        assertEquals(Arrays.asList(claraTurismo, claraMoto),
                ConsultasAlquileres.filtrar(registros, clara, null, null, null));
        assertEquals(Arrays.asList(claraTurismo, aitorTurismo),
                ConsultasAlquileres.filtrar(registros, null, "Turismo", null, null));
        assertEquals(Arrays.asList(claraTurismo, aitorTurismo),
                ConsultasAlquileres.filtrar(registros, null, null, diez, quince));
    }

    @Test
    public void exigeAmbosCriterios() {
        assertEquals(Arrays.asList(claraTurismo),
                ConsultasAlquileres.filtrar(registros, clara, "Turismo", null, null));
        assertEquals(Arrays.asList(claraTurismo),
                ConsultasAlquileres.filtrar(registros, clara, null, diez, quince));
        assertEquals(Arrays.asList(aitorTurismo),
                ConsultasAlquileres.filtrar(registros, null, "Turismo", diez.minusDays(1), diez));
    }

    @Test
    public void admiteTodosONinguno() {
        assertEquals(registros, ConsultasAlquileres.filtrar(registros, null, null, null, null));
        assertEquals(Collections.emptyList(),
                ConsultasAlquileres.filtrar(registros, aitor, "Motocicleta", null, null));
    }

    @Test
    public void ordenaSinCambiarLaListaOriginal() {
        assertEquals(Arrays.asList(claraMoto, aitorTurismo, claraTurismo),
                ConsultasAlquileres.ordenarPorInicio(registros));
        assertEquals(Arrays.asList(claraTurismo, aitorTurismo, claraMoto), registros);
    }

    @Test
    public void cuentaCadaAlquilerDeCadaTipo() {
        Map<String, Long> recuentos = ConsultasAlquileres.contarPorTipo(registros);
        assertEquals(Long.valueOf(2), recuentos.get("Turismo"));
        assertEquals(Long.valueOf(1), recuentos.get("Motocicleta"));
        assertEquals(registros.size(), recuentos.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    public void sinAlquileresNoHayGrupos() {
        assertEquals(Collections.emptyMap(), ConsultasAlquileres.contarPorTipo(Collections.emptyList()));
    }
}
