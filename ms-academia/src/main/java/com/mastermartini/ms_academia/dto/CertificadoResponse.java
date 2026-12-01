package com.mastermartini.ms_academia.dto;

import java.time.LocalDateTime;

public record CertificadoResponse(
        Long id,
        Long usuarioId,
        Long categoriaId,
        String categoriaNombre,
        String codigoVerificacion,
        String nombreAlumno,
        LocalDateTime fechaEmision) {
}