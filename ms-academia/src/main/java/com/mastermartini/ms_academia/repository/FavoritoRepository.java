package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    List<Favorito> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    Optional<Favorito> findByUsuarioIdAndRecetaId(Long usuarioId, Long recetaId);

    boolean existsByUsuarioIdAndRecetaId(Long usuarioId, Long recetaId);

    void deleteByUsuarioIdAndRecetaId(Long usuarioId, Long recetaId);
}