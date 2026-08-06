package com.capimovil.app.recorrido.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "recorrido",
        indexes = {
                @Index(
                        name = "idx_recorrido_id_usuario_conductor",
                        columnList = "id_usuario_conductor"
                ),
                @Index(
                        name = "idx_recorrido_estado_recorrido",
                        columnList = "estado_recorrido"
                ),
                @Index(
                        name = "idx_recorrido_fecha_eliminacion",
                        columnList = "fecha_eliminacion"
                ),
                @Index(
                        name = "idx_recorrido_conductor_fecha",
                        columnList = "id_usuario_conductor,fecha"
                )
        }
)
public class Recorrido {

    private static final ZoneId ZONA_LIMA =
            ZoneId.of("America/Lima");

    @Id
    @Column(name = "id_recorrido")
    private UUID idRecorrido;

    @Column(name = "id_ruta", nullable = false)
    private UUID idRuta;

    @Column(name = "codigo_ruta", nullable = false, length = 25)
    private String codigoRuta;

    @Column(name = "nombre_ruta", nullable = false, length = 180)
    private String nombreRuta;

    @Column(name = "id_bus", nullable = false)
    private UUID idBus;

    @Column(name = "codigo_bus", nullable = false, length = 25)
    private String codigoBus;

    @Column(name = "placa_bus", nullable = false, length = 20)
    private String placaBus;

    @Column(name = "id_conductor", nullable = false)
    private UUID idConductor;

    @Column(name = "id_usuario_conductor", nullable = false)
    private UUID idUsuarioConductor;

    @Column(name = "codigo_conductor", nullable = false, length = 25)
    private String codigoConductor;

    @Column(name = "nombre_conductor", nullable = false, length = 180)
    private String nombreConductor;

    @Column(
            name = "codigo_recorrido",
            nullable = false,
            unique = true,
            length = 25
    )
    private String codigoRecorrido;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio_programada")
    private LocalTime horaInicioProgramada;

    @Column(name = "hora_fin_programada")
    private LocalTime horaFinProgramada;

    @Column(name = "hora_inicio_real")
    private OffsetDateTime horaInicioReal;

    @Column(name = "hora_fin_real")
    private OffsetDateTime horaFinReal;

    @Column(
            name = "estado_recorrido",
            nullable = false,
            length = 20
    )
    private String estadoRecorrido;

    @Column(name = "observaciones", length = 300)
    private String observaciones;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private OffsetDateTime fechaActualizacion;

    @Column(name = "fecha_eliminacion")
    private OffsetDateTime fechaEliminacion;

    @PrePersist
    public void prePersist() {
        OffsetDateTime ahora =
                OffsetDateTime.now(ZONA_LIMA);

        if (idRecorrido == null) {
            idRecorrido = UUID.randomUUID();
        }

        if (estadoRecorrido == null
                || estadoRecorrido.isBlank()) {
            estadoRecorrido = "PROGRAMADO";
        }

        if (estado == null) {
            estado = true;
        }

        if (fechaCreacion == null) {
            fechaCreacion = ahora;
        }
    }

    @PreUpdate
    public void preUpdate() {
        fechaActualizacion =
                OffsetDateTime.now(ZONA_LIMA);
    }
}