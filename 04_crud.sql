
-- HACKATHON ASE252S3 - ValExpress
-- Script 04: Operaciones CRUD, Eliminacion Logica y Restauracion Logica en T-SQL


USE db_valexpress;
GO

-- 1. INSERTAR nuevo envio (la fecha_registro y estado_registro se generan por defecto)
INSERT INTO dbo.envio (
    codigo_seguimiento, nombre_remitente, nombre_destinatario, documento_destinatario,
    telefono_contacto, peso_kg, tipo_servicio, departamento, provincia, distrito,
    direccion_entrega, referencia, estado_envio, id_ubicacion, id_tipo_servicio, id_destinatario
) VALUES (
    'VAL-2026-0099', N'Tienda Prueba SAC', N'María Fernanda Quispe Rojas', '74851236',
    '987654321', 3.50, N'Express', 'Lima', N'Cañete', N'San Vicente de Cañete',
    N'Av. Santa Rosa 102', N'Segundo piso', N'pendiente', 1, 2, 1
);
GO

-- 2. LISTAR activos ordenados por fecha_registro DESC
SELECT id_envio, codigo_seguimiento, nombre_destinatario, estado_envio, fecha_registro, estado_registro
FROM dbo.envio
WHERE estado_registro = 1
ORDER BY fecha_registro DESC;
GO

-- 3. MODIFICAR datos del envio (actualiza fecha_actualizacion y usuario_registro)
UPDATE dbo.envio
SET estado_envio        = N'en tránsito',
    peso_kg             = 3.75,
    referencia          = N'Actualizado en agencia',
    fecha_actualizacion = SYSDATETIME(),
    usuario_registro    = 'fabrizio.vargas'
WHERE codigo_seguimiento = 'VAL-2026-0099';
GO

-- 4. ELIMINACION LOGICA (estado_registro = 0)
UPDATE dbo.envio
SET estado_registro     = 0,
    fecha_actualizacion = SYSDATETIME()
WHERE codigo_seguimiento = 'VAL-2026-0099';
GO

-- Verificar que figura como inactivo (0)
SELECT id_envio, codigo_seguimiento, estado_envio, fecha_registro, fecha_actualizacion, usuario_registro, estado_registro
FROM dbo.envio
WHERE codigo_seguimiento = 'VAL-2026-0099';
GO

-- 5. RESTAURACION LOGICA (estado_registro = 1)
UPDATE dbo.envio
SET estado_registro     = 1,
    fecha_actualizacion = SYSDATETIME()
WHERE codigo_seguimiento = 'VAL-2026-0099';
GO

-- Limpiar el registro de prueba para dejar exactamente los 12 envios base si se desea
DELETE FROM dbo.envio WHERE codigo_seguimiento = 'VAL-2026-0099';
GO

-- ============================================================================
-- CRUD DE TABLAS MAESTRAS (ubicacion, tipo_servicio, destinatario)
-- ============================================================================
-- Insertar
INSERT INTO dbo.ubicacion (departamento, provincia, distrito) VALUES ('Ica', 'Chincha', 'Chincha Alta');
-- Listar
SELECT * FROM dbo.ubicacion WHERE estado_registro = 1;
-- Editar
UPDATE dbo.ubicacion SET distrito = 'Pueblo Nuevo' WHERE departamento = 'Ica' AND distrito = 'Chincha Alta';
-- Eliminacion logica y limpieza de prueba
UPDATE dbo.ubicacion SET estado_registro = 0 WHERE departamento = 'Ica';
DELETE FROM dbo.ubicacion WHERE departamento = 'Ica';
GO
