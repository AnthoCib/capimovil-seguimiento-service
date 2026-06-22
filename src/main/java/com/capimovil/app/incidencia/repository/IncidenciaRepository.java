package com.capimovil.app.incidencia.repository;

import com.capimovil.app.incidencia.domain.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidenciaRepository extends JpaRepository<Incidencia, UUID> {

    List<Incidencia> findByEstadoTrueOrderByFechaHoraDesc();

    List<Incidencia> findByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(UUID idRecorrido);

    List<Incidencia> findByEstadoIncidenciaAndEstadoTrueOrderByFechaHoraDesc(String estadoIncidencia);

    Optional<Incidencia> findByIdIncidenciaAndEstadoTrue(UUID idIncidencia);

    long countByEstadoTrue();
}
