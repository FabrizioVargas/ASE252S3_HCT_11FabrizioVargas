-- HACKATHON ASE252S3 - ValExpress
-- Script 02: Carga de Datos Iniciales (Maestras + 12 Envios + Historial)


USE db_valexpress;
GO

-- 1. Ubicaciones (Departamento, Provincia, Distrito)
INSERT INTO dbo.ubicacion (departamento, provincia, distrito) VALUES
('Lima', N'Cañete', N'San Vicente de Cañete'),
('Lima', N'Cañete', N'Imperial'),
('Lima', N'Cañete', N'Mala'),
('Lima', N'Cañete', N'Chilca'),
('Lima', N'Lima', N'Miraflores'),
('Lima', N'Lima', N'San Isidro'),
('Lima', N'Lima', N'Santiago de Surco'),
('Arequipa', N'Arequipa', N'Yanahuara'),
('Arequipa', N'Arequipa', N'Cayma'),
('Cusco', N'Cusco', N'Wanchaq'),
('La Libertad', N'Trujillo', N'Víctor Larco Herrera'),
('Piura', N'Piura', N'Castilla');
GO

-- 2. Tipos de Servicio (10 registros)
INSERT INTO dbo.tipo_servicio (nombre, descripcion, tarifa_base) VALUES
(N'Estándar',     N'Entrega regular en 48 a 72 horas',              12.00),
(N'Express',      N'Entrega rápida en 24 horas',                    22.50),
(N'Prioritario',  N'Atención preferencial y seguimiento continuo',  35.00),
(N'Mismo Día',    N'Entrega garantizada dentro del mismo día',      45.00),
(N'Económico',    N'Tarifa reducida para envíos no urgentes',       9.50),
(N'Nocturno',     N'Reparto en horario nocturno programado',        28.00),
(N'Programado',   N'Entrega en ventana horaria elegida',            25.00),
(N'Frágil',       N'Manejo especializado para mercancía delicada',  38.00),
(N'Carga Pesada', N'Paquetes voluminosos superiores a 15 kg',       55.00),
(N'Corporativo',  N'Servicio dedicado para empresas y contratos',   30.00);
GO

-- 3. Destinatarios
INSERT INTO dbo.destinatario (nombre_completo, documento, telefono) VALUES
(N'María Fernanda Quispe Rojas',   '74851236', '987654321'),
(N'Carlos Eduardo Mendoza Silva',  '45698712', '965432187'),
(N'Lucía Alejandra Paredes Vega',  '71234568', '954123698'),
(N'Jorge Luis Huamán Cárdenas',    '41258963', '998741256'),
(N'Andrea Sofía Chávez León',      '76543219', '941258741'),
(N'Diego Armando Flores Ramos',    '48963214', '932145698'),
(N'Valeria Nicole Torres Díaz',    '72369854', '978541236'),
(N'Pedro Pablo Sánchez Morales',   '40125874', '912365478'),
(N'Camila Isabel Herrera Castro',  '75963214', '963258741'),
(N'Renato Gabriel Navarro Cruz',   '43698521', '985214763'),
(N'Sofía Valentina Ruiz Salazar',  '78451296', '974125896'),
(N'Mateo Sebastián Vargas Pinedo', '46985231', '947852369');
GO

-- 4. Envios (12 registros iniciales vinculados a las tablas maestras)
INSERT INTO dbo.envio (
    codigo_seguimiento, nombre_remitente, nombre_destinatario, documento_destinatario,
    telefono_contacto, peso_kg, tipo_servicio, departamento, provincia, distrito,
    direccion_entrega, referencia, estado_envio, fecha_registro, estado_registro,
    id_ubicacion, id_tipo_servicio, id_destinatario
) VALUES
('VAL-2026-0001', N'Comercial Andina SAC',    N'María Fernanda Quispe Rojas',   '74851236', '987654321', 2.40,  N'Express',     'Lima',        N'Cañete',   N'San Vicente de Cañete', N'Av. Mariscal Benavides 415',     N'Frente a la Plaza de Armas',        N'entregado',   DATEADD(DAY, -11, SYSDATETIME()), 1, 1,  2, 1),
('VAL-2026-0002', N'Importaciones Perú EIRL', N'Carlos Eduardo Mendoza Silva',  '45698712', '965432187', 5.80,  N'Estándar',    'Lima',        N'Cañete',   N'Imperial',              N'Jr. 2 de Mayo 320',              N'A dos cuadras del mercado',         N'en tránsito', DATEADD(DAY, -10, SYSDATETIME()), 1, 2,  1, 2),
('VAL-2026-0003', N'TechStore Lima',          N'Lucía Alejandra Paredes Vega',  '71234568', '954123698', 1.15,  N'Mismo Día',   'Lima',        N'Lima',     N'Miraflores',            N'Av. José Pardo 640 Dpto 502',    N'Dejar en recepción',                N'entregado',   DATEADD(DAY, -9,  SYSDATETIME()), 1, 5,  4, 3),
('VAL-2026-0004', N'Distribuidora Sur',       N'Jorge Luis Huamán Cárdenas',    '41258963', '998741256', 12.50, N'Estándar',    'Arequipa',    N'Arequipa', N'Yanahuara',             N'Calle León Velarde 218',         N'Portón gris',                       N'pendiente',   DATEADD(DAY, -8,  SYSDATETIME()), 1, 8,  1, 4),
('VAL-2026-0005', N'Moda Urbana Perú',        N'Andrea Sofía Chávez León',      '76543219', '941258741', 0.85,  N'Express',     'Lima',        N'Cañete',   N'Mala',                  N'Av. Panamericana Sur Km 86',     N'Al lado de grifo Primax',           N'en tránsito', DATEADD(DAY, -7,  SYSDATETIME()), 1, 3,  2, 5),
('VAL-2026-0006', N'FarmaSalud Norte',        N'Diego Armando Flores Ramos',    '48963214', '932145698', 3.20,  N'Prioritario', 'La Libertad', N'Trujillo', N'Víctor Larco Herrera',  N'Av. Larco 1150',                 N'Edificio corporativo piso 3',       N'entregado',   DATEADD(DAY, -6,  SYSDATETIME()), 1, 11, 3, 6),
('VAL-2026-0007', N'Editorial Valle',         N'Valeria Nicole Torres Díaz',    '72369854', '978541236', 4.10,  N'Estándar',    'Lima',        N'Cañete',   N'Chilca',                N'Av. Nicolás de Piérola 190',     NULL,                                 N'cancelado',   DATEADD(DAY, -5,  SYSDATETIME()), 1, 4,  1, 7),
('VAL-2026-0008', N'ElectroHogar SAC',        N'Pedro Pablo Sánchez Morales',   '40125874', '912365478', 8.75,  N'Prioritario', 'Cusco',       N'Cusco',    N'Wanchaq',               N'Av. La Cultura 1820',            N'Tienda primer nivel',               N'en tránsito', DATEADD(DAY, -4,  SYSDATETIME()), 1, 10, 3, 8),
('VAL-2026-0009', N'BioNaturales Perú',       N'Camila Isabel Herrera Castro',  '75963214', '963258741', 1.60,  N'Express',     'Lima',        N'Lima',     N'San Isidro',            N'Calle Las Begonias 475',         N'Torre empresarial B',               N'pendiente',   DATEADD(DAY, -3,  SYSDATETIME()), 1, 6,  2, 9),
('VAL-2026-0010', N'AgroExport Cañete',       N'Renato Gabriel Navarro Cruz',   '43698521', '985214763', 18.00, N'Estándar',    'Piura',       N'Piura',    N'Castilla',              N'Av. Progreso 780',               N'Almacén puerta 2',                  N'pendiente',   DATEADD(DAY, -2,  SYSDATETIME()), 1, 12, 1, 10),
('VAL-2026-0011', N'Librería Central',        N'Sofía Valentina Ruiz Salazar',  '78451296', '974125896', 2.05,  N'Mismo Día',   'Lima',        N'Lima',     N'Santiago de Surco',     N'Av. Primavera 1450',             N'Condominio Los Álamos',             N'en tránsito', DATEADD(DAY, -1,  SYSDATETIME()), 1, 7,  4, 11),
('VAL-2026-0012', N'Repuestos Pacífico',      N'Mateo Sebastián Vargas Pinedo', '46985231', '947852369', 6.30,  N'Express',     'Arequipa',    N'Arequipa', N'Cayma',                 N'Av. Ejército 910',               N'Cerca al centro comercial',         N'pendiente',   SYSDATETIME(),                    1, 9,  2, 12);
GO

-- 5. Historial de estados para trazabilidad transaccional
INSERT INTO dbo.historial_estado_envio (id_envio, estado_anterior, estado_nuevo, observacion, fecha_cambio) VALUES
(1,  NULL,          N'pendiente',   N'Envío registrado en agencia origen',   DATEADD(DAY, -11, SYSDATETIME())),
(1,  N'pendiente',  N'en tránsito', N'Despachado hacia Cañete',             DATEADD(DAY, -10, SYSDATETIME())),
(1,  N'en tránsito',N'entregado',   N'Entregado conforme al destinatario',  DATEADD(DAY, -9,  SYSDATETIME())),
(2,  NULL,          N'pendiente',   N'Envío registrado en agencia origen',   DATEADD(DAY, -10, SYSDATETIME())),
(2,  N'pendiente',  N'en tránsito', N'En ruta hacia Imperial',              DATEADD(DAY, -9,  SYSDATETIME())),
(3,  NULL,          N'pendiente',   N'Recepción express Mismo Día',         DATEADD(DAY, -9,  SYSDATETIME())),
(3,  N'pendiente',  N'entregado',   N'Entregado en recepción',              DATEADD(DAY, -9,  SYSDATETIME())),
(6,  NULL,          N'pendiente',   N'Envío registrado con prioridad alta', DATEADD(DAY, -6,  SYSDATETIME())),
(6,  N'pendiente',  N'entregado',   N'Entregado en Trujillo',               DATEADD(DAY, -5,  SYSDATETIME())),
(7,  NULL,          N'pendiente',   N'Envío registrado',                    DATEADD(DAY, -5,  SYSDATETIME())),
(7,  N'pendiente',  N'cancelado',   N'Cancelado a solicitud del remitente', DATEADD(DAY, -4,  SYSDATETIME()));
GO
