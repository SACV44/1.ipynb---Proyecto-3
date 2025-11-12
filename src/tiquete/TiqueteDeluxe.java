package tiquete;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.json.JSONObject;
import org.json.JSONArray;

import evento.Evento;
import evento.venue.Localidad;

public class TiqueteDeluxe extends TiqueteSimple{

	private List<Object> beneficios;
	private List<Object> mercancia;
	
	
	public TiqueteDeluxe(String idTiquete, double precio, LocalDate fecha, LocalTime hora, Evento eventoAsociado,
			Localidad localidadTiquete, List<Object> beneficios, List<Object> mercancia) throws Exception {
		super(idTiquete, precio, fecha, hora, eventoAsociado, localidadTiquete);
		this.beneficios = beneficios;
		this.mercancia = mercancia;
	}

	public boolean esTransferible() {
	    return false; // Bloqueo de transferencia para paquetes Deluxe
	}

	public List<Object> getBeneficios() {
		return beneficios;
	}

	public List<Object> getMercancia() {
		return mercancia;
	}
	
	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("idTiquete", getIdTiquete());
	    json.put("precio", getPrecio());
	    json.put("fecha", getFecha().toString());
	    json.put("hora", getHora().toString());
	    json.put("eventoId", getEventoAsociado().getIdEvento());
	    json.put("localidadId", getLocalidadTiquete().getIdLocalidad());
	    json.put("paqueteId", getPaqueteAsociado() != null ? getPaqueteAsociado().getIdTiquete() : JSONObject.NULL);
	    json.put("beneficios", new JSONArray(beneficios));
	    json.put("mercancia", new JSONArray(mercancia));
	    return json;
	}
	
	
	
}
