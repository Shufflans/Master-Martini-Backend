package com.mastermartini.ms_academia.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "receta_ingredientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecetaIngrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_martini_id")
    private ProductoMartini productoMartini;

    @Column(name = "nombre_ingrediente", nullable = false, length = 150)
    private String nombreIngrediente;

    @Column(precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(length = 20)
    private String unidad;

    @Column(name = "es_escalable", nullable = false)
    @Builder.Default
    private Boolean esEscalable = true;

    @Column(nullable = false)
    @Builder.Default
    private Integer orden = 1;
}