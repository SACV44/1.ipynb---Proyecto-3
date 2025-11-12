package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.time.LocalDate;
import java.util.List;

import org.json.JSONObject;

import Persistencia.CentralPersistencia;
import Persistencia.EventoPersistencia;
import Persistencia.GestorFinancieroPersistencia;
import Persistencia.TiquetePersistencia;
import Persistencia.UsuarioPersistencia;
import evento.Evento;
import reventa.Contraoferta;
import reventa.LogReventa;
import reventa.Oferta;
import tiquete.Tiquete;
import tiquete.TiqueteDeluxe;
import usuario.Usuario;

public class Cliente extends Comprador {
	// Funciona el fork?
	public Cliente(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
	}
	
	// Dentro de la clase Cliente
	public static void main(String[] args) {
	  System.out.println("== Consola de CLIENTE ==");

	  // --- Rutas (ajústalas si ya tienes constantes en CentralPersistencia) ---
	  final String R_USU = "usuarios.json";
	  final String R_EVE = "eventos.json";
	  final String R_TIQ = "tiquetes.json";
	  final String R_SAL = "saldos.json";
	  final String R_TXS = "transacciones.json";

	  // --- Estado en memoria ---
	  java.util.List<Usuario> USUARIOS = new java.util.ArrayList<>();
	  java.util.List<Evento>  EVENTOS  = new java.util.ArrayList<>();
	  java.util.List<Tiquete> TIQUETES = new java.util.ArrayList<>();

	  // --- Persistencias disponibles (usando tus clases existentes) ---
	  UsuarioPersistencia            P_USU = new UsuarioPersistencia();
	  EventoPersistencia             P_EVE = new EventoPersistencia();
	  TiquetePersistencia            P_TIQ = new TiquetePersistencia();
	  GestorFinancieroPersistencia   P_FIN = new GestorFinancieroPersistencia();

	  // --- Cargar datos desde JSON ---
	  try { P_USU.cargar(R_USU, USUARIOS); } catch (Exception e) { System.out.println("WARN usuarios: " + e.getMessage()); }
	  try { P_EVE.cargar(R_EVE, EVENTOS);   } catch (Exception e) { System.out.println("WARN eventos: " + e.getMessage()); }
	  try { P_TIQ.cargar(R_TIQ, TIQUETES, EVENTOS); } catch (Exception e) { System.out.println("WARN tiquetes: " + e.getMessage()); }

	  // --- Login Cliente ---
	  java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
	  Cliente yo = null;
	  while (yo == null) {
	    try {
	      System.out.print("Email/Login: ");
	      String user = br.readLine().trim();
	      System.out.print("Password: ");
	      String pass = br.readLine().trim();

	      for (Usuario u : USUARIOS) {
	        if (u instanceof Cliente c) {
	          boolean match = user.equals(c.getLogin()) || user.equals(c.getCorreo());
	          if (match && pass.equals(c.getPassword())) { yo = c; break; }
	        }
	      }
	      if (yo == null) System.out.println("Credenciales inválidas o no eres cliente.");
	    } catch (Exception e) {
	      System.out.println("Error de entrada. Intenta de nuevo.");
	    }
	  }
	  System.out.println("Bienvenido, " + yo.getNombre());

	  // --- Menú principal ---
	  int op = -1;
	  while (op != 0) {
	    try {
	      System.out.println("\n=== MENÚ CLIENTE ===");
	      System.out.println("1. Publicar oferta (no Deluxe)");
	      System.out.println("2. Ver ofertas activas");
	      System.out.println("3. Crear contraoferta");
	      System.out.println("4. Aceptar/Rechazar contraoferta (si soy vendedor)");
	      System.out.println("5. Ver mis tiquetes");
	      System.out.println("6. Ver mi saldo");
	      System.out.println("7. Recargar saldo");
	      System.out.println("9. Guardar (usuarios/eventos/tiquetes)");
	      System.out.println("0. Salir");
	      System.out.print("> ");
	      op = Integer.parseInt(br.readLine().trim());

	      // -------------------------
	      // 1) Publicar oferta
	      // -------------------------
	      if (op == 1) {
	        System.out.print("ID del tiquete a publicar: ");
	        String idT = br.readLine().trim();
	        System.out.print("Precio inicial: ");
	        double precio = Double.parseDouble(br.readLine().trim());

	        Tiquete t = null;
	        for (Tiquete x : TIQUETES) if (idT.equals(x.getIdTiquete())) { t = x; break; }
	        if (t == null) { System.out.println("Tiquete no encontrado."); continue; }

	        // Validar propiedad
	        if (t.getPropietarioActual() == null || !yo.getLogin().equals(t.getPropietarioActual().getLogin())) {
	          System.out.println("El tiquete no es de tu propiedad."); continue;
	        }
	        // Bloquear Deluxe
	        if (t instanceof TiqueteDeluxe) {
	          System.out.println("Los tiquetes Deluxe NO se pueden publicar en marketplace."); continue;
	        }

	        // TODO: integrar Marketplace cuando esté listo:
	        try {
	          // String idOferta = Marketplace.publicarOferta(idT, yo.getLogin(), precio);
	          // System.out.println("Oferta publicada. ID: " + idOferta);

	          // Fallback temporal: registra en log si existe el método
	          // LogReventa.registrarTiqueteEnLog(new Oferta(t, yo, precio));
	          System.out.println("(TODO) Publicación de oferta: integra Marketplace.publicarOferta(...) o LogReventa.registrarTiqueteEnLog(...)");
	        } catch (Throwable ex) {
	          System.out.println("No se pudo publicar la oferta: " + ex.getMessage());
	        }
	      }

	      // -------------------------
	      // 2) Ver ofertas activas
	      // -------------------------
	      else if (op == 2) {
	        try {
	          // var activas = Marketplace.encontrarOfertasActivas();
	          // if (activas == null || activas.isEmpty()) System.out.println("(no hay ofertas activas)");
	          // else { System.out.println("-- Ofertas activas --"); for (var m : activas) System.out.println(m); }
	          System.out.println("(TODO) Listado de ofertas: integra Marketplace.encontrarOfertasActivas()");
	        } catch (Throwable ex) {
	          System.out.println("No se pudieron listar ofertas: " + ex.getMessage());
	        }
	      }

	      // -------------------------
	      // 3) Crear contraoferta
	      // -------------------------
	      else if (op == 3) {
	        System.out.print("ID de la oferta: ");
	        String idOferta = br.readLine().trim();
	        System.out.print("Precio de contraoferta: ");
	        double pr = Double.parseDouble(br.readLine().trim());

	        try {
	          // String idContra = Marketplace.crearContraoferta(idOferta, yo.getLogin(), pr);
	          // System.out.println("Contraoferta creada. ID: " + idContra);

	          // Fallback temporal:
	          // LogReventa.registrarContraoferta(new Contraoferta(yo, pr, idOferta, /*id*/ null));
	          System.out.println("(TODO) Crear contraoferta: integra Marketplace.crearContraoferta(...) o LogReventa.registrarContraoferta(...)");
	        } catch (Throwable ex) {
	          System.out.println("No se pudo crear la contraoferta: " + ex.getMessage());
	        }
	      }

	      // -------------------------
	      // 4) Aceptar/Rechazar contraoferta (si es mi oferta)
	      // -------------------------
	      else if (op == 4) {
	        System.out.print("ID contraoferta: ");
	        String idC = br.readLine().trim();
	        System.out.print("1) Aceptar  2) Rechazar: ");
	        int dec = Integer.parseInt(br.readLine().trim());

	        try {
	          if (dec == 1) {
	            // TODO flujo completo con marketplace:
	            // Marketplace.aceptarContraoferta(idC, yo.getLogin());
	            // Internamente debe:
	            // - Cerrar oferta y rechazar otras
	            // - Transferir tiquete: P_TIQ.transferirPropiedad(R_TIQ, tiqueteId, compradorLogin)
	            // - Registrar transacción: P_FIN.appendTransaccion(R_TXS, new Compra(...))
	            // - Mover saldos: P_FIN.debitar(R_SAL, comprador, monto); P_FIN.acreditar(R_SAL, vendedor, monto);
	            // - Log: aceptación + transacción
	            System.out.println("(TODO) Aceptar contraoferta: integra Marketplace.aceptarContraoferta(...) con transferencias y finanzas");
	          } else if (dec == 2) {
	            // Marketplace.rechazarContraoferta(idC, yo.getLogin());
	            // o LogReventa.registrarRechazo(idC);
	            System.out.println("(TODO) Rechazar contraoferta: integra Marketplace.rechazarContraoferta(...) o LogReventa.registrarRechazo(...)");
	          } else {
	            System.out.println("Opción inválida.");
	          }
	        } catch (Throwable ex) {
	          System.out.println("No se pudo procesar la contraoferta: " + ex.getMessage());
	        }
	      }

	      // -------------------------
	      // 5) Ver mis tiquetes
	      // -------------------------
	      else if (op == 5) {
	        boolean alguno = false;
	        for (Tiquete t : TIQUETES) {
	          if (t.getPropietarioActual() != null && yo.getLogin().equals(t.getPropietarioActual().getLogin())) {
	            System.out.printf("- %s | precio=%s | estado=%s%n",
	              t.getIdTiquete(),
	              (t.getPrecio() == null ? "-" : t.getPrecio().toString()),
	              (t.getEstado() == null ? "-" : t.getEstado())
	            );
	            alguno = true;
	          }
	        }
	        if (!alguno) System.out.println("(No tienes tiquetes).");
	      }

	      // -------------------------
	      // 6) Ver mi saldo
	      // -------------------------
	      else if (op == 6) {
	        try {
	          java.util.Map<String, java.math.BigDecimal> saldos = new java.util.HashMap<>();
	          P_FIN.cargarSaldos(R_SAL, saldos);
	          System.out.println("Saldo: " + saldos.getOrDefault(yo.getLogin(), java.math.BigDecimal.ZERO));
	        } catch (UnsupportedOperationException u) {
	          System.out.println("(TODO) Implementa cargarSaldos en GestorFinancieroPersistencia.");
	        } catch (Exception e) {
	          System.out.println("Error consultando saldo: " + e.getMessage());
	        }
	      }

	      // -------------------------
	      // 7) Recargar saldo
	      // -------------------------
	      else if (op == 7) {
	        try {
	          System.out.print("Monto a recargar: ");
	          java.math.BigDecimal monto = new java.math.BigDecimal(br.readLine().trim());
	          P_FIN.acreditar(R_SAL, yo.getLogin(), monto);
	          System.out.println("Recarga exitosa.");
	        } catch (UnsupportedOperationException u) {
	          System.out.println("(TODO) Implementa acreditar en GestorFinancieroPersistencia.");
	        } catch (Exception e) {
	          System.out.println("No se pudo recargar: " + e.getMessage());
	        }
	      }

	      // -------------------------
	      // 9) Guardar
	      // -------------------------
	      else if (op == 9) {
	        try { P_USU.salvar(R_USU, USUARIOS); } catch (Exception e) { System.out.println("No guardó usuarios: " + e.getMessage()); }
	        try { P_EVE.salvar(R_EVE, EVENTOS);   } catch (Exception e) { System.out.println("No guardó eventos: " + e.getMessage()); }
	        try { P_TIQ.salvar(R_TIQ, TIQUETES);  } catch (Exception e) { System.out.println("No guardó tiquetes: " + e.getMessage()); }
	        System.out.println("Guardado.");
	      }

	      // -------------------------
	      // 0) Salir
	      // -------------------------
	      else if (op == 0) {
	        System.out.println("Saliendo...");
	      }

	      else {
	        System.out.println("Opción inválida.");
	      }

	    } catch (NumberFormatException nfe) {
	      System.out.println("Ingresa un número válido.");
	    } catch (Exception e) {
	      System.out.println("Error de entrada.");
	    }
	  }
	}

	
}
