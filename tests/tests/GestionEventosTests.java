package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.GestorEventos;
import evento.venue.Venue;
import usuario.Administrador;
import usuario.Usuario;
import usuario.comprador.Organizador;

class GestionEventosTests {

    @Test
    public void aprobarVenue() throws Exception {

    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
    	
    	Map<String, Double> sobrecargosPorTipo = new HashMap<>();

    	
    	Administrador admin = new Administrador("John", "TheBaptist",LocalDate.of(1990, 1, 1),"ada", "pwd", "j@.com", 0.12, 6,2500.0, sobrecargosPorTipo);

        Venue v = new Venue("V1", "Calle 1 #1-01", 1000, List.of());
        v.addPropuestaVenue();
        assertFalse(v.getEstado());

        String msg = GestorEventos.aprobarVenue(admin, admin.getAdminId(), v);

        assertTrue(v.getEstado(), "Venue debe quedar aprobado");
        assertTrue(Venue.getVenuesAprobados().contains(v), "Debe estar en aprobados");
        assertFalse(Venue.getVenuesPendientes().contains(v), "No debe seguir en pendientes");
        assertTrue(msg.toLowerCase().contains("aprobado"));
    }
    
    
    
    @DisplayName("Crear Borrador con Venue Aprobado y free date")
    @Test
    
    public void crearBorrador() throws Exception {
        
    	
    	Organizador org = new Organizador("Grace", "Hopper", LocalDate.of(1991, 2, 2), "grace", "pwd", "grace@.com");

        Venue v = new Venue("V10", "Teatro Colón", 1000, List.of());
        v.cambiarEstadoAprobado(); 
        LocalDate fecha = LocalDate.of(2025, 11, 3);
        LocalTime hora  = LocalTime.of(20, 0);

        String msg = GestorEventos.crearBorradorEvento(org, "Concierto", "100", v, fecha, hora, 1000);

        assertTrue(v.getEstado());
        assertTrue(Venue.getVenuesAprobados().contains(v));
        assertFalse(Venue.getVenuesPendientes().contains(v));
        assertTrue(msg.contains("100"));
    }
    
    
    @DisplayName("Crear borrador pero Venue no ha sido aprobado")
    @Test
    
    public void crearBorrador2() throws Exception {
    	
    	
    	
        Organizador org = new Organizador("Ivan","Ivanovich", LocalDate.of(1992,3,3), "vs","pwd","ev@ex.com");
        Venue v = new Venue("VEN-11","Auditorio",500,List.of());

        assertThrows(Exception.class, () -> GestorEventos.crearBorradorEvento(org, "Charla", "101", v,LocalDate.of(2025,11,3), LocalTime.of(20,0), 500));
    }
    
    
    
    @DisplayName("Agrega una localidad básica y se rechaza un id duplicado")
    @Test
    
    
    public void agregarLocalidadBasica() throws Exception {
    	
    	
        Organizador org = new Organizador("Ilos","Tuos", LocalDate.of(1993,4,4),"il","pwd","a.com");
        Venue v = new Venue("V20","Sala Pequeña",120,List.of());
        v.cambiarEstadoAprobado();

        GestorEventos.crearBorradorEvento(org, "Teatro", "200", v,LocalDate.of(2023,2,2), LocalTime.of(19,30),120);
        
        
        Evento eve = Evento.getEventosBorrador().getFirst();
        
        for (Evento e : Evento.getEventosBorrador()) {
            if ("EV100".equals(e.getIdEvento())) {
                eve = e;
                break;
            }
        }
        
        Evento ev = eve;
        


        String r1 = GestorEventos.asociarLocalidadBasica("PLATEA", 70000.0, ev, 80);
        assertTrue(r1.contains("PLATEA"));
        assertEquals(1, ev.getLocalidades().size());

        assertThrows(Exception.class, () -> GestorEventos.asociarLocalidadBasica("PLATEA", 80000.0, ev, 20));

    }
    
    
    @Test
    @DisplayName("Agregar una localidad numerada y un palco y revisa la capacidad")
    
    public void agregarLocalidadNumerdaPalco() throws Exception {
    	
    	Organizador org = new Organizador("AAA","AAA", LocalDate.of(1994,5,5), "AAA","pwd","AScom");
        Venue v = new Venue("VEN-21","Centro",120,List.of());
        v.cambiarEstadoAprobado();

        GestorEventos.crearBorradorEvento(org, "Teatro", "201", v,LocalDate.of(2023,2,2), LocalTime.of(19,30),120);

        
        Evento ev = null;
        for (Evento e : Evento.getEventosBorrador()) {
            if ("201".equals(e.getIdEvento())) { 
            	ev = e; 
            break; 
            }
        }
        
        assertNotNull(ev);

        String r1 = GestorEventos.asociarLocalidadBasica("GEN", 50000.0, ev, 60);
        assertTrue(r1.contains("GEN"));

        List<String> asientos70 = new ArrayList<>();
        for (int i = 1; i <= 70; i++) asientos70.add("A"+i);

        Evento evFinal = ev; 
        assertThrows(Exception.class, () -> GestorEventos.asociarLocalidadNumerada("NUM", 90000.0, evFinal, asientos70, 70));

        List<String> asientos60 = new ArrayList<>();
        for (int i = 1; i <= 60; i++) asientos60.add("B"+i);

        String r2 = GestorEventos.asociarLocalidadNumerada("NUM", 90000.0, ev, asientos60, 60);
        assertTrue(r2.contains("NUM"));

        Map<Integer,Integer> palcos = Map.of(1,10, 2,10); // 20
        assertThrows(Exception.class, () -> GestorEventos.asociarLocalidadPalco("PAL", 200000.0, evFinal, 20, 2, 10, palcos)
        );
    }
    
    
    
    @Test
    public void publicarEvento() throws Exception {
        Organizador org = new Organizador("Ala","Chaval", LocalDate.of(1996,7,7),"ala","pwd",".com");
        Venue v = new Venue("V30","Arena",2000,List.of());
        v.cambiarEstadoAprobado();

        GestorEventos.crearBorradorEvento(org, "Concierto", "E0", v, LocalDate.of(2023,2,2), LocalTime.of(18,0),2000);
        
        Evento ev = null;
        for (Evento e : Evento.getEventosBorrador()) {
            if ("E0".equals(e.getIdEvento())) { 
            	ev = e; 
            break; 
            }
        }
        
        

        GestorEventos.asociarLocalidadBasica("GENERAL", 90000.0, ev, 1500);
        List<String> asientos = new ArrayList<>();
        for (int i = 1; i <= 500; i++) { 
        	asientos.add("A"+i);
        	
        }
        GestorEventos.asociarLocalidadNumerada("PLATEA", 150000.0, ev, asientos, 500);

        String msg = GestorEventos.publicarEvento(ev);

        assertEquals("PUBLICADO", ev.getEstado());
        assertTrue(Evento.getEventosPublicados().contains(ev));
        assertFalse(Evento.getEventosBorrador().contains(ev));
        assertTrue(msg.toLowerCase().contains("publicado"));
    }
    
    
    
    @Test
    @DisplayName("Falla al publicar evento")
    
    public void publicarEvento2() throws Exception {
        Organizador org = new Organizador("Barbara","Liskov", LocalDate.of(1997,8,8), "bliskov","pwd","substitution@gmai..com");
        Venue v = new Venue("V31","Centro",100,List.of());
        v.cambiarEstadoAprobado();

        GestorEventos.crearBorradorEvento(org, "Feria", "E0", v,LocalDate.now().plusDays(15), LocalTime.of(10,0),100);
        
        Evento eve = null;
        for (Evento e : Evento.getEventosBorrador()) {
            if ("E0".equals(e.getIdEvento())) { 
            	eve = e; 
            break; 
            }
        }
        
        Evento ev = eve;

        String msg1 = GestorEventos.publicarEvento(ev);
        assertTrue(msg1.toLowerCase().contains("no ha sido publicado"));

        GestorEventos.asociarLocalidadBasica("A", 40000.0, ev, 60);
        List<String> b60 = new ArrayList<>();
        for (int i = 1; i <= 60; i++) {
        	b60.add("B"+i);
        }
        
        assertThrows(Exception.class, () -> GestorEventos.asociarLocalidadNumerada("B", 60000.0, ev, b60, 60));
    }

}
    
    
    	
    	

    



