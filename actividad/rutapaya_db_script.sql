-- ============================================================================
-- PROYECTO: RUTAYA - Sistema Accesible de Transporte Público de Cúcuta
-- Integrantes: Lisandro Rueda Thomas, Nataly Medina Becerra
-- Script de Base de Datos Relacional (DDL + DML Semilla)
-- ============================================================================

CREATE TABLE IF NOT EXISTS empresa_transporte (
    id_empresa VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(30),
    nit VARCHAR(30) UNIQUE,
    direccion VARCHAR(150),
    estado_operacion VARCHAR(20) DEFAULT 'ACTIVA'
);

CREATE TABLE IF NOT EXISTS categoria_ruta (
    id_categoria VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS ruta_buseta (
    id_ruta VARCHAR(50) PRIMARY KEY,
    numero VARCHAR(20) NOT NULL,
    id_empresa VARCHAR(50) NOT NULL,
    id_categoria VARCHAR(30) NOT NULL,
    nombre_comercial VARCHAR(150) NOT NULL,
    tipo_vehiculo VARCHAR(80) NOT NULL,
    color_hex VARCHAR(10) NOT NULL,
    tarifa_precio INT NOT NULL DEFAULT 3000,
    tarifa_texto VARCHAR(30) NOT NULL DEFAULT '$3.000 COP',
    frecuencia VARCHAR(50) NOT NULL,
    horario_servicio VARCHAR(120) NOT NULL,
    primer_despacho VARCHAR(20) NOT NULL DEFAULT '05:00 AM',
    ultimo_despacho VARCHAR(20) NOT NULL DEFAULT '09:00 PM',
    terminal_origen VARCHAR(120) NOT NULL,
    terminal_destino VARCHAR(120) NOT NULL,
    descripcion TEXT,
    activo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (id_empresa) REFERENCES empresa_transporte(id_empresa) ON DELETE CASCADE,
    FOREIGN KEY (id_categoria) REFERENCES categoria_ruta(id_categoria) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS letrero_ventana (
    id_letrero INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ruta VARCHAR(50) NOT NULL,
    texto_letrero VARCHAR(80) NOT NULL,
    orden_visual INT NOT NULL DEFAULT 1,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS parada_bus (
    id_parada VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    direccion_cruce VARCHAR(150) NOT NULL,
    punto_referencia VARCHAR(200),
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    es_terminal BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS ruta_itinerario (
    id_itinerario INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ruta VARCHAR(50) NOT NULL,
    id_parada VARCHAR(50) NOT NULL,
    orden_secuencia INT NOT NULL,
    minutos_estimados_llegada INT DEFAULT 0,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE,
    FOREIGN KEY (id_parada) REFERENCES parada_bus(id_parada) ON DELETE RESTRICT,
    UNIQUE(id_ruta, orden_secuencia)
);

CREATE TABLE IF NOT EXISTS trazado_gps_ruta (
    id_punto INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ruta VARCHAR(50) NOT NULL,
    orden_punto INT NOT NULL,
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reporte_comunitario (
    id_reporte VARCHAR(50) PRIMARY KEY,
    id_ruta VARCHAR(50) NOT NULL,
    tipo_reporte VARCHAR(50) NOT NULL,
    ubicacion VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    votos_utilidad INT DEFAULT 1,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ruta_favorita_usuario (
    id_favorito INTEGER PRIMARY KEY AUTOINCREMENT,
    id_dispositivo VARCHAR(100) NOT NULL,
    id_ruta VARCHAR(50) NOT NULL,
    fecha_guardado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE,
    UNIQUE(id_dispositivo, id_ruta)
);

CREATE TABLE IF NOT EXISTS perfil_accesibilidad (
    id_dispositivo VARCHAR(100) PRIMARY KEY,
    modo_color VARCHAR(30) DEFAULT 'STANDARD',
    narrador_voz_activo BOOLEAN DEFAULT FALSE,
    velocidad_lectura_tts REAL DEFAULT 0.88,
    volumen_tts REAL DEFAULT 1.0,
    ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- INSERCIÓN DE DATOS DE EJEMPLO
INSERT INTO categoria_ruta (id_categoria, nombre, descripcion) VALUES
('URBANA', 'Urbana', 'Recorridos tradicionales entre barrios y el centro'),
('EXPRESS', 'Express', 'Rutas rápidas por avenidas principales'),
('UNIVERSITARIA', 'Universitaria', 'Conexión con campus universitarios UFPS y Simón Bolívar');

INSERT INTO empresa_transporte (id_empresa, nombre, telefono, nit, direccion) VALUES
('EMP_TRANSPETROLEA', 'Transpetrólea S.A.', '6075712345', '890501234-1', 'Av. 7 No. 2-45 Zona Industrial'),
('EMP_COOTRANSCALL', 'Cootranscall Ltda.', '6075834567', '890502345-2', 'Calle 10 No. 5-30 Centro'),
('EMP_TRASAN', 'Trasan S.A.', '6075789012', '890503456-3', 'Autopista Internacional Atalaya');

INSERT INTO ruta_buseta (
    id_ruta, numero, id_empresa, id_categoria, nombre_comercial, tipo_vehiculo, 
    color_hex, tarifa_precio, tarifa_texto, frecuencia, horario_servicio, 
    primer_despacho, ultimo_despacho, terminal_origen, terminal_destino, descripcion
) VALUES
(
    'R_TRANSPETROLEA_AV0', 'TP-01', 'EMP_TRANSPETROLEA', 'URBANA',
    'Ruta Av. Cero - Ventura Plaza - Malecón - San Mateo',
    'Busetón Urbano (Gris y Rojo)', '#E53935', 3000, '$3.000 COP',
    'Cada 5 - 7 min', 'Lun a Sáb: 05:00 - 22:30 | Dom/Fest: 06:00 - 21:00',
    '05:00 AM', '10:30 PM', 'Centro (Parque Santander)', 'Redoma de San Mateo',
    'Recorre el corazón comercial de Cúcuta pasando por Ventura Plaza, la Diagonal Santander y El Malecón.'
),
(
    'R_COOTRANSCALL_UFPS', 'CC-12', 'EMP_COOTRANSCALL', 'UNIVERSITARIA',
    'Ruta Universitaria - Atalaya - UFPS - Calle 10',
    'Busetón Colectivo (Blanco y Verde)', '#10B981', 3000, '$3.000 COP',
    'Cada 8 - 10 min', 'Lun a Vie: 05:30 - 21:45 | Sáb: 06:00 - 19:00',
    '05:30 AM', '09:45 PM', 'Ciudadela Juan Atalaya', 'UFPS Universidad Francisco de Paula Santander',
    'Ruta estudiantil estratégica que conecta Atalaya con la UFPS y el Centro.'
);

INSERT INTO letrero_ventana (id_ruta, texto_letrero, orden_visual) VALUES
('R_TRANSPETROLEA_AV0', 'VENTURA PLAZA', 1),
('R_TRANSPETROLEA_AV0', 'EL MALECÓN', 2),
('R_TRANSPETROLEA_AV0', 'SAN MATEO', 3),
('R_COOTRANSCALL_UFPS', 'ATALAYA', 1),
('R_COOTRANSCALL_UFPS', 'UFPS UNIVERSIDAD', 2),
('R_COOTRANSCALL_UFPS', 'CALLE 10', 3);
