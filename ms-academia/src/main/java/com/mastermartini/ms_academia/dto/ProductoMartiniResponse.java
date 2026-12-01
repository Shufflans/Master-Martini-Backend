package com.mastermartini.ms_academia.dto;

public record ProductoMartiniResponse(
        Long id,
        String sku,
        String nombre,
        String lineaMarca,
        String formatoVenta,
        String fichaTecnicaUrl,
        Boolean activo) {
}