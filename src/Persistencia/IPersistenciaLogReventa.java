package Persistencia;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public interface IPersistenciaLogReventa {

    public void cargar(String archivo, ArrayList<Map<String, Object>> registro) throws IOException, Exception;

    public void salvar(String archivo, ArrayList<Map<String, Object>> registro) throws IOException;
}
