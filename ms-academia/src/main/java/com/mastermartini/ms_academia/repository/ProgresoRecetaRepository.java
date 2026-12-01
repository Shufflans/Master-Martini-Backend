package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.EstadoReceta;
import com.mastermartini.ms_academia.model.ProgresoReceta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgresoRecetaRepository extends JpaRepository<ProgresoReceta, Long> {
    Optional<ProgresoReceta> findByUsuarioIdAndRecetaId(Long usuarioId, Long recetaId);

    List<ProgresoReceta> findByUsuarioId(Long usuarioId);

    long countByUsuarioIdAndCompletadaTrue(Long usuarioId);

    long countByUsuarioIdAndRecetaCategoriaIdAndRecetaEstadoAndCompletadaTrue(
            Long usuarioId, Long categoriaId, EstadoReceta estado);
}