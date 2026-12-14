-- Migración incremental. Seleccionar explícitamente el esquema de destino.
-- Ejecutar las comprobaciones del README antes del DDL. Las sentencias de
-- MySQL se confirman por separado; detener el lote en el primer error.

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
