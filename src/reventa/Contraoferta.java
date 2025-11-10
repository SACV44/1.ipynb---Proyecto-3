package reventa;

import usuario.comprador.Cliente;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import reventa.LogReventa;


public class Contraoferta {

	protected Cliente comprador;
	protected double precioContraoferta;
	protected String idOferta;
	protected String idContraoferta;
	
	
	public Contraoferta(Cliente comprador, double precioContraoferta, String idOferta ) {
		this.comprador = comprador;
		this.precioContraoferta = precioContraoferta;
		this.idOferta = idOferta;
		this.idContraoferta = generarIdcontraoferta();
		
	}
	
	public void publicarUnaContraoferta(Contraoferta contraoferta) {
		
		Map<String, Object> mapaContraoferta = new HashMap<>();
		mapaContraoferta.put("id contraoferta", contraoferta.getIdContraoferta());
		mapaContraoferta.put("comprador", contraoferta.getComprador());
		mapaContraoferta.put("precio contraofertado", contraoferta.getPrecioContraoferta());

		for (Map<String, Object> r : LogReventa.getRegistro()) {
	        if (r.get("id oferta").equals(idOferta)) {
	        	Object obj = r.get("contraofertas");

	            if (obj instanceof java.util.List<?>) {
	                @SuppressWarnings("unchecked")											//toca cambiar de objeto a lista ya que obj  no tiene add()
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
	private Cliente getComprador() {
		return comprador;
	}
	private double getPrecioContraoferta() {
		return precioContraoferta;
	}
	
	protected static String generarIdcontraoferta() { 
		return UUID.randomUUID().toString();
	}
}
