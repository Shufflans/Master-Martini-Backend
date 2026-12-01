package com.mastermartini.ms_academia.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "productos_martini")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoMartini {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "linea_marca", length = 80)
    private String lineaMarca;

    @Column(name = "formato_venta", length = 80)
    private String formatoVenta;

    @Column(name = "ficha_tecnica_url", columnDefinition = "TEXT")
    private String fichaTecnicaUrl;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;
}