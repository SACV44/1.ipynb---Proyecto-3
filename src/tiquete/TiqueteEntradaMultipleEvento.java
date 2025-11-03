package tiquete;

import java.util.List;

public class TiqueteEntradaMultipleEvento extends TiqueteCompuesto{

	private List<String> idEventos;
	private int cantidadEventos = idEventos.size();
	
	
	public TiqueteEntradaMultipleEvento(String idTiquete, double precio, List<TiqueteSimple> tiquetes,
			List<String> idEventos, int cantidadEventos) throws Exception {
		super(idTiquete, precio, tiquetes);
		
		if(idEventos.size() != cantidadEventos) {
			
			throw new Exception ("El registro de eventos no coincide, en número, con la cantidad de eventos ingresada");
		}
		
		
		this.idEventos = idEventos;
		this.cantidadEventos = cantidadEventos;
	}


	public List<String> getIdEventos() {
		return idEventos;
	}


	public int getCantidadEventos() {
		return cantidadEventos;
	}
	
	
	
	
}
