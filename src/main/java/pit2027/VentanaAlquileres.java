package pit2027;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class VentanaAlquileres extends JFrame {
    private final GestorAlquileresApp gestor;
    private final DefaultTableModel modelo;
    private final JLabel estado = new JLabel();

    public VentanaAlquileres(GestorAlquileresApp gestor, boolean demostracion) {
        super("Alquileres" + (demostracion ? " — Demostración" : ""));
        this.gestor = gestor;
        modelo = new DefaultTableModel(new String[] {"Cliente", "Vehículo", "Tipo", "Inicio", "Fin"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(e -> actualizarVista());
        controles.add(actualizar);
        JButton informe = new JButton("Informe");
        informe.addActionListener(e -> mostrarInforme());
        controles.add(informe);
        if (demostracion) {
            JButton ejemplos = new JButton("Añadir ejemplos");
            ejemplos.addActionListener(e -> agregarEjemplos());
            controles.add(ejemplos);
        }
        controles.add(estado);
        add(controles, BorderLayout.SOUTH);
        actualizarVista();
        setSize(780, 360);
        setLocationRelativeTo(null);
    }

    private void actualizarVista() {
        List<Alquiler> alquileres = gestor.obtenerAlquileres();
        modelo.setRowCount(0);
        for (Alquiler alquiler : alquileres) {
            modelo.addRow(new Object[] {alquiler.getCliente().getNombre(),
                    alquiler.getVehiculo().getMatricula(), alquiler.getVehiculo().getTipo(),
                    alquiler.getFechaInicio(), alquiler.getFechaFin()});
        }
        estado.setText(alquileres.isEmpty() ? "No hay alquileres." : "Alquileres: " + alquileres.size());
    }

    private void mostrarInforme() {
        List<Alquiler> alquileres = gestor.obtenerAlquileres();
        Map<String, Long> recuentos = ConsultasAlquileres.contarPorTipo(alquileres);
        StringBuilder texto = new StringBuilder("Total de alquileres: ").append(alquileres.size());
        for (Map.Entry<String, Long> entrada : recuentos.entrySet()) {
            texto.append("\n").append(entrada.getKey()).append(": ").append(entrada.getValue());
        }
        JOptionPane.showMessageDialog(this, texto.toString(), "Informe", JOptionPane.INFORMATION_MESSAGE);
    }

    private void agregarEjemplos() {
        List<Cliente> clientes = gestor.obtenerClientes();
        List<Vehiculo> vehiculos = gestor.obtenerVehiculos();
        LocalDate inicio = LocalDate.of(2026, 12, 9);
        gestor.agregarAlquiler(new Alquiler(vehiculos.get(0), clientes.get(0), inicio, inicio.plusDays(2)));
        gestor.agregarAlquiler(new Alquiler(vehiculos.get(1), clientes.get(1), inicio, inicio.plusDays(1)));
        estado.setText("Ejemplos añadidos. Pulsa Actualizar.");
    }

    public static void main(String[] args) {
        boolean demostracion = args.length == 1 && "--demo".equals(args[0]);
        SwingUtilities.invokeLater(() -> {
            GestorAlquileresApp gestor = new GestorAlquileresApp();
            new VentanaAlquileres(gestor, demostracion).setVisible(true);
        });
    }
}
