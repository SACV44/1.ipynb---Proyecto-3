package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import evento.Evento;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.Venue;
import tiquete.Tiquete;
import usuario.Administrador;
import usuario.Usuario;
import usuario.comprador.Compra;
import usuario.comprador.Comprador;
import usuario.comprador.Organizador;

class compraTests {

    Administrador admin;
    Comprador cli;
    Venue ven;
    Evento ev;
    
    @BeforeEach
    public void setUp() throws Exception {
    	
    	
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
    	
    	Map<String, Double> sobrecargosPorTipo = new HashMap<>();
    	
        admin = new Administrador("Adm", "Uno", LocalDate.of(1980,1,1), "adm1", "123", "adm@.com", 0.10, 10, 2.0, sobrecargosPorTipo);

        cli = new Comprador("Cli", "Uno", LocalDate.of(2000,1,1), "cli1", "123", "cli@.com");
        cli.abonarSaldo(2000);

        Organizador org = new Organizador("Org", "Uno", LocalDate.of(1990,1,1), "org5", "123", "org@.com");
        ven = new Venue("V6", "Dir", 30, List.of());
        ven.addPropuestaVenue();
        ven.cambiarEstadoAprobado();

        ev = new Evento("musical", LocalDate.of(2026,5,1), LocalTime.of(20,0), "E6", ven, org, 30);
        
        
        
        
    }
    
    
  
    @DisplayName("Compra básica con saldo descuenta y asigna propietario")
    @Test
    
    public void testCompraBasicaSaldo() throws Exception {
    	
    	
        LocalidadBasica lb = new LocalidadBasica("LB", 100.0, ev, 10);
        Compra c = Compra.realizarBasica(cli, admin, ev, lb, 3, 2.0, "SALDO");
        
        assertNotNull(c);
        assertEquals(7, lb.getCuposDisponibles());
        assertEquals(27, ev.getDisponibles());
        assertEquals(2000 - 336, cli.getSaldoVirtual());
        assertEquals(1, cli.getTransaccionesRealizadas().size());
        assertEquals(3, cli.getHistoricoTiquetes().size());
        for (Tiquete t : cli.getHistoricoTiquetes()) {
        	
        	assertEquals(cli, t.getPropietarioActual());
        }
    }
    
    
    
    @DisplayName("Compra numerada con saldo y asientos específicos")
    @Test
    
    public void testCompraNumeradaSaldo() throws Exception {
    	
    	
        List<String> seats = Arrays.asList("A1","A2","A3","A4");
        LocalidadNumerada ln = new LocalidadNumerada("LN", 80.0, ev, seats, 4);
        Compra c = Compra.realizarNumerada(cli, admin, ev, ln, Arrays.asList("A1","A4"), 2.0, "SALDO");
        
        assertNotNull(c);
        assertEquals(2, ln.getDisponibles());
        assertEquals(28, ev.getDisponibles());
        assertEquals(2, cli.getHistoricoTiquetes().size());
        
        for (Tiquete t : cli.getHistoricoTiquetes()) {
        	assertEquals(cli, t.getPropietarioActual());
    }
    }

}
