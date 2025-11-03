package com.utec.foodapp.repository;

import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.PedidoItem;
import com.utec.foodapp.model.Plato;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {
    List<PedidoItem> findByPedido(Pedido pedido);
    List<PedidoItem> findByPlatoAndPedido_UsuarioAndPedido_Estado(Plato plato, Usuario usuario, EstadoPedido estado);
}