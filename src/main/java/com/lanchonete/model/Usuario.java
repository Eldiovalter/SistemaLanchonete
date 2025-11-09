package com.lanchonete.model;

public class Usuario {
    private int id;
    private String nome;
    private String username;
    private String email;
    private String senha;
    private String telefone;
    private String cpf;
    private String endereco;
    private String tipoUsuario; // CLIENTE, FUNCIONARIO, ADMIN
    private String cargo;
    private Double salario;
    private String dataAdmissao;
    private boolean ativo;

    // ========== CONSTRUTORES ==========

    public Usuario() {
        this.ativo = true;
    }

    public Usuario(String nome, String username, String email, String senha, String tipoUsuario) {
        this.nome = nome;
        this.username = username;
        this.email = email;
        this.senha = senha;
        this.tipoUsuario = tipoUsuario;
        this.ativo = true;
    }

    // ========== GETTERS E SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }

    public String getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(String dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    // ========== MÉTODOS UTILITÁRIOS ==========

    public String getTipo() {
        return tipoUsuario;
    }

    public void setTipo(String tipo) {
        this.tipoUsuario = tipo;
    }

    public boolean isCliente() {
        return "CLIENTE".equals(tipoUsuario);
    }

    public boolean isFuncionario() {
        return "FUNCIONARIO".equals(tipoUsuario);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(tipoUsuario);
    }

    public String getSalarioFormatado() {
        if (salario == null || salario == 0) {
            return "-";
        }
        return String.format("%.2f MT", salario);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", telefone='" + telefone + '\'' +
                ", tipoUsuario='" + tipoUsuario + '\'' +
                ", cargo='" + cargo + '\'' +
                ", salario=" + salario +
                ", ativo=" + ativo +
                '}';
    }
}