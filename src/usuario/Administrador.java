package usuario;

import java.util.List;



import usuario.comprador.Reembolso;
import usuario.comprador.Transaccion;

import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;


import Persistencia.CentralPersistencia;
import Persistencia.IPersistenciaUsuario;
import Persistencia.UsuarioPersistencia;
import evento.GestorEventos;
import evento.venue.Venue;
import finanzas.GestorFinanciero;
import finanzas.VisualizadorFinanzas;
//import finanzas.EstadosFinanciero;
//import finanzas.GestorFinanciero;
import reventa.LogReventa;
import reventa.Marketplace;

public class Administrador extends Usuario{
	
	private double cargoServicio;
	private int maxTiquetesTransaccion;
	private double costoEmisionFijo;
	private Map<String, Double> sobrecargosPorTipo;
	private String adminId;
	
	private static List<Transaccion> transaccionesRealizadas = new ArrayList<>();
	
	private static List<String> adminIds = new ArrayList<String>();
	
	public Administrador(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
	        String correo, double cargoServicio, int maxTiquetesTransaccion, double costoEmisionFijo,
	        Map<String, Double> sobrecargosPorTipo) throws Exception {
	    
	    super(nombre, apellidos, fechaNacimiento, login, password, correo);
	    this.cargoServicio = cargoServicio;
	    this.maxTiquetesTransaccion = maxTiquetesTransaccion;
	    this.costoEmisionFijo = costoEmisionFijo;
	    this.sobrecargosPorTipo = sobrecargosPorTipo;
	    this.adminId = generarAdminId();
	}
	
	
	@Override 
	public JSONObject toJSON() {// para persistencia 
		JSONObject obj = super.toJSON();
		obj.put("cargo servicio", cargoServicio); 
		obj.put("maximo tiquetes transaccion", maxTiquetesTransaccion);
		obj.put("costo de emision fijo", costoEmisionFijo); 
		obj.put("sobrecargos por tipo", sobrecargosPorTipo); 
		obj.put("tipo", "Administrador"); 
		return obj; 
	}
	
	public void setSobrecargosPorTipo(Administrador administrador, double pMusical, double pCultural, double pDeportivo, double pReligioso) { 
		administrador.sobrecargosPorTipo.put("musical", pMusical); 
		administrador.sobrecargosPorTipo.put("cultural", pCultural); 
		administrador.sobrecargosPorTipo.put("deportivo",pDeportivo); 
		administrador.sobrecargosPorTipo.put("religioso", pReligioso); 
	}
	
	
	/*
	 * public double getSobrecargoSegunEvento(String tipoEvento) throws Exception {
	 * String clave = tipoEvento.trim().toLowerCase(); if
	 * (!sobrecargosPorTipo.containsKey(clave)) { throw new
	 * Exception("Tipo de evento no valido: "+ tipoEvento); } return
	 * sobrecargosPorTipo.get(clave); }
	 * 
	 * public void setSobrecargo(String tipoEvento, double porcentaje) { String
	 * clave = tipoEvento.trim().toLowerCase(); if
	 * (sobrecargosPorTipo.containsKey(clave)) sobrecargosPorTipo.put(clave,
	 * porcentaje); }
	 */
	 
	
	public String getAdminId() {
		return adminId;
	}
	
	public String generarAdminId() {
		String id;
        
        int numero = (int) (Math.random() * 10000000);
        id = String.format("%07d", numero);
        
        while (adminIds.contains("AD" + id)) {
        	
            int numeroe = (int) (Math.random() * 10000000);
            id = String.format("%07d", numeroe);
        }
        
        adminIds.add("AD" + id);
        return "AD" + id;
	}
	
	/**
     * Retorna un resumen financiero según el filtro aplicado.
     * 
     * @param tipoFiltro      "GLOBAL", "FECHA", "EVENTO" o "ORGANIZADOR"
     * @param palabraFiltro   valor con el que se desea filtrar (ej: idEvento o nombreOrganizador)
     * @return Map con los valores calculados del filtro aplicado
     */
	/*
	 * public Map<String, Object> generarEstadoFinanciero(String tipoFiltro, String
	 * palabraFiltro) { Map<String, Object> resultado = new HashMap<>();
	 * 
	 * switch (tipoFiltro.toUpperCase()) { case "GLOBAL": EstadosFinanciero global =
	 * GestorFinanciero.getEstadoGlobal(); resultado.put("tipo", "Global");
	 * resultado.put("ingresosTotales", global.getIngresosTotales());
	 * resultado.put("Ganancias tiquetera", global.getIngresosTiquetera()); break;
	 * 
	 * case "EVENTO": boolean encontradoEvento = false; for (EstadosFinanciero
	 * estado : GestorFinanciero.getTodosEstados().values()) { if
	 * (estado.getIngresosPorEventoAdmin().containsKey(palabraFiltro)) {
	 * resultado.put("tipo", "Por Evento"); resultado.put("idEvento",
	 * palabraFiltro); resultado.put("gananciaTiquetera",
	 * estado.getIngresosPorEventoAdmin().get(palabraFiltro)); encontradoEvento =
	 * true; }} if (!encontradoEvento) { resultado.put("mensaje",
	 * "No se encontraron registros para el evento: " + palabraFiltro); } break;
	 * 
	 * case "ORGANIZADOR": EstadosFinanciero org =
	 * GestorFinanciero.obtenerEstadoOrganizador(palabraFiltro);
	 * resultado.put("tipo", "Por Organizador"); resultado.put("organizador",
	 * palabraFiltro); resultado.put("ingresosTotales", org.getIngresosTotales());
	 * resultado.put("Ganancias tiquetera", org.getIngresosTiquetera()); break;
	 * 
	 * case "FECHA": try { LocalDate fechaFiltro = LocalDate.parse(palabraFiltro);
	 * // formato "YYYY-MM-DD" boolean encontradoFecha = false; for
	 * (EstadosFinanciero estado : GestorFinanciero.getTodosEstados().values()) { if
	 * (estado.getIngresosPorFechaAdmin().containsKey(fechaFiltro)) {
	 * resultado.put("tipo", "Por Fecha"); resultado.put("idEvento", palabraFiltro);
	 * resultado.put("ingresos",
	 * estado.getIngresosPorFechaAdmin().get(fechaFiltro)); } } if
	 * (!encontradoFecha) { resultado.put("mensaje",
	 * "No hay registros de ventas para la fecha: " + fechaFiltro); }
	 * 
	 * } catch (Exception e) { resultado.put("error",
	 * "Formato de fecha inválido. Usa: YYYY-MM-DD"); } break;
	 * 
	 * default: resultado.put("error",
	 * "Tipo de filtro no válido. Usa GLOBAL, EVENTO, ORGANIZADOR o FECHA."); break;
	 * }
	 * 
	 * return resultado; }
	 */
	
    public double getCargoServicio() { 
    	return this.cargoServicio; 
    }   
    
    public int getMaxTiquetesTransaccion() { 
    	return this.maxTiquetesTransaccion; 
    }

	public double getCostoEmisionFijo() {
		return costoEmisionFijo;
	}

	public Map<String, Double> getSobrecargosPorTipo() {
		return sobrecargosPorTipo;
	}

	public List<? extends Transaccion> getTransaccionesRealizadas() {
		return transaccionesRealizadas;
	}
	
	public static List<String> getAdminIds() {
		return adminIds;
	} 
    
	public Reembolso aprobarReembolsoComoAdmin(Reembolso solicitud,
            double cuotaEmisionFija) throws Exception {
		return Reembolso.resolver(solicitud, this, true, cuotaEmisionFija);
	}
	
	public static void registrarTransaccion(Transaccion tx) { // NUEVO
	    if (tx != null) {
	    	transaccionesRealizadas.add(tx);
	    }
	}
	
	
    public static void main(String[] args) {
        Console console = System.console();
        BufferedReader br;
        if (console == null) {
            br = new BufferedReader(new InputStreamReader(System.in));
        } else {
            br = null;
        }

        System.out.println("=== BOLETAMASTER - CONSOLA ADMIN ===");

        Administrador admin = crearAdminTemporal();
        int opcion = -1;
        while (opcion != 0) {
            System.out.println(
                "\n--- MENÚ ADMIN ---\n" +
                "1. Eliminar oferta\n" +
                "2. Ver log\n" +
                "3. Ver transacciones\n" +
                "4. Aprobar venues\n" +
                "5. Aprobar promotor\n" +
                "6. Guardar\n" +
                "0. Salir\n"
            );
            opcion = readInt(console, br, "Seleccione una opción: ");
            try {
                if (opcion == 1) {
                    eliminarOferta(console, br);
                } else if (opcion == 2) {
                    verLog();
                } else if (opcion == 3) {
                    verTransacciones();
                } else if (opcion == 4) {
                    aprobarVenues(admin, console, br);
         
                    
                    //APROBAR ORGANIZADOR
                    
                } else if (opcion == 6) {
                    guardar(console, br);
                } else if (opcion == 0) {
                    System.out.println("Saliendo...");
                } else {
                    System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Fin.");
    }

    // 1) ELIMINAR OFERTA
    private static void eliminarOferta(Console c, BufferedReader br) {
        ArrayList<Map<String, Object>> activas = Marketplace.encontrarOfertasActivas();
        if (activas.isEmpty()) {
            System.out.println("No hay ofertas activas.");
            return;
        }
        System.out.println("=== OFERTAS ACTIVAS ===");
        for (int i = 0; i < activas.size(); i++) {
            Map<String, Object> r = activas.get(i);
            String id = String.valueOf(r.get("id oferta"));
            Object vendedor = r.get("vendedor");
            Object precio = r.get("precio");
            System.out.printf("%d) id=%s | vendedor=%s | precio=%s%n", i + 1, id, vendedor, precio);
        }
        int idx = readInt(c, br, "Seleccione #: ") - 1;
        if (idx < 0 || idx >= activas.size()) {
            System.out.println("Selección inválida.");
            return;
        }
        String idSel = String.valueOf(activas.get(idx).get("id oferta"));
        LogReventa.desactivarOfertaEnLog(idSel);
        System.out.println("Oferta desactivada.");
    }

    // 2) VER LOG
    private static void verLog() {
        ArrayList<Map<String, Object>> log = LogReventa.getRegistro();
        if (log.isEmpty()) {
            System.out.println("Sin registros en el log de reventa.");
            return;
        }
        System.out.println("=== LOG DE REVENTA ===");
        for (int i = 0; i < log.size(); i++) {
            Map<String, Object> r = log.get(i);
            System.out.printf("%d) id=%s | vendedor=%s | tiquete=%s | precio=%s | activo=%s%n",
                    i + 1,
                    r.get("id oferta"),
                    r.get("vendedor"),
                    r.get("tiquete"),
                    r.get("precio"),
                    r.get("activo"));
            Object contra = r.get("contraofertas");
            if (contra instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> lista = (List<Map<String, Object>>) contra;
                if (!lista.isEmpty()) {
                    System.out.println("   - Contraofertas:");
                    for (int j = 0; j < lista.size(); j++) {
                        Map<String, Object> m = lista.get(j);
                        System.out.printf("     - %s | comprador=%s | precio=%s | aceptacion=%s%n",
                                m.get("id contraoferta"),
                                m.get("comprador"),
                                m.get("precio contraofertado"),
                                m.get("aceptacion"));
                    }
                }
            }
        }
    }

    // 3) VER TRANSACCIONES
    private static void verTransacciones() {
        if (GestorFinanciero.listadoFinanciero.isEmpty()) {
            System.out.println("Sin transacciones.");
            return;
        }
        System.out.println("=== TRANSACCIONES ===");
        for (int i = 0; i < GestorFinanciero.listadoFinanciero.size(); i++) {
            Map<String, Object> t = GestorFinanciero.listadoFinanciero.get(i);
            Object fecha = t.get("fecha");
            if (fecha == null) {
                fecha = LocalDate.now();
            }
            Object usuario = t.get("usuario");
            if (usuario == null) {
                usuario = "N/A";
            }
            Object evento = t.get("evento");
            double total = 0.0;
            Object totalObj = t.get("montoTotal");
            if (totalObj instanceof Number) {
                Number n = (Number) totalObj;
                total = n.doubleValue();
            }
            System.out.printf("%d) fecha=%s | usuario=%s | evento=%s | total=%.2f%n",
                    i + 1, fecha, usuario, evento, total);
        }
    }

    // 4) APROBAR VENUES
    private static void aprobarVenues(Administrador admin, Console c, BufferedReader br) throws Exception {
        List<Venue> pendientes = new ArrayList<Venue>(Venue.getVenuesPendientes());
        if (pendientes.isEmpty()) {
            System.out.println("No hay venues pendientes.");
            return;
        }
        System.out.println("=== VENUES PENDIENTES ===");
        for (int i = 0; i < pendientes.size(); i++) {
            Venue v = pendientes.get(i);
            System.out.printf("%d) %s | %s | cap=%d%n",
                    i + 1, v.getVenueId(), v.getDireccion(), v.getMaxCapacidad());
        }
        int idx = readInt(c, br, "Seleccione #: ") - 1;
        if (idx < 0 || idx >= pendientes.size()) {
            System.out.println("Selección inválida.");
            return;
        }
        Venue sel = pendientes.get(idx);
        String msg = GestorEventos.aprobarVenue(admin, admin.getAdminId(), sel);
        System.out.println(msg);
    }

    // 5) APROBAR PROMOTOR 
//    private static void aprobarPromotor(Console c, BufferedReader br) {
//    }

    // 6) GUARDAR (Usuarios con IPersistenciaUsuario.salvar)
    private static void guardar(Console c, BufferedReader br) {
        try {
            String ruta = readLine(c, br, "Archivo JSON de usuarios (ruta/nombre): ");

            IPersistenciaUsuario pu = CentralPersistencia.getPersistenciaUsuario(CentralPersistencia.JSON);

            List<Usuario> usuarios = new ArrayList<Usuario>();

            pu.salvar(ruta, usuarios);

            System.out.println("Guardado exitoso.");
        } catch (Exception e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    // Utilidades
    private static Administrador crearAdminTemporal() {
        try {
            String nombre = "Admin";
            String apellidos = "Root";
            LocalDate fecha = LocalDate.of(1980, 1, 1);
            String login = "admin";
            String pass = "123";
            String correo = "admin@bm.com";
            double cargoServicio = 0.10;
            int maxTiq = 10;
            double costoEmision = 2.0;
            return new Administrador(
                    nombre, apellidos, fecha, login, pass, correo,
                    cargoServicio, maxTiq, costoEmision, java.util.Collections.emptyMap());
        } catch (Exception e) {
            return null;
        }
    }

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
                String s;
                if (c != null) {
                    s = c.readLine(prompt);
                } else {
                    System.out.print(prompt);
                    s = br.readLine();
                }
                return Integer.parseInt(s.trim());
            } catch (Exception e) {
                System.out.println("Ingrese un número válido.");
            }
        }
    }
	
}
