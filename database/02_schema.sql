-- Ejecuta este archivo conectado a la base de datos parkcontrol.

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario SERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'OPERADOR'
);

CREATE TABLE IF NOT EXISTS vehiculos (
    placa VARCHAR(10) PRIMARY KEY,
    tipo_vehiculo VARCHAR(20) NOT NULL,
    propietario VARCHAR(100) NOT NULL,
    telefono VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS tarifas (
    id_tarifa SERIAL PRIMARY KEY,
    valor_hora NUMERIC(12,2) NOT NULL CHECK (valor_hora >= 0),
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS movimientos (
    id_movimiento SERIAL PRIMARY KEY,
    placa VARCHAR(10) NOT NULL,
    tipo_vehiculo VARCHAR(20) NOT NULL,
    fecha_entrada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_salida TIMESTAMP NULL,
    valor_pagado NUMERIC(12,2) NOT NULL DEFAULT 0,
    estado VARCHAR(20) NOT NULL DEFAULT 'EN PARQUEADERO'
);

-- Usuario inicial: admin / admin123
INSERT INTO usuarios (nombre_usuario, password_hash, nombre_completo, rol)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrador', 'ADMIN')
ON CONFLICT (nombre_usuario) DO NOTHING;

INSERT INTO tarifas (valor_hora, activa)
SELECT 3000, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tarifas WHERE activa = TRUE);
