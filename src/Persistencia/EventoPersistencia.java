package Persistencia;

import static Persistencia.GestorArchivos.readArrayOrEmpty;
import static Persistencia.GestorArchivos.writeAtomically;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

import evento.Evento;
import evento.*;
import evento.venue.Descuento;
import evento.venue.Localidad;
import evento.venue.LocalidadBasica;
import evento.venue.LocalidadNumerada;
import evento.venue.LocalidadPalco;
import evento.venue.Venue;
import usuario.comprador.Organizador;

public class EventoPersistencia implements IPersistenciaEvento {

	@Override
	public void cargar(String archivo, List<Evento> eventos) throws IOException, Exception {

	    eventos.clear();

	    JSONArray jEventos = readArrayOrEmpty(Path.of(archivo));

	    for (int i = 0; i < jEventos.length(); i++) {

	        JSONObject jEvento = jEventos.getJSONObject(i);

	        // ====== Organizador ======
	        JSONObject jOrg = jEvento.getJSONObject("organizador");
	        LocalDate fechaOrg = null;

	        if (jOrg.has("fechaNacimiento")) {
	            fechaOrg = LocalDate.parse(jOrg.getString("fechaNacimiento"));
	        }

	        Organizador organizador = new Organizador(
	                jOrg.getString("nombre"),
	                jOrg.getString("apellidos"),
	                fechaOrg,
	                jOrg.getString("login"),
	                jOrg.getString("password"),
	                jOrg.getString("correo")
	        );

	        if (jOrg.has("idOrganizador")) {
	            organizador.setIdentificacion(jOrg.getString("idOrganizador"));
	        }

	        // ====== Venue ======
	        JSONObject jVenue = jEvento.getJSONObject("venue");

	        List<String> restricciones = new ArrayList<>();
	        JSONArray jRestricciones = jVenue.optJSONArray("restricciones");
	        if (jRestricciones != null) {
	            for (int r = 0; r < jRestricciones.length(); r++) {
	                restricciones.add(jRestricciones.getString(r));
	            }
	        }

	        Venue venue = new Venue(
	                jVenue.getString("venueId"),
	                jVenue.getString("direccion"),
	                jVenue.getInt("maxCapacidad"),
	                restricciones
	        );

	        if (jVenue.optBoolean("estado", false)) {
	            try { venue.cambiarEstadoAprobado(); } catch (Exception ignored) {}
	        }

	        // ====== Evento ======
	        LocalDate fechaEvento = LocalDate.parse(jEvento.getString("fecha"));
	        int horaEntera = jEvento.getInt("hora");
	        LocalTime horaEvento = LocalTime.of(horaEntera, 0);

	        Evento evento = new Evento(
	                jEvento.getString("tipo"),
	                fechaEvento,
	                horaEvento,
	                jEvento.getString("idEvento"),
	                venue,
	                organizador,
	                jEvento.getInt("capacidadEvento")
	        );

	        if (jEvento.has("estado")) {
	            evento.setEstado(jEvento.getString("estado"));
	        }

	        // ====== LOCALIDADES ======
	        JSONArray jLocalidades = jEvento.optJSONArray("localidades");
	        if (jLocalidades != null) {
	            for (int j = 0; j < jLocalidades.length(); j++) {

	                JSONObject jLoc = jLocalidades.getJSONObject(j);
	                String tipoLoc = jLoc.getString("tipo");
	                Localidad localidad;

	                // =============================
	                // SWITCH CORREGIDO
	                // =============================
	                switch (tipoLoc.toUpperCase()) {

	                    case "BASICA":
	                    case "LOCALIDADBASICA": {
	                        localidad = new LocalidadBasica(
	                                jLoc.getString("idLocalidad"),
	                                jLoc.getDouble("precio"),
	                                evento,
	                                jLoc.getInt("capacidad")
	                        );
	                        break;
	                    }

	                    case "NUMERADA":
	                    case "LOCALIDADNUMERADA": {
	                        List<String> asientos = new ArrayList<>();
	                        JSONArray jAsientos = jLoc.optJSONArray("asientosTotales");
	                        if (jAsientos != null) {
	                            for (int a = 0; a < jAsientos.length(); a++) {
	                                asientos.add(jAsientos.getString(a));
	                            }
	                        }

	                        localidad = new LocalidadNumerada(
	                                jLoc.getString("idLocalidad"),
	                                jLoc.getDouble("precio"),
	                                evento,
	                                asientos,
	                                jLoc.getInt("capacidad")
	                        );
	                        break;
	                    }

	                    case "PALCO":
	                    case "LOCALIDADPALCO": {

	                        int cantidadPalcos   = jLoc.getInt("cantidadPalcos");
	                        int tiquetesXPalco   = jLoc.getInt("tiquetesXPalco");
	                        int capacidad        = jLoc.optInt("capacidad", 100);

	                        Map<Integer, Integer> mapaPalcos = new HashMap<>();
	                        JSONObject jPalcos = jLoc.optJSONObject("palcosDisponibles");
	                        if (jPalcos != null) {
	                            for (String k : jPalcos.keySet()) {
	                                mapaPalcos.put(Integer.parseInt(k), jPalcos.getInt(k));
	                            }
	                        }

	                        localidad = new LocalidadPalco(
	                                jLoc.getString("idLocalidad"),
	                                jLoc.getDouble("precio"),
	                                evento,
	                                capacidad,
	                                cantidadPalcos,
	                                tiquetesXPalco,
	                                mapaPalcos
	                        );
	                        break;
	                    }

	                    default:
	                        throw new Exception("Tipo de localidad desconocido: " + tipoLoc);
	                }

	                // =============================
	                // DESCUENTO (FUERA DEL SWITCH)
	                // =============================
	                if (jLoc.has("descuento")) {

	                    JSONObject jDesc = jLoc.getJSONObject("descuento");

	                    double porcentaje = jDesc.getDouble("porcentaje");

	                    LocalDate inicio = null, fin = null;

	                    if (jDesc.has("fechaInicio"))
	                        inicio = LocalDate.parse(jDesc.getString("fechaInicio"));

	                    if (jDesc.has("fechaFin"))
	                        fin = LocalDate.parse(jDesc.getString("fechaFin"));

	                    try {
	                        Descuento desc = new Descuento(
	                                organizador,
	                                evento,
	                                localidad,
	                                porcentaje,
	                                inicio,
	                                fin
	                        );
	                        localidad.agregarDescuento(desc);
	                    } catch (Exception ignored) {}
	                }

	                // Agregar localidad al evento
	                evento.agregarLocalidad(localidad);
	            }
	        }

	        // Agregar evento final a la lista
	        eventos.add(evento);
	    }
	}


    @Override
    public void salvar(String archivo, List<Evento> eventos) throws IOException {

        JSONArray jEventos = new JSONArray();

        for (Evento e : eventos) {

            JSONObject jEvento = new JSONObject();

            jEvento.put("tipo", e.getTipo());
            jEvento.put("fecha", e.getFecha().toString());
            jEvento.put("hora", e.getHora().getHour());
            jEvento.put("idEvento", e.getIdEvento());
            jEvento.put("estado", e.getEstado());
            jEvento.put("capacidadEvento", e.getTiquetesMax());

            // Organizador
            Organizador o = e.getOrganizadorAsignado();
            if (o != null) {
                JSONObject jOrg = new JSONObject();
                jOrg.put("nombre", o.getNombre());
                jOrg.put("apellidos", o.getApellidos());
                jOrg.put("login", o.getLogin());
                jOrg.put("password", o.getPassword());
                jOrg.put("correo", o.getCorreo());
                jOrg.put("fechaNacimiento", o.getFechaNacimiento().toString());
                if (o.getIdentificacion() != null)
                    jOrg.put("idOrganizador", o.getIdentificacion());
                jEvento.put("organizador", jOrg);
            }

            // Venue
            Venue v = e.getVenueAsignado();
            if (v != null) {
                JSONObject jVenue = new JSONObject();
                jVenue.put("venueId", v.getVenueId());
                jVenue.put("direccion", v.getDireccion());
                jVenue.put("maxCapacidad", v.getMaxCapacidad());
                jVenue.put("estado", v.getEstado());
                jVenue.put("restricciones", new JSONArray(v.getRestricciones()));
                jEvento.put("venue", jVenue);
            }

            // Localidades
            JSONArray jLocalidades = new JSONArray();
            for (Localidad l : e.getLocalidades()) {
                JSONObject jLoc = new JSONObject();
                jLoc.put("idLocalidad", l.getIdLocalidad());
                jLoc.put("precio", l.getPrecio());
                jLoc.put("tipo", l.getClass().getSimpleName());
                jLoc.put("capacidad", l.getCapacidadLocalidad());
                jLoc.put("idEvento", e.getIdEvento());

                if (l instanceof LocalidadNumerada ln) {
                    jLoc.put("asientosTotales", new JSONArray(ln.getAsientosTotales()));
                } else if (l instanceof LocalidadPalco lp) {
                    jLoc.put("cantidadPalcos", lp.getCantidadPalcos());
                    jLoc.put("tiquetesXPalco", lp.getTiquetesXPalco());
                    JSONObject jPalcos = new JSONObject();
                    for (Map.Entry<Integer,Integer> ePalco : lp.getpalcosDisponibles().entrySet()) {
                        jPalcos.put(String.valueOf(ePalco.getKey()), ePalco.getValue());
                    }
                    jLoc.put("palcosDisponibles", jPalcos);
                }

                try {
                    double desc = l.getDescuento();  // si no hay, tu método lanzará excepción o devolverá 0
                    JSONObject jDesc = new JSONObject();
                    jDesc.put("porcentaje", desc);
                    jLoc.put("descuento", jDesc);
                } catch (Exception ignored) {}

                jLocalidades.put(jLoc);
            }
            jEvento.put("localidades", jLocalidades);

            jEventos.put(jEvento);
        }

        writeAtomically(Path.of(archivo), jEventos.toString(2));
    }
}