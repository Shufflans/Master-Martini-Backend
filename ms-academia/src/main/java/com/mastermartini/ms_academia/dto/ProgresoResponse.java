package com.mastermartini.ms_academia.dto;

import java.time.LocalDateTime;

public record ProgresoResponse(
        Long recetaId,
        String recetaTitulo,
        Integer porcentajeVisto,
        Boolean completada,
        LocalDateTime fechaCompletado) {
}