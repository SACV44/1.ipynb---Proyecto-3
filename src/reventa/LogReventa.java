package reventa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;



public class LogReventa {

	private static ArrayList<Map<String, Object>> registro = new ArrayList<>();   //solo Admin puede ingresar a ver (restriccion en consola(?)

	public static void registrarTiqueteEnLog(Oferta oferta) {

	    Map<String, Object> mapa = new HashMap<>();

	    mapa.put("idOferta", oferta.getIdOferta());
	    mapa.put("idTiquete", oferta.getTiquete().getIdTiquete());
	    mapa.put("vendedorLogin", oferta.getVendedor().getLogin());
	    mapa.put("precio", oferta.getPrecio());
	    mapa.put("fechaCreacion", oferta.getFechaCreacion().toString());
	    mapa.put("contraofertas", new ArrayList<Map<String,Object>>());
	    mapa.put("activa", true);

	    registro.add(mapa);
	}

		
	public static Map<String, Object> getOfertaPorIdEnLog(String idOferta) {
	    for (Map<String, Object> r : registro) {
	        if (r.get("id oferta").equals(idOferta)) {
	            return r; 
	        }
	    }
	    return null; 
	}

	
	public static ArrayList<Map<String, Object>> getRegistro(){
		return registro;
	}
	
	public static void desactivarOfertaEnLog(String idOferta) {   //borrra la oferta pero sigue existiendo en log, o sea solo se desactiva
		for (Map<String, Object> r : registro) {
	        if (r.get("id oferta").equals(idOferta)) {
	            r.put("activa", false); 
	        }
	}
}
}
