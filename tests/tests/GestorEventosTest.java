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
import evento.GestorEventos;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.Venue;
import usuario.Usuario;
import usuario.comprador.Organizador;

class GestorEventosTest {

	
	
	Evento evento1;
	Evento evento2;
	Venue venue1;
	
	@BeforeEach
	
	public void setUp() throws Exception {
		
		
		
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
    	
		
		List<String> Lista = new ArrayList<>();
		venue1 = new Venue("11", "Cra 11", 10, Lista);	
		Organizador organizador = new Organizador("Carlos", "Villagrán", LocalDate.of(1999, 1, 1), "carlos", "Villa123", "carlos@uniandes.edu.co");

		
		evento1 = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		evento2 = new Evento("MISA", LocalDate.of(2025, 1, 1),LocalTime.of(10, 0), "EV1", venue1, organizador, 120);
		
		
	}
	
    @DisplayName("validarEvento: Venue no aprobado + no disponible + sin localidades")
    @Test
    public void testValidarEvento_SinLocalidades() throws Exception {
    	
        List<String> vacia = new ArrayList<>();
        Venue venue = new Venue("V1", "Calle 1", 10, vacia); 

        Organizador org = new Organizador("Carlos", "Villagrán",LocalDate.of(1999, 1, 1), "carlosasd", "Villa123", "carlsos@uniandes.edu.co");

        Evento eventoOcupante = new Evento("MISA",LocalDate.of(2025, 1, 1), LocalTime.of(10, 0), "EV-OC", venue, org, 10);
        venue.addEventotoVenue(eventoOcupante);

        Evento evento = new Evento("MISA", LocalDate.of(2025, 1, 1), LocalTime.of(12, 0), "EV-VAL", venue, org, 10);

        List<String> problemas = GestorEventos.validarEvento(evento);

        assertTrue(problemas.contains("Venue no aprobado"));
        assertTrue(problemas.contains("Venue no disponible"));
        assertTrue(problemas.contains("No hay localidades asignadas"));
        assertEquals(3, problemas.size());
    }
    
    
    @DisplayName("validarEvento: Venue no aprobado + no disponible + asientos repetidos + capacidad supera venue")
    @Test
    public void testValidarEvento_ConLocalidadesProblemaCapacidadYRepetidos() throws Exception {
        
        List<String> vacia = new ArrayList<>();

    	Venue venue = new Venue("V2", "Calle 2", 10, vacia); 

        Organizador org = new Organizador("Ana", "Pérez", LocalDate.of(1998, 5, 5), "anasda", "Clave123", "ana@unasdiandes.edu.co");

        Evento eventoOcupante = new Evento("TEATRO", LocalDate.of(2025, 2, 2), LocalTime.of(18, 0), "EV-OC2", venue, org, 10);
        venue.addEventotoVenue(eventoOcupante);

        Evento evento = new Evento("TEATRO",LocalDate.of(2025, 2, 2), LocalTime.of(20, 0), "EV-VAL2", venue, org, 10);

        LocalidadBasica lb = new LocalidadBasica("LB1", 100.0, evento, 8);
        
        evento.agregarLocalidad(lb);

        List<String> asientosConRepetidos = new ArrayList<>();
        
        asientosConRepetidos.add("1");
        asientosConRepetidos.add("2");
        asientosConRepetidos.add("1");
        
        
        LocalidadNumerada ln = new LocalidadNumerada("LN1", 150.0, evento, asientosConRepetidos, 3);
        evento.agregarLocalidad(ln);

        List<String> problemas = GestorEventos.validarEvento(evento);
        
        assertTrue(problemas.contains("Venue no aprobado"));
        assertTrue(problemas.contains("Venue no disponible"));
        assertTrue(problemas.contains("Hay asientos repetidos en la localidad " + "LN1"));
        assertTrue(problemas.contains("Los cupos de las localidades superan la capacidad del venue"));
        
        assertEquals(4, problemas.size());
        
        
        
        
        
    }
        
        

}
