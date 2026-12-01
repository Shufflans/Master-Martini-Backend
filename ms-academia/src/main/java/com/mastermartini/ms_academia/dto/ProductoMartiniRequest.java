package com.mastermartini.ms_academia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductoMartiniRequest(
        @NotBlank(message = "El SKU es obligatorio") @Size(max = 50) String sku,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 150) String nombre,
        @Size(max = 80) String lineaMarca,
        @Size(max = 80) String formatoVenta,
        String fichaTecnicaUrl) {
}