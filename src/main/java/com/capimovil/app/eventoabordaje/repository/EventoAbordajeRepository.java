package com.capimovil.app.eventoabordaje.repository;

import com.capimovil.app.eventoabordaje.domain.EventoAbordaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventoAbordajeRepository extends JpaRepository<EventoAbordaje, UUID> {

    List<EventoAbordaje> findByIdRecorridoOrderByFechaHoraAsc(UUID idRecorrido);

    List<EventoAbordaje> findByIdEstudianteOrderByFechaHoraDesc(UUID idEstudiante);

    Optional<EventoAbordaje> findTopByIdRecorridoAndIdEstudianteOrderByFechaHoraDesc(
            UUID idRecorrido,
            UUID idEstudiante
    );
}
