package com.lanchonete.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/lanchonete_bd";
    private static final String USER = "root"; // seu usuário do MySQL
    private static final String PASSWORD = "";  // coloque sua senha aqui (se não tiver, deixe vazio)

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Conexão bem-sucedida com o banco de dados!");
            return conn;
        } catch (SQLException e) {
            System.out.println("❌ Erro ao conectar DB: " + e.getMessage());
            return null;
        }
    }
}
