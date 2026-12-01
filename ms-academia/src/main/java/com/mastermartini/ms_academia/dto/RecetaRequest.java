package com.mastermartini.ms_academia.dto;

import com.mastermartini.ms_academia.model.NivelReceta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record RecetaRequest(
        @NotNull(message = "La categoría es obligatoria") Long categoriaId,

        @NotBlank(message = "El título es obligatorio") String titulo,

        String descripcion,
        Integer duracionSeg,
        NivelReceta nivel,

        @NotBlank(message = "El rendimiento base es obligatorio") String rendimientoBase,

        @NotBlank(message = "La URL del video es obligatoria") String videoUrl,

        String thumbnailUrl,

        @NotEmpty(message = "Debe incluir al menos un ingrediente") @Valid List<IngredienteItemRequest> ingredientes,

        @NotEmpty(message = "Debe incluir al menos un paso") @Valid List<PasoItemRequest> pasos) {
    public record IngredienteItemRequest(
            Long productoMartiniId,
            @NotBlank(message = "El nombre del ingrediente es obligatorio") String nombreIngrediente,
            BigDecimal cantidad,
            String unidad,
            Boolean esEscalable,
            Integer orden) {
    }

    public record PasoItemRequest(
            @NotNull Integer numeroPaso,
            @NotBlank(message = "La instrucción es obligatoria") String instruccion,
            Integer tiempoEstimadoMin) {
    }
}