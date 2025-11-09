package com.lanchonete.controller;

import com.lanchonete.model.ItemCarrinho;
import com.lanchonete.model.Produto;
import com.lanchonete.model.Pedido;
import com.lanchonete.model.ItemPedido;
import com.lanchonete.util.DBUtil;
import com.lanchonete.util.SessionManager;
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
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CardapioController {

    // FXML - Containers principais
    @FXML private ScrollPane scrollBebidas, scrollSalgados, scrollDoces, scrollMontarPrato, scrollCarrinho;
    @FXML private FlowPane flowBebidas, flowSalgados, flowDoces;
    @FXML private FlowPane flowBases, flowRecheios, flowMolhos, flowBordas, flowAcompanhamentos;
    @FXML private VBox vboxResumo, vboxItensCarrinho;

    // FXML - Componentes de filtro e seleção
    @FXML private ComboBox<String> cbFiltroBebida, cbFiltroSalgado, cbFiltroDoce;
    @FXML private ComboBox<String> cbTipoBase, cbTamanhoBase;

    // FXML - Labels de informação
    @FXML private Label lblItensCarrinho, lblRecheiosSelecionados;
    @FXML private Label lblSubtotal, lblAdicionais, lblTotalPersonalizado;
    @FXML private Label lblSubtotalCarrinho, lblTaxaServico, lblTotalFinal;

    // FXML - Área de texto
    @FXML private TextArea txtObservacoes;

    // Carrinho de compras
    private final ObservableList<ItemCarrinho> carrinho = FXCollections.observableArrayList();

    // Produto personalizado em construção
    private Produto produtoPersonalizado;
    private final List<String> recheiosSelecionados = new ArrayList<>();
    private final List<String> molhosSelecionados = new ArrayList<>();
    private String bordaSelecionada = "Sem borda";
    private final List<String> acompanhamentosSelecionados = new ArrayList<>();
    private double precoBase = 0.0;
    private double precoAdicionais = 0.0;

    public CardapioController() {
    }

    @FXML
    public void initialize() {
        configurarVisualizacaoInicial();
        carregarProdutos();
        configurarFiltros();
        configurarPersonalizacao();
        atualizarContadorCarrinho();
    }

    // ===============================================================
    // CONFIGURAÇÃO INICIAL
    // ===============================================================

    private void configurarVisualizacaoInicial() {
        mostrarBebidas();
    }

    private void configurarFiltros() {
        if (cbFiltroBebida != null) {
            cbFiltroBebida.setItems(FXCollections.observableArrayList(
                    "Todas", "Refrigerante", "Suco Natural", "Água", "Cerveja", "Vinho", "Café"
            ));
            cbFiltroBebida.setValue("Todas");
            cbFiltroBebida.setOnAction(e -> aplicarFiltroBebidas());
        }

        if (cbFiltroSalgado != null) {
            cbFiltroSalgado.setItems(FXCollections.observableArrayList(
                    "Todos", "Pizza", "Pastel", "Coxinha", "Esfirra", "Sanduíche", "Empada"
            ));
            cbFiltroSalgado.setValue("Todos");
            cbFiltroSalgado.setOnAction(e -> aplicarFiltroSalgados());
        }

        if (cbFiltroDoce != null) {
            cbFiltroDoce.setItems(FXCollections.observableArrayList(
                    "Todos", "Bolo", "Torta", "Pudim", "Sorvete", "Mousse", "Brigadeiro"
            ));
            cbFiltroDoce.setValue("Todos");
            cbFiltroDoce.setOnAction(e -> aplicarFiltroDoces());
        }
    }

    private void configurarPersonalizacao() {
        if (cbTipoBase != null) {
            cbTipoBase.setItems(FXCollections.observableArrayList(
                    "Pizza", "Massa", "Sanduíche", "Pastel", "Esfirra"
            ));
        }

        if (cbTamanhoBase != null) {
            cbTamanhoBase.setItems(FXCollections.observableArrayList(
                    "Pequena (25cm)", "Média (30cm)", "Grande (35cm)", "Família (40cm)"
            ));
        }
    }

    // ===============================================================
    // CARREGAMENTO DE PRODUTOS DO ESTOQUE
    // ===============================================================

    private void carregarProdutos() {
        carregarBebidas();
        carregarSalgados();
        carregarDoces();
    }

    private void carregarBebidas() {
        if (flowBebidas == null) return;
        flowBebidas.getChildren().clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM produtos WHERE categoria = 'Bebidas' AND quantidade > 0 ORDER BY nome";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Produto produto = criarProdutoDoResultSet(rs);
                flowBebidas.getChildren().add(criarCardProduto(produto));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar bebidas", e.getMessage());
        }
    }

    private void carregarSalgados() {
        if (flowSalgados == null) return;
        flowSalgados.getChildren().clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM produtos WHERE categoria = 'Salgados' AND quantidade > 0 ORDER BY nome";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Produto produto = criarProdutoDoResultSet(rs);
                flowSalgados.getChildren().add(criarCardProduto(produto));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar salgados", e.getMessage());
        }
    }

    private void carregarDoces() {
        if (flowDoces == null) return;
        flowDoces.getChildren().clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM produtos WHERE categoria = 'Doces' AND quantidade > 0 ORDER BY nome";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Produto produto = criarProdutoDoResultSet(rs);
                flowDoces.getChildren().add(criarCardProduto(produto));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar doces", e.getMessage());
        }
    }

    private Produto criarProdutoDoResultSet(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId((long) rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setCategoria(rs.getString("categoria"));
        p.setQuantidade(rs.getInt("quantidade"));
        p.setPreco(rs.getDouble("preco"));
        p.setRecheios(rs.getString("recheios"));
        p.setBordas(rs.getString("bordas"));
        return p;
    }

    // ===============================================================
    // CRIAÇÃO DE CARDS DE PRODUTOS
    // ===============================================================

    private VBox criarCardProduto(Produto produto) {
        VBox card = new VBox(12);
        card.getStyleClass().add("product-card-luxury");
        card.setPrefWidth(280);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));

        Label icone = new Label(getIconeCategoria(produto.getCategoria()));
        icone.setStyle("-fx-font-size: 60px;");

        Label lblNome = new Label(produto.getNome());
        lblNome.getStyleClass().add("product-name-luxury");
        lblNome.setWrapText(true);
        lblNome.setAlignment(Pos.CENTER);
        lblNome.setMaxWidth(240);

        Label lblEstoque = new Label("Em estoque: " + produto.getQuantidade());
        lblEstoque.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 12px;");

        Label lblPreco = new Label(String.format("%.2f MT", produto.getPreco()));
        lblPreco.getStyleClass().add("product-price-luxury");

        Spinner<Integer> spinnerQtd = new Spinner<>(1, produto.getQuantidade(), 1);
        spinnerQtd.setPrefWidth(100);
        spinnerQtd.setEditable(true);

        HBox boxQuantidade = new HBox(10);
        boxQuantidade.setAlignment(Pos.CENTER);
        boxQuantidade.getChildren().addAll(new Label("Qtd:"), spinnerQtd);

        Button btnAdicionar = new Button("🛒 Adicionar ao Carrinho");
        btnAdicionar.getStyleClass().add("btn-add-cart-luxury");
        btnAdicionar.setMaxWidth(Double.MAX_VALUE);
        btnAdicionar.setOnAction(e -> adicionarAoCarrinho(produto, spinnerQtd.getValue()));

        card.getChildren().addAll(icone, lblNome, lblEstoque, lblPreco, boxQuantidade, btnAdicionar);
        return card;
    }

    private String getIconeCategoria(String categoria) {
        return switch (categoria) {
            case "Bebidas" -> "🥤";
            case "Salgados" -> "🥟";
            case "Doces" -> "🍰";
            case "Massas" -> "🍝";
            case "Lanches" -> "🍔";
            default -> "🍽️";
        };
    }

    // ===============================================================
    // CARRINHO DE COMPRAS
    // ===============================================================

    private void adicionarAoCarrinho(Produto produto, int quantidade) {
        if (!verificarEstoqueDisponivel(produto.getId(), quantidade)) {
            mostrarAviso("Estoque Insuficiente",
                    "Quantidade solicitada não disponível em estoque.");
            return;
        }

        ItemCarrinho item = new ItemCarrinho(produto, quantidade);
        carrinho.add(item);

        atualizarContadorCarrinho();
        mostrarInfo("Sucesso", produto.getNome() + " adicionado ao carrinho!");
    }

    private boolean verificarEstoqueDisponivel(Long produtoId, int quantidade) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT quantidade FROM produtos WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, produtoId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("quantidade") >= quantidade;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void atualizarContadorCarrinho() {
        int total = carrinho.stream().mapToInt(ItemCarrinho::getQuantidade).sum();
        if (lblItensCarrinho != null) {
            lblItensCarrinho.setText(total + (total == 1 ? " item" : " itens"));
        }
    }

    @FXML
    private void verCarrinho() {
        esconderTodasViews();
        if (scrollCarrinho != null) {
            scrollCarrinho.setVisible(true);
            scrollCarrinho.setManaged(true);
        }
        exibirCarrinho();
    }

    private void exibirCarrinho() {
        if (vboxItensCarrinho == null) return;

        vboxItensCarrinho.getChildren().clear();

        if (carrinho.isEmpty()) {
            VBox vazio = new VBox(20);
            vazio.setAlignment(Pos.CENTER);
            vazio.setPadding(new Insets(50));

            Label icone = new Label("🛒");
            icone.setStyle("-fx-font-size: 80px;");

            Label mensagem = new Label("Seu carrinho está vazio");
            mensagem.setStyle("-fx-font-size: 20px; -fx-text-fill: #999;");

            Button btnContinuar = new Button("Continuar Comprando");
            btnContinuar.getStyleClass().add("btn-primary");
            btnContinuar.setOnAction(e -> mostrarBebidas());

            vazio.getChildren().addAll(icone, mensagem, btnContinuar);
            vboxItensCarrinho.getChildren().add(vazio);
            return;
        }

        double subtotal = 0.0;

        for (ItemCarrinho item : carrinho) {
            HBox itemBox = criarItemCarrinho(item);
            vboxItensCarrinho.getChildren().add(itemBox);
            subtotal += item.getProduto().getPreco() * item.getQuantidade();
        }

        // Atualizar totais
        double taxaServico = subtotal * 0.10;
        double total = subtotal + taxaServico;

        if (lblSubtotalCarrinho != null) lblSubtotalCarrinho.setText(String.format("%.2f MT", subtotal));
        if (lblTaxaServico != null) lblTaxaServico.setText(String.format("%.2f MT", taxaServico));
        if (lblTotalFinal != null) lblTotalFinal.setText(String.format("%.2f MT", total));
    }

    private HBox criarItemCarrinho(ItemCarrinho item) {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 10;");

        Label lblNome = new Label(item.getProduto().getNome());
        lblNome.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        lblNome.setPrefWidth(300);

        Label lblQtd = new Label("x" + item.getQuantidade());
        lblQtd.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 14px;");
        lblQtd.setPrefWidth(50);

        double subtotal = item.getProduto().getPreco() * item.getQuantidade();
        Label lblPreco = new Label(String.format("%.2f MT", subtotal));
        lblPreco.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 16px; -fx-font-weight: bold;");
        lblPreco.setPrefWidth(100);

        Button btnRemover = new Button("🗑️");
        btnRemover.getStyleClass().add("btn-danger");
        btnRemover.setOnAction(e -> removerDoCarrinho(item));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        box.getChildren().addAll(lblNome, lblQtd, spacer, lblPreco, btnRemover);
        return box;
    }

    private void removerDoCarrinho(ItemCarrinho item) {
        carrinho.remove(item);
        atualizarContadorCarrinho();
        exibirCarrinho();
    }

    @FXML
    private void limparCarrinho() {
        if (carrinho.isEmpty()) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar");
        alert.setHeaderText("Deseja realmente limpar o carrinho?");
        alert.setContentText("Todos os itens serão removidos.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                carrinho.clear();
                atualizarContadorCarrinho();
                exibirCarrinho();
            }
        });
    }

    @FXML
    private void finalizarPedido() {
        if (carrinho.isEmpty()) {
            mostrarAviso("Carrinho Vazio", "Adicione itens ao carrinho antes de finalizar.");
            return;
        }

        // Criar pedido
        Pedido pedido = criarPedido();

        // Salvar no banco de dados
        boolean sucesso = salvarPedido(pedido);

        if (sucesso) {
            // Reduzir estoque
            reduzirEstoque();

            mostrarInfo("Pedido Realizado!",
                    "Seu pedido #" + pedido.getId() + " foi registrado com sucesso!\n" +
                            "Status: PENDENTE\n" +
                            "Total: " + String.format("%.2f MT", pedido.getTotal()) + "\n\n" +
                            "Acesse 'Pagamentos' para finalizar o pagamento.");

            carrinho.clear();
            atualizarContadorCarrinho();
            exibirCarrinho();
        } else {
            mostrarErro("Erro", "Não foi possível processar o pedido.");
        }
    }

    private Pedido criarPedido() {
        // Obter dados do usuário logado
        int usuarioId = SessionManager.getUsuarioId();
        String nomeUsuario = SessionManager.getNomeUsuario();

        // Criar pedido
        Pedido pedido = new Pedido(usuarioId, nomeUsuario);

        // Adicionar itens
        for (ItemCarrinho itemCarrinho : carrinho) {
            ItemPedido itemPedido = new ItemPedido(
                    itemCarrinho.getProduto().getId().intValue(),
                    itemCarrinho.getProduto().getNome(),
                    itemCarrinho.getQuantidade(),
                    itemCarrinho.getProduto().getPreco()
            );
            pedido.adicionarItem(itemPedido);
        }

        // Adicionar observações
        if (txtObservacoes != null && !txtObservacoes.getText().trim().isEmpty()) {
            pedido.setObservacoes(txtObservacoes.getText().trim());
        }

        // Calcular totais
        pedido.calcularTotais();

        return pedido;
    }

    private boolean salvarPedido(Pedido pedido) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // Inserir pedido
            String sqlPedido = "INSERT INTO pedidos (usuario_id, data_hora, subtotal, taxa_servico, total, status, observacoes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmtPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
            stmtPedido.setInt(1, pedido.getUsuarioId());
            stmtPedido.setTimestamp(2, Timestamp.valueOf(pedido.getDataHora()));
            stmtPedido.setDouble(3, pedido.getSubtotal());
            stmtPedido.setDouble(4, pedido.getTaxaServico());
            stmtPedido.setDouble(5, pedido.getTotal());
            stmtPedido.setString(6, pedido.getStatus());
            stmtPedido.setString(7, pedido.getObservacoes());
            stmtPedido.executeUpdate();

            // Obter ID gerado
            ResultSet rs = stmtPedido.getGeneratedKeys();
            if (rs.next()) {
                int pedidoId = rs.getInt(1);
                pedido.setId(pedidoId);

                // Inserir itens do pedido
                String sqlItem = "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario, subtotal) " +
                        "VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmtItem = conn.prepareStatement(sqlItem);

                for (ItemPedido item : pedido.getItens()) {
                    stmtItem.setInt(1, pedidoId);
                    stmtItem.setInt(2, item.getProdutoId());
                    stmtItem.setInt(3, item.getQuantidade());
                    stmtItem.setDouble(4, item.getPrecoUnitario());
                    stmtItem.setDouble(5, item.getSubtotal());
                    stmtItem.addBatch();
                }
                stmtItem.executeBatch();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean reduzirEstoque() {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            String sql = "UPDATE produtos SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            for (ItemCarrinho item : carrinho) {
                stmt.setInt(1, item.getQuantidade());
                stmt.setLong(2, item.getProduto().getId());
                stmt.setInt(3, item.getQuantidade());
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===============================================================
    // MONTAGEM DE PRATO PERSONALIZADO
    // ===============================================================

    @FXML
    private void montarPrato() {
        esconderTodasViews();
        if (scrollMontarPrato != null) {
            scrollMontarPrato.setVisible(true);
            scrollMontarPrato.setManaged(true);
        }
        carregarOpcoesPersonalizacao();
    }

    private void carregarOpcoesPersonalizacao() {
        // Implementar carregamento de bases, recheios, molhos, etc.
        // TODO: Buscar do banco de dados
    }

    @FXML
    private void carregarBases() {
        // Carregar bases conforme tipo selecionado
    }

    @FXML
    private void atualizarPreco() {
        // Calcular preço baseado nas seleções
    }

    @FXML
    private void limparPersonalizacao() {
        recheiosSelecionados.clear();
        molhosSelecionados.clear();
        bordaSelecionada = "Sem borda";
        acompanhamentosSelecionados.clear();
        precoBase = 0.0;
        precoAdicionais = 0.0;
    }

    @FXML
    private void adicionarPersonalizado() {
        mostrarAviso("Em Desenvolvimento", "Funcionalidade em construção.");
    }

    // ===============================================================
    // FILTROS
    // ===============================================================

    private void aplicarFiltroBebidas() {
        // Implementar filtro
        carregarBebidas();
    }

    private void aplicarFiltroSalgados() {
        // Implementar filtro
        carregarSalgados();
    }

    private void aplicarFiltroDoces() {
        // Implementar filtro
        carregarDoces();
    }

    // ===============================================================
    // NAVEGAÇÃO
    // ===============================================================

    @FXML
    private void mostrarBebidas() {
        esconderTodasViews();
        if (scrollBebidas != null) {
            scrollBebidas.setVisible(true);
            scrollBebidas.setManaged(true);
        }
    }

    @FXML
    private void mostrarSalgados() {
        esconderTodasViews();
        if (scrollSalgados != null) {
            scrollSalgados.setVisible(true);
            scrollSalgados.setManaged(true);
        }
    }

    @FXML
    private void mostrarDoces() {
        esconderTodasViews();
        if (scrollDoces != null) {
            scrollDoces.setVisible(true);
            scrollDoces.setManaged(true);
        }
    }

    private void esconderTodasViews() {
        ScrollPane[] views = {scrollBebidas, scrollSalgados, scrollDoces, scrollMontarPrato, scrollCarrinho};
        for (ScrollPane s : views) {
            if (s != null) {
                s.setVisible(false);
                s.setManaged(false);
            }
        }
    }

    @FXML
    private void continuarComprando() {
        mostrarBebidas();
    }

    @FXML
    private void voltarMenu(ActionEvent event) {
        carregarTela("/com/lanchonete/view/Menu.fxml", "Menu Principal", event);
    }

    @FXML
    private void sair(ActionEvent event) {
        carregarTela("/com/lanchonete/view/login.fxml", "Login", event);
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
    // ALERTAS
    // ===============================================================

    private void mostrarInfo(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarAviso(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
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