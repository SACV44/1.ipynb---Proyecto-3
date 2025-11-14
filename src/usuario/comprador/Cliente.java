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
import Persistencia.IPersistenciaLogReventa;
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
	
	
//  CONSOLA DE CLIENTE

	public static void main(String[] args) {
		try {
			ejecutarConsolaCliente();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void ejecutarConsolaCliente() throws Exception {
	
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
	
		// Archivos JSON
		final String R_USUARIOS  = "usuarios.json";
		final String R_EVENTOS   = "eventos.json";
		final String R_TIQUETES  = "tiquetes.json";
		final String R_FINANZAS  = "listadoFinanciero.json";
		final String R_LOG_REVENTA = "logReventa.json";

		
		// Listas en memoria
		List<Usuario> usuarios = new ArrayList<>();
		List<Evento> eventos   = new ArrayList<>();
		List<Tiquete> tiquetes = new ArrayList<>();
		ArrayList<Map<String,Object>> registroLog = new ArrayList<>();

		
		// Persistencias
		IPersistenciaUsuario pUsu   = CentralPersistencia.getPersistenciaUsuario(CentralPersistencia.JSON);
		IPersistenciaEvento  pEv    = CentralPersistencia.getPersistenciaEvento(CentralPersistencia.JSON);
		IPersistenciaTiquete pTiq   = CentralPersistencia.getPersistenciaTiquete(CentralPersistencia.JSON);
		IPersistenciaLogReventa pLog = CentralPersistencia.getPersistenciaLogReventa(CentralPersistencia.JSON);

		
		// Carga inicial
		pUsu.cargar(R_USUARIOS, usuarios);
		pEv.cargar(R_EVENTOS, eventos);
		pTiq.cargar(R_TIQUETES, tiquetes);
		reconstruirHistoricoTiquetes(usuarios, tiquetes);
		pLog.cargar(R_LOG_REVENTA, registroLog);
		System.out.println("Se cargaron " + registroLog.size() + " ofertas desde el JSON");
		
		for (Tiquete t: tiquetes) {
			System.out.println(t.getIdTiquete());
			System.out.println(t.getPropietarioActual());
		}
		

		
		// Cargar listado financiero si existe
		if (GestorFinancieroPersistencia.existeArchivo(R_FINANZAS)) {
		    GestorFinancieroPersistencia.cargarEstadosFinancieros(R_FINANZAS);
		}

		
		System.out.println("\n===== BOLETAMASTER - CLIENTE =====");
	
		// Login
		Cliente cliente = login(br, usuarios);
		if (cliente == null) {
			System.out.println("Credenciales inválidas.");
			return;
		}
		
		for (Transaccion tx : cliente.getTransaccionesRealizadas()) {
		    System.out.println(tx.getId() + " - " + tx.getClass().getSimpleName());
		}

	
		boolean salir = false;
		while (!salir) {
		
		System.out.println("\n==============================");
		System.out.println(" CLIENTE: " + cliente.getNombre());
		System.out.println("==============================");
		System.out.println("1. Ver saldo");
		System.out.println("2. Abonar saldo");
		System.out.println("3. Ver eventos");
		System.out.println("4. Comprar tiquetes");
		System.out.println("5. Ver mis tiquetes");
		System.out.println("6. Transferir tiquete");
		System.out.println("7. Solicitar reembolso");
		System.out.println("8. Guardar y salir");
		System.out.println("9. Marketplace");
		System.out.print("Opción: ");
		
		int op;
		try { 
			op = Integer.parseInt(br.readLine()); 
		} catch (Exception e) { 
			System.out.println("Debe ingresar un número."); continue; 
		}
		
		switch(op) {
			case 1 -> mostrarSaldo(cliente);
			case 2 -> abonarSaldo(br, cliente, usuarios, pUsu, R_USUARIOS);
			case 3 -> mostrarEventos(eventos);
			case 4 -> comprarTiquetes(br, cliente, usuarios, eventos, tiquetes, pUsu, pTiq);
			case 5 -> mostrarMisTiquetes(cliente, tiquetes);
			case 6 -> transferirTiquete(br, cliente, usuarios, tiquetes, pTiq);
			case 7 -> solicitarReembolso(br, cliente, tiquetes, pTiq);
			case 8 -> {
			    pUsu.salvar(R_USUARIOS, usuarios);
			    pTiq.salvar(R_TIQUETES, tiquetes);
			    GestorFinancieroPersistencia.guardarEstadosFinancieros(R_FINANZAS);
			    salir = true;
			}
			case 9 -> accederMarketplace(br, cliente, tiquetes, pLog, R_LOG_REVENTA, registroLog);
			default -> System.out.println("Opción inválida.");
		}
		}
		
		System.out.println("Hasta luego.");
	}

	
	//marketplacee
	private static void accederMarketplace(BufferedReader br, Cliente cliente, List<Tiquete> tiquetes,
			IPersistenciaLogReventa pLog,
	        String rutaLog,
	        List<Map<String,Object>> registroLog) throws Exception {

	    boolean volver = false;

	    while (!volver) {
	        System.out.println("\n===== MARKETPLACE =====");
	        System.out.println("1. Ver ofertas disponibles");
	        System.out.println("2. Publicar una oferta");
	        System.out.println("3. Volver");
	        System.out.print("Opción: ");

	        int op = Integer.parseInt(br.readLine());

	        switch (op) {
	            case 1 -> Cliente.verOfertasMarketplace(registroLog);
	            case 2 -> publicarOfertaMarketplace(br, cliente,pLog, rutaLog, tiquetes, registroLog);
	            case 3 -> volver = true;
	            default -> System.out.println("Opción inválida.");
	        }
	    }
	}
	
//	private static void publicarOfertaMarketplace(
//	        BufferedReader br, 
//	        Cliente cliente,
//	        IPersistenciaLogReventa pLog,
//	        String rutaLog,
//	        List<Tiquete> tiquetes
//	) throws Exception {
//
//	    // buscar tiquetes del cliente
//	    List<Tiquete> propios = new ArrayList<>();
//	    for (Tiquete t : tiquetes) {
//	        if (t.getPropietarioActual() == cliente) {
//	            propios.add(t);
//	        }
//	    }
//
//	    if (propios.isEmpty()) {
//	        System.out.println("No tienes tiquetes para ofertar.");
//	        return;
//	    }
//
//	    System.out.println("\n==== MIS TIQUETES ====");
//	    for (int i = 0; i < propios.size(); i++) {
//	        Tiquete t = propios.get(i);
//	        System.out.printf("%d) %s | %s | %.2f%n",
//	            i+1, t.getIdTiquete(), t.getEstado(), t.getPrecio());
//	    }
//
//	    System.out.print("Seleccione número de tiquete: ");
//	    int idx = Integer.parseInt(br.readLine()) - 1;
//
//	    if (idx < 0 || idx >= propios.size()) {
//	        System.out.println("Índice inválido.");
//	        return;
//	    }
//
//	    Tiquete tSel = propios.get(idx);
//
//	    System.out.print("Precio de oferta: ");
//	    double precio = Double.parseDouble(br.readLine());
//
//	    Oferta oferta = new Oferta(tSel, cliente, precio);
//	    oferta.registrarOferta(oferta); // registra en LogReventa
//
//	    System.out.println("Ofertas en registro:");
//	    for (Map<String,Object> o : LogReventa.getRegistro()) {
//	        System.out.println(o.get("idOferta") + " | " + o.get("tiquete") + " | " + o.get("precio") + " | " + o.get("activa"));
//	    }
//	    System.out.println("Intentando guardar log...");
//	    pLog.salvar(rutaLog, LogReventa.getRegistro());
//	    System.out.println("Log guardado exitosamente.");
//	    
//	    System.out.println("\n✔ Oferta registrada.");
//	}
//

	   
	public static void verOfertasMarketplace(List<Map<String,Object>> registroLog) {

	    System.out.println("===== OFERTAS DISPONIBLES =====");

	    boolean hay = false;

	    for (Map<String,Object> oferta : registroLog) {

	        Boolean activa = (Boolean) oferta.get("activa");
	        if (activa != null && activa.booleanValue() == true) {

	            hay = true;

	            Object precioObj = oferta.get("precio");
	            double precio = (precioObj instanceof Number) ? ((Number) precioObj).doubleValue() : 0.0;

	            System.out.printf(
	                "Oferta %s | Tiquete %s | Precio %.2f | Vendedor %s\n",
	                oferta.get("idOferta"),
	                oferta.get("idTiquete"),
	                precio,
	                oferta.get("vendedorLogin")
	            );
	        }
	    }

	    if (!hay) {
	        System.out.println("No hay ofertas activas disponibles.");
	    }
	}


	private static void publicarOfertaMarketplace(BufferedReader br, Cliente cliente,IPersistenciaLogReventa pLog,
	        String rutaLog,List<Tiquete> tiquetes, List<Map<String,Object>>registroLog) throws Exception {

	    List<Tiquete> propios = new ArrayList<>();
	    for (Tiquete t : tiquetes) {
	        if (t.getPropietarioActual() == cliente) {
	            propios.add(t);
	        }
	    }

	    if (propios.isEmpty()) {
	        System.out.println("No tienes tiquetes para ofertar.");
	        return;
	    }

	    System.out.println("\n==== MIS TIQUETES ====");
	    for (int i = 0; i < propios.size(); i++) {
	        Tiquete t = propios.get(i);
	        System.out.printf("%d) %s | %s | %.2f%n",
	            i+1, t.getIdTiquete(), t.getEstado(), t.getPrecio());
	    }

	    System.out.print("Seleccione número de tiquete: ");
	    int idx = Integer.parseInt(br.readLine()) - 1;

	    if (idx < 0 || idx >= propios.size()) {
	        System.out.println("Índice inválido.");
	        return;
	    }

	    Tiquete tSel = propios.get(idx);

	    System.out.print("Precio de oferta: ");
	    double precio = Double.parseDouble(br.readLine());

	    if (tSel == null || tSel.getIdTiquete() == null) {
	        System.out.println("Error: el tiquete seleccionado no es válido.");
	        return;
	    }

	    Oferta oferta = new Oferta(tSel, cliente, precio);
	    oferta.registrarEnLog((ArrayList<Map<String,Object>>) registroLog);

	    ArrayList<Map<String, Object>> registro = LogReventa.getRegistro();
	    boolean existe = false;
	    for (Map<String,Object> r : registro) {
	        if (tSel.getIdTiquete().equals(r.get("idTiquete")) && Boolean.TRUE.equals(r.get("activa"))) {
	            existe = true;
	            break;
	        }
	    }

	    if (!existe) {
	        Map<String,Object> mapa = new HashMap<>();
	        mapa.put("idOferta", oferta.getIdOferta());
	        mapa.put("idTiquete", tSel.getIdTiquete());
	        mapa.put("precio", precio);
	        mapa.put("vendedorLogin", cliente.getLogin());
	        mapa.put("activa", true);
	        registro.add(mapa);
	    }

	    //System.out.println("Intentando guardar log...");
	    pLog.salvar(rutaLog, (ArrayList<Map<String,Object>>) registroLog);
	   // System.out.println("Log guardado exitosamente.");

	    System.out.println("Oferta registrada.");
	}


//LOGIN

	private static Cliente login(BufferedReader br, List<Usuario> usuarios) throws Exception {
		System.out.print("Login: ");
		String login = br.readLine();
		System.out.print("Password: ");
		String pass = br.readLine();
		
		for (Usuario u : usuarios) {
			if (u instanceof Cliente c) {
				if (c.getLogin().equals(login) && c.getPassword().equals(pass)) {
					return c;
				}
			}
		}
		return null;
	}


//              SALDO


	private static void mostrarSaldo(Cliente cliente) {
		System.out.println("Saldo actual: " + cliente.getSaldoVirtual());
	}

	private static void abonarSaldo(BufferedReader br,
	               Cliente cliente,
	               List<Usuario> usuarios,
	               IPersistenciaUsuario pUsu,
	               String ruta) throws Exception {
	
		System.out.print("Monto a abonar: ");
		int monto = Integer.parseInt(br.readLine());
		if (monto <= 0) {
			System.out.println("Monto inválido.");
			return;
		}
	
		cliente.abonarSaldo(monto);
		pUsu.salvar(ruta, usuarios);
	
		System.out.println("Nuevo saldo: " + cliente.getSaldoVirtual());
	}


//             EVENTOS


	private static void mostrarEventos(List<Evento> eventos) {
		if (eventos.isEmpty()) {
			System.out.println("No hay eventos disponibles.");
			return;
		}
		
		System.out.println("\n==== EVENTOS ====");
		for (int i = 0; i < eventos.size(); i++) {
			Evento e = eventos.get(i);
			System.out.printf("%d) %s | %s %s%n",
			i+1,
			e.getIdEvento(),
			e.getFecha(),
			e.getHora());
		}
	}

	private static void mostrarLocalidades(Evento e) {
		System.out.println("\nLocalidades:");
		for (Localidad l : e.getLocalidades()) {
			System.out.printf("- %s | %s | %.2f%n",
			l.getIdLocalidad(),
			l.getTipo(),
			l.getPrecio());
		}
	}


//             COMPRA


	private static void comprarTiquetes(BufferedReader br,
	                   Cliente cliente,
	                   List<Usuario> usuarios,
	                   List<Evento> eventos,
	                   List<Tiquete> inventario,
	                   IPersistenciaUsuario pUsu,
	                   IPersistenciaTiquete pTiq) throws Exception {
	
		if (eventos.isEmpty()) { System.out.println("No hay eventos."); return; }
		
		mostrarEventos(eventos);
		System.out.print("Evento: ");
		int idxEvento = Integer.parseInt(br.readLine()) - 1;
		
		if (idxEvento < 0 || idxEvento >= eventos.size()) {
			System.out.println("Evento inválido.");
			return;
		}	

		Evento e = eventos.get(idxEvento);
		mostrarLocalidades(e);
		
		System.out.print("ID localidad: ");
		String idLoc = br.readLine();
		
		Localidad loc = null;
		for (Localidad l : e.getLocalidades())
			if (l.getIdLocalidad().equals(idLoc)) loc = l;
			
			if (loc == null) {
				System.out.println("Localidad inválida.");
				return;
			}
		
		Administrador admin = buscarAdministrador(usuarios);
		if (admin == null) {
			System.out.println("No hay administrador en sistema.");
			return;
		}
		
		double cuotaEmision = admin.getCostoEmisionFijo();
		Compra compra = null;
		
		try {
			switch (loc.getTipo().toUpperCase()) {
			
			case "BASICA" -> {
				System.out.print("Cantidad: ");
				int cant = Integer.parseInt(br.readLine());
				compra = Compra.realizarBasica(cliente, admin, e, (LocalidadBasica) loc, cant, cuotaEmision, "SALDO");
			}
			
			case "NUMERADA" -> {
				System.out.print("Asientos (A1,A2,...): ");
				String[] arr = br.readLine().split(",");
				List<String> asientos = new ArrayList<>();
				for (String s : arr) asientos.add(s.trim());
				compra = Compra.realizarNumerada(cliente, admin, e, (LocalidadNumerada) loc,
				       asientos, cuotaEmision, "SALDO");
			}
			
			case "PALCO" -> {
				System.out.print("ID del palco: ");
				int idP = Integer.parseInt(br.readLine());
				compra = Compra.realizarPalco(cliente, admin, e, (LocalidadPalco) loc,
				       idP, loc.getPrecio(), cuotaEmision, "SALDO");
			}
			
			default -> {
				System.out.println("No se puede comprar en esta localidad.");
				return;
			}
			}
			
			agregarTiquetesAInventario(inventario, compra.getTiquetesComprados());
			pUsu.salvar("usuarios.json", usuarios);
			pTiq.salvar("tiquetes.json", inventario);
			
			System.out.println("Compra realizada. Total: " + compra.getMontoTotal());
			System.out.println("Saldo actual: " + cliente.getSaldoVirtual());
			
		} catch (Exception ex) {
			System.out.println("Error al comprar: " + ex.getMessage());
		}
	}


//        MOSTRAR TIQUETES


	private static void mostrarMisTiquetes(Cliente cliente, List<Tiquete> tiqs) {
		System.out.println("\n==== MIS TIQUETES ====");
		boolean alguno = false;
		
		for (Tiquete t : tiqs) {
			if (t.getPropietarioActual() == cliente) {
				System.out.printf("- %s | %.2f | %s%n",
				   t.getIdTiquete(),
				   t.getPrecio(),
				   t.getEstado());
				alguno = true;
			}
		}
		if (!alguno) System.out.println("No tienes tiquetes.");
	}
	
	private static Tiquete buscarTiquetePropio(Cliente c, List<Tiquete> tiqs, String id) {
		for (Tiquete t : tiqs) {
			if (t.getIdTiquete().equals(id) && t.getPropietarioActual() == c) {
				return t;
			}
		}
		return null;
	}


// TRANSFERENCIA


	private static void transferirTiquete(BufferedReader br,
	                     Cliente cliente,
	                     List<Usuario> usuarios,
	                     List<Tiquete> inventario,
	                     IPersistenciaTiquete pTiq) throws Exception {
	
		mostrarMisTiquetes(cliente, inventario);
		
		System.out.print("ID tiquete a transferir: ");
		String id = br.readLine();
		
		Tiquete t = buscarTiquetePropio(cliente, inventario, id);
		if (t == null) {
			System.out.println("No tienes ese tiquete.");
			return;
		}
		
		System.out.print("Login receptor: ");
		String loginR = br.readLine();
		
		Usuario u = buscarUsuario(usuarios, loginR);
		if (!(u instanceof Comprador receptor)) {
			System.out.println("El receptor debe ser un Comprador.");
			return;
		}
		
		System.out.print("Confirmar contraseña: ");
		String pass = br.readLine();
		
		try {
			Transferencia tx = Transferencia.realizarIndividual(cliente, pass, receptor, t);
		
			pTiq.salvar("tiquetes.json", inventario);
			System.out.println("Transferencia realizada. Tx: " + tx.getId());
		
		} catch (Exception ex) {
			System.out.println("Error: " + ex.getMessage());
		}
	}



//        REEMBOLSO

	
	private static void solicitarReembolso(BufferedReader br,
	                      Cliente cliente,
	                      List<Tiquete> inventario,
	                      IPersistenciaTiquete pTiq) throws Exception {
	
		mostrarMisTiquetes(cliente, inventario);
		
		System.out.print("ID tiquete a reembolsar: ");
		String id = br.readLine();
		
		System.out.print("Motivo: ");
		String motivo = br.readLine();
		
		try {
			Reembolso r = Reembolso.solicitar(id, cliente, motivo, inventario);
			
			pTiq.salvar("tiquetes.json", inventario);
			System.out.println("Solicitud creada. Estado: " + r.getEstado());
			System.out.println("Tx ID: " + r.getId());
		
		} catch (Exception ex) {
			System.out.println("Error: " + ex.getMessage());
		}
	}



//  HELPERS INTERNOS

	private static Administrador buscarAdministrador(List<Usuario> usuarios) {
		for (Usuario u : usuarios)
			if (u instanceof Administrador a) return a;
		return null;
	}

	private static Usuario buscarUsuario(List<Usuario> usuarios, String login) {
		for (Usuario u : usuarios)
			if (u.getLogin().equals(login)) return u;
		return null;
	}

	private static void agregarTiquetesAInventario(List<Tiquete> inventario,
                              List<? extends Tiquete> nuevos) {

		for (Tiquete t : nuevos) {
			boolean existe = false;
			for (Tiquete ti : inventario)
				if (ti.getIdTiquete().equals(t.getIdTiquete())) existe = true;
		
			if (!existe) inventario.add(t);
		}
	}

	private static void reconstruirHistoricoTiquetes(List<Usuario> usuarios, List<Tiquete> tiquetes) {

	    // Mapa idTiquete -> Tiquete
	    Map<String, Tiquete> mapaTiq = new HashMap<>();
	    for (Tiquete t : tiquetes) {
	        mapaTiq.put(t.getIdTiquete(), t);
	    }

	    for (Usuario u : usuarios) {
	        if (u instanceof Comprador c) {
	            List<String> ids = c.getTiquetesIdsPersistidos();
	            if (ids == null) continue;

	            for (String id : ids) {
	                Tiquete t = mapaTiq.get(id);
	                if (t != null) {
	                    c.agregarTiquete(t);
	                    t.setPropietarioActual(c);
	                }
	            }
	        }
	    }
	}

	
}

