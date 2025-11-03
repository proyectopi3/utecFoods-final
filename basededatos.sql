-- UTEC Food App - Script de Base de Datos para PostgreSQL
-- Ejecutar en pgAdmin4. Re-crea el esquema y carga datos semilla.
-- ADVERTENCIA: Este script elimina tablas existentes (DROP ... CASCADE).

BEGIN;

-- 1) Eliminar tablas previas (si existen)
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS platos CASCADE;
DROP TABLE IF EXISTS restaurantes CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

-- 2) Crear tablas

-- Tabla: usuarios
CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL,
    CONSTRAINT usuarios_rol_chk CHECK (rol IN ('ESTUDIANTE','RESTAURANTE_ADMIN','SUPER_ADMIN'))
);

-- Tabla: restaurantes
CREATE TABLE restaurantes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    direccion VARCHAR(255),
    horario_atencion VARCHAR(255),
    latitud DOUBLE PRECISION,
    longitud DOUBLE PRECISION,
    admin_id BIGINT NOT NULL,
    CONSTRAINT fk_restaurantes_admin FOREIGN KEY (admin_id)
        REFERENCES usuarios(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Tabla: platos
CREATE TABLE platos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(500),
    precio NUMERIC(10,2) NOT NULL,
    stock_disponible INTEGER NOT NULL,
    categoria VARCHAR(50),
    menu_semanal BOOLEAN DEFAULT FALSE,
    dia_semana VARCHAR(20),
    restaurante_id BIGINT NOT NULL,
    CONSTRAINT platos_categoria_chk CHECK (categoria IN ('ECONOMICO','ESTUDIANTIL_1','ESTUDIANTIL_2','EJECUTIVO','SALUDABLE') OR categoria IS NULL),
    CONSTRAINT platos_dia_semana_chk CHECK (dia_semana IN ('LUNES','MARTES','MIERCOLES','JUEVES','VIERNES','SABADO') OR dia_semana IS NULL),
    CONSTRAINT fk_platos_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurantes(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- Tabla: reviews
CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    puntaje INTEGER NOT NULL,
    comentario VARCHAR(500) NOT NULL,
    usuario_id BIGINT NOT NULL,
    restaurante_id BIGINT NOT NULL,
    plato_id BIGINT NULL,
    fecha DATE,
    CONSTRAINT fk_reviews_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurantes(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_plato FOREIGN KEY (plato_id)
        REFERENCES platos(id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

-- Índices útiles
CREATE INDEX IF NOT EXISTS idx_platos_restaurante ON platos(restaurante_id);
CREATE INDEX IF NOT EXISTS idx_reviews_restaurante ON reviews(restaurante_id);
CREATE INDEX IF NOT EXISTS idx_reviews_plato ON reviews(plato_id);

-- 3) Insertar datos semilla

-- Usuarios administradores de restaurantes
INSERT INTO usuarios (email, password, rol) VALUES
    ('admin.tambo@utec.edu.pe', 'tambo123', 'RESTAURANTE_ADMIN'),
    ('admin.oxxo@utec.edu.pe', 'oxxo123', 'RESTAURANTE_ADMIN'),
    ('admin.donmario@utec.edu.pe', 'donmario123', 'RESTAURANTE_ADMIN'),
    ('admin.piatto@utec.edu.pe', 'piatto123', 'RESTAURANTE_ADMIN'),
    ('admin.supermarket@utec.edu.pe', 'admin', 'RESTAURANTE_ADMIN');

-- Usuario de prueba (estudiante) para reseñas
INSERT INTO usuarios (email, password, rol) VALUES
    ('estudiante@utec.edu.pe', 'estudiante', 'ESTUDIANTE');

-- Restaurantes
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud, admin_id)
SELECT 'Tambo', 'Av. UTEC 101, Barranco', 'L-D 7am - 10pm', -12.129, -77.022, id FROM usuarios WHERE email='admin.tambo@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud, admin_id)
SELECT 'Oxxo', 'Av. Grau 1200, Barranco', 'L-D 24h', -12.133, -77.021, id FROM usuarios WHERE email='admin.oxxo@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud, admin_id)
SELECT 'Don Mario', 'Av. San Martín 789, Barranco', 'L-D 11am - 10pm', -12.130, -77.020, id FROM usuarios WHERE email='admin.donmario@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud, admin_id)
SELECT 'Piatto', 'Av. San Martín 154, Barranco 15063, Lima, Perú', 'L-D 12pm - 11pm', -12.1322, -77.0198, id FROM usuarios WHERE email='admin.piatto@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud, admin_id)
SELECT 'Supermarket UTEC', 'Av. UTEC 777, Barranco', 'L-D 8am - 10pm', -12.129, -77.022, id FROM usuarios WHERE email='admin.supermarket@utec.edu.pe';

-- Platos de Tambo
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sándwich Triple', 'Clásico triple de pan de molde', 9.50, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bebida 500ml', 'Variedad de bebidas frías', 4.50, 100, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Platos de Oxxo
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hot Dog Clásico', 'Pan con salchicha y toppings', 7.00, 60, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Café Americano', 'Café caliente mediano', 5.00, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Platos de Don Mario
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza Margarita', 'Clásica pizza margherita', 22.00, 25, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ensalada mixta', 'Lechuga, tomate, cebolla y vinagreta', 12.00, 40, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

-- Platos de Supermarket UTEC
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza congelada', 'Pizza congelada lista para hornear (mock)', 15.90, 30, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Supermarket UTEC';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Gaseosa 3L', 'Gaseosa de 3 litros, varias marcas', 12.00, 50, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Supermarket UTEC';

-- Platos de carta de Piatto
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pasta Alfredo', 'Fettuccine con salsa Alfredo', 26.00, 30, 'ESTUDIANTIL_2', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza Cuatro Quesos', 'Mozzarella, gorgonzola, parmesano y provolone', 28.00, 20, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Tiramisú', 'Postre italiano con mascarpone y café', 12.00, 40, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- Menú semanal de Piatto (Menú de Hoy usa estos registros por día)
-- LUNES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Arroz con Pollo', 'Arroz con pollo y ensalada', 14.00, 25, 'ESTUDIANTIL_1', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ceviche Clásico', 'Ceviche de pescado con camote y cancha', 25.00, 20, 'SALUDABLE', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- MARTES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ají de Gallina', 'Ají de gallina con papa y arroz', 16.00, 25, 'ESTUDIANTIL_1', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Papa a la Huancaína', 'Entrada tradicional peruana', 8.00, 40, 'ECONOMICO', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- MIERCOLES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Chaufa de Pollo', 'Arroz chaufa clásico', 15.00, 30, 'ESTUDIANTIL_2', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Lentejas con Seco', 'Lentejas con seco de res', 14.50, 20, 'ECONOMICO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- JUEVES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo a la Brasa 1/4', 'Con papas y ensalada', 22.00, 30, 'EJECUTIVO', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ensalada de Quinoa', 'Quinoa con verduras frescas', 18.00, 25, 'SALUDABLE', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- VIERNES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Seco de carne con frejoles', 'Seco de carne con frejoles y arroz', 12.00, 30, 'ESTUDIANTIL_1', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Estofado de pollo', 'Estofado de pollo con arroz y papa', 12.00, 30, 'ESTUDIANTIL_1', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- SABADO
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pasta Alfredo (Menú)', 'Fettuccine con salsa Alfredo - menú semanal', 26.00, 30, 'ESTUDIANTIL_2', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ensalada César', 'Lechuga romana, crutones y aderezo César', 16.00, 35, 'SALUDABLE', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- Reseñas de ejemplo del día (para mostrar puntuación diaria)
-- Nota: usa CURRENT_DATE como fecha de hoy
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, 'Delicioso Arroz con Pollo', u.id, r.id,
       (SELECT p.id FROM platos p WHERE p.nombre='Arroz con Pollo' AND p.restaurante_id=r.id LIMIT 1),
       CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='estudiante@utec.edu.pe' AND r.nombre='Piatto';

INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'Buen sabor y porción adecuada', u.id, r.id,
       (SELECT p.id FROM platos p WHERE p.nombre='Ceviche Clásico' AND p.restaurante_id=r.id LIMIT 1),
       CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='estudiante@utec.edu.pe' AND r.nombre='Piatto';

COMMIT;

-- FIN DEL SCRIPT