package com.colegio.academico.repository;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.academico.db.Sp;

@Repository
public class MateriaRepository {
    private final Sp sp;

    public MateriaRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(String nombre) { return sp.one("sp_materia_crear", nombre); }
    public List<Map<String, Object>> listar() { return sp.call("sp_materia_listar"); }
    public Map<String, Object> actualizar(int id, String nombre) { return sp.one("sp_materia_actualizar", id, nombre); }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_materia_eliminar", id); }
}
