package com.mastermartini.ms_academia.service;

import com.mastermartini.ms_academia.dto.ProductoMartiniRequest;
import com.mastermartini.ms_academia.dto.ProductoMartiniResponse;
import com.mastermartini.ms_academia.exception.BusinessException;
import com.mastermartini.ms_academia.model.ProductoMartini;
import com.mastermartini.ms_academia.repository.ProductoMartiniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoMartiniService {

    private final ProductoMartiniRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ProductoMartiniResponse> listarActivos() {
        return productoRepository.findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductoMartiniResponse crear(ProductoMartiniRequest request) {
        String skuLimpio = request.sku().trim().toUpperCase();
        if (productoRepository.existsBySku(skuLimpio)) {
            throw new BusinessException("Ya existe un producto con el SKU " + skuLimpio);
        }
        ProductoMartini producto = ProductoMartini.builder()
                .sku(skuLimpio)
                .nombre(request.nombre().trim())
                .lineaMarca(request.lineaMarca())
                .formatoVenta(request.formatoVenta())
                .fichaTecnicaUrl(request.fichaTecnicaUrl())
                .activo(true)
                .build();
        return toResponse(productoRepository.save(producto));
    }

    private ProductoMartiniResponse toResponse(ProductoMartini p) {
        return new ProductoMartiniResponse(
                p.getId(), p.getSku(), p.getNombre(), p.getLineaMarca(),
                p.getFormatoVenta(), p.getFichaTecnicaUrl(), p.getActivo());
    }
}