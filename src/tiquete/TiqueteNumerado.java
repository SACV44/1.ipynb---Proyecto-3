package tiquete;

import java.time.LocalDate;
import java.time.LocalTime;

import org.json.JSONObject;

import evento.Evento;
import evento.venue.Localidad;

public class TiqueteNumerado extends TiqueteSimple {
	
	private String idAsiento;
	
	public TiqueteNumerado(String idTiquete, double precio, LocalDate fecha, LocalTime hora, Evento eventoAsociado,
			Localidad localidadTiquete, String idAsiento) throws Exception {
		
		super(idTiquete, precio, fecha, hora, eventoAsociado, localidadTiquete);
		this.idAsiento = idAsiento;
	}

	public String getIdAsiento() {
		return idAsiento;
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
	    json.put("idAsiento", idAsiento);
	    return json;
	}
		
}
