-- UTEC Food App - Script de Base de Datos para PostgreSQL
-- Ejecutar en pgAdmin4. Re-crea el esquema y carga datos semilla.
-- ADVERTENCIA: Este script elimina tablas existentes (DROP ... CASCADE).

BEGIN;

-- 1) Eliminar tablas previas (si existen)
-- Agregar drops para pedidos y pedido_items primero por dependencias
DROP TABLE IF EXISTS pedido_items CASCADE;
DROP TABLE IF EXISTS pedidos CASCADE;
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
    -- Indica si el local está dentro del campus
    dentro_campus BOOLEAN NOT NULL DEFAULT FALSE,
    tipo VARCHAR(20) NOT NULL DEFAULT 'RESTAURANTE',
    admin_id BIGINT NOT NULL,
    CONSTRAINT restaurantes_tipo_chk CHECK (tipo IN ('RESTAURANTE','MINIMARKET')),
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

-- Tabla: pedidos
CREATE TABLE pedidos (
    id BIGSERIAL PRIMARY KEY,
    estado VARCHAR(50) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    usuario_id BIGINT NOT NULL,
    restaurante_id BIGINT NOT NULL,
    CONSTRAINT fk_pedidos_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_pedidos_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurantes(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- Tabla: pedido_items
CREATE TABLE pedido_items (
    id BIGSERIAL PRIMARY KEY,
    cantidad INTEGER NOT NULL,
    pedido_id BIGINT NOT NULL,
    plato_id BIGINT NOT NULL,
    CONSTRAINT fk_pedido_items_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedidos(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_pedido_items_plato FOREIGN KEY (plato_id)
        REFERENCES platos(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- Índices útiles
CREATE INDEX IF NOT EXISTS idx_platos_restaurante ON platos(restaurante_id);
CREATE INDEX IF NOT EXISTS idx_reviews_restaurante ON reviews(restaurante_id);
CREATE INDEX IF NOT EXISTS idx_reviews_plato ON reviews(plato_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_usuario ON pedidos(usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_restaurante ON pedidos(restaurante_id);

-- 3) Insertar datos semilla
INSERT INTO usuarios (email, password, rol) VALUES
    ('admin@utec.edu.pe', 'admin', 'SUPER_ADMIN');


-- Usuarios administradores de restaurantes
INSERT INTO usuarios (email, password, rol) VALUES
    ('admin.tambo@utec.edu.pe', 'tambo123', 'RESTAURANTE_ADMIN'),
    ('admin.oxxo@utec.edu.pe', 'oxxo123', 'RESTAURANTE_ADMIN'),
    ('admin.donmario@utec.edu.pe', 'donmario123', 'RESTAURANTE_ADMIN'),
    ('admin.piatto@utec.edu.pe', 'piatto123', 'RESTAURANTE_ADMIN'),
    ('admin.supermarket@utec.edu.pe', 'admin', 'RESTAURANTE_ADMIN'),
-- AGREGADO FRANKO
    ('admin.experiencia@utec.edu.pe', 'admin', 'RESTAURANTE_ADMIN'),
    ('admin.donguto@utec.edu.pe', 'donguto123', 'RESTAURANTE_ADMIN'),
    ('admin.fucafe@utec.edu.pe', 'fucafe123', 'RESTAURANTE_ADMIN'),
    ('admin.mrmigo@utec.edu.pe', 'mrmigo123', 'RESTAURANTE_ADMIN'),
    ('admin.alithai@utec.edu.pe', 'alithai123', 'RESTAURANTE_ADMIN'),
    ('admin.farming@utec.edu.pe', 'farming123', 'RESTAURANTE_ADMIN');
    

-- Usuario de prueba (estudiante) para reseñas
INSERT INTO usuarios (email, password, rol) VALUES
    ('franko.maldonado@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('juan.perez@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('ana.garcia@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('carlos.lopez@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('jose.martinez@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('maria.almenara@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('eduardo.ramirez@utec.edu.pe', 'estudiante', 'ESTUDIANTE'),
    ('estudiante@utec.edu.pe', 'estudiante', 'ESTUDIANTE');




-- Restaurantes
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus,tipo, admin_id)
SELECT 'Tambo', 'Av. Almte. Miguel Grau 1604, Barranco, Lima, Peru', 'L-D 7am - 10pm', -12.135859720902571, -77.02257849723235, FALSE,'MINIMARKET', id FROM usuarios WHERE email='admin.tambo@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus,tipo, admin_id)
SELECT 'Oxxo', 'Av. Grau 1200, Barranco, Lima, Peru', 'L-D 24h', -12.133, -77.021, FALSE,'MINIMARKET', id FROM usuarios WHERE email='admin.oxxo@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Don Mario', 'Jr. Carlos Arrieta 369, Barranco 15063, Lima, Peru', 'L-D 11am - 10pm', -12.130, -77.020, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.donmario@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Piatto', 'Jr Medrano Silva 165, Barranco, Lima, Peru', 'L-D 12pm - 11pm', -12.1322, -77.0198, TRUE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.piatto@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id) 
SELECT 'El Café', 'Jr. Medrano Silva 165, Barranco, Lima, Peru', 'L-D 8am - 8pm', -12.129, -77.022, TRUE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.elcafe@utec.edu.pe';

INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Experiencia Tinkuy Cafe', ' Av. Almte. Miguel Grau 1630, Barranco 15063, Lima, Peru', 'L-D 8am - 10pm', -12.135822099019103, -77.02258287440742, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.experiencia@utec.edu.pe';      

-- Cafetería "Don Guto" (Visible en tu mapa)
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Cafeteria "Don Guto"', 'Jiron Juan Fanning 385, Barranco, Lima, Peru', 'L-S 8:00am - 9:00pm', -12.14713, -77.02055, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.donguto@utec.edu.pe';                             

-- FU Cafe (Visible en tu mapa)
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'FU Cafe', 'Jr. Medrano Silva 115, Barranco, Lima, Peru', 'L-V 9:00am - 7:00pm', -12.14652, -77.02071, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.fucafe@utec.edu.pe';

-- Mr. Migo Express (Visible en tu mapa)
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Mr. Migo Express', 'Delucchi 364, Barranco 15063, Lima, Peru', 'L-D 12:00pm - 11:00pm', -12.14624, -77.02093, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.mrmigo@utec.edu.pe';

-- Alithai Barranco
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Alithai Barranco', 'Jr. Medrano Silva 161, Barranco, Lima, Peru', 'M-D 12:30pm - 10:00pm', -12.14638, -77.02052, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.alithai@utec.edu.pe';

-- Bodega Farming (Visible en tu mapa)
INSERT INTO restaurantes (nombre, direccion, horario_atencion, latitud, longitud,dentro_campus, tipo, admin_id)
SELECT 'Bodega Farming', 'Jiron Juan Fanning 307, Barranco, Lima, Peru', 'L-D 10:00am - 8:00pm', -12.14730, -77.01975, FALSE, 'RESTAURANTE', id FROM usuarios WHERE email='admin.farming@utec.edu.pe';








-- Platos de Tambo
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sándwich Triple', 'Clásico triple de pan de molde', 9.50, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bebida 500ml', 'Variedad de bebidas frías', 4.50, 100, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Más opciones de platos calientes (tipo chaufa)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Aeropuerto (Personal)', 'Porción personal de chaufa con fideos, pollo y huevo', 10.90, 30, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Mostrito (Personal)', 'Porción de arroz chaufa acompañada de 1 pieza de pollo broaster', 11.90, 25, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Sándwiches preparados (listos para comer)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sándwich de Chicharrón', 'Pan francés con chicharrón de cerdo, camote frito y sarza criolla', 9.90, 30, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sándwich de Pollo Deshilachado', 'Pan ciabatta con pollo deshilachado, apio y mayonesa', 7.50, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Wrap de Pollo Clásico', 'Tortilla de trigo rellena de pollo, lechuga y salsa', 8.50, 35, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Hamburguesas
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa Clásica', 'Hamburguesa de carne simple con queso, lista para calentar', 7.90, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Hamburguesa Doble
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa Doble Queso', 'Hamburguesa con doble carne y doble queso cheddar', 10.90, 30, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Hamburguesa BBQ
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa BBQ Tocino', 'Hamburguesa de carne con queso, tocino crocante y salsa BBQ', 11.50, 25, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Hamburguesa de Pollo
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa de Pollo Crispy', 'Hamburguesa de pollo empanizado con lechuga y mayonesa', 8.90, 35, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';

-- Hamburguesa Royal (en su versión lista para calentar)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa Royal', 'Hamburguesa de carne con queso, huevo frito (pre-cocido) y jamón', 11.90, 20, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Tambo';





-- Platos de Oxxo
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hot Dog Clásico', 'Pan con salchicha y toppings', 7.00, 60, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Café Americano', 'Café caliente mediano', 5.00, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';
-- Hot Dogs (Muy populares en Oxxo)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Vikingo (Hot Dog Grande)', 'Hot dog jumbo con todas las cremas y papas', 6.50, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hot Dog Clásico', 'Hot dog de tamaño regular, listo para servir', 4.50, 100, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Sándwiches y Wraps
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sándwich Triple Clásico', 'Triple de jamón, queso y huevo', 8.90, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Wrap de Pollo César', 'Tortilla rellena de pollo, aderezo césar y lechuga', 9.50, 35, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ciabatta con Pollo y Palta', 'Sándwich frío de pollo deshilachado con palta', 9.90, 30, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Comidas listas (Hamburguesas y otros)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Hamburguesa de Res y Queso', 'Hamburguesa de carne con queso cheddar, lista para calentar', 8.50, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Burrito de Pollo', 'Tortilla grande rellena de pollo sazonado y frijoles', 10.50, 30, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Tamal de Pollo', 'Tamal tradicional de maíz relleno de pollo', 5.50, 50, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza Personal (Americana)', 'Mini pizza personal de jamón y queso mozzarella', 10.90, 25, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Gaseosas y Agua
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Gaseosa Personal (500ml)', 'Variedad de gaseosas (Coca-Cola, Inca Kola, etc.)', 4.50, 200, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Agua Mineral (600ml)', 'Botella de agua sin gas (Cielo, San Mateo, etc.)', 2.50, 150, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Cafés de máquina (Marca Andatti)
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Café Americano (Vaso)', 'Café caliente de máquina (Andatti)', 5.50, 100, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Cappuccino (Vaso)', 'Café de máquina con leche y espuma (Andatti)', 6.50, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Energizantes y Reidratantes
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bebida Energética (Lata)', 'Variedad de energizantes (Red Bull, Monster, Volt)', 7.00, 60, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bebida Reidratante (500ml)', 'Variedad de bebidas deportivas (Gatorade, Sporade)', 4.00, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';

-- Jugos
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Jugo de Naranja (Botella)', 'Jugo de naranja personal (ej. Frugos del Valle)', 3.50, 70, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Oxxo';


-- Platos de Don Mario
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza Margarita', 'Clásica pizza margherita', 22.00, 25, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ensalada mixta', 'Lechuga, tomate, cebolla y vinagreta', 12.00, 40, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Lomo Saltado (Menú)', 'Trozos de carne, cebolla, tomate, papas fritas y arroz', 12.00, 50, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ají de Gallina (Menú)', 'Clásica crema de ají amarillo con pollo deshilachado y arroz', 12.00, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Arroz con Pollo (Menú)', 'Porción de arroz al culantro con una pieza de pollo y sarza criolla', 12.00, 45, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Tallarín Saltado (Menú)', 'Fideos saltados con trozos de pollo, cebolla y tomate', 12.00, 40, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pollo a la Plancha', 'Filete de pechuga a la plancha sazonado, con ensalada fresca', 13.00, 35, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Dieta de Pollo', 'Sopa ligera de pollo con fideos cabello de ángel, papa y zanahoria', 12.00, 30, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Filete de Pescado al Vapor', 'Pescado blanco al vapor con verduras cocidas (brócoli, zanahoria)', 14.00, 20, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pollo a la Plancha', 'Filete de pechuga a la plancha sazonado, con ensalada fresca', 13.00, 35, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Dieta de Pollo', 'Sopa ligera de pollo con fideos cabello de ángel, papa y zanahoria', 12.00, 30, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Filete de Pescado al Vapor', 'Pescado blanco al vapor con verduras cocidas (brócoli, zanahoria)', 14.00, 20, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Don Mario';




-- Platos de El Café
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
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Lasaña Boloñesa', 'Lasaña al horno con salsa de carne, bechamel y queso parmesano', 30.00, 25, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pizza Pepperoni', 'Pizza con salsa de tomate, mozzarella y rodajas de pepperoni', 27.00, 30, 'ESTUDIANTIL_2', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pollo alla Parmigiana', 'Pechuga de pollo apanada, gratinada con salsa de tomate y queso mozzarella', 32.00, 20, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bruschetta al Pomodoro', 'Tostadas de pan con tomate fresco, albahaca, ajo y aceite de oliva', 18.00, 35, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Piatto';


-- Menú semanal de Piatto (Menú de Hoy usa estos registros por día)
-- LUNES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Arroz con Pollo', 'Arroz con pollo y ensalada', 14.00, 25, 'ESTUDIANTIL_1', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ceviche Clásico', 'Ceviche de pescado con camote y cancha', 25.00, 20, 'SALUDABLE', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo Saltado', 'Trozos de pollo saltados con cebolla y tomate, arroz y papas', 16.00, 25, 'ESTUDIANTIL_2', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ensalada Caprese (Entrada)', 'Tomate, mozzarella fresca, albahaca y aceite de oliva', 14.00, 20, 'SALUDABLE', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Torta de Chocolate (Porción)', 'Tajada de torta húmeda de chocolate', 10.00, 30, 'ECONOMICO', TRUE, 'LUNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- MARTES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ají de Gallina', 'Ají de gallina con papa y arroz', 16.00, 25, 'ESTUDIANTIL_1', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Papa a la Huancaína', 'Entrada tradicional peruana', 8.00, 40, 'ECONOMICO', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Milanesa de Pollo (Menú)', 'Milanesa con papas fritas y arroz', 17.00, 25, 'ESTUDIANTIL_2', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Sopa Wantán (Entrada)', 'Caldo de pollo con wantanes rellenos', 9.00, 35, 'ECONOMICO', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Filete de Pescado Sudado', 'Pescado sudado en tomate y cebolla, con arroz', 18.00, 20, 'SALUDABLE', TRUE, 'MARTES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Bistec a lo Pobre (Menú)', 'Bistec, huevo frito, plátano, papas y arroz', 20.00, 25, 'EJECUTIVO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo a la Plancha (Menú)', 'Filete de pollo a la plancha con ensalada fresca', 15.00, 30, 'SALUDABLE', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Mazamorra Morada (Postre)', 'Porción de mazamorra morada tradicional', 6.00, 40, 'ECONOMICO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';


-- MIERCOLES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Chaufa de Pollo', 'Arroz chaufa clásico', 15.00, 30, 'ESTUDIANTIL_2', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Lentejas con Seco', 'Lentejas con seco de res', 14.50, 20, 'ECONOMICO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Bistec a lo Pobre (Menú)', 'Bistec, huevo frito, plátano, papas y arroz', 20.00, 25, 'EJECUTIVO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo a la Plancha (Menú)', 'Filete de pollo a la plancha con ensalada fresca', 15.00, 30, 'SALUDABLE', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Mazamorra Morada (Postre)', 'Porción de mazamorra morada tradicional', 6.00, 40, 'ECONOMICO', TRUE, 'MIERCOLES', r.id FROM restaurantes r WHERE r.nombre='Piatto';


-- JUEVES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo a la Brasa 1/4', 'Con papas y ensalada', 22.00, 30, 'EJECUTIVO', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ensalada de Quinoa', 'Quinoa con verduras frescas', 18.00, 25, 'SALUDABLE', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Cau Cau de Pollo', 'Guiso de mondongo (o pollo) con papa amarilla y arroz', 14.00, 25, 'ESTUDIANTIL_1', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Tequeños de Queso (Entrada)', 'Porción de 6 tequeños fritos con guacamole', 12.00, 30, 'ECONOMICO', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pie de Limón (Porción)', 'Tajada de postre de limón', 10.00, 25, 'ECONOMICO', TRUE, 'JUEVES', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- VIERNES
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Seco de carne con frejoles', 'Seco de carne con frejoles y arroz', 12.00, 30, 'ESTUDIANTIL_1', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Estofado de pollo', 'Estofado de pollo con arroz y papa', 12.00, 30, 'ESTUDIANTIL_1', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Arroz Chaufa de Mariscos', 'Arroz frito con mix de mariscos y salsa de soya', 23.00, 20, 'EJECUTIVO', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pollo Broaster (Menú)', '2 piezas de pollo broaster con papas y ensalada', 16.00, 30, 'ESTUDIANTIL_1', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Crema Volteada (Porción)', 'Porción de flan de leche', 9.00, 30, 'ECONOMICO', TRUE, 'VIERNES', r.id FROM restaurantes r WHERE r.nombre='Piatto';


-- SABADO
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pasta Alfredo (Menú)', 'Fettuccine con salsa Alfredo - menú semanal', 26.00, 30, 'ESTUDIANTIL_2', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ensalada César', 'Lechuga romana, crutones y aderezo César', 16.00, 35, 'SALUDABLE', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Pizza Americana (Personal)', 'Pizza personal de jamón y queso mozzarella', 18.00, 25, 'ESTUDIANTIL_2', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Ceviche Mixto', 'Pescado y mariscos marinados en limón', 28.00, 20, 'EJECUTIVO', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, menu_semanal, dia_semana, restaurante_id)
SELECT 'Arroz con Leche (Postre)', 'Porción de arroz con leche y canela', 6.00, 40, 'ECONOMICO', TRUE, 'SABADO', r.id FROM restaurantes r WHERE r.nombre='Piatto';

-- EXPERIENCIA TINKUY CAFE
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Café Americano', 'Café de grano recién pasado', 7.00, 100, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Experiencia Tinkuy Café';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Cappuccino', 'Café espresso con leche vaporizada', 9.50, 80, 'ESTUDIANTIL_1', r.id FROM restaurantes r WHERE r.nombre='Experiencia Tinkuy Café';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Tostada con Palta', 'Pan artesanal con palta fresca y semillas', 12.00, 50, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Experiencia Tinkuy Café';

--- DON GUTO

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Menu del Dia (Fondo)', 'Plato de fondo del día con refresco', 10.00, 60, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Cafetería "Don Guto"';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Sopa del Dia', 'Sopa de entrada del menú', 4.00, 50, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Cafetería "Don Guto"';

-- FU CAFE
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Bubble Tea Clásico', 'Té con leche y perlas de tapioca', 13.00, 50, 'ESTUDIANTIL_1', r.id FROM restaurantes r WHERE r.nombre='FU Cafe';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Café con Leche', 'Café con leche vaporizada', 8.00, 80, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='FU Cafe';

--MR MIGO 
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pollo Broaster (2 piezas)', 'Pollo frito con papas', 12.00, 50, 'ECONOMICO', r.id FROM restaurantes r WHERE r.nombre='Mr. Migo Express';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Arroz con Pollo', 'Arroz frito con pollo y salsa de soya', 16.00, 30, 'ESTUDIANTIL_1', r.id FROM restaurantes r WHERE r.nombre='Mr. Migo Express';

-- COMIDA THAI
INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Pad Thai (Pollo)', 'Clásico Pad Thai con pollo y maní', 25.00, 30, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Alithai Barranco';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ceviche Clásico', 'Pescado y mariscos marinados en limón', 28.00, 20, 'EJECUTIVO', r.id FROM restaurantes r WHERE r.nombre='Alithai Barranco';


-- BODEGA FARMING

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Ensalada de Pollo', 'Ensalada fresca con pollo a la plancha', 18.00, 30, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Bodega Farming';

INSERT INTO platos (nombre, descripcion, precio, stock_disponible, categoria, restaurante_id)
SELECT 'Empanada de Pollo', 'Empanada con pollo y queso', 16.00, 30, 'SALUDABLE', r.id FROM restaurantes r WHERE r.nombre='Bodega Farming';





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

-- Reseña de Franko para Tambo
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, '¡La empanada de pollo me salvó! Calientita y rica.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Empanada de Pollo' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='franko.maldonado@utec.edu.pe' AND r.nombre='Tambo';

-- Reseña de Juan para Tambo
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 3, 'Estaba OK, pero la hamburguesa doble queso un poco seca. Saca de apuro.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Hamburguesa Doble Queso' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='juan.perez@utec.edu.pe' AND r.nombre='Tambo';

-- Reseña de Ana para Oxxo
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'El Vikingo es gigante y buen precio. Recomendado.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Vikingo (Hot Dog Grande)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='ana.garcia@utec.edu.pe' AND r.nombre='Oxxo';

-- Reseña de Carlos para Oxxo
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 2, 'El café de máquina (Americano) estaba muy aguado hoy.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Café Americano (Vaso)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='carlos.lopez@utec.edu.pe' AND r.nombre='Oxxo';

-- Reseña de Jose para Don Mario
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, 'El Lomo Saltado del menú es espectacular. Súper casero y contundente.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Lomo Saltado (Menú)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='jose.martinez@utec.edu.pe' AND r.nombre='Don Mario';

-- Reseña de Maria para Don Mario
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'El Pollo a la Plancha es una buena opción saludable, la ensalada estaba fresca.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Pollo a la Plancha' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='maria.almenara@utec.edu.pe' AND r.nombre='Don Mario';

-- Reseña de Eduardo para Piatto (Carta)
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 3, 'La Pasta Alfredo estaba rica, pero demoró mucho en salir el pedido.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Pasta Alfredo' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='eduardo.ramirez@utec.edu.pe' AND r.nombre='Piatto';

-- Reseña de Franko para Tinkuy Café
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, 'Excelente café y buen ambiente para estudiar. El cappuccino 10/10.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Cappuccino' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='franko.maldonado@utec.edu.pe' AND r.nombre='Experiencia Tinkuy Café';

-- Reseña de Juan para Don Guto
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'El menú de 10 soles es salvador. Bueno, bonito y barato.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Menu del Dia (Fondo)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='juan.perez@utec.edu.pe' AND r.nombre='Cafetería "Don Guto"';

-- Reseña de Ana para FU Cafe
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, 'Amo el Bubble Tea de aquí, perfecto para un antojo dulce.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Bubble Tea Clásico' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='ana.garcia@utec.edu.pe' AND r.nombre='FU Cafe';

-- Reseña de Carlos para Mr. Migo
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 3, 'El pollo broaster está bien, pero las papas estaban un poco frías. Cumple.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Pollo Broaster (2 piezas)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='carlos.lopez@utec.edu.pe' AND r.nombre='Mr. Migo Express';

-- Reseña de Jose para Alithai
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 5, 'El Pad Thai es caro (Ejecutivo) pero VALE LA PENA. Sabor auténtico.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Pad Thai (Pollo)' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='jose.martinez@utec.edu.pe' AND r.nombre='Alithai Barranco';

-- Reseña de Maria para Bodega Farming
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'La ensalada de pollo es súper fresca y contundente. Buena opción saludable.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Ensalada de Pollo' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='maria.almenara@utec.edu.pe' AND r.nombre='Bodega Farming';

-- Reseña de Eduardo para Tinkuy Café
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 4, 'La tostada con palta es buenísima, aunque un poco cara.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Tostada con Palta' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='eduardo.ramirez@utec.edu.pe' AND r.nombre='Experiencia Tinkuy Café';

-- Reseña de 'estudiante' para Don Guto
INSERT INTO reviews (puntaje, comentario, usuario_id, restaurante_id, plato_id, fecha)
SELECT 3, 'La sopa del día estaba regular.', u.id, r.id,
        (SELECT p.id FROM platos p WHERE p.nombre='Sopa del Dia' AND p.restaurante_id=r.id LIMIT 1),
        CURRENT_DATE
FROM usuarios u CROSS JOIN restaurantes r
WHERE u.email='estudiante@utec.edu.pe' AND r.nombre='Cafetería "Don Guto"';


COMMIT;

-- FIN DEL SCRIPT
