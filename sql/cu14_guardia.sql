-- CU-14 Registrar guardia: la guardia es un grupo (A, B, C...) con nombre y
-- descripción; sus turnos u horarios se escriben en la descripción. Se
-- quitan las columnas que la ligaban a un solo estudiante, área y horario.
USE sistema_practicas;

ALTER TABLE Guardia
    DROP FOREIGN KEY fk_guardia_estudiante,
    DROP FOREIGN KEY fk_guardia_area,
    DROP FOREIGN KEY fk_guardia_horario;

ALTER TABLE Guardia
    DROP INDEX fk_guardia_estudiante,
    DROP INDEX fk_guardia_area,
    DROP INDEX fk_guardia_horario,
    DROP COLUMN zonaDeGuardia,
    DROP COLUMN matricula,
    DROP COLUMN idArea,
    DROP COLUMN idHorario,
    ADD COLUMN nombre VARCHAR(50) NOT NULL,
    ADD COLUMN descripcion VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uq_guardia_nombre UNIQUE (nombre);
