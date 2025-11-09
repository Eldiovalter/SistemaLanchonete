package com.lanchonete.model;

import java.time.LocalDateTime;

class ItemEstoque {
    private Long id;
    private Long produtoId;
    private String nomeProduto;
    private String categoria;
    private double quantidadeAtual;
    private double quantidadeMinima;
    private String unidade; // UN, KG, L, ML, etc
    private double precoUnitario;
    private LocalDateTime dataEntrada;
    private LocalDateTime dataSaida;
    private String status; // DISPONIVEL, BAIXO_ESTOQUE, INDISPONIVEL
    private String fornecedor;
    private String lote;
    private LocalDateTime dataValidade;

    public ItemEstoque() {
        this.dataEntrada = LocalDateTime.now();
        this.status = "DISPONIVEL";
    }

    public ItemEstoque(Long produtoId, String nomeProduto, double quantidadeAtual,
                       double quantidadeMinima, String unidade) {
        this();
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.quantidadeAtual = quantidadeAtual;
        this.quantidadeMinima = quantidadeMinima;
        this.unidade = unidade;
        this.atualizarStatus();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getQuantidadeAtual() { return quantidadeAtual; }
    public void setQuantidadeAtual(double quantidadeAtual) {
        this.quantidadeAtual = quantidadeAtual;
        this.atualizarStatus();
    }

    public double getQuantidadeMinima() { return quantidadeMinima; }
    public void setQuantidadeMinima(double quantidadeMinima) {
        this.quantidadeMinima = quantidadeMinima;
        this.atualizarStatus();
    }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) { this.precoUnitario = precoUnitario; }

    public LocalDateTime getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDateTime dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDateTime getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDateTime dataSaida) { this.dataSaida = dataSaida; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFornecedor() { return fornecedor; }
    public void setFornecedor(String fornecedor) { this.fornecedor = fornecedor; }

    public String getLote() { return lote; }
    public void setLote(String lote) { this.lote = lote; }

    public LocalDateTime getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDateTime dataValidade) { this.dataValidade = dataValidade; }

    /**
     * Atualiza o status baseado na quantidade atual
     */
    private void atualizarStatus() {
        if (quantidadeAtual <= 0) {
            this.status = "INDISPONIVEL";
        } else if (quantidadeAtual <= quantidadeMinima) {
            this.status = "BAIXO_ESTOQUE";
        } else {
            this.status = "DISPONIVEL";
        }
    }

    /**
     * Registra uma entrada de estoque
     */
    public void registrarEntrada(double quantidade) {
        this.quantidadeAtual += quantidade;
        this.dataEntrada = LocalDateTime.now();
        this.atualizarStatus();
    }

    /**
     * Registra uma saída de estoque
     */
    public void registrarSaida(double quantidade) {
        this.quantidadeAtual -= quantidade;
        this.dataSaida = LocalDateTime.now();
        this.atualizarStatus();
    }

    /**
     * Verifica se há quantidade suficiente disponível
     */
    public boolean temDisponivel(double quantidade) {
        return this.quantidadeAtual >= quantidade;
    }

    /**
     * Calcula o valor total em estoque
     */
    public double getValorTotal() {
        return quantidadeAtual * precoUnitario;
    }

    @Override
    public String toString() {
        return nomeProduto + " - " + quantidadeAtual + " " + unidade +
                " (" + status + ")";
    }
}