-- ════════════════════════════════════════════════════════════════════════
--  MagmaSoft VISION — Esquema de base de datos
--  Evidencia GA8-220501096-AA1-EV01
--
--  Integra los modulos de Seguridad (usuarios), Pedidos y Notificaciones
--  en un unico esquema relacional.
-- ════════════════════════════════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS magmasoft_vision
    CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;

USE magmasoft_vision;

-- ─────────────────────────── Modulo: Seguridad ───────────────────────────
CREATE TABLE IF NOT EXISTS usuario (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    usuario         VARCHAR(50)  NOT NULL UNIQUE,
    clave_hash      CHAR(64)     NOT NULL,           -- SHA-256 (hex)
    salt            CHAR(32)     NOT NULL,           -- sal aleatoria por usuario
    nombre_completo VARCHAR(100) NOT NULL,
    rol             ENUM('ADMINISTRADOR','EMPLEADO') NOT NULL DEFAULT 'EMPLEADO',
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_registro  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ──────────────────────────── Modulo: Pedidos ────────────────────────────
CREATE TABLE IF NOT EXISTS pedido (
    id                  INT PRIMARY KEY AUTO_INCREMENT,
    cliente_nombre      VARCHAR(100) NOT NULL,
    cliente_telefono    VARCHAR(20)  NOT NULL,
    cliente_correo      VARCHAR(100),
    tipo_lente          ENUM('MONOFOCAL','BIFOCAL','PROGRESIVO') NOT NULL DEFAULT 'MONOFOCAL',
    medico_tratante     VARCHAR(100),
    fecha_estimada      DATE,
    estado              ENUM('EN_PROCESO','LISTO','ENTREGADO') NOT NULL DEFAULT 'EN_PROCESO',
    fecha_registro      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ───────────────────────── Modulo: Notificaciones ─────────────────────────
-- Relacionada con pedido: una notificacion puede originarse de un pedido.
CREATE TABLE IF NOT EXISTS notificacion (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    pedido_id        INT NULL,
    cliente_nombre   VARCHAR(100) NOT NULL,
    cliente_contacto VARCHAR(100) NOT NULL,
    canal            ENUM('EMAIL','SMS') NOT NULL DEFAULT 'EMAIL',
    tipo             ENUM('LENTE_LISTO','RECORDATORIO','PROMOCION','NUEVO_MODELO') NOT NULL,
    asunto           VARCHAR(150),
    mensaje          TEXT         NOT NULL,
    fecha_envio      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notificacion_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido(id)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE INDEX idx_pedido_estado ON pedido(estado);
CREATE INDEX idx_notificacion_pedido ON notificacion(pedido_id);

-- ─────────────────────────── Datos de ejemplo ────────────────────────────
INSERT INTO pedido (cliente_nombre, cliente_telefono, cliente_correo, tipo_lente, medico_tratante, fecha_estimada, estado) VALUES
    ('Ana Garcia',  '310-555-0101', 'ana.garcia@correo.com',  'BIFOCAL',    'Dra. Martinez', '2026-09-15', 'EN_PROCESO'),
    ('Luis Torres', '321-555-0202', 'luis.torres@correo.com', 'MONOFOCAL',  'Dr. Perez',     '2026-09-12', 'LISTO'),
    ('Maria Lopez', '300-555-0303', 'maria.lopez@correo.com', 'PROGRESIVO', 'Dra. Ramirez',  '2026-09-18', 'EN_PROCESO'),
    ('Carlos Ruiz', '315-555-0404', 'carlos.ruiz@correo.com', 'BIFOCAL',    'Dr. Suarez',    '2026-09-10', 'ENTREGADO'),
    ('Sofia Mora',  '312-555-0505', 'sofia.mora@correo.com',  'MONOFOCAL',  'Dra. Gomez',    '2026-09-20', 'LISTO');
