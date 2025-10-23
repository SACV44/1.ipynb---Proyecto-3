package usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Usuario {
	
	private String nombre;
	private String apellidos;
	private LocalDate fechaNacimiento;
	private String login;
	private String password;
	private String correo;
	
	private static List<String> loginsRegistrados = new ArrayList<String>();
	private static List<String> correosRegistrados = new ArrayList<String>();
	
	public Usuario(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super();
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.fechaNacimiento = fechaNacimiento;
		
		if (loginsRegistrados.contains(login)) {
			throw new Exception("El login ingresado ya está en uso");
		} else {
			this.login = login;
		}
		
		this.password = password;
		
		if (correosRegistrados.contains(correo)) {
			throw new Exception ("El correo ingresado ya se encuentra en uso");
		} else {
			this.correo = correo;
		} 
		
	}
	
	public boolean verificarPassword(char[] intento) {
	    if (intento == null) return false;
	    // Construye un String temporal SIN dejar el char[] suelto
	    String intentoStr = new String(intento);
	    try {
	        return equalsConstantTime(this.password, intentoStr);
	    } finally {
	        // Limpia el char[] (mejor higiene)
	        java.util.Arrays.fill(intento, '\0');
	    }
	}

	/** Sobrecarga por conveniencia (si alguna llamada usa String). */
	public boolean verificarPassword(String intento) {
	    if (intento == null) return false;
	    return equalsConstantTime(this.password, intento);
	}

	/** Comparación "constant-time-ish" para reducir ataques de tiempo. */
	private static boolean equalsConstantTime(String a, String b) {
	    if (a == null || b == null) return false;
	    int la = a.length();
	    int lb = b.length();
	    int diff = la ^ lb; // si longitudes distintas, seguirá comparando para no “delatarse”
	    int len = Math.min(la, lb);
	    for (int i = 0; i < len; i++) {
	        diff |= (a.charAt(i) ^ b.charAt(i));
	    }
	    // Recorre el resto si alguna es más larga
	    for (int i = len; i < la; i++) diff |= (a.charAt(i) ^ 0);
	    for (int i = len; i < lb; i++) diff |= (b.charAt(i) ^ 0);
	    return diff == 0;
	}


	public String getNombre() {
		return nombre;
	}


	public String getApellidos() {
		return apellidos;
	}


	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}


	public String getLogin() {
		return login;
	}


	public String getPassword() {
		return password;
	}


	public String getCorreo() {
		return correo;
	}
	
	
	
}
