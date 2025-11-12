package tiquete;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import evento.venue.Localidad;

public class TiqueteEntradaMultipleLugar extends TiqueteCompuesto {
	
	private Localidad idLocalidad;
	private int idPalco;
	
	public TiqueteEntradaMultipleLugar(String idTiquete, double precio, List<TiqueteSimple> tiquetes, Localidad Localidad, int idPalco) throws Exception {
		super(idTiquete, precio, tiquetes);
		this.idLocalidad = idLocalidad;
		this.idPalco = idPalco;
	}
	

	public int getIdPalco() {
		return idPalco;
	}

	public Localidad getIdLocalidad() {
		return idLocalidad;
	}
	
	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("idTiquete", getIdTiquete());
	    json.put("precio", getPrecio());
	    json.put("localidadId", idLocalidad.getIdLocalidad());
	    json.put("idPalco", idPalco);
	    JSONArray hijos = new JSONArray();
	    for (TiqueteSimple t : getTiquetes()) {
	        hijos.put(t.getIdTiquete());
	    }
	    json.put("tiqueteIds", hijos);
	    return json;
	}

	
}
