package Persistencia;

import java.io.File;

import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import finanzas.GestorFinanciero;

public class GestorFinancieroPersistencia {

    private static final String LISTADO = "listadoFinanciero";

    public static void guardarEstadosFinancieros(String archivo) throws IOException {
        JSONObject raiz = new JSONObject();

        JSONArray arr = new JSONArray();
        for (Map<String, Object> transaccion : GestorFinanciero.listadoFinanciero) {
            JSONObject jTransaccion = new JSONObject(transaccion);
            arr.put(jTransaccion);
        }

        raiz.put(LISTADO, arr);

        try (PrintWriter pw = new PrintWriter(archivo)) {
            raiz.write(pw, 2, 0);
        }
    }

    public static void cargarEstadosFinancieros(String archivo) throws IOException {
        File f = new File(archivo);
        if (!f.exists()) throw new IOException("El archivo no existe: " + archivo);

        String jsonCompleto = new String(Files.readAllBytes(f.toPath()));
        JSONObject raiz = new JSONObject(jsonCompleto);

        JSONArray arr = raiz.getJSONArray(LISTADO);

        GestorFinanciero.listadoFinanciero = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject jTransaccion = arr.getJSONObject(i);
            Map<String, Object> mapa = jTransaccion.toMap();
            GestorFinanciero.listadoFinanciero.add(mapa);
        }

        System.out.println("Se cargaron " + arr.length() + " transacciones desde " + archivo);
    }

    public static boolean existeArchivo(String archivo) {
        return new File(archivo).exists();
    }
    
    //En consola utilizar:
   // Guardar
    //GestorFinancieroPersistencia.guardarEstadosFinancieros("finanzas.json");
   // Cargar
    //GestorFinancieroPersistencia.cargarEstadosFinancieros("finanzas.json");

}


