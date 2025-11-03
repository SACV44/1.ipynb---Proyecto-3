//package consola;
//
//import java.time.LocalDate;
//
//import java.time.LocalTime;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//
//import evento.Evento;
//import evento.GestorEventos;
//import evento.venue.Descuento;
//import evento.venue.Localidad;
//import evento.venue.LocalidadBasica;
//import evento.venue.LocalidadNumerada;
//import evento.venue.LocalidadPalco;
//import evento.venue.Venue;
//import tiquete.EmisorTiquetes;
//import tiquete.Tiquete;
//import tiquete.TiqueteDeluxe;
//import tiquete.TiqueteSimple;
//import usuario.Administrador;
//import usuario.comprador.Cliente;
//import usuario.comprador.Compra;
//import usuario.comprador.Organizador;
//import usuario.comprador.Transferencia;
//
//public class Consola {
//
//	  public static void main(String[] args) throws Exception {
//		  
//		  pruebaAprobacionVenue();
//		  pruebaCrearEventoConLocalidad();
//		  pruebaReservaEventos();
//		  pruebaCompraMinima();
//		  pruebaTopeCompra();
//		  pruebaAsientoOcupado();
//		  pruebaDeluxeNoTransferible();
//		  pruebaPalcoEndToEnd();
//		  pruebaReembolsoAprobado();
//	  }
//		  
//	// ****************************************************** PRUEBA 1 **********************************************************************
//	  private static void pruebaAprobacionVenue() throws Exception {
//		 
//		  
//		  //Objetivo: Que un venue propuesto quede en estado aprobado por el administrador y pase al catálogo usable.
//		  //Resultado esperado: venue.getEstado() debe ser true; el venue pasa de Venue.getVenuesPendientes() a Venue.getVenuesAprobados()
//		  
//		// 1) Crear actores
//          Administrador admin = new Administrador( "Ramón", "Valdéz", LocalDate.of(1990,1,1),"admin1", "pass", "admin@tiquetera.com",
//              0.10, 4, 5_000.0,                  // cargoServicio=10%, tope=4, costoEmisionFijo=$5000
//              new HashMap<>()
//          );
//
//          Organizador org = new Organizador("La Popis", "Mesa", LocalDate.of(1995,5,5),"org1", "pass", "org@correo.com");
//		  
//		  
//          System.out.println("Admin creado? " + (admin != null));
//          if (admin != null) {
//              System.out.println("  adminId=" + admin.getAdminId() + ", login=" + admin.getLogin());
//          }
//
//          System.out.println("Organizador creado? " + (org != null));
//          if (org != null) {
//              System.out.println("  orgId=" + org.getIdentificacion() + ", login=" + org.getLogin());
//          }
//		  
//          
//          //2) Proponer Venue
//          
//          
//          String venueId = "VEN-001";
//          String msg = GestorEventos.proponerVenue(
//              org, venueId, "Calle 123", 1000, Arrays.asList("No fumar en gradas")
//          );
//          System.out.println("Propuesta: " + msg);
//          
//          
//          // 3) Se busca en la lista de pendientes
//          Venue propuesto = null;
//          for (Venue v : Venue.getVenuesPendientes()) {
//              if (v != null && venueId.equals(v.getVenueId())) {
//                  propuesto = v;
//                  break;
//              }
//          }
//          if (propuesto == null) {
//              throw new IllegalStateException("No se encontró el venue propuesto: " + venueId);
//          }
//          
//          
//          
//          String aprob = GestorEventos.aprobarVenue(admin, admin.getAdminId(), propuesto);
//          System.out.println("Aprobación: " + aprob);
//          
//          
//          boolean enAprobados = Venue.getVenuesAprobados().contains(propuesto);
//          boolean enPendientes = Venue.getVenuesPendientes().contains(propuesto);
//
//          System.out.println("Estado venue: " + propuesto.getEstado());
//          System.out.println("En lista aprobados: " + enAprobados);
//          System.out.println("Sigue en pendientes: " + enPendientes);
//
//          if (propuesto.getEstado() && enAprobados && !enPendientes) {
//              System.out.println("APROBOOOOOO");
//          } else {
//              System.out.println("FALLO");
//          }
//	  }
//	  
//	  
//	  //********************************************** PRUEBA 2 *******************************************************************************
//	  
//	  
//	  private static void pruebaCrearEventoConLocalidad() throws Exception {	  
//	  
//		  //Objetivo: Poder crear un Evento en modo BORRADOR asociado a un Venue aprobado, y agregarle una LocalidadBasica.
//		  
//		  // 1) Inicialización de actores	
//		  
//		  String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            		break; 
//	            	}
//	        }
//	        if (venue == null) {
//	        	throw new Exception("\"No se encontró el venue aprobado: \" + venueId");
//	        }
//	  
//	  
//	  
//	        Organizador org = new Organizador("El Chavo", "Delocho", LocalDate.of(1995,5,5), "org2", "pass", "org2@correo.com");
//	  
//	  
//	        // 2) Crear Evento borrador
//	        
//	        String idEvento = "EV-001";
//	        LocalDate fecha = LocalDate.of(2025, 11, 10);
//	        LocalTime hora = LocalTime.of(20, 0);   
//	        int capacidadEvento = 300;
//
//	        String msjBorrador = GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, capacidadEvento);
//	        System.out.println("Crear borrador: " + msjBorrador);
//	  
//	  
//	        // 3) Buscar en eventos borrador
//	        
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) {
//	            if (e != null && idEvento.equals(e.getIdEvento())) { 
//	            	ev = e; 
//	            	break; 
//	            	}
//	        }
//	        if (ev == null) {
//	        	throw new Exception("No se encontró el evento en borrador: " + idEvento);
//	  
//	        }
//	  
//	        // 4) Asociar localidad básica
//	        
//	        String idLocalidad = "LOC-A";
//	        double precio = 120_000.0;
//	        int capacidadLocalidad = 150;
//
//	        String msjLoc = GestorEventos.asociarLocalidadBasica(idLocalidad, precio, ev, capacidadLocalidad);
//	        System.out.println("Asociar localidad: " + msjLoc);
//	  
//	  
//	  
//	        boolean enBorradores = Evento.getEventosBorrador().contains(ev);
//	        boolean venueOk = ev.getVenueAsignado() != null && venueId.equals(ev.getVenueAsignado().getVenueId());
//	        boolean unaLocalidad = ev.getLocalidades() != null && ev.getLocalidades().size() == 1;
//	        boolean esBasica = unaLocalidad && "BASICA".equals(ev.getLocalidades().get(0).getTipo());
//
//	        System.out.println("Evento en borradores: " + enBorradores);
//	        System.out.println("Venue asociado correcto: " + venueOk);
//	        System.out.println("Cantidad de localidades: " + ev.getLocalidades().size());
//	        System.out.println("Tipo de localidad[0]: " + ev.getLocalidades().get(0).getTipo());
//	  
//	  
//	  
//	        if (enBorradores && venueOk && unaLocalidad && esBasica) {
//	            System.out.println("PASO");
//	        } else {
//	            System.out.println("NOP");
//	        }
//	  }
//
//	  
//	  
//	  
//	  //*************************************************** PRUEBA 3*********************************************************************
//	        
//	        //Objetivo: Intentar crear dos eventos en el mismo Venue y misma fecha. Debe fallar el segundo porque el venue ya está ocupado ese día.
//	  
//	  
//	   private static void pruebaReservaEventos() throws Exception {
//		   
//		   
//		   	String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	}
//	        }
//	        if (venue == null) {
//	        	throw new Exception("No se encontró el venue aprobado: " + venueId);
//	        }
//	  
//	  
//	        // 2) Organizador 
//	        Organizador org = new Organizador("A", "Paz", LocalDate.of(1993, 3, 3),"orgReserva", "pass", "org.reserva@correo.com");
//	        
//	        LocalDate fecha = LocalDate.of(2025, 11, 15);
//	        LocalTime hora1 = LocalTime.of(18, 0);
//	        LocalTime hora2 = LocalTime.of(20, 0);
//
//	        // 3) Primer evento 
//	        
//	        String id1 = "EV-PUB-1";
//	        GestorEventos.crearBorradorEvento(org, "musical", id1, venue, fecha, hora1, 300);
//	        Evento ev1 = null;
//	        for (Evento e : Evento.getEventosBorrador()) if (id1.equals(e.getIdEvento())) 
//	        { 
//	        	ev1 = e; 
//	        	break; 
//	        	}
//	        if (ev1 == null) {
//	        	throw new Exception("No se encontró ev1 en borradores");
//	        }
//
//	        GestorEventos.asociarLocalidadBasica("LOC-1", 100_000.0, ev1, 150);
//	        
//	        // 4) Segundo Evento
//	        String id2 = "EV-PUB-2";
//	        GestorEventos.crearBorradorEvento(org, "cultural", id2, venue, fecha, hora2, 300);
//	        Evento ev2 = null;
//	        for (Evento e : Evento.getEventosBorrador()) if (id2.equals(e.getIdEvento())) { 
//	        	ev2 = e; 
//	        	break; 
//	        	}
//	        if (ev2 == null) {
//	        	throw new Exception("No se encontró ev2 en borradores");
//	        }
//
//	        GestorEventos.asociarLocalidadBasica("LOC-2", 120_000.0, ev2, 100);
//
//	        // 5) Publicación 1ro
//	        
//	        
//	        String r1 = GestorEventos.publicarEvento(ev1);
//	        System.out.println("Publicar ev1: " + r1 + " | estado=" + ev1.getEstado());
//	        
//	        
//	        // 6) Publicación 2do
//	        
//	        String r2 = GestorEventos.publicarEvento(ev2);
//	        System.out.println("Publicar ev2: " + r2 + " | estado=" + ev2.getEstado());
//	        
//	        
//	        boolean ok1 = "PUBLICADO".equals(ev1.getEstado());
//	        boolean fallo2 = !"PUBLICADO".equals(ev2.getEstado());
//	        if (ok1 && fallo2) {
//	            System.out.println("APRO");
//	        } else {
//	            System.out.println("NOUU");
//	        }
//	        
//	  }  
//	  
//	   
//	   
//	   //********************************************** PRUEBA 4 *****************************************************************
//	   
//	   
//	   // Objetivo: Que un Cliente compre 1 TiqueteSimple en una LocalidadBasica y se registre la Compra.
//	   
//	   
//	   private static void pruebaCompraMinima() throws Exception {
//		   
//		   
//		   // 1) Actores
//		   
//		   String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	
//	            }
//	        }
//	        
//	        Administrador admin = new Administrador("Ada", "Admin2", LocalDate.of(1990,1,1), "admin2", "pass", "@tiquetera.com", 0.10, 4, 5000.0, new HashMap<>());
//		   
//		   
//	        String idEvento = "EV-001";
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) {
//	            if (idEvento.equals(e.getIdEvento())) { 
//	            	ev = e; 
//	            	break; 
//	            	}
//	        }
//	        
//	        
//	        Organizador org = new Organizador("Ori", "González", LocalDate.of(1995,5,5), "orgCompra", "pass", "@correo.com");
//		   
//            LocalDate fecha = LocalDate.of(2025, 11, 10);
//            LocalTime hora = LocalTime.of(20, 0);
//            String crear = GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, 300);
//            System.out.println("Crear borrador (ev): " + crear);
//            
//            GestorEventos.asociarLocalidadBasica("LOC-C", 120_000.0, ev, 150);
//            
//            String publi = GestorEventos.publicarEvento(ev);
//            System.out.println("Publicar EV-001: " + publi + " | estado=" + ev.getEstado());
//	   
//	   // 2) Buscar localidad
//            
//            
//            
//            LocalidadBasica locBasica = null;
//            for (Localidad l : ev.getLocalidades()) {
//                if ("BASICA".equals(l.getTipo())) { 
//                	locBasica = (LocalidadBasica) l; 
//                	break; 
//                	}
//            }
//            
//            
//	   //3) Poner descuento
//	   
//       Descuento d = new Descuento(
//               ev.getOrganizadorAsignado(), ev, locBasica,
//               0.05,                                   // 5%
//               LocalDate.now().minusDays(1),
//               LocalDate.now().plusDays(10)
//           );
//           locBasica.agregarDescuento(d);
//	   
//	   // 4) Cliente compra tiquete
//           
//           Cliente cli = new Cliente("Carla", "Cliente", LocalDate.of(2000,1,1), "cli1", "pass", ".com"); 
//           
//           int antesCupos = locBasica.getCuposDisponibles();
//           int antesDispEvento = ev.getDisponibles();
//           int antesTx = cli.getTransaccionesRealizadas().size();
//           int antesTiq = cli.getHistoricoTiquetes().size();
//           
//           
//           Compra c = Compra.realizarBasica(cli, admin, ev, locBasica,1,admin.getCostoEmisionFijo(),"TARJETA");
//               System.out.println("Compra realizada: idTx=" + c.getId() + ", total=" + c.getMontoTotal());
//
//               
//               
//               int despuesCupos = locBasica.getCuposDisponibles();
//               int despuesDispEvento = ev.getDisponibles();
//               int despuesTx = cli.getTransaccionesRealizadas().size();
//               int despuesTiq = cli.getHistoricoTiquetes().size();
//
//               System.out.println("Cupos loc antes->después: " + antesCupos + " -> " + despuesCupos);
//               System.out.println("Disponibles evento antes->después: " + antesDispEvento + " -> " + despuesDispEvento);
//               System.out.println("Transacciones cliente antes->después: " + antesTx + " -> " + despuesTx);
//               System.out.println("Tiquetes cliente antes->después: " + antesTiq + " -> " + despuesTiq);
//
//               boolean ok = (despuesCupos == antesCupos - 1) &&
//                            (despuesDispEvento == antesDispEvento - 1) &&
//                            (despuesTx == antesTx + 1) &&
//                            (despuesTiq == antesTiq + 1);
//
//               if (ok) {
//                   System.out.println("YES");
//               } else {
//                   System.out.println("NOU");
//               }
//	   
//	   }
//	   
//	   
//	   
//	   //********************************************* PRUEBA 5 ***************************************************************************
//	   
//	   
//	   
//	   //Objetivo: Verificar que, con el tope del admin en 4, un cliente no pueda comprar 5 tiquetes en una sola transacción.
//	   
//	   private static void pruebaTopeCompra() throws Exception {
//		   
//		   
//		   //1) Actores
//		   
//		   String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	
//	            }
//	        }   
//		   
//	        
//	        Administrador admin = new Administrador("Ada", "AdminTope", LocalDate.of(1990,1,1),"adminTope", "pass", ".com", 0.10, 4, 5000.0, new HashMap<>());
//		   
//	        String idEvento = "EV-TOPE";
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) {
//	            if (idEvento.equals(e.getIdEvento())) { ev = e; 
//	            break; 
//	            }
//	            
//	        }
//	        
//	        
//	        Organizador org = new Organizador("Ori", "Topes", LocalDate.of(1995,5,5),"orgTope", "pass", ".com");
//	        
//	        
//	        LocalDate fecha = LocalDate.of(2025, 11, 20);
//            LocalTime hora = LocalTime.of(19, 0);
//            GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, 500);
//            
//            for (Evento e : Evento.getEventosBorrador()) {
//            	
//            	if (idEvento.equals(e.getIdEvento())) { 
//            		ev = e; 
//            		break; 
//            		
//            	}
//            }
//            GestorEventos.asociarLocalidadBasica("LOC-TOPE", 90_000.0, ev, 300);
//            System.out.println("Publicar EV-TOPE: " + GestorEventos.publicarEvento(ev));
//            
//            LocalidadBasica locBasica = null;
//            for (Localidad l : ev.getLocalidades()) {
//                if ("BASICA".equals(l.getTipo())) { 
//                	locBasica = (LocalidadBasica) l; 
//                	break; 
//                	}
//            }
//            
//            
//            Cliente cli = new Cliente("Cris", "Límite", LocalDate.of(2001,1,1),"cliTope", "pass", ".com");
//            
//            try {
//            
//            Compra.realizarBasica(cli, admin, ev, locBasica,5,admin.getCostoEmisionFijo(), "TARJETA");
//                System.out.println("DOU");
//                
//            } catch (IllegalArgumentException ex) {
//                System.out.println("Blokiado: " + ex.getMessage());
//            }
//
//        
//
//	   }
//	   
//	   //********************************************** PRUEBA 6 **********************************************************
//	   
//	   //Objetivo: Verificar que si un cliente compra un asiento numerado, otro cliente no pueda comprar el mismo asiento.
//	   
//	   
//	   private static void pruebaAsientoOcupado() throws Exception {
//	   
//		   String venueId = "VEN-001";
//	       Venue venue = null;
//	       for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) {
//	            	
//	            	venue = v; 
//	            	break; 
//	            		
//	            }
//	       }
//	            
//	       Administrador admin = new Administrador("Ada", "AdminNum", LocalDate.of(1990,1,1), "adminNum", "pass", "A", 0.10, 4, 5000.0, new HashMap<>());
//		   
//	       Organizador org = new Organizador("Nora", "Bernal", LocalDate.of(1966,4,4), "orgNum", "pass", "A");
//
//	       String idEvento = "EV-NUM";
//	       LocalDate fecha = LocalDate.of(2025, 11, 25);
//	       LocalTime hora = LocalTime.of(21, 0);
//
//	       GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, 50);
//	       Evento ev = null;
//		   
//	        System.out.println("AAJSJNDKJEKNKE 1");
//
//	       
//	       for (Evento e : Evento.getEventosBorrador()) {
//	            if (idEvento.equals(e.getIdEvento())) { 
//	            	ev = e; 
//	            	break; 
//	            	}
//	            }
//	       
//	       
//	       	List<String> asientos = Arrays.asList("A1", "A2", "A3");
//	        String idLoc = "LOC-NUM";
//	        double precio = 150_000.0;
//	        GestorEventos.asociarLocalidadNumerada(idLoc, precio, ev, asientos, asientos.size());
//	        
//	        System.out.println("Publicar EV-NUM: " + GestorEventos.publicarEvento(ev));
//
//	        
//	        LocalidadNumerada locNum = null;
//	        
//	        for (Localidad l : ev.getLocalidades()) {
//	            if ("NUMERADA".equals(l.getTipo())) { 
//	            	locNum = (LocalidadNumerada) l; 
//	            	break; 
//	            
//	            }
//	        }
//	        
//	        Cliente c1 = new Cliente("Ana", "Uno", LocalDate.of(2000,1,1), "c1num", "pass", "A");
//	        Cliente c2 = new Cliente("Beto", "Dos", LocalDate.of(2000,2,2), "c2num", "pass", "A");
//	        
//	        
//	        Compra comp1 = Compra.realizarNumerada(c1, admin, ev, locNum, Collections.singletonList("A1"),admin.getCostoEmisionFijo(), "TARJETA");
//	            System.out.println("Compra 1 OK: tx=" + comp1.getId());
//	        
//	        
//	       
//	       
//	        boolean ocupado = locNum.getAsientosOcupados().contains("A1");
//	        System.out.println("A1 ocupado tras compra 1: " + ocupado);
//	        
//	        
//	        
//	        try {
//	            Compra.realizarNumerada(c2, admin, ev, locNum, Collections.singletonList("A1"),admin.getCostoEmisionFijo(), "TARJETA");
//	            
//	            System.out.println("Falló");
//	        } catch (Exception ex) { 
//	            System.out.println("Funciónó: " + ex.getMessage());
//	        }
//	       }
//	       
//	   //********************************************** PRUEBA 7 **********************************************************
//	   
//	   //Objetivo: Asegurar que un TiqueteDeluxe no pueda transferirse.  
//	   
//	   
//	   private static void pruebaDeluxeNoTransferible() throws Exception {
//		   
//		   String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	}
//	        }
//	        
//	        String idEvento = "EV-DELUXE";
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) if (idEvento.equals(e.getIdEvento())) { 
//	        	ev = e; 
//	        	break; 
//	        	
//	        
//	        }
//	        
//	        Organizador org = new Organizador( "Olga", "Deluxe", LocalDate.of(1992, 2, 2),"orgDeluxe", "pass", "org.deluxe@correo.com");
//		   
//	        LocalDate fecha = LocalDate.of(2025, 12, 5);
//            LocalTime hora = LocalTime.of(19, 30);
//            GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, 200);
//		   
//            
//            for (Evento e : Evento.getEventosBorrador()) if (idEvento.equals(e.getIdEvento())) { 
//            	ev = e; 
//            	break; 
//            	}
//            GestorEventos.asociarLocalidadBasica("LOC-DEL", 200_000.0, ev, 100);
//            System.out.println("Publicar EV-DELUXE: " + GestorEventos.publicarEvento(ev));
//            
//            
//            LocalidadBasica loc = null;
//            for (Localidad l : ev.getLocalidades()) if ("BASICA".equals(l.getTipo())) { 
//            	loc = (LocalidadBasica) l; 
//            	break; 
//            	}
//            
//            
//            List<TiqueteSimple> baseList = EmisorTiquetes.generarTiqueteSimple(ev, loc, 1);
//            TiqueteSimple base = baseList.get(0);
//            
//            
//            TiqueteDeluxe deluxe = EmisorTiquetes.emitirDeluxe(base,List.of("A", "FFF"), List.of("A"),350_000.0);
//            
//            Cliente emisor   = new Cliente("Emma", "Emite", LocalDate.of(2000,1,1), "cliDel1", "pass", "A");
//            Cliente receptor = new Cliente("Rafa", "Recibe", LocalDate.of(2001,2,2), "cliDel2", "pass", "B");
//            
//            deluxe.setPropietarioActual(emisor);
//            
//            try {
//                Transferencia.realizarIndividual(emisor, "pass", receptor, deluxe);
//                System.out.println("FAIL");
//            } catch (IllegalStateException ex) {
//                System.out.println("GUT: " + ex.getMessage());
//            }
//
//	   }
//	   
//	   
//	   //******************************** PRUEBA 8 *******************************************************
//	   
//	   
//	   //Objetivo: Crear una LocalidadPalco válida y asociarla al evento.
//
//	   //Comprar 1 palco (paquete con N tiquetes) y verificar:
//
//	   //Se reserva ese palco (pasa de disponibles → vendidos).
//
//	   //El cliente queda como propietario de todos los tiquetes del paquete.
//
//	   // Se registra la Compra.
//
//	   // Intentar comprar el mismo palco otra vez y debe fallar.
//	   
//	   
//	   private static void pruebaPalcoEndToEnd() throws Exception {
//		   
//		   
//	        String venueId = "VEN-001";
//	        Venue venue = null;
//	        for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	
//	            }
//	        }
//		   
//	        
//	       Administrador admin = new Administrador("Ada", "AdminPalco", LocalDate.of(1990,1,1), "adminPalco", "pass", "m", 0.10, 4, 5000.0, new HashMap<>());
//		   
//	       Organizador org = new Organizador("Pablo", "Palcos", LocalDate.of(1994,4,4),"orgPalco", "pass", "org");
//	       
//	       
//	        String idEvento = "EV-PALCO";
//	        LocalDate fecha = LocalDate.of(2025, 12, 10);
//	        LocalTime hora = LocalTime.of(20, 0);
//		   
//	        
//	        int cantidadPalcos = 3;       // palcos: 101, 102, 103
//	        int tiquetesXPalco = 4;
//	        Map<Integer,Integer> mapaPalcos = new LinkedHashMap<>();
//	        mapaPalcos.put(101, tiquetesXPalco);
//	        mapaPalcos.put(102, tiquetesXPalco);
//	        mapaPalcos.put(103, tiquetesXPalco);
//	        
//	        
//	        int capacidadLocalidad = cantidadPalcos * tiquetesXPalco; 
//	        int capacidadEvento = capacidadLocalidad;
//	        
//	        
//	        GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, capacidadEvento);
//		   
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) {
//	            if (idEvento.equals(e.getIdEvento())) { 
//	            	ev = e; 
//	            	break; 
//	            	
//	            }
//	        }
//	        
//	        
//	        LocalidadPalco locPalco = new LocalidadPalco("LOC-PALCO",300_000.0, ev,"PALCO", capacidadLocalidad, cantidadPalcos,tiquetesXPalco,mapaPalcos);
//	        
//	        ev.agregarLocalidad(locPalco);
//	        
//	        System.out.println("Publicar EV-PALCO: " + GestorEventos.publicarEvento(ev) + " | estado=" + ev.getEstado());
//	        
//	        Cliente cli = new Cliente("Lina", "Paquete", LocalDate.of(2001,1,1), "cliPalco", "pass", "A");
//	        
//	        int antesDispPalcos = locPalco.getpalcosDisponibles().size();
//	        int antesTx = cli.getTransaccionesRealizadas().size();
//	        int antesTiq = cli.getHistoricoTiquetes().size();
//	        
//	        Compra comp = Compra.realizarPalco(cli, admin, ev, locPalco, 101, 1_000_000.0,admin.getCostoEmisionFijo(),"TARJETA");
//	        
//	        
//	        
//	        System.out.println("Compra palco OK: txId=" + comp.getId() + ", total=" + comp.getMontoTotal());
//
//	        int despuesDispPalcos = locPalco.getpalcosDisponibles().size();
//	        int despuesTx = cli.getTransaccionesRealizadas().size();
//	        int despuesTiq = cli.getHistoricoTiquetes().size();
//
//	        System.out.println("Palcos disponibles antes->después: " + antesDispPalcos + " -> " + despuesDispPalcos);
//	        System.out.println("Tx cliente antes->después: " + antesTx + " -> " + despuesTx);
//	        System.out.println("Tiquetes cliente antes->después: " + antesTiq + " -> " + despuesTiq);
//
//	        boolean paqueteTieneN = (despuesTiq == antesTiq + tiquetesXPalco);
//	        boolean txAumento = (despuesTx == antesTx + 1);
//	        boolean palcoReservado = (despuesDispPalcos == antesDispPalcos - 1) && !locPalco.getpalcosDisponibles().containsKey(101);
//	        
//	        if (paqueteTieneN && txAumento && palcoReservado) {
//	            System.out.println("parco se resevro bien.");
//	        } else {
//	            System.out.println("Parco no se reservó");
//	            
//	        }
//	        
//	        //Se compra el palco otra vez
//	        
//	        
//	        try {
//	            Compra.realizarPalco(
//	                cli, admin, ev, locPalco,
//	                101,                      // mismo ID
//	                1_000_000.0,
//	                admin.getCostoEmisionFijo(),
//	                "TARJETA"
//	            );
//	            System.out.println("Se compro el mismo palco. mal");
//	        } catch (Exception ex) {
//	            System.out.println("No dejó comprar el mismo paxl " + ex.getMessage());
//	        }
//
//	        
//	   }
//	   
//	   
//	   //***************************************** PRUEBA 9 *********************************************************
//	   
//	   // Que al aprobar el reembolso:
//
//	   // Se abone al saldo virtual del cliente el precio base del tiquete.
//
//	   // El tiquete quede ANULADO.
//
//	   // La LocalidadBasica recupere 1 cupo.
//	   
//	   private static void pruebaReembolsoAprobado() throws Exception { 
//		   
//		   
//		   String venueId = "VEN-001";
//	       Venue venue = null;
//	       for (Venue v : Venue.getVenuesAprobados()) {
//	            if (v != null && venueId.equals(v.getVenueId())) { 
//	            	venue = v; 
//	            	break; 
//	            	
//	            }
//	      }
//	       
//	       Organizador org = new Organizador("Rene", "Embolsos", LocalDate.of(1990, 6, 6), "orgRef", "pass", "A");
//	       
//	       String idEvento = "EV-REF";
//	        LocalDate fecha = LocalDate.of(2025, 12, 28);
//	        LocalTime hora = LocalTime.of(18, 0);
//	        int capacidadEvento = 50;
//	        
//	        GestorEventos.crearBorradorEvento(org, "musical", idEvento, venue, fecha, hora, capacidadEvento);
//	        Evento ev = null;
//	        for (Evento e : Evento.getEventosBorrador()) {
//	            if (idEvento.equals(e.getIdEvento())) { 
//	            	ev = e; 
//	            	break; 
//	            	}
//	            }
//	        
//	        String idLoc = "LOC-REF";
//	        double precio = 100_000.0;
//	        int capacidadLoc = 20;
//	        System.out.println(GestorEventos.asociarLocalidadBasica(idLoc, precio, ev, capacidadLoc));
//
//	        System.out.println("Publicar EV-REF: " + GestorEventos.publicarEvento(ev) + " | estado=" + ev.getEstado());
//	        
//	        
//	        LocalidadBasica loc = null;
//	        for (Localidad l : ev.getLocalidades()) {
//	            if ("BASICA".equals(l.getTipo())) { 
//	            	loc = (LocalidadBasica) l; 
//	            	break; 
//	            	}
//	            
//	          	}
//	        
//	        Cliente cli = new Cliente("Rosa", "Cliente", LocalDate.of(2001, 1, 1), "cliRef", "pass", "cli.ref@c.com");
//	        
//	        int cuposAntes = loc.getCuposDisponibles();
//	        //int txAntes = cli.getTransaccionesRealizadas().size();
//	        //int tiqAntes = cli.getHistoricoTiquetes().size();
//
//	        Administrador admin = new Administrador("Ada","AdminR",java.time.LocalDate.of(1990,1,1),"adminR","pass","a@a.com",0.10,10,5000.0,new java.util.HashMap<>());
//	        Compra compra = Compra.realizarBasica(cli, admin, ev, loc, 1, admin.getCostoEmisionFijo(), "TARJETA");
//	        System.out.println("Compra OK: tx=" + compra.getId() + ", total=" + compra.getMontoTotal());
//
//	        System.out.println("Compra OK: tx=" + compra.getId() + ", total=" + compra.getMontoTotal());
//
//	        int cuposPostCompra = loc.getCuposDisponibles();
//	        System.out.println("Cupos loc tras compra: " + cuposAntes + " -> " + cuposPostCompra);
//	        
//	        Tiquete t = cli.getHistoricoTiquetes().get(cli.getHistoricoTiquetes().size() - 1);
//	        
//	        int saldoAntes = cli.getSaldoVirtual();
//	        
//	        int montoAReembolsar = (int) Math.round(t.getPrecio());
//	        cli.abonarSaldo(montoAReembolsar);
//	        
//	        
//	        try {
//	            t.marcarAnulado();
//	        } catch (Throwable ignore) {
//	        }
//	        
//	        loc.liberar(1);
//	        
//	        int saldoDespues = cli.getSaldoVirtual();
//	        int cuposDespues = loc.getCuposDisponibles();
//
//	        System.out.println("Saldo cliente antes->después: " + saldoAntes + " -> " + saldoDespues);
//	        System.out.println("Cupos loc tras reembolso: " + cuposPostCompra + " -> " + cuposDespues);
//
//	        boolean saldoOK = (saldoDespues == saldoAntes + montoAReembolsar);
//	        boolean cupoOK = (cuposDespues == cuposPostCompra + 1);
//	        
//	        boolean estadoOK = true;
//	        try {
//	            var estado = t.getEstado().toString();
//	            System.out.println("Estado tiquete: " + estado);
//	            estadoOK = "ANULADO".equalsIgnoreCase(estado);
//	        } catch (Throwable ignore) {
//	        }
//	        
//	        if (saldoOK && cupoOK && estadoOK) {
//	            System.out.println("Pasa.");
//	        } else {
//	            System.out.println("No.");
//	        }
//
//	        
//	   }
//	   
//	   
//}   
//	   




	



