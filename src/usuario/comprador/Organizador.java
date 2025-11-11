package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
//import java.util.HashMap;
import java.util.List;
//import java.util.Map;

import Persistencia.CentralPersistencia;
import evento.Evento;
import evento.GestorEventos;
import evento.venue.Venue;
//import finanzas.EstadosFinanciero;
//import finanzas.GestorFinanciero;

public class Organizador extends Comprador {

	private String idOrganizador;
    private List<Evento> eventosCreados;
    
    private static List<String> idsOrganizadores = new ArrayList<String>();

    public Organizador(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
		
		this.eventosCreados = new ArrayList<Evento>();
		this.idOrganizador = generarIdOrganizador();
		
	}
    
    private String generarIdOrganizador() {
    	String id;
        
        int numero = (int) (Math.random() * 10000000);
        id = String.format("%07d", numero);
        
        while (idsOrganizadores.contains("ORG" + id)) {
        	
            int numeroe = (int) (Math.random() * 10000000);
            id = String.format("%07d", numeroe);
        }
        
        idsOrganizadores.add("ORG" + id);
        return "ORG" + id;
    }
    
    public List<Evento> getEventosCreados() {
        return eventosCreados;
    }
    
    public String getIdentificacion() {
        return idOrganizador;
    }
    public void setIdentificacion(String idOrganizador) {
        this.idOrganizador = idOrganizador;
    }
    
    public static void main(String[] args) {
        CentralPersistencia.cargarTodo();

        Console console = System.console();
        BufferedReader br = (console == null) ? new BufferedReader(new InputStreamReader(System.in)): null;

        System.out.println("=== BOLETAMASTER - CONSOLA ORGANIZADOR ===");
        String login = readLine(console, br, "Usuario: ");
        String pass  = readLine(console, br, "Contraseña: ");

        Organizador org = CentralPersistencia.getUsuarioPersistencia().validarOrganizador(login, pass);

        if (org == null) {
            System.out.println("Credenciales inválidas. Fin del programa.");
            return;
        }

        int opcion = -1;
        while (opcion != 0) {
            System.out.println("""
                \n--- MENÚ ORGANIZADOR ---
                1. Crear evento (borrador)
                2. Asociar localidad básica
                3. Asociar localidad numerada
                4. Publicar evento
                0. Salir
                """);
            opcion = readInt(console, br, "Seleccione una opción: ");

            try {
                switch (opcion) {
                    case 1 -> crearBorrador(org, console, br);
                    case 2 -> asociarBasica(org, console, br);
                    case 3 -> asociarNumerada(org, console, br);
                    case 4 -> publicar(org, console, br);
                    case 0 -> System.out.println("Saliendo...");
                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        CentralPersistencia.guardarTodo();
        System.out.println("Datos guardados. Hasta pronto!");
    }

    // ===== flujos =====
    private static void crearBorrador(Organizador org, Console c, BufferedReader br) throws Exception {
        String tipo = readLine(c, br, "Tipo de evento: ");
        String idEv = readLine(c, br, "ID del evento: ");
        String fecha = readLine(c, br, "Fecha (YYYY-MM-DD): ");
        int hora = readInt(c, br, "Hora (0-23): ");
        //TODO: Se debe escoger un venue aprobado y ya cargado previamente 
        Venue venue = new Venue("Prueba01", "Bogotá", 100, new ArrayList<>());
        GestorEventos.crearBorradorEvento(org, tipo, idEv, venue, LocalDate.parse(fecha), LocalTime.of(hora, hora), 100);
        System.out.println("Evento creado como borrador.");
    }

    private static void asociarBasica(Organizador org, Console c, BufferedReader br) throws Exception {
        String idEv = readLine(c, br, "ID evento: ");
        String idLoc = readLine(c, br, "ID localidad: ");
        double precio = Double.parseDouble(readLine(c, br, "Precio: "));
        int capacidad = readInt(c, br, "Capacidad: ");
        // Busca el evento en tus estructuras (aquí asumimos que lo tienes)
        // Llamado directo según tu API:
        // evento.GestorEventos.asociarLocalidadBasica(idLoc, precio, eventoRef, capacidad);
        System.out.println("(Invoca GestorEventos.asociarLocalidadBasica con el Evento correspondiente)");
    }

    private static void asociarNumerada(Organizador org, Console c, BufferedReader br) throws Exception {
        String idEv = readLine(c, br, "ID evento: ");
        String idLoc = readLine(c, br, "ID localidad: ");
        double precio = Double.parseDouble(readLine(c, br, "Precio: "));
        int capacidad = readInt(c, br, "Capacidad (= cantidad de asientos): ");
        System.out.println("(Construye lista de asientos y llama GestorEventos.asociarLocalidadNumerada)");
    }

    private static void publicar(Organizador org, Console c, BufferedReader br) throws Exception {
        String idEv = readLine(c, br, "ID evento a publicar: ");
        System.out.println("(Obtén el objeto Evento y llama evento.GestorEventos.publicarEvento(evento))");
    }

    // ===== utilidades de entrada =====
    private static String readLine(Console c, BufferedReader br, String prompt) {
        try {
            if (c != null) {
                return c.readLine(prompt);
            } else {
                System.out.print(prompt);
                return br.readLine();
            }
        } catch (Exception e) {
            return "";
        }
    }
    private static int readInt(Console c, BufferedReader br, String prompt) {
        while (true) {
            try {
                String s = readLine(c, br, prompt);
                return Integer.parseInt(s.trim());
            } catch (Exception e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }
    
}
