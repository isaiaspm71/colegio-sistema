package com.colegio.asistente.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.colegio.asistente.service.DatosInstitucionales.Contexto;

/**
 * Asistente de informacion institucional.
 *  1) Consulta los datos reales del colegio (procesos, anuncios, recintos, notas...).
 *  2) Si hay API key, se los entrega a Claude como contexto para que responda SOLO con esa informacion.
 *  3) Si no hay API key (o Claude falla), responde en "modo local" con reglas sobre los mismos datos.
 */
@Service
public class AsistenteService {

    private static final Logger log = LoggerFactory.getLogger(AsistenteService.class);

    public record Respuesta(String respuesta, String modo) {}

    private final DatosInstitucionales datos;
    private final ClaudeClient claude;

    public AsistenteService(DatosInstitucionales datos, ClaudeClient claude) {
        this.datos = datos;
        this.claude = claude;
    }

    public String modo() { return claude.disponible() ? "claude" : "local"; }

    public Respuesta responder(String pregunta, String matricula) {
        Contexto ctx = datos.cargar(matricula);
        if (claude.disponible()) {
            try {
                return new Respuesta(claude.preguntar(construirInstrucciones(ctx, matricula), pregunta), "claude");
            } catch (Exception e) {
                log.warn("Fallo la llamada a Claude, se usa el modo local: {}", e.getMessage());
                return new Respuesta(respuestaLocal(pregunta, ctx, matricula), "local (respaldo)");
            }
        }
        return new Respuesta(respuestaLocal(pregunta, ctx, matricula), "local");
    }

    // ------------------------------------------------------------------
    //  Modo IA generativa: instrucciones + datos reales como contexto
    // ------------------------------------------------------------------
    private String construirInstrucciones(Contexto c, String matricula) {
        StringBuilder sb = new StringBuilder();
        sb.append("Eres el asistente virtual de información del Colegio San Ramón Nonato. ")
          .append("Respondes preguntas institucionales de estudiantes, padres y tutores: procesos, registros, notas y anuncios. ")
          .append("Usa ÚNICAMENTE la información de abajo. Si la respuesta no está ahí, dilo con claridad y sugiere acudir a secretaría. ")
          .append("No inventes datos, fechas ni costos. Responde en español, de forma amable, clara y breve.\n\n");

        sb.append("## PROCESOS INSTITUCIONALES\n");
        for (Map<String, Object> p : c.procesos()) {
            sb.append("- ").append(s(p, "nombre")).append(": ").append(s(p, "descripcion"))
              .append(" Requisitos: ").append(s(p, "requisitos"))
              .append(" Pasos: ").append(s(p, "pasos")).append("\n");
        }
        sb.append("\n## ANUNCIOS RECIENTES\n");
        for (Map<String, Object> a : c.anuncios()) {
            sb.append("- [").append(s(a, "fecha")).append("] ").append(s(a, "titulo")).append(": ").append(s(a, "contenido"));
            if (!s(a, "gradoDestino").isEmpty()) sb.append(" (dirigido a ").append(s(a, "gradoDestino")).append(")");
            sb.append("\n");
        }
        sb.append("\n## RECINTOS\n");
        for (Map<String, Object> r : c.recintos()) {
            sb.append("- ").append(s(r, "nombre")).append(" (").append(s(r, "ciudad")).append("), ")
              .append(s(r, "direccion")).append(", tel. ").append(s(r, "telefono"))
              .append(", coordenadas ").append(s(r, "latitud")).append(", ").append(s(r, "longitud")).append("\n");
        }
        sb.append("\n## AULAS\n");
        for (Map<String, Object> a : c.aulas()) {
            sb.append("- ").append(s(a, "recinto")).append(" · ").append(s(a, "codigo")).append(" ").append(s(a, "nombre"))
              .append(" (").append(s(a, "edificio")).append(", piso ").append(s(a, "piso")).append(")\n");
        }
        sb.append("\n## ESTUDIANTE QUE CONSULTA\n");
        if (c.estudiante() == null) {
            sb.append(matricula == null || matricula.isBlank()
                    ? "No se identificó con matrícula. No tienes acceso a notas personales; si pregunta por ellas, pídele su matrícula.\n"
                    : "La matrícula indicada no existe en el sistema.\n");
        } else {
            sb.append(s(c.estudiante(), "nombre")).append(" ").append(s(c.estudiante(), "apellido"))
              .append(", matrícula ").append(s(c.estudiante(), "matricula"))
              .append(", ").append(s(c.estudiante(), "grado")).append(" sección ").append(s(c.estudiante(), "seccion")).append(".\n");
            sb.append("Notas (escala 0-100):\n");
            for (Map<String, Object> n : c.notas()) {
                sb.append("- ").append(s(n, "periodo")).append(" · ").append(s(n, "materia")).append(": ").append(s(n, "calificacion")).append("\n");
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    //  Modo local: reglas simples sobre los mismos datos (sin internet)
    // ------------------------------------------------------------------
    private String respuestaLocal(String pregunta, Contexto c, String matricula) {
        String q = normalizar(pregunta);

        // Preguntas tipo "como solicito / requisitos / pasos" tienen prioridad: son sobre procesos, no sobre notas personales.
        if (tiene(q, "requisito", "como ", "pasos", "proceso", "solicit", "tramit", "inscri", "retir", "justific", "traslad", "ausencia")) {
            Map<String, Object> proceso = buscarProceso(q, c);
            if (proceso != null) return formatoProceso(proceso);
        }

        if (tiene(q, "nota", "calificacion", "promedio", "boletin")) {
            if (c.estudiante() == null) {
                return "Para consultar tus notas necesito tu matrícula. Escríbela en el campo de matrícula y vuelve a preguntar.";
            }
            if (c.notas().isEmpty()) return "No encontré notas registradas para " + s(c.estudiante(), "nombre") + ".";
            BigDecimal suma = BigDecimal.ZERO;
            StringBuilder sb = new StringBuilder("Notas de " + s(c.estudiante(), "nombre") + " " + s(c.estudiante(), "apellido") + ":\n");
            for (Map<String, Object> n : c.notas()) {
                sb.append("• ").append(s(n, "periodo")).append(" - ").append(s(n, "materia")).append(": ").append(s(n, "calificacion")).append("\n");
                suma = suma.add(new BigDecimal(s(n, "calificacion")));
            }
            BigDecimal prom = suma.divide(BigDecimal.valueOf(c.notas().size()), 2, RoundingMode.HALF_UP);
            return sb.append("Promedio general: ").append(prom).toString();
        }

        if (tiene(q, "anuncio", "noticia", "aviso", "comunicado", "novedad")) {
            if (c.anuncios().isEmpty()) return "No hay anuncios publicados por ahora.";
            return "Anuncios recientes:\n" + c.anuncios().stream().limit(5)
                    .map(a -> "• " + s(a, "titulo") + ": " + s(a, "contenido"))
                    .collect(Collectors.joining("\n"));
        }

        if (tiene(q, "aula", "recinto", "donde", "ubicacion", "direccion", "sede", "mapa", "telefono")) {
            if (c.recintos().isEmpty()) return "No pude obtener la información de los recintos en este momento.";
            return "Nuestros recintos:\n" + c.recintos().stream()
                    .map(r -> "• " + s(r, "nombre") + " - " + s(r, "direccion") + " (tel. " + s(r, "telefono") + ")")
                    .collect(Collectors.joining("\n"))
                    + "\nPuedes ver la ubicación exacta de cada recinto y aula en la pestaña «Mapa».";
        }

        Map<String, Object> mejor = buscarProceso(q, c);
        if (mejor != null) return formatoProceso(mejor);

        List<String> nombres = new ArrayList<>();
        c.procesos().forEach(p -> nombres.add(s(p, "nombre")));
        return "No encontré información sobre eso. Puedo ayudarte con notas, anuncios, ubicación de recintos y estos procesos: "
                + String.join(", ", nombres) + ".";
    }

    /** Devuelve el proceso que mas palabras (por raiz de 5 letras) comparte con la pregunta. */
    private Map<String, Object> buscarProceso(String q, Contexto c) {
        Map<String, Object> mejor = null;
        int mejorPuntaje = 0;
        for (Map<String, Object> p : c.procesos()) {
            String texto = normalizar(s(p, "nombre") + " " + s(p, "descripcion"));
            int puntaje = 0;
            for (String palabra : q.split("\\W+")) {
                if (palabra.length() > 3 && texto.contains(palabra.substring(0, Math.min(5, palabra.length())))) puntaje++;
            }
            if (puntaje > mejorPuntaje) { mejorPuntaje = puntaje; mejor = p; }
        }
        return mejor;
    }

    private String formatoProceso(Map<String, Object> p) {
        return s(p, "nombre") + ": " + s(p, "descripcion")
                + "\nRequisitos: " + s(p, "requisitos")
                + "\nPasos: " + s(p, "pasos");
    }

    // ------------------------------------------------------------------
    private static String s(Map<String, Object> m, String clave) {
        Object v = m.get(clave);
        return v == null ? "" : String.valueOf(v);
    }

    private static boolean tiene(String texto, String... palabras) {
        for (String p : palabras) if (texto.contains(p)) return true;
        return false;
    }

    private static String normalizar(String t) {
        String sinTildes = Normalizer.normalize(t == null ? "" : t, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase();
    }
}
