package com.mastermartini.ms_academia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        String imagenUrl,
        Integer orden) {
}