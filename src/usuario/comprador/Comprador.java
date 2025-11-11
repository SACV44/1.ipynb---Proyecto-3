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
	
	private int saldoVirtual;
	
	private List<Transaccion> transaccionesRealizadas;
	private List<Tiquete> historicoTiquetes;
	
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
	
	public void abonarSaldo(int monto) {     
	    if (monto < 0) throw new IllegalArgumentException("Monto negativo");
	    this.saldoVirtual += monto;
	}
	
	public void debitarSaldo(int monto) {          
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
	
	public static void main(String[] args) {
	    CentralPersistencia.cargarTodo();

	    Console console = System.console();
	    BufferedReader br = (console == null) ? new java.io.BufferedReader(new java.io.InputStreamReader(System.in)): null;

	    System.out.println("=== BOLETAMASTER - CONSOLA CLIENTE ===");
	    String login = readLine(console, br, "Usuario: ");
	    String pass  = readLine(console, br, "Contraseña: ");

	    Comprador comp = CentralPersistencia.getUsuarioPersistencia().validarComprador(login, pass);

	    if (comp == null) {
	        System.out.println("Credenciales inválidas. Fin del programa.");
	        return;
	    }

	    int opcion = -1;
	    while (opcion != 0) {
	        System.out.println("""
	            \n--- MENÚ CLIENTE ---
	            1. Ver mis tiquetes
	            2. Publicar oferta en Marketplace
	            3. Ver ofertas
	            4. Hacer contraoferta
	            5. Ver saldo virtual
	            0. Salir
	            """);
	        opcion = readInt(console, br, "Seleccione una opción: ");

	        try {
	            switch (opcion) {
	                case 1 -> verMisTiquetes(comp);
	                case 2 -> publicarOferta(comp, console, br);
	                case 3 -> System.out.println(reventa.LogReventa.getRegistro());
	                case 4 -> contraofertar(comp, console, br);
	                case 5 -> System.out.println("Saldo actual: " + comp.getSaldoVirtual());
	                case 0 -> System.out.println("Saliendo...");
	                default -> System.out.println("Opción inválida.");
	            }
	        } catch (Exception e) {
	            System.out.println("Error: " + e.getMessage());
	        }
	    }

	    CentralPersistencia.guardarTodo();
	    System.out.println("Cambios guardados. Hasta pronto!");
	}

	// ===== flujos =====
	private static void verMisTiquetes(Comprador comp) {
	    var lista = comp.getHistoricoTiquetes();
	    if (lista == null || lista.isEmpty()) {
	        System.out.println("No tienes tiquetes.");
	        return;
	    }
	    for (var t : lista) {
	        System.out.println("- " + t.getIdTiquete() + " | $" + t.getPrecio());
	    }
	}

	private static void publicarOferta(Comprador comp, Console c, BufferedReader br) {
	    String idTiq = readLine(c, br, "ID de tiquete a ofertar: ");
	    double precio = readDouble(c, br, "Precio de venta: ");
	    // TODO: Ver como selecionar tiquetes
	    List<Tiquete> tiquetesComp = comp.getHistoricoTiquetes();
	    Tiquete seleccionado = null;
	    for (Tiquete tiquete: tiquetesComp) {
	    	if (tiquete.getIdTiquete() == idTiq) {
	    		seleccionado = tiquete;
	    	}
	    }
	    Oferta oferta = new Oferta(seleccionado, (Cliente) comp, precio);
	    // según tu implementación, puedes registrar al log aquí si aplica:
	    LogReventa.registrarTiqueteEnLog(oferta);
	    System.out.println("Oferta creada.");
	}

	private static void contraofertar(Comprador comp, Console c, BufferedReader br) {
	    String idOferta = readLine(c, br, "ID de oferta: ");
	    double p = readDouble(c, br, "Precio contraofertado: ");
	    reventa.Contraoferta co = new Contraoferta(comp, p, idOferta);
	    co.publicarUnaContraoferta(co);
	    System.out.println("Contraoferta registrada.");
	}

	// ===== utilidades de entrada =====
	private static String readLine(Console c, BufferedReader br, String prompt) {
	    try {
	        if (c != null) {
	            return c.readLine(prompt);
	        } else {
	            System.out.print(prompt);
	            return br.readLine();
	        }
	    } catch (Exception e) {
	        return "";
	    }
	}
	private static int readInt(Console c, BufferedReader br, String prompt) {
	    while (true) {
	        try {
	            String s = readLine(c, br, prompt);
	            return Integer.parseInt(s.trim());
	        } catch (Exception e) {
	            System.out.println("Ingrese un número válido.");
	        }
	    }
	}
	private static double readDouble(Console c, BufferedReader br, String prompt) {
	    while (true) {
	        try {
	            String s = readLine(c, br, prompt);
	            return Double.parseDouble(s.trim());
	        } catch (Exception e) {
	            System.out.println("Ingrese un número (decimal) válido.");
	        }
	    }
	}
		
}
