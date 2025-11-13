//package consola;
////c
//import java.io.IOException;
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.*;
//
//import Persistencia.*;
//import evento.*;
//import evento.venue.*;
//import tiquete.*;
//import usuario.*;
//import usuario.comprador.*;
//
//public class ConsolaPersistencia {
//
//    private static final Scanner sc = new Scanner(System.in);
//    private static final List<Usuario> usuarios = new ArrayList<>();
//    private static final List<Evento> eventos = new ArrayList<>();
//    private static final List<Tiquete> tiquetes = new ArrayList<>();
//
//    private static final UsuarioPersistencia usuarioPersistencia = new UsuarioPersistencia();
//    private static final EventoPersistencia eventoPersistencia = new EventoPersistencia();
//    private static final TiquetePersistencia tiquetePersistencia = new TiquetePersistencia();
//
//    public static void main(String[] args) {
//        System.out.println("Bienvenido a BoletaMaster");
//        boolean salir = false;
//
//        while (!salir) {
//            System.out.println("\n======================");
//            System.out.println("Seleccione una opción:");
//            System.out.println("1️  Crear evento");
//            System.out.println("2️  Crear tiquete");
//            System.out.println("3️  Crear usuario");
//            System.out.println("4️  Ver resumen");
//            System.out.println("5️  Guardar todo");
//            System.out.println("6️  Cargar todo");
//            System.out.println("0️  Salir");
//            System.out.print("> ");
//            String opcion = sc.nextLine();
//
//            try {
//                switch (opcion) {
//                    case "1" -> crearEvento();
//                    case "2" -> crearTiquete();
//                    case "3" -> crearUsuario();
//                    case "4" -> verResumen();
//                    case "5" -> guardarTodo();
//                    case "6" -> cargarTodo();
//                    case "0" -> salir = true;
//                    default -> System.out.println(" Opción inválida.");
//                }
//            } catch (Exception e) {
//                System.out.println(" Error: " + e.getMessage());
//            }
//        }
//
//        System.out.println(" Saliendo del sistema. ¡Hasta luego!");
//    }
//
//    private static void crearEvento() throws Exception {
//        System.out.println("\n🗓️ Crear nuevo evento");
//        System.out.print("Tipo de evento: ");
//        String tipo = sc.nextLine();
//
//        System.out.print("Fecha (YYYY-MM-DD): ");
//        LocalDate fecha = LocalDate.parse(sc.nextLine());
//
//        System.out.print("Hora (HH:MM): ");
//        LocalTime hora = LocalTime.parse(sc.nextLine());
//
//        System.out.print("ID del evento: ");
//        String idEvento = sc.nextLine();
//
//        System.out.print("Dirección del venue: ");
//        String direccion = sc.nextLine();
//
//        System.out.print("Capacidad máxima: ");
//        int capacidad = Integer.parseInt(sc.nextLine());
//
//        Venue venue = new Venue("VEN-" + idEvento, direccion, capacidad, new ArrayList<>());
//        Organizador org = obtenerOrganizador();
//
//        Evento evento = new Evento(tipo, fecha, hora, idEvento, venue, org, capacidad);
//        eventos.add(evento);
//        System.out.println(" Evento creado con éxito.");
//    }
//
//    private static void crearTiquete() throws Exception {
//        if (eventos.isEmpty()) {
//            System.out.println(" No hay eventos disponibles. Crea uno primero.");
//            return;
//        }
//
//        Evento evento = eventos.get(0); //cambiar para que sea el evento deseado, no el primero
//        System.out.println("\n Crear tiquete para el evento: " + evento.getIdEvento());
//        System.out.print("Tipo de tiquete (simple/numerado): ");
//        String tipo = sc.nextLine();
//
//        System.out.print("Precio: ");
//        double precio = Double.parseDouble(sc.nextLine());
//
//        String idTiquete = "TIK-" + (tiquetes.size() + 1);
//
//        if (tipo.equalsIgnoreCase("numerado")) {
//            System.out.print("ID del asiento: ");
//            String asiento = sc.nextLine();
//            TiqueteNumerado t = new TiqueteNumerado(idTiquete, precio, evento.getFecha(), evento.getHora(), evento, null, asiento);
//            tiquetes.add(t);
//        } else {
//            TiqueteSimple t = new TiqueteSimple(idTiquete, precio, evento.getFecha(), evento.getHora(), evento, null);
//            tiquetes.add(t);
//        }
//
//        System.out.println(" Tiquete creado correctamente.");
//    }
//
//    private static void crearUsuario() {
//        System.out.println("\n Crear nuevo usuario");
//        System.out.print("Tipo (admin/organizador/cliente): ");
//        String tipo = sc.nextLine();
//
//        System.out.print("Nombre: ");
//        String nombre = sc.nextLine();
//        System.out.print("Apellidos: ");
//        String apellidos = sc.nextLine();
//        LocalDate fecha = LocalDate.of(2000, 1, 1);
//        System.out.print("Login: ");
//        String login = sc.nextLine();
//        System.out.print("Password: ");
//        String password = sc.nextLine();
//        System.out.print("Correo: ");
//        String correo = sc.nextLine();
//
//        try {
//            Usuario u;
//            switch (tipo.toLowerCase()) {
//                case "admin" -> u = new Administrador(
//                        nombre, apellidos, fecha, login, password, correo,
//                        0.1, 5, 2000,
//                        new HashMap<>()
//                );
//                case "organizador" -> u = new Organizador(nombre, apellidos, fecha, login, password, correo);
//                default -> u = new Cliente(nombre, apellidos, fecha, login, password, correo);
//            }
//
//            usuarios.add(u);
//            System.out.println(" Usuario creado correctamente.");
//
//        } catch (Exception e) {
//            System.out.println(" Error al crear usuario: " + e.getMessage());
//        }
//    }
//
//    private static void verResumen() {
//        System.out.println(" RESUMEN ");
//        System.out.println("Usuarios: " + usuarios.size());
//        System.out.println("Eventos: " + eventos.size());
//        System.out.println("Tiquetes: " + tiquetes.size());
//    }
//
//    private static void guardarTodo() {
//        try {
//            usuarioPersistencia.salvar("usuarios.json", usuarios);
//            eventoPersistencia.salvar("eventos.json", eventos);
//            tiquetePersistencia.salvar("tiquetes.json", tiquetes);
//            System.out.println(" Todo guardado correctamente.");
//        } catch (IOException e) {
//            System.out.println(" Error al guardar: " + e.getMessage());
//        }
//    }
//
//    private static void cargarTodo() {
//        try {
//            usuarioPersistencia.cargar("usuarios.json", usuarios);
//            eventoPersistencia.cargar("eventos.json", eventos);
//            tiquetePersistencia.cargar("tiquetes.json", tiquetes);
//            System.out.println(" Archivos cargados correctamente.");
//        } catch (Exception e) {
//            System.out.println(" Error al cargar: " + e.getMessage());
//        }
//    }
//
//    private static Organizador obtenerOrganizador() {
//        for (Usuario u : usuarios) {
//            if (u instanceof Organizador o) return o;
//        }
//        System.out.println(" No hay organizadores. Se creará uno por defecto.");
//        try {
//            Organizador o = new Organizador("Org", "Default", LocalDate.now(), "org", "123", "org@gmail.com");
//            usuarios.add(o);
//            return o;
//        } catch (Exception e) {
//            System.out.println("No se pudo crear organizador por defecto: " + e.getMessage());
//            return null;
//        }
//    }
//}
