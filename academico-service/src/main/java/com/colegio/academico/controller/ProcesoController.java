package com.colegio.academico.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.academico.repository.ProcesoRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/procesos")
public class ProcesoController {

    public record ProcesoDto(@NotBlank String nombre, @NotBlank String descripcion, String requisitos, String pasos) {}

    private final ProcesoRepository repo;

    public ProcesoController(ProcesoRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> listar() { return repo.listar(); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody ProcesoDto d) {
        return Respuestas.creado(repo.crear(d.nombre(), d.descripcion(), d.requisitos(), d.pasos()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody ProcesoDto d) {
        return Respuestas.filas(repo.actualizar(id, d.nombre(), d.descripcion(), d.requisitos(), d.pasos()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
