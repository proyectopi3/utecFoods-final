package com.utec.foodapp.service;

/**
 * Servicio para la gestión de pedidos
 */
public interface PedidoService {
    
    /**
     * Crea un nuevo pedido para un plato específico y un usuario
     * 
     * @param platoId ID del plato a pedir
     * @param emailUsuario Email del usuario que realiza el pedido
     * @throws Exception Si ocurre algún error durante la creación del pedido
     */
    void crearPedido(Long platoId, String emailUsuario) throws Exception;
    
    /**
     * Confirma un pedido pendiente
     * 
     * @param pedidoId ID del pedido a confirmar
     * @throws Exception Si ocurre algún error durante la confirmación
     */
    void confirmarPedido(Long pedidoId) throws Exception;
    
    /**
     * Rechaza un pedido pendiente y devuelve el stock al plato
     * 
     * @param pedidoId ID del pedido a rechazar
     * @throws Exception Si ocurre algún error durante el rechazo
     */
    void rechazarPedido(Long pedidoId) throws Exception;
}