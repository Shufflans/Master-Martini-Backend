package com.mastermartini.ms_academia.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CotizacionRequest(
        @NotNull(message = "La receta es obligatoria") Long recetaId,

        String rutEmpresa,

        @NotBlank(message = "El teléfono de contacto es obligatorio") String telefonoContacto,

        @DecimalMin(value = "0.25", message = "El factor de escala mínimo es 0.25") BigDecimal factorEscala,

        String comentario) {
}