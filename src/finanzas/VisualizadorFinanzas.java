package finanzas;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import evento.Evento;
import tiquete.Tiquete;

public class VisualizadorFinanzas {
	
	
	public double filtrador(String tipoFiltro,  String valorFiltro) {
		
		String tipo = tipoFiltro.toLowerCase();		
		double resultado = 0;
		
		if(tipo.equals("fecha")) {                  // formato (yyyy-MM-dd)
			resultado += finanzasFiltradoAdministradorPorFecha(valorFiltro);
		}
		if(tipo.equals("evento")) {              //id del evento
			resultado += finanzasFiltradoAdministradorPorEvento(valorFiltro);
		}
		if(tipo.equals("organizador")) {              // nombre del organizador
			resultado += finanzasFiltradoAdministradorPorOrganizador(valorFiltro);
		}
		if(tipo.equals("global")) {              
			resultado += finanzasFiltradoOrganizadorPorGlobal(valorFiltro);  // nombre del organizador
		}
		return resultado;
	}
	
	
	// ================ DE ADMIN ==================================
	
	@SuppressWarnings("unchecked")
	public double finanzasFiltradoAdministradorPorFecha(String fechaValor){ 
		LocalDate fecha = LocalDate.parse(fechaValor);
		double gananciasTiquetera = 0;
		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
		    LocalDate fechaDelRegistro = (LocalDate)registro.get("fecha");

		    if (fecha.equals(fechaDelRegistro)) {
	            double precioTotal = (double) registro.get("montoTotal");
		         
	            Object obj = registro.get("tiquetesComprados");
	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>

	            if (obj instanceof List<?>) {
	                List<?> lista = (List<?>) obj;
	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
	                }
	            }		         
	            gananciasTiquetera += GestorFinanciero.calcularGananciaAdmin(precioTotal, listaTiquetes);        
		    }
		}
		return gananciasTiquetera;
    }

	@SuppressWarnings("unchecked")

	public double finanzasFiltradoAdministradorPorEvento(String eventoValor){ 
		double gananciasTiquetera = 0;
	
		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
		
			Evento ev = (Evento)registro.get("evento");
			String idEv = ev.getIdEvento();
	    
			if (eventoValor.equals(idEv)) {
				double precioTotal = (double) registro.get("montoTotal");
	         
				Object obj = registro.get("tiquetesComprados");
				List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>

				if (obj instanceof List<?>) {
					List<?> lista = (List<?>) obj;
					if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
						listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
					}
				}		         
				gananciasTiquetera += GestorFinanciero.calcularGananciaAdmin(precioTotal, listaTiquetes);        
			}
		}
	
		return gananciasTiquetera;
	}

	@SuppressWarnings("unchecked")
	public double finanzasFiltradoAdministradorPorOrganizador(String organizadorValor){ 
		double gananciasTiquetera = 0;
		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
			Evento ev = (Evento)registro.get("evento");
			String OrganizadorRegistro = ev.getOrganizadorAsignado().getNombre().toLowerCase();
		    if (organizadorValor.equals(OrganizadorRegistro)) {
	            double precioTotal = (double) registro.get("montoTotal");
		         
	            Object obj = registro.get("tiquetesComprados");
	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>
	            if (obj instanceof List<?>) {
	                List<?> lista = (List<?>) obj;
	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
	                }
	            }		         
	            gananciasTiquetera += GestorFinanciero.calcularGananciaAdmin(precioTotal, listaTiquetes);        
		    }
		}
		return gananciasTiquetera;
    }
	

	// ================ DE ORGANIZADOR ==================================
	@SuppressWarnings("unchecked")
	public double finanzasFiltradoOrganizadorPorGlobal(String organizadorValor){ 
		double gananciasTiquetera = 0;
		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
			Evento ev = (Evento)registro.get("evento");
			String OrganizadorRegistro = ev.getOrganizadorAsignado().getNombre().toLowerCase();
		    if (organizadorValor.equals(OrganizadorRegistro)) {
	            double precioTotal = (double) registro.get("montoTotal");
		         
	            Object obj = registro.get("tiquetesComprados");
	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>
	            if (obj instanceof List<?>) {
	                List<?> lista = (List<?>) obj;
	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
	                }
	            }		         
	            gananciasTiquetera += GestorFinanciero.calcularGananciaOrganizador(precioTotal, listaTiquetes);        
		    }
		}
		return gananciasTiquetera;
    }
	
	
	
	// NO INCLUIDOS EN FILTRADOR, PORQUE TIENEN MAS DE UN FILTROVALOR
	
	@SuppressWarnings("unchecked")
	public double finanzasFiltradoOrganizadorPorConcierto(String idConciertoValor, String organizadorValor){ 
		double gananciasTiquetera = 0;
		for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {
			Evento ev = (Evento)registro.get("evento");
		    String evId = ev.getIdEvento();
			String OrganizadorRegistro = ev.getOrganizadorAsignado().getNombre().toLowerCase();

		    if (idConciertoValor.equals(evId) && organizadorValor.equals(OrganizadorRegistro)) {
	            double precioTotal = (double) registro.get("montoTotal");
		         
	            Object obj = registro.get("tiquetesComprados");
	            List<? extends Tiquete> listaTiquetes = Collections.emptyList();                   //va a convertir la lista de object a list<..>
	            if (obj instanceof List<?>) {
	                List<?> lista = (List<?>) obj;
	                if (!lista.isEmpty() && lista.get(0) instanceof Tiquete) {
	                    listaTiquetes = (List<? extends Tiquete>) lista;                     //suppress warring para aca
	                }
	            }		         
	            gananciasTiquetera += GestorFinanciero.calcularGananciaOrganizador(precioTotal, listaTiquetes);        
		    }
		}
		return gananciasTiquetera;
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
}
