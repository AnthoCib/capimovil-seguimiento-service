package com.capimovil.app.integration.notificaciones;

public record SeguimientoNotificacionEvent(

        String eventId,
        String idUsuario,
        String idEstudiante,
        String idRecorrido,

        String nombreEstudiante,
        String nombreRuta,
        String origen,
        String destino,
        String nombreParadero,
        String direccionParadero,

        String codigoNotificacion,
        String titulo,
        String mensaje,
        String tipoNotificacion,
        String canal
) {

    /*
     * Constructor compatible con las notificaciones anteriores.
     * RecorridoService e IncidenciaService pueden continuar usando
     * temporalmente el constructor antiguo.
     */
    public SeguimientoNotificacionEvent(
            String eventId,
            String idUsuario,
            String idEstudiante,
            String idRecorrido,
            String codigoNotificacion,
            String titulo,
            String mensaje,
            String tipoNotificacion,
            String canal
    ) {
        this(
                eventId,
                idUsuario,
                idEstudiante,
                idRecorrido,

                null,
                null,
                null,
                null,
                null,
                null,

                codigoNotificacion,
                titulo,
                mensaje,
                tipoNotificacion,
                canal
        );
    }
}