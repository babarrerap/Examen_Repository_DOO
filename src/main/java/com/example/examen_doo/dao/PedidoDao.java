package com.example.examen_doo.dao;

import com.example.examen_doo.model.Pedido;

import java.util.List;

// Contrato de acceso a datos de los pedidos. No sabe cómo ni dónde se guardan.
public interface PedidoDao {

    void agregar(Pedido pedido) throws PersistenciaException;

    List<Pedido> buscarTodos() throws PersistenciaException;

    // Actualiza los datos del pedido (no cambia el código ni el estado). Retorna true si el pedido existía
    boolean actualizar(Pedido pedido) throws PersistenciaException;

    // Retorna true si el pedido existía y fue eliminado
    boolean eliminar(String codigo) throws PersistenciaException;

    // Retorna true si el pedido existía y se actualizó su estado
    boolean actualizarEstado(String codigo, String estado) throws PersistenciaException;
}
