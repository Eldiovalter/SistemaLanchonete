package com.lanchonete.dao;

import com.lanchonete.model.Usuario;
import com.lanchonete.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // ========== AUTENTICAÇÃO ==========

    public Usuario autenticar(String usernameOuTelefone, String senha) {
        String sql = "SELECT * FROM usuarios WHERE (username = ? OR telefone = ?) " +
                "AND senha = ? AND ativo = true";

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║         USUARIO DAO - AUTENTICAÇÃO                ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("🔍 Username/Telefone: " + usernameOuTelefone);
        System.out.println("🔐 Senha: " + senha);
        System.out.println("📝 SQL: " + sql);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usernameOuTelefone);
            stmt.setString(2, usernameOuTelefone);
            stmt.setString(3, senha);

            System.out.println("⏳ Executando query...");
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Usuário encontrado no banco!");

                // Debug ANTES de extrair
                System.out.println("\n📊 DADOS BRUTOS DO RESULTSET:");
                System.out.println("   - id: " + rs.getInt("id"));
                System.out.println("   - nome: " + rs.getString("nome"));
                System.out.println("   - username: " + rs.getString("username"));
                System.out.println("   - tipo_usuario RAW: '" + rs.getString("tipo_usuario") + "'");
                System.out.println("   - tipo_usuario Length: " + rs.getString("tipo_usuario").length());

                String tipoRaw = rs.getString("tipo_usuario");
                System.out.print("   - Caracteres: ");
                for (char c : tipoRaw.toCharArray()) {
                    System.out.print("[" + c + ":" + (int)c + "] ");
                }
                System.out.println();

                // Extrair usuário
                Usuario usuario = extrairUsuarioDoResultSet(rs);

                // Debug DEPOIS de extrair
                System.out.println("\n📦 OBJETO USUARIO CRIADO:");
                System.out.println("   - ID: " + usuario.getId());
                System.out.println("   - Nome: " + usuario.getNome());
                System.out.println("   - Username: " + usuario.getUsername());
                System.out.println("   - TipoUsuario: '" + usuario.getTipoUsuario() + "'");
                System.out.println("   - TipoUsuario Length: " + usuario.getTipoUsuario().length());

                System.out.println("\n✅ Autenticação bem-sucedida: " + usuario.getNome());
                System.out.println("╚═══════════════════════════════════════════════════╝\n");

                return usuario;
            } else {
                System.out.println("❌ Nenhum usuário encontrado com essas credenciais");
                System.out.println("╚═══════════════════════════════════════════════════╝\n");
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao autenticar: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // ========== UTILITÁRIOS ==========

    private Usuario extrairUsuarioDoResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();

        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setUsername(rs.getString("username"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setTelefone(rs.getString("telefone"));
        usuario.setCpf(rs.getString("cpf"));
        usuario.setEndereco(rs.getString("endereco"));

        // ⚠️ CRÍTICO: Aqui é onde o tipo é definido
        String tipoUsuario = rs.getString("tipo_usuario");
        System.out.println("🔍 extrairUsuarioDoResultSet() - tipo_usuario: '" + tipoUsuario + "'");
        usuario.setTipoUsuario(tipoUsuario);

        usuario.setCargo(rs.getString("cargo"));

        double salario = rs.getDouble("salario");
        if (!rs.wasNull()) {
            usuario.setSalario(salario);
        }

        usuario.setDataAdmissao(rs.getString("data_admissao"));
        usuario.setAtivo(rs.getBoolean("ativo"));

        return usuario;
    }

    // ========== CREATE ==========

    public boolean cadastrarUsuario(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, username, email, senha, telefone, cpf, " +
                "endereco, tipo_usuario, cargo, salario, data_admissao, ativo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getUsername());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getSenha());
            stmt.setString(5, usuario.getTelefone());
            stmt.setString(6, usuario.getCpf());
            stmt.setString(7, usuario.getEndereco());
            stmt.setString(8, usuario.getTipoUsuario());
            stmt.setString(9, usuario.getCargo());

            if (usuario.getSalario() != null) {
                stmt.setDouble(10, usuario.getSalario());
            } else {
                stmt.setNull(10, Types.DOUBLE);
            }

            stmt.setString(11, usuario.getDataAdmissao());
            stmt.setBoolean(12, usuario.isAtivo());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("✅ Usuário cadastrado: " + usuario.getNome());
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao cadastrar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ========== READ ==========

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id DESC";

        try (Connection conn =DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Usuario usuario = extrairUsuarioDoResultSet(rs);
                usuarios.add(usuario);
            }

            System.out.println("📋 Total de usuários carregados: " + usuarios.size());

        } catch (SQLException e) {
            System.err.println("❌ Erro ao listar usuários: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarios;
    }

    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairUsuarioDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao buscar usuário por ID: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public Usuario buscarPorUsername(String username) {
        String sql = "SELECT * FROM usuarios WHERE username = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairUsuarioDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao buscar usuário por username: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Usuario> listarPorTipo(String tipo) {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE tipo_usuario = ? ORDER BY nome";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipo);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Usuario usuario = extrairUsuarioDoResultSet(rs);
                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao listar usuários por tipo: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarios;
    }

    // ========== UPDATE ==========

    public boolean atualizarUsuario(Usuario usuario) {
        String sql = "UPDATE usuarios SET nome = ?, username = ?, email = ?, " +
                "telefone = ?, cpf = ?, endereco = ?, tipo_usuario = ?, " +
                "cargo = ?, salario = ?, data_admissao = ?, ativo = ? " +
                "WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getUsername());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getTelefone());
            stmt.setString(5, usuario.getCpf());
            stmt.setString(6, usuario.getEndereco());
            stmt.setString(7, usuario.getTipoUsuario());
            stmt.setString(8, usuario.getCargo());

            if (usuario.getSalario() != null) {
                stmt.setDouble(9, usuario.getSalario());
            } else {
                stmt.setNull(9, Types.DOUBLE);
            }

            stmt.setString(10, usuario.getDataAdmissao());
            stmt.setBoolean(11, usuario.isAtivo());
            stmt.setInt(12, usuario.getId());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("✅ Usuário atualizado: " + usuario.getNome());
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao atualizar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public boolean atualizarSenha(int id, String novaSenha) {
        String sql = "UPDATE usuarios SET senha = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, novaSenha);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erro ao atualizar senha: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ========== DELETE ==========

    public boolean removerUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("✅ Usuário removido com ID: " + id);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao remover usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ========== VALIDAÇÕES ==========

    public boolean usuarioExiste(String username) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE username = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao verificar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao verificar email: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ========== ESTATÍSTICAS ==========

    public int contarPorTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE tipo_usuario = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao contar usuários: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public int contarTotal() {
        String sql = "SELECT COUNT(*) FROM usuarios";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao contar total de usuários: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public double calcularFolhaPagamento() {
        String sql = "SELECT SUM(salario) FROM usuarios " +
                "WHERE (tipo_usuario = 'FUNCIONARIO' OR tipo_usuario = 'ADMIN') " +
                "AND ativo = true";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao calcular folha de pagamento: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    // ========== RELATÓRIOS ==========

    public List<Usuario> listarFuncionariosAtivos() {
        String sql = "SELECT * FROM usuarios WHERE tipo_usuario = 'FUNCIONARIO' " +
                "AND ativo = true ORDER BY nome";

        List<Usuario> funcionarios = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                funcionarios.add(extrairUsuarioDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao listar funcionários ativos: " + e.getMessage());
            e.printStackTrace();
        }

        return funcionarios;
    }

    public List<Usuario> listarAdminsAtivos() {
        String sql = "SELECT * FROM usuarios WHERE tipo_usuario = 'ADMIN' " +
                "AND ativo = true ORDER BY nome";

        List<Usuario> admins = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                admins.add(extrairUsuarioDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao listar admins ativos: " + e.getMessage());
            e.printStackTrace();
        }

        return admins;
    }

    public List<Usuario> buscarPorNome(String nome) {
        String sql = "SELECT * FROM usuarios WHERE nome LIKE ? ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                usuarios.add(extrairUsuarioDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erro ao buscar por nome: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarios;
    }
}