package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.Venue;
import usuario.Usuario;
import usuario.comprador.Organizador;

class EventoTests {

	Evento evento1;
	
	@BeforeEach
	
	
	public void setUp() throws Exception {
		
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
		
		Evento.getEventosBorrador().clear();
		Evento.getEventosPublicados().clear();
	
		List<String> Lista = new ArrayList<>();
		Venue venue1 = new Venue("11", "Cra 11", 10, Lista);	
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");

		
		evento1 = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		
		

	
	}
	
	
	@DisplayName("Añadir evento a la lista de borradores")
	@Test
	
	
	public void testAddEventoBorrador() throws Exception {
		
		evento1.addEventoBorrador();
		
		assertTrue(Evento.getEventosBorrador().contains(evento1));
		
		
	}
	
	
	
	@DisplayName("Añadir evento a la lista de borradores cuando ya está")
	@Test
	
	
	public void testAddEventoBorrador2() throws Exception {
		
		
		evento1.addEventoBorrador();
		
		assertThrows(Exception.class, ()-> evento1.addEventoBorrador());
		
		
	}
	
	
	
	@DisplayName("Asociar localidad")
	@Test
	
	
	public void testAgregarLocalidad() throws Exception {
		
		
		Localidad localidad1 = new LocalidadBasica("PATO123", 100, evento1, 10);
		
		evento1.agregarLocalidad(localidad1);
		
		assertTrue(evento1.getLocalidades().contains(localidad1));
		
		
	}
	
	@DisplayName("Asociar localidad con id repetido")
	@Test
	
	
	public void testAgregarLocalidad2() throws Exception {
		
		Localidad localidad1 = new LocalidadBasica("PATO13", 100, evento1, 10);
		
		evento1.agregarLocalidad(localidad1);
		
		Localidad localidad2 = new LocalidadBasica("PATO13", 100, evento1, 10);
		
		assertThrows(Exception.class, () -> evento1.agregarLocalidad(localidad2));
		
		
	}
	
	
	@DisplayName("Cambiar estado del evento")
	@Test
	
	
	public void testCambiarEstado() throws Exception {
		
		evento1.addEventoBorrador();
		evento1.cambiarEstado();
		
		assertTrue(Evento.getEventosPublicados().contains(evento1));
		assertTrue(!Evento.getEventosBorrador().contains(evento1));
		
		
	}
	
	

}
