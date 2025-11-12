//
//package Persistencia;
//
//import java.io.*;
//import java.nio.file.Files;
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.*;
//import org.json.*;
//
//import evento.Evento;
//import evento.venue.*;
//import usuario.comprador.Organizador;
//
//public class EventoPersistencia implements IPersistenciaEvento {
//
//    @Override
//    public void cargar(String archivo, List<Evento> eventos) throws IOException, Exception {
//        String jsonCompleto = new String(Files.readAllBytes(new File(archivo).toPath()));
//        JSONArray jEventos = new JSONArray(jsonCompleto);
//
//        for (int i = 0; i < jEventos.length(); i++) {
//            JSONObject jEvento = jEventos.getJSONObject(i);
//
//            JSONObject jOrg = jEvento.getJSONObject("organizador");
//            LocalDate fechaOrg = LocalDate.parse(jOrg.getString("fechaNacimiento"));
//            Organizador organizador = new Organizador(
//                jOrg.getString("nombre"),
//                jOrg.getString("apellidos"),
//                fechaOrg,
//                jOrg.getString("login"),
//                jOrg.getString("password"),
//                jOrg.getString("correo")
//            );
//            if (jOrg.has("idOrganizador")) {
//                organizador.setIdentificacion(jOrg.getString("idOrganizador"));
//            }
//
//            // ===== Cargar Venue =====
//            JSONObject jVenue = jEvento.getJSONObject("venue");
//
//            // Lista de restricciones
//            List<String> restricciones = new ArrayList<>();
//            JSONArray jRestricciones = jVenue.optJSONArray("restricciones");
//            if (jRestricciones != null) {
//                for (int r = 0; r < jRestricciones.length(); r++) {
//                    restricciones.add(jRestricciones.getString(r));
//                }
//            }
//
//            Venue venue = new Venue(
//                jVenue.getString("venueId"),
//                jVenue.getString("direccion"),
//                jVenue.getInt("maxCapacidad"),
//                restricciones
//            );
//
//            if (jVenue.has("estado") && jVenue.getBoolean("estado")) {
//                try {
//                    venue.cambiarEstadoAprobado();
//                } catch (Exception ignored) {}
//            }
//
//            LocalDate fechaEvento = LocalDate.parse(jEvento.getString("fecha"));
//            LocalTime horaEvento = LocalTime.of(jEvento.getInt("hora"), 0);
//
//            Evento evento = new Evento(
//                jEvento.getString("tipo"),
//                fechaEvento,
//                horaEvento,
//                jEvento.getString("idEvento"),
//                venue,
//                organizador,
//                jEvento.getInt("capacidadEvento")
//            );
//
//            JSONArray jLocalidades = jEvento.optJSONArray("localidades");
//            if (jLocalidades != null) {
//                for (int j = 0; j < jLocalidades.length(); j++) {
//                    JSONObject jLoc = jLocalidades.getJSONObject(j);
//                    String tipoLoc = jLoc.getString("tipo");
//                    Localidad localidad;
//
//                    switch (tipoLoc.toUpperCase()) {
//
//                        case "BASICA":
//                        case "LOCALIDADBASICA":
//                            localidad = new LocalidadBasica(
//                                jLoc.getString("idLocalidad"),
//                                jLoc.getDouble("precio"),
//                                evento,
//                                jLoc.getInt("capacidad")
//                            );
//                            break;
//
//                        case "NUMERADA":
//                        case "LOCALIDADNUMERADA":
//                            List<String> asientos = new ArrayList<>();
//                            JSONArray jAsientos = jLoc.optJSONArray("asientosTotales");
//                            if (jAsientos != null) {
//                                for (int a = 0; a < jAsientos.length(); a++) {
//                                    asientos.add(jAsientos.getString(a));
//                                }
//                            }
//                            localidad = new LocalidadNumerada(
//                                jLoc.getString("idLocalidad"),
//                                jLoc.getDouble("precio"),
//                                evento,
//                                asientos,
//                                jLoc.getInt("capacidad")
//                            );
//                            break;
//
//                        case "PALCO":
//                        case "LOCALIDADPALCO":
//                            int cantidadPalcos = jLoc.getInt("cantidadPalcos");
//                            int tiquetesXPalco = jLoc.getInt("tiquetesXPalco");
//
//                            // Construimos el mapa de palcos
//                            Map<Integer, Integer> mapaPalcos = new HashMap<>();
//                            JSONObject jPalcos = jLoc.getJSONObject("palcosDisponibles");
//                            for (String k : jPalcos.keySet()) {
//                                mapaPalcos.put(Integer.parseInt(k), jPalcos.getInt(k));
//                            }
//
//                            localidad = new LocalidadPalco(
//                                jLoc.getString("idLocalidad"),
//                                jLoc.getDouble("precio"),
//                                evento,
//                                jLoc.optInt("capacidad", 100),
//                                cantidadPalcos,
//                                tiquetesXPalco,
//                                mapaPalcos
//                            );
//                            break;
//
//                        default:
//                            throw new Exception("Tipo de localidad desconocido: " + tipoLoc);
//                    }
//
//                    if (jLoc.has("descuento")) {
//                        JSONObject jDesc = jLoc.getJSONObject("descuento");
//                        double porcentaje = jDesc.getDouble("porcentaje");
//                        LocalDate inicio = LocalDate.parse(jDesc.getString("fechaInicio"));
//                        LocalDate fin = LocalDate.parse(jDesc.getString("fechaFin"));
//                        try {
//                            Descuento desc = new Descuento(organizador, evento, localidad, porcentaje, inicio, fin);
//                            localidad.agregarDescuento(desc);
//                        } catch (Exception ignored) {}
//                    }
//
//                    evento.agregarLocalidad(localidad);
//                }
//            }
//
//            eventos.add(evento);
//        }
//    }
//
//    @Override
//    public void salvar(String archivo, List<Evento> eventos) throws IOException {
//        JSONArray jEventos = new JSONArray();
//
//        for (Evento e : eventos) {
//            JSONObject jEvento = new JSONObject();
//            jEvento.put("tipo", e.getTipo());
//            jEvento.put("fecha", e.getFecha().toString());
//            //jEvento.put("hora", e.getHora());
//            jEvento.put("hora", e.getHora().getHour());
//            jEvento.put("idEvento", e.getIdEvento());
//            jEvento.put("estado", e.getEstado());
//            jEvento.put("capacidadEvento", e.getTiquetesMax());
//
//            Organizador o = e.getOrganizadorAsignado();
//            if (o != null) {
//                JSONObject jOrg = new JSONObject();
//                jOrg.put("nombre", o.getNombre());
//                jOrg.put("apellidos", o.getApellidos());
//                jOrg.put("login", o.getLogin());
//                jOrg.put("password", o.getPassword());
//                jOrg.put("correo", o.getCorreo());
//                jOrg.put("idOrganizador", o.getIdentificacion());
//                jEvento.put("organizador", jOrg);
//            }
//
//            Venue v = e.getVenueAsignado();
//            JSONObject jVenue = new JSONObject();
//            jVenue.put("venueId", v.getVenueId());
//            jVenue.put("direccion", v.getDireccion());
//            jVenue.put("maxCapacidad", v.getMaxCapacidad());
//            jVenue.put("estado", v.getEstado());
//            jVenue.put("restricciones", new JSONArray(v.getRestricciones()));
//            jEvento.put("venue", jVenue);
//
//            // ===== Guardar Localidades =====
//            JSONArray jLocalidades = new JSONArray();
//            for (Localidad l : e.getLocalidades()) {
//                JSONObject jLoc = new JSONObject();
//                jLoc.put("idLocalidad", l.getIdLocalidad());
//                jLoc.put("precio", l.getPrecio());
//                jLoc.put("tipo", l.getClass().getSimpleName());
//                jLoc.put("capacidad", l.getCapacidadLocalidad());
//                jLoc.put("idEvento", e.getIdEvento());
//
//                try {
//                    double descuento = l.getDescuento(); // usa el método getDescuento()
//                    JSONObject jDesc = new JSONObject();
//                    jDesc.put("porcentaje", descuento);
//                    jLoc.put("descuento", jDesc);
//                } catch (Exception ignored) {}
//
//                jLocalidades.put(jLoc);
//            }
//            jEvento.put("localidades", jLocalidades);
//
//            jEventos.put(jEvento);
//        }
//
//        try (PrintWriter pw = new PrintWriter(archivo)) {
//            jEventos.write(pw, 2, 0);
//        }
//    }
//}

package Persistencia;

import java.nio.file.*;
import org.json.*;

public class EventoPersistencia {
    private static final String RUTA = "eventos.json";

    /** Guarda directamente un JSONObject (ya existente en tu implementación). */
    public static void guardarEvento(JSONObject nuevoEvento) {
        try {
            JSONArray eventos;
            Path path = Paths.get(RUTA);

            if (Files.exists(path)) {
                String contenido = Files.readString(path);
                eventos = new JSONArray(contenido);
            } else {
                eventos = new JSONArray();
            }

            eventos.put(nuevoEvento);
            Files.writeString(path, eventos.toString(2)); // formato bonito con sangría

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray cargarEventos() {
        try {
            Path path = Paths.get(RUTA);
            if (Files.exists(path)) {
                String contenido = Files.readString(path);
                return new JSONArray(contenido);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new JSONArray();
    }}