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

import org.json.JSONArray;
import org.json.JSONObject;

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
    
    
}
