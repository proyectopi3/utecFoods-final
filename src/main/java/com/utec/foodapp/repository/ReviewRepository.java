package com.utec.foodapp.repository;

import com.utec.foodapp.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRestauranteId(Long restauranteId);

    // Nuevos métodos para puntuación diaria y por plato
    List<Review> findByRestauranteIdAndFecha(Long restauranteId, LocalDate fecha);
    List<Review> findByPlatoId(Long platoId);
    List<Review> findByPlatoIdAndFecha(Long platoId, LocalDate fecha);
}