package com.mastermartini.ms_academia.dto;

import com.mastermartini.ms_academia.model.EstadoCotizacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CotizacionResponse(
        Long id,
        Long usuarioId,
        Long recetaId,
        String recetaTitulo,
        String rutEmpresa,
        String telefonoContacto,
        BigDecimal factorEscala,
        String comentario,
        EstadoCotizacion estado,
        LocalDateTime creadoEn,
        List<DetalleItemResponse> detalles) {
    public record DetalleItemResponse(
            Long productoId,
            String sku,
            String productoNombre,
            String lineaMarca,
            BigDecimal cantidadEstimada,
            String unidad) {
    }
}