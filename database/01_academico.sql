-- =====================================================================
-- Colegio San Ramón Nonato - Base de datos del microservicio ACADEMICO
-- Motor: MySQL 8.x   |   Todos los CRUD se hacen con STORED PROCEDURES
-- =====================================================================
DROP DATABASE IF EXISTS colegio_academico;
CREATE DATABASE colegio_academico CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE colegio_academico;

-- ---------------------------------------------------------------------
-- TABLAS
-- ---------------------------------------------------------------------
CREATE TABLE estudiantes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    matricula   VARCHAR(20)  NOT NULL UNIQUE,
    nombre      VARCHAR(80)  NOT NULL,
    apellido    VARCHAR(80)  NOT NULL,
    email       VARCHAR(120),
    grado       VARCHAR(20)  NOT NULL,
    seccion     VARCHAR(5)   NOT NULL,
    recinto_id  INT NULL COMMENT 'Referencia logica al microservicio de recintos',
    activo      TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE materias (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE notas (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    estudiante_id  INT NOT NULL,
    materia_id     INT NOT NULL,
    periodo        VARCHAR(10) NOT NULL,
    calificacion   DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_nota_est FOREIGN KEY (estudiante_id) REFERENCES estudiantes(id) ON DELETE CASCADE,
    CONSTRAINT fk_nota_mat FOREIGN KEY (materia_id)    REFERENCES materias(id)    ON DELETE CASCADE,
    CONSTRAINT ck_nota CHECK (calificacion BETWEEN 0 AND 100)
);

CREATE TABLE anuncios (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    titulo         VARCHAR(150) NOT NULL,
    contenido      TEXT NOT NULL,
    fecha          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    grado_destino  VARCHAR(20) NULL COMMENT 'NULL = para todos'
);

CREATE TABLE procesos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(120) NOT NULL,
    descripcion  TEXT NOT NULL,
    requisitos   TEXT,
    pasos        TEXT
);

-- ---------------------------------------------------------------------
-- STORED PROCEDURES
-- ---------------------------------------------------------------------
DELIMITER $$

-- ===== ESTUDIANTES =====
CREATE PROCEDURE sp_estudiante_crear(
    IN p_matricula VARCHAR(20), IN p_nombre VARCHAR(80), IN p_apellido VARCHAR(80),
    IN p_email VARCHAR(120), IN p_grado VARCHAR(20), IN p_seccion VARCHAR(5), IN p_recinto_id INT)
BEGIN
    INSERT INTO estudiantes (matricula, nombre, apellido, email, grado, seccion, recinto_id)
    VALUES (p_matricula, p_nombre, p_apellido, p_email, p_grado, p_seccion, p_recinto_id);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_estudiante_listar()
BEGIN
    SELECT id, matricula, nombre, apellido, email, grado, seccion, recinto_id AS recintoId
    FROM estudiantes WHERE activo = 1 ORDER BY apellido, nombre;
END$$

CREATE PROCEDURE sp_estudiante_obtener(IN p_id INT)
BEGIN
    SELECT id, matricula, nombre, apellido, email, grado, seccion, recinto_id AS recintoId
    FROM estudiantes WHERE id = p_id AND activo = 1;
END$$

CREATE PROCEDURE sp_estudiante_por_matricula(IN p_matricula VARCHAR(20))
BEGIN
    SELECT id, matricula, nombre, apellido, email, grado, seccion, recinto_id AS recintoId
    FROM estudiantes WHERE matricula = p_matricula AND activo = 1;
END$$

CREATE PROCEDURE sp_estudiante_actualizar(
    IN p_id INT, IN p_matricula VARCHAR(20), IN p_nombre VARCHAR(80), IN p_apellido VARCHAR(80),
    IN p_email VARCHAR(120), IN p_grado VARCHAR(20), IN p_seccion VARCHAR(5), IN p_recinto_id INT)
BEGIN
    UPDATE estudiantes
       SET matricula = p_matricula, nombre = p_nombre, apellido = p_apellido, email = p_email,
           grado = p_grado, seccion = p_seccion, recinto_id = p_recinto_id
     WHERE id = p_id AND activo = 1;
    SELECT ROW_COUNT() AS filas;
END$$

-- Eliminacion logica (se conserva el historial de notas)
CREATE PROCEDURE sp_estudiante_eliminar(IN p_id INT)
BEGIN
    UPDATE estudiantes SET activo = 0 WHERE id = p_id AND activo = 1;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== MATERIAS =====
CREATE PROCEDURE sp_materia_crear(IN p_nombre VARCHAR(80))
BEGIN
    INSERT INTO materias (nombre) VALUES (p_nombre);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_materia_listar()
BEGIN
    SELECT id, nombre FROM materias ORDER BY nombre;
END$$

CREATE PROCEDURE sp_materia_actualizar(IN p_id INT, IN p_nombre VARCHAR(80))
BEGIN
    UPDATE materias SET nombre = p_nombre WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_materia_eliminar(IN p_id INT)
BEGIN
    DELETE FROM materias WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== NOTAS =====
CREATE PROCEDURE sp_nota_crear(
    IN p_estudiante_id INT, IN p_materia_id INT, IN p_periodo VARCHAR(10), IN p_calificacion DECIMAL(5,2))
BEGIN
    INSERT INTO notas (estudiante_id, materia_id, periodo, calificacion)
    VALUES (p_estudiante_id, p_materia_id, p_periodo, p_calificacion);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_nota_listar_por_estudiante(IN p_estudiante_id INT)
BEGIN
    SELECT n.id, n.materia_id AS materiaId, m.nombre AS materia, n.periodo, n.calificacion
    FROM notas n JOIN materias m ON m.id = n.materia_id
    WHERE n.estudiante_id = p_estudiante_id
    ORDER BY n.periodo, m.nombre;
END$$

CREATE PROCEDURE sp_nota_promedio(IN p_estudiante_id INT)
BEGIN
    SELECT COALESCE(ROUND(AVG(calificacion), 2), 0) AS promedio, COUNT(*) AS total
    FROM notas WHERE estudiante_id = p_estudiante_id;
END$$

CREATE PROCEDURE sp_nota_actualizar(IN p_id INT, IN p_periodo VARCHAR(10), IN p_calificacion DECIMAL(5,2))
BEGIN
    UPDATE notas SET periodo = p_periodo, calificacion = p_calificacion WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_nota_eliminar(IN p_id INT)
BEGIN
    DELETE FROM notas WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== ANUNCIOS =====
CREATE PROCEDURE sp_anuncio_crear(IN p_titulo VARCHAR(150), IN p_contenido TEXT, IN p_grado_destino VARCHAR(20))
BEGIN
    INSERT INTO anuncios (titulo, contenido, grado_destino) VALUES (p_titulo, p_contenido, p_grado_destino);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_anuncio_listar()
BEGIN
    SELECT id, titulo, contenido, fecha, grado_destino AS gradoDestino
    FROM anuncios ORDER BY fecha DESC, id DESC;
END$$

CREATE PROCEDURE sp_anuncio_actualizar(
    IN p_id INT, IN p_titulo VARCHAR(150), IN p_contenido TEXT, IN p_grado_destino VARCHAR(20))
BEGIN
    UPDATE anuncios SET titulo = p_titulo, contenido = p_contenido, grado_destino = p_grado_destino
    WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_anuncio_eliminar(IN p_id INT)
BEGIN
    DELETE FROM anuncios WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== PROCESOS INSTITUCIONALES =====
CREATE PROCEDURE sp_proceso_crear(
    IN p_nombre VARCHAR(120), IN p_descripcion TEXT, IN p_requisitos TEXT, IN p_pasos TEXT)
BEGIN
    INSERT INTO procesos (nombre, descripcion, requisitos, pasos)
    VALUES (p_nombre, p_descripcion, p_requisitos, p_pasos);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_proceso_listar()
BEGIN
    SELECT id, nombre, descripcion, requisitos, pasos FROM procesos ORDER BY nombre;
END$$

CREATE PROCEDURE sp_proceso_actualizar(
    IN p_id INT, IN p_nombre VARCHAR(120), IN p_descripcion TEXT, IN p_requisitos TEXT, IN p_pasos TEXT)
BEGIN
    UPDATE procesos SET nombre = p_nombre, descripcion = p_descripcion,
                        requisitos = p_requisitos, pasos = p_pasos
    WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_proceso_eliminar(IN p_id INT)
BEGIN
    DELETE FROM procesos WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA
-- ---------------------------------------------------------------------
INSERT INTO estudiantes (matricula, nombre, apellido, email, grado, seccion, recinto_id) VALUES
 ('2025-0001', 'María',  'Fernández', 'maria.fernandez@colegio.test', '6to', 'A', 1),
 ('2025-0002', 'José',   'Martínez',  'jose.martinez@colegio.test',   '6to', 'A', 1),
 ('2025-0003', 'Ana',    'Rodríguez', 'ana.rodriguez@colegio.test',   '5to', 'B', 2),
 ('2025-0004', 'Luis',   'Peña',      'luis.pena@colegio.test',       '4to', 'A', 2),
 ('2025-0005', 'Camila', 'Santos',    'camila.santos@colegio.test',   '3ro', 'C', 3);

INSERT INTO materias (nombre) VALUES
 ('Matemática'), ('Lengua Española'), ('Ciencias Naturales'),
 ('Ciencias Sociales'), ('Inglés'), ('Educación Física');

INSERT INTO notas (estudiante_id, materia_id, periodo, calificacion)
SELECT e.id, m.id, p.periodo, 70 + MOD(e.id * 7 + m.id * 5 + p.n * 3, 26)
FROM estudiantes e
CROSS JOIN materias m
CROSS JOIN (SELECT 'P1' AS periodo, 1 AS n UNION ALL SELECT 'P2', 2) p;

INSERT INTO anuncios (titulo, contenido, grado_destino) VALUES
 ('Entrega de boletines del segundo periodo',
  'Los boletines se entregarán el próximo viernes de 8:00 a.m. a 12:00 p.m. en cada aula, directamente a padres o tutores.', NULL),
 ('Jornada de orientación vocacional',
  'Los estudiantes de 6to grado participarán en la jornada de orientación vocacional el miércoles, en el salón multiuso del recinto.', '6to'),
 ('Reunión de padres y tutores',
  'Se convoca a todos los padres y tutores a la reunión general el jueves a las 6:00 p.m. para tratar el calendario de exámenes finales.', NULL);

INSERT INTO procesos (nombre, descripcion, requisitos, pasos) VALUES
 ('Inscripción y reinscripción',
  'Proceso para inscribir a un estudiante nuevo o reinscribir a uno que continúa en el siguiente año escolar.',
  'Acta de nacimiento, certificado médico, récord de notas del año anterior, 2 fotos 2x2 y copia de la cédula del padre, madre o tutor.',
  '1) Completar el formulario en secretaría. 2) Entregar los documentos. 3) Realizar el pago de inscripción en caja. 4) Recibir el comprobante y la asignación de grado y sección.'),
 ('Solicitud de récord de notas',
  'Permite obtener un documento oficial con las calificaciones del estudiante, necesario para traslados o trámites externos.',
  'Solicitud escrita del padre, madre o tutor y comprobante de pago del trámite.',
  '1) Llenar la solicitud en secretaría. 2) Pagar el derecho de trámite en caja. 3) Retirar el documento en un plazo de 3 días laborables.'),
 ('Justificación de ausencias',
  'Procedimiento para justificar las inasistencias de un estudiante.',
  'Carta firmada por el padre, madre o tutor y, si aplica, certificado médico.',
  '1) Entregar la carta y el certificado en coordinación docente dentro de los 3 días laborables posteriores a la ausencia. 2) Coordinación registra la justificación en el sistema.'),
 ('Traslado o retiro del colegio',
  'Proceso para retirar a un estudiante del colegio o trasladarlo a otro centro educativo.',
  'Solicitud escrita del tutor, carnet estudiantil y estar al día con los pagos.',
  '1) Solicitar el retiro en secretaría. 2) Devolver el carnet y materiales de biblioteca. 3) Retirar la documentación (récord de notas y certificado de traslado).');
