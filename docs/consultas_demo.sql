-- Consultas para mostrar la base de datos en el video (VS Code + SQLTools).
-- Selecciona una consulta y pulsa Ctrl+E Ctrl+E (Run on active connection).
-- Usa la conexion "Colegio MySQL - academico" para las primeras y "recintos" para las ultimas.

-- ===== colegio_academico =====
SELECT * FROM estudiantes;
SELECT * FROM materias;
SELECT * FROM anuncios ORDER BY fecha DESC;
SELECT * FROM procesos;

-- Notas con nombres (JOIN)
SELECT e.matricula, e.nombre, e.apellido, m.nombre AS materia, n.periodo, n.calificacion
FROM notas n
JOIN estudiantes e ON e.id = n.estudiante_id
JOIN materias m ON m.id = n.materia_id
ORDER BY e.apellido, n.periodo, m.nombre;

-- Llamar stored procedures
CALL sp_estudiante_listar();
CALL sp_estudiante_por_matricula('2025-0001');
CALL sp_nota_listar_por_estudiante(1);
CALL sp_nota_promedio(1);
CALL sp_anuncio_listar();

-- Ver todos los stored procedures de las dos bases de datos
SELECT ROUTINE_SCHEMA AS base_datos, ROUTINE_NAME AS procedimiento
FROM information_schema.ROUTINES
WHERE ROUTINE_TYPE = 'PROCEDURE' AND ROUTINE_SCHEMA LIKE 'colegio%'
ORDER BY ROUTINE_SCHEMA, ROUTINE_NAME;

-- ===== colegio_recintos (cambia la conexion a "recintos") =====
SELECT * FROM recintos;
SELECT * FROM aulas;
CALL sp_aula_listar(NULL);
CALL sp_recintos_cercanos(19.4517, -70.6970, 100);   -- cerca de Santiago, radio 100 km
