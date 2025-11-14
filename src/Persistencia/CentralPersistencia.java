package Persistencia;

import java.io.IOException;

public class CentralPersistencia {

    public static final String JSON = "JSON";

    public static IPersistenciaUsuario getPersistenciaUsuario(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo)) {
            return new UsuarioPersistencia();
        } else {
            throw new IOException("Tipo de archivo no soportado para usuarios: " + tipoArchivo);
        }
    }

    public static IPersistenciaEvento getPersistenciaEvento(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo)) {
            return new EventoPersistencia();
        } else {
            throw new IOException("Tipo de archivo no soportado para eventos: " + tipoArchivo);
        }
    }

    public static IPersistenciaTiquete getPersistenciaTiquete(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo)) {
            return new TiquetePersistencia();
        } else {
            throw new IOException("Tipo de archivo no soportado para tiquetes: " + tipoArchivo);
        }
    }

    public static GestorFinancieroPersistencia getGestorFinanciero(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo)) {
            return new GestorFinancieroPersistencia();
        } else {
            throw new IOException("Tipo de archivo no soportado para gestor financiero: " + tipoArchivo);
        }
    }
    public static IPersistenciaLogReventa getPersistenciaLogReventa(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo)) return new LogReventaPersistencia();
        throw new IOException("Tipo no soportado para LogReventa");
    }
}
