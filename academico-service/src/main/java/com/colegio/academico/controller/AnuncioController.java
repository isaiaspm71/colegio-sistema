package com.colegio.academico.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.academico.repository.AnuncioRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    public record AnuncioDto(@NotBlank String titulo, @NotBlank String contenido, String gradoDestino) {}

    private final AnuncioRepository repo;

    public AnuncioController(AnuncioRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> listar() { return repo.listar(); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody AnuncioDto d) {
        return Respuestas.creado(repo.crear(d.titulo(), d.contenido(), blankToNull(d.gradoDestino())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody AnuncioDto d) {
        return Respuestas.filas(repo.actualizar(id, d.titulo(), d.contenido(), blankToNull(d.gradoDestino())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s; }
}
