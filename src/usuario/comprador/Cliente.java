package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import Persistencia.CentralPersistencia;
import Persistencia.EventoPersistencia;
import Persistencia.GestorFinancieroPersistencia;
import Persistencia.IPersistenciaEvento;
import Persistencia.IPersistenciaTiquete;
import Persistencia.TiquetePersistencia;
import Persistencia.UsuarioPersistencia;
import evento.Evento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import reventa.Contraoferta;
import reventa.LogReventa;
import reventa.Oferta;
import tiquete.Tiquete;
import tiquete.TiqueteDeluxe;
import usuario.Administrador;
import usuario.Usuario; //A

public class Cliente extends Comprador {
	// Funciona el fork?
	public Cliente(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
	}
	
	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("nombre", getNombre());
	    json.put("apellidos", getApellidos());
	    json.put("fechaNacimiento", getFechaNacimiento().toString());
	    json.put("login", getLogin());
	    json.put("password", getPassword());
	    json.put("correo", getCorreo());
	    return json;
	}
	
	public static void main(String[] args) {

	    final String R_USU = "usuarios.json";
	    final String R_EVE = "eventos.json";
	    final String R_TIQ = "tiquetes.json";
	    final String R_SAL = "saldos.json";
	    final String R_TXS = "transacciones.json";

	    // ==========================================
	    // 1. LISTAS EN MEMORIA
	    // ==========================================
	    List<Usuario> USUARIOS = new ArrayList<>();
	    List<Evento>  EVENTOS  = new ArrayList<>();
	    List<Tiquete> TIQUETES = new ArrayList<>();

	    // ==========================================
	    // 2. CARGA DE PERSISTENCIA (USUARIOS)
	    // ==========================================
	 try {
	     // Método REAL de tu persistencia (no recibe parámetros)
	     JSONArray ja = UsuarioPersistencia.cargarUsuarios();

	     USUARIOS.clear();

	     for (int i = 0; i < ja.length(); i++) {
	         JSONObject jo = ja.getJSONObject(i);

	         String nombre    = jo.optString("nombre", "");
	         String apellidos = jo.optString("apellidos", "");

	         LocalDate fechaN = null;
	         if (jo.has("fechaNacimiento")) {
	             try { fechaN = LocalDate.parse(jo.getString("fechaNacimiento")); }
	             catch (Exception e) { fechaN = null; }
	         }

	         String login  = jo.getString("login");
	         String pass   = jo.getString("password");
	         String correo = jo.getString("correo");

	         // Si no hay tipo, asumimos Cliente
	         String tipo = jo.optString("tipo", "Cliente");

	         Usuario u;

	         switch (tipo) {
	             case "Administrador" -> {
	                 u = new Administrador(
	                         nombre, apellidos, fechaN,
	                         login, pass, correo, i, i, i, null
	                 );
	             }

	             case "Organizador" -> {
	                 u = new Organizador(
	                         nombre, apellidos, fechaN,
	                         login, pass, correo
	                 );
	             }

	             default -> {
	                 u = new Cliente(
	                         nombre, apellidos, fechaN,
	                         login, pass, correo
	                 );
	             }
	         }

	         //if (jo.has("id")) u.setIdentificacion(jo.getString("id"));
	         //if (jo.has("identificacion")) u.setIdentificacion(jo.getString("identificacion"));

	         USUARIOS.add(u);
	     }

	 } catch (Exception e) {
	     System.out.println("ERROR cargando usuarios: " + e.getMessage());
	 }


	    // ==========================================
	    // 3. EVENTOS
	    // ==========================================
	    EventoPersistencia pe = null;
	    try {
	        pe = CentralPersistencia.getPersistenciaEvento(CentralPersistencia.JSON);
	        pe.cargarEventos();
	    } catch (Exception e) {
	        System.out.println("ERROR cargando eventos: " + e.getMessage());
	    }

	    // ==========================================
	    // 4. TIQUETES
	    // ==========================================
	    TiquetePersistencia pt = null;
	    try {
	        pt = CentralPersistencia.getPersistenciaTiquete(CentralPersistencia.JSON);
	        TiquetePersistencia.cargarTiquetes();
	    } catch (Exception e) {
	        System.out.println("ERROR cargando tiquetes: " + e.getMessage());
	    }

	    // ==========================================
	    // 5. LOGIN
	    // ==========================================
	    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
	    Cliente yo = null;

	    while (yo == null) {
	        try {
	            System.out.print("Login/correo: ");
	            String user = br.readLine().trim();
	            System.out.print("Password: ");
	            String pass = br.readLine().trim();

	            for (Usuario u : USUARIOS) {
	                if (u instanceof Cliente c) {
	                    boolean match = user.equals(c.getLogin()) || user.equals(c.getCorreo());
	                    if (match && pass.equals(c.getPassword())) {
	                        yo = c;
	                        break;
	                    }
	                }
	            }

	            if (yo == null) System.out.println("Credenciales inválidas.");
	        } catch (Exception e) {
	            System.out.println("Error en entrada.");
	        }
	    }

	    System.out.println("Bienvenido, " + yo.getNombre());

	    // ==========================================
	    // Administrador de soporte para compras
	    // ==========================================
	    Administrador adminSoporte = null;
	    for (Usuario u : USUARIOS)
	        if (u instanceof Administrador a) adminSoporte = a;


	    // ==========================================
	    // 6. MENÚ
	    // ==========================================
	    int op = -1;

	    while (op != 0) {
	        try {
	            System.out.println("\n===== MENU CLIENTE =====");
	            System.out.println("1. Listar eventos");
	            System.out.println("2. Comprar Localidad Básica");
	            System.out.println("3. Comprar Localidad Numerada");
	            System.out.println("4. Comprar Palco");
	            System.out.println("5. Comprar Pase de Temporada");
	            System.out.println("6. Ver mis tiquetes");
	            System.out.println("7. Transferir tiquete por ID");
	            System.out.println("8. Transferir paquete completo");
	            System.out.println("9. Solicitar reembolso por ID");
	            System.out.println("10. Abonar saldo");
	            System.out.println("11. Ver saldo");
	            System.out.println("90. Guardar cambios");
	            System.out.println("0. Salir");
	            System.out.print("> ");
	            op = Integer.parseInt(br.readLine().trim());

	            switch (op) {

	                case 1 -> listarEventos(EVENTOS);

	                case 2 -> comprarBasicaFlow(br, yo, adminSoporte, EVENTOS, TIQUETES);

	                case 3 -> comprarNumeradaFlow(br, yo, adminSoporte, EVENTOS, TIQUETES);

	                case 4 -> comprarPalcoFlow(br, yo, adminSoporte, EVENTOS, TIQUETES);

	                case 5 -> comprarPaseTemporadaFlow(br, yo, adminSoporte, EVENTOS, TIQUETES);

	                case 6 -> verMisTiquetesFlow(yo, TIQUETES);

	                case 7 -> transferirTiquetePorIdFlow(br, yo, USUARIOS, TIQUETES, pt, R_TIQ);

	                case 8 -> transferirPaqueteCompletoPorIdFlow(br, yo, USUARIOS, TIQUETES, pt, R_TIQ);

	                case 9 -> solicitarReembolsoPorIdFlow(br, yo, TIQUETES);

	                case 10 -> abonarSaldoFlow(br, yo, R_SAL);

	                case 11 -> verSaldoFlow(yo, R_SAL);

	                case 90 -> guardarCambios(EVENTOS, TIQUETES, pe, pt, R_EVE, R_TIQ);

	                case 0 -> System.out.println("Saliendo...");
	                default -> System.out.println("Opción inválida.");
	            }

	        } catch (Exception e) {
	            System.out.println("Error: " + e.getMessage());
	        }
	    }
	}

	
	// ================== HELPERS ==================

	private static void listarEventos(List<Evento> eventos) {
	    System.out.println("--- EVENTOS ---");
	    for (Evento e : eventos) {
	        System.out.printf("%s | %s | %s | %d | cupos: %d/%d%n",
	            e.getIdEvento(),
	            e.getTipo(),
	            e.getFecha().toString(),
	            e.getHora(),
	            e.getDisponibles(),
	            e.getTiquetesMax()
	        );
	    }
	}

	// ----------- COMPRAR BÁSICA --------------
	private static void comprarBasicaFlow(BufferedReader br, Comprador yo, Administrador admin,
	                                      List<Evento> EVENTOS, List<Tiquete> TIQUETES) throws Exception {

	    System.out.print("ID evento: ");
	    String idEv = br.readLine().trim();
	    Evento ev = buscarEvento(EVENTOS, idEv);
	    if (ev == null) { System.out.println("No existe ese evento."); return; }

	    System.out.print("ID localidad básica: ");
	    String idLoc = br.readLine().trim();
	    Localidad l = buscarLocalidad(ev, idLoc);
	    if (!(l instanceof LocalidadBasica loc)) { System.out.println("No es LocalidadBasica."); return; }

	    System.out.print("Cantidad: "); int cant = Integer.parseInt(br.readLine().trim());
	    System.out.print("Cuota emisión fija: "); double cuota = Double.parseDouble(br.readLine().trim());
	    System.out.print("Medio pago: "); String mp = br.readLine().trim();

	    Compra c = yo.comprarBasica(admin, ev, loc, cant, cuota, mp);
	    System.out.println("Compra OK. Total: " + c.getMontoTotal());
	    TIQUETES.addAll(c.getTiquetesComprados());
	}

	// ----------- COMPRAR NUMERADA --------------
	private static void comprarNumeradaFlow(BufferedReader br, Comprador yo, Administrador admin,
	                                        List<Evento> EVENTOS, List<Tiquete> TIQUETES) throws Exception {

	    System.out.print("ID evento: ");
	    String idEv = br.readLine().trim();
	    Evento ev = buscarEvento(EVENTOS, idEv);
	    if (ev == null) { System.out.println("Evento no existe."); return; }

	    System.out.print("ID localidad numerada: ");
	    String idLoc = br.readLine().trim();
	    Localidad l = buscarLocalidad(ev, idLoc);
	    if (!(l instanceof LocalidadNumerada loc)) { System.out.println("No es numerada."); return; }

	    System.out.print("Asientos (coma): ");
	    String line = br.readLine();
	    List<String> asientos = new ArrayList<>();
	    if (!line.isBlank())
	        for (String s : line.split(",")) asientos.add(s.trim());

	    System.out.print("Cuota emisión fija: "); double cuota = Double.parseDouble(br.readLine());
	    System.out.print("Medio pago: "); String mp = br.readLine().trim();

	    Compra c = yo.comprarNumerada(admin, ev, loc, asientos, cuota, mp);
	    System.out.println("Compra OK. Total: " + c.getMontoTotal());
	    TIQUETES.addAll(c.getTiquetesComprados());
	}

	// ----------- COMPRAR PALCO --------------
	private static void comprarPalcoFlow(BufferedReader br, Comprador yo, Administrador admin,
	                                     List<Evento> EVENTOS, List<Tiquete> TIQUETES) throws Exception {

	    System.out.print("ID evento: ");
	    String idEv = br.readLine().trim();
	    Evento ev = buscarEvento(EVENTOS, idEv);
	    if (ev == null) { System.out.println("Evento no existe."); return; }

	    System.out.print("ID localidad palco: ");
	    String idLoc = br.readLine().trim();
	    Localidad l = buscarLocalidad(ev, idLoc);
	    if (!(l instanceof LocalidadPalco loc)) { System.out.println("No es Palco."); return; }

	    System.out.print("Número palco: "); int idPalco = Integer.parseInt(br.readLine());
	    System.out.print("Precio paquete: "); double precioPaquete = Double.parseDouble(br.readLine());
	    System.out.print("Cuota emisión fija: "); double cuota = Double.parseDouble(br.readLine());
	    System.out.print("Medio pago: "); String mp = br.readLine().trim();

	    Compra c = yo.comprarPalco(admin, ev, loc, idPalco, precioPaquete, cuota, mp);
	    System.out.println("Compra OK. Total: " + c.getMontoTotal());
	    TIQUETES.addAll(c.getTiquetesComprados());
	}

	// ----------- PASE TEMPORADA --------------
	private static void comprarPaseTemporadaFlow(BufferedReader br, Comprador yo, Administrador admin,
	                                             List<Evento> EVENTOS, List<Tiquete> TIQUETES) throws Exception {

	    System.out.print("IDs eventos (coma): ");
	    List<Evento> seleccion = new ArrayList<>();
	    for (String id : br.readLine().split(",")) {
	        Evento e = buscarEvento(EVENTOS, id.trim());
	        if (e != null) seleccion.add(e);
	    }

	    System.out.print("Cantidades (id=cant coma): ");
	    String line = br.readLine();
	    Map<Evento, Integer> cantidades = new HashMap<>();
	    for (String p : line.split(",")) {
	        String[] kv = p.split("=");
	        if (kv.length == 2) {
	            Evento e = buscarEvento(EVENTOS, kv[0].trim());
	            if (e != null) cantidades.put(e, Integer.parseInt(kv[1].trim()));
	        }
	    }

	    Map<Evento, Localidad> locPorEv = new HashMap<>(); // vacío si tu UML no lo usa

	    System.out.print("Precio paquete: ");
	    double precioPaquete = Double.parseDouble(br.readLine());
	    System.out.print("Cuota emisión fija: ");
	    double cuota = Double.parseDouble(br.readLine());
	    System.out.print("Medio pago: ");
	    String mp = br.readLine();

	    List<Compra> compras = yo.comprarPaseTemporada(admin, seleccion, cantidades, locPorEv, precioPaquete, cuota, mp);
	    double total = 0;
	    for (Compra c : compras) {
	        total += c.getMontoTotal();
	        TIQUETES.addAll(c.getTiquetesComprados());
	    }
	    System.out.println("Pase OK. Total acumulado: " + total);
	}

	// ----------- VER TIQUETES --------------
	private static void verMisTiquetesFlow(Comprador yo, List<Tiquete> TIQUETES) {
	    boolean alguno = false;

	    if (yo.getHistoricoTiquetes() != null && !yo.getHistoricoTiquetes().isEmpty()) {
	        for (Tiquete t : yo.getHistoricoTiquetes()) {
	            System.out.printf("- %s | precio=%.2f%n", t.getIdTiquete(), t.getPrecio());
	            alguno = true;
	        }
	    } else {
	        for (Tiquete t : TIQUETES) {
	            if (t.getPropietarioActual() != null &&
	                    yo.getLogin().equals(t.getPropietarioActual().getLogin())) {
	                System.out.printf("- %s | precio=%.2f%n", t.getIdTiquete(), t.getPrecio());
	                alguno = true;
	            }
	        }
	    }

	    if (!alguno) System.out.println("No tienes tiquetes.");
	}

	// ----------- TRANSFERIR TIQUETE POR ID --------------
	private static void transferirTiquetePorIdFlow(
	        BufferedReader br,
	        Comprador yo,
	        List<Usuario> USUARIOS,
	        List<Tiquete> TIQUETES,
	        TiquetePersistencia pt,
	        String R_TIQ) throws Exception {

	    System.out.print("ID Tiquete: ");
	    String idT = br.readLine();
	    System.out.print("Password: ");
	    String pass = br.readLine();
	    System.out.print("Login receptor: ");
	    String loginR = br.readLine();

	    List<Comprador> compradores = new ArrayList<>();
	    for (Usuario u : USUARIOS) if (u instanceof Comprador c) compradores.add(c);

	    Transferencia tx = yo.transferirTiquetePorId(idT, pass, loginR, compradores, TIQUETES);
	    System.out.println("Transferencia OK.");

	    // Persistencia (si existe)
	    try {
	        pt.transferirPropiedad(R_TIQ, idT, loginR);
	    } catch (Throwable ignore){}
	}

	// ----------- TRANSFERIR PAQUETE COMPLETO --------------
	private static void transferirPaqueteCompletoPorIdFlow(
	        BufferedReader br,
	        Comprador yo,
	        List<Usuario> USUARIOS,
	        List<Tiquete> TIQUETES,
	        TiquetePersistencia pt,
	        String R_TIQ) throws Exception {

	    System.out.print("ID paquete: ");
	    String idP = br.readLine();
	    System.out.print("Password: ");
	    String pass = br.readLine();
	    System.out.print("Login receptor: ");
	    String loginR = br.readLine();

	    List<Comprador> compradores = new ArrayList<>();
	    for (Usuario u : USUARIOS) if (u instanceof Comprador c) compradores.add(c);

	    Transferencia tx = yo.transferirPaqueteCompletoPorId(idP, pass, loginR, compradores, TIQUETES);
	    System.out.println("Paquete transferido.");

	    // Podrías actualizar cada tiquete del paquete si tu dominio lo permite
	}

	// ----------- SOLICITAR REEMBOLSO --------------
	private static void solicitarReembolsoPorIdFlow(BufferedReader br, Comprador yo, List<Tiquete> TIQUETES) throws Exception {
	    System.out.print("ID Tiquete: ");
	    String idT = br.readLine();
	    System.out.print("Motivo: ");
	    String motivo = br.readLine();

	    Reembolso r = yo.solicitarReembolsoPorId(idT, motivo, TIQUETES);
	    System.out.println("Reembolso solicitado.");
	}

	// ----------- ABONAR SALDO --------------
	private static void abonarSaldoFlow(BufferedReader br, Comprador yo, String R_SAL) throws Exception {
	    System.out.print("Monto: ");
	    int monto = Integer.parseInt(br.readLine());
	    yo.abonarSaldo(monto);
	    System.out.println("Nuevo saldo: " + yo.getSaldoVirtual());
	}

	// ----------- VER SALDO --------------
	private static void verSaldoFlow(Comprador yo, String R_SAL) {
	    System.out.println("Saldo actual: " + yo.getSaldoVirtual());
	}

	// ----------- GUARDAR EVENTOS Y TIQUETES --------------
	private static void guardarCambios(List<Evento> EVENTOS, List<Tiquete> TIQUETES,
	                                   EventoPersistencia pe, TiquetePersistencia pt,
	                                   String R_EVE, String R_TIQ) {

	    try { pe.guardarEvento(R_EVE, EVENTOS); }
	    catch (Exception e) { System.out.println("Error guardando eventos: " + e.getMessage()); }

	    try { pt.guardarTiquete(R_TIQ, TIQUETES); }
	    catch (Exception e) { System.out.println("Error guardando tiquetes: " + e.getMessage()); }

	    System.out.println("Cambios guardados.");
	}

	// ----------- BUSCADORES -----------

	private static Evento buscarEvento(List<Evento> evs, String id) {
	    for (Evento e : evs) if (e.getIdEvento().equals(id)) return e;
	    return null;
	}

	private static Localidad buscarLocalidad(Evento ev, String idLoc) {
	    for (Localidad l : ev.getLocalidades())
	        if (l.getIdLocalidad().equals(idLoc)) return l;
	    return null;
	}

	
	
}
