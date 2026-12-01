package com.mastermartini.ms_academia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CertificadoRequest(
        @NotNull(message = "La categoría es obligatoria") Long categoriaId,
        @NotBlank(message = "El nombre para el diploma es obligatorio") String nombreAlumno) {
}