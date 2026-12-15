package com.example.examen_doo.dao;

import com.example.examen_doo.model.Cliente;
import com.example.examen_doo.model.Cupcake;
import com.example.examen_doo.model.Pedido;
import com.example.examen_doo.model.Torta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoMySqlDao implements PedidoDao {

    private final ConexionBD conexionBD;

    public PedidoMySqlDao() {
        this(new ConexionBD());
    }

    public PedidoMySqlDao(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    // Guarda cliente, pedido y su detalle en una sola transacción
    @Override
    public void agregar(Pedido pedido) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = conexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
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
        } catch (SQLIntegrityConstraintViolationException e) {
            revertir(conexion);
            throw new PersistenciaException("Ya existe un pedido con el código " + pedido.getCodigo() + ".", e);
        } catch (SQLException e) {
            revertir(conexion);
            throw new PersistenciaException("No fue posible guardar el pedido.", e);
        } finally {
            conexionBD.cerrarConexion(conexion);
        }
    }

    // Actualiza cliente, pedido y detalle en una sola transacción. No modifica el código ni el estado.
    @Override
    public boolean actualizar(Pedido pedido) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = conexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            guardarCliente(conexion, pedido.getCliente());
            if (actualizarPedido(conexion, pedido) == 0) {
                conexion.rollback();
                return false;
            }
            if (pedido instanceof Torta) {
                actualizarTorta(conexion, (Torta) pedido);
            } else if (pedido instanceof Cupcake) {
                actualizarCupcake(conexion, (Cupcake) pedido);
            } else {
                throw new SQLException("Tipo de pedido no soportado: " + pedido.getTipo());
            }
            conexion.commit();
            return true;
        } catch (SQLException e) {
            revertir(conexion);
            throw new PersistenciaException("No fue posible actualizar el pedido.", e);
        } finally {
            conexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public List<Pedido> buscarTodos() throws PersistenciaException {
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
        Connection conexion = null;
        try {
            conexion = conexionBD.obtenerConexion();
            try (PreparedStatement sentencia = conexion.prepareStatement(sql);
                 ResultSet fila = sentencia.executeQuery()) {
                while (fila.next()) {
                    String codigo = fila.getString("codigo");
                    try {
                        pedidos.add(leerPedido(fila, clientes));
                    } catch (IllegalArgumentException e) {
                        throw new PersistenciaException(
                                "Datos inválidos en la base para el pedido " + codigo + ": " + e.getMessage(), e);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar los pedidos.", e);
        } finally {
            conexionBD.cerrarConexion(conexion);
        }
        return pedidos;
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = conexionBD.obtenerConexion();
            conexion.setAutoCommit(false);
            borrar(conexion, "DELETE FROM torta WHERE codigo = ?", codigo);
            borrar(conexion, "DELETE FROM cupcake WHERE codigo = ?", codigo);
            int filas = borrar(conexion, "DELETE FROM pedido WHERE codigo = ?", codigo);
            conexion.commit();
            return filas > 0;
        } catch (SQLException e) {
            revertir(conexion);
            throw new PersistenciaException("No fue posible eliminar el pedido.", e);
        } finally {
            conexionBD.cerrarConexion(conexion);
        }
    }

    @Override
    public boolean actualizarEstado(String codigo, String estado) throws PersistenciaException {
        String sql = "UPDATE pedido SET estado = ? WHERE codigo = ?";
        Connection conexion = null;
        try {
            conexion = conexionBD.obtenerConexion();
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estado);
                sentencia.setString(2, codigo);
                return sentencia.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el estado.", e);
        } finally {
            conexionBD.cerrarConexion(conexion);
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
            verificarUnaFila(sentencia.executeUpdate(), "el pedido");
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
            verificarUnaFila(sentencia.executeUpdate(), "los datos de la torta");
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
            verificarUnaFila(sentencia.executeUpdate(), "los datos de los cupcakes");
        }
    }

    private int actualizarPedido(Connection conexion, Pedido pedido) throws SQLException {
        String sql = "UPDATE pedido SET sabor_base = ?, observaciones = ?, cupon_descuento = ?, rut_cliente = ? "
                + "WHERE codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, pedido.getSaborBase());
            sentencia.setString(2, pedido.getObservaciones());
            sentencia.setBoolean(3, pedido.isCuponDescuento());
            sentencia.setString(4, pedido.getCliente().getRut());
            sentencia.setString(5, pedido.getCodigo());
            return sentencia.executeUpdate();
        }
    }

    private void actualizarTorta(Connection conexion, Torta torta) throws SQLException {
        String sql = "UPDATE torta SET porciones = ?, relleno = ?, decoracion_personalizada = ? WHERE codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, torta.getPorciones());
            sentencia.setString(2, torta.getRelleno());
            sentencia.setBoolean(3, torta.isDecoracionPersonalizada());
            sentencia.setString(4, torta.getCodigo());
            verificarUnaFila(sentencia.executeUpdate(), "los datos de la torta");
        }
    }

    private void actualizarCupcake(Connection conexion, Cupcake cupcake) throws SQLException {
        String sql = "UPDATE cupcake SET unidades = ?, cobertura = ?, con_relleno = ? WHERE codigo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, cupcake.getUnidades());
            sentencia.setString(2, cupcake.getCobertura());
            sentencia.setBoolean(3, cupcake.isConRelleno());
            sentencia.setString(4, cupcake.getCodigo());
            verificarUnaFila(sentencia.executeUpdate(), "los datos de los cupcakes");
        }
    }

    private int borrar(Connection conexion, String sql, String codigo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            return sentencia.executeUpdate();
        }
    }

    // Una inserción debe afectar exactamente una fila
    private void verificarUnaFila(int filas, String que) throws SQLException {
        if (filas != 1) {
            throw new SQLException("No se pudo guardar " + que + " (filas afectadas: " + filas + ").");
        }
    }

    private void revertir(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }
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
