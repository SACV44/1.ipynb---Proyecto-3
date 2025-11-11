package reventa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;



public class LogReventa {

	private static ArrayList<Map<String, Object>> registro = new ArrayList<>();   //solo Admin puede ingresar a ver (restriccion en consola(?)

	public static void registrarTiqueteEnLog(Oferta oferta) {
		Map<String, Object> mapaOferta = new HashMap<>();
		ArrayList<Map<String, Object>> listaDeContraofertas = new ArrayList<>();
		mapaOferta.put("id oferta", oferta.getIdOferta());
		mapaOferta.put("vendedor", oferta.getVendedor());
		mapaOferta.put("tiquete", oferta.getTiquete());
		mapaOferta.put("precio", oferta.getPrecio()); 
		mapaOferta.put("activo", true); 

		mapaOferta.put("contraofertas", listaDeContraofertas);

		registro.add(mapaOferta);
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
	            r.put("activo", false); 
	        }
	}
}
}
