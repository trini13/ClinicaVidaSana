-- =====================================================
-- Clínica Vida Sana - DSY1102 EFT (borrador del caso)
-- Motor: MySQL / MariaDB (XAMPP)
-- =====================================================

DROP DATABASE IF EXISTS clinica;
CREATE DATABASE clinica CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE clinica;

-- Una especialidad médica y su valor base de consulta
CREATE TABLE especialidad (
    id_especialidad INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(60)  NOT NULL UNIQUE,
    valor_base      INT          NOT NULL
);

CREATE TABLE paciente (
    id_paciente      INT AUTO_INCREMENT PRIMARY KEY,
    rut              VARCHAR(12)  NOT NULL UNIQUE,
    nombre           VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE         NOT NULL,
    telefono         VARCHAR(15)  NOT NULL
);

-- Un profesional puede ser MEDICO o ENFERMERO (herencia en el modelo Java).
-- MEDICO usa id_especialidad; ENFERMERO usa turno.
-- Esa regla se valida en Java (no con CHECK, por compatibilidad con phpMyAdmin).
CREATE TABLE profesional (
    id_profesional  INT AUTO_INCREMENT PRIMARY KEY,
    rut             VARCHAR(12)  NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    tipo            ENUM('MEDICO','ENFERMERO') NOT NULL,
    id_especialidad INT NULL,
    turno           ENUM('DIA','NOCHE') NULL,
    CONSTRAINT fk_prof_especialidad
        FOREIGN KEY (id_especialidad) REFERENCES especialidad(id_especialidad)
);

CREATE TABLE cita (
    id_cita        INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente    INT          NOT NULL,
    id_profesional INT          NOT NULL,
    fecha_hora     DATETIME     NOT NULL,
    motivo         VARCHAR(200) NOT NULL,
    CONSTRAINT fk_cita_paciente
        FOREIGN KEY (id_paciente) REFERENCES paciente(id_paciente),
    CONSTRAINT fk_cita_profesional
        FOREIGN KEY (id_profesional) REFERENCES profesional(id_profesional)
);

-- ---------------- Datos de prueba ----------------
INSERT INTO especialidad (nombre, valor_base) VALUES
    ('Medicina General', 25000),
    ('Pediatría',        30000),
    ('Traumatología',    40000);

INSERT INTO paciente (rut, nombre, fecha_nacimiento, telefono) VALUES
    ('12345678-5', 'Ana Rojas',   '1990-04-12', '+56911111111'),
    ('9876543-2',  'Luis Pérez',  '1985-09-30', '+56922222222');

INSERT INTO profesional (rut, nombre, tipo, id_especialidad, turno) VALUES
    ('11111111-1', 'Dra. Carla Soto',  'MEDICO',    1,    NULL),
    ('22222222-2', 'Dr. Mario Vera',   'MEDICO',    3,    NULL),
    ('33333333-3', 'Paula Núñez',      'ENFERMERO', NULL, 'NOCHE');

INSERT INTO cita (id_paciente, id_profesional, fecha_hora, motivo) VALUES
    (1, 1, '2026-12-15 10:00:00', 'Control general'),
    (2, 3, '2026-12-16 21:30:00', 'Curación de herida');
