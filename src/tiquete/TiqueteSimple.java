package tiquete;

import java.time.LocalDate;
import java.time.LocalTime;

import evento.Evento;
import evento.venue.Localidad;

public class TiqueteSimple extends Tiquete {
	
	
	private LocalDate fecha;
	private LocalTime hora;
	
	private Evento eventoAsociado;
	private Localidad localidadTiquete;
	
	private TiqueteCompuesto paqueteAsociado;

	
	public TiqueteSimple(String idTiquete, double precio, LocalDate fecha, LocalTime hora, Evento eventoAsociado,
			Localidad localidadTiquete) throws Exception {
		
		super(idTiquete, precio);
		this.fecha = fecha;
		this.hora = hora;
		this.eventoAsociado = eventoAsociado;
		this.localidadTiquete = localidadTiquete;
	}
	
	public TiqueteCompuesto getPaqueteAsociado() {
	    return this.paqueteAsociado;
	}
	
	public void agregarATiqueteCompuesto(TiqueteCompuesto paqueteAsociado) {
	    this.paqueteAsociado = paqueteAsociado;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public LocalTime getHora() {
		return hora;
	}

	public Evento getEventoAsociado() {
		return eventoAsociado;
	}

	public Localidad getLocalidadTiquete() {
		return localidadTiquete;
	}
	
	
}
