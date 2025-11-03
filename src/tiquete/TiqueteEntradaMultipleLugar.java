package tiquete;

import java.util.List;

import evento.venue.Localidad;

public class TiqueteEntradaMultipleLugar extends TiqueteCompuesto {
	
	private Localidad idLocalidad;
	private int idPalco;
	
	public TiqueteEntradaMultipleLugar(String idTiquete, double precio, List<TiqueteSimple> tiquetes, Localidad Localidad, int idPalco) throws Exception {
		super(idTiquete, precio, tiquetes);
		this.idLocalidad = idLocalidad;
		this.idPalco = idPalco;
	}
	

	public int getIdPalco() {
		return idPalco;
	}

	public Localidad getIdLocalidad() {
		return idLocalidad;
	}

	
}
