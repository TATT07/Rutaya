-- ============================================================================
-- PROYECTO: RUTAYA - Sistema Accesible de Transporte Público de Cúcuta
-- Integrantes: Lisandro Rueda Thomas, Nataly Medina Becerra
-- Descripción: Script DDL y DML para la Base de Datos Relacional de RUTAYA.
-- Compatible con: SQLite / PostgreSQL / MySQL / MariaDB / Android Room
-- ============================================================================

-- 1. TABLA: EMPRESA DE TRANSPORTE
CREATE TABLE IF NOT EXISTS empresa_transporte (
    id_empresa VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(30),
    nit VARCHAR(30) UNIQUE,
    direccion VARCHAR(150),
    estado_operacion VARCHAR(20) DEFAULT 'ACTIVA'
);

-- 2. TABLA: CATEGORIA DE RUTA
CREATE TABLE IF NOT EXISTS categoria_ruta (
    id_categoria VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(200)
);

-- 3. TABLA: RUTA DE BUSETA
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

-- 4. TABLA: LETRERO DE VENTANA (Identificador Físico de Buseta en Cúcuta)
CREATE TABLE IF NOT EXISTS letrero_ventana (
    id_letrero INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ruta VARCHAR(50) NOT NULL,
    texto_letrero VARCHAR(80) NOT NULL,
    orden_visual INT NOT NULL DEFAULT 1,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

-- 5. TABLA: PARADA DE BUS
CREATE TABLE IF NOT EXISTS parada_bus (
    id_parada VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    direccion_cruce VARCHAR(150) NOT NULL,
    punto_referencia VARCHAR(200),
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    es_terminal BOOLEAN DEFAULT FALSE
);

-- 6. TABLA INTERMEDIA: ITINERARIO / RECORRIDO (Ruta - Parada)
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

-- 7. TABLA: TRAZADO GEOGRÁFICO DE LA RUTA (Polyline GPS)
CREATE TABLE IF NOT EXISTS trazado_gps_ruta (
    id_punto INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ruta VARCHAR(50) NOT NULL,
    orden_punto INT NOT NULL,
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

-- 8. TABLA: REPORTES EN VIVO DE LA COMUNIDAD (Tráfico, Lluvia, etc.)
CREATE TABLE IF NOT EXISTS reporte_comunitario (
    id_reporte VARCHAR(50) PRIMARY KEY,
    id_ruta VARCHAR(50) NOT NULL,
    tipo_reporte VARCHAR(50) NOT NULL, -- TRAFFIC, RAIN, DETOUR, FULL_BUS
    ubicacion VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    votos_utilidad INT DEFAULT 1,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE
);

-- 9. TABLA: FAVORITOS GUARDADOS DEL USUARIO
CREATE TABLE IF NOT EXISTS ruta_favorita_usuario (
    id_favorito INTEGER PRIMARY KEY AUTOINCREMENT,
    id_dispositivo VARCHAR(100) NOT NULL,
    id_ruta VARCHAR(50) NOT NULL,
    fecha_guardado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ruta) REFERENCES ruta_buseta(id_ruta) ON DELETE CASCADE,
    UNIQUE(id_dispositivo, id_ruta)
);

-- 10. TABLA: CONFIGURACIÓN DE ACCESIBILIDAD POR DISPOSITIVO
CREATE TABLE IF NOT EXISTS perfil_accesibilidad (
    id_dispositivo VARCHAR(100) PRIMARY KEY,
    modo_color VARCHAR(30) DEFAULT 'STANDARD', -- STANDARD, HIGH_CONTRAST, COLORBLIND_SAFE
    narrador_voz_activo BOOLEAN DEFAULT FALSE,
    velocidad_lectura_tts REAL DEFAULT 0.88,
    volumen_tts REAL DEFAULT 1.0,
    ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- INSERCIÓN DE DATOS SEMILLA (DML) - DATOS REALES DE CÚCUTA
-- ============================================================================

-- Categorías
INSERT INTO categoria_ruta (id_categoria, nombre, descripcion) VALUES
('URBANA', 'Urbana', 'Recorridos tradicionales entre barrios y el centro'),
('EXPRESS', 'Express', 'Rutas rápidas por avenidas principales'),
('UNIVERSITARIA', 'Universitaria', 'Conexión con campus universitarios UFPS y Simón Bolívar'),
('NOCTURNA', 'Nocturna', 'Servicio especial extendido hasta las 11:00 PM');

-- Empresas de Transporte de Cúcuta
INSERT INTO empresa_transporte (id_empresa, nombre, telefono, nit, direccion) VALUES
('EMP_TRANSPETROLEA', 'Transpetrólea S.A.', '6075712345', '890501234-1', 'Av. 7 No. 2-45 Zona Industrial'),
('EMP_COOTRANSCALL', 'Cootranscall Ltda.', '6075834567', '890502345-2', 'Calle 10 No. 5-30 Centro'),
('EMP_TRASAN', 'Trasan S.A.', '6075789012', '890503456-3', 'Autopista Internacional Atalaya'),
('EMP_COTRANSTEQUENDAMA', 'Cotranstequendama', '6075812390', '890504567-4', 'Av. Guaimaral No. 11-20');

-- Rutas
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
    'Ruta estudiantil estratégica que conecta la Ciudadela de Atalaya con la Universidad Francisco de Paula Santander y el Centro.'
),
(
    'R_TRASAN_TERMINAL', 'TS-03', 'EMP_TRASAN', 'EXPRESS',
    'Ruta Directa Terminal - Av. Gran Colombia - Los Patios',
    'Microbús Ejecutivo (Rojo y Blanco)', '#2563EB', 3200, '$3.200 COP',
    'Cada 10 - 12 min', 'Lun a Dom: 05:00 - 21:00',
    '05:00 AM', '09:00 PM', 'Terminal de Transportes de Cúcuta', 'Entrada Los Patios (Km 4)',
    'Conexión interurbana rápida desde la Central de Transportes hacia el corredor sur de Los Patios.'
);

-- Letreros de Ventana (Windshield Signboards)
INSERT INTO letrero_ventana (id_ruta, texto_letrero, orden_visual) VALUES
('R_TRANSPETROLEA_AV0', 'VENTURA PLAZA', 1),
('R_TRANSPETROLEA_AV0', 'EL MALECÓN', 2),
('R_TRANSPETROLEA_AV0', 'SAN MATEO', 3),
('R_COOTRANSCALL_UFPS', 'ATALAYA', 1),
('R_COOTRANSCALL_UFPS', 'UFPS UNIVERSIDAD', 2),
('R_COOTRANSCALL_UFPS', 'CALLE 10', 3),
('R_TRASAN_TERMINAL', 'TERMINAL', 1),
('R_TRASAN_TERMINAL', 'GRAN COLOMBIA', 2),
('R_TRASAN_TERMINAL', 'LOS PATIOS', 3);

-- Paradas de Bus (Geolocalizadas en Cúcuta)
INSERT INTO parada_bus (id_parada, nombre, direccion_cruce, punto_referencia, latitud, longitud, es_terminal) VALUES
('S101_1', 'Parque Santander (Centro)', 'Calle 10 con Cra 5', 'Frente a la Alcaldía de Cúcuta', 7.8863, -72.5043, TRUE),
('S101_2', 'Calle 10 con Av. 1', 'Calle 10', 'Sector Comercial Centro', 7.8865, -72.5000, FALSE),
('S101_3', 'Av. Cero con Calle 10', 'Avenida Cero', 'Entrada Ventura Plaza', 7.8878, -72.4983, FALSE),
('S101_4', 'Diagonal Santander', 'Diagonal Santander', 'Intersección Av. Cero y Diagonal', 7.8895, -72.4960, FALSE),
('S101_5', 'El Malecón', 'Avenida Los Libertadores', 'Paseo El Malecón de Cúcuta', 7.8940, -72.4875, FALSE),
('S101_6', 'Redoma de San Mateo', 'Autopista a San Antonio', 'Control Terminal San Mateo', 7.9050, -72.4820, TRUE),
('S102_1', 'Terminal Atalaya', 'Av. Kennedy con Calle 2', 'Paradero Central Atalaya', 7.9120, -72.5340, TRUE),
('S102_2', 'UFPS Campus Central', 'Av. Gran Colombia No. 12E-96', 'Frente a la Puerta 1 UFPS', 7.8965, -72.4870, TRUE);

-- Itinerario (Secuencia de Paradas por Ruta)
INSERT INTO ruta_itinerario (id_ruta, id_parada, orden_secuencia, minutos_estimados_llegada) VALUES
('R_TRANSPETROLEA_AV0', 'S101_1', 1, 0),
('R_TRANSPETROLEA_AV0', 'S101_2', 2, 4),
('R_TRANSPETROLEA_AV0', 'S101_3', 3, 8),
('R_TRANSPETROLEA_AV0', 'S101_4', 4, 12),
('R_TRANSPETROLEA_AV0', 'S101_5', 5, 17),
('R_TRANSPETROLEA_AV0', 'S101_6', 6, 25);

-- Reportes Comunitarios de Tráfico
INSERT INTO reporte_comunitario (id_reporte, id_ruta, tipo_reporte, ubicacion, descripcion, votos_utilidad) VALUES
('REP_001', 'R_TRANSPETROLEA_AV0', 'TRAFFIC', 'Diagonal Santander con Av. Cero', 'Trancón pesado por mantenimiento de semáforo', 8),
('REP_002', 'R_COOTRANSCALL_UFPS', 'FULL_BUS', 'Redoma del Aeropuerto', 'Buseta viene con cupo completo en hora pico', 4);

-- Configuración de accesibilidad predeterminada de prueba
INSERT INTO perfil_accesibilidad (id_dispositivo, modo_color, narrador_voz_activo, velocidad_lectura_tts) VALUES
('DEV_PRUEBA_01', 'HIGH_CONTRAST', TRUE, 0.88);

-- ============================================================================
-- VISTAS DE CONSULTA RÁPIDA (VIEWS)
-- ============================================================================

-- Vista: Rutas completas con nombre de empresa y letreros concatenados
CREATE VIEW IF NOT EXISTS v_rutas_completas AS
SELECT 
    r.id_ruta,
    r.numero,
    e.nombre AS empresa,
    r.nombre_comercial,
    r.tarifa_texto,
    r.frecuencia,
    r.terminal_origen,
    r.terminal_destino,
    GROUP_CONCAT(l.texto_letrero, ' • ') AS letreros_ventana
FROM ruta_buseta r
JOIN empresa_transporte e ON r.id_empresa = e.id_empresa
LEFT JOIN letrero_ventana l ON r.id_ruta = l.id_ruta
GROUP BY r.id_ruta;
