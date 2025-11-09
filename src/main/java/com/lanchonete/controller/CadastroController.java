package com.lanchonete.controller;

import com.lanchonete.dao.UsuarioDAO;
import com.lanchonete.model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CadastroController {

    // ========== FORMULÁRIO ==========
    @FXML private ComboBox<String> cbTipoUsuario;
    @FXML private TextField tfNome, tfUsername, tfEmail, tfTelefone, tfBI, tfEndereco, tfCargo;
    @FXML private PasswordField pfSenha, pfConfirmaSenha;
    @FXML private DatePicker dpDataAdmissao;
    @FXML private Spinner<Double> spnSalario;
    @FXML private Label lblDescricaoTipo, lblStatus;

    // Labels dos campos
    @FXML private Label lblNome, lblUsername, lblEmail, lblTelefone, lblBI, lblEndereco;
    @FXML private Label lblCargo, lblSenha, lblConfirmaSenha, lblDataAdmissao, lblSalario;

    // VBoxes dos grupos
    @FXML private VBox vboxBI, vboxEndereco, vboxAcesso, vboxProfissional;

    // Botões
    @FXML private Button btnCadastrar, btnLimpar, btnVoltar, btnAtualizar;

    // ========== TABELA ==========
    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, String> colId, colNome, colTipo, colTelefone;
    @FXML private TableColumn<Usuario, String> colEmail, colCargo, colSalario, colStatus;

    // Filtros e pesquisa
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TextField tfPesquisar;

    // Estatísticas
    @FXML private Label lblTotalUsuarios, lblTotalClientes, lblTotalFuncionarios, lblTotalAdmins;

    // ========== DADOS ==========
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    private Usuario usuarioEditando = null;

    // ========== INICIALIZAÇÃO ==========
    @FXML
    public void initialize() {
        configurarComboBoxes();
        configurarSpinner();
        configurarTabela();
        configurarListeners();
        atualizarTabela();

        // Selecionar CLIENTE por padrão
        cbTipoUsuario.setValue("CLIENTE");
        atualizarFormulario();
    }

    private void configurarComboBoxes() {
        // ComboBox de tipo de usuário
        cbTipoUsuario.getItems().addAll("CLIENTE", "FUNCIONARIO", "ADMIN");
        cbTipoUsuario.setOnAction(e -> atualizarFormulario());

        // ComboBox de filtro
        cbFiltroTipo.getItems().addAll("TODOS", "CLIENTE", "FUNCIONARIO", "ADMIN");
        cbFiltroTipo.setValue("TODOS");
    }

    private void configurarSpinner() {
        SpinnerValueFactory<Double> valueFactory =
                new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 1000000, 10000, 500);
        spnSalario.setValueFactory(valueFactory);
        spnSalario.setEditable(true);
    }

    private void configurarTabela() {
        // Configurar colunas
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getId())));

        colNome.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNome()));

        colTipo.setCellValueFactory(data ->
                new SimpleStringProperty(formatarTipo(data.getValue().getTipoUsuario())));

        colTelefone.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTelefone()));

        colEmail.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEmail() != null ?
                        data.getValue().getEmail() : "-"));

        colCargo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCargo() != null ?
                        data.getValue().getCargo() : "-"));

        colSalario.setCellValueFactory(data -> {
            Double salario = data.getValue().getSalario();
            if (salario != null && salario > 0) {
                return new SimpleStringProperty(String.format("%.2f MT", salario));
            }
            return new SimpleStringProperty("-");
        });

        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isAtivo() ? "✅ Ativo" : "❌ Inativo"));

        // Estilizar células de salário
        colSalario.setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold;");

        // Listener de seleção
        tblUsuarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        System.out.println("Selecionado: " + newSelection.getNome());
                    }
                }
        );
    }

    private void configurarListeners() {
        // Listener de pesquisa
        tfPesquisar.textProperty().addListener((obs, oldValue, newValue) -> filtrarTabela());
    }

    // ========== CONTROLE DO FORMULÁRIO ==========

    private void atualizarFormulario() {
        String tipo = cbTipoUsuario.getValue();
        limparCampos();

        // Atualizar descrição
        atualizarDescricaoTipo(tipo);

        // Resetar visibilidade
        setVisibilidade(vboxBI, false);
        setVisibilidade(vboxEndereco, false);
        setVisibilidade(vboxAcesso, false);
        setVisibilidade(vboxProfissional, false);

        switch (tipo) {
            case "CLIENTE":
                // Cliente: apenas nome e telefone
                configurarCamposCliente();
                break;

            case "FUNCIONARIO":
                // Funcionário: todos os dados + salário
                configurarCamposFuncionario();
                break;

            case "ADMIN":
                // Admin: todos os dados + salário
                configurarCamposAdmin();
                break;
        }
    }

    private void atualizarDescricaoTipo(String tipo) {
        switch (tipo) {
            case "CLIENTE":
                lblDescricaoTipo.setText(
                        "👤 Cliente: Acesso apenas ao Cardápio. " +
                                "Senha será o número de telefone."
                );
                lblDescricaoTipo.setStyle("-fx-text-fill: #4CAF50; -fx-font-size: 13px;");
                break;
            case "FUNCIONARIO":
                lblDescricaoTipo.setText(
                        "👨‍💼 Funcionário: Acesso a Estoque, Pagamentos e Reservas. " +
                                "Salário será exibido na tabela."
                );
                lblDescricaoTipo.setStyle("-fx-text-fill: #FF9800; -fx-font-size: 13px;");
                break;
            case "ADMIN":
                lblDescricaoTipo.setText(
                        "👑 Administrador: Acesso total ao sistema (exceto Cardápio). " +
                                "Salário será exibido na tabela."
                );
                lblDescricaoTipo.setStyle("-fx-text-fill: #9C27B0; -fx-font-size: 13px;");
                break;
        }
    }

    private void configurarCamposCliente() {
        // Campos obrigatórios para cliente
        tfNome.setPromptText("Nome completo do cliente");
        tfTelefone.setPromptText("Ex: 84 123 4567 (será usado como senha)");
    }

    private void configurarCamposFuncionario() {
        setVisibilidade(vboxBI, true);
        setVisibilidade(vboxEndereco, true);
        setVisibilidade(vboxAcesso, true);
        setVisibilidade(vboxProfissional, true);

        tfNome.setPromptText("Nome completo do funcionário");
        tfCargo.setPromptText("Ex: Atendente, Caixa, Cozinheiro");
        dpDataAdmissao.setValue(LocalDate.now());
    }

    private void configurarCamposAdmin() {
        setVisibilidade(vboxBI, true);
        setVisibilidade(vboxEndereco, true);
        setVisibilidade(vboxAcesso, true);
        setVisibilidade(vboxProfissional, true);

        tfNome.setPromptText("Nome completo do administrador");
        tfCargo.setPromptText("Ex: Gerente, Administrador Geral");
        dpDataAdmissao.setValue(LocalDate.now());
    }

    private void setVisibilidade(VBox vbox, boolean visivel) {
        if (vbox != null) {
            vbox.setVisible(visivel);
            vbox.setManaged(visivel);
        }
    }

    // ========== CADASTRO ==========

    @FXML
    private void cadastrarUsuario() {
        String tipo = cbTipoUsuario.getValue();

        if (!validarCampos(tipo)) {
            return;
        }

        Usuario usuario = criarUsuarioDoFormulario(tipo);

        if (usuarioDAO.cadastrarUsuario(usuario)) {
            mostrarSucesso("✅ Usuário cadastrado com sucesso!");
            limparCampos();
            atualizarTabela();
            // cbTipoUsuario.setValue("CLIENTE");
            atualizarFormulario();
        } else {
            mostrarErro("❌ Erro ao cadastrar usuário. Verifique os dados.");
        }
    }

    private Usuario criarUsuarioDoFormulario(String tipo) {
        Usuario usuario = new Usuario();
        usuario.setTipoUsuario(tipo);
        usuario.setNome(tfNome.getText().trim());
        usuario.setTelefone(tfTelefone.getText().trim());
        usuario.setAtivo(true);

        if ("CLIENTE".equals(tipo)) {
            // Para cliente, a senha é o telefone
            usuario.setSenha(tfTelefone.getText().trim().replaceAll("\\s+", ""));
        } else {
            // Para funcionário e admin
            usuario.setUsername(tfUsername.getText().trim());
            usuario.setEmail(tfEmail.getText().trim());
            usuario.setSenha(pfSenha.getText());
            usuario.setCpf(tfBI.getText().trim());
            usuario.setEndereco(tfEndereco.getText().trim());
            usuario.setCargo(tfCargo.getText().trim());
            usuario.setSalario(spnSalario.getValue());
            usuario.setDataAdmissao(dpDataAdmissao.getValue().toString());
        }

        return usuario;
    }

    // ========== VALIDAÇÃO ==========

    private boolean validarCampos(String tipo) {
        // Validação comum
        if (tfNome.getText().trim().isEmpty()) {
            mostrarErro("⚠️ Nome é obrigatório!");
            tfNome.requestFocus();
            return false;
        }

        if (tfTelefone.getText().trim().isEmpty()) {
            mostrarErro("⚠️ Telefone é obrigatório!");
            tfTelefone.requestFocus();
            return false;
        }

        if (!validarTelefoneMocambicano(tfTelefone.getText())) {
            mostrarErro("⚠️ Telefone moçambicano inválido!\nFormatos aceitos: 84 123 4567 ou 841234567");
            tfTelefone.requestFocus();
            return false;
        }

        // Validação específica para funcionário e admin
        if ("FUNCIONARIO".equals(tipo) || "ADMIN".equals(tipo)) {
            if (tfUsername.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Username é obrigatório!");
                tfUsername.requestFocus();
                return false;
            }

            if (usuarioDAO.usuarioExiste(tfUsername.getText())) {
                mostrarErro("⚠️ Username já existe no sistema!");
                tfUsername.requestFocus();
                return false;
            }

            if (tfEmail.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Email é obrigatório!");
                tfEmail.requestFocus();
                return false;
            }

            if (!validarEmail(tfEmail.getText())) {
                mostrarErro("⚠️ Email inválido!");
                tfEmail.requestFocus();
                return false;
            }

            if (pfSenha.getText().length() < 6) {
                mostrarErro("⚠️ Senha deve ter no mínimo 6 caracteres!");
                pfSenha.requestFocus();
                return false;
            }

            if (!pfSenha.getText().equals(pfConfirmaSenha.getText())) {
                mostrarErro("⚠️ As senhas não coincidem!");
                pfConfirmaSenha.requestFocus();
                return false;
            }

            if (tfCargo.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Cargo é obrigatório!");
                tfCargo.requestFocus();
                return false;
            }

            if (spnSalario.getValue() <= 0) {
                mostrarErro("⚠️ Salário deve ser maior que zero!");
                spnSalario.requestFocus();
                return false;
            }
        }

        return true;
    }

    private boolean validarTelefoneMocambicano(String telefone) {
        if (telefone == null || telefone.trim().isEmpty()) {
            return false;
        }

        String tel = telefone.replaceAll("\\s+", "");

        if (tel.startsWith("+258")) {
            tel = tel.substring(4);
        } else if (tel.startsWith("258")) {
            tel = tel.substring(3);
        }

        if (tel.length() != 9) {
            return false;
        }

        if (!tel.matches("^[87]\\d{8}$")) {
            return false;
        }

        String prefixo = tel.substring(0, 2);
        return prefixo.matches("^(82|83|84|85|87|71|72|73)$");
    }

    private boolean validarEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    // ========== TABELA ==========

    @FXML
    private void atualizarTabela() {
        List<Usuario> usuarios = usuarioDAO.listarTodos();
        listaUsuarios.clear();
        listaUsuarios.addAll(usuarios);
        tblUsuarios.setItems(listaUsuarios);

        atualizarEstatisticas();
    }

    @FXML
    private void filtrarTabela() {
        String filtroTipo = cbFiltroTipo.getValue();
        String pesquisa = tfPesquisar.getText().trim().toLowerCase();

        List<Usuario> usuarios = usuarioDAO.listarTodos();
        ObservableList<Usuario> filtrados = FXCollections.observableArrayList();

        for (Usuario u : usuarios) {
            // Filtro por tipo
            boolean matchTipo = "TODOS".equals(filtroTipo) ||
                    u.getTipoUsuario().equals(filtroTipo);

            // Filtro por pesquisa
            boolean matchPesquisa = pesquisa.isEmpty() ||
                    u.getNome().toLowerCase().contains(pesquisa) ||
                    (u.getEmail() != null && u.getEmail().toLowerCase().contains(pesquisa)) ||
                    (u.getTelefone() != null && u.getTelefone().contains(pesquisa)) ||
                    (u.getCargo() != null && u.getCargo().toLowerCase().contains(pesquisa));

            if (matchTipo && matchPesquisa) {
                filtrados.add(u);
            }
        }

        tblUsuarios.setItems(filtrados);
        atualizarEstatisticasCustom(filtrados);
    }

    private void atualizarEstatisticas() {
        atualizarEstatisticasCustom(listaUsuarios);
    }

    private void atualizarEstatisticasCustom(ObservableList<Usuario> lista) {
        int total = lista.size();
        int clientes = 0;
        int funcionarios = 0;
        int admins = 0;

        for (Usuario u : lista) {
            switch (u.getTipoUsuario()) {
                case "CLIENTE":
                    clientes++;
                    break;
                case "FUNCIONARIO":
                    funcionarios++;
                    break;
                case "ADMIN":
                    admins++;
                    break;
            }
        }

        lblTotalUsuarios.setText(String.valueOf(total));
        lblTotalClientes.setText(String.valueOf(clientes));
        lblTotalFuncionarios.setText(String.valueOf(funcionarios));
        lblTotalAdmins.setText(String.valueOf(admins));
    }

    // ========== EDIÇÃO ==========

    @FXML
    private void editarSelecionado() {
        Usuario selecionado = tblUsuarios.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAviso("⚠️ Selecione um usuário para editar!");
            return;
        }

        usuarioEditando = selecionado;
        preencherFormulario(selecionado);

        btnCadastrar.setVisible(false);
        btnCadastrar.setManaged(false);
        btnAtualizar.setVisible(true);
        btnAtualizar.setManaged(true);

        mostrarInfo("✏️ Editando: " + selecionado.getNome());
    }

    private void preencherFormulario(Usuario usuario) {
        cbTipoUsuario.setValue(usuario.getTipoUsuario());
        atualizarFormulario();

        tfNome.setText(usuario.getNome());
        tfTelefone.setText(usuario.getTelefone());

        if (!"CLIENTE".equals(usuario.getTipoUsuario())) {
            tfUsername.setText(usuario.getUsername());
            tfEmail.setText(usuario.getEmail());
            tfBI.setText(usuario.getCpf());
            tfEndereco.setText(usuario.getEndereco());
            tfCargo.setText(usuario.getCargo());

            if (usuario.getSalario() != null) {
                spnSalario.getValueFactory().setValue(usuario.getSalario());
            }

            if (usuario.getDataAdmissao() != null) {
                dpDataAdmissao.setValue(LocalDate.parse(usuario.getDataAdmissao()));
            }
        }
    }

    @FXML
    private void atualizarUsuario() {
        if (usuarioEditando == null) {
            mostrarErro("❌ Nenhum usuário em edição!");
            return;
        }

        String tipo = cbTipoUsuario.getValue();

        if (!validarCamposEdicao(tipo)) {
            return;
        }

        // Atualizar dados
        usuarioEditando.setNome(tfNome.getText().trim());
        usuarioEditando.setTelefone(tfTelefone.getText().trim());
        usuarioEditando.setTipoUsuario(tipo);

        if (!"CLIENTE".equals(tipo)) {
            usuarioEditando.setUsername(tfUsername.getText().trim());
            usuarioEditando.setEmail(tfEmail.getText().trim());
            usuarioEditando.setCpf(tfBI.getText().trim());
            usuarioEditando.setEndereco(tfEndereco.getText().trim());
            usuarioEditando.setCargo(tfCargo.getText().trim());
            usuarioEditando.setSalario(spnSalario.getValue());
            usuarioEditando.setDataAdmissao(dpDataAdmissao.getValue().toString());

            // Só atualiza senha se foi digitada nova
            if (!pfSenha.getText().isEmpty()) {
                if (pfSenha.getText().length() < 6) {
                    mostrarErro("⚠️ Senha deve ter no mínimo 6 caracteres!");
                    return;
                }
                if (!pfSenha.getText().equals(pfConfirmaSenha.getText())) {
                    mostrarErro("⚠️ As senhas não coincidem!");
                    return;
                }
                usuarioEditando.setSenha(pfSenha.getText());
            }
        }

        if (usuarioDAO.atualizarUsuario(usuarioEditando)) {
            mostrarSucesso("✅ Usuário atualizado com sucesso!");
            cancelarEdicao();
            atualizarTabela();
        } else {
            mostrarErro("❌ Erro ao atualizar usuário!");
        }
    }

    private boolean validarCamposEdicao(String tipo) {
        // Validação básica igual ao cadastro, mas senha é opcional
        if (tfNome.getText().trim().isEmpty()) {
            mostrarErro("⚠️ Nome é obrigatório!");
            return false;
        }

        if (tfTelefone.getText().trim().isEmpty()) {
            mostrarErro("⚠️ Telefone é obrigatório!");
            return false;
        }

        if (!validarTelefoneMocambicano(tfTelefone.getText())) {
            mostrarErro("⚠️ Telefone moçambicano inválido!");
            return false;
        }

        if (!"CLIENTE".equals(tipo)) {
            if (tfUsername.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Username é obrigatório!");
                return false;
            }

            if (tfEmail.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Email é obrigatório!");
                return false;
            }

            if (tfCargo.getText().trim().isEmpty()) {
                mostrarErro("⚠️ Cargo é obrigatório!");
                return false;
            }

            if (spnSalario.getValue() <= 0) {
                mostrarErro("⚠️ Salário deve ser maior que zero!");
                return false;
            }
        }

        return true;
    }

    private void cancelarEdicao() {
        usuarioEditando = null;
        btnCadastrar.setVisible(true);
        btnCadastrar.setManaged(true);
        btnAtualizar.setVisible(false);
        btnAtualizar.setManaged(false);
        limparCampos();
    }

    // ========== REMOÇÃO ==========

    @FXML
    private void removerSelecionado() {
        Usuario selecionado = tblUsuarios.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAviso("⚠️ Selecione um usuário para remover!");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Remoção");
        confirmacao.setHeaderText("Deseja realmente remover este usuário?");
        confirmacao.setContentText(
                "Nome: " + selecionado.getNome() + "\n" +
                        "Tipo: " + formatarTipo(selecionado.getTipoUsuario()) + "\n\n" +
                        "Esta ação não pode ser desfeita!"
        );

        Optional<ButtonType> resultado = confirmacao.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (usuarioDAO.removerUsuario(selecionado.getId())) {
                mostrarSucesso("✅ Usuário removido com sucesso!");
                atualizarTabela();
            } else {
                mostrarErro("❌ Erro ao remover usuário!");
            }
        }
    }

    @FXML
    private void toggleStatus() {
        Usuario selecionado = tblUsuarios.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAviso("⚠️ Selecione um usuário!");
            return;
        }

        boolean novoStatus = !selecionado.isAtivo();
        selecionado.setAtivo(novoStatus);

        if (usuarioDAO.atualizarUsuario(selecionado)) {
            String status = novoStatus ? "ativado" : "desativado";
            mostrarSucesso("✅ Usuário " + status + " com sucesso!");
            atualizarTabela();
        } else {
            mostrarErro("❌ Erro ao alterar status!");
        }
    }

    // ========== UTILITÁRIOS ==========

    @FXML
    private void limparCampos() {
        tfNome.clear();
        tfUsername.clear();
        tfEmail.clear();
        tfTelefone.clear();
        tfBI.clear();
        tfEndereco.clear();
        tfCargo.clear();
        pfSenha.clear();
        pfConfirmaSenha.clear();
        dpDataAdmissao.setValue(LocalDate.now());
        spnSalario.getValueFactory().setValue(10000.0);

        if (usuarioEditando != null) {
            cancelarEdicao();
        }
    }

    private String formatarTipo(String tipo) {
        switch (tipo) {
            case "CLIENTE":
                return "👤 Cliente";
            case "FUNCIONARIO":
                return "👨‍💼 Funcionário";
            case "ADMIN":
                return "👑 Admin";
            default:
                return tipo;
        }
    }

    // ========== MENSAGENS ==========

    private void mostrarSucesso(String mensagem) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
    }

    private void mostrarErro(String mensagem) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarAviso(String mensagem) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensagem) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
    }

    // ========== NAVEGAÇÃO ==========

    @FXML
    private void voltar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/lanchonete/view/Menu.fxml")
            );
            Parent root = loader.load();

            Scene scene = new Scene(root);

            String css = Objects.requireNonNull(
                    getClass().getResource("/com/lanchonete/css/style.css")
            ).toExternalForm();
            scene.getStylesheets().add(css);

            Stage stage = (Stage) btnVoltar.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Sistema Lanchonete - Menu Principal");
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            mostrarErro("❌ Erro ao voltar para o menu!");
        }
    }
}