package usuario.comprador;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import finanzas.GestorFinanciero;
import tiquete.Tiquete;
import tiquete.Tiquete.EstadoTiquete;
import tiquete.*;
import java.util.ArrayList;
import java.util.HashMap;

public class Transferencia extends Transaccion{
	
	protected Comprador emisor;
	protected Comprador receptor;

	// ---------- Helpers sencillos de búsqueda ----------
	private static Comprador encontrarUsuarioPorLogin(List<Comprador> usuarios, String login) {
	    if (usuarios == null || login == null) return null;
	    for (Comprador c : usuarios) if (c != null && login.equals(c.getLogin())) return c;
	    return null;
	}

	private static Tiquete encontrarTiquetePorId(List<Tiquete> tiquetes, String idTiquete) {
	    if (tiquetes == null || idTiquete == null) return null;
	    for (Tiquete t : tiquetes) { 
	    		if (t != null && idTiquete.equals(t.getIdTiquete())) {
	    			return t;
	    		}
	    	}
	    return null;
	}

	private static boolean paqueteTieneComponenteTransferido(TiqueteCompuesto comp) {
	    for (TiqueteSimple ts : comp.getTiquetes()) {
	        if (ts.getEstado() == EstadoTiquete.TRANSFERIDO) return true;
	    }
	    return false;
	}

	private static void validarTransferible(Tiquete t, Comprador emisor) {
	    if (t instanceof TiqueteDeluxe) {
	    		throw new IllegalStateException("Los paquetes Deluxe NO se pueden transferir");
	    }
	    if (t.getEstado() == EstadoTiquete.ANULADO) {
	    		throw new IllegalStateException("El tiquete está anulado");
	    }
	    if (t.getPropietarioActual() != emisor) {
	    		throw new SecurityException("El emisor no es dueño de este tiquete");
	    }

	    // vencimiento para simples
	    if (t instanceof TiqueteSimple ts) {
	        LocalDate hoy = LocalDate.now();
	        LocalTime ahora = LocalTime.now();
	        if (ts.getFecha().isBefore(hoy) || (ts.getFecha().isEqual(hoy) && ts.getHora().isBefore(ahora))) {
	            throw new IllegalStateException("El tiquete ya venció");
	        }
	    }
	    // vencimiento para paquetes
	    if (t instanceof TiqueteCompuesto comp) {
	        if (comp.tieneComponenteVencido()) {
	        		throw new IllegalStateException("El paquete tiene componentes vencidos");
	        }
	    }
	}

	// ---------- 3.1) Transferencia de UN tiquete (simple o componente suelto) ----------
	public static Transferencia realizarIndividual(String idTiquete, String loginEmisor, String passEmisor, String loginReceptor, List<Comprador> usuarios, List<Tiquete> inventario) {
	    if (idTiquete == null || idTiquete.isEmpty()) {
	    		throw new IllegalArgumentException("idTiquete vacío");
	    }

	    Comprador emisor = encontrarUsuarioPorLogin(usuarios, loginEmisor);
	    Comprador receptor = encontrarUsuarioPorLogin(usuarios, loginReceptor);
	    if (emisor == null || receptor == null) {
	    		throw new IllegalArgumentException("Usuario emisor/receptor no encontrado");
	    }
	    if (!emisor.verificarPassword(passEmisor)) {
	    		throw new SecurityException("Credenciales inválidas");
	    }

	    Tiquete t = encontrarTiquetePorId(inventario, idTiquete);
	    if (t == null) {
	    		throw new IllegalArgumentException("Tiquete no encontrado");
	    }

	    validarTransferible(t, emisor);

	    // Efecto
	    t.setPropietarioActual(receptor);
	    t.marcarTransferido();

	    Transferencia tx = new Transferencia();
	    tx.sellarCabecera("TRANSFERENCIA", 0.0, emisor, List.of(t));

	    // registrar en emisor y receptor
	    emisor.agregarTransaccion(tx);
	    receptor.agregarTransaccion(tx);

	    Map<String,Object> reg = new HashMap<>();
	    reg.put("idTransaccion", tx.getId());
	    reg.put("fechaHora", tx.getFechaHora());
	    reg.put("fecha", tx.getFecha());
	    reg.put("tipoPago", tx.getTipoPago());
	    reg.put("montoTotal", tx.getMontoTotal());
	    reg.put("usuario", tx.getUsuario());
	    reg.put("tiquetesComprados", tx.getTiquetesComprados());
	    reg.put("evento", tx.getEvento());

	    GestorFinanciero.registrarTransaccion(reg);
	    return tx;
	}

	// ---------- 3.2) Transferencia de un paquete ----------
	public static Transferencia realizarPaqueteCompleto(String idPaquete,
	                                                    String loginEmisor, String passEmisor,
	                                                    String loginReceptor,
	                                                    List<Comprador> usuarios,
	                                                    List<Tiquete> inventario) {
	    if (idPaquete == null || idPaquete.isEmpty()) {
	    		throw new IllegalArgumentException("idPaquete vacío");
	    }

	    Comprador emisor = encontrarUsuarioPorLogin(usuarios, loginEmisor);
	    Comprador receptor = encontrarUsuarioPorLogin(usuarios, loginReceptor);
	    if (emisor == null || receptor == null) {
	    		throw new IllegalArgumentException("Usuario emisor/receptor no encontrado");
	    }
	    if (!emisor.verificarPassword(passEmisor)) {
	    		throw new SecurityException("Credenciales inválidas");
	    }

	    Tiquete t = encontrarTiquetePorId(inventario, idPaquete);
	    if (!(t instanceof TiqueteCompuesto comp)) {
	    		throw new IllegalArgumentException("El id no corresponde a un paquete");
	    }

	    // reglas paquete: no Deluxe, no vencidos, y ningún componente previamente transferido
	    validarTransferible(comp, emisor);
	    if (paqueteTieneComponenteTransferido(comp)) {
	        throw new IllegalStateException("No puedes transferir el paquete: ya tiene componentes transferidos");}

	    // Efecto: mover propietario de paquete y de sus componentes
	    comp.setPropietarioActual(receptor);
	    comp.marcarTransferido();
	    for (TiqueteSimple ts : comp.getTiquetes()) {
	        ts.setPropietarioActual(receptor);
	        ts.marcarTransferido();
	    }

	    Transferencia tx = new Transferencia();
	    List<Tiquete> lista = new ArrayList<>();
	    lista.add(comp);
	    tx.sellarCabecera("TRANSFERENCIA-PAQUETE", 0.0, emisor, lista);
	    tx.emisor = emisor;
	    tx.receptor = receptor;

	    emisor.agregarTransaccion(tx);
	    receptor.agregarTransaccion(tx);
	    receptor.agregarTiquete(comp);
	    return tx;
	}

	// ---------- 3.3) Variante directa con objetos (sin listas/búsquedas) ----------
	public static Transferencia realizarIndividual(Comprador emisor, String passEmisor,
	                                               Comprador receptor, Tiquete t) {
	    if (emisor == null || receptor == null || t == null) {
	    		throw new IllegalArgumentException("Parámetros inválidos");
	    }
	    if (!emisor.verificarPassword(passEmisor)) {	
	    		throw new SecurityException("Credenciales inválidas");
	    }
	    validarTransferible(t, emisor);
	    t.setPropietarioActual(receptor);
	    t.marcarTransferido();

	    Transferencia tx = new Transferencia();
	    List<Tiquete> lista = new ArrayList<>();
	    lista.add(t);
	    tx.sellarCabecera("TRANSFERENCIA", 0.0, emisor, lista);
	    tx.emisor = emisor;
	    tx.receptor = receptor;

	    emisor.agregarTransaccion(tx);
	    receptor.agregarTransaccion(tx);
	    receptor.agregarTiquete(t);
	    return tx;
	}
	
}
