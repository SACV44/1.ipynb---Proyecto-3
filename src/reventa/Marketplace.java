package reventa;
//Si hace commits mi compu

import java.util.ArrayList;
import java.util.Map;

import reventa.LogReventa;

public class Marketplace {
	
	//private ArrayList<Oferta> ofertasActivas = new ArrayList<>();
	
	public static ArrayList<Map<String, Object>>encontrarOfertasActivas(){
		ArrayList<Map<String, Object>> ofertasActivas = new ArrayList<>();
		for (Map<String, Object> r :LogReventa.getRegistro()){
			if (r.get("activo").equals(true)) {
				ofertasActivas.add(r);
			}
		}
		return ofertasActivas;
	}
	
	
	

}
