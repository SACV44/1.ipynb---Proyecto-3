package usuario.comprador;

import java.time.LocalDate;
import java.util.List;

import evento.Evento;
import tiquete.Tiquete;
import tiquete.*;
import java.util.function.Function;
import java.util.Collections;
import java.util.List;

public class Transferencia extends Transaccion{
	
	private Comprador emisor;
	private Comprador receptor;
	
	public Transferencia(LocalDate fecha, String tipoPago, double montoTotal, Comprador usuario, Evento evento,
			List<Tiquete> tiquetesComprados) {
		super(fecha, tipoPago, montoTotal, usuario, evento, tiquetesComprados);
		// TODO Auto-generated constructor stub
	}
	
	
	
}
