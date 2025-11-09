package com.lanchonete.util;

import com.lanchonete.model.Usuario;

/**
 * Classe para gerenciar a sessão do usuário logado
 * Armazena informações do usuário durante a sessão ativa
 */
public class SessionManager {

    private static int usuarioId;
    private static String nomeUsuario;
    private static String tipoUsuario;
    private static String email;

    /**
     * Define as informações do usuário logado (versão com parâmetros individuais)
     */
    public static void setUsuarioLogado(int id, String nome, String tipo, String emailUsuario) {
        usuarioId = id;
        nomeUsuario = nome;
        tipoUsuario = tipo;
        email = emailUsuario;

        System.out.println("\n╔═══════════════════════════════════════════════════╗");
        System.out.println("║         SESSION MANAGER - SET USUARIO             ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
        System.out.println("✅ ID: " + usuarioId);
        System.out.println("✅ Nome: " + nomeUsuario);
        System.out.println("✅ Tipo: '" + tipoUsuario + "'");
        System.out.println("✅ Email: " + email);
        System.out.println("╚═══════════════════════════════════════════════════╝\n");
    }

    /**
     * Define as informações do usuário logado (versão com objeto Usuario)
     */
    public static void setUsuarioLogado(Usuario usuario) {
        if (usuario != null) {
            usuarioId = usuario.getId();
            nomeUsuario = usuario.getNome();
            tipoUsuario = usuario.getTipoUsuario(); // ✅ AQUI está armazenando o tipo
            email = usuario.getEmail() != null ? usuario.getEmail() : "";

            System.out.println("\n╔═══════════════════════════════════════════════════╗");
            System.out.println("║      SESSION MANAGER - SET USUARIO (OBJETO)       ║");
            System.out.println("╚═══════════════════════════════════════════════════╝");
            System.out.println("✅ ID: " + usuarioId);
            System.out.println("✅ Nome: " + nomeUsuario);
            System.out.println("✅ Tipo RAW: '" + tipoUsuario + "'");
            System.out.println("✅ Tipo Length: " + (tipoUsuario != null ? tipoUsuario.length() : "NULL"));
            System.out.println("✅ Email: " + email);

            // Debug de cada caractere
            if (tipoUsuario != null) {
                System.out.print("🔤 Caracteres do Tipo: ");
                for (char c : tipoUsuario.toCharArray()) {
                    System.out.print("[" + c + ":" + (int)c + "] ");
                }
                System.out.println();
            }
            System.out.println("╚═══════════════════════════════════════════════════╝\n");
        } else {
            System.err.println("⚠️ SessionManager.setUsuarioLogado() recebeu Usuario NULL!");
        }
    }

    /**
     * Retorna o ID do usuário logado
     */
    public static int getUsuarioId() {
        return usuarioId;
    }

    /**
     * Retorna o nome do usuário logado
     */
    public static String getNomeUsuario() {
        return nomeUsuario != null ? nomeUsuario : "Usuário";
    }

    /**
     * Retorna o tipo do usuário logado
     * ❌ REMOVIDO O VALOR PADRÃO "Cliente" - Agora retorna NULL se não houver tipo
     */
    public static String getTipoUsuario() {
        System.out.println("🔍 SessionManager.getTipoUsuario() chamado!");
        System.out.println("   Valor armazenado: '" + tipoUsuario + "'");

        if (tipoUsuario == null) {
            System.err.println("⚠️ TIPO DE USUÁRIO É NULL!");
            return "";  // Retorna string vazia em vez de "Cliente"
        }

        return tipoUsuario;
    }

    /**
     * Retorna o email do usuário logado
     */
    public static String getEmail() {
        return email;
    }

    /**
     * Verifica se há um usuário logado
     */
    public static boolean isLogado() {
        boolean logado = usuarioId > 0 && tipoUsuario != null && !tipoUsuario.isEmpty();
        System.out.println("🔍 SessionManager.isLogado(): " + logado);
        System.out.println("   - usuarioId: " + usuarioId);
        System.out.println("   - tipoUsuario: '" + tipoUsuario + "'");
        return logado;
    }

    /**
     * Verifica se o usuário é Admin
     */
    public static boolean isAdmin() {
        return tipoUsuario != null &&
                (tipoUsuario.equalsIgnoreCase("Admin") ||
                        tipoUsuario.equalsIgnoreCase("ADMIN") ||
                        tipoUsuario.equalsIgnoreCase("Administrador"));
    }

    /**
     * Verifica se o usuário é Funcionário
     */
    public static boolean isFuncionario() {
        return tipoUsuario != null &&
                (tipoUsuario.equalsIgnoreCase("Funcionário") ||
                        tipoUsuario.equalsIgnoreCase("Funcionario") ||
                        tipoUsuario.equalsIgnoreCase("FUNCIONARIO"));
    }

    /**
     * Verifica se o usuário é Cliente
     */
    public static boolean isCliente() {
        return tipoUsuario != null &&
                (tipoUsuario.equalsIgnoreCase("Cliente") ||
                        tipoUsuario.equalsIgnoreCase("CLIENTE"));
    }

    /**
     * Limpa a sessão ao fazer logout
     */
    public static void limparSessao() {
        System.out.println("🔴 SessionManager.limparSessao() - Limpando dados do usuário");
        usuarioId = 0;
        nomeUsuario = null;
        tipoUsuario = null;
        email = null;
    }

    /**
     * Retorna informações da sessão como String (para debug)
     */
    public static String getInfoSessao() {
        return String.format("Usuário: %s (ID: %d) - Tipo: %s - Email: %s",
                nomeUsuario, usuarioId, tipoUsuario, email);
    }

    /**
     * Retorna o objeto Usuario completo (se necessário)
     */
    public static Usuario getUsuarioLogado() {
        if (isLogado()) {
            Usuario usuario = new Usuario();
            usuario.setId(usuarioId);
            usuario.setNome(nomeUsuario);
            usuario.setTipoUsuario(tipoUsuario);
            usuario.setEmail(email);
            return usuario;
        }
        return null;
    }
}