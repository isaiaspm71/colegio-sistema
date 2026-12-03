package com.colegio.academico.repository;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.academico.db.Sp;

@Repository
public class EstudianteRepository {
    private final Sp sp;

    public EstudianteRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(String matricula, String nombre, String apellido, String email,
                                     String grado, String seccion, Integer recintoId) {
        return sp.one("sp_estudiante_crear", matricula, nombre, apellido, email, grado, seccion, recintoId);
    }
    public List<Map<String, Object>> listar() { return sp.call("sp_estudiante_listar"); }
    public Map<String, Object> obtener(int id) { return sp.one("sp_estudiante_obtener", id); }
    public Map<String, Object> porMatricula(String matricula) { return sp.one("sp_estudiante_por_matricula", matricula); }
    public Map<String, Object> actualizar(int id, String matricula, String nombre, String apellido, String email,
                                          String grado, String seccion, Integer recintoId) {
        return sp.one("sp_estudiante_actualizar", id, matricula, nombre, apellido, email, grado, seccion, recintoId);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_estudiante_eliminar", id); }
}
