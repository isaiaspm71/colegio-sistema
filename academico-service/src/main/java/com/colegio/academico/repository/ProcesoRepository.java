package com.colegio.academico.repository;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.academico.db.Sp;

@Repository
public class ProcesoRepository {
    private final Sp sp;

    public ProcesoRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(String nombre, String descripcion, String requisitos, String pasos) {
        return sp.one("sp_proceso_crear", nombre, descripcion, requisitos, pasos);
    }
    public List<Map<String, Object>> listar() { return sp.call("sp_proceso_listar"); }
    public Map<String, Object> actualizar(int id, String nombre, String descripcion, String requisitos, String pasos) {
        return sp.one("sp_proceso_actualizar", id, nombre, descripcion, requisitos, pasos);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_proceso_eliminar", id); }
}
