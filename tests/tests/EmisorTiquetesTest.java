package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.GestorEventos;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import evento.venue.Venue;
import tiquete.EmisorTiquetes;
import tiquete.TiqueteDeluxe;
import tiquete.TiqueteEntradaMultipleEvento;
import tiquete.TiqueteEntradaMultipleLugar;
import tiquete.TiqueteNumerado;
import tiquete.TiqueteSimple;
import usuario.Usuario;
import usuario.comprador.Organizador;

class EmisorTiquetesTest {

    Venue venue1;
    Venue venue2;
    Organizador org1;
    
    Evento evento1;
    Evento evento2;
    Evento evento3;
    
    LocalidadBasica localidadBas;
    LocalidadNumerada localidadNum;
    
    
	
	
    @BeforeEach
    public void setUp() throws Exception {
    	
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
    	
        List<String> restr = new ArrayList<>();
        venue1 = new Venue("V1", "Calle 1 #1-1", 500, restr);
        venue2 = new Venue("V2", "Calle 2 #2-2", 200, restr);
    	

        venue1.addPropuestaVenue();
        venue1.cambiarEstadoAprobado();
        venue2.addPropuestaVenue();
        venue2.cambiarEstadoAprobado();
        
        org1 = new Organizador("Ana", "Pérez", LocalDate.of(1999,1,1), "ana", "Clave123", "ana@uniandes.edu.co");

        evento1 = new Evento("CONCIERTO", LocalDate.of(2025, 1, 10), LocalTime.of(20, 0), "E1", venue1, org1, 200);
        evento1.addEventoBorrador();
        
        localidadBas = new LocalidadBasica("LB1", 100000, evento1, 100);
        evento1.agregarLocalidad(localidadBas);
        
        
        evento2 = new Evento("TEATRO", LocalDate.of(2025, 1, 12), LocalTime.of(19, 30), "E2", venue1, org1, 150);
        evento2.addEventoBorrador();
        
        evento3 = new Evento("DEBATE", LocalDate.of(2025, 2, 1), LocalTime.of(18, 0), "E3", venue2, org1, 10);
        evento3.addEventoBorrador();
        
        List<String> asientos = new ArrayList<>();
        asientos.add("A1");
        asientos.add("A2");
        asientos.add("A3");
        asientos.add("A4");
        asientos.add("A5");
        
        localidadNum = new LocalidadNumerada("LN1", 150000, evento1, new ArrayList<>(asientos), 5); 
         	
    }
	
	
	
	
    @DisplayName("generarTiqueteSimple: genera 3 tiquetes y descuenta cupos en evento y localidad")
    @Test

    
    public void testGenerarTiqueteSimple() throws Exception {
    	
    	List<TiqueteSimple> lista = EmisorTiquetes.generarTiqueteSimple(evento1, localidadBas, 3);
    	
    	
    	assertEquals(3, lista.size());
    	assertEquals(97, localidadBas.getCuposDisponibles());
    	assertEquals(197, evento1.getDisponibles());
    	
    }
    
    
    
    @DisplayName("generarTiqueteSimple: falla si la localidad no pertenece al evento")
    @Test
    
    public void testGenerarTiqueteSimple2() throws Exception {
    	
        LocalidadBasica localidadBas2 = new LocalidadBasica("LB2", 100000, evento2, 100);

		assertThrows(Exception.class, () -> EmisorTiquetes.generarTiqueteSimple(evento1, localidadBas2, 3));
    
    }
    
    @DisplayName("generarTiqueteNumerado: genera tiquetes para asientos libres y descuenta del evento")
    @Test
    
    public void testGenerarTiqueteNumerado() throws Exception {
    	
    	
    	
        List<TiqueteNumerado> lista = EmisorTiquetes.generarTiqueteNumerado(evento1, localidadNum, Arrays.asList("A1","A3"));
    
        assertEquals(2, lista.size());
        assertTrue(localidadNum.getAsientosOcupados().contains("A1"));
        assertTrue(localidadNum.getAsientosOcupados().contains("A3"));
        assertEquals(198, evento1.getDisponibles());
        
        

    }
    
    @DisplayName("generarTiqueteNumerado: falla si algún asiento ya está ocupado")
    @Test
    
    
    public void testGenerarTiqueteNumerado2() throws Exception {
    	
    	localidadNum.ocuparAsiento("A2");
        assertThrows(Exception.class, () -> EmisorTiquetes.generarTiqueteNumerado(evento1, localidadNum, Arrays.asList("A2")));
    }

    @DisplayName("generarTiqueteNumerado: falla si la localidad es de otro evento")
    @Test
    
    public void testGenerarTiqueteNumerado_localidadOtroEvento() throws Exception {
    	
        List<String> lista = Arrays.asList("B1","B2");
        LocalidadNumerada localidadNum2 = new LocalidadNumerada("LN3", 90000, evento2, lista, 2);
        assertThrows(Exception.class, () -> EmisorTiquetes.generarTiqueteNumerado(evento1, localidadNum2, Arrays.asList("B1")));
    }

    
    @DisplayName("emitirPalco: emite paquete de palco, reserva palco y descuenta cupos del evento")
    @Test
    
    
    public void testEmitirPalco1() throws Exception {
    	
        Map<Integer,Integer> mapa = new HashMap<>();
        mapa.put(10, 4);
        mapa.put(20, 4);
        LocalidadPalco localpalco = new LocalidadPalco("LP1", 200000, evento2, 8, 2, 4, mapa);
        evento2.agregarLocalidad(localpalco);

        int antesEvento = evento2.getDisponibles();
        TiqueteEntradaMultipleLugar paquete = EmisorTiquetes.emitirPalco(evento2, localpalco, 10, 700000);

        assertNotNull(paquete);
        assertFalse(localpalco.disponibilidadPalco(10));
        assertEquals(antesEvento - 4, evento2.getDisponibles());
    }
    
    
    @DisplayName("emitirPalco: falla si palco no está disponible")
    @Test
    
    public void testEmitirPalco2() throws Exception {
    	
        Map<Integer,Integer> mapa = new HashMap<>();
        mapa.put(1, 3);
        LocalidadPalco localpalco = new LocalidadPalco("LP2", 150000, evento2, 3, 1, 3, mapa);
        evento2.agregarLocalidad(localpalco);

        EmisorTiquetes.emitirPalco(evento2, localpalco, 1, 400000);
        assertThrows(Exception.class, () -> EmisorTiquetes.emitirPalco(evento2, localpalco, 1, 400000));
    }
    
    @DisplayName("emitirPalco: falla si la localidad de palco es de otro evento")
    @Test
    
    public void testEmitirPalco3() throws Exception {
    	
    	
        Map<Integer,Integer> mapa = new HashMap<>();
        mapa.put(5, 2);
        LocalidadPalco lp_ev3 = new LocalidadPalco("LP3", 120_000, evento3, 2, 1, 2, mapa);
        evento3.agregarLocalidad(lp_ev3);

        assertThrows(Exception.class, () -> EmisorTiquetes.emitirPalco(evento1, lp_ev3, 5, 300_000));
    }
    
    
    
    @DisplayName("emitirPaseTemporada: genera paquete con cantidades por evento")
    @Test
    
    public void testEmitirPaseTemporada() throws Exception {


        Venue v1 = new Venue("V1", "Dir 1", 100, new ArrayList<>());
        Venue v2 = new Venue("V2", "Dir 2", 100, new ArrayList<>());
        v1.addPropuestaVenue(); v1.cambiarEstadoAprobado();
        v2.addPropuestaVenue(); v2.cambiarEstadoAprobado();

        Organizador org = new Organizador("Carlos","Villagrán",LocalDate.of(1999,1,1), "carlos","Villa123","carlos@uniandes.edu.co");

        Evento evento1 = new Evento("T1", LocalDate.of(2026,1,1), LocalTime.of(19,0), "E1", v1, org, 10);
        Evento evento2 = new Evento("T2", LocalDate.of(2026,1,2), LocalTime.of(19,0), "E2", v2, org, 10);
        evento1.addEventoBorrador();
        evento2.addEventoBorrador();

        LocalidadBasica l1 = new LocalidadBasica("L1", 100000, evento1, 5);
        evento1.agregarLocalidad(l1);

        List<String> asientos = Arrays.asList("A1","A2","A3","A4");
        LocalidadNumerada l2 = new LocalidadNumerada("L2", 120000, evento2, asientos, 4);
        evento2.agregarLocalidad(l2);

        Map<Evento,Integer> cantidades = new HashMap<>();
        cantidades.put(evento1, 3);
        cantidades.put(evento2, 2);
        
        TiqueteEntradaMultipleEvento pase =
                EmisorTiquetes.emitirPaseTemporada(Arrays.asList(evento1, evento2), cantidades, 999000);

        assertNotNull(pase);
        assertEquals(2, pase.getCantidadEventos());
        assertEquals(2, pase.getIdEventos().size());
        assertEquals(5, pase.getTiquetes().size());
        
        
        
        
        
    }
    
    
    @DisplayName("emitirPaseTemporada: falla si algún evento no tiene disponibilidad suficiente")
    @Test
    
    public void testEmitirPaseTemporada2() throws Exception {
    	
        Evento escaso = new Evento("SMALL", LocalDate.of(2025,3,1), LocalTime.of(17,0), "E4", venue2, org1, 1);
        escaso.addEventoBorrador();
        
        LocalidadBasica lbEscasa = new LocalidadBasica("LBX", 10000, escaso, 1);
        escaso.agregarLocalidad(lbEscasa);

        Map<Evento,Integer> cant = new HashMap<>();
        
        cant.put(evento1, 2);
        cant.put(escaso, 2); 

        assertThrows(Exception.class, () -> EmisorTiquetes.emitirPaseTemporada(Arrays.asList(evento1, escaso), cant, 300000));
    }
    
    
    
    
    
    
}
