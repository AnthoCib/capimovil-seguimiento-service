package com.capimovil.app.eventoabordaje.domain;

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
        name = "evento_abordaje",
        indexes = {
                @Index(name = "idx_evento_abordaje_id_recorrido", columnList = "id_recorrido"),
                @Index(name = "idx_evento_abordaje_id_estudiante", columnList = "id_estudiante"),
                @Index(name = "idx_evento_abordaje_fecha_hora", columnList = "fecha_hora")
        }
)
public class EventoAbordaje {

    @Id
    @Column(name = "id_evento")
    private UUID idEvento;

    @Column(name = "id_recorrido", nullable = false)
    private UUID idRecorrido;

    @Column(name = "codigo_recorrido", nullable = false, length = 25)
    private String codigoRecorrido;

    @Column(name = "codigo_evento", nullable = false, unique = true, length = 25)
    private String codigoEvento;

    @Column(name = "id_estudiante", nullable = false)
    private UUID idEstudiante;

    @Column(name = "codigo_estudiante", nullable = false, length = 25)
    private String codigoEstudiante;

    @Column(name = "nombre_estudiante", nullable = false, length = 180)
    private String nombreEstudiante;

    @Column(name = "id_paradero")
    private UUID idParadero;

    @Column(name = "nombre_paradero", length = 180)
    private String nombreParadero;

    @Column(name = "id_usuario_registrado_por")
    private UUID idUsuarioRegistradoPor;

    @Column(name = "username_registrador", length = 80)
    private String usernameRegistrador;

    @Column(name = "tipo_evento", nullable = false, length = 20)
    private String tipoEvento;

    @Column(name = "fecha_hora", nullable = false)
    private OffsetDateTime fechaHora;

    @Column(name = "observacion", length = 300)
    private String observacion;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    @Column(name = "fecha_creacion", nullable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (idEvento == null) {
            idEvento = UUID.randomUUID();
        }
        if (codigoEvento == null) {
            codigoEvento = "EAB-" + idEvento.toString().substring(0, 8).toUpperCase();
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
