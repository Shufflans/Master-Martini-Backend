package com.mastermartini.ms_auth.repository;

import com.mastermartini.ms_auth.model.RefreshToken;
import com.mastermartini.ms_auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    List<RefreshToken> findAllByUsuarioAndRevocadoFalse(Usuario usuario);
}