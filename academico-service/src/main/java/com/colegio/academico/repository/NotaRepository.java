package com.colegio.academico.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.academico.db.Sp;

@Repository
public class NotaRepository {
    private final Sp sp;

    public NotaRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(int estudianteId, int materiaId, String periodo, BigDecimal calificacion) {
        return sp.one("sp_nota_crear", estudianteId, materiaId, periodo, calificacion);
    }
    public List<Map<String, Object>> listarPorEstudiante(int estudianteId) {
        return sp.call("sp_nota_listar_por_estudiante", estudianteId);
    }
    public Map<String, Object> promedio(int estudianteId) { return sp.one("sp_nota_promedio", estudianteId); }
    public Map<String, Object> actualizar(int id, String periodo, BigDecimal calificacion) {
        return sp.one("sp_nota_actualizar", id, periodo, calificacion);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_nota_eliminar", id); }
}
