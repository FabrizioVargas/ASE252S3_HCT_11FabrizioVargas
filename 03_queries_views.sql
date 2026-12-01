
-- HACKATHON ASE252S3 - ValExpress
-- Script 03: Vistas y Consultas con JOINs entre 2 o mas tablas

USE db_valexpress;
GO


-- VISTA 1: Detalle completo de envios uniendo tabla principal + 3 maestras

CREATE OR ALTER VIEW dbo.vw_envios_detalle AS
SELECT
    e.id_envio,
    e.codigo_seguimiento,
    e.nombre_remitente,
    COALESCE(d.nombre_completo, e.nombre_destinatario) AS destinatario,
    COALESCE(d.documento, e.documento_destinatario)    AS documento_destinatario,
    COALESCE(d.telefono, e.telefono_contacto)          AS telefono_contacto,
    e.peso_kg,
    COALESCE(ts.nombre, e.tipo_servicio)               AS tipo_servicio,
    ISNULL(ts.tarifa_base, 0.00)                       AS tarifa_base,
    COALESCE(u.departamento, e.departamento)           AS departamento,
    COALESCE(u.provincia, e.provincia)                 AS provincia,
    COALESCE(u.distrito, e.distrito)                   AS distrito,
    e.direccion_entrega,
    e.referencia,
    e.estado_envio,
    e.fecha_registro,
    CASE WHEN e.estado_registro = 1 THEN 'Activo' ELSE 'Inactivo' END AS estado_registro_texto,
    e.estado_registro
FROM dbo.envio e
LEFT JOIN dbo.ubicacion u      ON e.id_ubicacion     = u.id_ubicacion
LEFT JOIN dbo.tipo_servicio ts ON e.id_tipo_servicio = ts.id_tipo_servicio
LEFT JOIN dbo.destinatario d   ON e.id_destinatario  = d.id_destinatario;
GO

-- VISTA 2: Resumen estadistico por Ubicacion y Tipo de Servicio (JOIN + GROUP BY)
CREATE OR ALTER VIEW dbo.vw_resumen_envios_ubicacion AS
SELECT
    u.departamento,
    u.provincia,
    u.distrito,
    ts.nombre                    AS tipo_servicio,
    COUNT(e.id_envio)            AS total_envios,
    SUM(e.peso_kg)               AS peso_total_kg,
    SUM(ts.tarifa_base)          AS ingresos_base_estimados
FROM dbo.envio e
INNER JOIN dbo.ubicacion u      ON e.id_ubicacion     = u.id_ubicacion
INNER JOIN dbo.tipo_servicio ts ON e.id_tipo_servicio = ts.id_tipo_servicio
WHERE e.estado_registro = 1
GROUP BY u.departamento, u.provincia, u.distrito, ts.nombre;
GO

-- CONSULTAS DE VERIFICACION CON JOINs (2, 3 y 4 tablas)

-- Consulta 1: Listado maestro ordenado del mas reciente al mas antiguo (4 tablas)
SELECT *
FROM dbo.vw_envios_detalle
WHERE estado_registro = 1
ORDER BY fecha_registro DESC;
GO

-- Consulta 2: Trazabilidad de envios con su historial de estados (INNER JOIN 3 tablas)
SELECT
    e.codigo_seguimiento,
    e.nombre_remitente,
    d.nombre_completo AS destinatario,
    h.estado_anterior,
    h.estado_nuevo,
    h.observacion,
    h.fecha_cambio
FROM dbo.envio e
INNER JOIN dbo.destinatario d           ON e.id_destinatario = d.id_destinatario
INNER JOIN dbo.historial_estado_envio h ON e.id_envio        = h.id_envio
WHERE e.estado_registro = 1
ORDER BY h.fecha_cambio DESC;
GO

-- Consulta 3: Filtro por ubicacion (departamento, provincia, distrito) con JOIN
SELECT
    e.codigo_seguimiento,
    e.nombre_destinatario,
    u.departamento,
    u.provincia,
    u.distrito,
    ts.nombre AS servicio,
    ts.tarifa_base,
    e.estado_envio,
    e.fecha_registro
FROM dbo.envio e
INNER JOIN dbo.ubicacion u      ON e.id_ubicacion     = u.id_ubicacion
INNER JOIN dbo.tipo_servicio ts ON e.id_tipo_servicio = ts.id_tipo_servicio
WHERE e.estado_registro = 1
  AND u.departamento = 'Lima'
  AND u.provincia    = N'Cañete'
ORDER BY e.fecha_registro DESC;
GO

-- Consulta 4: Filtro por codigo, destinatario o documento
DECLARE @busqueda VARCHAR(50) = '74851236';
SELECT
    e.id_envio,
    e.codigo_seguimiento,
    e.nombre_destinatario,
    e.documento_destinatario,
    e.estado_envio,
    e.fecha_registro
FROM dbo.envio e
WHERE e.estado_registro = 1
  AND (
      e.codigo_seguimiento LIKE '%' + @busqueda + '%'
      OR e.nombre_destinatario LIKE '%' + @busqueda + '%'
      OR e.documento_destinatario LIKE '%' + @busqueda + '%'
  )
ORDER BY e.fecha_registro DESC;
GO
