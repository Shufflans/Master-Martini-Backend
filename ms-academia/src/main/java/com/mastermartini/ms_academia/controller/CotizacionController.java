package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.CotizacionRequest;
import com.mastermartini.ms_academia.dto.CotizacionResponse;
import com.mastermartini.ms_academia.model.EstadoCotizacion;
import com.mastermartini.ms_academia.security.UsuarioAutenticado;
import com.mastermartini.ms_academia.service.CotizacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
@RequiredArgsConstructor
public class CotizacionController {

    private final CotizacionService cotizacionService;

    @PostMapping
    public ResponseEntity<ApiResponse<CotizacionResponse>> crear(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody CotizacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<CotizacionResponse>builder()
                .success(true)
                .message("Solicitud de cotización enviada")
                .data(cotizacionService.crearDesdeReceta(usuario.usuarioId(), request))
                .build());
    }

    @GetMapping("/mias")
    public ResponseEntity<ApiResponse<List<CotizacionResponse>>> misCotizaciones(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ApiResponse.<List<CotizacionResponse>>builder()
                .success(true)
                .message("Mis cotizaciones obtenidas")
                .data(cotizacionService.listarMisCotizaciones(usuario.usuarioId()))
                .build());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CotizacionResponse>>> listarTodas() {
        return ResponseEntity.ok(ApiResponse.<List<CotizacionResponse>>builder()
                .success(true)
                .message("Todas las cotizaciones")
                .data(cotizacionService.listarTodas())
                .build());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CotizacionResponse>> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCotizacion estado) {
        return ResponseEntity.ok(ApiResponse.<CotizacionResponse>builder()
                .success(true)
                .message("Estado de cotización actualizado")
                .data(cotizacionService.actualizarEstado(id, estado))
                .build());
    }
}