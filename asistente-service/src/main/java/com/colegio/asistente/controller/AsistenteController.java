package com.colegio.asistente.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.asistente.service.AsistenteService;
import com.colegio.asistente.service.AsistenteService.Respuesta;


@RestController
@RequestMapping("/api/asistente")
public class AsistenteController {

    public record PreguntaDto(String pregunta, String matricula) {}

    private final AsistenteService servicio;

    public AsistenteController(AsistenteService servicio) { this.servicio = servicio; }

    /** Indica si el asistente usa Claude o el modo local. */
    @GetMapping("/estado")
    public Map<String, String> estado() { return Map.of("modo", servicio.modo()); }

    @PostMapping("/preguntar")
    public ResponseEntity<?> preguntar(@RequestBody PreguntaDto d) {
        if (d == null || d.pregunta() == null || d.pregunta().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "La pregunta no puede estar vacía"));
        }
        Respuesta r = servicio.responder(d.pregunta(), d.matricula());
        return ResponseEntity.ok(r);
    }
}
