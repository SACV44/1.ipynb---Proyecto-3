package usuario.comprador;

import java.time.LocalDate;
import java.util.List;

import evento.Evento;
import tiquete.Tiquete;

public class Reembolso extends Transaccion {
	
	public enum EstadoReembolso { PENDIENTE, APROBADO, RECHAZADO } // si no lo tenías ya

	private EstadoReembolso estado;   // nuevo si no existe
	private String motivo;
	
	public Reembolso(LocalDate fecha, String tipoPago, double montoTotal, Comprador usuario, Evento evento,
			List<Tiquete> tiquetesComprados) {
		super(fecha, tipoPago, montoTotal, usuario, evento, tiquetesComprados);
		// TODO Auto-generated constructor stub
	}
	
	public static Reembolso solicitar(Tiquete t, Comprador solicitante, String motivo) {
	    if (t == null) throw new IllegalArgumentException("Tiquete nulo");
	    if (t.getPropietarioActual() != solicitante) throw new SecurityException("No eres dueño del tiquete");
	    if (t.getEstado() == EstadoTiquete.ANULADO) throw new IllegalStateException("El tiquete ya está anulado");

	    Reembolso r = new Reembolso(LocalDate.now(), motivo, t.getPrecio(), solicitante, , motivo);
	    r.estado = EstadoReembolso.PENDIENTE;
	    r.motivo = (motivo == null ? "" : motivo);
	    List<Tiquete> uno = new ArrayList<>();
	    uno.add(t);
	    r.sellarCabecera("REEMBOLSO-PENDIENTE", 0.0, solicitante, uno);
	    solicitante.agregarTransaccion(r);
	    return r;
	}

	/**
	 * Opción B: buscar el tiquete por id en una lista simple (sin Function).
	 */
	public static Reembolso solicitar(String idTiquete,
	                                  Comprador solicitante,
	                                  String motivo,
	                                  List<Tiquete> inventarioTiquetes) {
	    if (idTiquete == null || idTiquete.isEmpty()) throw new IllegalArgumentException("idTiquete vacío");
	    Tiquete t = null;
	    for (Tiquete cand : inventarioTiquetes) {
	        if (cand != null && idTiquete.equals(cand.getIdTiquete())) { t = cand; break; }
	    }
	    if (t == null) throw new IllegalArgumentException("Tiquete no encontrado");
	    return solicitar(t, solicitante, motivo); // reutiliza la lógica de arriba
	}

	/**
	 * Resuelve la solicitud. Política:
	 *  - Si cancelación es por administrador: (base + cargo%) - emisión fija.
	 *  - Si es por organizador: reembolsa base.
	 */
	public static Reembolso resolver(Reembolso solicitud,
	                                 usuario.Administrador admin,
	                                 boolean cancelacionPorAdministrador,
	                                 double cuotaEmisionFija) {
	    if (solicitud == null) throw new IllegalArgumentException("Solicitud nula");
	    if (solicitud.estado != EstadoReembolso.PENDIENTE) throw new IllegalStateException("Solicitud ya resuelta");

	    Tiquete t = solicitud.tiquetesComprados.get(0);
	    double precioBase = t.getPrecio();
	    double monto;
	    if (cancelacionPerAdministrador) {
	        double cargoPct = admin.getCargoServicio();
	        double conCargo = precioBase + (precioBase * cargoPct);
	        monto = Math.max(0.0, conCargo - cuotaEmisionFija);
	    } else {
	        monto = precioBase;
	    }

	    // Abonar saldo (int)
	    solicitud.usuario.abonarSaldo((int)Math.round(monto));

	    // Marcar y liberar cupos
	    t.marcarAnulado();
	    if (t instanceof TiqueteSimple ts) {
	        Evento e = ts.evento();
	        Localidad l = ts.localidad();
	        e.liberarCupos(1);                          // asegúrate de tener este método
	        if (l instanceof evento.venue.LocalidadBasica lb) {
	            lb.liberar(1);                          // ya lo tienes
	        }
	        // TODO: si era numerado, libera el asiento concreto
	    } else if (t instanceof TiqueteCompuesto comp) {
	        for (TiqueteSimple ts : comp.componentes()) {
	            Evento e = ts.evento();
	            Localidad l = ts.localidad();
	            e.liberarCupos(1);
	            if (l instanceof evento.venue.LocalidadBasica lb) {
	                lb.liberar(1);
	            }
	            // TODO: si era palco o numerado, libera palco/asiento
	        }
	    }

	    solicitud.cantidad = monto;              // usas este campo como monto reembolsado
	    solicitud.estado = EstadoReembolso.APROBADO;
	    solicitud.tipoPago = "REEMBOLSO-APROBADO";
	    solicitud.montoTotal = monto;
	    return solicitud;
	}
	
}

