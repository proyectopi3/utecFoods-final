package com.utec.foodapp.repository;

import com.utec.foodapp.model.Plato;
import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.model.CategoriaPlato;
import com.utec.foodapp.model.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlatoRepository extends JpaRepository<Plato, Long> {
    List<Plato> findByRestaurante(Restaurante restaurante);
    List<Plato> findByRestauranteId(Long restauranteId);
    List<Plato> findByRestauranteIdAndCategoria(Long restauranteId, CategoriaPlato categoria);
    List<Plato> findByRestauranteIdAndMenuSemanalTrue(Long restauranteId);
    List<Plato> findByRestauranteIdAndMenuSemanalTrueAndDiaSemana(Long restauranteId, DiaSemana diaSemana);
}