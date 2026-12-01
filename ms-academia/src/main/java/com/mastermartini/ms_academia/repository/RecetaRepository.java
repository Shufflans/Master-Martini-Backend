package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.EstadoReceta;
import com.mastermartini.ms_academia.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<Receta, Long> {
    List<Receta> findByEstadoOrderByCreadoEnDesc(EstadoReceta estado);

    List<Receta> findByCategoriaIdAndEstadoOrderByCreadoEnDesc(Long categoriaId, EstadoReceta estado);

    List<Receta> findByChefIdOrderByCreadoEnDesc(Long chefId);

    Optional<Receta> findFirstByEsDestacadaTrueAndEstadoOrderByActualizadoEnDesc(EstadoReceta estado);

    long countByCategoriaIdAndEstado(Long categoriaId, EstadoReceta estado);
}