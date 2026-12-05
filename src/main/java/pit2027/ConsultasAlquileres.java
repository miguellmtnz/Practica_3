package pit2027;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConsultasAlquileres {

    public static List<Alquiler> filtrar(List<Alquiler> alquileres, Cliente cliente,
            String tipo, LocalDate desde, LocalDate hasta) {
        return alquileres.stream()
                .filter(a -> cliente == null || a.getCliente().equals(cliente))
                .filter(a -> tipo == null || a.getVehiculo().getTipo().equals(tipo))
                .filter(a -> desde == null || !a.getFechaInicio().isBefore(desde))
                .filter(a -> hasta == null || !a.getFechaInicio().isAfter(hasta))
                .collect(Collectors.toList());
    }

    public static List<Alquiler> ordenarPorInicio(List<Alquiler> alquileres) {
        return alquileres.stream()
                .sorted(Comparator.comparing(Alquiler::getFechaInicio))
                .collect(Collectors.toList());
    }

    public static Map<String, Long> contarPorTipo(List<Alquiler> alquileres) {
        return alquileres.stream().collect(Collectors.groupingBy(
                a -> a.getVehiculo().getTipo(), Collectors.counting()));
    }
}
