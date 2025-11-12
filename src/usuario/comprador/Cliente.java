package usuario.comprador;

import java.io.BufferedReader;
import java.io.Console;
import java.time.LocalDate;
import java.util.List;

import org.json.JSONObject;

import Persistencia.CentralPersistencia;
import Persistencia.UsuarioPersistencia;
import reventa.Contraoferta;
import reventa.LogReventa;
import reventa.Oferta;
import tiquete.Tiquete;

public class Cliente extends Comprador {
	// Funciona el fork?
	public Cliente(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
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

	    //CentralPersistencia.guardarTodo();
	    System.out.println("Cambios guardados. Hasta pronto!");
	    UsuarioPersistencia.guardarUsuario(this.toJSON());
	}
	public JSONObject toJSON() {
		JSONObject obj = super.toJSON(); 
		obj.put("tipo", "Cliente"); 
		return obj; }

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
