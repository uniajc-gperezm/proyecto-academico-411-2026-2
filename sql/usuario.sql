-- Ejecutar en Neon > SQL Editor
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario    SERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,   -- SHA-512 en hexadecimal (128 caracteres)
    salt          VARCHAR(32)  NOT NULL,   -- salt aleatorio en hexadecimal
    rol           VARCHAR(20)  NOT NULL DEFAULT 'ADMIN'
);
