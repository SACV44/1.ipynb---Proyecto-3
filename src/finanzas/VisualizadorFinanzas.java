package finanzas;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import evento.Evento;
import tiquete.Tiquete;

public class VisualizadorFinanzas {
	
	
//	public double filtrador(String tipoFiltro,  String valorFiltro) {
//		
//		String tipo = tipoFiltro.toLowerCase();		
//		double resultado = 0;
//		
//		if(tipo.equals("fecha")) {                  // formato (yyyy-MM-dd)
//			resultado += finanzasFiltradoAdministradorPorFecha(valorFiltro);
//		}
//		if(tipo.equals("evento")) {              //id del evento
//			resultado += finanzasFiltradoAdministradorPorEvento(valorFiltro);
//		}
//		if(tipo.equals("organizador")) {              // nombre del organizador
//			resultado += finanzasFiltradoAdministradorPorOrganizador(valorFiltro);
//		}
//		if(tipo.equals("global")) {              
//			resultado += finanzasFiltradoOrganizadorPorGlobal(valorFiltro);  // nombre del organizador
//		}
//		return resultado;
//	}
//	
	
	
	public double finanzasFiltradoAdministradorPorFecha(String fechaValor) {

	    LocalDate fechaFiltro = LocalDate.parse(fechaValor);
	    double totalGananciaAdmin = 0;

	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
	        Object fechaObj = registro.get("fecha");
	        if (fechaObj == null) continue;
	        LocalDate fechaRegistro;
	        try {
	            fechaRegistro = LocalDate.parse(fechaObj.toString());
	        } catch (Exception e) {
	            continue; 
	        }
	        if (!fechaRegistro.equals(fechaFiltro)) continue;
	        Object ganAdminObj = registro.get("Ganancias admin");
	        if (ganAdminObj == null) continue; 
	        totalGananciaAdmin += Double.parseDouble(ganAdminObj.toString());
	    }

	    return totalGananciaAdmin;
	}




	public double finanzasFiltradoAdministradorPorEvento(String idEvento) {
	    double gananciaAdmin = 0;
	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {

	        Object evObj = registro.get("idEvento");
	        if (evObj == null) continue;

	        String idEvRegistro = evObj.toString();
	        if (!idEvRegistro.equals(idEvento)) continue;

	        Object gAdminObj = registro.get("Ganancias admin");
	        if (gAdminObj == null) continue;  

	        double gAdmin;
	        if (gAdminObj instanceof Number n) {
	            gAdmin = n.doubleValue();
	        } else {
	            continue;
	        }
	        gananciaAdmin += gAdmin;
	    }
	    return gananciaAdmin;
	}


	public double finanzasFiltradoAdministradorPorOrganizador(String loginOrganizador) {
	    double gananciaAdmin = 0;
	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
	
	        Object loginOrgObj = registro.get("Organizador login");
	        if (loginOrgObj == null) continue;
	        String loginOrg = loginOrgObj.toString().toLowerCase();
	        if (!loginOrg.equals(loginOrganizador.toLowerCase())) continue;
	        Object gAdminObj = registro.get("Ganancias admin");
	        if (gAdminObj == null) continue;

	        double gAdmin;
	        if (gAdminObj instanceof Number n) {
	            gAdmin = n.doubleValue();
	        } else {
	            continue;
	        }
	        gananciaAdmin += gAdmin;
	    }
	    return gananciaAdmin;
	}
	public double finanzasTiquetera() {
	    double totalGananciasAdmin = 0;
	    
	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
	        Object gAdminObj = registro.get("Ganancias admin");
	        if (gAdminObj == null) continue;
	        double gAdmin;

	        if (gAdminObj instanceof Number n) {
	            gAdmin = n.doubleValue();
	        } else {
	            continue;
	        }
	        totalGananciasAdmin += gAdmin;
	    }
	    return totalGananciasAdmin;
	}


	

	// ================ DE ORGANIZADOR ==================================
//	@SuppressWarnings("unchecked")
//	public double finanzasFiltradoOrganizadorPorGlobal(String organizadorValor){ 
//		double gananciasTiquetera = 0;
//		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
//			Evento ev = (Evento)registro.get("evento");
//			String OrganizadorRegistro = ev.getOrganizadorAsignado().getNombre().toLowerCase();
//		    if (organizadorValor.equals(OrganizadorRegistro)) {
//	            double precioTotal = (double) registro.get("montoTotal");
//		         
//	            Object obj = registro.get("tiquetesComprados");
//	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>
//	            if (obj instanceof List<?>) {
//	                List<?> lista = (List<?>) obj;
//	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
//	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
//	                }
//	            }		         
//	            gananciasTiquetera += GestorFinanciero.calcularGananciaOrganizador(precioTotal, listaTiquetes);        
//		    }
//		}
//		return gananciasTiquetera;
//    }
	
	@SuppressWarnings("unchecked")
	public double finanzasFiltradoOrganizadorPorGlobal(String loginOrganizador) {

	    double gananciaOrganizador = 0;

	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {

	        Object loginOrgObj = registro.get("Organizador login");
	        if (loginOrgObj == null) continue;

	        String loginOrg = loginOrgObj.toString().toLowerCase();
	        if (!loginOrg.equals(loginOrganizador.toLowerCase())) continue;

	        Object gananciaObj = registro.get("Ganancias org");
	        if (gananciaObj == null) continue;

	        double gan = 0;
	        try {
	            gan = Double.parseDouble(gananciaObj.toString());
	        } catch (Exception e) {
	            continue; 
	        }

	        gananciaOrganizador += gan;
	    }

	    return gananciaOrganizador;
	}

	
	
	
	// NO INCLUIDOS EN FILTRADOR, PORQUE TIENEN MAS DE UN FILTROVALOR
	
	@SuppressWarnings("unchecked")
	public double finanzasFiltradoOrganizadorPorConcierto(String idEventoFiltro, String loginOrganizador) {

	    double gananciaOrganizador = 0;

	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {

	        Object loginOrgObj = registro.get("Organizador login");
	        if (loginOrgObj == null) continue;

	        String loginOrg = loginOrgObj.toString().toLowerCase();
	        if (!loginOrg.equals(loginOrganizador.toLowerCase())) continue;

	        Object idEvObj = registro.get("idEvento");
	        if (idEvObj == null) continue;

	        String idEv = idEvObj.toString();
	        if (!idEv.equals(idEventoFiltro)) continue;

	        Object ganObj = registro.get("Ganancias org");
	        if (ganObj == null) continue; 

	        double gan = 0;
	        try {
	            gan = Double.parseDouble(ganObj.toString());
	        } catch (Exception e) {
	            continue;
	        }

	        gananciaOrganizador += gan;
	    }

	    return gananciaOrganizador;
	}

	
	
	//caso de dos filtros (Concierto y Localidad)
//	public double finanzasFiltradoOrganizadorPorConciertoYLocalidad(String idConciertoValor, String organizadorValor, String localidadValor) {
//		
//		double gananciasTiquetera = 0;
//		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
//			Evento ev = (Evento)registro.get("evento");
//		    String evId = ev.getIdEvento();
//			String OrganizadorRegistro = ev.getOrganizadorAsignado().getNombre().toLowerCase();
//
//		    if (idConciertoValor.equals(evId) && organizadorValor.equals(OrganizadorRegistro)) {
//	            double precioTotal = (double) registro.get("montoTotal");
//		         
//	            Object obj = registro.get("tiquetesComprados");
//	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>
//	            if (obj instanceof List<?>) {
//	                List<?> lista = (List<?>) obj;
//	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
//	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
//	                }
//	            }
//	            double precioSinRecargosTotal = 0;
//	            for (TiqueteSimple t : listaTiquetes) {
//	            	if(t.getLocalidad
//	                precioSinRecargosTotal += t.getPrecio();
//	            }
//	            return precioSinRecargosTotal;
//	            gananciasTiquetera += GestorFinanciero.calcularGananciaOrganizador(precioTotal, listaTiquetes);        
//		    }
//		}
//		return gananciasTiquetera;
//	}
	
	

	public double finanzasFiltradoOrganizadorPorConciertoYLocalidad(String idEventoFiltro,String localidadFiltro, String loginOrganizador) {

	    double ganancia = 0;

	    Map<String, String> mapaTiqueteLocalidad = new HashMap<>();

	    try {
	        String jsonTiquetes = Files.readString(Path.of("tiquetes.json"));
	        JSONArray arrTiq = new JSONArray(jsonTiquetes);

	        for (int i = 0; i < arrTiq.length(); i++) {
	            JSONObject jt = arrTiq.getJSONObject(i);
	            String idTiq = jt.getString("idTiquete");
	            String idLoc = jt.getString("idLocalidad");
	            mapaTiqueteLocalidad.put(idTiq, idLoc);
	        }

	    } catch (Exception e) {
	        System.out.println("[ERROR] No se pudo cargar tiquetes.json");
	        return 0;
	    }

	    for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {

	        Object loginOrgObj = registro.get("Organizador login");
	        if (loginOrgObj == null) continue;

	        if (!loginOrgObj.toString().equalsIgnoreCase(loginOrganizador))
	            continue;

	        Object idEvObj = registro.get("idEvento");
	        if (idEvObj == null) continue;

	        if (!idEvObj.toString().equals(idEventoFiltro))
	            continue;

	        Object tiqObj = registro.get("tiquetes");
	        if (!(tiqObj instanceof List<?> tiqs)) continue;

	        boolean coincideLocalidad = false;

	        for (Object t : tiqs) {
	            String idTiq = t.toString();

	            String loc = mapaTiqueteLocalidad.get(idTiq);
	            if (loc != null && loc.equals(localidadFiltro)) {
	                coincideLocalidad = true;
	                break;
	            }
	        }

	        if (!coincideLocalidad) continue;

	    
	        Object ganObj = registro.get("Ganancias org");
	        if (ganObj == null) continue;

	        try {
	            ganancia += Double.parseDouble(ganObj.toString());
	        } catch (Exception ignore) {}
	    }

	    return ganancia;
	}

}
