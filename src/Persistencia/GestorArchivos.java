package Persistencia;

import java.io.FileReader;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;


/**
 * Clase utilitaria para leer y escribir archivos JSON genéricos.
 */
public class GestorArchivos {

	public static JSONArray readArrayOrEmpty(Path p) throws java.io.IOException {
	    if (p == null || !Files.exists(p)) return new JSONArray();
	    String s = Files.readString(p);
	    if (s == null || s.isBlank()) return new JSONArray();
	    return new JSONArray(s);
	}

	public static JSONObject readObjectOrEmpty(Path p) throws java.io.IOException {
	    if (p == null || !Files.exists(p)) return new JSONObject();
	    String s = Files.readString(p);
	    if (s == null || s.isBlank()) return new JSONObject();
	    return new JSONObject(s);
	}

	public static void writeAtomically(Path p, String json) throws java.io.IOException {
	    if (p.getParent() != null) Files.createDirectories(p.getParent());
	    Path tmp = Path.of(p.toString() + ".tmp");
	    Files.writeString(tmp, json);
	    Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

}
