-- CU-19 Consultar cursos: el estudiante puede solicitar la revisión de su
-- calificación. Sin un sistema de notificaciones, la solicitud se guarda
-- en la inscripción para que el personal la consulte.
USE sistema_practicas;

ALTER TABLE Inscripcion
    ADD COLUMN revisionSolicitada BOOLEAN NOT NULL DEFAULT FALSE;
