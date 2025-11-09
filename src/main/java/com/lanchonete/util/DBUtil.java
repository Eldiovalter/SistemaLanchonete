    package com.lanchonete.util;

    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.SQLException;

    public class DBUtil {

        private static final String URL = "jdbc:mysql://localhost:3306/lanchonete_db?useSSL=false&serverTimezone=UTC";
        private static final String USER = "root"; // usuário do XAMPP
        private static final String PASSWORD = ""; // senha do XAMPP

        // Obter conexão com o banco de dados
        public static Connection getConnection() throws SQLException {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver"); // driver MySQL
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

                if (conn != null) {
                    System.out.println("✅ Conexão com o banco estabelecida com sucesso!");
                }
                return conn;

            } catch (ClassNotFoundException e) {
                System.err.println("❌ Driver MySQL não encontrado!");
                throw new SQLException("Driver não encontrado", e);
            } catch (SQLException e) {
                System.err.println("❌ Erro ao conectar ao banco!");
                System.err.println("Mensagem: " + e.getMessage());
                throw e;
            }
        }

        // Testar conexão
        public static void testarConexao() {
            try (Connection conn = getConnection()) {
                if (conn != null) System.out.println("✅ Teste de conexão bem-sucedido!");
            } catch (SQLException e) {
                System.out.println("❌ Teste de conexão falhou!");
                e.printStackTrace();
            }
        }
    }
