package com.example.examen_doo.dao;

import com.example.examen_doo.model.Cliente;
import com.example.examen_doo.model.Cupcake;
import com.example.examen_doo.model.Pedido;
import com.example.examen_doo.model.Torta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoDao {

    private final ConexionBD conexionBD = new ConexionBD();

    // Guarda cliente, pedido y su detalle en una sola transacción
    public void agregar(Pedido pedido) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                guardarCliente(conexion, pedido.getCliente());
                guardarPedido(conexion, pedido);
                if (pedido instanceof Torta) {
                    guardarTorta(conexion, (Torta) pedido);
                } else if (pedido instanceof Cupcake) {
                    guardarCupcake(conexion, (Cupcake) pedido);
                } else {
                    throw new SQLException("Tipo de pedido no soportado: " + pedido.getTipo());
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public List<Pedido> buscarTodos() throws SQLException {
        String sql = "SELECT p.codigo, p.sabor_base, p.observaciones, p.estado, p.cupon_descuento, "
                + "c.rut, c.nombre_completo, c.telefono, "
                + "t.porciones, t.relleno, t.decoracion_personalizada, "
                + "k.unidades, k.cobertura, k.con_relleno "
                + "FROM pedido p "
                + "JOIN cliente c ON c.rut = p.rut_cliente "
                + "LEFT JOIN torta t ON t.codigo = p.codigo "
                + "LEFT JOIN cupcake k ON k.codigo = p.codigo "
                + "ORDER BY p.codigo";

        List<Pedido> pedidos = new ArrayList<>();
        Map<String, Cliente> clientes = new HashMap<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet fila = sentencia.executeQuery()) {
            while (fila.next()) {
                String codigo = fila.getString("codigo");
                try {
                    pedidos.add(leerPedido(fila, clientes));
                } catch (IllegalArgumentException e) {
                    throw new SQLException("Datos inválidos en el pedido " + codigo + ": " + e.getMessage(), e);
                }
            }
        }
        return pedidos;
    }

    // Retorna true si el pedido existía y fue eliminado
    public boolean eliminar(String codigo) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                borrar(conexion, "DELETE FROM torta WHERE codigo = ?", codigo);
                borrar(conexion, "DELETE FROM cupcake WHERE codigo = ?", codigo);
                int filas = borrar(conexion, "DELETE FROM pedido WHERE codigo = ?", codigo);
                conexion.commit();
                return filas > 0;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public boolean actualizarEstado(String codigo, String estado) throws SQLException {
        String sql = "UPDATE pedido SET estado = ? WHERE codigo = ?";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, estado);
            sentencia.setString(2, codigo);
            return sentencia.executeUpdate() > 0;
        }
    }

    private void guardarCliente(Connection conexion, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre_completo = ?, telefono = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getNombreCompleto());
            sentencia.setString(5, cliente.getTelefono());
            sentencia.executeUpdate();
        }
    }

    private void guardarPedido(Connection conexion, Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedido (codigo, sabor_base, observaciones, estado, cupon_descuento, rut_cliente) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, pedido.getCodigo());
            sentencia.setString(2, pedido.getSaborBase());
            sentencia.setString(3, pedido.getObservaciones());
            sentencia.setString(4, pedido.getEstado());
            sentencia.setBoolean(5, pedido.isCuponDescuento());
            sentencia.setString(6, pedido.getCliente().getRut());
            sentencia.executeUpdate();
        }
    }

    private void guardarTorta(Connection conexion, Torta torta) throws SQLException {
        String sql = "INSERT INTO torta (codigo, porciones, relleno, decoracion_personalizada) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, torta.getCodigo());
            sentencia.setInt(2, torta.getPorciones());
            sentencia.setString(3, torta.getRelleno());
            sentencia.setBoolean(4, torta.isDecoracionPersonalizada());
            sentencia.executeUpdate();
        }
    }

    private void guardarCupcake(Connection conexion, Cupcake cupcake) throws SQLException {
        String sql = "INSERT INTO cupcake (codigo, unidades, cobertura, con_relleno) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cupcake.getCodigo());
            sentencia.setInt(2, cupcake.getUnidades());
            sentencia.setString(3, cupcake.getCobertura());
            sentencia.setBoolean(4, cupcake.isConRelleno());
            sentencia.executeUpdate();
        }
    }

    private int borrar(Connection conexion, String sql, String codigo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            return sentencia.executeUpdate();
        }
    }

    // Convierte la fila actual en Torta o Cupcake (según qué tabla de detalle tenga datos)
    private Pedido leerPedido(ResultSet fila, Map<String, Cliente> clientes) throws SQLException {
        String rut = fila.getString("rut");
        Cliente cliente = clientes.get(rut);
        if (cliente == null) {
            cliente = new Cliente(rut, fila.getString("nombre_completo"), fila.getString("telefono"));
            clientes.put(rut, cliente);
        }

        String codigo = fila.getString("codigo");
        String saborBase = fila.getString("sabor_base");
        String observaciones = fila.getString("observaciones");

        Pedido pedido;
        int porciones = fila.getInt("porciones");
        if (!fila.wasNull()) {
            pedido = new Torta(codigo, saborBase, observaciones, cliente, porciones,
                    fila.getString("relleno"), fila.getBoolean("decoracion_personalizada"));
        } else {
            int unidades = fila.getInt("unidades");
            if (fila.wasNull()) {
                throw new SQLException("El pedido " + codigo + " no tiene datos de torta ni de cupcakes.");
            }
            pedido = new Cupcake(codigo, saborBase, observaciones, cliente, unidades,
                    fila.getString("cobertura"), fila.getBoolean("con_relleno"));
        }

        pedido.setEstado(fila.getString("estado"));
        pedido.setCuponDescuento(fila.getBoolean("cupon_descuento"));
        cliente.agregarPedido(pedido);
        return pedido;
    }
}

