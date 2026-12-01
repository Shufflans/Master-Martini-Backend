package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.ProductoMartiniRequest;
import com.mastermartini.ms_academia.dto.ProductoMartiniResponse;
import com.mastermartini.ms_academia.service.ProductoMartiniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoMartiniController {

    private final ProductoMartiniService productoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoMartiniResponse>>> listar() {
        return ResponseEntity.ok(ApiResponse.<List<ProductoMartiniResponse>>builder()
                .success(true)
                .message("Productos Master Martini obtenidos")
                .data(productoService.listarActivos())
                .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductoMartiniResponse>> crear(
            @Valid @RequestBody ProductoMartiniRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<ProductoMartiniResponse>builder()
                .success(true)
                .message("Producto creado")
                .data(productoService.crear(request))
                .build());
    }
}