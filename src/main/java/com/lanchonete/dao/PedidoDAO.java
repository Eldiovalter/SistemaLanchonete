package com.lanchonete.dao;

import com.lanchonete.model.Pedido;
import com.lanchonete.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public boolean salvar(Pedido pedido) {
        String sql = "INSERT INTO pedidos (cliente_nome, total, status, data_pedido) VALUES (?, ?, ?, NOW())";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pedido.getClienteNome());
            stmt.setDouble(2, pedido.getTotal());
            stmt.setString(3, pedido.getStatus());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        String sql = "UPDATE pedidos SET status = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Pedido> listarPendentes() {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE status = 'PENDENTE' ORDER BY data_pedido DESC";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pedidos.add(extrairPedido(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pedidos;
    }

    public List<Pedido> listarTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedidos ORDER BY data_pedido DESC";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pedidos.add(extrairPedido(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pedidos;
    }

    public Pedido buscarPorId(int id) {
        String sql = "SELECT * FROM pedidos WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairPedido(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Pedido extrairPedido(ResultSet rs) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setId((long) rs.getInt("id"));
        pedido.setClienteNome(rs.getString("cliente_nome"));
        pedido.setTotal(rs.getDouble("total"));
        pedido.setStatus(rs.getString("status"));

        Timestamp ts = rs.getTimestamp("data_pedido");
        if (ts != null) {
            pedido.setDataPedido(ts.toLocalDateTime());
        }

        return pedido;
    }
}
