package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.ProgresoRequest;
import com.mastermartini.ms_academia.dto.ProgresoResponse;
import com.mastermartini.ms_academia.exception.ResourceNotFoundException;
import com.mastermartini.ms_academia.model.ProgresoReceta;
import com.mastermartini.ms_academia.model.Receta;
import com.mastermartini.ms_academia.repository.ProgresoRecetaRepository;
import com.mastermartini.ms_academia.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgresoService {

    private final ProgresoRecetaRepository progresoRepository;
    private final RecetaRepository recetaRepository;

    @Transactional(readOnly = true)
    public List<ProgresoResponse> listarMiProgreso(Long usuarioId) {
        return progresoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProgresoResponse actualizarProgreso(Long usuarioId, Long recetaId, ProgresoRequest request) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));

        ProgresoReceta progreso = progresoRepository.findByUsuarioIdAndRecetaId(usuarioId, recetaId)
                .orElseGet(() -> ProgresoReceta.builder()
                        .usuarioId(usuarioId)
                        .receta(receta)
                        .porcentajeVisto(0)
                        .completada(false)
                        .build());

        if (request.porcentajeVisto() > progreso.getPorcentajeVisto()) {
            progreso.setPorcentajeVisto(request.porcentajeVisto());
        }

        boolean completar = Boolean.TRUE.equals(request.marcarCompletada())
                || progreso.getPorcentajeVisto() >= 80;

        if (completar && !Boolean.TRUE.equals(progreso.getCompletada())) {
            progreso.setCompletada(true);
            progreso.setFechaCompletado(LocalDateTime.now());
        }

        return toResponse(progresoRepository.save(progreso));
    }

    private ProgresoResponse toResponse(ProgresoReceta p) {
        return new ProgresoResponse(
                p.getReceta().getId(),
                p.getReceta().getTitulo(),
                p.getPorcentajeVisto(),
                p.getCompletada(),
                p.getFechaCompletado());
    }
}