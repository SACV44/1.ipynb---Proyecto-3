package tiquete;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.LocalTime;

public class TiqueteCompuesto extends Tiquete {
	
	private List<TiqueteSimple> tiquetes;

	public TiqueteCompuesto(String idTiquete, double precio, List<TiqueteSimple> tiquetes) throws Exception {
		super(idTiquete, precio);
		this.tiquetes = tiquetes;
	}
	
	public void agregarTiqueteSimple(TiqueteSimple tiqueteSimple) {
	    if (tiqueteSimple != null) {
	        tiqueteSimple.agregarATiqueteCompuesto(this);
	        tiquetes.add(tiqueteSimple);
	    }
	}
	
	public boolean tieneComponenteVencido() {
	    // Un componente se considera vencido si su fecha ya pasó,
	    // o si es hoy y la hora del evento ya ocurrió.
	    LocalDate hoy = LocalDate.now();
	    LocalTime horaActual = LocalTime.now();
	    for (TiqueteSimple ts : tiquetes) {
	        LocalDate f = ts.getFecha();
	        LocalTime h = ts.getHora();
	        if (f.isBefore(hoy)) return true;
	        if (f.isEqual(hoy) && h.isBefore(horaActual)) return true;
	    }
	    return false;
	}

	public List<TiqueteSimple> getTiquetes() {
		return tiquetes;
	}
	
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("idTiquete", getIdTiquete());
	    json.put("precio", getPrecio());
	    JSONArray tiqueteIds = new JSONArray();
	    for (TiqueteSimple t : getTiquetes()) {
	        tiqueteIds.put(t.getIdTiquete());
	    }
	    json.put("tiqueteIds", tiqueteIds);
	    return json;
	}



	
}
	

