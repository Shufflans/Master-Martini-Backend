package com.mastermartini.ms_auth.config;

import com.mastermartini.ms_auth.model.Rol;
import com.mastermartini.ms_auth.model.Usuario;
import com.mastermartini.ms_auth.repository.RolRepository;
import com.mastermartini.ms_auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email}")
    private String adminEmail;

    @Value("${app.seed.admin-password}")
    private String adminPassword;

    @Value("${app.seed.chef-email}")
    private String chefEmail;

    @Value("${app.seed.chef-password}")
    private String chefPassword;

    @Override
    public void run(String... args) {
        crearUsuarioInicial(
                adminEmail,
                adminPassword,
                "Administrador Master Martini",
                "ROLE_ADMIN");

        crearUsuarioInicial(
                chefEmail,
                chefPassword,
                "Chef Oficial Martini",
                "ROLE_CHEF");
    }

    private void crearUsuarioInicial(String correo, String passwordPlana, String nombre, String nombreRol) {
        String correoNormalizado = correo.trim().toLowerCase();

        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            return;
        }

        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("No se encontró el rol en BD: " + nombreRol));

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correoNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(passwordPlana));
        usuario.setRol(rol);

        usuarioRepository.save(usuario);
        log.info(">>> Usuario inicial creado [{}]: {}", nombreRol, correoNormalizado);
    }
}