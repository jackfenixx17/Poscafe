USE poscafe_db;

INSERT IGNORE INTO roles (nombre) VALUES
    ('Administrador'),
    ('Cajero');

INSERT IGNORE INTO metodos_pago (nombre) VALUES
    ('Efectivo'),
    ('Tarjeta'),
    ('Transferencia');

INSERT IGNORE INTO usuarios (nombre, correo, contrasena_hash, id_rol, activo)
SELECT
    'Administrador Principal',
    'admin@poscafe.com',
    'ep9MLosdYDWkx+nxAjRWiQ==:hYQAPRC1nLGl3HpAcS+a8+miJzPCkeqL1GRM5tXHGno=',
    r.id_rol,
    1
FROM roles r
WHERE r.nombre = 'Administrador';