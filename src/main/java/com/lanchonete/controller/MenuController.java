package com.lanchonete.controller;

import com.lanchonete.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MenuController {

    @FXML private Label bemVindoLabel, lblTipoUsuario;

    // Botões do menu lateral
    @FXML private Button btnCardapio, btnEstoque, btnCadastro, btnPagamento, btnHistorico, btnReservas;

    // Botões dos cards
    @FXML private Button btnCardapioCard, btnEstoqueCard, btnCadastroCard;
    @FXML private Button btnPagamentoCard, btnHistoricoCard, btnReservasCard;

    @FXML
    public void initialize() {
        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║           MENU CONTROLLER - INITIALIZE            ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");

        if (SessionManager.isLogado()) {
            System.out.println("✅ Usuário está logado");
            System.out.println("📋 Nome: " + SessionManager.getNomeUsuario());
            System.out.println("🔑 Tipo RAW: '" + SessionManager.getTipoUsuario() + "'");
            System.out.println("📏 Tamanho: " + SessionManager.getTipoUsuario().length());

            // Mostrar cada caractere
            String tipo = SessionManager.getTipoUsuario();
            System.out.print("🔤 Caracteres: ");
            for (char c : tipo.toCharArray()) {
                System.out.print("[" + c + ":" + (int)c + "] ");
            }
            System.out.println();

            configurarInterface();
            controlarAcessoBotoes();
        } else {
            mostrarErro("Erro", "Usuário não está logado!");
        }
    }

    private void configurarInterface() {
        if (bemVindoLabel != null) {
            bemVindoLabel.setText("Bem-vindo, " + SessionManager.getNomeUsuario() + "!");
        }

        if (lblTipoUsuario != null) {
            String tipoFormatado = formatarTipoUsuario(SessionManager.getTipoUsuario());
            lblTipoUsuario.setText("Tipo: " + tipoFormatado);
        }
    }

    /**
     * NORMALIZA O TIPO DO USUÁRIO (igual ao LoginController)
     */
    private String normalizarTipo(String tipo) {
        if (tipo == null) return "";

        return tipo.trim()
                .toUpperCase()
                .replace("Á", "A")
                .replace("É", "E")
                .replace("Í", "I")
                .replace("Ó", "O")
                .replace("Ú", "U")
                .replace("Ã", "A")
                .replace("Õ", "O")
                .replace("Â", "A")
                .replace("Ê", "E")
                .replace("Ô", "O")
                .replace("Ç", "C");
    }

    /**
     * CONTROLE DE ACESSO POR PERFIL
     *
     * CLIENTE: Apenas Cardápio
     * FUNCIONÁRIO: Estoque, Pagamento, Reservas
     * ADMIN: Tudo menos Cardápio (Estoque, Cadastro, Pagamento, Histórico, Reservas)
     */
    private void controlarAcessoBotoes() {
        String tipoOriginal = SessionManager.getTipoUsuario();
        String tipo = normalizarTipo(tipoOriginal);

        System.out.println("🔍 CONTROLE DE ACESSO:");
        System.out.println("   Tipo Original: '" + tipoOriginal + "'");
        System.out.println("   Tipo Normalizado: '" + tipo + "'");

        // Usar equals() para comparação
        if (tipo.equals("CLIENTE")) {
            // ✅ Cliente: APENAS Cardápio
            habilitarBotao(btnCardapio, btnCardapioCard, true);
            habilitarBotao(btnEstoque, btnEstoqueCard, false);
            habilitarBotao(btnCadastro, btnCadastroCard, false);
            habilitarBotao(btnPagamento, btnPagamentoCard, false);
            habilitarBotao(btnHistorico, btnHistoricoCard, false);
            habilitarBotao(btnReservas, btnReservasCard, false);
        }
        else if (tipo.equals("FUNCIONARIO")) {
            // ✅ Funcionário: Estoque, Pagamento, Reservas
            habilitarBotao(btnCardapio, btnCardapioCard, false);
            habilitarBotao(btnEstoque, btnEstoqueCard, true);
            habilitarBotao(btnCadastro, btnCadastroCard, false);
            habilitarBotao(btnPagamento, btnPagamentoCard, true);
            habilitarBotao(btnHistorico, btnHistoricoCard, false);
            habilitarBotao(btnReservas, btnReservasCard, true);
        }
        else if (tipo.equals("ADMIN") || tipo.equals("ADMINISTRADOR")) {
            // ✅ Admin: TUDO menos Cardápio
            habilitarBotao(btnCardapio, btnCardapioCard, false);
            habilitarBotao(btnEstoque, btnEstoqueCard, true);
            habilitarBotao(btnCadastro, btnCadastroCard, true);
            habilitarBotao(btnPagamento, btnPagamentoCard, true);
            habilitarBotao(btnHistorico, btnHistoricoCard, true);
            habilitarBotao(btnReservas, btnReservasCard, true);
        }
        else {
            System.err.println("⚠️ TIPO DESCONHECIDO: '" + tipo + "'");
            desabilitarTodosBotoes();
        }
    }

    /**
     * Habilita ou desabilita um botão (tanto do menu lateral quanto do card)
     */
    private void habilitarBotao(Button btnMenu, Button btnCard, boolean habilitar) {
        // Controlar botão do menu lateral
        if (btnMenu != null) {
            btnMenu.setDisable(!habilitar);
            btnMenu.setVisible(habilitar);
            btnMenu.setManaged(habilitar);

            if (!habilitar) {
                btnMenu.setStyle("-fx-opacity: 0.4; -fx-cursor: not-allowed;");
            } else {
                btnMenu.setStyle("");
            }
        }

        // Controlar botão do card
        if (btnCard != null) {
            btnCard.setDisable(!habilitar);
            btnCard.setVisible(habilitar);
            btnCard.setManaged(habilitar);

            if (!habilitar) {
                btnCard.setStyle("-fx-opacity: 0.4; -fx-cursor: not-allowed;");
            } else {
                btnCard.setStyle("");
            }
        }
    }

    private void desabilitarTodosBotoes() {
        habilitarBotao(btnCardapio, btnCardapioCard, false);
        habilitarBotao(btnEstoque, btnEstoqueCard, false);
        habilitarBotao(btnCadastro, btnCadastroCard, false);
        habilitarBotao(btnPagamento, btnPagamentoCard, false);
        habilitarBotao(btnHistorico, btnHistoricoCard, false);
        habilitarBotao(btnReservas, btnReservasCard, false);
    }

    private String formatarTipoUsuario(String tipo) {
        String tipoNormalizado = normalizarTipo(tipo);

        if (tipoNormalizado.equals("ADMIN") || tipoNormalizado.equals("ADMINISTRADOR")) {
            return "👑 Administrador";
        } else if (tipoNormalizado.equals("FUNCIONARIO")) {
            return "👨‍💼 Funcionário";
        } else if (tipoNormalizado.equals("CLIENTE")) {
            return "👤 Cliente";
        } else {
            return tipo;
        }
    }

    // ===============================================================
    // NAVEGAÇÃO COM VERIFICAÇÃO DE ACESSO
    // ===============================================================

    @FXML
    private void abrirCardapio(ActionEvent event) {
        if (temAcesso("CLIENTE")) {
            carregarTela("/com/lanchonete/view/cardapio.fxml", "Cardápio - Doces e Salgados", event);
        }
    }

    @FXML
    private void abrirEstoque(ActionEvent event) {
        if (temAcesso("FUNCIONARIO", "ADMIN")) {
            carregarTela("/com/lanchonete/view/estoque.fxml", "Estoque - Doces e Salgados", event);
        }
    }

    @FXML
    private void abrirCadastro(ActionEvent event) {
        if (temAcesso("ADMIN")) {
            carregarTela("/com/lanchonete/view/cadastro.fxml", "Cadastro de Usuários", event);
        }
    }

    @FXML
    private void abrirPagamentos(ActionEvent event) {
        if (temAcesso("FUNCIONARIO", "ADMIN")) {
            carregarTela("/com/lanchonete/view/Pagamento.fxml", "Pagamento - Doces e Salgados", event);
        }
    }

    @FXML
    private void abrirHistorico(ActionEvent event) {
        if (temAcesso("ADMIN")) {
            carregarTela("/com/lanchonete/view/historico.fxml", "Histórico - Doces e Salgados", event);
        }
    }

    @FXML
    private void abrirReservas(ActionEvent event) {
        if (temAcesso("FUNCIONARIO", "ADMIN")) {
            carregarTela("/com/lanchonete/view/reservas.fxml", "Reservas - Doces e Salgados", event);
        }
    }

    @FXML
    private void sair(ActionEvent event) {
        SessionManager.limparSessao();
        carregarTela("/com/lanchonete/view/login.fxml", "Login - Doces e Salgados", event);
    }

    // ===============================================================
    // VERIFICAÇÃO DE ACESSO - USANDO SessionManager
    // ===============================================================

    /**
     * Verifica se o usuário tem permissão para acessar determinado módulo
     */
    private boolean temAcesso(String... tiposPermitidos) {
        String tipoOriginal = SessionManager.getTipoUsuario();
        String tipoUsuario = normalizarTipo(tipoOriginal);

        if (tipoUsuario == null || tipoUsuario.isEmpty()) {
            mostrarErro("Erro", "Tipo de usuário não encontrado!");
            return false;
        }

        // Verificar se o tipo do usuário está na lista de permitidos
        for (String tipo : tiposPermitidos) {
            String tipoPermitidoNormalizado = normalizarTipo(tipo);
            if (tipoPermitidoNormalizado.equals(tipoUsuario)) {
                return true;
            }
        }

        // Usuário não tem permissão
        mostrarErro("Acesso Negado",
                "Você não tem permissão para acessar este módulo!\n\n" +
                        "Seu perfil: " + formatarTipoUsuario(tipoOriginal));

        return false;
    }

    // ===============================================================
    // CARREGAMENTO DE TELAS
    // ===============================================================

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
            stage.setMaximized(true);

        } catch (IOException e) {
            mostrarErro("Erro ao carregar tela", e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarErro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}