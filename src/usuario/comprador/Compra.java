package usuario.comprador;

import java.util.List;

import evento.Evento;
import tiquete.Tiquete;

import evento.venue.*;
import tiquete.*;
import usuario.Administrador;
import java.util.*;

public class Compra extends Transaccion {
	
	private static void verificarTope(Administrador admin, int unidades) { 
	    int tope = admin.getMaxTiquetesTransaccion();
	    if (tope > 0 && unidades > tope) {
	    		throw new IllegalArgumentException("Se excede el tope máximo por transacción: " + tope);
	    	}
	}

	private static double totalConCargos(List<? extends Tiquete> tiqs, Administrador admin, double cuotaEmisionFija, Localidad localidadRef) {   
	    double cargoPct = admin.getCargoServicio(); // ej: 0.10
	    double dctoPct = 0.0;
	    if (localidadRef.getDescuento() != 0.0) {
	    		dctoPct = localidadRef.getDescuento();
	    }

	    double total = 0.0;
	    for (Tiquete t : tiqs) {
	        double base = t.getPrecio() * (1.0 - dctoPct);
	        double conCargo = base + (base * cargoPct);
	        total += conCargo + cuotaEmisionFija;
	    }
	    return total;
	}

	private static void cobrar(Comprador c, String medioPago, double total) {  
	    if (medioPago != null && medioPago.equalsIgnoreCase("SALDO")) {
	        c.debitarSaldo((int) Math.round(total));
	    } // Si es pasarela externa, se asume OK (mock)
	}

	private static void asignarPropietario(List<? extends Tiquete> ts, Comprador dueño) {
	    for (Tiquete t : ts) {
	    		t.setPropietarioActual(dueño);
	    	}
	}

	private static Compra registrar(Comprador comprador, String medioPago, double total, List<? extends Tiquete> emitidos, Evento evento) {
	    Compra tx = new Compra();
	    tx.sellarCabecera(medioPago, total, comprador, emitidos);
	    
	    comprador.agregarTransaccion(tx);
	    for (Tiquete t : emitidos) {
	    		comprador.agregarTiquete(t);
	    	}
	    double gananciaAdmin = finanzas.GestorFinanciero.calcularGananciaAdmin(total, emitidos);
	    double gananciaOrg = finanzas.GestorFinanciero.calcularGananciaOrganizador(total, emitidos);
	    
	    Map<String, Object> registro = new HashMap<>();    //Nuevo para finanzas
	    registro.put("idTransaccion", tx.getId());
	    registro.put("fechaHora", tx.getFechaHora());
	    registro.put("fecha", tx.getFecha());
	    registro.put("tipoPago", tx.getTipoPago());
	    registro.put("montoTotal", tx.getMontoTotal());
	    registro.put("usuario", tx.getUsuario());
	    registro.put("tiquetesComprados", tx.getTiquetesComprados());
	    registro.put("evento", evento);
	    registro.put("Organizador login", evento.getOrganizadorAsignado().getLogin());
	    registro.put("Ganancias admin", gananciaAdmin);
	    registro.put("Ganancias org", gananciaOrg);


	    finanzas.GestorFinanciero.registrarTransaccion(registro);
	    
	    return tx;
	}

	// ---------- FACTORIES PÚBLICAS ----------

	// BÁSICA: N entradas simples
	public static Compra realizarBasica(Comprador comprador, Administrador admin, Evento evento, LocalidadBasica loc, int cantidad, double cuotaEmisionFija, String medioPago) throws Exception {
	    if (cantidad <= 0) {
	    		throw new IllegalArgumentException("Cantidad debe ser mayor a 0");
	    }
	    verificarTope(admin, cantidad);
	    List<TiqueteSimple> generados = EmisorTiquetes.generarTiqueteSimple(evento, loc, cantidad);
	    asignarPropietario(generados, comprador);
	    double total = totalConCargos(generados, admin, cuotaEmisionFija, loc);
	    cobrar(comprador, medioPago, total);
	    return registrar(comprador, medioPago, total, generados, evento);
	}

	// NUMERADA: asientos específicos
	public static Compra realizarNumerada(Comprador comprador, Administrador admin, Evento evento, LocalidadNumerada loc, List<String> asientos, double cuotaEmisionFija, String medioPago) throws Exception {   
	    if (asientos == null || asientos.isEmpty()) {
	    		throw new IllegalArgumentException("Asientos vacíos");
	    	}
	    verificarTope(admin, asientos.size());
	    List<TiqueteNumerado> generados = EmisorTiquetes.generarTiqueteNumerado(evento, loc, asientos);
	    asignarPropietario(generados, comprador);
	    double total = totalConCargos(generados, admin, cuotaEmisionFija, loc);
	    cobrar(comprador, medioPago, total);
	    return registrar(comprador, medioPago, total, generados, evento);
	}

	// PALCO (múltiple por lugar): el tope cuenta 1 por paquete
	public static Compra realizarPalco(Comprador comprador, Administrador admin, Evento evento, LocalidadPalco loc, int idPalco, double precioPaquete, double cuotaEmisionFija, String medioPago) throws Exception {
	    verificarTope(admin, 1);
	    TiqueteEntradaMultipleLugar paquete = EmisorTiquetes.emitirPalco(evento, loc, idPalco, precioPaquete);
	    for (Tiquete tik: paquete.getTiquetes()) {
	    		tik.setPropietarioActual(comprador);
	    }
	    double total = totalConCargos(paquete.getTiquetes(), admin, cuotaEmisionFija, loc);
	    cobrar(comprador, medioPago, total);
	    return registrar(comprador, medioPago, total, paquete.getTiquetes(), evento);
	}

	// PASE TEMPORADA (múltiple por evento): tope cuenta 1 por paquete
	public static List<Compra> realizarPaseTemporada(Comprador comprador, Administrador admin, List<Evento> eventos, Map<Evento,Integer> cantidadesPorEvento, double precioPaquete, double cuotaEmisionFija, String medioPago) throws Exception {
	    if (eventos == null || eventos.isEmpty()) {
	    		throw new IllegalArgumentException("Eventos vacíos");
	    }
	    verificarTope(admin, 1);
	    TiqueteEntradaMultipleEvento paquete = EmisorTiquetes.emitirPaseTemporada(eventos, cantidadesPorEvento, precioPaquete);
	    
	    double totalAcumulado = 0.0;
	    List<TiqueteSimple> tiks = paquete.getTiquetes();
	    List<Compra> registros = new ArrayList<>();
	    
	    for (Evento evento: eventos) {
	    		
	    		double totalEvento = 0.0;
	    		List<TiqueteSimple> tiquetes = new ArrayList<>();
	    	
		    for (TiqueteSimple tik: tiks) {
		    	
		    		if (tik.getEventoAsociado() == evento) {
		    			tiquetes.add(tik);
		    			tik.setPropietarioActual(comprador);
		 
		    			double cargoPct = admin.getCargoServicio(); // ej: 0.10
		    		    double dctoPct = 0.0;
		    		    if (tik.getLocalidadTiquete().getDescuento() != 0.0) {
		    		    		dctoPct = tik.getLocalidadTiquete().getDescuento();
		    		    }
		
		    		    double base = tik.getPrecio() * (1.0 - dctoPct);
		    		    double conCargo = base + (base * cargoPct);
		    		    totalAcumulado += conCargo + cuotaEmisionFija;  
		    		    totalEvento += conCargo + cuotaEmisionFija;  
		    		}  
		    }
		    
		    registros.add(registrar(comprador, medioPago, totalEvento, tiquetes, evento));
		    
	    }
	    cobrar(comprador, medioPago, totalAcumulado);
	    return registros;
	}
	
	
}
