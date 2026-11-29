package com.mastermartini.ms_auth.controller;

import com.mastermartini.ms_auth.dto.ApiResponse;
import com.mastermartini.ms_auth.dto.AuthResponse;
import com.mastermartini.ms_auth.dto.LoginRequest;
import com.mastermartini.ms_auth.dto.RefreshTokenRequest;
import com.mastermartini.ms_auth.dto.RegisterRequest;
import com.mastermartini.ms_auth.dto.UsuarioResponse;
import com.mastermartini.ms_auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("POST /api/auth/register - correo: {}", request.getCorreo());

        AuthResponse respuesta = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("Usuario registrado exitosamente")
                        .data(respuesta)
                        .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login - correo: {}", request.getCorreo());

        AuthResponse respuesta = authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("Inicio de sesión exitoso")
                        .data(respuesta)
                        .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("POST /api/auth/refresh");

        AuthResponse respuesta = authService.refresh(request.getRefreshToken());

        return ResponseEntity.ok(
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("Token renovado exitosamente")
                        .data(respuesta)
                        .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("POST /api/auth/logout");

        authService.logout(request.getRefreshToken());

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Sesión cerrada exitosamente")
                        .build());
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UsuarioResponse>> obtenerPerfil(Authentication authentication) {
        String correo = authentication.getName();
        log.info("GET /api/auth/me - correo: {}", correo);

        UsuarioResponse perfil = authService.obtenerPerfil(correo);

        return ResponseEntity.ok(
                ApiResponse.<UsuarioResponse>builder()
                        .success(true)
                        .message("Perfil obtenido exitosamente")
                        .data(perfil)
                        .build());
    }
}