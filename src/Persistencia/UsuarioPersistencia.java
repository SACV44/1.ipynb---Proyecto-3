	package Persistencia;

import java.nio.file.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class UsuarioPersistencia {
    private static final String RUTA = "usuarios.json";

    public static void guardarUsuario(JSONObject nuevoUsuario) {
        try {
            JSONArray usuarios;
            Path path = Paths.get(RUTA);

            if (Files.exists(path)) {
                String contenido = Files.readString(path);
                usuarios = new JSONArray(contenido);
            } else {
                usuarios = new JSONArray();
            }

            usuarios.put(nuevoUsuario);
            Files.writeString(path, usuarios.toString(2)); // bonito formato

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray cargarUsuarios() {
        try {
            Path path = Paths.get(RUTA);
            if (Files.exists(path)) {
                String contenido = Files.readString(path);
                return new JSONArray(contenido);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new JSONArray();
    }
}
