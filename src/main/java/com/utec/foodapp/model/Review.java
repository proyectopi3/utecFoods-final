package com.utec.foodapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int puntaje; // 1 a 5

    @Column(length = 500, nullable = false)
    private String comentario;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "restaurante_id", nullable = false)
    private Restaurante restaurante;

    // Nuevo: review asociada a un plato específico (menú del día/carta)
    @ManyToOne
    @JoinColumn(name = "plato_id")
    private Plato plato;

    // Nuevo: fecha de la reseña para calcular puntuación del día
    @Column
    private LocalDate fecha;
}