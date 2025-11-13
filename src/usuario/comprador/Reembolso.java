package usuario.comprador;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import evento.Evento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import tiquete.*;
import tiquete.Tiquete.EstadoTiquete;
import usuario.Administrador;

public class Reembolso extends Transaccion {
	
	public enum EstadoReembolso { PENDIENTE, APROBADO, RECHAZADO } // si no lo tenías ya

	private EstadoReembolso estado;   // nuevo si no existe
	private String motivo;
	protected double cantidad;
	
	private Reembolso() { /* usar factories */ }

    // ----- 4.1) Solicitar con objeto Tiquete -----
    public static Reembolso solicitar(Tiquete t, Comprador solicitante, String motivo) {
        if (t == null) {
        	throw new IllegalArgumentException("Tiquete nulo");
        }
        if (t.getPropietarioActual() != solicitante) {
        	throw new SecurityException("No eres dueño del tiquete");
        }
        if (t.getEstado() == EstadoTiquete.ANULADO) {
        	throw new IllegalStateException("El tiquete ya está anulado");
        }

        Reembolso r = new Reembolso();
        r.estado = EstadoReembolso.PENDIENTE;
        r.motivo = (motivo == null ? "" : motivo);
        List<Tiquete> uno = new ArrayList<>();
        uno.add(t);
        r.sellarCabecera("REEMBOLSO-PENDIENTE", 0.0, solicitante, uno);
        solicitante.agregarTransaccion(r);
        return r;
    }

    // ----- 4.2) Solicitar buscando por id en una lista -----
    public static Reembolso solicitar(String idTiquete, Comprador solicitante, String motivo, List<Tiquete> inventario) {
        if (idTiquete == null || idTiquete.isEmpty()) {
        	throw new IllegalArgumentException("idTiquete vacío");
        }
        Tiquete t = null;
        if (inventario != null) {
            for (Tiquete cand : inventario) {
                if (cand != null && idTiquete.equals(cand.getIdTiquete())) {
                	t = cand; break; 
                }
            }
        }
        if (t == null) throw new IllegalArgumentException("Tiquete no encontrado");
        Reembolso r = new Reembolso();
        r.sellarCabecera("REEMBOLSO", t.getPrecio(), solicitante, List.of(t));
        r.motivo = motivo;
        r.estado = EstadoReembolso.PENDIENTE;

        solicitante.agregarTransaccion(r);

 
        Map<String,Object> reg = new HashMap<>();
        reg.put("idTransaccion", r.getId());
        reg.put("fechaHora", r.getFechaHora());
        reg.put("fecha", r.getFecha());
        reg.put("tipoPago", r.getTipoPago());
        reg.put("montoTotal", r.getMontoTotal());
        reg.put("usuario", r.getUsuario());
        reg.put("tiquetesComprados", r.getTiquetesComprados());
        reg.put("evento", r.getEvento());

        finanzas.GestorFinanciero.registrarTransaccion(reg);

        return r;
    }

    // ----- 4.3) Resolver solicitud -----
    public static Reembolso resolver(Reembolso solicitud, Administrador admin, boolean cancelacionPorAdministrador, double cuotaEmisionFija) throws Exception {
        if (solicitud == null) {
        	throw new IllegalArgumentException("Solicitud nula");
        }
        if (solicitud.estado != EstadoReembolso.PENDIENTE) {
        	throw new IllegalStateException("Solicitud ya resuelta");
        }

        Tiquete t = solicitud.tiquetesComprados.get(0);
        double precioBase = t.getPrecio();
        double monto;

        if (cancelacionPorAdministrador) {
            double cargoPct = admin.getCargoServicio();
            double conCargo = precioBase + (precioBase * cargoPct);
            monto = Math.max(0.0, conCargo - cuotaEmisionFija);
        } else {
            monto = precioBase;
        }

        // Abona saldo
        solicitud.usuario.abonarSaldo((int)Math.round(monto));

        // Anula y libera cupos/ocupación
        t.marcarAnulado();
        if (t instanceof TiqueteSimple ts) {
            Evento e = ts.getEventoAsociado();
            Localidad l = ts.getLocalidadTiquete();
            e.liberarCupos(1); // agrega si no lo tienes
            if (l instanceof LocalidadBasica lb) {
                lb.liberar(1);
            } else if (l instanceof LocalidadNumerada ln) {
                ln.liberarAsiento(((TiqueteNumerado) t).getIdAsiento());
            }
        } else if (t instanceof TiqueteCompuesto comp) {
            for (TiqueteSimple ts : comp.getTiquetes()) {
                Evento e = ts.getEventoAsociado();
                Localidad l = ts.getLocalidadTiquete();
                e.liberarCupos(1);
                if (l instanceof LocalidadBasica lb) {
                    lb.liberar(1);
                } else if (l instanceof LocalidadNumerada ln) {
                    if (ts instanceof TiqueteNumerado tn) {
                    	ln.liberarAsiento(tn.getIdAsiento());
                    }
                } else if (l instanceof LocalidadPalco lp && t instanceof TiqueteEntradaMultipleLugar pkg) {
                    lp.liberarPalco(pkg.getIdPalco()); 
                }
            }
        }

        // Sellar
        solicitud.cantidad = monto;
        solicitud.estado = EstadoReembolso.APROBADO;
        solicitud.tipoPago = "REEMBOLSO-APROBADO";
        solicitud.montoTotal = monto;

        // TODO finanzas: postear reembolso / abono saldo
        return solicitud;
    }

	    public EstadoReembolso getEstado() {
	    	return estado; 
	    }
	    public String getMotivo() {
	    	return motivo; 
	    }
}
	

