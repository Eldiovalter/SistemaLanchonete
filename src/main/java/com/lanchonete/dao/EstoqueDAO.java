package com.lanchonete.dao;

import com.lanchonete.model.Estoque;
import com.lanchonete.model.Produto;
import com.lanchonete.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstoqueDAO {

    public void salvar(Estoque e) {
        String sql = "INSERT INTO estoque (produto_id, quantidade_atual, quantidade_minima, unidade, preco_unitario, data_entrada, status, fornecedor, lote, data_validade) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, e.getProduto().getId());
            ps.setDouble(2, e.getQuantidadeAtual());
            ps.setDouble(3, e.getQuantidadeMinima());
            ps.setString(4, e.getUnidade());
            ps.setDouble(5, e.getPrecoUnitario());
            ps.setString(6, e.getStatus());
            ps.setString(7, e.getFornecedor());
            ps.setString(8, e.getLote());
            ps.setDate(9, e.getDataValidade() != null ? Date.valueOf(e.getDataValidade().toLocalDate()) : null);
            ps.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public List<Estoque> listar() {
        List<Estoque> lista = new ArrayList<>();
        String sql = "SELECT e.*, p.nome AS nome_produto, p.categoria FROM estoque e INNER JOIN produto p ON e.produto_id = p.id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Estoque e = new Estoque();
                Produto p = new Produto();
                p.setId(rs.getLong("produto_id"));
                p.setNome(rs.getString("nome_produto"));
                p.setCategoria(rs.getString("categoria"));

                e.setId(rs.getLong("id"));
                e.setProduto(p);
                e.setQuantidadeAtual(rs.getDouble("quantidade_atual"));
                e.setQuantidadeMinima(rs.getDouble("quantidade_minima"));
                e.setUnidade(rs.getString("unidade"));
                e.setPrecoUnitario(rs.getDouble("preco_unitario"));
                e.setStatus(rs.getString("status"));
                e.setFornecedor(rs.getString("fornecedor"));
                e.setLote(rs.getString("lote"));

                lista.add(e);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    public void excluir(Long id) {
        String sql = "DELETE FROM estoque WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public boolean verificarDisponibilidade(Long id) {
        return false;
    }
}
