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
import usuario.Usuario; //A

public class Cliente extends Comprador {
	// Funciona el fork?
	public Cliente(String nombre, String apellidos, LocalDate fechaNacimiento, String login, String password,
			String correo) throws Exception {
		super(nombre, apellidos, fechaNacimiento, login, password, correo);
	}
	
	@Override
	public JSONObject toJSON() {
	    JSONObject json = new JSONObject();
	    json.put("nombre", getNombre());
	    json.put("apellidos", getApellidos());
	    json.put("fechaNacimiento", getFechaNacimiento().toString());
	    json.put("login", getLogin());
	    json.put("password", getPassword());
	    json.put("correo", getCorreo());
	    return json;
	}
	
	
}
