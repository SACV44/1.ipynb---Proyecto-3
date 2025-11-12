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

import com.sun.java_cup.internal.runtime.Scanner;

import Persistencia.CentralPersistencia;
import Persistencia.UsuarioPersistencia;
import finanzas.VisualizadorFinanzas;
//import finanzas.EstadosFinanciero;
//import finanzas.GestorFinanciero;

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
		
//		sobrecargosPorTipo.put("musical", 0.1);
//        sobrecargosPorTipo.put("cultural", 0.1);
//        sobrecargosPorTipo.put("deportivo", 0.1);
//        sobrecargosPorTipo.put("religioso", 0.1);
//		
		this.adminId = generarAdminId();
		UsuarioPersistencia.guardarUsuario(this.toJSON());

	}
	

	
	@Override 
	public JSONObject toJSON() {// para persistencia 
		JSONObject obj = super.toJSON();
		obj.put("cargo servicio", cargoServicio); 
		obj.put("maximo tiquetes transaccion", maxTiquetesTransaccion);
		obj.put("costo de emision fijo", costoEmisionFijo); 
		obj.put("sobrecargos por tipo", sobrecargosPorTipo); 
		obj.put("tipo", "Administrador"); 
		return obj; } 
	public void setSobrecargosPorTipo(Administrador administrador, double pMusical, double pCultural, double pDeportivo, double pReligioso) { 
		administrador.sobrecargosPorTipo.put("musical", pMusical); 
		administrador.sobrecargosPorTipo.put("cultural", pCultural); 
		administrador.sobrecargosPorTipo.put("deportivo",pDeportivo); 
		administrador.sobrecargosPorTipo.put("religioso", pReligioso); }
	
	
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
	    CentralPersistencia.cargarTodo(); // TODO: Checho funcion de cargar datos previos

	    Console console = System.console();
	    BufferedReader br = (console == null)
	        ? new BufferedReader(new InputStreamReader(System.in)): null;

	    System.out.println("=== BOLETAMASTER - CONSOLA ADMINISTRADOR ===");

	    // Autenticación
	    String login = readLine(console, br, "Usuario: ");
	    String pass  = readLine(console, br, "Contraseña: ");
	    Administrador admin = CentralPersistencia.getPersistenciaUsuario().getUsuarioPersistencia().validarAdministrador(login, pass);

	    if (admin == null) {
	        System.out.println("Credenciales inválidas. Fin del programa.");
	        return;
	    }

	    int opcion = -1;
	    while (opcion != 0) {
	        System.out.println("""
	            \n--- MENÚ ADMINISTRADOR ---
	            1. Ver estado financiero general
	            2. Ver estado financiero por evento
	            3. Ver log del Marketplace
	            0. Salir
	            """);
	        opcion = readInt(console, br, "Seleccione una opción: ");

	        switch (opcion) {
	            case 1 -> VisualizadorFinanzas.mostrarEstadoGeneral();
	            case 2 -> {
	                String idEv = readLine(console, br, "ID del evento: ");
	                VisualizadorFinanzas.mostrarEstadoPorEvento(idEv);
	            }
	            case 3 -> System.out.println(reventa.LogReventa.getRegistro());
	            case 0 -> System.out.println("Saliendo...");
	            default -> System.out.println("Opción inválida.");
	        }
	    }

	    CentralPersistencia.guardarTodo();
	    System.out.println("Cambios guardados. Hasta pronto!");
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
