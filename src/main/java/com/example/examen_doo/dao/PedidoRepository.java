package com.example.examen_doo.dao;

import com.example.examen_doo.model.Pedido;

import java.util.List;

// Único punto de acceso a los datos para los controladores.
// Trabaja con la interfaz PedidoDao, sin saber cuál implementación recibe.
public class PedidoRepository {

    private final PedidoDao pedidoDao;

    public PedidoRepository(PedidoDao pedidoDao) {
        this.pedidoDao = pedidoDao;
    }

    public void agregar(Pedido pedido) throws PersistenciaException {
        pedidoDao.agregar(pedido);
    }

    public List<Pedido> buscarTodos() throws PersistenciaException {
        return pedidoDao.buscarTodos();
    }

    public boolean actualizar(Pedido pedido) throws PersistenciaException {
        return pedidoDao.actualizar(pedido);
    }

    public boolean eliminar(String codigo) throws PersistenciaException {
        return pedidoDao.eliminar(codigo);
    }

    public boolean actualizarEstado(String codigo, String estado) throws PersistenciaException {
        return pedidoDao.actualizarEstado(codigo, estado);
    }
}
