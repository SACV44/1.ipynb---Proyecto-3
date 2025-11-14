package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import reventa.LogReventa;
import reventa.Oferta;
import reventa.Contraoferta;
import tiquete.Tiquete;
import usuario.Usuario;

public class LogReventaPersistencia {

    public static void guardarLogReventa(String archivo) throws IOException {
        JSONArray arr = new JSONArray();

        for (Map<String, Object> registro : LogReventa.getRegistro()) {
            JSONObject jReg = new JSONObject();

            for (Map.Entry<String, Object> ent : registro.entrySet()) {
                String clave = ent.getKey();
                Object valor = ent.getValue();

                if (valor == null) {
                    jReg.put(clave, JSONObject.NULL);
                }
               
                else if (valor instanceof Usuario u) {
                    jReg.put(clave + "Login", u.getLogin());
                    jReg.put(clave + "Nombre", u.getNombre());
                }
             
                else if (valor instanceof Tiquete t) {
                    jReg.put("idTiquete", t.getIdTiquete());
                }
                
                else if (valor instanceof List<?> listaCont
                        && !listaCont.isEmpty()
                        && listaCont.get(0) instanceof Map<?,?>) {

                    JSONArray arrContra = new JSONArray();

                    for (Object obj : listaCont) {
                        Map<String, Object> cont = (Map<String, Object>) obj;
                        JSONObject jCont = new JSONObject();

                        // Guardar cada contraoferta
                        for (Map.Entry<String, Object> e2 : cont.entrySet()) {
                            String k = e2.getKey();
                            Object v = e2.getValue();

                            if (v instanceof Usuario u2) {
                                jCont.put("compradorLogin", u2.getLogin());
                                jCont.put("compradorNombre", u2.getNombre());
                            }
                            else if (v instanceof Number n) {
                                jCont.put(k, n);
                            }
                            else if (v instanceof LocalDateTime ldt) {
                                jCont.put(k, ldt.toString());
                            }
                            else {
                                jCont.put(k, v);
                            }
                        }

                        arrContra.put(jCont);
                    }

                    jReg.put("contraofertas", arrContra);
                }
                else {
                    jReg.put(clave, valor);
                }
            }

            arr.put(jReg);
        }

        try (PrintWriter pw = new PrintWriter(archivo)) {
            arr.write(pw, 2, 0);
        }
    }


    public static void cargarLogReventa(String archivo) throws IOException {
        File f = new File(archivo);
        if (!f.exists()) return;

        String jsonCompleto = new String(Files.readAllBytes(f.toPath()));
        if (jsonCompleto.isBlank()) return;

        JSONArray arr = new JSONArray(jsonCompleto);

        // Limpiar log actual
        LogReventa.getRegistro().clear();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject jReg = arr.getJSONObject(i);

            // Convertir el JSON a un Map tal como LogReventa usa internamente
            Map<String, Object> mapa = jReg.toMap();

            // Se agregan al log
            LogReventa.getRegistro().add(mapa);
        }

        System.out.println("[LogReventaPersistencia] Se cargaron "
                + arr.length() + " ofertas/contraofertas desde " + archivo);
    }

    public static boolean existeArchivo(String archivo) {
        return new File(archivo).exists();
    }
}

