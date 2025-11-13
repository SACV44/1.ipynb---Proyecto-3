package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import Persistencia.CentralPersistencia;
import evento.Evento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import reventa.Contraoferta;

import reventa.LogReventa;
import reventa.Oferta;
import tiquete.Tiquete;
import tiquete.TiqueteSimple;
import usuario.Administrador;
import usuario.Usuario;

public class Comprador extends Usuario {
	
	protected int saldoVirtual;
	
	protected List<Transaccion> transaccionesRealizadas;
	protected List<Tiquete> historicoTiquetes;
	
	public Comprador(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
		// TODO Auto-generated constructor stub
		
		this.saldoVirtual = 0;
		this.transaccionesRealizadas = new ArrayList<Transaccion>();
		this.historicoTiquetes = new ArrayList<Tiquete>();
	}

	public int getSaldoVirtual() {
		return saldoVirtual;
	}

	public List<Transaccion> getTransaccionesRealizadas() {
		return transaccionesRealizadas;
	}

	public List<Tiquete> getHistoricoTiquetes() {
		return historicoTiquetes;
	}
	
	public void abonarSaldo(double monto) {     
	    if (monto < 0) throw new IllegalArgumentException("Monto negativo");
	    this.saldoVirtual += monto;
	}
	
	public void debitarSaldo(double monto) {          
	    if (monto < 0) {
	    	throw new IllegalArgumentException("Monto negativo");
	    }
	    if (this.saldoVirtual < monto) {
	    	throw new IllegalStateException("Saldo insuficiente");
	    }
	    this.saldoVirtual -= monto;
	}
	
	public void agregarTransaccion(Transaccion t) { 
	    if (t == null) return;
	    this.transaccionesRealizadas.add(t);
	}
	
	public void agregarTiquete(Tiquete t) {
	    if (t == null) return;
	    this.historicoTiquetes.add(t);
	}
	
	public Compra comprarBasica(Administrador admin,
            Evento evento,
            LocalidadBasica loc,
            int cantidad,
            double cuotaEmisionFija,
            String medioPago) throws Exception {
		return Compra.realizarBasica(this, admin, evento, loc, cantidad, cuotaEmisionFija, medioPago);
	}
	
	public Compra comprarNumerada(Administrador admin,
	              Evento evento,
	              LocalidadNumerada loc,
	              List<String> asientos,
	              double cuotaEmisionFija,
	              String medioPago) throws Exception {
		return Compra.realizarNumerada(this, admin, evento, loc, asientos, cuotaEmisionFija, medioPago);
	}
	
	public Compra comprarPalco(Administrador admin,
	           Evento evento,
	           LocalidadPalco loc,
	           int idPalco,
	           double precioPaquete,
	           double cuotaEmisionFija,
	           String medioPago) throws Exception {
		return Compra.realizarPalco(this, admin, evento, loc, idPalco, precioPaquete, cuotaEmisionFija, medioPago);
	}
	
	public List<Compra> comprarPaseTemporada(Administrador admin,
	                   List<Evento> eventos,
	                   Map<Evento, Integer> cantidadesPorEvento,
	                   Map<Evento, Localidad> localidadPorEvento,
	                   double precioPaquete,
	                   double cuotaEmisionFija,
	                   String medioPago) throws Exception {
		return Compra.realizarPaseTemporada(this, admin, eventos, cantidadesPorEvento, precioPaquete, cuotaEmisionFija, medioPago);
	}
	
	//---------- TRANSFERENCIAS ----------
	/** Transferir un tiquete individual buscando en listas simples (sin repos). */
	public Transferencia transferirTiquetePorId(String idTiquete,
	                            String miPassword,
	                            String loginReceptor,
	                            List<Comprador> usuarios,
	                            List<Tiquete> inventario) {
		return Transferencia.realizarIndividual(idTiquete, this.getLogin(), miPassword, loginReceptor, usuarios, inventario);
	}
	
	/** Transferir TODO un paquete (p. ej. palco) por id del paquete. */
	public Transferencia transferirPaqueteCompletoPorId(String idPaquete,
	                                    String miPassword,
	                                    String loginReceptor,
	                                    List<Comprador> usuarios,
	                                    List<Tiquete> inventario) {
		return Transferencia.realizarPaqueteCompleto(idPaquete, this.getLogin(), miPassword, loginReceptor, usuarios, inventario);
	}
	
	/** Variante directa si ya tienes el receptor y el tiquete cargados. */
	public Transferencia transferirTiqueteA(Comprador receptor,
	                        String miPassword,
	                        Tiquete t) {
		return Transferencia.realizarIndividual(this, miPassword, receptor, t);
	}
	
	//---------- REEMBOLSOS ----------
	/** Pedir reembolso con el objeto Tiquete ya cargado. */
	public Reembolso solicitarReembolso(Tiquete t, String motivo) {
		return Reembolso.solicitar(t, this, motivo);
	}
	
	/** Pedir reembolso buscando el tiquete por id en un inventario simple. */
	public Reembolso solicitarReembolsoPorId(String idTiquete,
	                         String motivo,
	                         List<Tiquete> inventario) {
		return Reembolso.solicitar(idTiquete, this, motivo, inventario);
	}
		
	
	// ========== PARA MARKETPLACE, BORRAR (DESACTIVAR) OFERTA EN LOGREVENTA ===============
	
	public void desactivarOfertaEnLogReventa(String idOferta) throws Exception{
		Map<String, Object> oferta = reventa.LogReventa.getOfertaPorIdEnLog(idOferta);
		if (oferta == null) {
	        throw new Exception("No existe una oferta con el ID proporcionado.");
	    }
		Object vendedorOriginal = oferta.get("vendedor");
	    if (this.equals(vendedorOriginal)) {
	        reventa.LogReventa.desactivarOfertaEnLog(idOferta);
	    } else {
	        throw new Exception("No tienes permiso para eliminar esta oferta.");
	    }
	}
	
	public void crearYPublicarUnaContraoferta(double precioContraoferta, String idDeOferta) {
		Contraoferta contraoferta = new Contraoferta(this, precioContraoferta, idDeOferta);
		contraoferta.publicarUnaContraoferta();	
	}
	
	@SuppressWarnings("unchecked")
	public void aceptarORechazarContraoferta(String idContraoferta, String idOferta, boolean aceptar) throws Exception{
		Map<String, Object> oferta = reventa.LogReventa.getOfertaPorIdEnLog(idOferta);
		Object vendedorOriginal = oferta.get("vendedor");

		if (this.equals(vendedorOriginal)) {
		ArrayList<Map<String, Object>> listaContraoferta = (ArrayList<Map<String, Object>>) oferta.get("contraofertas");
		if (listaContraoferta == null) {
	        throw new Exception("No existe una contraoferta con el ID proporcionado.");
	    }
		for (Map<String, Object> c : listaContraoferta) {
	        if (c.get("id contraoferta").equals(idContraoferta)) {
	        	if (aceptar == true) {
	        		c.put("aceptacion", 1);   //aceptado
	        		Comprador comprador = (Comprador) c.get("comprador");
	        		double precioContraoferta = (double) c.get("precio contraofertado");
	        		comprador.debitarSaldo(precioContraoferta);
	        		reventa.LogReventa.desactivarOfertaEnLog(idOferta);   //tambien se desactiva, ya no esta disponible
	        		this.abonarSaldo(precioContraoferta);
	        		//agregar la transferencia del tiqeuteeeeeeee
	        		break;
	        	}
	            if (aceptar == false) {
	            	c.put("aceptacion", 2);  //rechazado
	            }
	        }
	    }
		
		}
	    else {
	        throw new Exception("No tienes permiso para eliminar esta oferta.");
	    }
	}
	

	private List<String> tiquetesIdsPersistidos = new ArrayList<>();

	public void setTiquetesIdsPersistidos(List<String> ids) {
	    this.tiquetesIdsPersistidos = ids;
	}

	public List<String> getTiquetesIdsPersistidos() {
	    return tiquetesIdsPersistidos;
	}

	
}
