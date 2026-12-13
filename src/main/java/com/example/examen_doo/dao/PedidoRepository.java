package com.example.examen_doo.dao;

import com.example.examen_doo.model.Pedido;

import java.sql.SQLException;
import java.util.List;

public class PedidoRepository {

    private final PedidoDao pedidoDao = new PedidoDao();

    public void agregar(Pedido pedido) throws SQLException {
        pedidoDao.agregar(pedido);
    }

    public List<Pedido> buscarTodos() throws SQLException {
        return pedidoDao.buscarTodos();
    }

    public boolean eliminar(String codigo) throws SQLException {
        return pedidoDao.eliminar(codigo);
    }

    public boolean actualizarEstado(String codigo, String estado) throws SQLException {
        return pedidoDao.actualizarEstado(codigo, estado);
    }
}
