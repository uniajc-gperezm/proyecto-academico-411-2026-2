-- Esquema SQL coherente con los DAO del proyecto (PostgreSQL / Neon)
-- No incluye sentencias DROP para proteger los datos existentes.

CREATE TABLE IF NOT EXISTS Estudiante (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    program VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Docente (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Materia (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    credits INT NOT NULL CHECK (credits >= 1 AND credits <= 10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Grupo (
    id SERIAL PRIMARY KEY,
    id_materia INT NOT NULL REFERENCES Materia(id) ON DELETE RESTRICT,
    id_docente INT NOT NULL REFERENCES Docente(id) ON DELETE RESTRICT,
    classroom VARCHAR(50) NOT NULL,
    schedule VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Inscripcion (
    id SERIAL PRIMARY KEY,
    id_estudiante INT NOT NULL REFERENCES Estudiante(id) ON DELETE RESTRICT,
    id_grupo INT NOT NULL REFERENCES Grupo(id) ON DELETE RESTRICT,
    final_grade DECIMAL(5,2) DEFAULT 0.00 CHECK (final_grade >= 0 AND final_grade <= 5),
    status VARCHAR(20) DEFAULT 'ACTIVO' CHECK (status IN ('ACTIVO', 'APROBADO', 'REPROBADO', 'CANCELADO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(id_estudiante, id_grupo)
);

-- Función almacenada de solo lectura para calcular el promedio de un estudiante
CREATE OR REPLACE FUNCTION fn_promedio_estudiante(p_id_estudiante INT)
RETURNS NUMERIC AS $$
    SELECT COALESCE(ROUND(AVG(final_grade), 2), 0)
    FROM Inscripcion
    WHERE id_estudiante = p_id_estudiante
      AND status IN ('ACTIVO', 'APROBADO', 'REPROBADO');
$$ LANGUAGE SQL;
