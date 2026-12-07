-- CU-16 Registrar personal: el prototipo captura nombre y apellidos por
-- separado, y la cuenta de acceso usa el correo como nombre de usuario,
-- por lo que debe caber un correo completo (hasta 100 caracteres).
USE sistema_practicas;

ALTER TABLE Personal
    ADD COLUMN apellidos VARCHAR(100) NOT NULL DEFAULT '' AFTER nombre;

ALTER TABLE Usuario
    MODIFY nombreUsuario VARCHAR(100) NOT NULL;
