package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.CertificadoRequest;
import com.mastermartini.ms_academia.dto.CertificadoResponse;
import com.mastermartini.ms_academia.exception.BusinessException;
import com.mastermartini.ms_academia.exception.ResourceNotFoundException;
import com.mastermartini.ms_academia.model.Categoria;
import com.mastermartini.ms_academia.model.Certificado;
import com.mastermartini.ms_academia.model.EstadoReceta;
import com.mastermartini.ms_academia.repository.CategoriaRepository;
import com.mastermartini.ms_academia.repository.CertificadoRepository;
import com.mastermartini.ms_academia.repository.ProgresoRecetaRepository;
import com.mastermartini.ms_academia.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificadoService {

    private final CertificadoRepository certificadoRepository;
    private final CategoriaRepository categoriaRepository;
    private final RecetaRepository recetaRepository;
    private final ProgresoRecetaRepository progresoRepository;

    @Transactional
    public CertificadoResponse emitir(Long usuarioId, CertificadoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        var existente = certificadoRepository.findByUsuarioIdAndCategoriaId(usuarioId, categoria.getId());
        if (existente.isPresent()) {
            return toResponse(existente.get());
        }

        long totalPublicadas = recetaRepository.countByCategoriaIdAndEstado(categoria.getId(), EstadoReceta.PUBLICADA);
        if (totalPublicadas == 0) {
            throw new BusinessException("Esta categoría aún no tiene recetas publicadas para certificar");
        }

        long completadas = progresoRepository.countByUsuarioIdAndRecetaCategoriaIdAndRecetaEstadoAndCompletadaTrue(
                usuarioId, categoria.getId(), EstadoReceta.PUBLICADA);

        if (completadas < totalPublicadas) {
            throw new BusinessException(
                    "Debes completar todas las recetas de " + categoria.getNombre()
                            + " (" + completadas + "/" + totalPublicadas + ")");
        }

        Certificado certificado = Certificado.builder()
                .usuarioId(usuarioId)
                .categoria(categoria)
                .codigoVerificacion(UUID.randomUUID().toString())
                .nombreAlumno(request.nombreAlumno().trim())
                .build();

        return toResponse(certificadoRepository.save(certificado));
    }

    @Transactional(readOnly = true)
    public List<CertificadoResponse> listarMisCertificados(Long usuarioId) {
        return certificadoRepository.findByUsuarioIdOrderByFechaEmisionDesc(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CertificadoResponse verificarPorCodigo(String codigo) {
        Certificado cert = certificadoRepository.findByCodigoVerificacion(codigo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Certificado no válido o no encontrado"));
        return toResponse(cert);
    }

    private CertificadoResponse toResponse(Certificado c) {
        return new CertificadoResponse(
                c.getId(),
                c.getUsuarioId(),
                c.getCategoria().getId(),
                c.getCategoria().getNombre(),
                c.getCodigoVerificacion(),
                c.getNombreAlumno(),
                c.getFechaEmision());
    }
}