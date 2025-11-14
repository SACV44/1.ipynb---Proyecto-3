package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogReventaPersistencia implements IPersistenciaLogReventa {

    @Override
    public void cargar(String archivo, ArrayList<Map<String, Object>> registro) throws IOException {
        registro.clear();

        File f = new File(archivo);
        if (!f.exists()) return;

        String contenido = Files.readString(f.toPath());
        if (contenido.isBlank()) return;

        JSONArray arr = new JSONArray(contenido);

        for (int i = 0; i < arr.length(); i++) {
            JSONObject jReg = arr.getJSONObject(i);
            registro.add(jReg.toMap());
        }

        System.out.println("[LogReventa] Se cargaron " + registro.size() + " ofertas.");
    }

    @Override
    public void salvar(String archivo, ArrayList<Map<String, Object>> registro) {
        try {
            JSONArray arr = new JSONArray();
            for (Map<String, Object> mapa : registro) {
                arr.put(new JSONObject(mapa));
            }

            File f = new File(archivo);
            System.out.println("Guardando log en: " + f.getAbsolutePath());

            try (PrintWriter pw = new PrintWriter(f)) {
                arr.write(pw, 2, 0);
            }

            System.out.println("Archivo guardado correctamente. Tamaño: " + f.length() + " bytes");
        } catch (Exception e) {
            e.printStackTrace();
        }}
}


