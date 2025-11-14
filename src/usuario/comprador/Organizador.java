package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
//import java.util.HashMap;
import java.util.List;
import java.util.Map;
//import java.util.Map;
import java.util.Scanner;

import org.json.JSONArray;
import org.json.JSONObject;

import Persistencia.CentralPersistencia;
import Persistencia.GestorFinancieroPersistencia;
import Persistencia.IPersistenciaEvento;
import Persistencia.IPersistenciaUsuario;
import evento.Evento;
import evento.GestorEventos;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import evento.venue.Venue;
import finanzas.GestorFinanciero;
import finanzas.VisualizadorFinanzas;
import usuario.Usuario;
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
    

	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("idOrganizador", idOrganizador);
	    json.put("nombre", getNombre());
	    json.put("apellidos", getApellidos());
	    json.put("fechaNacimiento", getFechaNacimiento().toString());
	    json.put("login", getLogin());
	    json.put("password", getPassword());
	    json.put("correo", getCorreo());
	    JSONArray ev = new JSONArray();
	    for (Evento e : eventosCreados) ev.put(e.getIdEvento());
	    json.put("eventosCreadosIds", ev);
	    return json;
	}
    
	//consola de aqui para abajoo:

public static void main(String[] args) {
	try {
		ejecutarConsolaOrganizador();
	} catch (Exception e) {
		e.printStackTrace();
	}
}

private static void ejecutarConsolaOrganizador() throws Exception {

	BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

	final String R_USUARIOS  = "usuarios.json";
	final String R_EVENTOS   = "eventos.json";
	final String R_FINANZAS  = "listadoFinanciero.json";


	List<Usuario> usuarios = new ArrayList<>();
	List<Evento> eventos   = new ArrayList<>();

	IPersistenciaUsuario pUsu = CentralPersistencia.getPersistenciaUsuario(CentralPersistencia.JSON);
	IPersistenciaEvento  pEv  = CentralPersistencia.getPersistenciaEvento(CentralPersistencia.JSON);

	pUsu.cargar(R_USUARIOS, usuarios);
	pEv.cargar(R_EVENTOS, eventos);

	// Cargar listado financiero si existe
	if (GestorFinancieroPersistencia.existeArchivo(R_FINANZAS)) {
	    GestorFinancieroPersistencia.cargarEstadosFinancieros(R_FINANZAS);
	}


	System.out.println("\n===== Boletamaster - ORGANIZADOR =====");

	Organizador org = loginOrganizador(br, usuarios);
	if (org == null) {
		System.out.println("Credenciales incorrectas.");
		return;
	}

	boolean salir = false;
	while (!salir) {

		System.out.println("\n============= MENÚ ORGANIZADOR =============");
		System.out.println("1. Crear borrador de evento");
		System.out.println("2. Proponer Venue");
		System.out.println("3. Asociar Localidad BASICA");
		System.out.println("4. Asociar Localidad NUMERADA");
		System.out.println("5. Asociar Localidad PALCO");
		System.out.println("6. Publicar evento");
		System.out.println("7. Ver mis eventos creados");
		System.out.println("8. Ver mis finanzas");
		System.out.println("9. Guardar y salir");
		System.out.print("Opción: ");

		int op;
		try { op = Integer.parseInt(br.readLine()); }
		catch (Exception e) { System.out.println("Número inválido."); continue; }

		switch (op) {

		case 1 -> crearEventoBorrador(br, org, eventos);
		case 2 -> proponerVenue(br, org);
		case 3 -> asociarLocalidadBasica(br, org, eventos);
		case 4 -> asociarLocalidadNumerada(br, org, eventos);
		case 5 -> asociarLocalidadPalco(br, org, eventos);
		case 6 -> publicarEvento(br, org, eventos);
		case 7 -> mostrarEventosOrganizador(org, eventos);
		case 8 -> verFinanzasOrganizador(br, org);
		case 9 -> {
		    pEv.salvar(R_EVENTOS, eventos);
		    pUsu.salvar(R_USUARIOS, usuarios);
		    GestorFinancieroPersistencia.guardarEstadosFinancieros(R_FINANZAS);
		    System.out.println("Datos guardados. Saliendo...");
		    salir = true;
		}

		default -> System.out.println("Opción inválida.");
		}
	}
	}


// para logearsee:

private static Organizador loginOrganizador(BufferedReader br,
                          List<Usuario> usuarios) throws Exception {
	System.out.print("Login: ");
	String login = br.readLine();
	System.out.print("Password: ");
	String pass = br.readLine();

	for (Usuario u : usuarios) {
		if (u instanceof Organizador o) {
			if (o.getLogin().equals(login) && o.getPassword().equals(pass)) {
				return o;
			}
		}
	}
	return null;
	}



private static void crearEventoBorrador(BufferedReader br,
                      Organizador org,
                      List<Evento> eventos) throws Exception {
	
	System.out.print("Tipo de evento: ");
	String tipo = br.readLine();
	
	System.out.print("ID del evento: ");
	String idEvento = br.readLine();
	
	System.out.print("Fecha (AAAA-MM-DD): ");
	LocalDate fecha = LocalDate.parse(br.readLine());
	
	System.out.print("Hora (HH): ");
	int hora = Integer.parseInt(br.readLine());
	
	System.out.print("Id Venue: ");
	String idVenue = br.readLine();
	
	System.out.print("Dirección Venue: ");
	String dir = br.readLine();
	
	System.out.print("Capacidad Venue: ");
	int capacidad = Integer.parseInt(br.readLine());
	
	List<String> restricciones = new ArrayList<>();
	System.out.println("Ingrese restricciones una por una (enter para terminar):");
	while (true) {
	System.out.print("- ");
	String r = br.readLine().trim();
	if (r.isEmpty()) break;
	restricciones.add(r);
	}
	
	Venue v = new Venue(idVenue, dir, capacidad, restricciones);
	v.addPropuestaVenue();
	v.cambiarEstadoAprobado();
	
	String res = GestorEventos.crearBorradorEvento(
	org, tipo, idEvento, v, fecha, LocalTime.of(hora, 0), capacidad);
	System.out.println(res);
	
	Evento e = buscarEvento(eventos, idEvento);
	if (e != null) org.getEventosCreados().add(e);
	}


private static void proponerVenue(BufferedReader br, Organizador org) throws Exception {
	
	System.out.print("ID Venue: ");
	String idV = br.readLine();
	
	System.out.print("Dirección: ");
	String dir = br.readLine();
	
	System.out.print("Capacidad: ");
	int cap = Integer.parseInt(br.readLine());
	
	List<String> rs = new ArrayList<>();
	System.out.println("Restricciones (enter para terminar): ");
	while (true) {
	System.out.print("- ");
	String r = br.readLine();
	if (r.isEmpty()) break;
	rs.add(r);
	}
	
	String res = GestorEventos.proponerVenue(org, idV, dir, cap, rs);
	System.out.println(res);
	}



private static void asociarLocalidadBasica(BufferedReader br,
                         Organizador org,
                         List<Evento> eventos) throws Exception {

	Evento e = seleccionarEventoPropio(br, org, eventos);
	if (e == null) return;
	
	System.out.print("ID Localidad: ");
	String id = br.readLine();
	
	System.out.print("Precio: ");
	double precio = Double.parseDouble(br.readLine());
	
	System.out.print("Capacidad: ");
	int capacidad = Integer.parseInt(br.readLine());
	
	String res = GestorEventos.asociarLocalidadBasica(id, precio, e, capacidad);
	System.out.println(res);
	}



private static void asociarLocalidadNumerada(BufferedReader br,
                           Organizador org,
                           List<Evento> eventos) throws Exception {

	Evento e = seleccionarEventoPropio(br, org, eventos);
	if (e == null) return;

	System.out.print("ID Localidad: ");
	String id = br.readLine();
	
	System.out.print("Precio: ");
	double precio = Double.parseDouble(br.readLine());
	
	System.out.println("Asientos (A1,A2,A3): ");
	String[] arr = br.readLine().split(",");
	List<String> asientos = new ArrayList<>();
	for (String s : arr) asientos.add(s.trim());
	
	System.out.print("Capacidad: ");
	int cap = Integer.parseInt(br.readLine());
	
	String res = GestorEventos.asociarLocalidadNumerada(id, precio, e, asientos, cap);
	System.out.println(res);
	}



private static void asociarLocalidadPalco(BufferedReader br,
                        Organizador org,
                        List<Evento> eventos) throws Exception {
	
	Evento e = seleccionarEventoPropio(br, org, eventos);
	if (e == null) return;
	
	System.out.print("ID Localidad: ");
	String id = br.readLine();
	
	System.out.print("Precio: ");
	double precio = Double.parseDouble(br.readLine());
	
	System.out.print("Capacidad: ");
	int capacidad = Integer.parseInt(br.readLine());
	
	System.out.print("Cantidad de palcos: ");
	int cantPalcos = Integer.parseInt(br.readLine());
	
	System.out.print("Tiquetes por palco: ");
	int tXP = Integer.parseInt(br.readLine());
	
	Map<Integer,Integer> mapa = new HashMap<>();
	for (int i = 1; i <= cantPalcos; i++) mapa.put(i, tXP);
	
	String res = GestorEventos.asociarLocalidadPalco(id, precio, e, capacidad, cantPalcos, tXP, mapa);
	System.out.println(res);
}


private static void publicarEvento(BufferedReader br,
                 Organizador org,
                 List<Evento> eventos) throws Exception {
	
	Evento e = seleccionarEventoPropio(br, org, eventos);
	if (e == null) return;
	
	String res = GestorEventos.publicarEvento(e);
	System.out.println(res);
}

//parte de finanazas del organizador

private static void verFinanzasOrganizador(BufferedReader br,
                         Organizador org) throws Exception {
	
	VisualizadorFinanzas vf = new VisualizadorFinanzas();
	boolean volver = false;
	
	while (!volver) {
	System.out.println("\n====== MIS FINANZAS (ORGANIZADOR) ======");
	System.out.println("1. Ganancia GLOBAL");
	System.out.println("2. Ganancia por CONCIERTO");
	System.out.println("3. Ganancia por CONCIERTO Y LOCALIDAD");
	System.out.println("4. Volver");
	System.out.print("Opción: ");
	
	int op = Integer.parseInt(br.readLine());
	
	switch (op) {
	case 1 -> {
	double g = vf.finanzasFiltradoOrganizadorPorGlobal(org.getLogin());
	System.out.println("Ganancia global:  " + g);
	}
	case 2 -> {
	System.out.print("ID del evento: ");
	String idEv = br.readLine();
	double g = vf.finanzasFiltradoOrganizadorPorConcierto(idEv, org.getLogin());
	System.out.println("Ganancia para " + idEv + ": " + g);
	}
	
	case 3 -> {
        System.out.print("ID del evento: ");
        String idEv = br.readLine();
        System.out.print("ID de la localidad: ");
        String idLoc = br.readLine();
        double g = vf.finanzasFiltradoOrganizadorPorConciertoYLocalidad(idEv, idLoc, org.getLogin());
        System.out.println("Ganancia para el evento " + idEv + " en la localidad " + idLoc +  ": " + g); 
        }
	case 4 -> volver = true;
	default -> System.out.println("Opción inválida.");
	}
	}
}

private static Evento buscarEvento(List<Evento> eventos, String id) {
	for (Evento e : eventos) if (e.getIdEvento().equals(id)) return e;
	return null;
}

private static Evento seleccionarEventoPropio(BufferedReader br,
                            Organizador org,
                            List<Evento> eventos) throws Exception {
	
	List<Evento> propios = new ArrayList<>();
	for (Evento e : eventos)
	if (e.getOrganizadorAsignado().getLogin().equals(org.getLogin()))
	propios.add(e);
	
	if (propios.isEmpty()) {
	System.out.println("No tienes eventos creados.");
	return null;
	}
	
	System.out.println("\nTus eventos:");
	for (int i = 0; i < propios.size(); i++) {
	Evento e = propios.get(i);
	System.out.printf("%d) %s | %s%n", i+1, e.getIdEvento(), e.getEstado());
	}
	
	System.out.print("Selecciona: ");
	int sel = Integer.parseInt(br.readLine()) - 1;
	
	if (sel < 0 || sel >= propios.size()) {
	System.out.println("Índice inválido.");
	return null;
	}
	//kk
	return propios.get(sel);
}

private static void mostrarEventosOrganizador(Organizador org, List<Evento> eventos) {
	
	System.out.println("\n==== MIS EVENTOS ====");
	for (Evento e : eventos) {
	if (e.getOrganizadorAsignado().getLogin().equals(org.getLogin())) {
	System.out.printf("- %s | %s | %s%n",
	  e.getIdEvento(),
	  e.getTipo(),
	  e.getEstado());
			}
		}
	}
}