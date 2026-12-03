package com.colegio.academico.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** Utilidades para convertir el resultado de un stored procedure en una respuesta HTTP. */
final class Respuestas {
    private Respuestas() {}

    /** Para UPDATE/DELETE: el SP devuelve {filas: n}. Si n = 0 el registro no existe. */
    static ResponseEntity<Map<String, Object>> filas(Map<String, Object> r) {
        long n = r == null ? 0 : ((Number) r.get("filas")).longValue();
        return n > 0 ? ResponseEntity.ok(r)
                     : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Registro no encontrado"));
    }

    /** Para INSERT: el SP devuelve {id: n}. */
    static ResponseEntity<Map<String, Object>> creado(Map<String, Object> r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }

    static ResponseEntity<Map<String, Object>> uno(Map<String, Object> r) {
        return r == null ? ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Registro no encontrado"))
                         : ResponseEntity.ok(r);
    }
}
