package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.Cotizacion;
import com.mastermartini.ms_academia.model.EstadoCotizacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
    List<Cotizacion> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    List<Cotizacion> findAllByOrderByCreadoEnDesc();

    List<Cotizacion> findByEstadoOrderByCreadoEnDesc(EstadoCotizacion estado);
}