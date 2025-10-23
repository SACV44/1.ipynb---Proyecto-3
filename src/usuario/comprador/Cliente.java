package usuario.comprador;

import java.time.LocalDate;

public class Cliente extends Comprador {
	// Funciona el fork?
	public Cliente(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
	}
	
}
