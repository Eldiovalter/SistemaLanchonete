package com.lanchonete;

import com.lanchonete.util.DBUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Conecta ao banco de dados
        DBUtil.getConnection();

        // Carrega a tela de login
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/lanchonete/view/login.fxml"));
        Scene scene = new Scene(loader.load());

        // Aplica o CSS universal
        scene.getStylesheets().add(getClass().getResource("/com/lanchonete/css/style.css").toExternalForm());

        // Configura a janela
        stage.setTitle("Doces e Salgados - Login");
        stage.setScene(scene);

        // Centraliza e ajusta o tamanho conforme o FXML
        stage.sizeToScene();
        stage.centerOnScreen();

        // Travar redimensionamento para manter layout perfeito
        stage.setResizable(false);

        // Mostra a janela
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}