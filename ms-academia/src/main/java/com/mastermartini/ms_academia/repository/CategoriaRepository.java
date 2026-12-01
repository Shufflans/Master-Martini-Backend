package com.mastermartini.ms_academia.repository;

import com.mastermartini.ms_academia.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByActivaTrueOrderByOrdenAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}