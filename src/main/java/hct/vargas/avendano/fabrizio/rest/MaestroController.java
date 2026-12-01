package hct.vargas.avendano.fabrizio.rest;

import hct.vargas.avendano.fabrizio.model.Maestro;
import hct.vargas.avendano.fabrizio.service.MaestroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/envios")
@CrossOrigin(originPatterns = "*")
@RequiredArgsConstructor
@Tag(name = "Envíos ValExpress", description = "API REST para gestión CRUD, filtros, importación CSV/Excel y exportación PDF/Excel")
public class MaestroController {

    private final MaestroService service;

    @GetMapping
    @Operation(summary = "Listar envíos", description = "Lista envíos ordenados por fecha de registro (más reciente primero), con filtros por código/destinatario/documento y ubicación.")
    public Flux<Maestro> listar(
        @Parameter(description = "Búsqueda por código de seguimiento, nombre del destinatario o documento")
        @RequestParam(required = false) String q,
        @Parameter(description = "Filtro por departamento")
        @RequestParam(required = false) String departamento,
        @Parameter(description = "Filtro por provincia")
        @RequestParam(required = false) String provincia,
        @Parameter(description = "Filtro por distrito")
        @RequestParam(required = false) String distrito,
        @Parameter(description = "Incluir registros inactivos (eliminados lógicamente)")
        @RequestParam(defaultValue = "false") boolean incluirInactivos
    ) {
        return service.listar(q, departamento, provincia, distrito, incluirInactivos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar envío por ID")
    public Mono<ResponseEntity<Maestro>> obtenerPorId(@PathVariable Integer id) {
        return service.obtenerPorId(id).map(ResponseEntity::ok);
    }

    @GetMapping("/seguimiento/{codigo}")
    @Operation(summary = "Consultar envío por código de seguimiento")
    public Mono<ResponseEntity<Maestro>> obtenerPorCodigo(@PathVariable String codigo) {
        return service.obtenerPorCodigo(codigo).map(ResponseEntity::ok);
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo envío", description = "Crea un nuevo envío validando campos obligatorios, tipos de datos y unicidad del código de seguimiento.")
    public Mono<ResponseEntity<Maestro>> registrar(@Valid @RequestBody Maestro maestro) {
        return service.registrar(maestro)
            .map(creado -> ResponseEntity.status(HttpStatus.CREATED).body(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar envío", description = "Actualiza los datos de un envío existente.")
    public Mono<ResponseEntity<Maestro>> actualizar(
        @PathVariable Integer id,
        @Valid @RequestBody Maestro maestro
    ) {
        return service.actualizar(id, maestro).map(ResponseEntity::ok);
    }

    @PatchMapping("/{id}/eliminar")
    @Operation(summary = "Eliminación lógica de envío", description = "Marca estado_registro = false (inactivo).")
    public Mono<ResponseEntity<Maestro>> eliminarLogicoPatch(@PathVariable Integer id) {
        return service.eliminarLogico(id).map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminación lógica de envío (DELETE)", description = "Marca estado_registro = false (inactivo).")
    public Mono<ResponseEntity<Maestro>> eliminarLogicoDelete(@PathVariable Integer id) {
        return service.eliminarLogico(id).map(ResponseEntity::ok);
    }

    @PatchMapping("/{id}/restaurar")
    @Operation(summary = "Restauración lógica de envío", description = "Restaura estado_registro = true (activo).")
    public Mono<ResponseEntity<Maestro>> restaurarLogico(@PathVariable Integer id) {
        return service.restaurarLogico(id).map(ResponseEntity::ok);
    }

    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar envíos desde CSV o Excel", description = "Importa registros desde un archivo .csv o .xlsx (campo multipart 'file').")
    public Mono<ResponseEntity<Map<String, Object>>> importar(
        @RequestPart("file") FilePart file
    ) {
        return service.importarArchivo(file).map(ResponseEntity::ok);
    }

    @GetMapping(value = "/exportar/excel")
    @Operation(summary = "Exportar envíos a Excel (.xlsx)", description = "Genera y descarga un archivo Excel con los envíos filtrados.")
    public Mono<ResponseEntity<byte[]>> exportarExcel(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String departamento,
        @RequestParam(required = false) String provincia,
        @RequestParam(required = false) String distrito,
        @RequestParam(defaultValue = "false") boolean incluirInactivos
    ) {
        return service.exportarExcel(q, departamento, provincia, distrito, incluirInactivos)
            .map(bytes -> ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_envios_valexpress.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(bytes.length)
                .body(bytes));
    }

    @GetMapping(value = "/exportar/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Exportar envíos a PDF", description = "Genera y descarga un reporte PDF con los envíos filtrados.")
    public Mono<ResponseEntity<byte[]>> exportarPdf(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String departamento,
        @RequestParam(required = false) String provincia,
        @RequestParam(required = false) String distrito,
        @RequestParam(defaultValue = "false") boolean incluirInactivos
    ) {
        return service.exportarPdf(q, departamento, provincia, distrito, incluirInactivos)
            .map(bytes -> ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_envios_valexpress.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(bytes.length)
                .body(bytes));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarValidacion(WebExchangeBindException ex) {
        Map<String, String> erroresCampos = ex.getFieldErrors().stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Valor inválido",
                (a, b) -> a + "; " + b,
                LinkedHashMap::new
            ));

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now().toString());
        cuerpo.put("status", HttpStatus.BAD_REQUEST.value());
        cuerpo.put("error", "Error de validación");
        cuerpo.put("message", String.join("; ", erroresCampos.values()));
        cuerpo.put("campos", erroresCampos);

        return Mono.just(ResponseEntity.badRequest().body(cuerpo));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarStatus(ResponseStatusException ex) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now().toString());
        cuerpo.put("status", ex.getStatusCode().value());
        cuerpo.put("error", ex.getStatusCode().toString());
        cuerpo.put("message", ex.getReason());

        return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(cuerpo));
    }
}
