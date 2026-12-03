package com.colegio.academico.repository;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.colegio.academico.db.Sp;

@Repository
public class AnuncioRepository {
    private final Sp sp;

    public AnuncioRepository(Sp sp) { this.sp = sp; }

    public Map<String, Object> crear(String titulo, String contenido, String gradoDestino) {
        return sp.one("sp_anuncio_crear", titulo, contenido, gradoDestino);
    }
    public List<Map<String, Object>> listar() { return sp.call("sp_anuncio_listar"); }
    public Map<String, Object> actualizar(int id, String titulo, String contenido, String gradoDestino) {
        return sp.one("sp_anuncio_actualizar", id, titulo, contenido, gradoDestino);
    }
    public Map<String, Object> eliminar(int id) { return sp.one("sp_anuncio_eliminar", id); }
}
