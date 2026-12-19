-- Roles y cuentas de demostración.
-- Claves de las cuentas: Admin#2026, Moderador#2026 y Cliente#2026 (cambiarlas fuera de la demo).

INSERT INTO roles (id, nombre) VALUES (1, 'CLIENTE');
INSERT INTO roles (id, nombre) VALUES (2, 'MODERADOR');
INSERT INTO roles (id, nombre) VALUES (3, 'ADMIN');

INSERT INTO usuarios (nombre_usuario, correo, clave_hash, nombre, apellido, telefono, direccion, rol_id)
VALUES ('admin', 'admin@bovedamitica.cl', '$2a$10$A4N8V6S0I8VEnkfx4KkQJ.t70yiLJfPG41BwGpYNFpuAuf97mPLN2',
        'Administración', 'Bóveda', '+56911111111', 'Oficina central', 3);

INSERT INTO usuarios (nombre_usuario, correo, clave_hash, nombre, apellido, telefono, direccion, rol_id)
VALUES ('moderador', 'moderador@bovedamitica.cl', '$2a$10$V.PRoxfhFKiHPVQq6JEa7O6DSDKMHAFFd12HbhZFKni4UuUmBClJ.',
        'Moderación', 'Foro', '+56922222222', NULL, 2);

INSERT INTO usuarios (nombre_usuario, correo, clave_hash, nombre, apellido, telefono, direccion, rol_id)
VALUES ('cliente', 'cliente@bovedamitica.cl', '$2a$10$Ai5ftqmcBb.MUm32OG7uYOFVGC4eo8.2Hs8GbV9jFa54ceMxCFFLG',
        'Cliente', 'Demo', '+56933333333', 'Av. Libertador 1234, Santiago', 1);

COMMIT;
