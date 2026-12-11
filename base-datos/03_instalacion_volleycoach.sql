-- VolleyCoach. Instalación completa desde cero en MySQL 8.0.
-- Ruta única de instalación para una base nueva.
-- Usar en un servidor donde aún no exista volleycoach. Si ya se ejecutó 01,
-- seguir la ruta incremental del README (02 si falta el catálogo, luego 04).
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

-- 8. Entrenamientos (mismo DDL que 04_entrenamientos_relacional.sql)
CREATE TABLE entrenamiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    entrenador_id INT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    fecha DATE NOT NULL,
    objetivos VARCHAR(2000) NOT NULL,
    INDEX ix_entrenamiento_entrenador (entrenador_id, fecha, id),
    CONSTRAINT fk_entrenamiento_entrenador FOREIGN KEY (entrenador_id)
        REFERENCES entrenador (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE entrenamiento_ejercicio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    entrenamiento_id INT NOT NULL,
    posicion INT NOT NULL,
    titulo TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    tipo VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    duracion_minutos INT NOT NULL,
    jugadores_minimos INT NOT NULL,
    jugadores_maximos INT NULL,
    CONSTRAINT uq_entrenamiento_posicion UNIQUE (entrenamiento_id, posicion),
    CONSTRAINT fk_te_entrenamiento FOREIGN KEY (entrenamiento_id)
        REFERENCES entrenamiento (id) ON DELETE CASCADE,
    CONSTRAINT ck_te_posicion CHECK (posicion >= 0),
    CONSTRAINT ck_te_tipo CHECK (CAST(tipo AS BINARY) IN ('ANALITICO', 'SINTETICO', 'GLOBAL')),
    CONSTRAINT ck_te_duracion CHECK (duracion_minutos >= 1),
    CONSTRAINT ck_te_jugadores CHECK (
        jugadores_minimos >= 1 AND (jugadores_maximos IS NULL OR jugadores_maximos >= jugadores_minimos)
    )
) ENGINE = InnoDB;

CREATE TABLE entrenamiento_objetivo (
    entrenamiento_ejercicio_id INT NOT NULL,
    objetivo_codigo VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    PRIMARY KEY (entrenamiento_ejercicio_id, objetivo_codigo),
    INDEX ix_to_objetivo (objetivo_codigo),
    CONSTRAINT fk_to_copia FOREIGN KEY (entrenamiento_ejercicio_id)
        REFERENCES entrenamiento_ejercicio (id) ON DELETE CASCADE,
    CONSTRAINT fk_to_objetivo FOREIGN KEY (objetivo_codigo)
        REFERENCES objetivo (codigo) ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE entrenamiento_material (
    entrenamiento_ejercicio_id INT NOT NULL,
    material_nombre VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (entrenamiento_ejercicio_id, material_nombre),
    INDEX ix_tm_material (material_nombre),
    CONSTRAINT fk_tm_copia FOREIGN KEY (entrenamiento_ejercicio_id)
        REFERENCES entrenamiento_ejercicio (id) ON DELETE CASCADE,
    CONSTRAINT fk_tm_material FOREIGN KEY (material_nombre)
        REFERENCES material (nombre) ON DELETE RESTRICT,
    CONSTRAINT ck_tm_cantidad CHECK (cantidad >= 1)
) ENGINE = InnoDB;

-- 9. Carga inicial de los catálogos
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
