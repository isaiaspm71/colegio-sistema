package com.colegio.recintos.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.recintos.repository.AulaRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/aulas")
public class AulaController {

    public record AulaDto(
            @NotNull Integer recintoId, @NotBlank String codigo, @NotBlank String nombre,
            String edificio, Integer piso, Integer capacidad, BigDecimal latitud, BigDecimal longitud) {}

    private final AulaRepository repo;

    public AulaController(AulaRepository repo) { this.repo = repo; }

    /** GET /api/aulas  o  GET /api/aulas?recintoId=1 */
    @GetMapping
    public List<Map<String, Object>> listar(@RequestParam(required = false) Integer recintoId) { return repo.listar(recintoId); }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable int id) { return Respuestas.uno(repo.obtener(id)); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody AulaDto d) {
        return Respuestas.creado(repo.crear(d.recintoId(), d.codigo(), d.nombre(), d.edificio(), d.piso(), d.capacidad(), d.latitud(), d.longitud()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody AulaDto d) {
        return Respuestas.filas(repo.actualizar(id, d.recintoId(), d.codigo(), d.nombre(), d.edificio(), d.piso(), d.capacidad(), d.latitud(), d.longitud()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
