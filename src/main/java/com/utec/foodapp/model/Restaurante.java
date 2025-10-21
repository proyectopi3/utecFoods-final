package com.utec.foodapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "restaurantes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;
    
    @Column
    private String direccion;
    
    @Column(name = "horario_atencion")
    private String horarioAtencion;
    
    @Column
    private Double latitud;
    
    @Column
    private Double longitud;

    @OneToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private Usuario admin;
    
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<Review> reviews;
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<Plato> platos;
}