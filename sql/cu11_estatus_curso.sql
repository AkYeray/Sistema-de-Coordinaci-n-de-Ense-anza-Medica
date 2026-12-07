-- CU-11 Dar de baja curso: la baja es lógica, el curso conserva su
-- historial de inscripciones y constancias y solo deja de estar activo.
USE sistema_practicas;

ALTER TABLE Curso
    ADD COLUMN estatus BOOLEAN NOT NULL DEFAULT TRUE;
