package com.mastermartini.ms_academia.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "progreso_recetas", uniqueConstraints = @UniqueConstraint(name = "uq_progreso_usuario_receta", columnNames = {
        "usuario_id", "receta_id" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgresoReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(name = "porcentaje_visto", nullable = false)
    @Builder.Default
    private Integer porcentajeVisto = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean completada = false;

    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.actualizadoEn = LocalDateTime.now();
    }
}