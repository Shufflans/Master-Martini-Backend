package com.mastermartini.ms_academia.dto;

import com.mastermartini.ms_academia.model.EstadoReceta;
import com.mastermartini.ms_academia.model.NivelReceta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RecetaResponse(
        Long id,
        Long chefId,
        Long categoriaId,
        String categoriaNombre,
        String titulo,
        String descripcion,
        Integer duracionSeg,
        NivelReceta nivel,
        String rendimientoBase,
        BigDecimal factorEscalaAplicado,
        String videoUrl,
        String thumbnailUrl,
        EstadoReceta estado,
        Boolean esDestacada,
        LocalDateTime creadoEn,
        List<IngredienteItemResponse> ingredientes,
        List<PasoItemResponse> pasos) {
    public record IngredienteItemResponse(
            Long id,
            Long productoMartiniId,
            String productoSku,
            String productoLineaMarca,
            String nombreIngrediente,
            BigDecimal cantidadBase,
            BigDecimal cantidadEscalada,
            String unidad,
            Boolean esEscalable,
            Integer orden) {
    }

    public record PasoItemResponse(
            Long id,
            Integer numeroPaso,
            String instruccion,
            Integer tiempoEstimadoMin) {
    }
}