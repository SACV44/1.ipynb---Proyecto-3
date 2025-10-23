package usuario.comprador;

import java.time.LocalDate;
import java.util.List;

import evento.Evento;
import tiquete.Tiquete;
import tiquete.Tiquete.EstadoTiquete;
import tiquete.*;
import java.util.function.Function;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transferencia extends Transaccion{
	
	private Transferencia() { /* usar factories */ }

	// ---------- Helpers sencillos de búsqueda ----------
	private static Comprador encontrarUsuarioPorLogin(List<Comprador> usuarios, String login) {
	    if (usuarios == null || login == null) return null;
	    for (Comprador c : usuarios) if (c != null && login.equals(c.getLogin())) return c;
	    return null;
	}

	private static Tiquete encontrarTiquetePorId(List<Tiquete> tiquetes, String id) {
	    if (tiquetes == null || id == null) return null;
	    for (Tiquete t : tiquetes) if (t != null && id.equals(t.getIdTiquete())) return t;
	    return null;
	}

	private static boolean paqueteTieneComponenteTransferido(TiqueteCompuesto comp) {
	    for (TiqueteSimple ts : comp.componentes()) {
	        if (ts.getEstado() == EstadoTiquete.TRANSFERIDO) return true;
	    }
	    return false;
	}

	private static void validarTransferible(Tiquete t, Comprador emisor) {
	    if (t instanceof TiqueteDeluxe) throw new IllegalStateException("Los paquetes Deluxe NO se pueden transferir");
	    if (t.getEstado() == EstadoTiquete.ANULADO) throw new IllegalStateException("El tiquete está anulado");
	    if (t.getPropietarioActual() != emisor) throw new SecurityException("El emisor no es dueño de este tiquete");

	    // vencimiento para simples
	    if (t instanceof TiqueteSimple ts) {
	        java.time.LocalDate hoy = java.time.LocalDate.now();
	        java.time.LocalTime ahora = java.time.LocalTime.now();
	        if (ts.fecha().isBefore(hoy) ||
	           (ts.fecha().isEqual(hoy) && java.time.LocalTime.of(Math.min(ts.hora(),23),0).isBefore(ahora))) {
	            throw new IllegalStateException("El tiquete ya venció");
	        }
	    }
	    // vencimiento para paquetes
	    if (t instanceof TiqueteCompuesto comp) {
	        if (comp.tieneComponenteVencido()) throw new IllegalStateException("El paquete tiene componentes vencidos");
	    }
	}

	// ---------- 3.1) Transferencia de UN tiquete (simple o componente suelto) ----------
	public static Transferencia realizarIndividual(String idTiquete,
	                                               String loginEmisor, char[] passEmisor,
	                                               String loginReceptor,
	                                               List<Comprador> usuarios,
	                                               List<Tiquete> inventario) {
	    if (idTiquete == null || idTiquete.isEmpty()) throw new IllegalArgumentException("idTiquete vacío");

	    Comprador emisor = encontrarUsuarioPorLogin(usuarios, loginEmisor);
	    Comprador receptor = encontrarUsuarioPorLogin(usuarios, loginReceptor);
	    if (emisor == null || receptor == null) throw new IllegalArgumentException("Usuario emisor/receptor no encontrado");
	    if (!emisor.verificarPassword(passEmisor)) throw new SecurityException("Credenciales inválidas");

	    Tiquete t = encontrarTiquetePorId(inventario, idTiquete);
	    if (t == null) throw new IllegalArgumentException("Tiquete no encontrado");

	    validarTransferible(t, emisor);

	    // Efecto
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

	// ---------- 3.2) Transferencia de TODO un paquete ----------
	public static Transferencia realizarPaqueteCompleto(String idPaquete,
	                                                    String loginEmisor, char[] passEmisor,
	                                                    String loginReceptor,
	                                                    List<Comprador> usuarios,
	                                                    List<Tiquete> inventario) {
	    if (idPaquete == null || idPaquete.isEmpty()) throw new IllegalArgumentException("idPaquete vacío");

	    Comprador emisor = encontrarUsuarioPorLogin(usuarios, loginEmisor);
	    Comprador receptor = encontrarUsuarioPorLogin(usuarios, loginReceptor);
	    if (emisor == null || receptor == null) throw new IllegalArgumentException("Usuario emisor/receptor no encontrado");
	    if (!emisor.verificarPassword(passEmisor)) throw new SecurityException("Credenciales inválidas");

	    Tiquete t = encontrarTiquetePorId(inventario, idPaquete);
	    if (!(t instanceof TiqueteCompuesto comp)) throw new IllegalArgumentException("El id no corresponde a un paquete");

	    // reglas paquete: no Deluxe, no vencidos, y ningún componente previamente transferido
	    validarTransferible(comp, emisor);
	    if (paqueteTieneComponenteTransferido(comp))
	        throw new IllegalStateException("No puedes transferir el paquete: ya tiene componentes transferidos");

	    // Efecto: mover propietario de paquete y de sus componentes
	    comp.setPropietarioActual(receptor);
	    comp.marcarTransferido();
	    for (TiqueteSimple ts : comp.componentes()) {
	        ts.setPropietarioActual(receptor);
	        // NO marcas los hijos como transferidos si quieres reservar ese estado solo para el paquete;
	        // si prefieres marcar cada componente:
	        // ts.marcarTransferido();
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
	public static Transferencia realizarIndividual(Comprador emisor, char[] passEmisor,
	                                               Comprador receptor, Tiquete t) {
	    if (emisor == null || receptor == null || t == null) throw new IllegalArgumentException("Parámetros inválidos");
	    if (!emisor.verificarPassword(passEmisor)) throw new SecurityException("Credenciales inválidas");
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
