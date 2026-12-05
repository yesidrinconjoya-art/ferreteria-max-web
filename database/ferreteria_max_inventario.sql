-- =============================================================
-- Ferreteria Max - Modulo de Inventario (Productos)
-- Script de base de datos para PostgreSQL
-- Evidencia SENA GA7-220501096-AA2-EV01
-- Autor: Yesid Mauricio Rincon Joya
-- =============================================================
-- Uso:
--   1. Crear la base de datos:  CREATE DATABASE ferreteria_max;
--   2. Conectarse a ella y ejecutar este script:
--      psql -U postgres -d ferreteria_max -f ferreteria_max_inventario.sql
-- =============================================================

DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;

-- -------------------------------------------------------------
-- Tabla: categoria
-- Agrupa los productos (herramientas, electricos, pinturas, etc.)
-- -------------------------------------------------------------
CREATE TABLE categoria (
    id_categoria  SERIAL       PRIMARY KEY,
    nombre        VARCHAR(60)  NOT NULL UNIQUE,
    descripcion   VARCHAR(200)
);

-- -------------------------------------------------------------
-- Tabla: producto
-- Entidad principal del modulo de inventario
-- -------------------------------------------------------------
CREATE TABLE producto (
    id_producto     SERIAL         PRIMARY KEY,
    codigo          VARCHAR(20)    NOT NULL UNIQUE,
    nombre          VARCHAR(100)   NOT NULL,
    descripcion     VARCHAR(255),
    precio_compra   NUMERIC(12,2)  NOT NULL CHECK (precio_compra >= 0),
    precio_venta    NUMERIC(12,2)  NOT NULL CHECK (precio_venta >= 0),
    stock           INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    stock_minimo    INTEGER        NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
    id_categoria    INTEGER        NOT NULL
                    REFERENCES categoria (id_categoria),
    fecha_registro  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_producto_nombre ON producto (LOWER(nombre));

-- -------------------------------------------------------------
-- Datos iniciales
-- -------------------------------------------------------------
INSERT INTO categoria (nombre, descripcion) VALUES
    ('Herramientas manuales', 'Martillos, destornilladores, llaves y alicates'),
    ('Herramientas electricas', 'Taladros, pulidoras y sierras'),
    ('Electricos', 'Cables, interruptores, tomas y bombillos'),
    ('Pinturas', 'Vinilos, esmaltes, brochas y rodillos'),
    ('Plomeria', 'Tubos PVC, llaves de paso y accesorios');

INSERT INTO producto (codigo, nombre, descripcion, precio_compra, precio_venta, stock, stock_minimo, id_categoria) VALUES
    ('HM-001', 'Martillo de una 16 oz', 'Mango de fibra de vidrio', 18000, 26500, 25, 5, 1),
    ('HM-002', 'Destornillador de pala 1/4', 'Punta imantada', 5500, 8900, 40, 10, 1),
    ('HE-001', 'Taladro percutor 1/2 650W', 'Incluye maletin y brocas', 165000, 229900, 8, 3, 2),
    ('EL-001', 'Cable THHN calibre 12 (metro)', 'Cobre, color rojo', 2300, 3600, 500, 100, 3),
    ('PI-001', 'Vinilo tipo 1 blanco galon', 'Alta cubricion interior', 42000, 58900, 15, 5, 4),
    ('PL-001', 'Tubo PVC presion 1/2 x 6 m', 'RDE 13.5', 14500, 21000, 30, 8, 5);
