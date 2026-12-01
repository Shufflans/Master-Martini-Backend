package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import com.mastermartini.ms_academia.dto.CertificadoRequest;
import com.mastermartini.ms_academia.dto.CertificadoResponse;
import com.mastermartini.ms_academia.security.UsuarioAutenticado;
import com.mastermartini.ms_academia.service.CertificadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificados")
@RequiredArgsConstructor
public class CertificadoController {

    private final CertificadoService certificadoService;

    @PostMapping
    public ResponseEntity<ApiResponse<CertificadoResponse>> emitir(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody CertificadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<CertificadoResponse>builder()
                .success(true)
                .message("Certificado emitido exitosamente")
                .data(certificadoService.emitir(usuario.usuarioId(), request))
                .build());
    }

    @GetMapping("/mios")
    public ResponseEntity<ApiResponse<List<CertificadoResponse>>> misCertificados(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(ApiResponse.<List<CertificadoResponse>>builder()
                .success(true)
                .message("Certificados obtenidos")
                .data(certificadoService.listarMisCertificados(usuario.usuarioId()))
                .build());
    }

    @GetMapping("/verificar/{codigo}")
    public ResponseEntity<ApiResponse<CertificadoResponse>> verificar(@PathVariable String codigo) {
        return ResponseEntity.ok(ApiResponse.<CertificadoResponse>builder()
                .success(true)
                .message("Certificado auténtico")
                .data(certificadoService.verificarPorCodigo(codigo))
                .build());
    }
}