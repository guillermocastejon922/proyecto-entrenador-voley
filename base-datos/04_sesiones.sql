-- Ejecutar una vez en la misma base de datos que utiliza VolleyCoach.
-- Cada fila guarda la lista ordenada de copias sin depender de la biblioteca.
CREATE TABLE IF NOT EXISTS sesion_entrenamiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    entrenador_id INT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    fecha DATE NOT NULL,
    objetivos TEXT NOT NULL,
    ejercicios JSON NOT NULL,
    INDEX ix_sesion_entrenador (entrenador_id, fecha, id),
    CONSTRAINT fk_sesion_entrenador FOREIGN KEY (entrenador_id)
        REFERENCES entrenador(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
