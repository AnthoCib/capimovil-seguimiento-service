package com.capimovil.app.ubicacionbus.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.locationtech.jts.geom.Point;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "ubicacion_bus",
        indexes = {
                @Index(name = "idx_ubicacion_bus_id_recorrido", columnList = "id_recorrido"),
                @Index(name = "idx_ubicacion_bus_fecha_hora", columnList = "fecha_hora")
        }
)
public class UbicacionBus {

    @Id
    @Column(name = "id_ubicacion")
    private UUID idUbicacion;

    @Column(name = "id_recorrido", nullable = false)
    private UUID idRecorrido;

    @Column(name = "codigo_ubicacion", nullable = false, unique = true, length = 25)
    private String codigoUbicacion;

    @Column(name = "latitud", nullable = false, precision = 12, scale = 8)
    private BigDecimal latitud;

    @Column(name = "longitud", nullable = false, precision = 12, scale = 8)
    private BigDecimal longitud;

    @Column(name = "velocidad", precision = 10, scale = 2)
    private BigDecimal velocidad;

    @Column(name = "precision_metros", precision = 10, scale = 2)
    private BigDecimal precisionMetros;

    @Column(name = "fuente", nullable = false, length = 20)
    private String fuente;

    @Column(name = "fecha_hora", nullable = false)
    private OffsetDateTime fechaHora;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    @Column(
            name = "ubicacion",
            columnDefinition = "geometry(Point,4326)"
        )
        private Point ubicacion;
    
    @PrePersist
    public void prePersist() {
        if (idUbicacion == null) {
            idUbicacion = UUID.randomUUID();
        }
        if (fechaHora == null) {
            fechaHora = OffsetDateTime.now();
        }
        if (estado == null) {
            estado = true;
        }
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }
}
