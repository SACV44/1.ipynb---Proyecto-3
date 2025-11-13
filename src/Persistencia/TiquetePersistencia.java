package Persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import evento.Evento;
import evento.venue.Localidad;
import tiquete.Tiquete;
import tiquete.TiqueteSimple;
import tiquete.TiqueteNumerado;
import tiquete.TiqueteDeluxe;
import tiquete.TiqueteCompuesto;
import tiquete.TiqueteEntradaMultipleEvento;
import tiquete.TiqueteEntradaMultipleLugar;

public class TiquetePersistencia implements IPersistenciaTiquete {

    // Ajusta el nombre si tu archivo de eventos se llama distinto
    private static final String RUTA_EVENTOS = "eventos.json";

    @Override
    public void cargar(String archivo, List<Tiquete> tiquetes) throws IOException, Exception {

        tiquetes.clear();

        File f = new File(archivo);
        if (!f.exists()) {
            return;
        }

        String contenido = Files.readString(f.toPath());
        if (contenido == null || contenido.isBlank()) {
            return;
        }

        JSONArray jTiquetes = new JSONArray(contenido);

        // ================== CARGAR EVENTOS ==================
        List<Evento> eventos = new ArrayList<>();
        IPersistenciaEvento pEv = CentralPersistencia.getPersistenciaEvento(CentralPersistencia.JSON);
        pEv.cargar(RUTA_EVENTOS, eventos);

        Map<String, Evento> mapaEventos = new HashMap<>();
        for (Evento e : eventos) {
            mapaEventos.put(e.getIdEvento(), e);
        }

        // Índice por idTiquete para poder armar compuestos
        Map<String, Tiquete> indice = new HashMap<>();
        List<JSONObject> compuestosPendientes = new ArrayList<>();

        // =============== PRIMERA PASADA: simples / numerados / deluxe ===============
        for (int i = 0; i < jTiquetes.length(); i++) {

            JSONObject jT = jTiquetes.getJSONObject(i);
            String tipo = jT.getString("tipo");
            String idT = jT.getString("idTiquete");
            double precio = jT.getDouble("precio");

            Tiquete t = null;

            // --------- TiqueteSimple ---------
            if (tipo.equals("TiqueteSimple")) {

                LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
                LocalTime hora = LocalTime.parse(jT.getString("hora"));
                String idEvento = jT.getString("idEvento");
                String idLocalidad = jT.getString("idLocalidad");

                Evento ev = mapaEventos.get(idEvento);
                Localidad loc = buscarLocalidad(ev, idLocalidad);

                t = new TiqueteSimple(idT, precio, fecha, hora, ev, loc);
            }

            // --------- TiqueteNumerado ---------
            else if (tipo.equals("TiqueteNumerado")) {

                LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
                LocalTime hora = LocalTime.parse(jT.getString("hora"));
                String idEvento = jT.getString("idEvento");
                String idLocalidad = jT.getString("idLocalidad");
                String asiento = jT.getString("asiento");

                Evento ev = mapaEventos.get(idEvento);
                Localidad loc = buscarLocalidad(ev, idLocalidad);

                t = new TiqueteNumerado(idT, precio, fecha, hora, ev, loc, asiento);
            }

            // --------- TiqueteDeluxe ---------
            else if (tipo.equals("TiqueteDeluxe")) {

                LocalDate fecha = LocalDate.parse(jT.getString("fecha"));
                LocalTime hora = LocalTime.parse(jT.getString("hora"));
                String idEvento = jT.getString("idEvento");
                String idLocalidad = jT.getString("idLocalidad");

                Evento ev = mapaEventos.get(idEvento);
                Localidad loc = buscarLocalidad(ev, idLocalidad);

                List<Object> beneficios = new ArrayList<>();
                JSONArray jBenef = jT.optJSONArray("beneficios");
                if (jBenef != null) {
                    for (int b = 0; b < jBenef.length(); b++) {
                        beneficios.add(jBenef.get(b));
                    }
                }

                List<Object> mercancia = new ArrayList<>();
                JSONArray jMerc = jT.optJSONArray("mercancia");
                if (jMerc != null) {
                    for (int m = 0; m < jMerc.length(); m++) {
                        mercancia.add(jMerc.get(m));
                    }
                }

                t = new TiqueteDeluxe(idT, precio, fecha, hora, ev, loc, beneficios, mercancia);
            }

            // --------- Compuestos (se dejan para después) ---------
            else if (tipo.equals("TiqueteCompuesto") ||
                     tipo.equals("TiqueteEntradaMultipleEvento") ||
                     tipo.equals("TiqueteEntradaMultipleLugar")) {

                compuestosPendientes.add(jT);
            }

            // Asignar estado y registrar
            if (t != null) {

                if (jT.has("estado")) {
                    String est = jT.getString("estado");
                    if ("ANULADO".equalsIgnoreCase(est)) {
                        t.marcarAnulado();
                    } else if ("TRANSFERIDO".equalsIgnoreCase(est)) {
                        t.marcarTransferido();
                    }
                }

                tiquetes.add(t);
                indice.put(idT, t);
            }
        }

        // =============== SEGUNDA PASADA: compuestos y múltiple ===============
        for (JSONObject jT : compuestosPendientes) {

            String tipo = jT.getString("tipo");
            String idT = jT.getString("idTiquete");
            double precio = jT.getDouble("precio");

            // Componentes base
            List<TiqueteSimple> componentes = new ArrayList<>();
            JSONArray jComp = jT.getJSONArray("componentes");
            for (int c = 0; c < jComp.length(); c++) {
                String idComp = jComp.getString(c);
                Tiquete base = indice.get(idComp);
                if (base instanceof TiqueteSimple ts) {
                    componentes.add(ts);
                }
            }

            Tiquete t;

            // ----- TiqueteCompuesto -----
            if (tipo.equals("TiqueteCompuesto")) {
                t = new TiqueteCompuesto(idT, precio, componentes);
            }

            // ----- TiqueteEntradaMultipleEvento -----
            else if (tipo.equals("TiqueteEntradaMultipleEvento")) {

                List<String> idEventos = new ArrayList<>();
                JSONArray jIds = jT.getJSONArray("idEventos");
                for (int e = 0; e < jIds.length(); e++) {
                    idEventos.add(jIds.getString(e));
                }

                int cantidadEventos = jT.getInt("cantidadEventos");

                t = new TiqueteEntradaMultipleEvento(idT, precio, componentes, idEventos, cantidadEventos);
            }

            // ----- TiqueteEntradaMultipleLugar -----
            else if (tipo.equals("TiqueteEntradaMultipleLugar")) {

                String idLocalidad = jT.getString("idLocalidad");
                int idPalco = jT.getInt("idPalco");

                Localidad loc = buscarLocalidadGlobal(eventos, idLocalidad);

                t = new TiqueteEntradaMultipleLugar(idT, precio, componentes, loc, idPalco);
            }

            else {
                continue;
            }

            if (jT.has("estado")) {
                String est = jT.getString("estado");
                if ("ANULADO".equalsIgnoreCase(est)) {
                    t.marcarAnulado();
                } else if ("TRANSFERIDO".equalsIgnoreCase(est)) {
                    t.marcarTransferido();
                }
            }

            tiquetes.add(t);
            indice.put(idT, t);
        }
    }

    @Override
    public void salvar(String archivo, List<Tiquete> tiquetes) throws IOException {

        JSONArray arr = new JSONArray();

        for (Tiquete t : tiquetes) {

            JSONObject jT = new JSONObject();

            jT.put("idTiquete", t.getIdTiquete());
            jT.put("precio", t.getPrecio());
            jT.put("estado", t.getEstado().name());
            jT.put("tipo", t.getClass().getSimpleName());

            // ------- Datos comunes de TiqueteSimple (y subclases) -------
            if (t instanceof TiqueteSimple ts) {
                jT.put("fecha", ts.getFecha().toString());
                jT.put("hora", ts.getHora().toString());
                jT.put("idEvento", ts.getEventoAsociado().getIdEvento());
                jT.put("idLocalidad", ts.getLocalidadTiquete().getIdLocalidad());
            }

            // ------- Numerado -------
            if (t instanceof TiqueteNumerado tn) {
                jT.put("asiento", tn.getIdAsiento());
            }

            // ------- Deluxe -------
            if (t instanceof TiqueteDeluxe td) {
                jT.put("beneficios", new JSONArray(td.getBeneficios()));
                jT.put("mercancia", new JSONArray(td.getMercancia()));
            }

            // ------- Compuestos (incluye múltiple) -------
            if (t instanceof TiqueteCompuesto tc) {
                JSONArray comp = new JSONArray();
                for (TiqueteSimple sub : tc.getTiquetes()) {
                    comp.put(sub.getIdTiquete());
                }
                jT.put("componentes", comp);
            }

            if (t instanceof TiqueteEntradaMultipleEvento tme) {
                jT.put("idEventos", new JSONArray(tme.getIdEventos()));
                jT.put("cantidadEventos", tme.getCantidadEventos());
            }

            if (t instanceof TiqueteEntradaMultipleLugar tml) {
                jT.put("idLocalidad", tml.getIdLocalidad().getIdLocalidad());
                jT.put("idPalco", tml.getIdPalco());
            }

            arr.put(jT);
        }

        try (PrintWriter pw = new PrintWriter(new File(archivo))) {
            pw.write(arr.toString(2));
        }
    }

    // ===================== AUXILIARES =======================

    private Localidad buscarLocalidad(Evento e, String idLocalidad) {
        if (e == null) return null;
        for (Localidad l : e.getLocalidades()) {
            if (l.getIdLocalidad().equals(idLocalidad)) {
                return l;
            }
        }
        return null;
    }

    private Localidad buscarLocalidadGlobal(List<Evento> eventos, String idLocalidad) {
        for (Evento e : eventos) {
            Localidad l = buscarLocalidad(e, idLocalidad);
            if (l != null) return l;
        }
        return null;
    }
}
