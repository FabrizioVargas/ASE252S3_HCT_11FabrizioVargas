# Diccionario de Datos — ValExpress (`db_valexpress`)

Base de datos diseñada en **Microsoft SQL Server** para la gestión de envíos y paquetería.

## Diagrama Entidad-Relación

```mermaid
erDiagram
    ubicacion ||--o{ envio : "tiene"
    tipo_servicio ||--o{ envio : "clasifica"
    destinatario ||--o{ envio : "recibe"
    envio ||--o{ historial_estado_envio : "registra"

    ubicacion {
        int id_ubicacion PK
        varchar departamento
        varchar provincia
        varchar distrito
        bit estado_registro
    }

    tipo_servicio {
        int id_tipo_servicio PK
        varchar nombre UK
        varchar descripcion
        decimal tarifa_base
        bit estado_registro
    }

    destinatario {
        int id_destinatario PK
        varchar nombre_completo
        varchar documento UK
        varchar telefono
        bit estado_registro
    }

    envio {
        int id_envio PK
        varchar codigo_seguimiento UK
        varchar nombre_remitente
        varchar nombre_destinatario
        varchar documento_destinatario
        varchar telefono_contacto
        decimal peso_kg
        varchar tipo_servicio
        varchar departamento
        varchar provincia
        varchar distrito
        varchar direccion_entrega
        varchar referencia
        varchar estado_envio
        datetime2 fecha_registro
        bit estado_registro
        int id_ubicacion FK
        int id_tipo_servicio FK
        int id_destinatario FK
    }

    historial_estado_envio {
        int id_historial PK
        int id_envio FK
        varchar estado_anterior
        varchar estado_nuevo
        varchar observacion
        datetime2 fecha_cambio
    }
```

---

## 1. Tabla Maestra: `dbo.ubicacion`

| Columna | Tipo SQL Server | Nulo | Restricciones | Descripción |
|---|---|---|---|---|
| `id_ubicacion` | `INT` | NO | `PK`, `IDENTITY(1,1)` | Identificador único de ubicación |
| `departamento` | `VARCHAR(80)` | NO | `UQ_ubicacion_geo` | Departamento de entrega |
| `provincia` | `VARCHAR(80)` | NO | `UQ_ubicacion_geo` | Provincia de entrega |
| `distrito` | `VARCHAR(80)` | NO | `UQ_ubicacion_geo` | Distrito de entrega |
| `estado_registro` | `BIT` | NO | `DEFAULT (1)` | 1 = Activo, 0 = Inactivo |

## 2. Tabla Maestra: `dbo.tipo_servicio`

| Columna | Tipo SQL Server | Nulo | Restricciones | Descripción |
|---|---|---|---|---|
| `id_tipo_servicio` | `INT` | NO | `PK`, `IDENTITY(1,1)` | Identificador único del tipo de servicio |
| `nombre` | `VARCHAR(40)` | NO | `UNIQUE` | Nombre (`Estándar`, `Express`, `Prioritario`, `Mismo Día`) |
| `descripcion` | `VARCHAR(200)` | SÍ | - | Descripción del servicio |
| `tarifa_base` | `DECIMAL(10,2)` | NO | `CHECK (tarifa_base >= 0)` | Tarifa base referencial en soles |
| `estado_registro` | `BIT` | NO | `DEFAULT (1)` | 1 = Activo, 0 = Inactivo |

## 3. Tabla Maestra: `dbo.destinatario`

| Columna | Tipo SQL Server | Nulo | Restricciones | Descripción |
|---|---|---|---|---|
| `id_destinatario` | `INT` | NO | `PK`, `IDENTITY(1,1)` | Identificador único del destinatario |
| `nombre_completo` | `VARCHAR(120)` | NO | - | Nombre completo del destinatario |
| `documento` | `VARCHAR(20)` | NO | `UNIQUE`, `CHECK (LEN >= 8)` | DNI / CE / RUC del destinatario |
| `telefono` | `VARCHAR(20)` | NO | - | Teléfono de contacto |
| `estado_registro` | `BIT` | NO | `DEFAULT (1)` | 1 = Activo, 0 = Inactivo |

## 4. Tabla Principal / Maestra de Envíos: `dbo.envio`

| Columna | Tipo SQL Server | Nulo | Restricciones | Descripción |
|---|---|---|---|---|
| `id_envio` | `INT` | NO | `PK`, `IDENTITY(1,1)` | Identificador único del envío |
| `codigo_seguimiento` | `VARCHAR(30)` | NO | `UNIQUE` | Código único de rastreo (ej. `VAL-2026-0001`) |
| `nombre_remitente` | `VARCHAR(120)` | NO | - | Nombre o razón social del remitente |
| `nombre_destinatario` | `VARCHAR(120)` | NO | - | Nombre completo del destinatario |
| `documento_destinatario` | `VARCHAR(20)` | NO | `CHECK (LEN >= 8)` | Documento de identidad del destinatario |
| `telefono_contacto` | `VARCHAR(20)` | NO | `CHECK (LEN >= 7)` | Teléfono de contacto |
| `peso_kg` | `DECIMAL(10,2)` | NO | `CHECK (peso_kg > 0 AND peso_kg <= 1000)` | Peso del paquete en kilogramos |
| `tipo_servicio` | `VARCHAR(40)` | NO | `CHECK IN ('Estándar','Express','Prioritario','Mismo Día')` | Modalidad del servicio |
| `departamento` | `VARCHAR(80)` | NO | - | Departamento de entrega |
| `provincia` | `VARCHAR(80)` | NO | - | Provincia de entrega |
| `distrito` | `VARCHAR(80)` | NO | - | Distrito de entrega |
| `direccion_entrega` | `VARCHAR(200)` | NO | - | Dirección exacta de entrega |
| `referencia` | `VARCHAR(250)` | SÍ | - | Campo opcional de referencia |
| `estado_envio` | `VARCHAR(20)` | NO | `DEFAULT 'pendiente'`, `CHECK IN ('pendiente','en tránsito','entregado','cancelado')` | Estado operativo del envío |
| `fecha_registro` | `DATETIME2` | NO | `DEFAULT SYSDATETIME()` | Auditoría: fecha y hora de creación |
| `fecha_actualizacion` | `DATETIME2` | SÍ | `DEFAULT SYSDATETIME()` | Auditoría: fecha y hora de última modificación |
| `usuario_registro` | `VARCHAR(60)` | NO | `DEFAULT 'sistema'` | Auditoría: usuario responsable |
| `estado_registro` | `BIT` | NO | `DEFAULT (1)` | Auditoría: eliminación/restauración lógica (`1`=Activo, `0`=Inactivo) |
| `id_ubicacion` | `INT` | SÍ | `FK -> dbo.ubicacion` | Relación opcional/vinculada con ubicación maestra |
| `id_tipo_servicio` | `INT` | SÍ | `FK -> dbo.tipo_servicio` | Relación opcional/vinculada con tipo de servicio |
| `id_destinatario` | `INT` | SÍ | `FK -> dbo.destinatario` | Relación opcional/vinculada con destinatario |

## 5. Tabla Transaccional: `dbo.historial_estado_envio`

| Columna | Tipo SQL Server | Nulo | Restricciones | Descripción |
|---|---|---|---|---|
| `id_historial` | `INT` | NO | `PK`, `IDENTITY(1,1)` | Identificador del evento de historial |
| `id_envio` | `INT` | NO | `FK -> dbo.envio` | Envío asociado |
| `estado_anterior` | `VARCHAR(20)` | SÍ | - | Estado previo del envío |
| `estado_nuevo` | `VARCHAR(20)` | NO | `CHECK IN ('pendiente','en tránsito','entregado','cancelado')` | Nuevo estado asignado |
| `observacion` | `VARCHAR(250)` | SÍ | - | Comentario del cambio |
| `fecha_cambio` | `DATETIME2` | NO | `DEFAULT SYSDATETIME()` | Fecha y hora del evento |
