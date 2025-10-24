package Persistencia;

import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import org.json.*;

import usuario.Usuario;
import usuario.Administrador;
import usuario.comprador.Cliente;
import usuario.comprador.Organizador;
import usuario.comprador.Transaccion;
import evento.venue.Venue;

public class UsuarioPersistencia implements IPersistenciaUsuario {

    @Override
    public void cargar(String archivo, List<Usuario> usuarios) throws IOException, Exception {
        String json = new String(Files.readAllBytes(new File(archivo).toPath()));
        JSONArray arr = new JSONArray(json);

        for (int i = 0; i < arr.length(); i++) {
            JSONObject j = arr.getJSONObject(i);
            String tipo = j.optString("tipo", "Cliente");

            Usuario u;
            //LocalDate fecha = LocalDate.parse(j.optString("fechaNacimiento", "2000-01-01"));
            LocalDate fecha = LocalDate.parse(j.optString("fechaNacimiento", "2000-01-01"));
            switch (tipo) {
                case "Administrador":
                    u = new Administrador(
                        j.getString("nombre"),
                        j.getString("apellidos"),
                        fecha,
                        j.getString("login"),
                        j.getString("password"),
                        j.getString("correo"),
                        j.optDouble("cargoServicio", 0.1),
                        j.optInt("maxTiquetesTransaccion", 5),
                        j.optDouble("costoEmisionFijo", 2000),
                        new HashMap<>()
                    );
                    break;

                case "Organizador":
                    u = new Organizador(
                        j.getString("nombre"),
                        j.getString("apellidos"),
                        fecha,
                        j.getString("login"),
                        j.getString("password"),
                        j.getString("correo")
                    );
                    break;

                default:
                    u = new Cliente(
                        j.getString("nombre"),
                        j.getString("apellidos"),
                        fecha,
                        j.getString("login"),
                        j.getString("password"),
                        j.getString("correo")
                    );
                    break;
            }

            usuarios.add(u);
        }
    }

    @Override
    public void salvar(String archivo, List<Usuario> usuarios) throws IOException {
        JSONArray arr = new JSONArray();

        for (Usuario u : usuarios) {
            JSONObject j = new JSONObject();
            j.put("tipo", u.getClass().getSimpleName());
            j.put("nombre", u.getNombre());
            j.put("apellidos", u.getApellidos());
            j.put("fechaNacimiento", u.getFechaNacimiento().toString());
            j.put("login", u.getLogin());
            j.put("password", u.getPassword());
            j.put("correo", u.getCorreo());

            if (u instanceof Organizador)
                j.put("idOrganizador", ((Organizador) u).getIdentificacion());
            else if (u instanceof Administrador)
                j.put("adminId", ((Administrador) u).getAdminId());

            arr.put(j);
        }

        try (PrintWriter pw = new PrintWriter(archivo)) {
            arr.write(pw, 2, 0);
        }
        System.out.println("✅ Archivo guardado en: " + new File(archivo).getAbsolutePath());

    }
}
