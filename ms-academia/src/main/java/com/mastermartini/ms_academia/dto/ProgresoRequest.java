package com.mastermartini.ms_academia.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProgresoRequest(
        @NotNull(message = "El porcentaje visto es obligatorio") @Min(0) @Max(100) Integer porcentajeVisto,
        Boolean marcarCompletada) {
}