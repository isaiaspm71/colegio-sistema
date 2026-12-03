package com.colegio.academico.db;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Ejecuta STORED PROCEDURES de MySQL. Toda la lectura/escritura de datos del
 * servicio pasa por aqui: el codigo Java nunca escribe SQL de tablas directamente.
 */
@Component
public class Sp {

    private final JdbcTemplate jdbc;

    public Sp(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Ejecuta CALL nombre(?, ?, ...) y devuelve todas las filas del resultado. */
    public List<Map<String, Object>> call(String procedimiento, Object... args) {
        String marcas = String.join(",", Collections.nCopies(args.length, "?"));
        return jdbc.queryForList("CALL " + procedimiento + "(" + marcas + ")", args);
    }

    /** Igual que call, pero devuelve solo la primera fila (o null si no hay). */
    public Map<String, Object> one(String procedimiento, Object... args) {
        List<Map<String, Object>> filas = call(procedimiento, args);
        return filas.isEmpty() ? null : filas.get(0);
    }
}
