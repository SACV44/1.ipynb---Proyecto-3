package usuario.comprador;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import evento.Evento;
import tiquete.Tiquete;
import java.util.UUID;

public class Transaccion {

	protected LocalDate fecha;	
	protected String tipoPago;
	protected double montoTotal;
	
	protected Comprador usuario;
    protected Evento evento;        
	protected List<? extends Tiquete> tiquetesComprados;
	
	protected String idTransaccion;
	protected LocalDateTime fechaHora;
	
	protected void sellarCabecera(String tipoPago, double monto, Comprador usuarioRef, List<? extends Tiquete> tiqs) {           // NUEVO
		this.idTransaccion = generarIdTx();
		this.fechaHora = LocalDateTime.now();
		this.fecha = LocalDate.now();
		this.tipoPago = tipoPago;
		this.montoTotal = monto;
		this.usuario = usuarioRef;
		this.tiquetesComprados = new ArrayList<>(tiqs);
	}
	
	protected static String generarIdTx() { 
		return UUID.randomUUID().toString();
	}
	
	public LocalDate getFecha() {
		return fecha;
	}

	public String getTipoPago() {
		return tipoPago;
	}

	public double getMontoTotal() {
		return montoTotal;
	}

	public Comprador getUsuario() {
		return usuario;
	}

	public Evento getEventos() {
		return evento;
	}

	public List<? extends Tiquete> getTiquetesComprados() {
		return tiquetesComprados;
	}
	
	public String getId() { 
		return idTransaccion; 
	}     

	public LocalDateTime getFechaHora() {
		return fechaHora;
	}
}
