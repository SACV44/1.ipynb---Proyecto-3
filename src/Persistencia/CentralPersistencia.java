package Persistencia;

import java.io.IOException;

import Persistencia.EventoPersistencia;
import Persistencia.IPersistenciaEvento;
import Persistencia.IPersistenciaTiquete;
import Persistencia.IPersistenciaUsuario;
import Persistencia.TiquetePersistencia;
import Persistencia.UsuarioPersistencia;


public class CentralPersistencia {

    public static final String JSON = "JSON";

    public static IPersistenciaUsuario getPersistenciaUsuario(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo))
            return new UsuarioPersistencia();
        else
            throw new IOException();
    }


    public static EventoPersistencia getPersistenciaEvento(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo))
            return new EventoPersistencia();
        else
            throw new IOException();
    }

    public static TiquetePersistencia getPersistenciaTiquete(String tipoArchivo) throws IOException {
        if (JSON.equals(tipoArchivo))
            return new TiquetePersistencia();
        else
            throw new IOException();
    }
}
