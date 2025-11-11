package Persistencia;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

/**
 * Clase utilitaria para leer y escribir archivos JSON genéricos.
 */
public class GestorArchivos {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Guarda una lista de objetos en formato JSON.
     */
    public static <T> void guardarLista(String rutaArchivo, List<T> lista) {
        try (FileWriter writer = new FileWriter(rutaArchivo)) {
            gson.toJson(lista, writer);
        } catch (IOException e) {
            System.err.println("❌ Error guardando archivo JSON: " + rutaArchivo);
            e.printStackTrace();
        }
    }

    /**
     * Carga una lista de objetos desde un archivo JSON.
     */
    public static <T> List<T> cargarLista(String rutaArchivo, Class<T> clase) {
        try (FileReader reader = new FileReader(rutaArchivo)) {
            return gson.fromJson(reader, TypeToken.getParameterized(List.class, clase).getType());
        } catch (IOException e) {
            System.out.println("⚠️ Archivo no encontrado o vacío: " + rutaArchivo);
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Guarda un objeto único en formato JSON.
     */
    public static <T> void guardarObjeto(String rutaArchivo, T objeto) {
        try (FileWriter writer = new FileWriter(rutaArchivo)) {
            gson.toJson(objeto, writer);
        } catch (IOException e) {
            System.err.println("❌ Error guardando archivo JSON: " + rutaArchivo);
            e.printStackTrace();
        }
    }

    /**
     * Carga un objeto único desde JSON.
     */
    public static <T> T cargarObjeto(String rutaArchivo, Class<T> clase) {
        try (FileReader reader = new FileReader(rutaArchivo)) {
            return gson.fromJson(reader, clase);
        } catch (IOException e) {
            System.out.println("⚠️ No se pudo cargar el archivo: " + rutaArchivo);
            return null;
        }
    }
}
