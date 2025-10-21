package com.utec.foodapp.repository;

import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuario(Usuario usuario);
    List<Pedido> findByRestauranteIdOrderByFechaCreacionAsc(Long restauranteId);
}