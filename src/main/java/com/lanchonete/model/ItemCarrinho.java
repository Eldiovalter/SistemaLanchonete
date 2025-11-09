package com.lanchonete.model;

public class ItemCarrinho {
    private Produto produto;
    private int quantidade;
    private String observacoes;

    public ItemCarrinho() {
    }

    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.observacoes = "";
    }

    public ItemCarrinho(Produto produto, int quantidade, String observacoes) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.observacoes = observacoes;
    }

    // Getters e Setters
    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    // Métodos auxiliares
    public double getSubtotal() {
        return produto.getPreco() * quantidade;
    }

    @Override
    public String toString() {
        return produto.getNome() + " x" + quantidade + " = " + String.format("%.2f MT", getSubtotal());
    }
}