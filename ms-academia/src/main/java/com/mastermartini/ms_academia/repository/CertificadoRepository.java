package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.Certificado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {
    List<Certificado> findByUsuarioIdOrderByFechaEmisionDesc(Long usuarioId);

    Optional<Certificado> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);

    Optional<Certificado> findByCodigoVerificacion(String codigoVerificacion);

    boolean existsByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);
}