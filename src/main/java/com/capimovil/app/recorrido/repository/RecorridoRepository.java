package com.capimovil.app.recorrido.repository;

import com.capimovil.app.recorrido.domain.Recorrido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecorridoRepository extends JpaRepository<Recorrido, UUID> {

    List<Recorrido> findByFechaEliminacionIsNullOrderByFechaCreacionDesc();

    Optional<Recorrido> findByIdRecorridoAndFechaEliminacionIsNull(UUID idRecorrido);

    boolean existsByIdUsuarioConductorAndEstadoRecorridoAndFechaEliminacionIsNull(
            UUID idUsuarioConductor,
            String estadoRecorrido
    );

    boolean existsByIdBusAndEstadoRecorridoAndFechaEliminacionIsNull(
            UUID idBus,
            String estadoRecorrido
    );

    Optional<Recorrido> findFirstByIdUsuarioConductorAndEstadoTrueAndFechaEliminacionIsNullAndEstadoRecorridoInOrderByFechaDescHoraInicioProgramadaDesc(
            UUID idUsuarioConductor,
            List<String> estados
    );

    long countByFechaEliminacionIsNull();
}
