package com.colegio.academico.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.academico.repository.MateriaRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/materias")
public class MateriaController {

    public record MateriaDto(@NotBlank String nombre) {}

    private final MateriaRepository repo;

    public MateriaController(MateriaRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> listar() { return repo.listar(); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody MateriaDto d) { return Respuestas.creado(repo.crear(d.nombre())); }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody MateriaDto d) {
        return Respuestas.filas(repo.actualizar(id, d.nombre()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
