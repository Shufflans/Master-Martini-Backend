package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.RecetaRequest;
import com.mastermartini.ms_academia.dto.RecetaResponse;
import com.mastermartini.ms_academia.exception.BusinessException;
import com.mastermartini.ms_academia.exception.ResourceNotFoundException;
import com.mastermartini.ms_academia.model.*;
import com.mastermartini.ms_academia.repository.CategoriaRepository;
import com.mastermartini.ms_academia.repository.ProductoMartiniRepository;
import com.mastermartini.ms_academia.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoMartiniRepository productoRepository;

    @Transactional(readOnly = true)
    public List<RecetaResponse> listarPublicadas(Long categoriaId) {
        List<Receta> recetas = (categoriaId != null)
                ? recetaRepository.findByCategoriaIdAndEstadoOrderByCreadoEnDesc(categoriaId, EstadoReceta.PUBLICADA)
                : recetaRepository.findByEstadoOrderByCreadoEnDesc(EstadoReceta.PUBLICADA);

        return recetas.stream()
                .map(r -> toResponse(r, BigDecimal.ONE))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> listarEnRevision() {
        return recetaRepository.findByEstadoOrderByCreadoEnDesc(EstadoReceta.EN_REVISION)
                .stream()
                .map(r -> toResponse(r, BigDecimal.ONE))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecetaResponse> listarPorChef(Long chefId) {
        return recetaRepository.findByChefIdOrderByCreadoEnDesc(chefId)
                .stream()
                .map(r -> toResponse(r, BigDecimal.ONE))
                .toList();
    }

    @Transactional(readOnly = true)
    public RecetaResponse obtenerDestacada() {
        Receta receta = recetaRepository
                .findFirstByEsDestacadaTrueAndEstadoOrderByActualizadoEnDesc(EstadoReceta.PUBLICADA)
                .orElseThrow(() -> new ResourceNotFoundException("No hay receta destacada configurada"));
        return toResponse(receta, BigDecimal.ONE);
    }

    @Transactional(readOnly = true)
    public RecetaResponse obtenerDetalle(Long id, BigDecimal factorEscala) {
        BigDecimal escala = (factorEscala != null && factorEscala.compareTo(BigDecimal.ZERO) > 0)
                ? factorEscala
                : BigDecimal.ONE;

        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));

        return toResponse(receta, escala);
    }

    @Transactional
    public RecetaResponse crear(Long chefId, RecetaRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        Receta receta = Receta.builder()
                .chefId(chefId)
                .categoria(categoria)
                .titulo(request.titulo().trim())
                .descripcion(request.descripcion())
                .duracionSeg(request.duracionSeg() != null ? request.duracionSeg() : 0)
                .nivel(request.nivel() != null ? request.nivel() : NivelReceta.INTERMEDIO)
                .rendimientoBase(request.rendimientoBase().trim())
                .videoUrl(request.videoUrl().trim())
                .thumbnailUrl(request.thumbnailUrl())
                .estado(EstadoReceta.EN_REVISION)
                .esDestacada(false)
                .build();

        int ordenIng = 1;
        for (RecetaRequest.IngredienteItemRequest item : request.ingredientes()) {
            ProductoMartini producto = null;
            if (item.productoMartiniId() != null) {
                producto = productoRepository.findById(item.productoMartiniId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Producto Martini no encontrado ID: " + item.productoMartiniId()));
            }
            receta.getIngredientes().add(RecetaIngrediente.builder()
                    .receta(receta)
                    .productoMartini(producto)
                    .nombreIngrediente(item.nombreIngrediente().trim())
                    .cantidad(item.cantidad())
                    .unidad(item.unidad())
                    .esEscalable(item.esEscalable() != null ? item.esEscalable() : true)
                    .orden(item.orden() != null ? item.orden() : ordenIng++)
                    .build());
        }

        for (RecetaRequest.PasoItemRequest paso : request.pasos()) {
            receta.getPasos().add(RecetaPaso.builder()
                    .receta(receta)
                    .numeroPaso(paso.numeroPaso())
                    .instruccion(paso.instruccion().trim())
                    .tiempoEstimadoMin(paso.tiempoEstimadoMin())
                    .build());
        }

        return toResponse(recetaRepository.save(receta), BigDecimal.ONE);
    }

    @Transactional
    public RecetaResponse cambiarEstado(Long recetaId, EstadoReceta nuevoEstado) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));
        if (nuevoEstado == null) {
            throw new BusinessException("El estado es obligatorio");
        }
        receta.setEstado(nuevoEstado);
        return toResponse(recetaRepository.save(receta), BigDecimal.ONE);
    }

    @Transactional
    public RecetaResponse marcarDestacada(Long recetaId, boolean destacada) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));
        if (destacada && receta.getEstado() != EstadoReceta.PUBLICADA) {
            throw new BusinessException("Solo se puede destacar una receta que esté PUBLICADA");
        }
        receta.setEsDestacada(destacada);
        return toResponse(recetaRepository.save(receta), BigDecimal.ONE);
    }

    private RecetaResponse toResponse(Receta r, BigDecimal escala) {
        var ingredientesDto = r.getIngredientes().stream().map(ing -> {
            BigDecimal escalada = null;
            if (ing.getCantidad() != null) {
                escalada = Boolean.TRUE.equals(ing.getEsEscalable())
                        ? ing.getCantidad().multiply(escala).setScale(2, RoundingMode.HALF_UP)
                        : ing.getCantidad();
            }
            ProductoMartini prod = ing.getProductoMartini();
            return new RecetaResponse.IngredienteItemResponse(
                    ing.getId(),
                    prod != null ? prod.getId() : null,
                    prod != null ? prod.getSku() : null,
                    prod != null ? prod.getLineaMarca() : null,
                    ing.getNombreIngrediente(),
                    ing.getCantidad(),
                    escalada,
                    ing.getUnidad(),
                    ing.getEsEscalable(),
                    ing.getOrden());
        }).toList();

        var pasosDto = r.getPasos().stream()
                .map(p -> new RecetaResponse.PasoItemResponse(
                        p.getId(), p.getNumeroPaso(), p.getInstruccion(), p.getTiempoEstimadoMin()))
                .toList();

        return new RecetaResponse(
                r.getId(),
                r.getChefId(),
                r.getCategoria().getId(),
                r.getCategoria().getNombre(),
                r.getTitulo(),
                r.getDescripcion(),
                r.getDuracionSeg(),
                r.getNivel(),
                r.getRendimientoBase(),
                escala,
                r.getVideoUrl(),
                r.getThumbnailUrl(),
                r.getEstado(),
                r.getEsDestacada(),
                r.getCreadoEn(),
                ingredientesDto,
                pasosDto);
    }
}