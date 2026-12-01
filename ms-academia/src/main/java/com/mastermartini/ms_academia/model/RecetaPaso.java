package com.mastermartini.ms_academia.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "receta_pasos", uniqueConstraints = @UniqueConstraint(name = "uq_receta_numero_paso", columnNames = {
        "receta_id", "numero_paso" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecetaPaso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(name = "numero_paso", nullable = false)
    private Integer numeroPaso;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String instruccion;

    @Column(name = "tiempo_estimado_min")
    private Integer tiempoEstimadoMin;
}