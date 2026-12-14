-- PROYECTO FINAL CLIENTE SERVIDOR
-- Sistema de Gestion de Videojuegos y Torneos

CREATE DATABASE IF NOT EXISTS VideojuegosTorneosDB_Final;

USE VideojuegosTorneosDB_Final;

-- TABLA USUARIOS

CREATE TABLE IF NOT EXISTS usuarios (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL,
    clave VARCHAR(255) NOT NULL,
    rol ENUM('Administrador', 'Organizador', 'Participante') NOT NULL
);

-- TABLA VIDEOJUEGOS

CREATE TABLE IF NOT EXISTS videojuegos (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(100) NOT NULL,
    plataforma VARCHAR(100) NOT NULL
);

-- TABLA TORNEOS

CREATE TABLE IF NOT EXISTS torneos (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    codigo_videojuego VARCHAR(20) NOT NULL,
    cupo_maximo INT NOT NULL,
    estado VARCHAR(20) NOT NULL,

    FOREIGN KEY (codigo_videojuego)
        REFERENCES videojuegos(codigo)
);

-- TABLA INSCRIPCIONES

CREATE TABLE IF NOT EXISTS inscripciones (
    codigo VARCHAR(20) PRIMARY KEY,
    codigo_usuario VARCHAR(20) NOT NULL,
    codigo_torneo VARCHAR(20) NOT NULL,

    FOREIGN KEY (codigo_usuario)
        REFERENCES usuarios(codigo),

    FOREIGN KEY (codigo_torneo)
        REFERENCES torneos(codigo)
);

-- TABLA PARTIDAS

CREATE TABLE IF NOT EXISTS partidas (
    codigo VARCHAR(20) PRIMARY KEY,
    codigo_torneo VARCHAR(20) NOT NULL,
    codigo_jugador1 VARCHAR(20) NOT NULL,
    codigo_jugador2 VARCHAR(20) NOT NULL,
    codigo_ganador VARCHAR(20),

    FOREIGN KEY (codigo_torneo)
        REFERENCES torneos(codigo),

    FOREIGN KEY (codigo_jugador1)
        REFERENCES usuarios(codigo),

    FOREIGN KEY (codigo_jugador2)
        REFERENCES usuarios(codigo),

    FOREIGN KEY (codigo_ganador)
        REFERENCES usuarios(codigo)
);

-- USUARIOS DE DEMOSTRACION

INSERT INTO usuarios (codigo, nombre, usuario, clave, rol)
VALUES
('U001', 'Nelson Cardona', 'nelson', '123', 'Participante'),
('U002', 'Administrador de prueba', 'admin', '123', 'Administrador'),
('U003', 'Organizador de prueba', 'organizador', '123', 'Organizador'),
('U004', 'Ana Prueba', 'ana', '123', 'Participante'),
('U005', 'Bruno Prueba', 'bruno', '123', 'Participante');

-- VIDEOJUEGOS DE DEMOSTRACION

INSERT INTO videojuegos (codigo, nombre, genero, plataforma)
VALUES
('V001', 'EA Sports FC', 'Deportes', 'PC'),
('V002', 'Rocket League', 'Deportes', 'PC'),
('V003', 'Minecraft', 'Supervivencia', 'PC'),
('V004', 'Fortnite', 'Battle Royale', 'Multiplataforma');

-- TORNEOS DE DEMOSTRACION

INSERT INTO torneos
(codigo, nombre, codigo_videojuego, cupo_maximo, estado)
VALUES
('T001', 'Torneo EA Sports FC', 'V001', 8, 'Abierto'),
('T002', 'Campeonato Rocket League', 'V002', 4, 'Abierto'),
('T003', 'Competencia Minecraft', 'V003', 6, 'EnCurso'),
('T004', 'Torneo Fortnite', 'V004', 10, 'Finalizado'),
('T005', 'Torneo de concurrencia', 'V001', 1, 'Abierto');

-- CONSULTAS DE COMPROBACION

SELECT codigo, nombre, usuario, rol FROM usuarios;

SELECT * FROM videojuegos;

SELECT * FROM torneos;

SELECT * FROM inscripciones;

SELECT * FROM partidas;