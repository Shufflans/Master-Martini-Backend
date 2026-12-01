package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.RecetaResponse;
import com.mastermartini.ms_academia.exception.ResourceNotFoundException;
import com.mastermartini.ms_academia.model.Favorito;
import com.mastermartini.ms_academia.model.Receta;
import com.mastermartini.ms_academia.repository.FavoritoRepository;
import com.mastermartini.ms_academia.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final RecetaRepository recetaRepository;
    private final RecetaService recetaService;

    @Transactional(readOnly = true)
    public List<RecetaResponse> listarMisFavoritos(Long usuarioId) {
        return favoritoRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId)
                .stream()
                .map(fav -> recetaService.obtenerDetalle(fav.getReceta().getId(), BigDecimal.ONE))
                .toList();
    }

    @Transactional
    public boolean toggleFavorito(Long usuarioId, Long recetaId) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));

        if (favoritoRepository.existsByUsuarioIdAndRecetaId(usuarioId, recetaId)) {
            favoritoRepository.deleteByUsuarioIdAndRecetaId(usuarioId, recetaId);
            return false;
        }

        favoritoRepository.save(Favorito.builder()
                .usuarioId(usuarioId)
                .receta(receta)
                .build());
        return true;
    }
}