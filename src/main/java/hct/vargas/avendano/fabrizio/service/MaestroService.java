package hct.vargas.avendano.fabrizio.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import hct.vargas.avendano.fabrizio.model.Maestro;
import hct.vargas.avendano.fabrizio.repository.MaestroRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaestroService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MaestroRepository repository;
    private final Validator validator;

    public Flux<Maestro> listar(
        String q,
        String departamento,
        String provincia,
        String distrito,
        boolean incluirInactivos
    ) {
        return repository.buscarConFiltros(
            limpiarFiltro(q),
            limpiarFiltro(departamento),
            limpiarFiltro(provincia),
            limpiarFiltro(distrito),
            incluirInactivos ? 1 : 0
        );
    }

    public Mono<Maestro> obtenerPorId(Integer id) {
        return repository.findById(id)
            .switchIfEmpty(Mono.error(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No se encontró el envío con ID: " + id
            )));
    }

    public Mono<Maestro> obtenerPorCodigo(String codigo) {
        return repository.findByCodigoSeguimiento(limpiarTexto(codigo))
            .switchIfEmpty(Mono.error(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No se encontró el envío con código: " + codigo
            )));
    }

    public Mono<Maestro> registrar(Maestro entrada) {
        normalizarCampos(entrada);
        entrada.setIdEnvio(null);
        if (entrada.getEstadoEnvio() == null || entrada.getEstadoEnvio().isBlank()) {
            entrada.setEstadoEnvio("pendiente");
        }
        entrada.setFechaRegistro(LocalDateTime.now());
        entrada.setFechaActualizacion(LocalDateTime.now());
        if (entrada.getUsuarioRegistro() == null || entrada.getUsuarioRegistro().isBlank()) {
            entrada.setUsuarioRegistro("fabrizio.vargas");
        }
        entrada.setEstadoRegistro(true);

        validarEntidad(entrada);

        return repository.existsByCodigoSeguimiento(entrada.getCodigoSeguimiento())
            .flatMap(existe -> {
                if (Boolean.TRUE.equals(existe)) {
                    return Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe un envío registrado con el código de seguimiento: " + entrada.getCodigoSeguimiento()
                    ));
                }
                return repository.save(entrada);
            });
    }

    public Mono<Maestro> actualizar(Integer id, Maestro datos) {
        normalizarCampos(datos);
        if (datos.getEstadoEnvio() == null || datos.getEstadoEnvio().isBlank()) {
            datos.setEstadoEnvio("pendiente");
        }
        validarEntidad(datos);

        return obtenerPorId(id)
            .flatMap(existente -> repository.existsByCodigoSeguimientoAndIdEnvioNot(datos.getCodigoSeguimiento(), id)
                .flatMap(duplicado -> {
                    if (Boolean.TRUE.equals(duplicado)) {
                        return Mono.error(new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Otro envío ya utiliza el código de seguimiento: " + datos.getCodigoSeguimiento()
                        ));
                    }
                    existente.setCodigoSeguimiento(datos.getCodigoSeguimiento());
                    existente.setNombreRemitente(datos.getNombreRemitente());
                    existente.setNombreDestinatario(datos.getNombreDestinatario());
                    existente.setDocumentoDestinatario(datos.getDocumentoDestinatario());
                    existente.setTelefonoContacto(datos.getTelefonoContacto());
                    existente.setPesoKg(datos.getPesoKg());
                    existente.setTipoServicio(datos.getTipoServicio());
                    existente.setDepartamento(datos.getDepartamento());
                    existente.setProvincia(datos.getProvincia());
                    existente.setDistrito(datos.getDistrito());
                    existente.setDireccionEntrega(datos.getDireccionEntrega());
                    existente.setReferencia(datos.getReferencia());
                    existente.setEstadoEnvio(datos.getEstadoEnvio());
                    existente.setFechaActualizacion(LocalDateTime.now());
                    if (datos.getUsuarioRegistro() != null && !datos.getUsuarioRegistro().isBlank()) {
                        existente.setUsuarioRegistro(datos.getUsuarioRegistro().trim());
                    }
                    if (datos.getEstadoRegistro() != null) {
                        existente.setEstadoRegistro(datos.getEstadoRegistro());
                    }
                    return repository.save(existente);
                }));
    }

    public Mono<Maestro> eliminarLogico(Integer id) {
        return obtenerPorId(id)
            .flatMap(existente -> {
                existente.setEstadoRegistro(false);
                existente.setFechaActualizacion(LocalDateTime.now());
                return repository.save(existente);
            });
    }

    public Mono<Maestro> restaurarLogico(Integer id) {
        return obtenerPorId(id)
            .flatMap(existente -> {
                existente.setEstadoRegistro(true);
                existente.setFechaActualizacion(LocalDateTime.now());
                return repository.save(existente);
            });
    }

    public Mono<Map<String, Object>> importarArchivo(FilePart filePart) {
        String nombreArchivo = filePart.filename().toLowerCase(Locale.ROOT);
        if (!nombreArchivo.endsWith(".csv") && !nombreArchivo.endsWith(".xlsx") && !nombreArchivo.endsWith(".xls")) {
            return Mono.error(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Formato no soportado. Sube un archivo .csv, .xlsx o .xls"
            ));
        }

        return DataBufferUtils.join(filePart.content())
            .flatMap(dataBuffer -> {
                byte[] bytes = new byte[dataBuffer.readableByteCount()];
                dataBuffer.read(bytes);
                DataBufferUtils.release(dataBuffer);

                return Mono.fromCallable(() -> nombreArchivo.endsWith(".csv")
                        ? parsearCsv(bytes)
                        : parsearExcel(bytes))
                    .subscribeOn(Schedulers.boundedElastic());
            })
            .flatMap(filas -> {
                if (filas.isEmpty()) {
                    return Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El archivo no contiene registros para importar"
                    ));
                }

                List<Maestro> candidatos = new ArrayList<>();
                List<String> errores = new ArrayList<>();
                Set<String> codigosEnArchivo = new HashSet<>();

                for (int i = 0; i < filas.size(); i++) {
                    int numeroFila = i + 2;
                    try {
                        Maestro m = construirDesdeMapa(filas.get(i));
                        normalizarCampos(m);
                        if (m.getEstadoEnvio() == null || m.getEstadoEnvio().isBlank()) {
                            m.setEstadoEnvio("pendiente");
                        }
                        m.setFechaRegistro(LocalDateTime.now());
                        m.setFechaActualizacion(LocalDateTime.now());
                        if (m.getUsuarioRegistro() == null || m.getUsuarioRegistro().isBlank()) {
                            m.setUsuarioRegistro("importacion.masiva");
                        }
                        m.setEstadoRegistro(true);

                        if (!codigosEnArchivo.add(m.getCodigoSeguimiento())) {
                            errores.add("Fila " + numeroFila + ": código duplicado en el archivo (" + m.getCodigoSeguimiento() + ")");
                            continue;
                        }

                        Set<ConstraintViolation<Maestro>> violaciones = validator.validate(m);
                        if (!violaciones.isEmpty()) {
                            String msg = violaciones.stream()
                                .map(ConstraintViolation::getMessage)
                                .collect(Collectors.joining("; "));
                            errores.add("Fila " + numeroFila + ": " + msg);
                            continue;
                        }

                        candidatos.add(m);
                    } catch (Exception ex) {
                        errores.add("Fila " + numeroFila + ": " + ex.getMessage());
                    }
                }

                return Flux.fromIterable(candidatos)
                    .concatMap(candidato -> repository.existsByCodigoSeguimiento(candidato.getCodigoSeguimiento())
                        .flatMap(existe -> {
                            if (Boolean.TRUE.equals(existe)) {
                                errores.add("Código ya existe en BD (" + candidato.getCodigoSeguimiento() + "), omitido");
                                return Mono.empty();
                            }
                            return repository.save(candidato);
                        }))
                    .collectList()
                    .map(guardados -> {
                        Map<String, Object> resumen = new LinkedHashMap<>();
                        resumen.put("archivo", filePart.filename());
                        resumen.put("totalLeidos", filas.size());
                        resumen.put("insertados", guardados.size());
                        resumen.put("omitidos", filas.size() - guardados.size());
                        resumen.put("errores", errores);
                        resumen.put("registros", guardados);
                        return resumen;
                    });
            });
    }

    public Mono<byte[]> exportarExcel(
        String q,
        String departamento,
        String provincia,
        String distrito,
        boolean incluirInactivos
    ) {
        return listar(q, departamento, provincia, distrito, incluirInactivos)
            .collectList()
            .flatMap(lista -> Mono.fromCallable(() -> generarBytesExcel(lista))
                .subscribeOn(Schedulers.boundedElastic()));
    }

    public Mono<byte[]> exportarPdf(
        String q,
        String departamento,
        String provincia,
        String distrito,
        boolean incluirInactivos
    ) {
        return listar(q, departamento, provincia, distrito, incluirInactivos)
            .collectList()
            .flatMap(lista -> Mono.fromCallable(() -> generarBytesPdf(lista))
                .subscribeOn(Schedulers.boundedElastic()));
    }

    private byte[] generarBytesExcel(List<Maestro> envios) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Envíos ValExpress");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            String[] columnas = {
                "ID", "Código Seguimiento", "Remitente", "Destinatario", "Documento",
                "Teléfono", "Peso (kg)", "Tipo Servicio", "Departamento", "Provincia",
                "Distrito", "Dirección", "Referencia", "Estado Envío", "Fecha Registro", "Registro"
            };

            Row headerRow = sheet.createRow(0);
            for (int c = 0; c < columnas.length; c++) {
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(columnas[c]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Maestro e : envios) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(e.getIdEnvio() != null ? e.getIdEnvio() : 0);
                row.createCell(1).setCellValue(valorSeguro(e.getCodigoSeguimiento()));
                row.createCell(2).setCellValue(valorSeguro(e.getNombreRemitente()));
                row.createCell(3).setCellValue(valorSeguro(e.getNombreDestinatario()));
                row.createCell(4).setCellValue(valorSeguro(e.getDocumentoDestinatario()));
                row.createCell(5).setCellValue(valorSeguro(e.getTelefonoContacto()));
                row.createCell(6).setCellValue(e.getPesoKg() != null ? e.getPesoKg().doubleValue() : 0.0);
                row.createCell(7).setCellValue(valorSeguro(e.getTipoServicio()));
                row.createCell(8).setCellValue(valorSeguro(e.getDepartamento()));
                row.createCell(9).setCellValue(valorSeguro(e.getProvincia()));
                row.createCell(10).setCellValue(valorSeguro(e.getDistrito()));
                row.createCell(11).setCellValue(valorSeguro(e.getDireccionEntrega()));
                row.createCell(12).setCellValue(valorSeguro(e.getReferencia()));
                row.createCell(13).setCellValue(valorSeguro(e.getEstadoEnvio()));
                row.createCell(14).setCellValue(e.getFechaRegistro() != null ? e.getFechaRegistro().format(DATE_FORMATTER) : "");
                row.createCell(15).setCellValue(Boolean.TRUE.equals(e.getEstadoRegistro()) ? "Activo" : "Inactivo");
            }

            for (int c = 0; c < columnas.length; c++) {
                sheet.autoSizeColumn(c);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private byte[] generarBytesPdf(List<Maestro> envios) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 20, 20, 24, 24);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(15, 76, 129));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

            Paragraph title = new Paragraph("ValExpress — Reporte General de Envíos y Paquetería", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            document.add(title);

            Paragraph meta = new Paragraph(
                "Generado: " + LocalDateTime.now().format(DATE_FORMATTER) + "   |   Total de registros: " + envios.size(),
                subtitleFont
            );
            meta.setSpacingAfter(10f);
            document.add(meta);

            float[] widths = {1.3f, 1.5f, 1.6f, 1.0f, 1.0f, 0.8f, 1.1f, 1.7f, 1.8f, 1.1f, 1.3f, 0.8f};
            PdfPTable table = new PdfPTable(widths);
            table.setWidthPercentage(100);

            String[] headers = {
                "Código", "Remitente", "Destinatario", "Documento", "Teléfono",
                "Peso (kg)", "Servicio", "Ubicación", "Dirección", "Estado", "Fecha Reg.", "Activo"
            };

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setBackgroundColor(new Color(15, 76, 129));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            boolean shaded = false;
            for (Maestro e : envios) {
                Color bg = shaded ? new Color(243, 247, 251) : Color.WHITE;
                shaded = !shaded;

                String ubicacion = String.format(
                    "%s / %s / %s",
                    valorSeguro(e.getDepartamento()),
                    valorSeguro(e.getProvincia()),
                    valorSeguro(e.getDistrito())
                );

                String[] rowVals = {
                    valorSeguro(e.getCodigoSeguimiento()),
                    valorSeguro(e.getNombreRemitente()),
                    valorSeguro(e.getNombreDestinatario()),
                    valorSeguro(e.getDocumentoDestinatario()),
                    valorSeguro(e.getTelefonoContacto()),
                    e.getPesoKg() != null ? e.getPesoKg().toPlainString() : "0",
                    valorSeguro(e.getTipoServicio()),
                    ubicacion,
                    valorSeguro(e.getDireccionEntrega()),
                    valorSeguro(e.getEstadoEnvio()),
                    e.getFechaRegistro() != null ? e.getFechaRegistro().format(DATE_FORMATTER) : "",
                    Boolean.TRUE.equals(e.getEstadoRegistro()) ? "Activo" : "Inactivo"
                };

                for (String val : rowVals) {
                    PdfPCell cell = new PdfPCell(new Phrase(val, bodyFont));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(4);
                    table.addCell(cell);
                }
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        }
    }

    private List<Map<String, String>> parsearCsv(byte[] bytes) throws Exception {
        String contenido = new String(bytes, StandardCharsets.UTF_8);
        if (contenido.startsWith("\uFEFF")) {
            contenido = contenido.substring(1);
        }
        String primeraLinea = contenido.lines().findFirst().orElse("");
        char separador = (primeraLinea.contains(";") && !primeraLinea.contains(",")) ? ';' : ',';

        List<Map<String, String>> registros = new ArrayList<>();
        try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(
                new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8))
                .withCSVParser(new CSVParserBuilder().withSeparator(separador).build())
                .build()) {

            List<String[]> todasLasFilas = reader.readAll();
            if (todasLasFilas.size() < 2) {
                return registros;
            }

            String[] headers = todasLasFilas.get(0);
            for (int i = 1; i < todasLasFilas.size(); i++) {
                String[] row = todasLasFilas.get(i);
                if (filaVacia(row)) {
                    continue;
                }
                Map<String, String> mapa = new HashMap<>();
                for (int c = 0; c < headers.length && c < row.length; c++) {
                    mapa.put(normalizarClave(headers[c]), limpiarTexto(row[c]));
                }
                registros.add(mapa);
            }
        }
        return registros;
    }

    private List<Map<String, String>> parsearExcel(byte[] bytes) throws Exception {
        List<Map<String, String>> registros = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() < 2) {
                return registros;
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return registros;
            }

            int totalCols = headerRow.getLastCellNum();
            List<String> headers = new ArrayList<>();
            for (int c = 0; c < totalCols; c++) {
                headers.add(normalizarClave(formatter.formatCellValue(headerRow.getCell(c))));
            }

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Map<String, String> mapa = new HashMap<>();
                boolean tieneDatos = false;
                for (int c = 0; c < headers.size(); c++) {
                    String val = limpiarTexto(formatter.formatCellValue(row.getCell(c)));
                    if (!val.isEmpty()) {
                        tieneDatos = true;
                    }
                    mapa.put(headers.get(c), val);
                }
                if (tieneDatos) {
                    registros.add(mapa);
                }
            }
        }
        return registros;
    }

    private Maestro construirDesdeMapa(Map<String, String> fila) {
        String pesoTexto = obtenerValor(fila, "peso_kg", "peso", "peso_del_paquete_kg", "pesokg").replace(",", ".");
        BigDecimal peso;
        try {
            peso = new BigDecimal(pesoTexto);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Peso inválido: '" + pesoTexto + "'");
        }

        return Maestro.builder()
            .codigoSeguimiento(obtenerValor(fila, "codigo_seguimiento", "codigo", "codigo_de_seguimiento"))
            .nombreRemitente(obtenerValor(fila, "nombre_remitente", "remitente", "nombre_del_remitente"))
            .nombreDestinatario(obtenerValor(fila, "nombre_destinatario", "destinatario", "nombre_del_destinatario"))
            .documentoDestinatario(obtenerValor(fila, "documento_destinatario", "documento", "documento_del_destinatario"))
            .telefonoContacto(obtenerValor(fila, "telefono_contacto", "telefono", "telefono_de_contacto"))
            .pesoKg(peso)
            .tipoServicio(obtenerValor(fila, "tipo_servicio", "servicio", "tipo_de_servicio"))
            .departamento(obtenerValor(fila, "departamento"))
            .provincia(obtenerValor(fila, "provincia"))
            .distrito(obtenerValor(fila, "distrito"))
            .direccionEntrega(obtenerValor(fila, "direccion_entrega", "direccion", "direccion_de_entrega"))
            .referencia(obtenerValorOpcional(fila, "referencia", "observaciones"))
            .estadoEnvio(obtenerValorOpcional(fila, "estado_envio", "estado", "estado_del_envio"))
            .build();
    }

    private void validarEntidad(Maestro maestro) {
        Set<ConstraintViolation<Maestro>> violaciones = validator.validate(maestro);
        if (!violaciones.isEmpty()) {
            String mensaje = violaciones.stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .collect(Collectors.joining("; "));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
        }
    }

    private void normalizarCampos(Maestro m) {
        m.setCodigoSeguimiento(limpiarTexto(m.getCodigoSeguimiento()).toUpperCase(Locale.ROOT));
        m.setNombreRemitente(limpiarTexto(m.getNombreRemitente()));
        m.setNombreDestinatario(limpiarTexto(m.getNombreDestinatario()));
        m.setDocumentoDestinatario(limpiarTexto(m.getDocumentoDestinatario()));
        m.setTelefonoContacto(limpiarTexto(m.getTelefonoContacto()));
        m.setTipoServicio(limpiarTexto(m.getTipoServicio()));
        m.setDepartamento(limpiarTexto(m.getDepartamento()));
        m.setProvincia(limpiarTexto(m.getProvincia()));
        m.setDistrito(limpiarTexto(m.getDistrito()));
        m.setDireccionEntrega(limpiarTexto(m.getDireccionEntrega()));
        if (m.getReferencia() != null) {
            String ref = limpiarTexto(m.getReferencia());
            m.setReferencia(ref.isEmpty() ? null : ref);
        }
        if (m.getEstadoEnvio() != null) {
            m.setEstadoEnvio(limpiarTexto(m.getEstadoEnvio()).toLowerCase(Locale.ROOT));
        }
    }

    private String obtenerValor(Map<String, String> fila, String... claves) {
        for (String clave : claves) {
            String val = fila.get(clave);
            if (val != null && !val.isBlank()) {
                return val;
            }
        }
        return "";
    }

    private String obtenerValorOpcional(Map<String, String> fila, String... claves) {
        for (String clave : claves) {
            String val = fila.get(clave);
            if (val != null && !val.isBlank()) {
                return val;
            }
        }
        return null;
    }

    private String normalizarClave(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        return sinAcentos.trim()
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "_")
            .replaceAll("^_+|_+$", "");
    }

    private boolean filaVacia(String[] row) {
        for (String cell : row) {
            if (cell != null && !cell.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String limpiarFiltro(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String limpiarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor;
    }
}
