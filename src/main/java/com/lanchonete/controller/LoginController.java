package com.lanchonete.controller;

import com.lanchonete.dao.UsuarioDAO;
import com.lanchonete.model.Usuario;
import com.lanchonete.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LoginController {

    @FXML private TextField usuarioField;
    @FXML private PasswordField senhaField;
    @FXML private Label statusLabel;
    @FXML private Button btnLogin;
    @FXML private Button btnVoltar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void initialize() {
        if (statusLabel != null) {
            statusLabel.setText("");
        }

        Platform.runLater(() -> {
            if (usuarioField != null) {
                usuarioField.requestFocus();
            }
        });
    }

    /**
     * Método de Login com redirecionamento inteligente
     */
    @FXML
    public void login() {
        String username = usuarioField.getText().trim();
        String senha = senhaField.getText().trim();

        if (username.isEmpty() || senha.isEmpty()) {
            mostrarStatus("Por favor, preencha todos os campos!", "error");
            return;
        }

        Usuario usuario = usuarioDAO.autenticar(username, senha);

        if (usuario != null) {
            SessionManager.setUsuarioLogado(usuario);
            mostrarStatus("Login realizado com sucesso!", "success");

            System.out.println("═══════════════════════════════════════");
            System.out.println("✅ UTILIZADOR LOGADO COM SUCESSO");
            System.out.println("═══════════════════════════════════════");
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("Tipo Original: '" + usuario.getTipoUsuario() + "'");
            System.out.println("Tipo Normalizado: '" + normalizarTipo(usuario.getTipoUsuario()) + "'");
            System.out.println("═══════════════════════════════════════");

            // Aguardar 500ms e redirecionar
            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> redirecionarPorPerfil(usuario));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } else {
            mostrarStatus("Utilizador ou senha inválidos!", "error");
            senhaField.clear();
            senhaField.requestFocus();
        }
    }

    /**
     * NORMALIZA O TIPO DO USUÁRIO
     * Remove espaços, acentos e converte para maiúsculas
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
     * Redireciona o usuário para a tela apropriada baseado no perfil
     *
     * CLIENTE → Cardápio direto
     * FUNCIONÁRIO → Menu (com acesso a Estoque, Pagamento, Reservas)
     * ADMIN → Menu (com acesso total menos Cardápio)
     */
    private void redirecionarPorPerfil(Usuario usuario) {
        String tipoOriginal = usuario.getTipoUsuario();
        String tipo = normalizarTipo(tipoOriginal);

        System.out.println("🔍 DEBUG REDIRECIONAMENTO:");
        System.out.println("   Tipo Original: '" + tipoOriginal + "'");
        System.out.println("   Tipo Normalizado: '" + tipo + "'");

        // Usar equals() em vez de switch para maior flexibilidade
        if (tipo.equals("CLIENTE")) {
            System.out.println("➡️ Redirecionando para CARDÁPIO");
            abrirTela("/com/lanchonete/view/cardapio.fxml",
                    "Cardápio - Doces e Salgados");
        }
        else if (tipo.equals("FUNCIONARIO") || tipo.equals("FUNCIONARIO")) {
            System.out.println("➡️ Redirecionando FUNCIONÁRIO para MENU");
            abrirTela("/com/lanchonete/view/Menu.fxml",
                    "Sistema Lanchonete - Menu Principal");
        }
        else if (tipo.equals("ADMIN") || tipo.equals("ADMINISTRADOR")) {
            System.out.println("➡️ Redirecionando ADMIN para MENU");
            abrirTela("/com/lanchonete/view/Menu.fxml",
                    "Sistema Lanchonete - Menu Principal");
        }
        else {
            System.err.println("⚠️ TIPO DESCONHECIDO: '" + tipo + "'");
            System.err.println("   Verifique o banco de dados!");
            mostrarStatus("Tipo de usuário desconhecido: " + tipoOriginal, "error");
        }
    }

    /**
     * Abre uma tela e fecha a atual
     */
    private void abrirTela(String fxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            Stage stage = new Stage();
            Scene scene = new Scene(root);

            String css = Objects.requireNonNull(
                    getClass().getResource("/com/lanchonete/css/style.css")
            ).toExternalForm();
            scene.getStylesheets().add(css);

            stage.setTitle(titulo);
            stage.setScene(scene);
            stage.setMaximized(true);

            // Fechar janela de login
            Stage currentStage = (Stage) btnLogin.getScene().getWindow();
            currentStage.close();

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarStatus("Erro ao abrir a tela!", "error");
        } catch (NullPointerException e) {
            e.printStackTrace();
            mostrarStatus("Arquivo CSS não encontrado!", "error");
        }
    }

    /**
     * Mostra mensagem de status na tela
     */
    private void mostrarStatus(String mensagem, String tipo) {
        if (statusLabel != null) {
            statusLabel.setText(mensagem);

            statusLabel.getStyleClass().removeAll("status-success", "status-error");
            if ("success".equals(tipo)) {
                statusLabel.getStyleClass().add("status-success");
            } else if ("error".equals(tipo)) {
                statusLabel.getStyleClass().add("status-error");
            }
        }
    }

    /**
     * Método de voltar
     */
    @FXML
    private void voltar() {
        Stage currentStage = (Stage) btnVoltar.getScene().getWindow();
        currentStage.close();
    }
}