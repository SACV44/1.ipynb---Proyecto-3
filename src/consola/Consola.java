package consola;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import evento.Evento;
import evento.GestorEventos;
import evento.venue.Venue;
import usuario.Administrador;
import usuario.comprador.Organizador;


	

public class Consola {

	  public static void main(String[] args) throws Exception {
		  
		  pruebaAprobacionVenue();
		  pruebaCrearEventoConLocalidad();
		  pruebaReservaEventos();

	  }
		  
	// ****************************************************** PRUEBA 1 **********************************************************************
	  private static void pruebaAprobacionVenue() throws Exception {
		 
		  
		  //Objetivo: Que un venue propuesto quede en estado aprobado por el administrador y pase al catálogo usable.
		  //Resultado esperado: venue.getEstado() debe ser true; el venue pasa de Venue.getVenuesPendientes() a Venue.getVenuesAprobados()
		  
		// 1) Crear actores
          Administrador admin = new Administrador( "Ramón", "Valdéz", LocalDate.of(1990,1,1),"admin1", "pass", "admin@tiquetera.com",
              0.10, 4, 5_000.0,                  // cargoServicio=10%, tope=4, costoEmisionFijo=$5000
              new HashMap<>()
          );

          Organizador org = new Organizador("La Popis", "Mesa", LocalDate.of(1995,5,5),"org1", "pass", "org@correo.com");
		  
		  
          System.out.println("Admin creado? " + (admin != null));
          if (admin != null) {
              System.out.println("  adminId=" + admin.getAdminId() + ", login=" + admin.getLogin());
          }

          System.out.println("Organizador creado? " + (org != null));
          if (org != null) {
              System.out.println("  orgId=" + org.getIdentificacion() + ", login=" + org.getLogin());
          }
		  
          
          //2) Proponer Venue
          
          
          String venueId = "VEN-001";
          String msg = GestorEventos.proponerVenue(
              org, venueId, "Calle 123", 1000, Arrays.asList("No fumar en gradas")
          );
          System.out.println("Propuesta: " + msg);
          
          
          // 3) Se busca en la lista de pendientes
          Venue propuesto = null;
          for (Venue v : Venue.getVenuesPendientes()) {
              if (v != null && venueId.equals(v.getVenueId())) {
                  propuesto = v;
                  break;
              }
          }
          if (propuesto == null) {
              throw new IllegalStateException("No se encontró el venue propuesto: " + venueId);
          }
          
          
          
          String aprob = GestorEventos.aprobarVenue(admin, admin.getAdminId(), propuesto);
          System.out.println("Aprobación: " + aprob);
          
          
          boolean enAprobados = Venue.getVenuesAprobados().contains(propuesto);
          boolean enPendientes = Venue.getVenuesPendientes().contains(propuesto);

          System.out.println("Estado venue: " + propuesto.getEstado());
          System.out.println("En lista aprobados: " + enAprobados);
          System.out.println("Sigue en pendientes: " + enPendientes);

          if (propuesto.getEstado() && enAprobados && !enPendientes) {
              System.out.println("APROBOOOOOO");
          } else {
              System.out.println("FALLO");
          }
	  }
	  
	  
	  //********************************************** PRUEBA 2 *******************************************************************************
	  
	  
	  private static void pruebaCrearEventoConLocalidad() throws Exception {	  
	  
		  //Objetivo: Poder crear un Evento en modo BORRADOR asociado a un Venue aprobado, y agregarle una LocalidadBasica.
		  
		  // 1) Inicialización de actores	
		  
		  String venueId = "VEN-001";
	        Venue venue = null;
	        for (Venue v : Venue.getVenuesAprobados()) {
	            if (v != null && venueId.equals(v.getVenueId())) { 
	            	venue = v; 
	            		break; 
	            	}
	        }
	        if (venue == null) throw new Exception("\"No se encontró el venue aprobado: \" + venueId");
	  
	  
	  
	        Organizador org = new Organizador("El Chavo", "Delocho", LocalDate.of(1995,5,5), "org2", "pass", "org2@correo.com");
	  
	  
	        // 2) Crear Evento borrador
	        
	        String idEvento = "EV-001";
	        LocalDate fecha = LocalDate.of(2025, 11, 10);
	        LocalTime hora = LocalTime.of(20, 0);   
	        int capacidadEvento = 300;

	        String msjBorrador = GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, capacidadEvento);
	        System.out.println("Crear borrador: " + msjBorrador);
	  
	  
	        // 3) Buscar en eventos borrador
	        
	        Evento ev = null;
	        for (Evento e : Evento.getEventosBorrador()) {
	            if (e != null && idEvento.equals(e.getIdEvento())) { 
	            	ev = e; 
	            	break; 
	            	}
	        }
	        if (ev == null) throw new Exception("No se encontró el evento en borrador: " + idEvento);
	  
	  
	  
	        // 4) Asociar localidad básica
	        
	        String idLocalidad = "LOC-A";
	        double precio = 120_000.0;
	        int capacidadLocalidad = 150;

	        String msjLoc = GestorEventos.asociarLocalidadBasica(idLocalidad, precio, ev, capacidadLocalidad);
	        System.out.println("Asociar localidad: " + msjLoc);
	  
	  
	  
	        boolean enBorradores = Evento.getEventosBorrador().contains(ev);
	        boolean venueOk = ev.getVenueAsignado() != null && venueId.equals(ev.getVenueAsignado().getVenueId());
	        boolean unaLocalidad = ev.getLocalidades() != null && ev.getLocalidades().size() == 1;
	        boolean esBasica = unaLocalidad && "BASICA".equals(ev.getLocalidades().get(0).getTipo());

	        System.out.println("Evento en borradores: " + enBorradores);
	        System.out.println("Venue asociado correcto: " + venueOk);
	        System.out.println("Cantidad de localidades: " + ev.getLocalidades().size());
	        System.out.println("Tipo de localidad[0]: " + ev.getLocalidades().get(0).getTipo());
	  
	  
	  
	        if (enBorradores && venueOk && unaLocalidad && esBasica) {
	            System.out.println("PASO");
	        } else {
	            System.out.println("NOP");
	        }
	  }

	  
	  
	  
	  //*************************************************** PRUEBA 3*********************************************************************
	        
	        //Objetivo: Intentar crear dos eventos en el mismo Venue y misma fecha. Debe fallar el segundo porque el venue ya está ocupado ese día.
	  
	  
	   private static void pruebaReservaEventos() throws Exception {
		   
		   
		   	String venueId = "VEN-001";
	        Venue venue = null;
	        for (Venue v : Venue.getVenuesAprobados()) {
	            if (v != null && venueId.equals(v.getVenueId())) { 
	            	venue = v; 
	            	break; 
	            	}
	        }
	        if (venue == null) throw new Exception("No se encontró el venue aprobado: " + venueId);
	  
	  
	        // 2) Organizador 
	        Organizador org = new Organizador("A", "Paz", LocalDate.of(1993, 3, 3),"orgReserva", "pass", "org.reserva@correo.com");
	        
	        

	        // 3) Primer evento 
	        String id1 = "EV-RES-1";
	        LocalDate fecha = LocalDate.of(2025, 11, 12);
	        LocalTime hora1 = LocalTime.of(18, 0);
	        int capacidad = 200;

	        String m1 = GestorEventos.crearBorradorEvento(org, "musical", id1, venue, fecha, hora1, capacidad);
	        System.out.println("1er borrador: " + m1);
	        
	        boolean creado1 = false;
	        for (Evento e : Evento.getEventosBorrador()) {
	            if (e != null && id1.equals(e.getIdEvento())) { 
	            	creado1 = true;
	            	break; 
	            	}
	        }
	        System.out.println("Evento 1 en borradores: " + creado1);
	        
	        
	        // 4) Segundo Evento
	        String id2 = "EV-RES-2";
	        LocalTime hora2 = LocalTime.of(20, 0);
            String m2 = GestorEventos.crearBorradorEvento(org, "cultural", id2, venue, fecha, hora2, capacidad);
            System.out.println("FALLO");


	        
	  }  
	  
}
	



