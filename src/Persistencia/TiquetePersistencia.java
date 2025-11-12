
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import evento.Evento;
import evento.venue.Localidad;
import tiquete.*;


public class TiquetePersistencia implements IPersistenciaTiquete {

    @Override
    public void cargar(String archivo, List<Tiquete> tiquetes) throws IOException, Exception {
        cargar(archivo, tiquetes, null);
    }

    /**
     * Nuevo: carga tiquetes y, si se pasa la lista de eventos, intenta enlazarlos (evento/localidad).
     *
     * @param archivo  ruta al json de tiquetes
     * @param tiquetes lista destino donde se agregarán los tiquetes creados
     * @param eventos  lista de eventos previamente cargada (puede ser null para comportamiento legacy)
     */
    public void cargar(String archivo, List<Tiquete> tiquetes, List<Evento> eventos) throws IOException, Exception {
        String jsonCompleto = new String(Files.readAllBytes(new File(archivo).toPath()));
        JSONArray jTiquetes = new JSONArray(jsonCompleto);

        for (int i = 0; i < jTiquetes.length(); i++) {
            JSONObject jT = jTiquetes.getJSONObject(i);
            String tipo = jT.getString("tipo");
            Tiquete tiquete = null;

            switch (tipo) {
                case "TiqueteSimple": {
                    tiquete = cargarTiqueteSimple(jT, eventos);
                    break;
                }
                case "TiqueteNumerado": {
                    tiquete = cargarTiqueteNumerado(jT, eventos);
                    break;
                }
                case "TiqueteDeluxe": {
                    tiquete = cargarTiqueteDeluxe(jT, eventos);
                    break;
                }
                case "TiqueteEntradaMultipleEvento": {
                    tiquete = cargarTiqueteMultipleEvento(jT, eventos);
                    break;
                }
                case "TiqueteEntradaMultipleLugar": {
                    tiquete = cargarTiqueteMultipleLugar(jT, eventos);
                    break;
                }
                default:
                    throw new Exception("Tipo de tiquete no reconocido: " + tipo);
            }

            if (tiquete != null)
                tiquetes.add(tiquete);
        }
    }


    private TiqueteSimple cargarTiqueteSimple(JSONObject jT, List<Evento> eventos) throws Exception {
        String id = jT.getString("idTiquete");
        double precio = jT.getDouble("precio");
        LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
        LocalTime hora = LocalTime.of(jT.optInt("hora", 0), 0);

        Evento evento = null;
        Localidad localidad = null;

        if (eventos != null) {
            String idEvento = jT.optString("idEvento", null);
            if (idEvento != null && !idEvento.isBlank()) {
                evento = buscarEventoPorId(idEvento, eventos);
            }
            String idLocalidad = jT.optString("idLocalidad", null);
            if (evento != null && idLocalidad != null && !idLocalidad.isBlank()) {
                localidad = buscarLocalidadEnEvento(evento, idLocalidad);
            }
        }

        return new TiqueteSimple(id, precio, fecha, hora, evento, localidad);
    }

    private TiqueteNumerado cargarTiqueteNumerado(JSONObject jT, List<Evento> eventos) throws Exception {
        String id = jT.getString("idTiquete");
        double precio = jT.getDouble("precio");
        LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
        LocalTime hora = LocalTime.of(jT.optInt("hora", 0), 0);
        String asiento = jT.optString("idAsiento", null);

        Evento evento = null;
        Localidad localidad = null;

        if (eventos != null) {
            String idEvento = jT.optString("idEvento", null);
            if (idEvento != null && !idEvento.isBlank()) {
                evento = buscarEventoPorId(idEvento, eventos);
            }
            String idLocalidad = jT.optString("idLocalidad", null);
            if (evento != null && idLocalidad != null && !idLocalidad.isBlank()) {
                localidad = buscarLocalidadEnEvento(evento, idLocalidad);
            }
        }

        return new TiqueteNumerado(id, precio, fecha, hora, evento, localidad, asiento);
    }

    private TiqueteDeluxe cargarTiqueteDeluxe(JSONObject jT, List<Evento> eventos) throws Exception {
        String id = jT.getString("idTiquete");
        double precio = jT.getDouble("precio");

        JSONArray jSimples = jT.optJSONArray("tiquetesSimples");
        List<TiqueteSimple> simples = new ArrayList<>();
        if (jSimples != null) {
            for (int k = 0; k < jSimples.length(); k++) {
                JSONObject js = jSimples.getJSONObject(k);
                simples.add(cargarTiqueteSimple(js, eventos));
            }
        }

        if (simples.isEmpty()) {
            LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
            LocalTime hora = LocalTime.of(jT.optInt("hora", 0), 0);

            Evento evento = null;
            Localidad localidad = null;
            if (eventos != null) {
                String idEvento = jT.optString("idEvento", null);
                if (idEvento != null && !idEvento.isBlank()) evento = buscarEventoPorId(idEvento, eventos);
                String idLocalidad = jT.optString("idLocalidad", null);
                if (evento != null && idLocalidad != null && !idLocalidad.isBlank()) localidad = buscarLocalidadEnEvento(evento, idLocalidad);
            }

            List<Object> beneficiosEmpty = new ArrayList<>();
            List<Object> mercanciaEmpty = new ArrayList<>();
            return new TiqueteDeluxe(id, precio, fecha, hora, evento, localidad, beneficiosEmpty, mercanciaEmpty);
        }

        TiqueteSimple base = simples.get(0);

        List<Object> beneficios = new ArrayList<>();
        JSONArray jBeneficios = jT.optJSONArray("beneficios");
        if (jBeneficios != null) beneficios.addAll(jBeneficios.toList());

        List<Object> mercancia = new ArrayList<>();
        JSONArray jMerc = jT.optJSONArray("mercancia");
        if (jMerc != null) mercancia.addAll(jMerc.toList());

        return new TiqueteDeluxe(
            id,
            precio,
            base.getFecha(),
            base.getHora(),
            base.getEventoAsociado(),
            base.getLocalidadTiquete(),
            beneficios,
            mercancia
        );
    }

    private TiqueteEntradaMultipleEvento cargarTiqueteMultipleEvento(JSONObject jT, List<Evento> eventos) throws Exception {
        String id = jT.getString("idTiquete");
        double precio = jT.getDouble("precio");

        JSONArray jSimples = jT.optJSONArray("tiquetesSimples");
        List<TiqueteSimple> simples = new ArrayList<>();
        if (jSimples != null) {
            for (int k = 0; k < jSimples.length(); k++) {
                simples.add(cargarTiqueteSimple(jSimples.getJSONObject(k), eventos));
            }
        }

        List<String> idEventos = new ArrayList<>();
        JSONArray jIdEv = jT.optJSONArray("idEventos");
        if (jIdEv != null) {
            for (int k = 0; k < jIdEv.length(); k++) idEventos.add(jIdEv.getString(k));
        }
        int cantidadEventos = jT.optInt("cantidadEventos", idEventos.size());
        return new TiqueteEntradaMultipleEvento(id, precio, simples, idEventos, cantidadEventos);
    }

    private TiqueteEntradaMultipleLugar cargarTiqueteMultipleLugar(JSONObject jT, List<Evento> eventos) throws JSONException, Exception {
        String id = jT.getString("idTiquete");
        double precio = jT.getDouble("precio");

        JSONArray jSimples = jT.optJSONArray("tiquetesSimples");
        List<TiqueteSimple> simples = new ArrayList<>();
        if (jSimples != null) {
            for (int k = 0; k < jSimples.length(); k++) {
                simples.add(cargarTiqueteSimple(jSimples.getJSONObject(k), eventos));
            }
        }

        Localidad localidad = null;
        int idPalco = jT.optInt("idPalco", 0);

        if (eventos != null) {
            String idEvento = jT.optString("idEvento", null);
            String idLocalidad = jT.optString("idLocalidad", null);
            if (idEvento != null && !idEvento.isBlank()) {
                Evento ev = buscarEventoPorId(idEvento, eventos);
                if (ev != null && idLocalidad != null && !idLocalidad.isBlank()) {
                    localidad = buscarLocalidadEnEvento(ev, idLocalidad);
                }
            }
        }

        return new TiqueteEntradaMultipleLugar(id, precio, simples, localidad, idPalco);
    }


    private Evento buscarEventoPorId(String idEvento, List<Evento> eventos) {
        if (eventos == null) return null;
        for (Evento e : eventos) {
            if (e.getIdEvento() != null && e.getIdEvento().equals(idEvento)) return e;
        }
        return null;
    }

    private Localidad buscarLocalidadEnEvento(Evento evento, String idLocalidad) {
        if (evento == null || evento.getLocalidades() == null) return null;
        for (Localidad l : evento.getLocalidades()) {
            if (l.getIdLocalidad() != null && l.getIdLocalidad().equals(idLocalidad)) return l;
        }
        return null;
    }


    @Override
    public void salvar(String archivo, List<Tiquete> tiquetes) throws IOException {
        JSONArray jTiquetes = new JSONArray();

        for (Tiquete t : tiquetes) {
            JSONObject jT = new JSONObject();
            jT.put("idTiquete", getId(t));
            jT.put("precio", getPrecio(t));
            jT.put("tipo", t.getClass().getSimpleName());

            if (t instanceof TiqueteSimple simple) {
                jT.put("fecha", simple.getFecha().toString());
                jT.put("hora", simple.getHora().getHour());
                if (simple.getEventoAsociado() != null) jT.put("idEvento", simple.getEventoAsociado().getIdEvento());
                if (simple.getLocalidadTiquete() != null) jT.put("idLocalidad", simple.getLocalidadTiquete().getIdLocalidad());
            }

            if (t instanceof TiqueteNumerado num) {
                jT.put("idAsiento", num.getIdAsiento());
                if (num.getEventoAsociado() != null) jT.put("idEvento", num.getEventoAsociado().getIdEvento());
                if (num.getLocalidadTiquete() != null) jT.put("idLocalidad", num.getLocalidadTiquete().getIdLocalidad());
            }

            if (t instanceof TiqueteCompuesto comp) {
                JSONArray jSimples = new JSONArray();
                for (TiqueteSimple s : comp.getTiquetes()) {
                    JSONObject js = new JSONObject();
                    js.put("idTiquete", getId(s));
                    js.put("precio", getPrecio(s));
                    js.put("fecha", s.getFecha().toString());
                    js.put("hora", s.getHora().getHour());
                    if (s.getEventoAsociado() != null) js.put("idEvento", s.getEventoAsociado().getIdEvento());
                    if (s.getLocalidadTiquete() != null) js.put("idLocalidad", s.getLocalidadTiquete().getIdLocalidad());
                    jSimples.put(js);
                }
                jT.put("tiquetesSimples", jSimples);
            }

            if (t instanceof TiqueteDeluxe delux) {
                jT.put("beneficios", new JSONArray(delux.getBeneficios()));
                jT.put("mercancia", new JSONArray(delux.getMercancia()));
            }

            if (t instanceof TiqueteEntradaMultipleEvento multiE) {
                jT.put("idEventos", new JSONArray(multiE.getIdEventos()));
                jT.put("cantidadEventos", multiE.getCantidadEventos());
            }

            if (t instanceof TiqueteEntradaMultipleLugar multiL) {
                if (multiL.getIdLocalidad() != null)
                    jT.put("idLocalidad", multiL.getIdLocalidad().getIdLocalidad());
                jT.put("idPalco", multiL.getIdPalco());
            }

            jTiquetes.put(jT);
        }

        try (PrintWriter pw = new PrintWriter(archivo)) {
            jTiquetes.write(pw, 2, 0);
        }
    }


    private String getId(Tiquete t) {
        try {
            var field = Tiquete.class.getDeclaredField("idTiquete");
            field.setAccessible(true);
            return (String) field.get(t);
        } catch (Exception e) {
            return null;
        }
    }

    private double getPrecio(Tiquete t) {
        try {
            var field = Tiquete.class.getDeclaredField("precio");
            field.setAccessible(true);
            return (double) field.get(t);
        } catch (Exception e) {
            return 0;
        }
    }
}