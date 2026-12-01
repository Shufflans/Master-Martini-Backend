CREATE TABLE categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    imagen_url TEXT,
    orden INT NOT NULL DEFAULT 0,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE productos_martini (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    linea_marca VARCHAR(80),
    formato_venta VARCHAR(80),
    ficha_tecnica_url TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE recetas (
    id BIGSERIAL PRIMARY KEY,
    chef_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    titulo VARCHAR(160) NOT NULL,
    descripcion TEXT,
    duracion_seg INT NOT NULL DEFAULT 0,
    nivel VARCHAR(30) NOT NULL DEFAULT 'INTERMEDIO',
    rendimiento_base VARCHAR(80) NOT NULL,
    video_url TEXT NOT NULL,
    thumbnail_url TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'EN_REVISION',
    es_destacada BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recetas_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE RESTRICT
);

CREATE TABLE receta_ingredientes (
    id BIGSERIAL PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    producto_martini_id BIGINT,
    nombre_ingrediente VARCHAR(150) NOT NULL,
    cantidad NUMERIC(10,2),
    unidad VARCHAR(20),
    es_escalable BOOLEAN NOT NULL DEFAULT TRUE,
    orden INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_ingrediente_receta
        FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    CONSTRAINT fk_ingrediente_producto
        FOREIGN KEY (producto_martini_id) REFERENCES productos_martini(id) ON DELETE SET NULL
);

CREATE TABLE receta_pasos (
    id BIGSERIAL PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    numero_paso INT NOT NULL,
    instruccion TEXT NOT NULL,
    tiempo_estimado_min INT,
    CONSTRAINT fk_paso_receta
        FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    CONSTRAINT uq_receta_numero_paso UNIQUE (receta_id, numero_paso)
);

CREATE TABLE favoritos (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    receta_id BIGINT NOT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorito_receta
        FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    CONSTRAINT uq_favorito_usuario_receta UNIQUE (usuario_id, receta_id)
);

CREATE TABLE progreso_recetas (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    receta_id BIGINT NOT NULL,
    porcentaje_visto INT NOT NULL DEFAULT 0,
    completada BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_completado TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_progreso_receta
        FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    CONSTRAINT uq_progreso_usuario_receta UNIQUE (usuario_id, receta_id)
);

CREATE TABLE cotizaciones (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    receta_id BIGINT,
    rut_empresa VARCHAR(20),
    telefono_contacto VARCHAR(30) NOT NULL,
    factor_escala NUMERIC(5,2) NOT NULL DEFAULT 1.00,
    comentario TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cotizacion_receta
        FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE SET NULL
);

CREATE TABLE cotizacion_detalles (
    id BIGSERIAL PRIMARY KEY,
    cotizacion_id BIGINT NOT NULL,
    producto_martini_id BIGINT NOT NULL,
    cantidad_estimada NUMERIC(10,2) NOT NULL,
    unidad VARCHAR(20) NOT NULL,
    CONSTRAINT fk_detalle_cotizacion
        FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (producto_martini_id) REFERENCES productos_martini(id) ON DELETE RESTRICT
);

CREATE TABLE certificados (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    codigo_verificacion VARCHAR(36) NOT NULL UNIQUE,
    nombre_alumno VARCHAR(120) NOT NULL,
    fecha_emision TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_certificado_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE RESTRICT,
    CONSTRAINT uq_certificado_usuario_categoria UNIQUE (usuario_id, categoria_id)
);

-- Índices para consultas frecuentes
CREATE INDEX idx_recetas_categoria_estado ON recetas(categoria_id, estado);
CREATE INDEX idx_recetas_chef ON recetas(chef_id);
CREATE INDEX idx_favoritos_usuario ON favoritos(usuario_id);
CREATE INDEX idx_progreso_usuario ON progreso_recetas(usuario_id);
CREATE INDEX idx_cotizaciones_usuario ON cotizaciones(usuario_id);
CREATE INDEX idx_cotizaciones_estado ON cotizaciones(estado);
CREATE INDEX idx_certificados_usuario ON certificados(usuario_id);

-- Categorías iniciales base
INSERT INTO categorias (nombre, orden) VALUES
    ('Pastelería', 1),
    ('Panadería', 2),
    ('Chocolatería', 3),
    ('Gelatería', 4),
    ('Food Service', 5);