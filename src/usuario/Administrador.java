package usuario;

import java.util.List;

import usuario.comprador.Comprador;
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
import Persistencia.GestorFinancieroPersistencia;
import Persistencia.IPersistenciaEvento;
import Persistencia.IPersistenciaUsuario;
import Persistencia.UsuarioPersistencia;
import evento.Evento;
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
try {
ejecutarConsolaAdministrador();
} catch (Exception e) {
e.printStackTrace();
}
}

private static void ejecutarConsolaAdministrador() throws Exception {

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


System.out.println("\n===== BOLETAMASTER - ADMINISTRADOR =====");

Administrador admin = loginAdministrador(br, usuarios);
if (admin == null) {
System.out.println("Login o password incorrectos.");
return;
}

boolean salir = false;
while (!salir) {

System.out.println("\n=========== MENÚ ADMINISTRADOR ===========");
System.out.println("1. Aprobar Venue");
System.out.println("2. Ver solicitudes de reembolso");
System.out.println("3. Aprobar un reembolso");
System.out.println("4. Ver estado financiero (filtros)");
System.out.println("5. Editar sobrecargos por tipo de evento");
System.out.println("6. Editar parámetros de la plataforma");
System.out.println("7. Ver transacciones registradas");
System.out.println("8. Guardar y salir");
System.out.print("Opción: ");

int op;
try { op = Integer.parseInt(br.readLine()); }
catch (Exception e) { System.out.println("Número inválido."); continue; }

switch (op) {

case 1 -> aprobarVenue(br, admin, eventos);
case 2 -> verSolicitudesReembolso(usuarios);
case 3 -> aprobarReembolso(br, admin, usuarios);
case 4 -> verEstadoFinanciero(br);
case 5 -> editarSobrecargos(br, admin);
case 6 -> editarParametros(br, admin);
case 7 -> verTransacciones();
case 8 -> {
	   pUsu.salvar(R_USUARIOS, usuarios);
	   pEv.salvar(R_EVENTOS, eventos);
	   GestorFinancieroPersistencia.guardarEstadosFinancieros(R_FINANZAS);
	   System.out.println("Datos guardados. Saliendo...");
	   salir = true;
	}

default -> System.out.println("Opción inválida.");
}
}
}



private static Administrador loginAdministrador(BufferedReader br, List<Usuario> usuarios) throws Exception {
System.out.print("Login: ");
String login = br.readLine();
System.out.print("Password: ");
String pass = br.readLine();

for (Usuario u : usuarios) {
if (u instanceof Administrador a) {
if (a.getLogin().equals(login) && a.getPassword().equals(pass)) {
   return a;
}
}
}
return null;
}


private static void aprobarVenue(BufferedReader br, Administrador admin, List<Evento> eventos) throws Exception {

System.out.println("\n=== EVENTOS EN BORRADOR ===");
List<Evento> borradores = new ArrayList<>();

for (Evento e : eventos)
if ("BORRADOR".equalsIgnoreCase(e.getEstado()))
borradores.add(e);

if (borradores.isEmpty()) {
System.out.println("No hay eventos en borrador.");
return;
}

for (int i = 0; i < borradores.size(); i++) {
Evento e = borradores.get(i);
System.out.printf("%d) %s | Venue: %s%n", i+1, e.getIdEvento(), e.getVenueAsignado().getVenueId());
}

System.out.print("Seleccione evento: ");
int sel = Integer.parseInt(br.readLine()) - 1;
if (sel < 0 || sel >= borradores.size()) {
System.out.println("Índice inválido.");
return;
}

Evento ev = borradores.get(sel);

String res = GestorEventos.aprobarVenue(admin, admin.getAdminId(), ev.getVenueAsignado());
System.out.println(res);
}


private static void verSolicitudesReembolso(List<Usuario> usuarios) {
System.out.println("\n==== SOLICITUDES DE REEMBOLSO PENDIENTES ====");

int count = 0;
for (Usuario u : usuarios) {
if (u instanceof Comprador c) {
for (Transaccion tx : c.getTransaccionesRealizadas()) {
   if (tx instanceof Reembolso r) {
       if (r.getEstado() == Reembolso.EstadoReembolso.PENDIENTE) {
           count++;
           System.out.println("* " + r.getId() + " | Usuario: " + c.getNombre());
       }
   }
}
}
}

if (count == 0) {
System.out.println("No hay solicitudes pendientes.");
}
}


private static void aprobarReembolso(BufferedReader br,
                        Administrador admin,
                        List<Usuario> usuarios) throws Exception {

System.out.print("ID de solicitud: ");
String id = br.readLine();

for (Usuario u : usuarios) {
if (u instanceof usuario.comprador.Comprador c) {
for (Transaccion tx : c.getTransaccionesRealizadas()) {

   if (tx instanceof Reembolso r && r.getId().equals(id)) {

       Reembolso res = admin.aprobarReembolsoComoAdmin(r, admin.getCostoEmisionFijo());
       System.out.println("Reembolso aprobado. Monto: " + res.getMontoTotal());
       return;
   }
}
}
}
System.out.println("Solicitud no encontrada.");
}



private static void verEstadoFinanciero(BufferedReader br) throws Exception {
VisualizadorFinanzas vf = new VisualizadorFinanzas();

System.out.println("\n==== FILTROS ====");
System.out.println("1. Por Fecha (AAAA-MM-DD)");
System.out.println("2. Por Evento (idEvento)");
System.out.println("3. Por Organizador (nombre)");
System.out.println("4. Global");
System.out.print("Opción: ");

int op = Integer.parseInt(br.readLine());
double res = 0;

switch (op) {
case 1 -> {
System.out.print("Fecha: ");
res = vf.finanzasFiltradoAdministradorPorFecha(br.readLine());
}
case 2 -> {
System.out.print("ID Evento: ");
res = vf.finanzasFiltradoAdministradorPorEvento(br.readLine());
}
case 3 -> {
System.out.print("Nombre organizador: ");
res = vf.finanzasFiltradoAdministradorPorOrganizador(br.readLine().toLowerCase());
}
case 4 -> {
System.out.print("Nombre organizador: ");
res = vf.finanzasFiltradoOrganizadorPorGlobal(br.readLine().toLowerCase());
}
default -> System.out.println("Opción inválida.");
}

System.out.println("Resultado: " + res);
}


private static void editarSobrecargos(BufferedReader br, Administrador admin) throws Exception {

System.out.println("Nuevo porcentaje musical: ");
double m = Double.parseDouble(br.readLine());

System.out.println("Nuevo porcentaje cultural: ");
double c = Double.parseDouble(br.readLine());

System.out.println("Nuevo porcentaje deportivo: ");
double d = Double.parseDouble(br.readLine());

System.out.println("Nuevo porcentaje religioso: ");
double r = Double.parseDouble(br.readLine());

admin.setSobrecargosPorTipo(admin, m, c, d, r);
System.out.println("Sobrecargos actualizados.");
}



private static void editarParametros(BufferedReader br, Administrador admin) throws Exception {

System.out.print("Peso cargo servicio (actual " + admin.getCargoServicio() + "): ");
double cs = Double.parseDouble(br.readLine());

System.out.print("Máximo tiquetes por transacción (actual " + admin.getMaxTiquetesTransaccion() + "): ");
int max = Integer.parseInt(br.readLine());

System.out.print("Costo fijo de emisión (actual " + admin.getCostoEmisionFijo() + "): ");
double c = Double.parseDouble(br.readLine());

// Directo a campos privados vía reflection simple:
admin.cargoServicio = cs;
admin.maxTiquetesTransaccion = max;
admin.costoEmisionFijo = c;

System.out.println("Parámetros actualizados.");
}



private static void verTransacciones() {

System.out.println("\n==== TRANSACCIONES EXISTENTES ====");

if (Administrador.getAdminIds().isEmpty()) {
System.out.println("No hay transacciones.");
return;
}

for (Map<String,Object> reg : finanzas.GestorFinanciero.listadoFinanciero) {
System.out.println("- Fecha: " + reg.get("fecha") +
              " | Monto: " + reg.get("montoTotal") +
              " | Usuario: " + ((Usuario)reg.get("usuario")).getNombre());
}
}
	
}
