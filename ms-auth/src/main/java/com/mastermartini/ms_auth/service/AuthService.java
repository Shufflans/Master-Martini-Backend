package com.mastermartini.ms_auth.service;

import com.mastermartini.ms_auth.dto.AuthResponse;
import com.mastermartini.ms_auth.dto.LoginRequest;
import com.mastermartini.ms_auth.dto.RegisterRequest;
import com.mastermartini.ms_auth.dto.UsuarioResponse;
import com.mastermartini.ms_auth.model.RefreshToken;
import com.mastermartini.ms_auth.model.Rol;
import com.mastermartini.ms_auth.model.Usuario;
import com.mastermartini.ms_auth.repository.RefreshTokenRepository;
import com.mastermartini.ms_auth.repository.RolRepository;
import com.mastermartini.ms_auth.repository.UsuarioRepository;
import com.mastermartini.ms_auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int REFRESH_TOKEN_DIAS = 30;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String correo = request.getCorreo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "Rol ROLE_CLIENTE no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre().trim());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(request.getContrasena()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRutEmpresa(request.getRutEmpresa());
        usuario.setFotoUrl(request.getFotoUrl());
        usuario.setRol(rolCliente);

        usuarioRepository.save(usuario);

        return generarRespuestaAuth(usuario);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String correo = request.getCorreo().trim().toLowerCase();

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, request.getContrasena()));

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        return generarRespuestaAuth(usuario);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido"));

        if (Boolean.TRUE.equals(refreshToken.getRevocado())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El refresh token fue revocado");
        }

        if (refreshToken.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            refreshToken.setRevocado(true);
            refreshTokenRepository.save(refreshToken);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El refresh token ha expirado");
        }

        Usuario usuario = refreshToken.getUsuario();
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta cuenta se encuentra desactivada");
        }

        String nuevoAccessToken = jwtUtil.generarToken(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getRol().getNombre());

        return AuthResponse.builder()
                .accessToken(nuevoAccessToken)
                .refreshToken(refreshToken.getToken())
                .usuario(mapearUsuario(usuario))
                .build();
    }

    @Transactional
    public void logout(String refreshTokenStr) {
        refreshTokenRepository.findByToken(refreshTokenStr).ifPresent(token -> {
            token.setRevocado(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        return mapearUsuario(usuario);
    }

    private AuthResponse generarRespuestaAuth(Usuario usuario) {
        String accessToken = jwtUtil.generarToken(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getRol().getNombre());
        String refreshToken = crearRefreshToken(usuario);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .usuario(mapearUsuario(usuario))
                .build();
    }

    private String crearRefreshToken(Usuario usuario) {
        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID().toString());
        rt.setUsuario(usuario);
        rt.setFechaExpiracion(LocalDateTime.now().plusDays(REFRESH_TOKEN_DIAS));
        rt.setRevocado(false);

        refreshTokenRepository.save(rt);
        return rt.getToken();
    }

    private UsuarioResponse mapearUsuario(Usuario usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .correo(usuario.getCorreo())
                .telefono(usuario.getTelefono())
                .rutEmpresa(usuario.getRutEmpresa())
                .fotoUrl(usuario.getFotoUrl())
                .rol(usuario.getRol().getNombre())
                .build();
    }
}