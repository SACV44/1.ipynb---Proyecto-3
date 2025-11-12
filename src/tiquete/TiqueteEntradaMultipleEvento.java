package tiquete;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class TiqueteEntradaMultipleEvento extends TiqueteCompuesto{

	private List<String> idEventos;
	private int cantidadEventos;
	
	
	public TiqueteEntradaMultipleEvento(String idTiquete, double precio, List<TiqueteSimple> tiquetes,
			List<String> idEventos, int cantidadEventos) throws Exception {
		super(idTiquete, precio, tiquetes);
		
		
		this.idEventos = idEventos;
		this.cantidadEventos = cantidadEventos;
	}


	public List<String> getIdEventos() {
		return idEventos;
	}


	public int getCantidadEventos() {
		return cantidadEventos;
	}
	
	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("idTiquete", getIdTiquete());
	    json.put("precio", getPrecio());
	    json.put("idEventos", new JSONArray(idEventos));
	    json.put("cantidadEventos", cantidadEventos);
	    JSONArray tiqueteIds = new JSONArray();
	    for (TiqueteSimple t : getTiquetes()) {
	        tiqueteIds.put(t.getIdTiquete());
	    }
	    json.put("tiqueteIds", tiqueteIds);
	    return json;
	}
	
	
	
}
