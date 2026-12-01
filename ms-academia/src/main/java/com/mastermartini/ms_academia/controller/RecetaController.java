package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.RecetaRequest;
import com.mastermartini.ms_academia.dto.RecetaResponse;
import com.mastermartini.ms_academia.model.EstadoReceta;
import com.mastermartini.ms_academia.security.UsuarioAutenticado;
import com.mastermartini.ms_academia.service.RecetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class RecetaController {

    private final RecetaService recetaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecetaResponse>>> listarPublicadas(
            @RequestParam(required = false) Long categoriaId) {
        return ResponseEntity.ok(ApiResponse.<List<RecetaResponse>>builder()
                .success(true)
                .message("Recetas obtenidas")
                .data(recetaService.listarPublicadas(categoriaId))
                .build());
    }

    @GetMapping("/destacada")
    public ResponseEntity<ApiResponse<RecetaResponse>> obtenerDestacada() {
        return ResponseEntity.ok(ApiResponse.<RecetaResponse>builder()
                .success(true)
                .message("Receta destacada")
                .data(recetaService.obtenerDestacada())
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecetaResponse>> obtenerDetalle(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "1") BigDecimal escala) {
        return ResponseEntity.ok(ApiResponse.<RecetaResponse>builder()
                .success(true)
                .message("Detalle de receta obtenido")
                .data(recetaService.obtenerDetalle(id, escala))
                .build());
    }

    @GetMapping("/mis-recetas")
    @PreAuthorize("hasAnyRole('CHEF', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<RecetaResponse>>> misRecetas(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ApiResponse.<List<RecetaResponse>>builder()
                .success(true)
                .message("Mis recetas obtenidas")
                .data(recetaService.listarPorChef(usuario.usuarioId()))
                .build());
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RecetaResponse>>> pendientesRevision() {
        return ResponseEntity.ok(ApiResponse.<List<RecetaResponse>>builder()
                .success(true)
                .message("Recetas en revisión")
                .data(recetaService.listarEnRevision())
                .build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CHEF', 'ADMIN')")
    public ResponseEntity<ApiResponse<RecetaResponse>> crear(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody RecetaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<RecetaResponse>builder()
                .success(true)
                .message("Receta enviada a revisión")
                .data(recetaService.crear(usuario.usuarioId(), request))
                .build());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RecetaResponse>> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoReceta estado) {
        return ResponseEntity.ok(ApiResponse.<RecetaResponse>builder()
                .success(true)
                .message("Estado de receta actualizado")
                .data(recetaService.cambiarEstado(id, estado))
                .build());
    }

    @PatchMapping("/{id}/destacar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RecetaResponse>> destacar(
            @PathVariable Long id,
            @RequestParam boolean destacada) {
        return ResponseEntity.ok(ApiResponse.<RecetaResponse>builder()
                .success(true)
                .message("Receta destacada actualizada")
                .data(recetaService.marcarDestacada(id, destacada))
                .build());
    }
}