package pit2027;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class GestorAlquileresApp {

    public static final int PRECIO_BASE = 50;

    // Opcional RF-O1: fichero SQLite donde se guardan los alquileres nuevos. Es una ruta relativa:
    // queda en la carpeta desde la que se lanza la aplicación. Se puede cambiar sin tocar el código
    // pasando otra ruta como primer argumento de main.
    public static final String RUTA_BASE_DATOS_POR_DEFECTO = "alquileres.db";

    // Alquileres en orden de registro. La lista crece según se necesita:
    // su tamaño (size) sustituye al antiguo contador y no hay límite de 1000.
    private List<Alquiler> alquileres = new ArrayList<>();

    // Para simplificar, los catálogos de clientes y vehículos están dentro del gestor.
    // En una aplicación real estarían en una base de datos o en otra clase.
    // El orden de las listas es el número que muestra la consola.
    private List<Cliente> clientes = new ArrayList<>();
    private List<Vehiculo> vehiculos = new ArrayList<>();

    // Base de datos SQLite (Cristóbal) donde se guardan los alquileres nuevos registrados en la consola.
    // Vale null cuando el gestor se crea sin ruta: entonces no se usa SQLite.
    private final BaseDatosAlquileres baseDatos;


    /** Gestor sin SQLite. Lo usan las pruebas y la ventana Swing, que no deben crear ficheros de base de datos. */
    public GestorAlquileresApp() {
        this(null);
    }

    /**
     * Gestor que guarda en SQLite los alquileres nuevos registrados desde el menú.
     * @param rutaBaseDatos fichero de la base de datos; null para no usar SQLite.
     */
    public GestorAlquileresApp(Path rutaBaseDatos) {
        this.baseDatos = rutaBaseDatos == null ? null : new BaseDatosAlquileres(rutaBaseDatos);
        inicializarClientes();
        inicializarVehiculos();
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // INICIALIZACIÓN DE CLIENTES Y VEHÍCULOS DE EJEMPLO

    // Definimos métodos privados para inicializar clientes y vehículos de ejemplo
    private void inicializarClientes() {
        clientes.add(new Cliente("Clara Videncia", "001"));
        clientes.add(new Cliente("Aitor Menta", "002"));
        clientes.add(new Cliente("Lola Mento", "003"));
        clientes.add(new Cliente("Armando Guerra", "004"));
        clientes.add(new Cliente("Ana Lítica", "005"));
        clientes.add(new Cliente("Carmelo Cotón", "006"));
    }

    private void inicializarVehiculos() {
        vehiculos.add(new Turismo("TNA2020", Categoria.NORMAL, 2020, 5, 450.0));
        vehiculos.add(new Motocicleta("MNA2021", Categoria.NORMAL, 2021, 200));
        vehiculos.add(new VehiculoIndustrial("CNA2019", Categoria.NORMAL, 2019, 1400, 2));
        vehiculos.add(new Turismo("TSA2024", Categoria.SUPERIOR, 2024, 5, 550.0));
        vehiculos.add(new Motocicleta("MSA2021", Categoria.SUPERIOR, 2021, 500));
        vehiculos.add(new VehiculoIndustrial("CSA2025", Categoria.SUPERIOR, 2025, 2400, 3));
        vehiculos.add(new Turismo("TEA2026", Categoria.ESPECIAL, 2026, 7, 650.0));
        vehiculos.add(new Motocicleta("MEA2026", Categoria.ESPECIAL, 2026, 1000));
        vehiculos.add(new VehiculoIndustrial("CEA2025", Categoria.ESPECIAL, 2025, 4400, 5));
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // MÉTODOS PARA CONSULTAR LOS CATÁLOGOS

    /**
     * Devuelve los clientes del catálogo en su orden de inicialización.
     * La lista es una copia, pero contiene los mismos objetos Cliente del gestor.
     */
    public List<Cliente> obtenerClientes() {
        return new ArrayList<>(clientes);
    }

    /**
     * Devuelve los vehículos del catálogo en su orden de inicialización.
     * La lista es una copia, pero contiene los mismos objetos Vehiculo del gestor.
     */
    public List<Vehiculo> obtenerVehiculos() {
        return new ArrayList<>(vehiculos);
    }

    /**
     * Devuelve los vehículos de un tipo, en el orden del catálogo.
     * Si no hay ninguno, la lista está vacía.
     */
    public List<Vehiculo> obtenerVehiculos(String tipo) {
        List<Vehiculo> resultado = new ArrayList<>();
        for (Vehiculo vehiculo : vehiculos) {
            if (vehiculo.getTipo().equals(tipo)) {
                resultado.add(vehiculo);
            }
        }
        return resultado;
    }

    /**
     * Devuelve los vehículos de un tipo y una categoría, en el orden del catálogo.
     * Si no hay ninguno, la lista está vacía.
     */
    public List<Vehiculo> obtenerVehiculos(String tipo, Categoria categoria) {
        List<Vehiculo> resultado = new ArrayList<>();
        for (Vehiculo vehiculo : vehiculos) {
            if (vehiculo.getTipo().equals(tipo) && vehiculo.getCategoria() == categoria) {
                resultado.add(vehiculo);
            }
        }
        return resultado;
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // MÉTODOS PARA GESTIONAR ALQUILERES

    /**
     * Registra un alquiler al final de la lista. No hay capacidad máxima:
     * el alquiler 1.001 se añade igual que el primero.
     * @param alquiler
     */
    public void agregarAlquiler(Alquiler alquiler) {
        alquileres.add(alquiler);
    }

    /**
     * Devuelve todos los alquileres registrados, en orden de registro y sin huecos.
     * Es una copia de la lista: quien la recibe no puede añadir ni quitar
     * registros del gestor, pero los alquileres son los mismos objetos.
     * @return
     */
    public List<Alquiler> obtenerAlquileres() {
        return new ArrayList<>(alquileres);
    }

    /**
     * Devuelve los alquileres de un cliente, en orden de registro.
     * Si no tiene ninguno, la lista está vacía.
     * @param cliente
     * @return
     */
    public List<Alquiler> obtenerAlquileres(Cliente cliente) {
        List<Alquiler> resultado = new ArrayList<>();
        for (Alquiler alquiler : alquileres) {
            if (alquiler.getCliente().equals(cliente)) {
                resultado.add(alquiler);
            }
        }
        return resultado;
    }

    /**
     * Devuelve los alquileres de un vehículo, en orden de registro.
     * Si no tiene ninguno, la lista está vacía.
     * @param vehiculo
     * @return
     */
    public List<Alquiler> obtenerAlquileres(Vehiculo vehiculo) {
        List<Alquiler> resultado = new ArrayList<>();
        for (Alquiler alquiler : alquileres) {
            if (alquiler.getVehiculo().equals(vehiculo)) {
                resultado.add(alquiler);
            }
        }
        return resultado;
    }

    public void guardarAlquileres(Path ruta) throws IOException {
        String texto = new ConversorAlquileresJson().serializar(alquileres);
        Files.write(ruta, texto.getBytes(StandardCharsets.UTF_8));
    }

    public void recuperarAlquileres(Path ruta) throws IOException {
        String texto = String.join("\n", Files.readAllLines(ruta, StandardCharsets.UTF_8));
        List<Alquiler> recuperados = new ConversorAlquileresJson().deserializar(texto, clientes, vehiculos);
        // Sustituimos el estado solo cuando todos los registros son válidos.
        alquileres = recuperados;
    }

    private void gestionarFichero(boolean guardar) {
        String operacion = guardar ? "guardar" : "recuperar";
        System.out.println("Ruta del fichero JSON:");
        String entrada = KeyBoard.readString();
        if (entrada == null || entrada.trim().isEmpty()) {
            System.out.println("Falta la ruta para " + operacion + " los alquileres.");
            return;
        }
        try {
            Path ruta = Paths.get(entrada);
            if (guardar) {
                guardarAlquileres(ruta);
                System.out.println("Alquileres guardados.");
            } else {
                recuperarAlquileres(ruta);
                System.out.println("Alquileres recuperados.");
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error al " + operacion + " los alquileres: " + e.getMessage());
        }
    }

    /**
     * Intenta guardar en SQLite un alquiler que ya está registrado en la lista de memoria.
     *
     * Criterio propuesto (pendiente de acordar con Miguel y Cristóbal): si SQLite falla, el alquiler NO se quita
     * de la lista. El registro en la aplicación y el guardado en la base de datos son dos pasos
     * independientes y solo el segundo puede fallar; así el precio y el mensaje de registro que ve el
     * usuario siguen siendo ciertos. Solo se avisa de que no se ha guardado y no se reintenta solo.
     *
     * La tabla se crea justo antes de insertar (CREATE TABLE IF NOT EXISTS): funciona con una base
     * nueva y con una que ya tiene datos, y no hace falta saber si es la primera vez.
     * Este método se llama solo desde el registro del menú: recuperar un JSON no pasa por aquí.
     */
    private void guardarEnBaseDatos(Alquiler alquiler) {
        if (baseDatos == null) {
            return;
        }
        try {
            baseDatos.crearTabla();
            baseDatos.insertarAlquiler(alquiler);
            System.out.println("Alquiler guardado en la base de datos SQLite.");
        } catch (SQLException e) {
            System.out.println("AVISO: el alquiler se ha registrado en la aplicación, "
                    + "pero NO se ha guardado en la base de datos SQLite: " + e.getMessage());
        }
    }

    private boolean esClienteFrecuente(Cliente cliente, int umbral) {
        umbral = umbral > 0 ? umbral : 3; // Valor por defecto si el umbral es menor o igual a 0
        return obtenerAlquileres(cliente).size() >= umbral;
    }





    /////////////////////////////////////////////////////////////////////////////////////
    // INTERFAZ DE USUARIO (CONSOLA) Y LÓGICA DE NEGOCIO

    // La interfaz de usuario y la lógica de negocio suelen implementarse por separado.
    // Aquí se integran ambas por simplicidad, pero en una aplicación real se recomienda separarlas.


    public void menuPrincipal(){
        
        boolean salir = false;
        
        while(!salir){

            // Se da oportunidad de salir inmediatamente de la app.
            System.out.println("Gestíon de Alquileres");
            System.out.println("¿Desea salir de la app (S/N)?");

            char s = KeyBoard.readChar();
            if (s == 's' || s == 'S'){
                System.out.println("Bye ...");
                return;
            }

            // Primero se identiifca al cliente:
            Cliente cliente = identificarCliente();

            // Ahora el cliente puede elegir una opción o salir de la aplicación.
            if (cliente != null) {
                System.out.println("Sr " + cliente.getNombre() + " Introduzca una opción");
                System.out.println("(1) seleccionar coche para alquilar");
                System.out.println("(2) entregar un coche alquilado");
                System.out.println("(3) listar su histórico de alquileres");

                System.out.println("(4) consultar alquileres");
                System.out.println("(5) ordenar alquileres por fecha de inicio");
                System.out.println("(6) mostrar informe por tipo");
                System.out.println("(7) Guardar alquileres");
                System.out.println("(8) Recuperar alquileres");

                int opcion = KeyBoard.readInt();
                System.out.println("opción escogida: " + opcion);

                switch (opcion) {
                    case 1:
                        Vehiculo v = seleccionarVehiculo(cliente);
                        if (v != null && v.isDisponible()){
                            // para simplificar la IU se supone que el alquiler comienza "ahora"
                            // y el usuario especifica duración en días.
                            System.out.println("¿cuántos días desea alquilar el vehículo?");

                            int dias = KeyBoard.readInt();

                            if (dias <= 0) {
                                System.out.println("La duración debe ser mayor que cero.");
                                break;
                            }

                            LocalDate inicio = LocalDate.now();
                            LocalDate fin = inicio.plusDays(dias - 1);

                            // Creamos y registramos el alquiler
                            Alquiler q = new Alquiler(v, cliente, inicio, fin);
                            this.agregarAlquiler(q);

                            // Calculamos precio.
                            // Comprobamos si el cliente es usuario frecuente para aplicarle
                            // la tarifa que le corresponde.
                            boolean usuarioFrecuente = this.esClienteFrecuente(cliente, 3);

                            if (usuarioFrecuente){

                                System.out.println("Alquiler realizado. Tarifa Usuario frecuente.");
                                System.out.println("coste = " + 
                                                      q.calcularPrecioAlquiler(inicio, fin, 
                                                        PoliticasDePrecios.ClienteFrecuente, 
                                                        v));
                            }
                            else{
                                // aplicamos tarifa normal.
                                // Dejamos Temporada Alta y Ofertón para versiones posteriores.
                                System.out.println("Alquiler realizado. Tarifa normal.");
                                System.out.println("coste = " + 
                                                      q.calcularPrecioAlquiler(inicio, fin, 
                                                        PoliticasDePrecios.Normal, 
                                                        v));
                            }

                            // El alquiler ya está registrado en memoria; ahora se intenta guardarlo en SQLite.
                            guardarEnBaseDatos(q);
                        }
                        else{
                            System.out.println("Debe seleccionar un vehículo disponible");
                        }
                        break;
                    case 2: 
                        System.out.println("opción no implementada");
                        break;              
                    case 3:
                        List<Alquiler> alqs = obtenerAlquileres(cliente);
                        for (Alquiler q: alqs){
                            System.out.print(q);
                        }
                        break;
                    case 4:
                        consultarAlquileres(cliente);
                        break;
                    case 5:
                        mostrarAlquileres(ConsultasAlquileres.ordenarPorInicio(alquileresRegistrados()));
                        break;
                    case 6:
                        mostrarInforme();
                        break;
                    case 7:
                        gestionarFichero(true);
                        break;
                    case 8:
                        gestionarFichero(false);
                        break;
                    default:
                        break;
                }
            }
            else{
                System.out.println("Debe identificarse correctamente o salir de la app");
            }
        }
    }

    private List<Alquiler> alquileresRegistrados() {
        return obtenerAlquileres();
    }

    private String leerTipo() {
        System.out.println("1. Turismo, 2. Motocicleta, 3. Vehículo Industrial");
        switch (KeyBoard.readInt()) {
            case 1: return "Turismo";
            case 2: return "Motocicleta";
            case 3: return "VehiculoIndustrial";
            default:
                System.out.println("Tipo de vehículo inválido.");
                return null;
        }
    }

    private void consultarAlquileres(Cliente identificado) {
        System.out.println("(1) Mi cliente (2) Tipo (3) Fechas (4) Mi cliente y tipo"
                + " (5) Mi cliente y fechas (6) Tipo y fechas (7) Todos");
        int opcion = KeyBoard.readInt();
        if (opcion < 1 || opcion > 7) {
            System.out.println("Consulta inválida.");
            return;
        }
        Cliente cliente = null;
        String tipo = null;
        LocalDate desde = null;
        LocalDate hasta = null;
        if (opcion == 1 || opcion == 4 || opcion == 5) {
            cliente = identificado;
        }
        if (opcion == 2 || opcion == 4 || opcion == 6) {
            tipo = leerTipo();
            if (tipo == null) {
                return;
            }
        }
        if (opcion == 3 || opcion == 5 || opcion == 6) {
            try {
                System.out.println("Fecha inicial del intervalo (AAAA-MM-DD)");
                desde = LocalDate.parse(KeyBoard.readString());
                System.out.println("Fecha final del intervalo (AAAA-MM-DD)");
                hasta = LocalDate.parse(KeyBoard.readString());
            } catch (DateTimeParseException e) {
                System.out.println("Formato de fecha inválido.");
                return;
            }
            if (hasta.isBefore(desde)) {
                System.out.println("La fecha final debe ser igual o posterior a la inicial.");
                return;
            }
        }
        mostrarAlquileres(ConsultasAlquileres.filtrar(alquileresRegistrados(), cliente, tipo, desde, hasta));
    }

    private void mostrarAlquileres(List<Alquiler> resultado) {
        if (resultado.isEmpty()) {
            System.out.println("Sin alquileres.");
        }
        resultado.forEach(System.out::println);
    }

    private void mostrarInforme() {
        List<Alquiler> registros = alquileresRegistrados();
        System.out.println("Total de alquileres: " + registros.size());
        ConsultasAlquileres.contarPorTipo(registros).forEach(
                (tipo, cantidad) -> System.out.println(tipo + ": " + cantidad));
    }

    public Cliente identificarCliente(){

        boolean seleccionado = false;
        Cliente cliente = null;

        while (!seleccionado) {
        
            System.out.println("Bienvenido al Gestor de Alquileres");
            // El número mostrado es la posición del cliente en la lista.
            for (int i = 0; i < clientes.size(); i++) {
                Cliente c = clientes.get(i);
                System.out.println(i + " ---> " + c.getNombre() + " - " + c.getDni());
            }
            System.out.println("Identífiquese como cliente con su número de cliente (-1 para salir):");
            int numeroCliente = KeyBoard.readInt();
            if (numeroCliente == -1) {
                return null;
            }
            // Posiciones válidas: de 0 a size() - 1.
            else if (numeroCliente < 0 || numeroCliente >= clientes.size()) {
                System.out.println("identificarCliente:Número de cliente inválido.");
                return null;
            }
            else{
                seleccionado = true;
                cliente = clientes.get(numeroCliente);
            }
        }
        return cliente;
    }

    public Vehiculo seleccionarVehiculo(Cliente cliente){
        boolean seleccionado = false;
        Vehiculo vehiculo = null;

        while (!seleccionado) {
        
            System.out.println("Estimado Sr./Sra. " + cliente.getNombre());
            String tipo = leerTipo();
            if (tipo == null) {
                continue;
            }
            List<Vehiculo> elegibles;

            System.out.println("Vehiculos disponibles");

            System.out.println("Estimado Sr./Sra. " + cliente.getNombre() + "\n seleccione categoría.");
            System.out.println("Introduzca el número correspondiente a la categoría que desea alquilar:");
            System.out.println("1. Normal, 2. Superior, 3. Especial, 4.Cualquiera: ");

            int categoriaVehiculo = KeyBoard.readInt();

            switch (categoriaVehiculo) {
                case 1:
                    System.out.println("Ha seleccionado Categoría Normal.");
                    elegibles = obtenerVehiculos(tipo, Categoria.NORMAL);
                    break;
                case 2:
                    System.out.println("Ha seleccionado Categoría Superior.");
                    elegibles = obtenerVehiculos(tipo, Categoria.SUPERIOR);
                    break;
                case 3:
                    System.out.println("Ha seleccionado Categoría Especial.");
                    elegibles = obtenerVehiculos(tipo, Categoria.ESPECIAL);
                    break;
                case 4:
                    System.out.println("Ha seleccionado cualquier categoría.");
                    elegibles = obtenerVehiculos(tipo);
                    break;
                default:
                    System.out.println("Categoría no válida.");
                    continue;
            }

            if (elegibles.isEmpty()) {
                System.out.println("No hay vehículos del tipo y categoría seleccionados.");
                continue;
            }

            System.out.println("Coches elegibles");

            // El número mostrado es la posición del vehículo en la lista filtrada.
            for(int i = 0; i < elegibles.size(); i++){
                System.out.println(i + " ---> " + elegibles.get(i));
            }


            System.out.println("Introduzca número coche (sólo si está disponible)");
            int seleccion = KeyBoard.readInt();

            // Posiciones válidas: de 0 a size() - 1.
            if (seleccion < 0 || seleccion >= elegibles.size()) {
                System.out.println("Número de vehículo no válido.");
                continue;
            }

            if (!elegibles.get(seleccion).isDisponible()) {
                System.out.println("El vehículo seleccionado no está disponible.");
                continue;
            }

            vehiculo = elegibles.get(seleccion);
            seleccionado = true;
        }
        return vehiculo;
    }

    public void listarAlquileres (){
        System.out.println("Listado de alquileres");
        for (Alquiler alq: alquileres){
            System.out.println(alq);
        }
        System.out.println();
    }

    public void listarVehiculos(){
        System.out.println("Listado de vehículos");
        for (Vehiculo veh: vehiculos){
            System.out.println(veh);
        }
        System.out.println();
    }


    public static void main(String [] args){
        // Primer argumento opcional: ruta del fichero SQLite. Sin argumento se usa alquileres.db
        // en la carpeta desde la que se ejecuta la aplicación.
        Path rutaBaseDatos = Paths.get(args.length > 0 ? args[0] : RUTA_BASE_DATOS_POR_DEFECTO);
        System.out.println("Base de datos SQLite: " + rutaBaseDatos.toAbsolutePath());
        GestorAlquileresApp app = new GestorAlquileresApp(rutaBaseDatos);
        app.menuPrincipal();
    }

}
