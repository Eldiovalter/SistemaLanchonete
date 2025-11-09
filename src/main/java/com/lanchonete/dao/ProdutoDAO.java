package com.lanchonete.dao;

import com.lanchonete.model.Produto;
import com.lanchonete.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public void salvar(Produto produto) {
        String sql = "INSERT INTO produto (nome, descricao, categoria, tipo, tamanho, preco, precoBase, imagem, ativo, marca, volume, temperatura, alcoolica, gaseificada, diet) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produto.getNome());
            ps.setString(2, produto.getDescricao());
            ps.setString(3, produto.getCategoria());
            ps.setString(4, produto.getTipo());
            ps.setString(5, produto.getTamanho());
            ps.setDouble(6, produto.getPreco());
            ps.setDouble(7, produto.getPrecoBase());
            ps.setString(8, produto.getImagem());
            ps.setBoolean(9, produto.isAtivo());
            ps.setString(10, produto.getMarca());
            ps.setString(11, produto.getVolume());
            ps.setString(12, produto.getTemperatura());
            ps.setBoolean(13, produto.isAlcoolica());
            ps.setBoolean(14, produto.isGaseificada());
            ps.setBoolean(15, produto.isDiet());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                produto.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produto";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Produto p = new Produto();
                p.setId(rs.getLong("id"));
                p.setNome(rs.getString("nome"));
                p.setDescricao(rs.getString("descricao"));
                p.setCategoria(rs.getString("categoria"));
                p.setTipo(rs.getString("tipo"));
                p.setTamanho(rs.getString("tamanho"));
                p.setPreco(rs.getDouble("preco"));
                p.setPrecoBase(rs.getDouble("precoBase"));
                p.setImagem(rs.getString("imagem"));
                p.setAtivo(rs.getBoolean("ativo"));
                p.setMarca(rs.getString("marca"));
                p.setVolume(rs.getString("volume"));
                p.setTemperatura(rs.getString("temperatura"));
                p.setAlcoolica(rs.getBoolean("alcoolica"));
                p.setGaseificada(rs.getBoolean("gaseificada"));
                p.setDiet(rs.getBoolean("diet"));
                lista.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void atualizar(Produto produto) {
        String sql = "UPDATE produto SET nome=?, descricao=?, categoria=?, tipo=?, tamanho=?, preco=?, precoBase=?, imagem=?, ativo=?, marca=?, volume=?, temperatura=?, alcoolica=?, gaseificada=?, diet=? WHERE id=?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produto.getNome());
            ps.setString(2, produto.getDescricao());
            ps.setString(3, produto.getCategoria());
            ps.setString(4, produto.getTipo());
            ps.setString(5, produto.getTamanho());
            ps.setDouble(6, produto.getPreco());
            ps.setDouble(7, produto.getPrecoBase());
            ps.setString(8, produto.getImagem());
            ps.setBoolean(9, produto.isAtivo());
            ps.setString(10, produto.getMarca());
            ps.setString(11, produto.getVolume());
            ps.setString(12, produto.getTemperatura());
            ps.setBoolean(13, produto.isAlcoolica());
            ps.setBoolean(14, produto.isGaseificada());
            ps.setBoolean(15, produto.isDiet());
            ps.setLong(16, produto.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluir(Long id) {
        String sql = "DELETE FROM produto WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Produto> buscarPorCategoria(String bebida) {
        return List.of();
    }

    public List<Produto> buscarPorCategoriaETipo(String bebida, String filtro) {
        return List.of();
    }
}
