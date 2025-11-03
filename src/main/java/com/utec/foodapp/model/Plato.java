package com.utec.foodapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "platos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;
    
    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private double precio;

    @Column(name = "stock_disponible", nullable = false)
    private int stockDisponible;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria")
    private CategoriaPlato categoria;

    // Indica si el plato pertenece al menú semanal
    @Column(name = "menu_semanal")
    private Boolean menuSemanal = false;

    // Día del menú semanal (si aplica)
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana")
    private DiaSemana diaSemana;

    @ManyToOne
    @JoinColumn(name = "restaurante_id", nullable = false)
    private Restaurante restaurante;
}