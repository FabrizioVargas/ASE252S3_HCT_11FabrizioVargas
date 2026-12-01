package hct.vargas.avendano.fabrizio;

import hct.vargas.avendano.fabrizio.model.Maestro;
import hct.vargas.avendano.fabrizio.repository.MaestroRepository;
import hct.vargas.avendano.fabrizio.service.MaestroService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaestroServiceTest {

    @Mock
    private MaestroRepository repository;

    private MaestroService service;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        service = new MaestroService(repository, validator);
    }

    private Maestro crearEnvioEjemplo(Integer id, String codigo) {
        return Maestro.builder()
            .idEnvio(id)
            .codigoSeguimiento(codigo)
            .nombreRemitente("Comercial Andina SAC")
            .nombreDestinatario("María Quispe Rojas")
            .documentoDestinatario("74851236")
            .telefonoContacto("987654321")
            .pesoKg(new BigDecimal("2.50"))
            .tipoServicio("Express")
            .departamento("Lima")
            .provincia("Cañete")
            .distrito("San Vicente de Cañete")
            .direccionEntrega("Av. Mariscal Benavides 415")
            .referencia("Frente a la plaza")
            .estadoEnvio("pendiente")
            .fechaRegistro(LocalDateTime.now())
            .estadoRegistro(true)
            .build();
    }

    @Test
    void registrarDebeGenerarFechaYEstadoActivo() {
        Maestro nuevo = crearEnvioEjemplo(null, "val-2026-0200");
        nuevo.setFechaRegistro(null);
        nuevo.setEstadoRegistro(null);

        when(repository.existsByCodigoSeguimiento("VAL-2026-0200")).thenReturn(Mono.just(false));
        when(repository.save(any(Maestro.class))).thenAnswer(inv -> {
            Maestro saved = inv.getArgument(0);
            saved.setIdEnvio(1);
            return Mono.just(saved);
        });

        StepVerifier.create(service.registrar(nuevo))
            .assertNext(guardado -> {
                assertEquals(1, guardado.getIdEnvio());
                assertEquals("VAL-2026-0200", guardado.getCodigoSeguimiento());
                assertNotNull(guardado.getFechaRegistro());
                assertNotNull(guardado.getFechaActualizacion());
                assertEquals("fabrizio.vargas", guardado.getUsuarioRegistro());
                assertTrue(guardado.getEstadoRegistro());
                assertEquals("pendiente", guardado.getEstadoEnvio());
            })
            .verifyComplete();
    }

    @Test
    void registrarDebeRechazarCodigoDuplicado() {
        Maestro nuevo = crearEnvioEjemplo(null, "VAL-2026-0001");
        when(repository.existsByCodigoSeguimiento("VAL-2026-0001")).thenReturn(Mono.just(true));

        StepVerifier.create(service.registrar(nuevo))
            .expectErrorSatisfies(err -> {
                assertTrue(err instanceof ResponseStatusException);
                assertEquals(HttpStatus.CONFLICT, ((ResponseStatusException) err).getStatusCode());
            })
            .verify();
    }

    @Test
    void eliminarYRestaurarLogicoDebeCambiarEstadoRegistro() {
        Maestro activo = crearEnvioEjemplo(10, "VAL-2026-0010");
        when(repository.findById(10)).thenReturn(Mono.just(activo));
        when(repository.save(any(Maestro.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.eliminarLogico(10))
            .assertNext(m -> assertFalse(m.getEstadoRegistro()))
            .verifyComplete();

        StepVerifier.create(service.restaurarLogico(10))
            .assertNext(m -> assertTrue(m.getEstadoRegistro()))
            .verifyComplete();
    }

    @Test
    void exportarExcelYPdfDebeGenerarArchivosValidosConDiezOMasRegistros() {
        List<Maestro> lista = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            lista.add(crearEnvioEjemplo(i, "VAL-2026-00" + (i < 10 ? "0" + i : i)));
        }

        when(repository.buscarConFiltros(anyString(), anyString(), anyString(), anyString(), anyInt()))
            .thenReturn(Flux.fromIterable(lista));

        StepVerifier.create(service.exportarExcel("", "", "", "", false))
            .assertNext(bytes -> {
                assertTrue(bytes.length > 500);
                // Cabecera ZIP de .xlsx ("PK")
                assertEquals('P', (char) bytes[0]);
                assertEquals('K', (char) bytes[1]);
            })
            .verifyComplete();

        StepVerifier.create(service.exportarPdf("", "", "", "", false))
            .assertNext(bytes -> {
                assertTrue(bytes.length > 500);
                String header = new String(bytes, 0, 5, StandardCharsets.US_ASCII);
                assertEquals("%PDF-", header);
            })
            .verifyComplete();
    }

    @Test
    void importarCsvDebeValidarEInsertarRegistros() {
        String csv = """
            codigo_seguimiento,nombre_remitente,nombre_destinatario,documento_destinatario,telefono_contacto,peso_kg,tipo_servicio,departamento,provincia,distrito,direccion_entrega,referencia,estado_envio
            VAL-IMP-0001,Empresa Uno,Juan Perez,71234567,987654321,1.50,Express,Lima,Cañete,Imperial,Av. Libertad 120,Cerca al parque,pendiente
            VAL-IMP-0002,Empresa Dos,Ana Lopez,71234568,987654322,2.80,Estándar,Lima,Lima,Miraflores,Calle Shell 340,,en tránsito
            """;

        DataBuffer buffer = new DefaultDataBufferFactory().wrap(csv.getBytes(StandardCharsets.UTF_8));
        FilePart filePart = new FilePart() {
            @Override
            public String filename() {
                return "envios.csv";
            }

            @Override
            public Mono<Void> transferTo(java.nio.file.Path dest) {
                return Mono.empty();
            }

            @Override
            public String name() {
                return "file";
            }

            @Override
            public HttpHeaders headers() {
                return new HttpHeaders();
            }

            @Override
            public Flux<DataBuffer> content() {
                return Flux.just(buffer);
            }
        };

        when(repository.existsByCodigoSeguimiento(anyString())).thenReturn(Mono.just(false));
        when(repository.save(any(Maestro.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.importarArchivo(filePart))
            .assertNext(resumen -> {
                assertEquals(2, resumen.get("totalLeidos"));
                assertEquals(2, resumen.get("insertados"));
                assertEquals(0, resumen.get("omitidos"));
            })
            .verifyComplete();
    }
}
