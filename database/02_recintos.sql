-- =====================================================================
-- Colegio San Ramón Nonato - Base de datos del microservicio RECINTOS (geolocalizacion)
-- Motor: MySQL 8.x   |   Todos los CRUD se hacen con STORED PROCEDURES
-- =====================================================================
DROP DATABASE IF EXISTS colegio_recintos;
CREATE DATABASE colegio_recintos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE colegio_recintos;

CREATE TABLE recintos (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    ciudad     VARCHAR(60)  NOT NULL,
    direccion  VARCHAR(200),
    telefono   VARCHAR(20),
    latitud    DECIMAL(9,6) NOT NULL,
    longitud   DECIMAL(9,6) NOT NULL,
    activo     TINYINT(1)   NOT NULL DEFAULT 1
);

CREATE TABLE aulas (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    recinto_id INT NOT NULL,
    codigo     VARCHAR(10) NOT NULL,
    nombre     VARCHAR(60) NOT NULL,
    edificio   VARCHAR(40),
    piso       INT,
    capacidad  INT,
    latitud    DECIMAL(9,6) NULL COMMENT 'Si es NULL se usa la ubicacion del recinto',
    longitud   DECIMAL(9,6) NULL,
    UNIQUE KEY uq_aula (recinto_id, codigo),
    CONSTRAINT fk_aula_recinto FOREIGN KEY (recinto_id) REFERENCES recintos(id) ON DELETE CASCADE
);

DELIMITER $$

-- ===== RECINTOS =====
CREATE PROCEDURE sp_recinto_crear(
    IN p_nombre VARCHAR(100), IN p_ciudad VARCHAR(60), IN p_direccion VARCHAR(200),
    IN p_telefono VARCHAR(20), IN p_latitud DECIMAL(9,6), IN p_longitud DECIMAL(9,6))
BEGIN
    INSERT INTO recintos (nombre, ciudad, direccion, telefono, latitud, longitud)
    VALUES (p_nombre, p_ciudad, p_direccion, p_telefono, p_latitud, p_longitud);
    SELECT LAST_INSERT_ID() AS id;
END$$

CREATE PROCEDURE sp_recinto_listar()
BEGIN
    SELECT id, nombre, ciudad, direccion, telefono, latitud, longitud
    FROM recintos WHERE activo = 1 ORDER BY ciudad, nombre;
END$$

CREATE PROCEDURE sp_recinto_obtener(IN p_id INT)
BEGIN
    SELECT id, nombre, ciudad, direccion, telefono, latitud, longitud
    FROM recintos WHERE id = p_id AND activo = 1;
END$$

CREATE PROCEDURE sp_recinto_actualizar(
    IN p_id INT, IN p_nombre VARCHAR(100), IN p_ciudad VARCHAR(60), IN p_direccion VARCHAR(200),
    IN p_telefono VARCHAR(20), IN p_latitud DECIMAL(9,6), IN p_longitud DECIMAL(9,6))
BEGIN
    UPDATE recintos
       SET nombre = p_nombre, ciudad = p_ciudad, direccion = p_direccion,
           telefono = p_telefono, latitud = p_latitud, longitud = p_longitud
     WHERE id = p_id AND activo = 1;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_recinto_eliminar(IN p_id INT)
BEGIN
    UPDATE recintos SET activo = 0 WHERE id = p_id AND activo = 1;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== AULAS =====
CREATE PROCEDURE sp_aula_crear(
    IN p_recinto_id INT, IN p_codigo VARCHAR(10), IN p_nombre VARCHAR(60), IN p_edificio VARCHAR(40),
    IN p_piso INT, IN p_capacidad INT, IN p_latitud DECIMAL(9,6), IN p_longitud DECIMAL(9,6))
BEGIN
    INSERT INTO aulas (recinto_id, codigo, nombre, edificio, piso, capacidad, latitud, longitud)
    VALUES (p_recinto_id, p_codigo, p_nombre, p_edificio, p_piso, p_capacidad, p_latitud, p_longitud);
    SELECT LAST_INSERT_ID() AS id;
END$$

-- p_recinto_id NULL = todas las aulas
CREATE PROCEDURE sp_aula_listar(IN p_recinto_id INT)
BEGIN
    SELECT a.id, a.recinto_id AS recintoId, r.nombre AS recinto, r.ciudad, a.codigo, a.nombre,
           a.edificio, a.piso, a.capacidad,
           COALESCE(a.latitud,  r.latitud)  AS latitud,
           COALESCE(a.longitud, r.longitud) AS longitud
    FROM aulas a JOIN recintos r ON r.id = a.recinto_id
    WHERE r.activo = 1 AND (p_recinto_id IS NULL OR a.recinto_id = p_recinto_id)
    ORDER BY r.nombre, a.codigo;
END$$

CREATE PROCEDURE sp_aula_obtener(IN p_id INT)
BEGIN
    SELECT a.id, a.recinto_id AS recintoId, r.nombre AS recinto, r.ciudad, r.direccion, a.codigo, a.nombre,
           a.edificio, a.piso, a.capacidad,
           COALESCE(a.latitud,  r.latitud)  AS latitud,
           COALESCE(a.longitud, r.longitud) AS longitud
    FROM aulas a JOIN recintos r ON r.id = a.recinto_id
    WHERE a.id = p_id;
END$$

CREATE PROCEDURE sp_aula_actualizar(
    IN p_id INT, IN p_recinto_id INT, IN p_codigo VARCHAR(10), IN p_nombre VARCHAR(60), IN p_edificio VARCHAR(40),
    IN p_piso INT, IN p_capacidad INT, IN p_latitud DECIMAL(9,6), IN p_longitud DECIMAL(9,6))
BEGIN
    UPDATE aulas
       SET recinto_id = p_recinto_id, codigo = p_codigo, nombre = p_nombre, edificio = p_edificio,
           piso = p_piso, capacidad = p_capacidad, latitud = p_latitud, longitud = p_longitud
     WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_aula_eliminar(IN p_id INT)
BEGIN
    DELETE FROM aulas WHERE id = p_id;
    SELECT ROW_COUNT() AS filas;
END$$

-- ===== GEOLOCALIZACION: recintos cercanos (formula de Haversine, resultado en km) =====
CREATE PROCEDURE sp_recintos_cercanos(IN p_lat DOUBLE, IN p_lng DOUBLE, IN p_radio_km DOUBLE)
BEGIN
    SELECT id, nombre, ciudad, direccion, telefono, latitud, longitud,
           ROUND(6371 * 2 * ASIN(SQRT(
               POW(SIN(RADIANS(latitud - p_lat) / 2), 2) +
               COS(RADIANS(p_lat)) * COS(RADIANS(latitud)) *
               POW(SIN(RADIANS(longitud - p_lng) / 2), 2)
           )), 2) AS distanciaKm
    FROM recintos
    WHERE activo = 1
    HAVING distanciaKm <= p_radio_km
    ORDER BY distanciaKm;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- DATOS DE PRUEBA
-- ---------------------------------------------------------------------
INSERT INTO recintos (nombre, ciudad, direccion, telefono, latitud, longitud) VALUES
 ('Recinto Santo Domingo', 'Santo Domingo', 'Distrito Nacional, zona central',   '809-555-0101', 18.486100, -69.931200),
 ('Recinto Santiago',      'Santiago',      'Santiago de los Caballeros, centro', '809-555-0102', 19.451700, -70.697000),
 ('Recinto La Vega',       'La Vega',       'La Vega, zona urbana',               '809-555-0103', 19.222000, -70.529000),
 ('Recinto Puerto Plata',  'Puerto Plata',  'Puerto Plata, zona urbana',          '809-555-0104', 19.793400, -70.688400);

INSERT INTO aulas (recinto_id, codigo, nombre, edificio, piso, capacidad, latitud, longitud) VALUES
 (1, 'A-101', 'Aula de Matemática',        'Edificio A', 1, 30, 18.486300, -69.931000),
 (1, 'A-202', 'Aula de Ciencias',          'Edificio A', 2, 28, 18.486300, -69.931000),
 (1, 'B-101', 'Laboratorio de Informática','Edificio B', 1, 25, 18.485900, -69.931500),
 (2, 'A-101', 'Aula de Lengua Española',   'Edificio A', 1, 32, 19.451900, -70.696800),
 (2, 'B-201', 'Aula de Inglés',            'Edificio B', 2, 30, NULL, NULL),
 (3, 'A-101', 'Aula de Ciencias Sociales', 'Edificio A', 1, 30, NULL, NULL),
 (3, 'A-102', 'Aula de Educación Física',  'Cancha',     1, 40, NULL, NULL),
 (4, 'A-101', 'Aula Multiuso',             'Edificio A', 1, 45, NULL, NULL);
