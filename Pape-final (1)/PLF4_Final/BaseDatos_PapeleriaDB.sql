-- =============================================
-- BASE DE DATOS: PapeleriaDB
-- Sistema de Almacén - Papelería El Trazo
-- SQL Server Management Studio 22
-- =============================================

USE master;
GO

-- Crear la base de datos si no existe
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'PapeleriaDB')
BEGIN
    CREATE DATABASE PapeleriaDB;
END
GO

USE PapeleriaDB;
GO

-- =============================================
-- TABLA: roles
-- =============================================
IF OBJECT_ID('roles', 'U') IS NULL
BEGIN
    CREATE TABLE roles (
        id       INT IDENTITY(1,1) PRIMARY KEY,
        nombre   VARCHAR(50) NOT NULL UNIQUE  -- 'ADMIN', 'EMPLEADO'
    );
END
GO

-- =============================================
-- TABLA: usuarios
-- =============================================
IF OBJECT_ID('usuarios', 'U') IS NULL
BEGIN
    CREATE TABLE usuarios (
        id          INT IDENTITY(1,1) PRIMARY KEY,
        username    VARCHAR(100) NOT NULL UNIQUE,
        password    VARCHAR(255) NOT NULL,   -- BCrypt hash
        nombre      VARCHAR(150) NOT NULL,
        rol_id      INT NOT NULL,
        activo      BIT NOT NULL DEFAULT 1,
        creado_en   DATETIME DEFAULT GETDATE(),
        CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
    );
END
GO

-- =============================================
-- TABLA: categorias
-- =============================================
IF OBJECT_ID('categorias', 'U') IS NULL
BEGIN
    CREATE TABLE categorias (
        id      INT IDENTITY(1,1) PRIMARY KEY,
        nombre  VARCHAR(100) NOT NULL UNIQUE
    );
END
GO

-- =============================================
-- TABLA: productos
-- =============================================
IF OBJECT_ID('productos', 'U') IS NULL
BEGIN
    CREATE TABLE productos (
        id              INT IDENTITY(1,1) PRIMARY KEY,
        nombre          VARCHAR(200) NOT NULL,
        descripcion     VARCHAR(500),
        categoria_id    INT NOT NULL,
        stock           INT NOT NULL DEFAULT 0,
        stock_minimo    INT NOT NULL DEFAULT 5,
        precio          DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        activo          BIT NOT NULL DEFAULT 1,
        creado_en       DATETIME DEFAULT GETDATE(),
        CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id)
    );
END
GO

-- =============================================
-- TABLA: movimientos (entradas / salidas)
-- =============================================
IF OBJECT_ID('movimientos', 'U') IS NULL
BEGIN
    CREATE TABLE movimientos (
        id              INT IDENTITY(1,1) PRIMARY KEY,
        producto_id     INT NOT NULL,
        usuario_id      INT NOT NULL,
        tipo            VARCHAR(10) NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA')),
        cantidad        INT NOT NULL,
        nota            VARCHAR(300),
        fecha           DATETIME DEFAULT GETDATE(),
        CONSTRAINT fk_movimiento_producto FOREIGN KEY (producto_id) REFERENCES productos(id),
        CONSTRAINT fk_movimiento_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)
    );
END
GO

-- =============================================
-- TABLA: ventas
-- =============================================
IF OBJECT_ID('ventas', 'U') IS NULL
BEGIN
    CREATE TABLE ventas (
        id              INT IDENTITY(1,1) PRIMARY KEY,
        fecha           DATETIME NOT NULL DEFAULT GETDATE(),
        usuario_id      INT NOT NULL,
        total           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        metodo_pago     VARCHAR(30) NOT NULL CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA')),
        CONSTRAINT fk_venta_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
    );
END
GO

-- =============================================
-- TABLA: venta_detalles
-- =============================================
IF OBJECT_ID('venta_detalles', 'U') IS NULL
BEGIN
    CREATE TABLE venta_detalles (
        id              INT IDENTITY(1,1) PRIMARY KEY,
        venta_id        INT NOT NULL,
        producto_id     INT NOT NULL,
        cantidad        INT NOT NULL,
        precio_unitario DECIMAL(10,2) NOT NULL,
        subtotal        DECIMAL(10,2) NOT NULL,
        CONSTRAINT fk_venta_detalle_venta FOREIGN KEY (venta_id) REFERENCES ventas(id),
        CONSTRAINT fk_venta_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
    );
END
GO

-- =============================================
-- DATOS INICIALES
-- =============================================

-- Roles
IF NOT EXISTS (SELECT 1 FROM roles WHERE nombre = 'ADMIN')
    INSERT INTO roles (nombre) VALUES ('ADMIN');
IF NOT EXISTS (SELECT 1 FROM roles WHERE nombre = 'EMPLEADO')
    INSERT INTO roles (nombre) VALUES ('EMPLEADO');
GO

-- Usuarios (password = BCrypt de "1234")
-- Hash generado con BCrypt strength 10
IF NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'admin')
    INSERT INTO usuarios (username, password, nombre, rol_id)
    VALUES ('admin',
            '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhT2',
            'Administrador Principal',
            (SELECT id FROM roles WHERE nombre = 'ADMIN'));

IF NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'empleado1')
    INSERT INTO usuarios (username, password, nombre, rol_id)
    VALUES ('empleado1',
            '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhT2',
            'Juan Pérez',
            (SELECT id FROM roles WHERE nombre = 'EMPLEADO'));
GO

-- Categorías
IF NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Escolar')
    INSERT INTO categorias (nombre) VALUES ('Escolar');
IF NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Escritura')
    INSERT INTO categorias (nombre) VALUES ('Escritura');
IF NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Arte')
    INSERT INTO categorias (nombre) VALUES ('Arte');
IF NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Oficina')
    INSERT INTO categorias (nombre) VALUES ('Oficina');
GO

-- Productos de ejemplo
IF NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Cuaderno Profesional')
    INSERT INTO productos (nombre, descripcion, categoria_id, stock, stock_minimo, precio)
    VALUES ('Cuaderno Profesional', 'Cuaderno de 100 hojas rayadas',
            (SELECT id FROM categorias WHERE nombre = 'Escolar'), 45, 10, 35.00);

IF NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Pluma Tinta Gel')
    INSERT INTO productos (nombre, descripcion, categoria_id, stock, stock_minimo, precio)
    VALUES ('Pluma Tinta Gel', 'Pluma de tinta gel negra 0.5mm',
            (SELECT id FROM categorias WHERE nombre = 'Escritura'), 120, 20, 12.50);

IF NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Cartulina Blanca')
    INSERT INTO productos (nombre, descripcion, categoria_id, stock, stock_minimo, precio)
    VALUES ('Cartulina Blanca', 'Cartulina de 70x100cm',
            (SELECT id FROM categorias WHERE nombre = 'Arte'), 3, 15, 8.00);

IF NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Lápiz HB')
    INSERT INTO productos (nombre, descripcion, categoria_id, stock, stock_minimo, precio)
    VALUES ('Lápiz HB', 'Lápiz de grafito HB',
            (SELECT id FROM categorias WHERE nombre = 'Escritura'), 4, 30, 5.00);

IF NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Engrapadora de Escritorio')
    INSERT INTO productos (nombre, descripcion, categoria_id, stock, stock_minimo, precio)
    VALUES ('Engrapadora de Escritorio', 'Engrapadora metálica capacidad 20 hojas',
            (SELECT id FROM categorias WHERE nombre = 'Oficina'), 18, 5, 95.00);
GO

-- =============================================
-- VISTAS ÚTILES
-- =============================================

-- Vista: productos con stock bajo
IF OBJECT_ID('v_stock_bajo', 'V') IS NOT NULL DROP VIEW v_stock_bajo;
GO
CREATE VIEW v_stock_bajo AS
    SELECT p.id, p.nombre, c.nombre AS categoria,
           p.stock, p.stock_minimo, p.precio
    FROM productos p
    JOIN categorias c ON p.categoria_id = c.id
    WHERE p.stock <= p.stock_minimo AND p.activo = 1;
GO

-- =============================================
-- VERIFICAR DATOS INSERTADOS
-- =============================================
SELECT 'Roles'      AS tabla, COUNT(*) AS registros FROM roles      UNION ALL
SELECT 'Usuarios'   AS tabla, COUNT(*) AS registros FROM usuarios    UNION ALL
SELECT 'Categorias' AS tabla, COUNT(*) AS registros FROM categorias  UNION ALL
SELECT 'Productos'  AS tabla, COUNT(*) AS registros FROM productos   UNION ALL
SELECT 'Ventas'     AS tabla, COUNT(*) AS registros FROM ventas      UNION ALL
SELECT 'VentaDetalle' AS tabla, COUNT(*) AS registros FROM venta_detalles;
GO
