package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import usuario.Usuario;

class UsuarioTests {

	
	
	 @DisplayName("Crear usuario y rechazar duplicados de login y correo")
	 @Test
	 
	 public void testUnicidadLoginCorreo() throws Exception {
	    Usuario u1 = new Usuario("A", "B", LocalDate.of(2000,1,1), "log1", "pass", "a@a.com");
	    assertNotNull(u1);

	    assertThrows(Exception.class, () -> new Usuario("C", "D", LocalDate.of(2000,1,1), "log1", "x", "b@b.com")
	    );

	    assertThrows(Exception.class, () -> new Usuario("E", "F", LocalDate.of(2000,1,1), "log2", "x", "a@a.com")
	    );
	 }

	
}
