package com.colegio.asistente.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Obtiene los datos institucionales REALES consultando a los otros microservicios por HTTP.
 * Si un servicio no responde, devuelve vacio para que el asistente siga funcionando.
 */
@Service
public class DatosInstitucionales {

    private static final Logger log = LoggerFactory.getLogger(DatosInstitucionales.class);

    /** Foto de lo que sabe el colegio en el momento de la pregunta. */
    public record Contexto(List<Map<String, Object>> procesos, List<Map<String, Object>> anuncios,
                           List<Map<String, Object>> recintos, List<Map<String, Object>> aulas,
                           Map<String, Object> estudiante, List<Map<String, Object>> notas) {}

    private final RestClient http = RestClient.create();
    private final String academico;
    private final String recintos;

    public DatosInstitucionales(@Value("${servicios.academico}") String academico,
                                @Value("${servicios.recintos}") String recintos) {
        this.academico = academico;
        this.recintos = recintos;
    }

    public Contexto cargar(String matricula) {
        Map<String, Object> estudiante = null;
        List<Map<String, Object>> notas = List.of();
        if (matricula != null && !matricula.isBlank()) {
            estudiante = mapa(academico + "/api/estudiantes/matricula/{m}", matricula.trim());
            if (estudiante != null) {
                notas = lista(academico + "/api/notas/estudiante/{id}", estudiante.get("id"));
            }
        }
        return new Contexto(
                lista(academico + "/api/procesos"),
                lista(academico + "/api/anuncios"),
                lista(recintos + "/api/recintos"),
                lista(recintos + "/api/aulas"),
                estudiante, notas);
    }

    private List<Map<String, Object>> lista(String url, Object... vars) {
        try {
            List<Map<String, Object>> r = http.get().uri(url, vars).retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            return r == null ? List.of() : r;
        } catch (Exception e) {
            log.warn("No se pudo consultar {}: {}", url, e.getMessage());
            return List.of();
        }
    }

    private Map<String, Object> mapa(String url, Object... vars) {
        try {
            return http.get().uri(url, vars).retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn("No se pudo consultar {}: {}", url, e.getMessage());
            return null;
        }
    }
}
