package com.mastermartini.ms_academia.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cotizacion_detalles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CotizacionDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cotizacion_id", nullable = false)
    private Cotizacion cotizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_martini_id", nullable = false)
    private ProductoMartini productoMartini;

    @Column(name = "cantidad_estimada", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadEstimada;

    @Column(nullable = false, length = 20)
    private String unidad;
}