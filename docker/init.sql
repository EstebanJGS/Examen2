CREATE TABLE IF NOT EXISTS usuarios (
    usuario_id      BIGINT       AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    producto_id BIGINT        AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100)  NOT NULL,
    descripcion VARCHAR(255),
    precio      DECIMAL(10,2) NOT NULL,
    categoria   VARCHAR(50),
    stock       INT           DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ventas (
    venta_id       BIGINT        AUTO_INCREMENT PRIMARY KEY,
    nombre_cliente VARCHAR(150)  NOT NULL,
    fecha          DATETIME      NOT NULL,
    total          DECIMAL(10,2) DEFAULT 0.00
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    detalle_id      BIGINT        AUTO_INCREMENT PRIMARY KEY,
    venta_id        BIGINT        NOT NULL,
    producto_id     BIGINT        NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal        DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (venta_id)    REFERENCES ventas(venta_id)    ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(producto_id)
);

INSERT INTO usuarios (nombre_completo, email, password) VALUES
('Esteban Guerrero',  'esteban@correo.com',      'admin123'),
('Admin Pastelería',  'admin@pasteleria.com',     '12345');

INSERT INTO productos (nombre, descripcion, precio, categoria, stock) VALUES
('Pastel de Chocolate',    'Pastel de tres capas con cobertura de chocolate', 350.00, 'Pasteles', 10),
('Cupcake de Vainilla',    'Cupcake esponjoso con betún de vainilla',          45.00, 'Cupcakes', 30),
('Galletas de Mantequilla','Paquete de 12 galletas artesanales',               80.00, 'Galletas', 20),
('Pan de Elote',           'Pan dulce suave de elote',                         35.00, 'Panes',    15),
('Cheesecake de Fresa',    'Cheesecake cremoso con mermelada de fresa',       280.00, 'Pasteles',  8),
('Donas Glaseadas',        'Media docena de donas con glaseado colorido',     120.00, 'Panes',    25),
('Brownie de Nuez',        'Brownie húmedo con trozos de nuez',                60.00, 'Galletas', 20),
('Café Americano',         'Café recién preparado',                             30.00, 'Bebidas', 100);

INSERT INTO ventas (nombre_cliente, fecha, total) VALUES
('Luis García',   NOW(), 395.00),
('José Martínez', NOW(), 280.00),
('Andrés López',  NOW(), 465.00);

INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES
(1, 1, 1, 350.00, 350.00),
(1, 2, 1,  45.00,  45.00),
(2, 5, 1, 280.00, 280.00),
(3, 1, 1, 350.00, 350.00),
(3, 7, 1,  60.00,  60.00),
(3, 8, 1,  30.00,  30.00),
(3, 4, 1,  35.00,  35.00);
