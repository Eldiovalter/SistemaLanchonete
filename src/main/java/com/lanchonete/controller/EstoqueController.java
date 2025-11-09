package com.lanchonete.controller;

import com.lanchonete.model.Produto;
import com.lanchonete.util.DBUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class EstoqueController implements Initializable {

    @FXML private TextField txtNome, txtRecheios, txtBordas, txtPreco, txtBuscar;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private Spinner<Integer> spnQuantidade;
    @FXML private VBox vboxRecheios, vboxBordas;
    @FXML private TableView<Produto> tblProdutos;
    @FXML private TableColumn<Produto, Integer> colId, colQuantidade;
    @FXML private TableColumn<Produto, String> colNome, colCategoria, colRecheios, colBordas, colStatus;
    @FXML private TableColumn<Produto, Double> colPreco;
    @FXML private Label lblTotalProdutos;

    private ObservableList<Produto> listaProdutos = FXCollections.observableArrayList();
    private Produto produtoSelecionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // CORREÇÃO: Adicionar verificação de null antes de usar spnQuantidade
        if (spnQuantidade != null) {
            spnQuantidade.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0)
            );
        } else {
            System.err.println("AVISO: spnQuantidade não foi encontrado no FXML!");
        }

        // Configurar colunas da tabela
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colNome != null) colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        if (colCategoria != null) colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        if (colRecheios != null) colRecheios.setCellValueFactory(new PropertyValueFactory<>("recheios"));
        if (colBordas != null) colBordas.setCellValueFactory(new PropertyValueFactory<>("bordas"));
        if (colQuantidade != null) colQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        if (colPreco != null) colPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));
        if (colStatus != null) colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Listener para mostrar/ocultar campos de Recheios e Bordas
        if (cbCategoria != null) {
            cbCategoria.valueProperty().addListener((obs, oldVal, newVal) -> {
                boolean isSalgado = newVal != null && newVal.equals("Salgados");

                if (vboxRecheios != null) {
                    vboxRecheios.setVisible(isSalgado);
                    vboxRecheios.setManaged(isSalgado);
                }
                if (vboxBordas != null) {
                    vboxBordas.setVisible(isSalgado);
                    vboxBordas.setManaged(isSalgado);
                }

                if (!isSalgado) {
                    if (txtRecheios != null) txtRecheios.clear();
                    if (txtBordas != null) txtBordas.clear();
                }
            });
        }

        // Listener para busca em tempo real
        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarProdutos(newVal));
        }

        // Listener para seleção na tabela
        if (tblProdutos != null) {
            tblProdutos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    produtoSelecionado = newVal;
                    preencherCampos(newVal);
                }
            });
        }

        // Carregar produtos do banco
        carregarProdutos();
    }

    // ================= CRUD =================

    @FXML
    public void cadastrarProduto(ActionEvent event) {
        if (!validarCampos()) return;

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO produtos (nome, categoria, recheios, bordas, quantidade, preco, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, txtNome.getText().trim());
            stmt.setString(2, cbCategoria.getValue());
            stmt.setString(3, txtRecheios.getText().trim());
            stmt.setString(4, txtBordas.getText().trim());
            stmt.setInt(5, spnQuantidade.getValue());
            stmt.setDouble(6, Double.parseDouble(txtPreco.getText().replace(",", ".")));

            int quantidade = spnQuantidade.getValue();
            String status = quantidade > 5 ? "Disponível" : quantidade > 0 ? "Baixo" : "Esgotado";
            stmt.setString(7, status);

            stmt.executeUpdate();
            mostrarInfo("Sucesso", "Produto cadastrado com sucesso!");
            limparCampos(event);
            carregarProdutos();

        } catch (SQLException e) {
            mostrarErro("Erro ao cadastrar", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void atualizarProduto(ActionEvent event) {
        if (produtoSelecionado == null) {
            mostrarAviso("Atenção", "Selecione um produto na tabela para atualizar.");
            return;
        }
        if (!validarCampos()) return;

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE produtos SET nome=?, categoria=?, recheios=?, bordas=?, " +
                    "quantidade=?, preco=?, status=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, txtNome.getText().trim());
            stmt.setString(2, cbCategoria.getValue());
            stmt.setString(3, txtRecheios.getText().trim());
            stmt.setString(4, txtBordas.getText().trim());
            stmt.setInt(5, spnQuantidade.getValue());
            stmt.setDouble(6, Double.parseDouble(txtPreco.getText().replace(",", ".")));

            int quantidade = spnQuantidade.getValue();
            String status = quantidade > 5 ? "Disponível" : quantidade > 0 ? "Baixo" : "Esgotado";
            stmt.setString(7, status);
            stmt.setInt(8, Math.toIntExact(produtoSelecionado.getId()));

            stmt.executeUpdate();
            mostrarInfo("Sucesso", "Produto atualizado com sucesso!");
            limparCampos(event);
            carregarProdutos();

        } catch (SQLException e) {
            mostrarErro("Erro ao atualizar", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void excluirProduto(ActionEvent event) {
        Produto produto = tblProdutos.getSelectionModel().getSelectedItem();
        if (produto == null) {
            mostrarAviso("Atenção", "Selecione um produto para excluir.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Deseja realmente excluir este produto?");
        alert.setContentText(produto.getNome());

        Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "DELETE FROM produtos WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, Math.toIntExact(produto.getId()));
                stmt.executeUpdate();

                mostrarInfo("Sucesso", "Produto excluído com sucesso!");
                limparCampos(event);
                carregarProdutos();

            } catch (SQLException e) {
                mostrarErro("Erro ao excluir", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void limparCampos(ActionEvent event) {
        if (txtNome != null) txtNome.clear();
        if (cbCategoria != null) cbCategoria.setValue(null);
        if (txtRecheios != null) txtRecheios.clear();
        if (txtBordas != null) txtBordas.clear();
        if (spnQuantidade != null) spnQuantidade.getValueFactory().setValue(0);
        if (txtPreco != null) txtPreco.clear();

        produtoSelecionado = null;
        if (tblProdutos != null) tblProdutos.getSelectionModel().clearSelection();
    }

    // ================= FILTROS E CARREGAMENTO =================

    private void carregarProdutos() {
        listaProdutos.clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM produtos ORDER BY categoria, nome";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Produto p = new Produto();
                p.setId((long) rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setCategoria(rs.getString("categoria"));
                p.setRecheios(rs.getString("recheios"));
                p.setBordas(rs.getString("bordas"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setPreco(rs.getDouble("preco"));
                p.setStatus(rs.getString("status"));
                listaProdutos.add(p);
            }

            if (tblProdutos != null) {
                tblProdutos.setItems(listaProdutos);
            }

            if (lblTotalProdutos != null) {
                lblTotalProdutos.setText("Total: " + listaProdutos.size() + " produtos");
            }

        } catch (SQLException e) {
            mostrarErro("Erro ao carregar", e.getMessage());
            e.printStackTrace();
        }
    }

    private void filtrarProdutos(String filtro) {
        if (tblProdutos == null) return;

        if (filtro == null || filtro.isEmpty()) {
            tblProdutos.setItems(listaProdutos);
        } else {
            ObservableList<Produto> filtrados = FXCollections.observableArrayList();
            String filtroLower = filtro.toLowerCase();

            for (Produto p : listaProdutos) {
                if (p.getNome().toLowerCase().contains(filtroLower) ||
                        p.getCategoria().toLowerCase().contains(filtroLower)) {
                    filtrados.add(p);
                }
            }
            tblProdutos.setItems(filtrados);
        }
    }

    private void preencherCampos(Produto p) {
        if (txtNome != null) txtNome.setText(p.getNome());
        if (cbCategoria != null) cbCategoria.setValue(p.getCategoria());
        if (txtRecheios != null) txtRecheios.setText(p.getRecheios() != null ? p.getRecheios() : "");
        if (txtBordas != null) txtBordas.setText(p.getBordas() != null ? p.getBordas() : "");
        if (spnQuantidade != null) spnQuantidade.getValueFactory().setValue(p.getQuantidade());
        if (txtPreco != null) txtPreco.setText(String.valueOf(p.getPreco()));
    }

    private boolean validarCampos() {
        if (txtNome == null || txtNome.getText().trim().isEmpty()) {
            mostrarAviso("Campo obrigatório", "Preencha o nome do produto.");
            return false;
        }
        if (cbCategoria == null || cbCategoria.getValue() == null) {
            mostrarAviso("Campo obrigatório", "Selecione uma categoria.");
            return false;
        }
        if (txtPreco == null || txtPreco.getText().trim().isEmpty()) {
            mostrarAviso("Campo obrigatório", "Preencha o preço.");
            return false;
        }
        try {
            Double.parseDouble(txtPreco.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarAviso("Valor inválido", "Digite um preço válido.");
            return false;
        }
        return true;
    }

    // ================= NAVEGAÇÃO =================

    @FXML
    public void voltarMenu(ActionEvent event) {
        carregarTela("/com/lanchonete/view/Menu.fxml", "Menu - Doces e Salgados", event);
    }

    @FXML
    public void abrirCardapio(ActionEvent event) {
        carregarTela("/com/lanchonete/view/cardapio.fxml", "Cardápio - Doces e Salgados", event);
    }

    @FXML
    public void abrirCadastro(ActionEvent event) {
        carregarTela("/com/lanchonete/view/cadastro.fxml", "Cadastro - Doces e Salgados", event);
    }

    @FXML
    public void abrirPagamento(ActionEvent event) {
        carregarTela("/com/lanchonete/view/pagamento.fxml", "Pagamento - Doces e Salgados", event);
    }

    @FXML
    public void abrirHistorico(ActionEvent event) {
        carregarTela("/com/lanchonete/view/historico.fxml", "Histórico - Doces e Salgados", event);
    }

    @FXML
    public void abrirReservas(ActionEvent event) {
        carregarTela("/com/lanchonete/view/reservas.fxml", "Reservas - Doces e Salgados", event);
    }

    @FXML
    public void sair(ActionEvent event) {
        carregarTela("/com/lanchonete/view/login.fxml", "Login - Doces e Salgados", event);
    }

    private void carregarTela(String fxml, String titulo, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root);

            // Adicionar CSS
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
        } catch (NullPointerException e) {
            mostrarErro("Erro", "Arquivo não encontrado: " + fxml);
            e.printStackTrace();
        }
    }

    // ================= ALERTAS =================

    private void mostrarInfo(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void mostrarAviso(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void mostrarErro(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ================= MÉTODOS AUXILIARES (Para uso futuro) =================

    @FXML
    public void novoItem(ActionEvent event) {
        limparCampos(event);
    }

    @FXML
    public void atualizar(ActionEvent event) {
        carregarProdutos();
        mostrarInfo("Atualizado", "Lista de produtos atualizada!");
    }

    @FXML
    public void registrarEntrada(ActionEvent event) {
        if (produtoSelecionado == null) {
            mostrarAviso("Atenção", "Selecione um produto para registrar entrada.");
            return;
        }
        // TODO: Implementar registro de entrada de estoque
        mostrarAviso("Em desenvolvimento", "Funcionalidade em desenvolvimento.");
    }

    @FXML
    public void registrarSaida(ActionEvent event) {
        if (produtoSelecionado == null) {
            mostrarAviso("Atenção", "Selecione um produto para registrar saída.");
            return;
        }
        // TODO: Implementar registro de saída de estoque
        mostrarAviso("Em desenvolvimento", "Funcionalidade em desenvolvimento.");
    }

    @FXML
    public void editarItem(ActionEvent event) {
        atualizarProduto(event);
    }

    @FXML
    public void excluirItem(ActionEvent event) {
        excluirProduto(event);
    }

    @FXML
    public void gerarRelatorio(ActionEvent event) {
        // TODO: Implementar geração de relatório
        mostrarAviso("Em desenvolvimento", "Funcionalidade em desenvolvimento.");
    }
}