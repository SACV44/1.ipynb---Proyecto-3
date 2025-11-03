package tiquete;

import java.util.List;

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
	
	
	
	
}
