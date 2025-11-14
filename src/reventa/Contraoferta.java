package reventa;

import usuario.comprador.Cliente;
import usuario.comprador.Comprador;

import java.util.HashMap;
import java.util.List;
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

	    Map<String, Object> mapa = new HashMap<>();
	    mapa.put("idContraoferta", this.idContraoferta);
	    mapa.put("compradorLogin", this.comprador.getLogin());
	    mapa.put("precioContraofertado", this.precioContraoferta);
	    mapa.put("aceptacion", 0);

	    for (Map<String, Object> r : LogReventa.getRegistro()) {
	        if (r.get("idOferta").equals(this.idOferta)) {
	            @SuppressWarnings("unchecked")
				List<Map<String,Object>> lista =
	                (List<Map<String,Object>>) r.get("contraofertas");
	            lista.add(mapa);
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
