package com.utec.foodapp.repository;

import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.TipoRestaurante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {
    Optional<Restaurante> findByAdmin(Usuario admin);
    java.util.List<Restaurante> findByNombreContainingIgnoreCase(String nombre);
    java.util.List<Restaurante> findByNombreContainingIgnoreCaseOrNombreContainingIgnoreCase(String nombre1, String nombre2);
    Optional<Restaurante> findByNombreIgnoreCase(String nombre);
    java.util.List<Restaurante> findByTipo(TipoRestaurante tipo);
}