package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.RecetaResponse;
import com.mastermartini.ms_academia.security.UsuarioAutenticado;
import com.mastermartini.ms_academia.service.FavoritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecetaResponse>>> misFavoritos(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ApiResponse.<List<RecetaResponse>>builder()
                .success(true)
                .message("Favoritos obtenidos")
                .data(favoritoService.listarMisFavoritos(usuario.usuarioId()))
                .build());
    }

    @PostMapping("/{recetaId}")
    public ResponseEntity<ApiResponse<Object>> toggle(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long recetaId) {
        boolean guardado = favoritoService.toggleFavorito(usuario.usuarioId(), recetaId);
        return ResponseEntity.ok(ApiResponse.<Object>builder()
                .success(true)
                .message(guardado ? "Receta agregada a favoritos" : "Receta quitada de favoritos")
                .data(Map.of("favorito", guardado))
                .build());
    }
}