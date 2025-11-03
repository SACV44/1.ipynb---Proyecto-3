package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.GestorEventos;
import evento.venue.Descuento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.Venue;
import tiquete.EmisorTiquetes;
import tiquete.Tiquete;
import tiquete.Tiquete.EstadoTiquete;
import tiquete.TiqueteSimple;
import usuario.comprador.Organizador;
import usuario.comprador.Reembolso;
import usuario.Administrador;
import usuario.Usuario;
import usuario.comprador.Comprador;

import usuario.comprador.Transferencia;

class TransaccionesVariasTests {

	
	
	 @Test
	 public void preciobase() throws Exception {
		 
		 
		 
	       	Evento.getEventosBorrador().clear(); 
	        Evento.getEventosPublicados().clear(); 
	        Venue.getVenuesAprobados().clear(); 
	        Venue.getVenuesPendientes().clear();
			
	    	Usuario.getCorreosRegistrados().clear();
	    	Usuario.getLoginsRegistrados().clear();
	    	
	        
	        
	        
	        Organizador org = new Organizador("Chavo","DelOcho",LocalDate.of(1990,1,1),"chavo","x","a");
	        
	        Venue v = new Venue("V1","Vecindad 8",200,List.of()); 
	        
	        v.cambiarEstadoAprobado();
	        
	        
	        GestorEventos.crearBorradorEvento(org,"Musical","EV1",v,LocalDate.now().plusDays(5),LocalTime.of(19,0),200);
	        
	        Evento ev = null; for (Evento e: Evento.getEventosBorrador()){ 
	        	
	        	if ("EV1".equals(e.getIdEvento())){ 
	        	ev=e; 
	        	break; 
	        	} 
	        	}
	        
	        assertNotNull(ev);
	        
	        
	        String r1 = GestorEventos.asociarLocalidadBasica("GEN",50000.0,ev,120); 
	        
	        assertTrue(r1.contains("GEN"));
	        
	        List<String> asientos = new ArrayList<>(); 
	        
	        for(int i=1;i<=80;i++) {
	        	
	        	asientos.add("A"+i);
	        }
	        
	        String r2 = GestorEventos.asociarLocalidadNumerada("PLATEA",150000.0,ev,asientos,80); 
	        
	        assertTrue(r2.contains("PLATEA"));
	        
	        LocalidadBasica lb = (LocalidadBasica) ev.getLocalidades().get(0); 
	        
	        assertEquals(50000.0, lb.getPrecio());
	        
	        LocalidadNumerada ln = (LocalidadNumerada) ev.getLocalidades().get(1); 
	        
	        assertEquals(150000.0, ln.getPrecio());
	    }
	 
	 
	 @Test
	 public void descuento() throws Exception {
		 
	     Evento.getEventosBorrador().clear(); 
	     Evento.getEventosPublicados().clear(); 
	     Venue.getVenuesAprobados().clear(); 
	     Venue.getVenuesPendientes().clear();
	     
			
	    	Usuario.getCorreosRegistrados().clear();
	    	Usuario.getLoginsRegistrados().clear();
	    	
	     
	     
	     Organizador org = new Organizador("Quico","Villagran",LocalDate.of(1990,2,2),"quico","x","b");
	     Venue v = new Venue("VEN2","Vecindad 9",100,List.of()); 
	     v.cambiarEstadoAprobado();
	     
	     GestorEventos.crearBorradorEvento(org,"Cultural","EV2",v,LocalDate.now().plusDays(3),LocalTime.of(18,0),100);
	     
	     Evento ev = null; 
	     
	     for (Evento e: Evento.getEventosBorrador()){ 
	    	 if ("EV2".equals(e.getIdEvento())){ 
	    		 ev=e; 
	    		 break; 
	    		 
	    	} } 
	     
	     assertNotNull(ev);
	     
	     
	     String r = GestorEventos.asociarLocalidadBasica("GEN",60000.0,ev,100); 
	     assertTrue(r.contains("GEN"));
	     
	     Localidad loc = ev.getLocalidades().get(0);
	     Descuento d = new Descuento(org, ev, loc, 0.2, LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
	     
	     loc.agregarDescuento(d);
	     assertEquals(0.2, loc.getDescuento());
	     loc.cancelarDescuento();
	     assertEquals(0.0, loc.getDescuento());
	 }
	 
	    @Test
	    public void compraTiquetes() throws Exception {
	    	
	    	
	        Evento.getEventosBorrador().clear(); 
	        Evento.getEventosPublicados().clear(); 
	        Venue.getVenuesAprobados().clear(); 
	        Venue.getVenuesPendientes().clear();
	        
			
	    	Usuario.getCorreosRegistrados().clear();
	    	Usuario.getLoginsRegistrados().clear();
	    	
	        
	        
	        Organizador org = new Organizador("Senora","Florinda",LocalDate.of(1985,4,4),"florinda","x","d");
	        
	        Venue v = new Venue("VEN-4","Vecindad 10",300,List.of()); v.cambiarEstadoAprobado();
	        
	        GestorEventos.crearBorradorEvento(org,"Deportivo","EV-4",v,LocalDate.now().plusDays(2),LocalTime.of(17,0),300);
	        
	        Evento ev = null; for (Evento e: Evento.getEventosBorrador()){ 
	        if ("EV-4".equals(e.getIdEvento())){ 
	        	ev=e; 
	        	break; 
	        	
	        } 
	        
	        } 
	        
	        assertNotNull(ev);
	        
	        String r = GestorEventos.asociarLocalidadBasica("GEN",40000.0,ev,300); 
	        assertTrue(r.contains("GEN"));
	        
	        LocalidadBasica lb = (LocalidadBasica) ev.getLocalidades().get(0);
	        List<TiqueteSimple> tks = EmisorTiquetes.generarTiqueteSimple(ev, lb, 3);
	        
	        assertEquals(3, tks.size());
	        assertNotEquals(tks.get(0).getIdTiquete(), tks.get(1).getIdTiquete());
	        assertEquals(297, ev.getDisponibles());
	    }
	    
	    @Test
	    public void transferirTiquete() throws Exception {
	    	
	        Evento.getEventosBorrador().clear(); 
	        Evento.getEventosPublicados().clear(); 
	        Venue.getVenuesAprobados().clear(); 
	        Venue.getVenuesPendientes().clear();
			
	    	Usuario.getCorreosRegistrados().clear();
	    	Usuario.getLoginsRegistrados().clear();
	    	
	        
	        
	        Organizador chavo = new Organizador("Chavo","DelOcho",LocalDate.of(1990,1,1),"chavo","x","a");
	        Organizador quico = new Organizador("Quico","Villagran",LocalDate.of(1990,2,2),"quico","x","b");
	        
	        Venue v = new Venue("VEN-5","Vecindad 11",200,List.of()); v.cambiarEstadoAprobado();
	        
	        GestorEventos.crearBorradorEvento(chavo,"Religioso","EV-5",v,LocalDate.now().plusDays(6),LocalTime.of(20,0),200);
	        
	        Evento ev = null; 
	        for (Evento e: Evento.getEventosBorrador()){ 
	        	if ("EV-5".equals(e.getIdEvento())){ 
	        		ev=e; 
	        		break; 
	        		} 
	        	} 
	        
	        assertNotNull(ev);
	        
	        
	        String r = GestorEventos.asociarLocalidadBasica("GEN",30000.0,ev,200); 
	        assertTrue(r.contains("GEN"));
	        
	        LocalidadBasica lb = (LocalidadBasica) ev.getLocalidades().get(0);
	        
	        List<TiqueteSimple> tks = EmisorTiquetes.generarTiqueteSimple(ev, lb, 1);
	        
	        TiqueteSimple t = tks.get(0);
	        t.setPropietarioActual(chavo);

	        List<Comprador> usuarios = Arrays.asList(chavo, quico);
	        List<Tiquete> inventario = new ArrayList<>();
	        inventario.add(t);

	        Transferencia.realizarIndividual(t.getIdTiquete(), chavo.getLogin(), "x",quico.getLogin(),usuarios,inventario);

	        assertEquals(quico, t.getPropietarioActual());     
	        
	    }
	    
	    
	    @Test
	    public void reembolso() throws Exception {
	    	
	        Evento.getEventosBorrador().clear(); 
	        Evento.getEventosPublicados().clear(); 
	        Venue.getVenuesAprobados().clear(); 
	        Venue.getVenuesPendientes().clear();
	        
	        
	        Organizador nono = new Organizador("Nono","Gordito",LocalDate.of(1991,3,3),"nono","x","e");
	        Administrador jirafales = new Administrador("Profesor","Jirafales",LocalDate.of(1970,5,5),"profe","x","f",0.1,10,2000.0, new HashMap<>());
	        
	        Venue v = new Venue("VEN-6","Escuela",100,List.of()); 
	        v.cambiarEstadoAprobado();
	        
	        GestorEventos.crearBorradorEvento(nono,"Cultural","EV-6",v,LocalDate.now().plusDays(4),LocalTime.of(16,0),100);
	        
	        Evento ev = null; 
	        for (Evento e: Evento.getEventosBorrador()){ 
	        	if ("EV-6".equals(e.getIdEvento())){ 
	        		ev=e; 
	        		break; 
	        		
	        	} } 
	        assertNotNull(ev);
	        
	        String r = GestorEventos.asociarLocalidadBasica("GEN",20000.0,ev,100); 
	        assertTrue(r.contains("GEN"));
	        
	        LocalidadBasica lb = (LocalidadBasica) ev.getLocalidades().get(0);
	        List<TiqueteSimple> tks = EmisorTiquetes.generarTiqueteSimple(ev, lb, 1);
	        TiqueteSimple t = tks.get(0);
	        
	        t.setPropietarioActual(nono);
	        assertEquals(99, ev.getDisponibles());
	        Reembolso sol = Reembolso.solicitar(t, nono, "motivo");
	        Reembolso.resolver(sol, jirafales, true, jirafales.getCostoEmisionFijo());

	        assertEquals(EstadoTiquete.ANULADO, t.getEstado());
	        assertEquals(100, ev.getDisponibles());
	        assertEquals(100, lb.getCuposDisponibles());
	    }
	 
	 


}
