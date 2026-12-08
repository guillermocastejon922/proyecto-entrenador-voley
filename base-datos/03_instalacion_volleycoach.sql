-- VolleyCoach. Instalación completa desde cero en MySQL 8.0.
-- Alternativa a 01_esquema.sql y 02_catalogo_materiales.sql.
-- Usar en un servidor donde aún no exista volleycoach. Si ya se ejecutó 01,
-- usar 02 para añadir materiales tras revisar la base y los datos existentes.
-- Ejecutar como un lote que se detenga en el primer error, sin --force.
-- CREATE DATABASE debe fallar si volleycoach ya existe.

-- 1. Crear y seleccionar la base de datos
CREATE DATABASE volleycoach
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE volleycoach;

-- 2. Entrenadores
CREATE TABLE entrenador (
    id INT AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    CONSTRAINT pk_entrenador PRIMARY KEY (id),
    CONSTRAINT uq_entrenador_email UNIQUE (email)
) ENGINE = InnoDB;

-- 3. Ejercicios
CREATE TABLE ejercicio (
    id INT AUTO_INCREMENT,
    entrenador_id INT NOT NULL,
    titulo TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    tipo VARCHAR(10)
        CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    duracion_minutos INT NOT NULL,
    jugadores_minimos INT NOT NULL,
    jugadores_maximos INT NULL,

    CONSTRAINT pk_ejercicio PRIMARY KEY (id),

    CONSTRAINT fk_ejercicio_entrenador
        FOREIGN KEY (entrenador_id)
        REFERENCES entrenador (id)
        ON DELETE RESTRICT,

    CONSTRAINT ck_ejercicio_tipo
        CHECK (tipo IN ('ANALITICO', 'SINTETICO', 'GLOBAL')),

    CONSTRAINT ck_ejercicio_duracion
        CHECK (duracion_minutos >= 1),

    CONSTRAINT ck_ejercicio_jugadores
        CHECK (
            jugadores_minimos >= 1
            AND (
                jugadores_maximos IS NULL
                OR jugadores_maximos >= jugadores_minimos
            )
        ),

    INDEX ix_ejercicio_entrenador (entrenador_id)
) ENGINE = InnoDB;

-- 4. Catálogo de objetivos
CREATE TABLE objetivo (
    codigo VARCHAR(32)
        CHARACTER SET ascii COLLATE ascii_bin NOT NULL,

    CONSTRAINT pk_objetivo PRIMARY KEY (codigo)
) ENGINE = InnoDB;

-- 5. Objetivos asignados a cada ejercicio
CREATE TABLE ejercicio_objetivo (
    ejercicio_id INT NOT NULL,
    objetivo_codigo VARCHAR(32)
        CHARACTER SET ascii COLLATE ascii_bin NOT NULL,

    CONSTRAINT pk_ejercicio_objetivo
        PRIMARY KEY (ejercicio_id, objetivo_codigo),

    CONSTRAINT fk_eo_ejercicio
        FOREIGN KEY (ejercicio_id)
        REFERENCES ejercicio (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_eo_objetivo
        FOREIGN KEY (objetivo_codigo)
        REFERENCES objetivo (codigo)
        ON DELETE RESTRICT
) ENGINE = InnoDB;

-- 6. Catálogo de materiales
CREATE TABLE material (
    nombre VARCHAR(100) NOT NULL,

    CONSTRAINT pk_material PRIMARY KEY (nombre)
) ENGINE = InnoDB;

-- 7. Materiales y cantidades de cada ejercicio
CREATE TABLE ejercicio_material (
    ejercicio_id INT NOT NULL,
    material_nombre VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL,

    CONSTRAINT pk_ejercicio_material
        PRIMARY KEY (ejercicio_id, material_nombre),

    CONSTRAINT fk_em_ejercicio
        FOREIGN KEY (ejercicio_id)
        REFERENCES ejercicio (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_em_material
        FOREIGN KEY (material_nombre)
        REFERENCES material (nombre)
        ON DELETE RESTRICT,

    CONSTRAINT ck_em_cantidad
        CHECK (cantidad >= 1)
) ENGINE = InnoDB;

-- 8. Carga inicial de los catálogos
START TRANSACTION;

INSERT INTO objetivo (codigo) VALUES
    ('RECEPCION'),
    ('SAQUE'),
    ('DEFENSA'),
    ('COLOCACION'),
    ('ATAQUE'),
    ('BLOQUEO'),
    ('PREPARACION_FISICA');

-- Catálogo aprobado por Guille y Josele el 08/12/2026.
INSERT INTO material (nombre) VALUES
    ('balon'),
    ('cono'),
    ('red'),
    ('aro'),
    ('peto');

COMMIT;
