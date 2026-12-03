package com.colegio.recintos.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.recintos.repository.RecintoRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/recintos")
public class RecintoController {

    public record RecintoDto(
            @NotBlank String nombre, @NotBlank String ciudad, String direccion, String telefono,
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitud,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitud) {}

    private final RecintoRepository repo;

    public RecintoController(RecintoRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Map<String, Object>> listar() { return repo.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable int id) { return Respuestas.uno(repo.obtener(id)); }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody RecintoDto d) {
        return Respuestas.creado(repo.crear(d.nombre(), d.ciudad(), d.direccion(), d.telefono(), d.latitud(), d.longitud()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @Valid @RequestBody RecintoDto d) {
        return Respuestas.filas(repo.actualizar(id, d.nombre(), d.ciudad(), d.direccion(), d.telefono(), d.latitud(), d.longitud()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable int id) { return Respuestas.filas(repo.eliminar(id)); }
}
