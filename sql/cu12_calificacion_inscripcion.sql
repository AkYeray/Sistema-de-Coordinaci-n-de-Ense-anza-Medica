-- CU-12 Asignar calificaciones: la calificación pertenece a la inscripción
-- del estudiante en el curso (escala de 0 a 10, una por inscripción).
-- Queda en NULL mientras no se registre.
USE sistema_practicas;

ALTER TABLE Inscripcion
    ADD COLUMN calificacion DECIMAL(4,2) NULL,
    ADD COLUMN anioResidencia INT NULL,
    ADD CONSTRAINT chk_inscripcion_calificacion
        CHECK (calificacion IS NULL OR calificacion BETWEEN 0 AND 10),
    ADD CONSTRAINT chk_inscripcion_anio_residencia
        CHECK (anioResidencia IS NULL OR anioResidencia BETWEEN 1 AND 4);
