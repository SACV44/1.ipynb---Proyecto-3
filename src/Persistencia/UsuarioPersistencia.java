package Persistencia;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

import usuario.*;
import usuario.comprador.Cliente;
import usuario.comprador.Organizador;

public class UsuarioPersistencia implements IPersistenciaUsuario {

    @Override
    public void cargar(String archivo, List<Usuario> usuarios) throws Exception {

        usuarios.clear();

        File f = new File(archivo);
        if (!f.exists()) return; // archivo vacío = lista vacía

        String contenido = Files.readString(f.toPath());
        JSONArray arr = new JSONArray(contenido);

        for (int i = 0; i < arr.length(); i++) {

            JSONObject j = arr.getJSONObject(i);

            String tipo  = j.optString("tipo", "Cliente");
            String nombre = j.getString("nombre");
            String apellidos = j.getString("apellidos");
            LocalDate fn = null;

            if (j.has("fechaNacimiento")) {
                fn = LocalDate.parse(j.getString("fechaNacimiento"));
            }

            String login = j.getString("login");
            String password = j.getString("password");
            String correo = j.getString("correo");

            Usuario u;

            // ============================
            //     CONSTRUCCIÓN REAL
            // ============================
            switch (tipo) {

                case "Administrador" -> {
                    u = new Administrador(
                            nombre,
                            apellidos,
                            fn,
                            login,
                            password,
                            correo,
                            j.optDouble("cargoServicio", 0.1),
                            j.optInt("maxTiquetesTransaccion", 5),
                            j.optDouble("costoEmisionFijo", 2000),
                            new HashMap<>()
                    );
                }

                case "Organizador" -> {
                    u = new Organizador(
                            nombre,
                            apellidos,
                            fn,
                            login,
                            password,
                            correo
                    );
                }

                default -> {
                    u = new Cliente(
                            nombre,
                            apellidos,
                            fn,
                            login,
                            password,
                            correo
                    );
                }
            }

            usuarios.add(u);
        }
    }

    @Override
    public void salvar(String archivo, List<Usuario> usuarios) throws FileNotFoundException {

        JSONArray arr = new JSONArray();

        for (Usuario u : usuarios) {

            JSONObject j = new JSONObject();
            j.put("nombre", u.getNombre());
            j.put("apellidos", u.getApellidos());
            j.put("fechaNacimiento", u.getFechaNacimiento().toString());
            j.put("login", u.getLogin());
            j.put("password", u.getPassword());
            j.put("correo", u.getCorreo());

            if (u instanceof Administrador a) {
                j.put("tipo", "Administrador");
                j.put("cargoServicio", a.getCargoServicio());
                j.put("maxTiquetesTransaccion", a.getMaxTiquetesTransaccion());
                j.put("costoEmisionFijo", a.getCostoEmisionFijo());
            }
            else if (u instanceof Organizador) {
                j.put("tipo", "Organizador");
            }
            else {
                j.put("tipo", "Cliente");
            }

            arr.put(j);
        }

        try (PrintWriter pw = new PrintWriter(archivo)) {
            pw.print(arr.toString(2));
        }
    }
}
