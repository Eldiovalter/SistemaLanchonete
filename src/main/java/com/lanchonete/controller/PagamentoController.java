package com.lanchonete.controller;

import com.lanchonete.model.Pedido;
import com.lanchonete.model.ItemPedido;
import com.lanchonete.util.DBUtil;
import com.lanchonete.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PagamentoController {

    // FXML Components
    @FXML private Label lblUsuario, lblTipoUsuario;
    @FXML private Label lblTotalPedidos, lblTotalPendente, lblTotalFinalizado;
    @FXML private TextField txtBuscar;

    // Tabela de Pedidos
    @FXML private TableView<Pedido> tabelaPedidos;
    @FXML private TableColumn<Pedido, Integer> colId;
    @FXML private TableColumn<Pedido, String> colData;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colItens;
    @FXML private TableColumn<Pedido, Double> colTotal;
    @FXML private TableColumn<Pedido, String> colStatus;
    @FXML private TableColumn<Pedido, Void> colAcoes;

    // Painel de Detalhes
    @FXML private VBox painelDetalhes;
    @FXML private Label lblDetalhePedidoId, lblDetalheData, lblDetalheCliente, lblDetalheStatus;
    @FXML private Label lblDetalheSubtotal, lblDetalheTaxa, lblDetalheTotal;
    @FXML private VBox vboxDetalhesItens;
    @FXML private TextArea txtDetalheObservacoes;
    @FXML private Button btnFinalizarPagamento, btnCancelarPedido;

    // Dados
    private ObservableList<Pedido> listaPedidos = FXCollections.observableArrayList();
    private ObservableList<Pedido> listaFiltrada = FXCollections.observableArrayList();
    private Pedido pedidoSelecionado;
    private String filtroAtual = "TODOS";

    @FXML
    public void initialize() {
        configurarUsuario();
        configurarTabela();
        carregarPedidos();
        atualizarTotais();
    }

    // ===============================================================
    // CONFIGURAÇÕES INICIAIS
    // ===============================================================

    private void configurarUsuario() {
        String nomeUsuario = SessionManager.getNomeUsuario();
        String tipoUsuario = SessionManager.getTipoUsuario();

        if (lblUsuario != null) {
            lblUsuario.setText("Bem-vindo, " + nomeUsuario + "!");
        }
        if (lblTipoUsuario != null) {
            lblTipoUsuario.setText("Tipo: " + tipoUsuario);
        }
    }

    private void configurarTabela() {
        // Configurar colunas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colData.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatarDataHora(cellData.getValue().getDataHora())));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
        colItens.setCellValueFactory(cellData ->
                new SimpleStringProperty(resumirItens(cellData.getValue().getItens())));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Estilizar coluna de status
        colStatus.setCellFactory(column -> new TableCell<Pedido, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status.toUpperCase()) {
                        case "PENDENTE":
                            setStyle("-fx-background-color: rgba(255,165,0,0.3); -fx-text-fill: #FFA500; " +
                                    "-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                            break;
                        case "FINALIZADO":
                            setStyle("-fx-background-color: rgba(76,175,80,0.3); -fx-text-fill: #4CAF50; " +
                                    "-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                            break;
                        case "CANCELADO":
                            setStyle("-fx-background-color: rgba(244,67,54,0.3); -fx-text-fill: #F44336; " +
                                    "-fx-font-weight: bold; -fx-alignment: center; -fx-padding: 5;");
                            break;
                        default:
                            setStyle("-fx-alignment: center;");
                    }
                }
            }
        });

        // Formatar coluna de total
        colTotal.setCellFactory(column -> new TableCell<Pedido, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f MT", total));
                    setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-alignment: center-right;");
                }
            }
        });

        // Adicionar botões de ação
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnVer = new Button("👁️ Ver");

            {
                btnVer.getStyleClass().add("btn-primary");
                btnVer.setOnAction(event -> {
                    Pedido pedido = getTableView().getItems().get(getIndex());
                    mostrarDetalhes(pedido);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(5);
                    box.setAlignment(Pos.CENTER);
                    box.getChildren().add(btnVer);
                    setGraphic(box);
                }
            }
        });

        // Listener para seleção na tabela
        tabelaPedidos.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        mostrarDetalhes(newSelection);
                    }
                }
        );

        tabelaPedidos.setItems(listaFiltrada);
    }

    // ===============================================================
    // CARREGAMENTO DE DADOS
    // ===============================================================

    private void carregarPedidos() {
        listaPedidos.clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT p.*, u.nome as nome_cliente " +
                    "FROM pedidos p " +
                    "LEFT JOIN usuarios u ON p.usuario_id = u.id " +
                    "ORDER BY p.data_hora DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Pedido pedido = new Pedido();
                pedido.setId(rs.getLong("id"));
                pedido.setUsuarioId(rs.getInt("usuario_id"));
                pedido.setNomeCliente(rs.getString("nome_cliente"));
                pedido.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                pedido.setSubtotal(rs.getDouble("subtotal"));
                pedido.setTaxaServico(rs.getDouble("taxa_servico"));
                pedido.setTotal(rs.getDouble("total"));
                pedido.setStatus(rs.getString("status"));
                pedido.setObservacoes(rs.getString("observacoes"));

                // Carregar itens do pedido
                pedido.setItens(carregarItensPedido(conn, (int) pedido.getId()));

                listaPedidos.add(pedido);
            }

            aplicarFiltro();

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar pedidos", e.getMessage());
        }
    }

    private List<ItemPedido> carregarItensPedido(Connection conn, int pedidoId) throws SQLException {
        List<ItemPedido> itens = new ArrayList<>();

        String sql = "SELECT ip.*, p.nome as nome_produto " +
                "FROM itens_pedido ip " +
                "LEFT JOIN produtos p ON ip.produto_id = p.id " +
                "WHERE ip.pedido_id = ?";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, pedidoId);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            ItemPedido item = new ItemPedido();
            item.setId(rs.getInt("id"));
            item.setPedidoId((int) rs.getLong("pedido_id"));
            item.setProdutoId(rs.getInt("produto_id"));
            item.setNomeProduto(rs.getString("nome_produto"));
            item.setQuantidade(rs.getInt("quantidade"));
            item.setPrecoUnitario(rs.getDouble("preco_unitario"));
            item.setSubtotal(rs.getDouble("subtotal"));
            itens.add(item);
        }

        return itens;
    }

    // ===============================================================
    // FILTROS
    // ===============================================================

    @FXML
    private void filtrarTodos() {
        filtroAtual = "TODOS";
        aplicarFiltro();
    }

    @FXML
    private void filtrarPendentes() {
        filtroAtual = "PENDENTE";
        aplicarFiltro();
    }

    @FXML
    private void filtrarFinalizados() {
        filtroAtual = "FINALIZADO";
        aplicarFiltro();
    }

    @FXML
    private void filtrarCancelados() {
        filtroAtual = "CANCELADO";
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        listaFiltrada.clear();

        for (Pedido pedido : listaPedidos) {
            if (filtroAtual.equals("TODOS") ||
                    pedido.getStatus().equalsIgnoreCase(filtroAtual)) {
                listaFiltrada.add(pedido);
            }
        }

        atualizarContadores();
    }

    @FXML
    private void buscarPedido() {
        String busca = txtBuscar.getText().trim().toLowerCase();

        if (busca.isEmpty()) {
            aplicarFiltro();
            return;
        }

        listaFiltrada.clear();

        for (Pedido pedido : listaPedidos) {
            boolean corresponde = String.valueOf(pedido.getId()).contains(busca) ||
                    pedido.getNomeCliente().toLowerCase().contains(busca);

            if (corresponde && (filtroAtual.equals("TODOS") ||
                    pedido.getStatus().equalsIgnoreCase(filtroAtual))) {
                listaFiltrada.add(pedido);
            }
        }

        atualizarContadores();
    }

    // ===============================================================
    // DETALHES DO PEDIDO
    // ===============================================================

    private void mostrarDetalhes(Pedido pedido) {
        pedidoSelecionado = pedido;

        // Mostrar painel
        if (painelDetalhes != null) {
            painelDetalhes.setVisible(true);
            painelDetalhes.setManaged(true);
        }

        // Preencher informações
        lblDetalhePedidoId.setText(String.valueOf(pedido.getId()));
        lblDetalheData.setText(formatarDataHora(pedido.getDataHora()));
        lblDetalheCliente.setText(pedido.getNomeCliente());

        // Status com cor
        lblDetalheStatus.setText(pedido.getStatus());
        switch (pedido.getStatus().toUpperCase()) {
            case "PENDENTE":
                lblDetalheStatus.setStyle("-fx-text-fill: #FFA500; -fx-background-color: rgba(255,165,0,0.2);");
                break;
            case "FINALIZADO":
                lblDetalheStatus.setStyle("-fx-text-fill: #4CAF50; -fx-background-color: rgba(76,175,80,0.2);");
                break;
            case "CANCELADO":
                lblDetalheStatus.setStyle("-fx-text-fill: #F44336; -fx-background-color: rgba(244,67,54,0.2);");
                break;
        }

        // Totais
        lblDetalheSubtotal.setText(String.format("%.2f MT", pedido.getSubtotal()));
        lblDetalheTaxa.setText(String.format("%.2f MT", pedido.getTaxaServico()));
        lblDetalheTotal.setText(String.format("%.2f MT", pedido.getTotal()));

        // Observações
        txtDetalheObservacoes.setText(pedido.getObservacoes() != null ?
                pedido.getObservacoes() : "Sem observações");

        // Itens
        vboxDetalhesItens.getChildren().clear();
        for (ItemPedido item : pedido.getItens()) {
            vboxDetalhesItens.getChildren().add(criarCardItem(item));
        }

        // Habilitar/desabilitar botões
        boolean isPendente = pedido.getStatus().equalsIgnoreCase("PENDENTE");
        btnFinalizarPagamento.setDisable(!isPendente);
        btnCancelarPedido.setDisable(!isPendente);
    }

    private HBox criarCardItem(ItemPedido item) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 5;");

        Label lblNome = new Label(item.getNomeProduto());
        lblNome.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        lblNome.setPrefWidth(180);

        Label lblQtd = new Label("x" + item.getQuantidade());
        lblQtd.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblPreco = new Label(String.format("%.2f MT", item.getSubtotal()));
        lblPreco.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 12px; -fx-font-weight: bold;");

        box.getChildren().addAll(lblNome, lblQtd, spacer, lblPreco);
        return box;
    }

    @FXML
    private void fecharDetalhes() {
        if (painelDetalhes != null) {
            painelDetalhes.setVisible(false);
            painelDetalhes.setManaged(false);
        }
        pedidoSelecionado = null;
        tabelaPedidos.getSelectionModel().clearSelection();
    }

    // ===============================================================
    // AÇÕES DE PAGAMENTO
    // ===============================================================

    @FXML
    private void finalizarPagamento() {
        if (pedidoSelecionado == null) return;

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Pagamento");
        confirmacao.setHeaderText("Finalizar pagamento do Pedido #" + pedidoSelecionado.getId());
        confirmacao.setContentText("Total: " + String.format("%.2f MT", pedidoSelecionado.getTotal()) +
                "\n\nConfirmar pagamento?");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (atualizarStatusPedido((int) pedidoSelecionado.getId(), "FINALIZADO")) {
                mostrarInfo("Sucesso", "Pagamento finalizado com sucesso!");
                atualizarLista();
                fecharDetalhes();
            } else {
                mostrarErro("Erro", "Não foi possível finalizar o pagamento.");
            }
        }
    }

    @FXML
    private void cancelarPedido() {
        if (pedidoSelecionado == null) return;

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Cancelar Pedido");
        confirmacao.setHeaderText("Cancelar Pedido #" + pedidoSelecionado.getId());
        confirmacao.setContentText("Tem certeza que deseja cancelar este pedido?\n" +
                "Esta ação não pode ser desfeita.");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (atualizarStatusPedido((int) pedidoSelecionado.getId(), "CANCELADO")) {
                // Devolver itens ao estoque
                devolverEstoque(pedidoSelecionado);

                mostrarInfo("Pedido Cancelado", "O pedido foi cancelado e os itens devolvidos ao estoque.");
                atualizarLista();
                fecharDetalhes();
            } else {
                mostrarErro("Erro", "Não foi possível cancelar o pedido.");
            }
        }
    }

    private boolean atualizarStatusPedido(int pedidoId, String novoStatus) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE pedidos SET status = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, novoStatus);
            stmt.setInt(2, pedidoId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void devolverEstoque(Pedido pedido) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE produtos SET quantidade = quantidade + ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            for (ItemPedido item : pedido.getItens()) {
                stmt.setInt(1, item.getQuantidade());
                stmt.setInt(2, item.getProdutoId());
                stmt.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void imprimirRecibo() {
        if (pedidoSelecionado == null) return;

        Alert recibo = new Alert(Alert.AlertType.INFORMATION);
        recibo.setTitle("Recibo do Pedido");
        recibo.setHeaderText("DOCES E SALGADOS - Recibo #" + pedidoSelecionado.getId());

        StringBuilder conteudo = new StringBuilder();
        conteudo.append("Data: ").append(formatarDataHora(pedidoSelecionado.getDataHora())).append("\n");
        conteudo.append("Cliente: ").append(pedidoSelecionado.getNomeCliente()).append("\n");
        conteudo.append("Status: ").append(pedidoSelecionado.getStatus()).append("\n\n");
        conteudo.append("ITENS:\n");
        conteudo.append("─────────────────────────────────\n");

        for (ItemPedido item : pedidoSelecionado.getItens()) {
            conteudo.append(String.format("%-25s x%d  %.2f MT\n",
                    item.getNomeProduto(),
                    item.getQuantidade(),
                    item.getSubtotal()));
        }

        conteudo.append("─────────────────────────────────\n");
        conteudo.append(String.format("Subtotal:        %.2f MT\n", pedidoSelecionado.getSubtotal()));
        conteudo.append(String.format("Taxa Serviço:    %.2f MT\n", pedidoSelecionado.getTaxaServico()));
        conteudo.append(String.format("TOTAL:           %.2f MT\n", pedidoSelecionado.getTotal()));

        if (pedidoSelecionado.getObservacoes() != null && !pedidoSelecionado.getObservacoes().isEmpty()) {
            conteudo.append("\nObservações: ").append(pedidoSelecionado.getObservacoes());
        }

        recibo.setContentText(conteudo.toString());
        recibo.showAndWait();
    }

    // ===============================================================
    // ATUALIZAÇÃO E TOTAIS
    // ===============================================================

    @FXML
    private void atualizarLista() {
        carregarPedidos();
        atualizarTotais();
        fecharDetalhes();
    }

    private void atualizarContadores() {
        if (lblTotalPedidos != null) {
            lblTotalPedidos.setText("Total de Pedidos: " + listaFiltrada.size());
        }
    }

    private void atualizarTotais() {
        double totalPendente = 0.0;
        double totalFinalizado = 0.0;

        for (Pedido pedido : listaPedidos) {
            if (pedido.getStatus().equalsIgnoreCase("PENDENTE")) {
                totalPendente += pedido.getTotal();
            } else if (pedido.getStatus().equalsIgnoreCase("FINALIZADO")) {
                totalFinalizado += pedido.getTotal();
            }
        }

        if (lblTotalPendente != null) {
            lblTotalPendente.setText(String.format("%.2f MT", totalPendente));
        }
        if (lblTotalFinalizado != null) {
            lblTotalFinalizado.setText(String.format("%.2f MT", totalFinalizado));
        }

        atualizarContadores();
    }

    // ===============================================================
    // NAVEGAÇÃO
    // ===============================================================

    @FXML
    private void voltarMenu(ActionEvent event) {
        carregarTela("/com/lanchonete/view/Menu.fxml", "Menu Principal", event);
    }

    @FXML
    private void sair(ActionEvent event) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Saída");
        confirmacao.setHeaderText("Deseja realmente sair?");
        confirmacao.setContentText("Você será redirecionado para a tela de login.");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            SessionManager.limparSessao();
            carregarTela("/com/lanchonete/view/login.fxml", "Login", event);
        }
    }

    private void carregarTela(String fxml, String titulo, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    Objects.requireNonNull(
                            getClass().getResource("/com/lanchonete/css/style.css")
                    ).toExternalForm()
            );

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(titulo);
            stage.centerOnScreen();

        } catch (IOException e) {
            mostrarErro("Erro ao carregar tela", e.getMessage());
            e.printStackTrace();
        }
    }

    // ===============================================================
    // UTILITÁRIOS
    // ===============================================================

    private String formatarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) return "-";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return dataHora.format(formatter);
    }

    private String resumirItens(List<ItemPedido> itens) {
        if (itens == null || itens.isEmpty()) return "Sem itens";

        int totalItens = itens.stream().mapToInt(ItemPedido::getQuantidade).sum();

        if (itens.size() == 1) {
            return itens.get(0).getNomeProduto() + " (x" + itens.get(0).getQuantidade() + ")";
        } else {
            return itens.size() + " produtos (" + totalItens + " itens)";
        }
    }

    // ===============================================================
    // ALERTAS
    // ===============================================================

    private void mostrarInfo(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}