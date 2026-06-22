package com.capimovil.app.integration.usuarios.dto;

import java.time.LocalDate;
import java.util.UUID;

public record EstudianteSnapshot(
        UUID idEstudiante,
        UUID idPadre,
        UUID idColegio,
        String codigoEstudiante,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String dni,
        LocalDate fechaNacimiento,
        String genero,
        String grado,
        String seccion,
        String direccion,
        String estadoEstudiante,
        String nombreColegio,
        String nombrePadre
) {
}
