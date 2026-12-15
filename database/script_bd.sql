-- =====================================================================
-- Evaluacion Final DAW - Unidad II
-- Base de datos MySQL del sistema de gestion de estudiantes
-- Autor: Juan Carlos Chahuayo Martinez
--
-- Ejecutar en MySQL Workbench con un usuario administrador.
-- Nota: el backend (Hibernate, ddl-auto=update) tambien crea las tablas
-- automaticamente; este script deja la base lista sin depender de ello.
-- =====================================================================

-- 1. Base de datos
CREATE DATABASE IF NOT EXISTS evaluacion_final_daw
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. Usuario de la aplicacion (el backend se conecta con el)
CREATE USER IF NOT EXISTS 'daw_app'@'localhost' IDENTIFIED BY 'DawExamen2026!';
CREATE USER IF NOT EXISTS 'daw_app'@'127.0.0.1' IDENTIFIED BY 'DawExamen2026!';
GRANT ALL PRIVILEGES ON evaluacion_final_daw.* TO 'daw_app'@'localhost';
GRANT ALL PRIVILEGES ON evaluacion_final_daw.* TO 'daw_app'@'127.0.0.1';
FLUSH PRIVILEGES;

USE evaluacion_final_daw;

-- 3. Usuarios del sistema (login con JWT; password guardado con BCrypt)
CREATE TABLE IF NOT EXISTS usuarios (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  fecha_registro DATETIME(6)  NOT NULL,
  nombre         VARCHAR(100) NOT NULL,
  password       VARCHAR(100) NOT NULL,
  username       VARCHAR(40)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Estudiantes
CREATE TABLE IF NOT EXISTS estudiantes (
  id                  BIGINT       NOT NULL AUTO_INCREMENT,
  apellidos           VARCHAR(80)  NOT NULL,
  carrera_profesional VARCHAR(100) NOT NULL,
  codigo              VARCHAR(12)  NOT NULL,
  correo_electronico  VARCHAR(120) NOT NULL,
  dni                 VARCHAR(8)   NOT NULL,
  nombres             VARCHAR(80)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_estudiantes_codigo (codigo),
  UNIQUE KEY uk_estudiantes_dni (dni),
  UNIQUE KEY uk_estudiantes_correo (correo_electronico)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Datos de ejemplo (el usuario admin / Admin2026 lo crea el backend
--    al iniciar, porque la contrasena debe cifrarse con BCrypt)
INSERT IGNORE INTO estudiantes (codigo, dni, nombres, apellidos, correo_electronico, carrera_profesional) VALUES
('2022100011', '70451236', 'Andrea Lucía',    'Quispe Rojas',        'andrea.quispe@uncp.edu.pe',   'Ingeniería de Sistemas'),
('2022100024', '71589324', 'Bruno Alonso',    'Huamán Ccanto',       'bruno.huaman@uncp.edu.pe',    'Ingeniería de Sistemas'),
('2021200037', '72031458', 'Camila Rosa',     'Pérez Vilca',         'camila.perez@uncp.edu.pe',    'Ingeniería Civil'),
('2023300041', '73864512', 'Diego Martín',    'Torres Inga',         'diego.torres@uncp.edu.pe',    'Ingeniería Electrónica'),
('2020400058', '70912384', 'Elena Sofía',     'Mendoza Rivera',      'elena.mendoza@uncp.edu.pe',   'Administración de Empresas'),
('2022500063', '71345698', 'Fernando José',   'Ramos Poma',          'fernando.ramos@uncp.edu.pe',  'Contabilidad'),
('2023100079', '74125863', 'Gabriela Inés',   'Salazar Ñahui',       'gabriela.salazar@uncp.edu.pe','Ingeniería de Sistemas'),
('2021600082', '72658741', 'Hugo Renato',     'Cárdenas Limaymanta', 'hugo.cardenas@uncp.edu.pe',   'Arquitectura');

-- 6. Consultas de verificacion
SELECT * FROM estudiantes;
SELECT id, nombre, username, password, fecha_registro FROM usuarios;
DESCRIBE estudiantes;
