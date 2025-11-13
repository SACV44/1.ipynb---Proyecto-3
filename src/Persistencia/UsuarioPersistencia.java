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
            System.out.println("[UsuarioPersistencia] Archivo no existe: " + archivo);
            return;
        }

        String contenido = Files.readString(f.toPath());
        if (contenido == null || contenido.isBlank()) {
            System.out.println("[UsuarioPersistencia] Archivo vacío: " + archivo);
            return;
        }

        JSONArray arr = new JSONArray(contenido);

        for (int i = 0; i < arr.length(); i++) {

            JSONObject j = arr.getJSONObject(i);

            // Validar
            if (!j.has("nombre") || !j.has("apellidos") ||
                !j.has("fechaNacimiento") || !j.has("login") ||
                !j.has("password") || !j.has("correo")) {

                System.out.println("[UsuarioPersistencia] Entrada de usuarios.json ignorada por campos incompletos en índice " + i + ": " + j);
                continue;
            }

            String tipo       = j.optString("tipo", "Cliente");
            String nombre     = j.getString("nombre");
            String apellidos  = j.getString("apellidos");
            LocalDate fechaNac = LocalDate.parse(j.getString("fechaNacimiento"));
            String login      = j.getString("login");
            String password   = j.getString("password");
            String correo     = j.getString("correo");

            Usuario u = null;

            switch (tipo.toLowerCase()) {

                case "administrador": {
                    double cargoServicio     = j.optDouble("cargoServicio", 0.10);
                    int maxT                 = j.optInt("maxTiquetesTransaccion", 4);
                    double costoEmisionFijo  = j.optDouble("costoEmisionFijo", 0.0);

                    Map<String, Double> sobrecargos = new HashMap<>();

                    if (j.has("sobrecargosPorTipo")) {
                        JSONObject jMap = j.getJSONObject("sobrecargosPorTipo");
                        for (String key : jMap.keySet()) {
                            sobrecargos.put(key, jMap.getDouble(key));
                        }
                    }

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
                    Organizador o = new Organizador(
                            nombre,
                            apellidos,
                            fechaNac,
                            login,
                            password,
                            correo
                    );
                    // rest
                    if (j.has("idOrganizador")) {
                        o.setIdentificacion(j.getString("idOrganizador"));
                    }
                    u = o;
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

            // Saldo
            if (u instanceof Comprador && j.has("saldoVirtual")) {
                int saldo = j.optInt("saldoVirtual", 0);
                if (saldo > 0) {
                    ((Comprador) u).abonarSaldo(saldo);
                }
            }

            usuarios.add(u);
        }

        System.out.println("[UsuarioPersistencia] Se cargaron " + usuarios.size() + " usuarios desde " + archivo);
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
                j.put("adminId", a.getAdminId());


                j.put("saldoVirtual", 0);
            }


             else if (u instanceof Organizador o) {
                j.put("tipo", "Organizador");
                j.put("idOrganizador", o.getIdentificacion());
                if (o instanceof Comprador c) {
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

        System.out.println("[UsuarioPersistencia] Usuarios guardados en " + archivo);
    }
}
