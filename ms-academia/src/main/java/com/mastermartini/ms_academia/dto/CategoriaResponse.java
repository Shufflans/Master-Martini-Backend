package com.mastermartini.ms_academia.dto;

public record CategoriaResponse(
        Long id,
        String nombre,
        String imagenUrl,
        Integer orden,
        Boolean activa) {
}