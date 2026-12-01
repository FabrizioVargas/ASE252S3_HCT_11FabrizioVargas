package hct.vargas.avendano.fabrizio.repository;

import hct.vargas.avendano.fabrizio.model.Maestro;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MaestroRepository extends ReactiveCrudRepository<Maestro, Integer> {

    Mono<Maestro> findByCodigoSeguimiento(String codigoSeguimiento);

    Mono<Boolean> existsByCodigoSeguimiento(String codigoSeguimiento);

    Mono<Boolean> existsByCodigoSeguimientoAndIdEnvioNot(String codigoSeguimiento, Integer idEnvio);

    Flux<Maestro> findByEstadoRegistroOrderByFechaRegistroDesc(Boolean estadoRegistro);

    @Query("""
        SELECT *
        FROM dbo.envio
        WHERE (:incluirInactivos = 1 OR estado_registro = 1)
          AND (:q = ''
               OR codigo_seguimiento LIKE CONCAT('%', :q, '%')
               OR nombre_destinatario LIKE CONCAT('%', :q, '%')
               OR documento_destinatario LIKE CONCAT('%', :q, '%'))
          AND (:departamento = '' OR departamento = :departamento)
          AND (:provincia = '' OR provincia = :provincia)
          AND (:distrito = '' OR distrito = :distrito)
        ORDER BY fecha_registro DESC
        """)
    Flux<Maestro> buscarConFiltros(
        @Param("q") String q,
        @Param("departamento") String departamento,
        @Param("provincia") String provincia,
        @Param("distrito") String distrito,
        @Param("incluirInactivos") int incluirInactivos
    );
}
