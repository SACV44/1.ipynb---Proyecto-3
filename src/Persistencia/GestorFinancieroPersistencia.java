package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import finanzas.GestorFinanciero;
import tiquete.Tiquete;
import evento.Evento;
import usuario.Usuario;

public class GestorFinancieroPersistencia {

    private static final String LISTADO = "listadoFinanciero";


 
    public static void guardarEstadosFinancieros(String archivo) throws IOException {
        JSONObject raiz = new JSONObject();
        JSONArray arr = new JSONArray();

        for (Map<String, Object> registro : GestorFinanciero.listadoFinanciero) {

            JSONObject jReg = new JSONObject();

            for (Map.Entry<String, Object> ent : registro.entrySet()) {
                String clave = ent.getKey();
                Object valor = ent.getValue();

                if (valor == null) {
                    jReg.put(clave, JSONObject.NULL);
                }
                // Fechas
                else if (valor instanceof LocalDate ld) {
                    jReg.put(clave, ld.toString());
                } else if (valor instanceof LocalDateTime ldt) {
                    jReg.put(clave, ldt.toString());
                }
                // Usuario 
                else if (valor instanceof Usuario u) {
                    jReg.put("usuarioLogin", u.getLogin());
                    jReg.put("usuarioNombre", u.getNombre());
                }
                // Evento
                else if (valor instanceof Evento ev) {
                    jReg.put("idEvento", ev.getIdEvento());
                }
                // Lista de tiquetes
                else if (valor instanceof List<?> lista
                        && !lista.isEmpty()
                        && lista.get(0) instanceof Tiquete) {

                    JSONArray arrTiq = new JSONArray();
                    for (Object o : lista) {
                        Tiquete t = (Tiquete) o;
                        arrTiq.put(t.getIdTiquete());
                    }
                    jReg.put("tiquetes", arrTiq);
                }
                else {
                    jReg.put(clave, valor);
                }
            }

            arr.put(jReg);
        }

        raiz.put(LISTADO, arr);

        try (PrintWriter pw = new PrintWriter(archivo)) {
            raiz.write(pw, 2, 0);
        }
    }


    public static void cargarEstadosFinancieros(String archivo) throws IOException {
        File f = new File(archivo);
        if (!f.exists()) {
            return;
        }

        String jsonCompleto = new String(Files.readAllBytes(f.toPath()));
        if (jsonCompleto.isBlank()) {
            return;
        }

        JSONObject raiz = new JSONObject(jsonCompleto);
        JSONArray arr = raiz.optJSONArray(LISTADO);
        if (arr == null) return;

        GestorFinanciero.listadoFinanciero = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject jTransaccion = arr.getJSONObject(i);
            Map<String, Object> mapa = jTransaccion.toMap();  // todo plano
            GestorFinanciero.listadoFinanciero.add(mapa);
        }

        System.out.println("[GestorFinancieroPersistencia] Se cargaron "
                + arr.length() + " transacciones desde " + archivo);
    }

    public static boolean existeArchivo(String archivo) {
        return new File(archivo).exists();
    }
}
