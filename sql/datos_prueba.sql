-- Usuarios ficticios solo para probar el inicio de sesión en local.
-- Contraseña de los tres: Prueba123
USE sistema_practicas;

INSERT INTO Personal (nombre, correo, rol, estatus) VALUES
    ('Personal de Prueba', 'activo@prueba.test', 'Administrador', TRUE),
    ('Personal Inactivo', 'inactivo@prueba.test', 'Tutor', FALSE);

INSERT INTO Estudiante (matricula, nombre, apellidos) VALUES
    ('S00000000', 'Estudiante', 'De Prueba');

INSERT INTO Usuario (username, password, tipoUsuario, matricula, idTutor)
VALUES
    ('admin.prueba', SHA2('Prueba123', 256), 'ADMINISTRADOR', NULL,
        (SELECT id_tutor FROM Personal
            WHERE correo = 'activo@prueba.test')),
    ('estudiante.prueba', SHA2('Prueba123', 256), 'ESTUDIANTE',
        'S00000000', NULL),
    ('inactivo.prueba', SHA2('Prueba123', 256), 'TUTOR', NULL,
        (SELECT id_tutor FROM Personal
            WHERE correo = 'inactivo@prueba.test'));
