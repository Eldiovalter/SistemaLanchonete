package com.lanchonete.controller;

import com.lanchonete.util.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HistoricoController {
    @FXML private ListView<String> historicoList;

    public void initialize() { carregarHistorico(); }

    private void carregarHistorico() {
        historicoList.getItems().clear();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT p.id, p.total, p.status, p.created_at, u.username FROM pedidos p LEFT JOIN usuarios u ON p.usuario_id = u.id ORDER BY p.created_at DESC")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                historicoList.getItems().add("#"+rs.getInt("id")+" - R$ "+String.format("%.2f", rs.getDouble("total"))+" - "+rs.getString("status")+" - "+rs.getString("username")+" - "+rs.getString("created_at"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}