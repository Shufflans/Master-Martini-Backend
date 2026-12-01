package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.CategoriaRequest;
import com.mastermartini.ms_academia.dto.CategoriaResponse;
import com.mastermartini.ms_academia.exception.BusinessException;
import com.mastermartini.ms_academia.model.Categoria;
import com.mastermartini.ms_academia.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarActivas() {
        return categoriaRepository.findByActivaTrueOrderByOrdenAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new BusinessException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = Categoria.builder()
                .nombre(request.nombre().trim())
                .imagenUrl(request.imagenUrl())
                .orden(request.orden() != null ? request.orden() : 0)
                .activa(true)
                .build();
        return toResponse(categoriaRepository.save(categoria));
    }

    private CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getImagenUrl(), c.getOrden(), c.getActiva());
    }
}