package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.ProductoMartini;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoMartiniRepository extends JpaRepository<ProductoMartini, Long> {
    List<ProductoMartini> findByActivoTrueOrderByNombreAsc();
    Optional<ProductoMartini> findBySku(String sku);
    boolean existsBySku(String sku);
}