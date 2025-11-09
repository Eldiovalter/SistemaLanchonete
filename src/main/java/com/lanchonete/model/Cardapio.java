package com.lanchonete.model;

public class Cardapio {
    private int id;
    private String nome;
    private String descricao;
    private Categoria categoria;
    private double precoBase;
    private boolean disponivel;
    private String imagemUrl;
    private Integer idEstoque;

    public enum Categoria {
        BEBIDA, SALGADO, DOCE
    }

    public Cardapio() {}

    public Cardapio(String nome, String descricao, Categoria categoria, double precoBase) {
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.precoBase = precoBase;
        this.disponivel = true;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public double getPrecoBase() { return precoBase; }
    public void setPrecoBase(double precoBase) { this.precoBase = precoBase; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }

    public Integer getIdEstoque() { return idEstoque; }
    public void setIdEstoque(Integer idEstoque) { this.idEstoque = idEstoque; }
}