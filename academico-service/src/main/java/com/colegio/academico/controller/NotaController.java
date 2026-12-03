package com.colegio.academico.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.academico.repository.NotaRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/notas")
public class NotaController {

    public record NotaDto(
            @NotNull Integer estudianteId, @NotNull Integer materiaId, @NotBlank String periodo,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal calificacion) {}

    public record NotaUpdateDto(
            @NotBlank String periodo, @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal calificacion) {}

    private final NotaRepository repo;

    public NotaController(NotaRepository repo) { this.repo = repo; }

    @GetMapping("/estudiante/{estudianteId}")
    public List<Map<String, Object>> porEstudiante(@PathVariable int estudianteId) { return repo.listarPorEstudiante(estudianteId); }

    @GetMapping("/estudiante/{estudianteId}/promedio")
    public Map<String, Object> promedio(@PathVariable int estudianteId) { return repo.promedio(estudianteId); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody NotaDto d) {
        return Respuestas.creado(repo.crear(d.estudianteId(), d.materiaId(), d.periodo(), d.calificacion()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody NotaUpdateDto d) {
        return Respuestas.filas(repo.actualizar(id, d.periodo(), d.calificacion()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
