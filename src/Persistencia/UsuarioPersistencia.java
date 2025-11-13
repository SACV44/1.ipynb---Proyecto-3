package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import tiquete.Tiquete;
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
        System.out.println("[UsuarioPersistencia] Se cargaron " + arr.length() + " usuarios desde " + archivo);

        for (int i = 0; i < arr.length(); i++) {

            JSONObject j = arr.getJSONObject(i);

            String tipo        = j.optString("tipo", "Cliente");
            String nombre      = j.optString("nombre", null);
            String apellidos   = j.optString("apellidos", null);
            String fechaStr    = j.optString("fechaNacimiento", null);
            LocalDate fechaNac = (fechaStr == null || fechaStr.isBlank()) ? null : LocalDate.parse(fechaStr);
            String login       = j.optString("login", null);
            String password    = j.optString("password", null);
            String correo      = j.optString("correo", null);

            if (login == null) {
                System.out.println("[UsuarioPersistencia] Usuario sin login en posición " + i + ". Se omite.");
                continue;
            }

            Usuario u = null;

            switch (tipo.toLowerCase()) {

                case "administrador": {
                    double cargoServicio = j.optDouble("cargoServicio",
                            j.optDouble("cargo servicio", 0.1));
                    int maxT = j.optInt("maxTiquetesTransaccion",
                            j.optInt("maximo tiquetes transaccion", 4));
                    double costoEmisionFijo = j.optDouble("costoEmisionFijo",
                            j.optDouble("costo de emision fijo", 0.0));

                    Map<String, Double> sobrecargos = new HashMap<>();
                    JSONObject jMapViejo = j.optJSONObject("sobrecargos por tipo");
                    if (jMapViejo != null) {
                        for (String key : jMapViejo.keySet()) {
                            sobrecargos.put(key, jMapViejo.getDouble(key));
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

            if (u instanceof Comprador c) {
                int saldo = j.optInt("saldoVirtual", 0);
                if (saldo > 0) {
                    c.abonarSaldo(saldo);
                }

                // Leer lista de IDs de tiquetes si existe
                JSONArray jTiqIds = j.optJSONArray("tiquetesIds");
                if (jTiqIds != null) {
                    List<String> ids = new ArrayList<>();
                    for (int k = 0; k < jTiqIds.length(); k++) {
                        ids.add(jTiqIds.getString(k));
                    }

                    c.setTiquetesIdsPersistidos(ids);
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

            if (u instanceof Comprador c) {
                j.put("saldoVirtual", c.getSaldoVirtual());

                // guardar id
                JSONArray jIds = new JSONArray();
                if (c.getHistoricoTiquetes() != null) {
                    for (Tiquete t : c.getHistoricoTiquetes()) {
                        jIds.put(t.getIdTiquete());
                    }
                }
                j.put("tiquetesIds", jIds);
            }

            if (u instanceof Administrador a) {
                j.put("tipo", "Administrador");
                j.put("cargoServicio", a.getCargoServicio());
                j.put("maxTiquetesTransaccion", a.getMaxTiquetesTransaccion());
                j.put("costoEmisionFijo", a.getCostoEmisionFijo());

                Map<String, Double> mapa = a.getSobrecargosPorTipo();
                if (mapa != null) {
                    j.put("sobrecargos por tipo", new JSONObject(mapa));
                }

                j.put("adminId", a.getAdminId());

            } else if (u instanceof Organizador o) {
                j.put("tipo", "Organizador");
                j.put("idOrganizador", o.getIdentificacion());

            } else if (u instanceof Cliente) {
                j.put("tipo", "Cliente");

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
