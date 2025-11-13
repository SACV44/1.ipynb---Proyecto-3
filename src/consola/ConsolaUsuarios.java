//package consola;
//
//import java.io.BufferedReader;
//import java.io.Console;
//import java.io.InputStreamReader;
//import java.time.LocalDate;
//import java.util.HashMap;
//import java.util.Map;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import Persistencia.UsuarioPersistencia;
//import usuario.Administrador;
//import usuario.comprador.Cliente;
//import usuario.comprador.Organizador;
//
//public class ConsolaUsuarios {
//
//    public static void main(String[] args) {
//        Console console = System.console();
//        BufferedReader br = (console == null)
//            ? new BufferedReader(new InputStreamReader(System.in))
//            : null;
//
//        System.out.println("=== BOLETAMASTER - GESTOR DE USUARIOS ===");
//
//        int opcion = -1;
//        while (opcion != 0) {
//            System.out.println("""
//                \n--- MENÚ USUARIOS ---
//                1. Crear Administrador
//                2. Crear Cliente
//                3. Crear Organizador
//                4. Listar todos los usuarios guardados
//                0. Salir
//                """);
//            opcion = readInt(console, br, "Seleccione una opción: ");
//
//            try {
//                switch (opcion) {
//                    case 1 -> crearAdministrador(console, br);
//                    case 2 -> crearCliente(console, br);
//                    case 3 -> crearOrganizador(console, br);
//                    case 4 -> listarUsuarios();
//                    case 0 -> System.out.println("Saliendo...");
//                    default -> System.out.println("Opción inválida.");
//                }
//            } catch (Exception e) {
//                System.out.println("❌ Error: " + e.getMessage());
//            }
//        }
//
//        System.out.println("Fin del programa. Cambios guardados.");
//    }
//
//    // ========== CREACIÓN DE USUARIOS ==========
//    private static void crearAdministrador(Console c, BufferedReader br) throws Exception {
//        String nombre = readLine(c, br, "Nombre: ");
//        String apellidos = readLine(c, br, "Apellidos: ");
//        LocalDate fecha = LocalDate.parse(readLine(c, br, "Fecha nacimiento (YYYY-MM-DD): "));
//        String login = readLine(c, br, "Login: ");
//        String pass = readLine(c, br, "Contraseña: ");
//        String correo = readLine(c, br, "Correo: ");
//
//        double cargoServicio = readDouble(c, br, "Cargo de servicio: ");
//        int maxTiq = readInt(c, br, "Máx. tiquetes por transacción: ");
//        double costoEmision = readDouble(c, br, "Costo de emisión fijo: ");
//
//        // === Sobrecargos personalizados ===
//        System.out.println("\n--- Ingrese los sobrecargos por tipo de evento ---");
//        double pMusical = readDouble(c, br, "Sobrecargo MUSICAL: ");
//        double pCultural = readDouble(c, br, "Sobrecargo CULTURAL: ");
//        double pDeportivo = readDouble(c, br, "Sobrecargo DEPORTIVO: ");
//        double pReligioso = readDouble(c, br, "Sobrecargo RELIGIOSO: ");
//
//        Map<String, Double> sobrecargos = new HashMap<>();
//        sobrecargos.put("musical", pMusical);
//        sobrecargos.put("cultural", pCultural);
//        sobrecargos.put("deportivo", pDeportivo);
//        sobrecargos.put("religioso", pReligioso);
//
//        Administrador admin = new Administrador(nombre, apellidos, fecha, login, pass, correo,
//                cargoServicio, maxTiq, costoEmision, sobrecargos);
//
//        // Set adicional de sobrecargos por tipo (por si el método existe)
//        admin.setSobrecargosPorTipo(admin, pMusical, pCultural, pDeportivo, pReligioso);
//
//        System.out.println("✅ Administrador creado y guardado exitosamente.");
//    }
//
//    private static void crearCliente(Console c, BufferedReader br) throws Exception {
//        String nombre = readLine(c, br, "Nombre: ");
//        String apellidos = readLine(c, br, "Apellidos: ");
//        LocalDate fecha = LocalDate.parse(readLine(c, br, "Fecha nacimiento (YYYY-MM-DD): "));
//        String login = readLine(c, br, "Login: ");
//        String pass = readLine(c, br, "Contraseña: ");
//        String correo = readLine(c, br, "Correo: ");
//
//        new Cliente(nombre, apellidos, fecha, login, pass, correo);
//        System.out.println("✅ Cliente creado y guardado exitosamente.");
//    }
//
//    private static void crearOrganizador(Console c, BufferedReader br) throws Exception {
//        String nombre = readLine(c, br, "Nombre: ");
//        String apellidos = readLine(c, br, "Apellidos: ");
//        LocalDate fecha = LocalDate.parse(readLine(c, br, "Fecha nacimiento (YYYY-MM-DD): "));
//        String login = readLine(c, br, "Login: ");
//        String pass = readLine(c, br, "Contraseña: ");
//        String correo = readLine(c, br, "Correo: ");
//
//        new Organizador(nombre, apellidos, fecha, login, pass, correo);
//        System.out.println("✅ Organizador creado y guardado exitosamente.");
//    }
//
//    // ========== LISTAR USUARIOS GUARDADOS ==========
//    private static void listarUsuarios() {
//        JSONArray usuarios = UsuarioPersistencia.cargarUsuarios();
//        if (usuarios.isEmpty()) {
//            System.out.println("No hay usuarios guardados.");
//            return;
//        }
//        System.out.println("=== USUARIOS GUARDADOS ===");
//        for (int i = 0; i < usuarios.length(); i++) {
//            JSONObject u = usuarios.getJSONObject(i);
//            System.out.printf("%d. [%s] %s %s (%s) - login: %s%n",
//                    i + 1,
//                    u.optString("tipo", "Desconocido"),
//                    u.getString("nombre"),
//                    u.getString("apellidos"),
//                    u.getString("correo"),
//                    u.getString("login"));
//        }
//    }
//
//    // ========== UTILIDADES DE ENTRADA ==========
//    private static String readLine(Console c, BufferedReader br, String prompt) {
//        try {
//            if (c != null) return c.readLine(prompt);
//            System.out.print(prompt);
//            return br.readLine();
//        } catch (Exception e) {
//            return "";
//        }
//    }
//
//    private static int readInt(Console c, BufferedReader br, String prompt) {
//        while (true) {
//            try {
//                return Integer.parseInt(readLine(c, br, prompt).trim());
//            } catch (Exception e) {
//                System.out.println("Ingrese un número válido.");
//            }
//        }
//    }
//
//    private static double readDouble(Console c, BufferedReader br, String prompt) {
//        while (true) {
//            try {
//                return Double.parseDouble(readLine(c, br, prompt).trim());
//            } catch (Exception e) {
//                System.out.println("Ingrese un número decimal válido.");
//            }
//        }
//    }
//}
