
IF DB_ID('db_valexpress') IS NULL
BEGIN
    CREATE DATABASE db_valexpress;
END;
GO

USE db_valexpress;
GO

-- Limpieza ordenada en caso de re-ejecucion
IF OBJECT_ID('dbo.vw_envios_detalle', 'V') IS NOT NULL DROP VIEW dbo.vw_envios_detalle;
IF OBJECT_ID('dbo.vw_resumen_envios_ubicacion', 'V') IS NOT NULL DROP VIEW dbo.vw_resumen_envios_ubicacion;
IF OBJECT_ID('dbo.historial_estado_envio', 'U') IS NOT NULL DROP TABLE dbo.historial_estado_envio;
IF OBJECT_ID('dbo.envio', 'U') IS NOT NULL DROP TABLE dbo.envio;
IF OBJECT_ID('dbo.destinatario', 'U') IS NOT NULL DROP TABLE dbo.destinatario;
IF OBJECT_ID('dbo.tipo_servicio', 'U') IS NOT NULL DROP TABLE dbo.tipo_servicio;
IF OBJECT_ID('dbo.ubicacion', 'U') IS NOT NULL DROP TABLE dbo.ubicacion;
GO


-- 1. TABLA MAESTRA: ubicacion (Departamento, Provincia, Distrito)

CREATE TABLE dbo.ubicacion (
    id_ubicacion    INT IDENTITY(1,1) NOT NULL,
    departamento    VARCHAR(80)       NOT NULL,
    provincia       VARCHAR(80)       NOT NULL,
    distrito        VARCHAR(80)       NOT NULL,
    estado_registro BIT               NOT NULL CONSTRAINT DF_ubicacion_estado DEFAULT (1),
    CONSTRAINT PK_ubicacion PRIMARY KEY (id_ubicacion),
    CONSTRAINT UQ_ubicacion_geo UNIQUE (departamento, provincia, distrito)
);
GO


-- 2. TABLA MAESTRA: tipo_servicio

CREATE TABLE dbo.tipo_servicio (
    id_tipo_servicio INT IDENTITY(1,1) NOT NULL,
    nombre           VARCHAR(40)       NOT NULL,
    descripcion      VARCHAR(200)      NULL,
    tarifa_base      DECIMAL(10,2)     NOT NULL,
    estado_registro  BIT               NOT NULL CONSTRAINT DF_tipo_servicio_estado DEFAULT (1),
    CONSTRAINT PK_tipo_servicio PRIMARY KEY (id_tipo_servicio),
    CONSTRAINT UQ_tipo_servicio_nombre UNIQUE (nombre),
    CONSTRAINT CK_tipo_servicio_tarifa CHECK (tarifa_base >= 0)
);
GO


-- 3. TABLA MAESTRA: destinatario

CREATE TABLE dbo.destinatario (
    id_destinatario INT IDENTITY(1,1) NOT NULL,
    nombre_completo VARCHAR(120)      NOT NULL,
    documento       VARCHAR(20)       NOT NULL,
    telefono        VARCHAR(20)       NOT NULL,
    estado_registro BIT               NOT NULL CONSTRAINT DF_destinatario_estado DEFAULT (1),
    CONSTRAINT PK_destinatario PRIMARY KEY (id_destinatario),
    CONSTRAINT UQ_destinatario_documento UNIQUE (documento),
    CONSTRAINT CK_destinatario_documento_len CHECK (LEN(LTRIM(RTRIM(documento))) >= 8)
);
GO


-- 4. TABLA MAESTRA / PRINCIPAL DE ENVIOS: envio
--    Incluye los 12 campos solicitados + campo opcional (referencia) + FKs

CREATE TABLE dbo.envio (
    id_envio               INT IDENTITY(1,1) NOT NULL,
    codigo_seguimiento     VARCHAR(30)       NOT NULL,
    nombre_remitente       VARCHAR(120)      NOT NULL,
    nombre_destinatario    VARCHAR(120)      NOT NULL,
    documento_destinatario VARCHAR(20)       NOT NULL,
    telefono_contacto      VARCHAR(20)       NOT NULL,
    peso_kg                DECIMAL(10,2)     NOT NULL,
    tipo_servicio          VARCHAR(40)       NOT NULL,
    departamento           VARCHAR(80)       NOT NULL,
    provincia              VARCHAR(80)       NOT NULL,
    distrito               VARCHAR(80)       NOT NULL,
    direccion_entrega      VARCHAR(200)      NOT NULL,
    referencia             VARCHAR(250)      NULL, -- Campo opcional
    estado_envio           VARCHAR(20)       NOT NULL CONSTRAINT DF_envio_estado_envio DEFAULT ('pendiente'),
    -- 4 campos de auditoria: fecha_registro, fecha_actualizacion, usuario_registro, estado_registro
    fecha_registro         DATETIME2         NOT NULL CONSTRAINT DF_envio_fecha_registro DEFAULT (SYSDATETIME()),
    fecha_actualizacion    DATETIME2         NULL     CONSTRAINT DF_envio_fecha_actualizacion DEFAULT (SYSDATETIME()),
    usuario_registro       VARCHAR(60)       NOT NULL CONSTRAINT DF_envio_usuario_registro DEFAULT ('sistema'),
    estado_registro        BIT               NOT NULL CONSTRAINT DF_envio_estado_registro DEFAULT (1), -- 1=Activo, 0=Inactivo
    id_ubicacion           INT               NULL,
    id_tipo_servicio       INT               NULL,
    id_destinatario        INT               NULL,
    CONSTRAINT PK_envio PRIMARY KEY (id_envio),
    CONSTRAINT UQ_envio_codigo_seguimiento UNIQUE (codigo_seguimiento),
    CONSTRAINT CK_envio_peso CHECK (peso_kg > 0 AND peso_kg <= 1000),
    CONSTRAINT CK_envio_documento CHECK (LEN(LTRIM(RTRIM(documento_destinatario))) >= 8),
    CONSTRAINT CK_envio_telefono CHECK (LEN(LTRIM(RTRIM(telefono_contacto))) >= 7),
    CONSTRAINT CK_envio_tipo_servicio CHECK (tipo_servicio IN (
        N'Estándar', N'Express', N'Prioritario', N'Mismo Día',
        N'Económico', N'Nocturno', N'Programado', N'Frágil', N'Carga Pesada', N'Corporativo'
    )),
    CONSTRAINT CK_envio_estado_envio CHECK (estado_envio IN (N'pendiente', N'en tránsito', N'entregado', N'cancelado')),
    CONSTRAINT FK_envio_ubicacion FOREIGN KEY (id_ubicacion) REFERENCES dbo.ubicacion(id_ubicacion),
    CONSTRAINT FK_envio_tipo_servicio FOREIGN KEY (id_tipo_servicio) REFERENCES dbo.tipo_servicio(id_tipo_servicio),
    CONSTRAINT FK_envio_destinatario FOREIGN KEY (id_destinatario) REFERENCES dbo.destinatario(id_destinatario)
);
GO

CREATE INDEX IX_envio_fecha_registro ON dbo.envio (fecha_registro DESC);
CREATE INDEX IX_envio_ubicacion_texto ON dbo.envio (departamento, provincia, distrito);
CREATE INDEX IX_envio_estado_registro ON dbo.envio (estado_registro);
GO


-- 5. TABLA TRANSACCIONAL: historial_estado_envio
--    Registra la trazabilidad de cambios de estado de cada envio

CREATE TABLE dbo.historial_estado_envio (
    id_historial    INT IDENTITY(1,1) NOT NULL,
    id_envio        INT               NOT NULL,
    estado_anterior VARCHAR(20)       NULL,
    estado_nuevo    VARCHAR(20)       NOT NULL,
    observacion     VARCHAR(250)      NULL,
    fecha_cambio    DATETIME2         NOT NULL CONSTRAINT DF_historial_fecha DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_historial_estado_envio PRIMARY KEY (id_historial),
    CONSTRAINT FK_historial_envio FOREIGN KEY (id_envio) REFERENCES dbo.envio(id_envio),
    CONSTRAINT CK_historial_estado_nuevo CHECK (estado_nuevo IN (N'pendiente', N'en tránsito', N'entregado', N'cancelado'))
);
GO
