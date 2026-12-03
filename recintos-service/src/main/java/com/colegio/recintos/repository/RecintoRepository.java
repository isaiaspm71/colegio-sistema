package com.colegio.recintos.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.recintos.db.Sp;

@Repository
public class RecintoRepository {
    private final Sp sp;

    public RecintoRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(String nombre, String ciudad, String direccion, String telefono,
                                     BigDecimal latitud, BigDecimal longitud) {
        return sp.one("sp_recinto_crear", nombre, ciudad, direccion, telefono, latitud, longitud);
    }
    public List<Map<String, Object>> listar() { return sp.call("sp_recinto_listar"); }
    public Map<String, Object> obtener(int id) { return sp.one("sp_recinto_obtener", id); }
    public Map<String, Object> actualizar(int id, String nombre, String ciudad, String direccion, String telefono,
                                          BigDecimal latitud, BigDecimal longitud) {
        return sp.one("sp_recinto_actualizar", id, nombre, ciudad, direccion, telefono, latitud, longitud);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_recinto_eliminar", id); }
    public List<Map<String, Object>> cercanos(double lat, double lng, double radioKm) {
        return sp.call("sp_recintos_cercanos", lat, lng, radioKm);
    }
}
