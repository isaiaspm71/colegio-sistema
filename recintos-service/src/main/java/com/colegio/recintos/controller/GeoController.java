package com.colegio.recintos.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.colegio.recintos.repository.AulaRepository;
import com.colegio.recintos.repository.RecintoRepository;

/**
 * API de GEOLOCALIZACION para recintos y aulas.
 *  - /api/geo/cercanos : recintos ordenados por distancia a un punto (Haversine, calculado en MySQL)
 *  - /api/geo/aulas/{id}: ubicacion exacta de un aula + enlace a OpenStreetMap
 */
@RestController
@RequestMapping("/api/geo")
public class GeoController {

    private final RecintoRepository recintos;
    private final AulaRepository aulas;

    public GeoController(RecintoRepository recintos, AulaRepository aulas) {
        this.recintos = recintos;
        this.aulas = aulas;
    }

    @GetMapping("/cercanos")
    public List<Map<String, Object>> cercanos(@RequestParam double lat, @RequestParam double lng,
                                              @RequestParam(defaultValue = "50") double radioKm) {
        return recintos.cercanos(lat, lng, radioKm);
    }

    @GetMapping("/aulas/{id}")
    public ResponseEntity<Map<String, Object>> ubicacionAula(@PathVariable int id) {
        Map<String, Object> aula = aulas.obtener(id);
        if (aula == null) return Respuestas.uno(null);
        Map<String, Object> r = new LinkedHashMap<>(aula);
        String lat = String.valueOf(aula.get("latitud"));
        String lng = String.valueOf(aula.get("longitud"));
        r.put("mapaUrl", "https://www.openstreetmap.org/?mlat=" + lat + "&mlon=" + lng + "#map=19/" + lat + "/" + lng);
        return ResponseEntity.ok(r);
    }
}
