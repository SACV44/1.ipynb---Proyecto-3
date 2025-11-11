package reventa;

import java.time.LocalDateTime;
import java.util.UUID;

import tiquete.Tiquete;
import usuario.comprador.Comprador;
import reventa.LogReventa;


public class Oferta {

	protected String idOferta;
	protected Tiquete tiquete;
	protected Comprador vendedor;
	protected double precio;
	protected LocalDateTime fechaCreacion;
	
	public Oferta(Tiquete tiquete, Comprador vendedor, double precio) {
		this.setTiquete(tiquete);
		this.setVendedor(vendedor);
		this.setPrecio(precio);
		this.idOferta = generarIdOferta();
		this.fechaCreacion = LocalDateTime.now();
			}
	
	public void registrarOferta(Oferta oferta) {
		LogReventa.registrarTiqueteEnLog(oferta);
	}
	

	protected static String generarIdOferta() { 
		return UUID.randomUUID().toString();
	}

	public String getIdOferta() {
		return idOferta;
	}

	public void setIdOferta(String idOferta) {
		this.idOferta = idOferta;
	}


	public Tiquete getTiquete() {
		return tiquete;
	}


	public void setTiquete(Tiquete tiquete) {
		this.tiquete = tiquete;
	}

	public Comprador getVendedor() {
		return vendedor;
	}

	public void setVendedor(Comprador vendedor) {
		this.vendedor = vendedor;
	}

	public double getPrecio() {
		return precio;
	}

	public void setPrecio(double precio) {
		this.precio = precio;
	}
	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}
}
