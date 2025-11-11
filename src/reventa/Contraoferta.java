package reventa;

import usuario.comprador.Cliente;
import usuario.comprador.Comprador;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import reventa.LogReventa;


public class Contraoferta {

	protected Comprador comprador;
	protected double precioContraoferta;
	protected String idOferta;
	protected String idContraoferta;
	
	
	public Contraoferta(Comprador comprador, double precioContraoferta, String idOferta ) {
		this.comprador = comprador;
		this.precioContraoferta = precioContraoferta;
		this.idOferta = idOferta;
		this.idContraoferta = generarIdcontraoferta();
		
	}
	
	public void publicarUnaContraoferta() {
	    Map<String, Object> mapaContraoferta = new HashMap<>();
	    mapaContraoferta.put("id contraoferta", this.idContraoferta);
	    mapaContraoferta.put("comprador", this.comprador);
	    mapaContraoferta.put("precio contraofertado", this.precioContraoferta);
	    mapaContraoferta.put("aceptacion", 0); // 0 = no visto, 1 = aceptado, 2 = rechazado

	    for (Map<String, Object> r : LogReventa.getRegistro()) {
	        if (r.get("id oferta").equals(this.idOferta)) {
	            Object obj = r.get("contraofertas");
	            if (obj instanceof java.util.List<?>) {
	                @SuppressWarnings("unchecked")
	                java.util.List<Map<String, Object>> listaContraofertas =
	                        (java.util.List<Map<String, Object>>) obj;
	                listaContraofertas.add(mapaContraoferta);
	            }
	        }
	    }
	}
	
	private String getIdContraoferta() {
		return idContraoferta;
	}
	private String getIdOferta() {
		return idOferta;
	}
	private Comprador getComprador() {
		return comprador;
	}
	private double getPrecioContraoferta() {
		return precioContraoferta;
	}
	
	protected static String generarIdcontraoferta() { 
		return UUID.randomUUID().toString();
	}
}
