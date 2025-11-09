package com.lanchonete.controller;

import com.lanchonete.util.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReservasController {
    @FXML private TextField nomeField;
    @FXML private Spinner<Integer> mesaSpinner;
    @FXML private Spinner<Integer> qtdSpinner;
    @FXML private ListView<String> reservasList;

    public void initialize() {
        mesaSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
        qtdSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        carregarReservas();
    }

    @FXML protected void salvarReserva() {
        String nome = nomeField.getText().trim();
        int mesa = mesaSpinner.getValue();
        int qtd = qtdSpinner.getValue();
        if (nome.isEmpty()) { new Alert(Alert.AlertType.WARNING, "Informe nome").showAndWait(); return; }
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO reservations(nome_cliente, mesa_num, quantidade) VALUES(?,?,?)")) {
            ps.setString(1, nome); ps.setInt(2, mesa); ps.setInt(3, qtd); ps.executeUpdate();
            new Alert(Alert.AlertType.INFORMATION, "Reserva criada").showAndWait();
            carregarReservas();
        } catch (Exception e) { e.printStackTrace(); new Alert(Alert.AlertType.ERROR, "Erro ao salvar").showAndWait(); }
    }

    private void carregarReservas() {
        reservasList.getItems().clear();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, nome_cliente, mesa_num, quantidade, created_at FROM reservations ORDER BY created_at DESC")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                reservasList.getItems().add("#"+rs.getInt("id")+" - "+rs.getString("nome_cliente")+" - Mesa: "+rs.getInt("mesa_num")+" - "+rs.getInt("quantidade")+" - "+rs.getString("created_at"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}