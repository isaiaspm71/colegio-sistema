package com.colegio.academico.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.academico.repository.EstudianteRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    public record EstudianteDto(
            @NotBlank String matricula, @NotBlank String nombre, @NotBlank String apellido,
            String email, @NotBlank String grado, @NotBlank String seccion, Integer recintoId) {}

    private final EstudianteRepository repo;

    public EstudianteController(EstudianteRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> listar() { return repo.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable int id) { return Respuestas.uno(repo.obtener(id)); }

    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<Map<String, Object>> porMatricula(@PathVariable String matricula) {
        return Respuestas.uno(repo.porMatricula(matricula));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody EstudianteDto d) {
        return Respuestas.creado(repo.crear(d.matricula(), d.nombre(), d.apellido(), d.email(), d.grado(), d.seccion(), d.recintoId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody EstudianteDto d) {
        return Respuestas.filas(repo.actualizar(id, d.matricula(), d.nombre(), d.apellido(), d.email(), d.grado(), d.seccion(), d.recintoId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
