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
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.Venue;
import tiquete.EmisorTiquetes;
import tiquete.Tiquete;
import tiquete.TiqueteNumerado;
import tiquete.TiqueteSimple;
import usuario.Administrador;
import usuario.Usuario;
import usuario.comprador.Comprador;
import usuario.comprador.Organizador;
import usuario.comprador.Reembolso;
import usuario.comprador.Transferencia;

class TransferenciaYReembolsoTests {

    Administrador admin;
    Comprador a;
    Comprador b;
    Organizador org;
    Venue ven;
    Evento ev;

    @BeforeEach
    void setUp() throws Exception {
    	
    	
    	Usuario.getCorreosRegistrados().clear();
    	Usuario.getLoginsRegistrados().clear();
    	
    	Map<String, Double> sobrecargosPorTipo = new HashMap<>();
    	
        admin = new Administrador("Adm", "Dos", LocalDate.of(1980,1,1), "adm2", "123", "adm2@x.com",
                0.10, 10, 2.0, sobrecargosPorTipo);

        a = new Comprador("A", "Uno", LocalDate.of(2000,1,1), "a1", "123", "a1@x.com");
        b = new Comprador("B", "Dos", LocalDate.of(2001,1,1), "b1", "123", "b1@x.com");

        org = new Organizador("Org", "Dos", LocalDate.of(1990,1,1), "org6", "123", "org6@x.com");
        ven = new Venue("V7", "Dir", 20, List.of());
        ven.addPropuestaVenue();
        ven.cambiarEstadoAprobado();
        ev = new Evento("cultural", LocalDate.of(2026,6,1), LocalTime.of(19,0), "E7", ven, org, 20);
        
    }
    
    
    
    @DisplayName("Transferir tiquete simple cambia propietario y estado")
    @Test
    
   
    public void testTransferenciaSimple() throws Exception {

        LocalidadBasica lb = new LocalidadBasica("LB", 50.0, ev, 5);
        List<TiqueteSimple> tiks = EmisorTiquetes.generarTiqueteSimple(ev, lb, 1);
        TiqueteSimple t = tiks.get(0);
        t.setPropietarioActual(a);

        List<Comprador> usuarios = Arrays.asList(a, b);
        List<Tiquete> inventario = new ArrayList<>();
        inventario.add(t);

        Transferencia tx = Transferencia.realizarIndividual(t.getIdTiquete(), a.getLogin(),"123", b.getLogin(),usuarios,inventario);

        assertEquals(b, t.getPropietarioActual());
        assertEquals(Tiquete.EstadoTiquete.TRANSFERIDO, t.getEstado());
        assertEquals(1, b.getTransaccionesRealizadas().size());
    }
    
    

    @Test
    @DisplayName("Reembolso por admin anula y libera cupos")
    
    void testReembolsoAdmin() throws Exception {
    	
        LocalidadNumerada ln = new LocalidadNumerada("LN", 70.0, ev,
                Arrays.asList("A1","A2","A3"), 3);
        List<TiqueteNumerado> tn = EmisorTiquetes.generarTiqueteNumerado(ev, ln, Arrays.asList("A2"));
        TiqueteNumerado t = tn.get(0);
        t.setPropietarioActual(a);

        Reembolso r = Reembolso.solicitar(t, a, "No puedo asistir");
        Reembolso res = Reembolso.resolver(r, admin, true, 2.0);

        assertEquals(Reembolso.EstadoReembolso.APROBADO, res.getEstado());
        assertEquals(Tiquete.EstadoTiquete.ANULADO, t.getEstado());
        assertTrue(ln.asientoLibre("A2"));
    }
    

}
