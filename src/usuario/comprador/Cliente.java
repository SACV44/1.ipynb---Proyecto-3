package usuario.comprador;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Console;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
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
import Persistencia.IPersistenciaUsuario;
import Persistencia.TiquetePersistencia;
import Persistencia.UsuarioPersistencia;
import evento.Evento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import finanzas.GestorFinanciero;
import reventa.Contraoferta;
import reventa.LogReventa;
import reventa.Oferta;
import tiquete.EmisorTiquetes;
import tiquete.Tiquete;
import tiquete.TiqueteDeluxe;
import tiquete.TiqueteSimple;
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
	
	// =====================================================================
	// ======================   CONSOLA CLIENTE   ===========================
	// =====================================================================

	public static void main(String[] args) {
	    try {
	        ejecutarConsolaCliente();
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	private static void ejecutarConsolaCliente() throws Exception {

	    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

	    // Rutas de archivos
	    final String R_USUARIOS = "usuarios.json";
	    final String R_EVENTOS  = "eventos.json";
	    final String R_TIQUETES = "tiquetes.json";

	    // Listas en memoria
	    List<Usuario> usuarios = new ArrayList<>();
	    List<Evento> eventos   = new ArrayList<>();
	    List<Tiquete> tiquetes = new ArrayList<>();

	    // Persistencias
	    IPersistenciaUsuario pUsu   = CentralPersistencia.getPersistenciaUsuario(CentralPersistencia.JSON);
	    IPersistenciaEvento  pEv    = CentralPersistencia.getPersistenciaEvento(CentralPersistencia.JSON);
	    IPersistenciaTiquete pTiq   = CentralPersistencia.getPersistenciaTiquete(CentralPersistencia.JSON);

	    // Carga inicial
	    pUsu.cargar(R_USUARIOS, usuarios);
	    pEv.cargar(R_EVENTOS, eventos);
	    pTiq.cargar(R_TIQUETES, tiquetes);

	    System.out.println("===== BOLETAMASTER – CONSOLA CLIENTE =====");

	    // Login
	    Cliente cliente = login(br, usuarios);
	    if (cliente == null) {
	        System.out.println("Credenciales inválidas. Saliendo...");
	        return;
	    }

	    boolean salir = false;
	    while (!salir) {

	        System.out.println("\n===============================");
	        System.out.println(" Cliente: " + cliente.getNombre());
	        System.out.println("===============================");
	        System.out.println("1. Ver saldo");
	        System.out.println("2. Abonar saldo");
	        System.out.println("3. Ver eventos disponibles");
	        System.out.println("4. Comprar tiquete simple");
	        System.out.println("5. Ver mis tiquetes");
	        System.out.println("6. Transferir tiquete");
	        System.out.println("7. Solicitar reembolso");
	        System.out.println("8. Guardar y salir");
	        System.out.print("Opción: ");

	        int op;
	        try {
	            op = Integer.parseInt(br.readLine());
	        } catch (NumberFormatException e) {
	            System.out.println("Debe ingresar un número.");
	            continue;
	        }

	        switch (op) {
	            case 1 -> mostrarSaldo(cliente);
	            case 2 -> {
	                abonarSaldo(br, cliente, usuarios, pUsu, R_USUARIOS);
	            }
	            case 3 -> mostrarEventos(eventos);
	            case 4 -> {
	                comprarTiqueteSimple(br, cliente, usuarios, eventos, tiquetes,
	                                     pUsu, pTiq, R_USUARIOS, R_TIQUETES);
	            }
	            case 5 -> mostrarMisTiquetes(cliente, tiquetes);
	            case 6 -> {
	                transferirTiquete(br, cliente, usuarios, tiquetes, pTiq, R_TIQUETES);
	            }
	            case 7 -> {
	                solicitarReembolso(br, cliente, tiquetes, pTiq, R_TIQUETES);
	            }
	            case 8 -> {
	                // Guardar estado final
	                pUsu.salvar(R_USUARIOS, usuarios);
	                pTiq.salvar(R_TIQUETES, tiquetes);
	                System.out.println("Datos guardados. Hasta luego.");
	                salir = true;
	            }
	            default -> System.out.println("Opción inválida.");
	        }
	    }
	}

	// LOGIN 

	private static Cliente login(BufferedReader br, List<Usuario> usuarios) throws IOException {

	    System.out.print("Login: ");
	    String login = br.readLine();

	    System.out.print("Password: ");
	    String pwd = br.readLine();

	    for (Usuario u : usuarios) {
	        if (u instanceof Cliente c) {
	            if (c.getLogin().equals(login) && c.getPassword().equals(pwd)) {
	                return c;
	            }
	        }
	    }
	    return null;
	}

	// SALDO 

	private static void mostrarSaldo(Cliente cliente) {
	    System.out.println("Saldo actual: " + cliente.getSaldoVirtual() + " COP");
	}

	private static void abonarSaldo(BufferedReader br,
	                                Cliente cliente,
	                                List<Usuario> usuarios,
	                                IPersistenciaUsuario pUsu,
	                                String rutaUsuarios) throws Exception {

	    System.out.print("Monto a abonar: ");
	    int monto;
	    try {
	        monto = Integer.parseInt(br.readLine());
	    } catch (NumberFormatException e) {
	        System.out.println("Monto inválido.");
	        return;
	    }

	    if (monto <= 0) {
	        System.out.println("El monto debe ser positivo.");
	        return;
	    }

	    cliente.abonarSaldo(monto);
	    System.out.println("Nuevo saldo: " + cliente.getSaldoVirtual());

	    pUsu.salvar(rutaUsuarios, usuarios);
	}

	// EVENTOS 

	private static void mostrarEventos(List<Evento> eventos) {

	    if (eventos.isEmpty()) {
	        System.out.println("No hay eventos registrados.");
	        return;
	    }

	    System.out.println("\n===== EVENTOS DISPONIBLES =====");
	    for (int i = 0; i < eventos.size(); i++) {
	        Evento e = eventos.get(i);
	        System.out.printf("%d) %s - %s - %s%n",
	                i + 1,
	                e.getIdEvento(),
	                e.getTipo(),
	                e.getFecha());
	    }
	}

	private static void mostrarLocalidades(Evento e) {

	    System.out.println("\nLocalidades de evento " + e.getIdEvento() + ":");
	    for (Localidad l : e.getLocalidades()) {
	        System.out.printf("- %s | precio: %.2f%n",
	                l.getIdLocalidad(), l.getPrecio());
	    }
	}

	private static Localidad buscarLocalidadPorId(Evento e, String idLocalidad) {
	    for (Localidad l : e.getLocalidades()) {
	        if (l.getIdLocalidad().equals(idLocalidad)) {
	            return l;
	        }
	    }
	    return null;
	}

	//  COMPRA

	private static void comprarTiqueteSimple(BufferedReader br,
	                                         Cliente cliente,
	                                         List<Usuario> usuarios,
	                                         List<Evento> eventos,
	                                         List<Tiquete> tiquetes,
	                                         IPersistenciaUsuario pUsu,
	                                         IPersistenciaTiquete pTiq,
	                                         String rutaUsuarios,
	                                         String rutaTiquetes) throws Exception {

	    if (eventos.isEmpty()) {
	        System.out.println("No hay eventos disponibles.");
	        return;
	    }

	    mostrarEventos(eventos);
	    System.out.print("Seleccione número de evento: ");
	    int idxEvento;
	    try {
	        idxEvento = Integer.parseInt(br.readLine()) - 1;
	    } catch (NumberFormatException e) {
	        System.out.println("Opción inválida.");
	        return;
	    }

	    if (idxEvento < 0 || idxEvento >= eventos.size()) {
	        System.out.println("Evento inválido.");
	        return;
	    }

	    Evento e = eventos.get(idxEvento);
	    mostrarLocalidades(e);

	    System.out.print("ID de localidad: ");
	    String idLoc = br.readLine();

	    Localidad l = buscarLocalidadPorId(e, idLoc);
	    if (l == null) {
	        System.out.println("Localidad inválida.");
	        return;
	    }

	    double precio = l.getPrecio();
	    if (cliente.getSaldoVirtual() < precio) {
	        System.out.println("Saldo insuficiente.");
	        return;
	    }

	    // Emitir tiquete simple con EmisorTiquetes
	    TiqueteSimple tiq = (TiqueteSimple) EmisorTiquetes.generarTiqueteSimple(e, l, 1);

	    // Registrar compra
	    LocalDate hoy = LocalDate.now();
	    LocalTime ahora = LocalTime.now();

	    Compra compra = new Compra();
	    GestorFinanciero.registrarCompra(compra);

	    // Descontar saldo
	    int montoEntero = (int) Math.round(precio);
	    cliente.abonarSaldo(-montoEntero);

	    // Agregar a la lista de tiquetes en memoria
	    tiquetes.add(tiq);

	    System.out.println("Compra exitosa. ID tiquete: " + tiq.getIdTiquete());
	    System.out.println("Saldo restante: " + cliente.getSaldoVirtual());

	    // Guardar cambios
	    pUsu.salvar(rutaUsuarios, usuarios);
	    pTiq.salvar(rutaTiquetes, tiquetes);
	}

	//  MIS TIQUETES 

	private static void mostrarMisTiquetes(Cliente cliente, List<Tiquete> tiquetes) {

	    System.out.println("\n===== MIS TIQUETES =====");
	    boolean alguno = false;

	    for (Tiquete t : tiquetes) {
	        if (t.getPropietarioActual() != null &&
	            t.getPropietarioActual().getLogin().equals(cliente.getLogin())) {

	            alguno = true;
	            System.out.printf("- %s | precio: %.2f | estado: %s%n",
	                    t.getIdTiquete(), t.getPrecio(), t.getEstado());
	        }
	    }

	    if (!alguno) {
	        System.out.println("No tienes tiquetes.");
	    }
	}

	private static Tiquete buscarTiquetePropio(Cliente cliente,
	                                           List<Tiquete> tiquetes,
	                                           String idTiquete) {

	    for (Tiquete t : tiquetes) {
	        if (t.getIdTiquete().equals(idTiquete) &&
	            t.getPropietarioActual() != null &&
	            t.getPropietarioActual().getLogin().equals(cliente.getLogin())) {
	            return t;
	        }
	    }
	    return null;
	}

	// TRANSFERENCIA

	private static void transferirTiquete(BufferedReader br,
	                                      Cliente cliente,
	                                      List<Usuario> usuarios,
	                                      List<Tiquete> tiquetes,
	                                      IPersistenciaTiquete pTiq,
	                                      String rutaTiquetes) throws Exception {

	    mostrarMisTiquetes(cliente, tiquetes);

	    System.out.print("ID del tiquete a transferir: ");
	    String idT = br.readLine();

	    Tiquete t = buscarTiquetePropio(cliente, tiquetes, idT);
	    if (t == null) {
	        System.out.println("No tienes un tiquete con ese ID.");
	        return;
	    }

	    System.out.print("Login del destinatario: ");
	    String loginDest = br.readLine();

	    Usuario uDest = buscarUsuario(usuarios, loginDest);
	    if (!(uDest instanceof Comprador)) {
	        System.out.println("El destinatario debe ser un Comprador válido.");
	        return;
	    }
	    Comprador dest = (Comprador) uDest;

	    LocalDate hoy = LocalDate.now();
	    LocalTime ahora = LocalTime.now();

	    // Crear transferencia
	    Transferencia tr = new Transferencia();
	    GestorFinanciero.registrarTransferencia(tr);

	    // Cambiar propietario del tiquete
	    t.setPropietarioActual(dest);

	    System.out.println("Tiquete " + t.getIdTiquete() + " transferido a " + dest.getLogin());

	    // Guardar cambios en tiquetes
	    pTiq.salvar(rutaTiquetes, tiquetes);
	}

	private static Usuario buscarUsuario(List<Usuario> usuarios, String login) {
	    for (Usuario u : usuarios) {
	        if (u.getLogin().equals(login)) {
	            return u;
	        }
	    }
	    return null;
	}

	//  REEMBOLSO

	private static void solicitarReembolso(BufferedReader br,
	                                       Cliente cliente,
	                                       List<Tiquete> tiquetes,
	                                       IPersistenciaTiquete pTiq,
	                                       String rutaTiquetes) throws Exception {

	    mostrarMisTiquetes(cliente, tiquetes);

	    System.out.print("ID del tiquete a devolver: ");
	    String id = br.readLine();

	    Tiquete t = buscarTiquetePropio(cliente, tiquetes, id);
	    if (t == null) {
	        System.out.println("No tienes ese tiquete.");
	        return;
	    }

	    LocalDate hoy = LocalDate.now();
	    LocalTime ahora = LocalTime.now();

	    // Crear reembolso
	    Reembolso r = new Reembolso();
	    GestorFinanciero.registrarReembolso(r);

	    // Devolver dinero
	    int monto = (int) Math.round(t.getPrecio());
	    cliente.abonarSaldo(monto);

	    System.out.println("Reembolso registrado por " + monto + " COP.");
	    System.out.println("Nuevo saldo: " + cliente.getSaldoVirtual());

	    // (Opcional) aquí podrías marcar el tiquete como ANULADO si tienes un método para eso.
	    // t.marcarAnulado();

	    pTiq.salvar(rutaTiquetes, tiquetes);
	}

	
}
