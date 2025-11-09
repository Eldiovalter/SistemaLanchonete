package com.lanchonete.model;

import java.time.LocalDateTime;

public class Complemento {
    // atributos e métodos


private Long id;
    private String nome;
    private String tipo; // RECHEIO, MOLHO, BORDA, COBERTURA, ACOMPANHAMENTO
    private String categoria; // SALGADO, DOCE, AMBOS
    private double preco;
    private boolean disponivel;
    private LocalDateTime dataCadastro;

    public Complemento() {
        this.disponivel = true;
        this.dataCadastro = LocalDateTime.now();
    }

    public Complemento(Long id, String nome, String tipo, double preco) {
        this();
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.preco = preco;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    @Override
    public String toString() {
        return nome + (preco > 0 ? " (+" + String.format("%.2f MT", preco) + ")" : " (Grátis)");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Complemento that = (Complemento) obj;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}