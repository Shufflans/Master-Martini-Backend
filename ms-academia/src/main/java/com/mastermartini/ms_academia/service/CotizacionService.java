package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.CotizacionRequest;
import com.mastermartini.ms_academia.dto.CotizacionResponse;
import com.mastermartini.ms_academia.exception.BusinessException;
import com.mastermartini.ms_academia.exception.ResourceNotFoundException;
import com.mastermartini.ms_academia.model.*;
import com.mastermartini.ms_academia.repository.CotizacionRepository;
import com.mastermartini.ms_academia.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final RecetaRepository recetaRepository;

    @Transactional
    public CotizacionResponse crearDesdeReceta(Long usuarioId, CotizacionRequest request) {
        Receta receta = recetaRepository.findById(request.recetaId())
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada"));

        BigDecimal escala = request.factorEscala() != null ? request.factorEscala() : BigDecimal.ONE;

        List<RecetaIngrediente> insumosMartini = receta.getIngredientes().stream()
                .filter(ing -> ing.getProductoMartini() != null)
                .toList();

        if (insumosMartini.isEmpty()) {
            throw new BusinessException("Esta receta no tiene insumos oficiales Master Martini para cotizar");
        }

        Cotizacion cotizacion = Cotizacion.builder()
                .usuarioId(usuarioId)
                .receta(receta)
                .rutEmpresa(request.rutEmpresa())
                .telefonoContacto(request.telefonoContacto().trim())
                .factorEscala(escala)
                .comentario(request.comentario())
                .estado(EstadoCotizacion.PENDIENTE)
                .build();

        for (RecetaIngrediente ing : insumosMartini) {
            BigDecimal cantidadFinal = BigDecimal.ONE;
            if (ing.getCantidad() != null) {
                cantidadFinal = Boolean.TRUE.equals(ing.getEsEscalable())
                        ? ing.getCantidad().multiply(escala).setScale(2, RoundingMode.HALF_UP)
                        : ing.getCantidad();
            }

            cotizacion.getDetalles().add(CotizacionDetalle.builder()
                    .cotizacion(cotizacion)
                    .productoMartini(ing.getProductoMartini())
                    .cantidadEstimada(cantidadFinal)
                    .unidad(ing.getUnidad() != null ? ing.getUnidad() : "unid")
                    .build());
        }

        return toResponse(cotizacionRepository.save(cotizacion));
    }

    @Transactional(readOnly = true)
    public List<CotizacionResponse> listarMisCotizaciones(Long usuarioId) {
        return cotizacionRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CotizacionResponse> listarTodas() {
        return cotizacionRepository.findAllByOrderByCreadoEnDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CotizacionResponse actualizarEstado(Long cotizacionId, EstadoCotizacion nuevoEstado) {
        Cotizacion cotizacion = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada"));
        cotizacion.setEstado(nuevoEstado);
        return toResponse(cotizacionRepository.save(cotizacion));
    }

    private CotizacionResponse toResponse(Cotizacion c) {
        var detallesDto = c.getDetalles().stream()
                .map(d -> new CotizacionResponse.DetalleItemResponse(
                        d.getProductoMartini().getId(),
                        d.getProductoMartini().getSku(),
                        d.getProductoMartini().getNombre(),
                        d.getProductoMartini().getLineaMarca(),
                        d.getCantidadEstimada(),
                        d.getUnidad()))
                .toList();

        return new CotizacionResponse(
                c.getId(),
                c.getUsuarioId(),
                c.getReceta() != null ? c.getReceta().getId() : null,
                c.getReceta() != null ? c.getReceta().getTitulo() : null,
                c.getRutEmpresa(),
                c.getTelefonoContacto(),
                c.getFactorEscala(),
                c.getComentario(),
                c.getEstado(),
                c.getCreadoEn(),
                detallesDto);
    }
}