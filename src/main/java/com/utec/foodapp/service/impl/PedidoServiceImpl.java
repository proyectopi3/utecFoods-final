package com.utec.foodapp.service.impl;

import com.utec.foodapp.model.EstadoPedido;
import com.utec.foodapp.model.Pedido;
import com.utec.foodapp.model.PedidoItem;
import com.utec.foodapp.model.Plato;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.repository.PedidoItemRepository;
import com.utec.foodapp.repository.PedidoRepository;
import com.utec.foodapp.repository.PlatoRepository;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private PedidoItemRepository pedidoItemRepository;
    
    @Autowired
    private PlatoRepository platoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public void crearPedido(Long platoId, String emailUsuario) throws Exception {
        // Buscar el Usuario por email
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new Exception("Usuario no encontrado con email: " + emailUsuario));
        
        // Buscar el Plato por platoId
        Plato plato = platoRepository.findById(platoId)
                .orElseThrow(() -> new Exception("Plato no encontrado con ID: " + platoId));
        
        // Verificar el stock
        if (plato.getStockDisponible() <= 0) {
            throw new Exception("Stock agotado");
        }
        
        // Restar 1 al stock
        plato.setStockDisponible(plato.getStockDisponible() - 1);
        platoRepository.save(plato);
        
        // Crear un nuevo Pedido
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setRestaurante(plato.getRestaurante()); // Vincular el restaurante del plato
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setFechaCreacion(LocalDateTime.now());
        pedidoRepository.save(pedido);
        
        // Crear un nuevo PedidoItem
        PedidoItem pedidoItem = new PedidoItem();
        pedidoItem.setPedido(pedido);
        pedidoItem.setPlato(plato);
        pedidoItem.setCantidad(1);
        pedidoItemRepository.save(pedidoItem);
    }
    
    @Override
    @Transactional
    public void confirmarPedido(Long pedidoId) throws Exception {
        // Buscar el pedido por ID
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new Exception("Pedido no encontrado con ID: " + pedidoId));
        
        // Cambiar el estado a CONFIRMADO
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        
        // Guardar el pedido actualizado
        pedidoRepository.save(pedido);
    }
    
    @Override
    @Transactional
    public void rechazarPedido(Long pedidoId) throws Exception {
        // Buscar el pedido por ID
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new Exception("Pedido no encontrado con ID: " + pedidoId));
        
        // Obtener los items del pedido
        List<PedidoItem> items = pedidoItemRepository.findByPedido(pedido);
        
        // Devolver el stock a cada plato
        for (PedidoItem item : items) {
            Plato plato = item.getPlato();
            plato.setStockDisponible(plato.getStockDisponible() + item.getCantidad());
            platoRepository.save(plato);
        }
        
        // Cambiar el estado a RECHAZADO o CANCELADO
        pedido.setEstado(EstadoPedido.CANCELADO);
        
        // Guardar el pedido actualizado
        pedidoRepository.save(pedido);
    }
}