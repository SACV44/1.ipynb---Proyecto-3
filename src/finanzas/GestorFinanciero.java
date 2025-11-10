package finanzas;

import java.util.ArrayList;

import java.util.List;
import java.util.Map;


import tiquete.Tiquete;


public class GestorFinanciero {
	
	public static ArrayList<Map<String, Object>> listadoFinanciero = new ArrayList<>(); //nuevo
    
    public static void registrarTransaccion(Map<String, Object> datos) {
        listadoFinanciero.add(datos);
    }
    
  
    public static double calcularGananciaAdmin(double precioTotal, List<? extends Tiquete> tiquetes) {
        double precioSinRecargosTotal = 0;
        for (Tiquete t : tiquetes) {
            precioSinRecargosTotal += t.getPrecio();
        }
        return precioTotal - precioSinRecargosTotal;
    }
    
    public static double calcularGananciaOrganizador(double precioTotal, List<? extends Tiquete> tiquetes) {
        double precioSinRecargosTotal = 0;
        for (Tiquete t : tiquetes) {
            precioSinRecargosTotal += t.getPrecio();
        }
        return precioSinRecargosTotal;
    }

}