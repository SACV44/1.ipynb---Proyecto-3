package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.venue.Venue;
import usuario.Usuario;
import usuario.comprador.Organizador;

class VenueTests {

	Venue venue1;
	Venue venue2;
	
	
	@BeforeEach

	public void setUp() throws Exception {
		
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
	
		List<String> Lista = new ArrayList<>();
		venue1 = new Venue("11", "Cra 11", 10, Lista);	
		
		venue2 = new Venue("1", "Cra 1", 10, Lista);	
	
	}
	
	
	//******************************************************** TESTS UNITARIOS ***************************************************************
	
	
	@DisplayName("Cambiar Estado A Aprobado cuando this.estado == true")
	@Test
	void testCambiarEstadoAprobado1() throws Exception {
	
		
		
		venue1.cambiarEstadoAprobado();
		
		assertThrows(Exception.class, ()-> venue1.cambiarEstadoAprobado());
		
	
	}
	
	@DisplayName("Cambiar Estado A Aprobado cuando this.estado == false")
	@Test
	
	public void testCambiarEstadoAprobado2() throws Exception {
		

		venue1.cambiarEstadoAprobado();
		
		
		assertTrue(Venue.getVenuesAprobados().contains(venue1));
		assertTrue(!Venue.getVenuesPendientes().contains(venue1));
		
		
		
	}
	
	@DisplayName("Añadir propuesta de Venue")
	@Test
	
	public void testAddPropuestaVenue1() throws Exception {
		
		venue1.addPropuestaVenue();
		
		assertTrue(Venue.getVenuesPendientes().contains(venue1));
		
		
		
	}
	
	
	@DisplayName("Añadir propuesta de Venue cuando this.estado == true")
	@Test
	
	public void testAddPropuestaVenue2() throws Exception {
		
		venue1.cambiarEstadoAprobado();
		
		assertThrows(Exception.class, ()-> venue1.addPropuestaVenue());
		
		
		
	}
	
	@DisplayName("Añadir propuesta de Venue cuando ya ha sido propuesto")
	@Test
	
	public void testAddPropuestaVenue3() throws Exception {
		
		venue1.addPropuestaVenue();
		
		assertThrows(Exception.class, ()-> venue1.addPropuestaVenue());
		
		
	}
	


	
	@DisplayName("AddEventoToVenue")
	@Test
	
	
	public void testAddEventoToVenue1() throws Exception {
		
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");
		Evento evento = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		venue1.addEventotoVenue(evento);
		
		
		assertTrue(venue1.getEventosAsociados().contains(evento));
		
		
	}
	
	
	@DisplayName("AddEventoToVenue cuando el Venue del evento no corresponde al venue sobre el que se invoca el método")
	@Test
	
	
	public void testAddEventoToVenue2() throws Exception {
		
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");
		Evento evento = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		assertThrows(Exception.class, ()-> venue2.addEventotoVenue(evento));
		
		
	}
	
	@DisplayName("AddEventoToVenue cuando el evento ya está registrado en el venue")
	@Test
	
	
	public void testAddEventoToVenue3() throws Exception {
		
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");
		Evento evento = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		
		venue1.addEventotoVenue(evento);
		
		
		assertThrows(Exception.class, ()-> venue1.addEventotoVenue(evento));
		
		
	}
	
	@DisplayName("Buscar disponibilidad")
	@Test
	
	public void testBuscarDisponibilidad() throws Exception {
		
		
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");
		
		Evento evento = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		venue1.addEventotoVenue(evento);
		
		assertFalse(venue1.buscarDisponibilidad(LocalDate.of(2025, 1, 1)));
		
		
	}
	
	@AfterEach
	
	public void finishUp() {
		
		Venue.getVenuesAprobados().clear();
		Venue.getVenuesPendientes().clear();
		
	}
	
	//***********************************************************************************************************************************************

}
