package com.capimovil.app.incidencia.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "incidencia",
        indexes = {
                @Index(name = "idx_incidencia_id_recorrido", columnList = "id_recorrido"),
                @Index(name = "idx_incidencia_estado_incidencia", columnList = "estado_incidencia"),
                @Index(name = "idx_incidencia_fecha_hora", columnList = "fecha_hora")
        }
)
public class Incidencia {

    @Id
    @Column(name = "id_incidencia")
    private UUID idIncidencia;

    @Column(name = "id_recorrido", nullable = false)
    private UUID idRecorrido;

    @Column(name = "codigo_recorrido", nullable = false, length = 25)
    private String codigoRecorrido;

    @Column(name = "id_conductor", nullable = false)
    private UUID idConductor;

    @Column(name = "id_usuario_conductor", nullable = false)
    private UUID idUsuarioConductor;

    @Column(name = "nombre_conductor", nullable = false, length = 180)
    private String nombreConductor;

    @Column(name = "reportado_por")
    private UUID reportadoPor;

    @Column(name = "username_reportador", length = 80)
    private String usernameReportador;

    @Column(name = "codigo_incidencia", nullable = false, unique = true, length = 25)
    private String codigoIncidencia;

    @Column(name = "tipo_incidencia", nullable = false, length = 50)
    private String tipoIncidencia;

    @Column(name = "descripcion", nullable = false, length = 300)
    private String descripcion;

    @Column(name = "fecha_hora", nullable = false)
    private OffsetDateTime fechaHora;

    @Column(name = "estado_incidencia", nullable = false, length = 20)
    private String estadoIncidencia;

    @Column(name = "prioridad", nullable = false, length = 20)
    private String prioridad;

    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;

    @Column(name = "solucion", length = 300)
    private String solucion;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (idIncidencia == null) {
            idIncidencia = UUID.randomUUID();
        }
        if (fechaHora == null) {
            fechaHora = OffsetDateTime.now();
        }
        if (estadoIncidencia == null) {
            estadoIncidencia = "PENDIENTE";
        }
        if (prioridad == null) {
            prioridad = "MEDIA";
        }
        if (estado == null) {
            estado = true;
        }
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }
}
