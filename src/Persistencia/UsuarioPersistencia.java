package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import usuario.Usuario;
import usuario.Administrador;
import usuario.comprador.Cliente;
import usuario.comprador.Comprador;
import usuario.comprador.Organizador;

public class UsuarioPersistencia implements IPersistenciaUsuario {

    @Override
    public void cargar(String archivo, List<Usuario> usuarios) throws IOException, Exception {

        usuarios.clear();

        File f = new File(archivo);
        if (!f.exists()) {
            return;
        }

        String contenido = Files.readString(f.toPath());
        if (contenido == null || contenido.isBlank()) {
            return;
        }

        JSONArray arr = new JSONArray(contenido);

        for (int i = 0; i < arr.length(); i++) {

            JSONObject j = arr.getJSONObject(i);

            String tipo = j.optString("tipo", "Cliente");
            String nombre = j.getString("nombre");
            String apellidos = j.getString("apellidos");
            LocalDate fechaNac = LocalDate.parse(j.getString("fechaNacimiento"));
            String login = j.getString("login");
            String password = j.getString("password");
            String correo = j.getString("correo");

            Usuario u;

            switch (tipo.toLowerCase()) {

                case "administrador": {
                    double cargoServicio = j.optDouble("cargoServicio", 0.1);
                    int maxT = j.optInt("maxTiquetesTransaccion", 4);
                    double costoEmisionFijo = j.optDouble("costoEmisionFijo", 0.0);

                    Map<String, Double> sobrecargos = new HashMap<>();

                    u = new Administrador(
                            nombre,
                            apellidos,
                            fechaNac,
                            login,
                            password,
                            correo,
                            cargoServicio,
                            maxT,
                            costoEmisionFijo,
                            sobrecargos
                    );
                    break;
                }

                case "organizador": {
                    u = new Organizador(
                            nombre,
                            apellidos,
                            fechaNac,
                            login,
                            password,
                            correo
                    );
                    break;
                }

                case "cliente":
                default: {
                    u = new Cliente(
                            nombre,
                            apellidos,
                            fechaNac,
                            login,
                            password,
                            correo
                    );
                    break;
                }
            }

            // Si es un Comprador (Cliente u Organizador), restaurar saldoVirtual
            if (u instanceof Comprador && j.has("saldoVirtual")) {
                int saldo = j.getInt("saldoVirtual");
                if (saldo > 0) {
                    ((Comprador) u).abonarSaldo(saldo);
                }
            }

            usuarios.add(u);
        }
    }

    @Override
    public void salvar(String archivo, List<Usuario> usuarios) throws IOException {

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
                j.put("adminId", a.getAdminId()); // solo lectura, no lo restauramos
            } else if (u instanceof Organizador o) {
                j.put("tipo", "Organizador");
                j.put("idOrganizador", o.getIdentificacion()); // igual, solo informativo
                if (u instanceof Comprador c) {
                    j.put("saldoVirtual", c.getSaldoVirtual());
                }
            } else if (u instanceof Cliente c) {
                j.put("tipo", "Cliente");
                j.put("saldoVirtual", c.getSaldoVirtual());
            } else {
                j.put("tipo", "Usuario");
            }

            arr.put(j);
        }

        try (PrintWriter pw = new PrintWriter(archivo)) {
            arr.write(pw, 2, 0);
        }
    }
}
