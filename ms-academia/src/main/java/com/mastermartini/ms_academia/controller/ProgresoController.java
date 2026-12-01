package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.ProgresoRequest;
import com.mastermartini.ms_academia.dto.ProgresoResponse;
import com.mastermartini.ms_academia.security.UsuarioAutenticado;
import com.mastermartini.ms_academia.service.ProgresoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progreso")
@RequiredArgsConstructor
public class ProgresoController {

    private final ProgresoService progresoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProgresoResponse>>> miProgreso(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ApiResponse.<List<ProgresoResponse>>builder()
                .success(true)
                .message("Progreso obtenido")
                .data(progresoService.listarMiProgreso(usuario.usuarioId()))
                .build());
    }

    @PostMapping("/{recetaId}")
    public ResponseEntity<ApiResponse<ProgresoResponse>> actualizar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long recetaId,
            @Valid @RequestBody ProgresoRequest request) {
        return ResponseEntity.ok(ApiResponse.<ProgresoResponse>builder()
                .success(true)
                .message("Progreso registrado")
                .data(progresoService.actualizarProgreso(usuario.usuarioId(), recetaId, request))
                .build());
    }
}