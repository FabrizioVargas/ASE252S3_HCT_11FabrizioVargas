package hct.vargas.avendano.fabrizio.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("envio")
@Schema(description = "Entidad maestra de Envíos y Paquetería (ValExpress)")
public class Maestro {

    @Id
    @Column("id_envio")
    @Schema(description = "Identificador único del envío", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer idEnvio;

    @NotBlank(message = "El código de seguimiento es obligatorio")
    @Size(min = 4, max = 30, message = "El código de seguimiento debe tener entre 4 y 30 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "El código de seguimiento solo permite letras, números y guiones")
    @Column("codigo_seguimiento")
    @Schema(description = "Código único de seguimiento", example = "VAL-2026-0100")
    private String codigoSeguimiento;

    @NotBlank(message = "El nombre del remitente es obligatorio")
    @Size(min = 2, max = 120, message = "El nombre del remitente debe tener entre 2 y 120 caracteres")
    @Column("nombre_remitente")
    @Schema(description = "Nombre completo o razón social del remitente", example = "Comercial Andina SAC")
    private String nombreRemitente;

    @NotBlank(message = "El nombre del destinatario es obligatorio")
    @Size(min = 2, max = 120, message = "El nombre del destinatario debe tener entre 2 y 120 caracteres")
    @Column("nombre_destinatario")
    @Schema(description = "Nombre completo del destinatario", example = "María Fernanda Quispe Rojas")
    private String nombreDestinatario;

    @NotBlank(message = "El documento del destinatario es obligatorio")
    @Pattern(regexp = "^[0-9A-Za-z]{8,20}$", message = "El documento del destinatario debe tener entre 8 y 20 caracteres alfanuméricos")
    @Column("documento_destinatario")
    @Schema(description = "DNI, CE o RUC del destinatario", example = "74851236")
    private String documentoDestinatario;

    @NotBlank(message = "El teléfono de contacto es obligatorio")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "El teléfono de contacto debe tener entre 7 y 20 dígitos válidos")
    @Column("telefono_contacto")
    @Schema(description = "Teléfono de contacto del destinatario", example = "987654321")
    private String telefonoContacto;

    @NotNull(message = "El peso del paquete (kg) es obligatorio")
    @DecimalMin(value = "0.01", message = "El peso del paquete debe ser mayor a 0.01 kg")
    @DecimalMax(value = "1000.00", message = "El peso del paquete no puede superar los 1000.00 kg")
    @Column("peso_kg")
    @Schema(description = "Peso del paquete en kilogramos", example = "2.50")
    private BigDecimal pesoKg;

    @NotBlank(message = "El tipo de servicio es obligatorio")
    @Pattern(
        regexp = "^(Estándar|Express|Prioritario|Mismo Día|Económico|Nocturno|Programado|Frágil|Carga Pesada|Corporativo)$",
        message = "Tipo de servicio inválido"
    )
    @Column("tipo_servicio")
    @Schema(description = "Modalidad del servicio", example = "Express")
    private String tipoServicio;

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 80, message = "El departamento no puede superar 80 caracteres")
    @Column("departamento")
    @Schema(description = "Departamento de entrega", example = "Lima")
    private String departamento;

    @NotBlank(message = "La provincia es obligatoria")
    @Size(max = 80, message = "La provincia no puede superar 80 caracteres")
    @Column("provincia")
    @Schema(description = "Provincia de entrega", example = "Cañete")
    private String provincia;

    @NotBlank(message = "El distrito es obligatorio")
    @Size(max = 80, message = "El distrito no puede superar 80 caracteres")
    @Column("distrito")
    @Schema(description = "Distrito de entrega", example = "San Vicente de Cañete")
    private String distrito;

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(min = 5, max = 200, message = "La dirección de entrega debe tener entre 5 y 200 caracteres")
    @Column("direccion_entrega")
    @Schema(description = "Dirección exacta de entrega", example = "Av. Mariscal Benavides 415")
    private String direccionEntrega;

    @Size(max = 250, message = "La referencia no puede superar 250 caracteres")
    @Column("referencia")
    @Schema(description = "Referencia opcional de entrega", example = "Frente a la Plaza de Armas")
    private String referencia;

    @Pattern(
        regexp = "^(pendiente|en tránsito|entregado|cancelado)$",
        message = "Estado de envío inválido. Valores permitidos: pendiente, en tránsito, entregado, cancelado"
    )
    @Column("estado_envio")
    @Schema(description = "Estado operativo del envío", example = "pendiente", allowableValues = {"pendiente", "en tránsito", "entregado", "cancelado"})
    private String estadoEnvio;

    @Column("fecha_registro")
    @Schema(description = "Auditoría: fecha y hora de registro generada automáticamente", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaRegistro;

    @Column("fecha_actualizacion")
    @Schema(description = "Auditoría: fecha y hora de última modificación", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaActualizacion;

    @Size(max = 60, message = "El usuario de registro no puede superar 60 caracteres")
    @Column("usuario_registro")
    @Schema(description = "Auditoría: usuario que registró o modificó el envío", example = "fabrizio.vargas")
    private String usuarioRegistro;

    @Column("estado_registro")
    @Schema(description = "Auditoría: estado lógico del registro (true = activo, false = inactivo)", example = "true")
    private Boolean estadoRegistro;
}
