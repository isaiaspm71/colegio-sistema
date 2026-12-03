package com.colegio.recintos.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.recintos.db.Sp;

@Repository
public class AulaRepository {
    private final Sp sp;

    public AulaRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(int recintoId, String codigo, String nombre, String edificio, Integer piso,
                                     Integer capacidad, BigDecimal latitud, BigDecimal longitud) {
        return sp.one("sp_aula_crear", recintoId, codigo, nombre, edificio, piso, capacidad, latitud, longitud);
    }
    /** recintoId = null devuelve las aulas de todos los recintos. */
    public List<Map<String, Object>> listar(Integer recintoId) { return sp.call("sp_aula_listar", recintoId); }
    public Map<String, Object> obtener(int id) { return sp.one("sp_aula_obtener", id); }
    public Map<String, Object> actualizar(int id, int recintoId, String codigo, String nombre, String edificio,
                                          Integer piso, Integer capacidad, BigDecimal latitud, BigDecimal longitud) {
        return sp.one("sp_aula_actualizar", id, recintoId, codigo, nombre, edificio, piso, capacidad, latitud, longitud);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_aula_eliminar", id); }
}
