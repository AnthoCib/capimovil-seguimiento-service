package com.capimovil.app.ubicacionbus.repository;

import com.capimovil.app.ubicacionbus.domain.UbicacionBus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UbicacionBusRepository extends JpaRepository<UbicacionBus, UUID> {

    Optional<UbicacionBus> findFirstByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(UUID idRecorrido);

    List<UbicacionBus> findByIdRecorridoAndEstadoTrueOrderByFechaHoraDesc(UUID idRecorrido);

    long countByEstadoTrue();
}
