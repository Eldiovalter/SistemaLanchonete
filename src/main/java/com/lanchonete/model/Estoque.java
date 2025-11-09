package com.lanchonete.model;



import java.time.LocalDateTime;

public class Estoque {
    private Long id;
    private Produto produto;
    private double quantidadeAtual;
    private double quantidadeMinima;
    private String unidade;
    private double precoUnitario;
    private LocalDateTime dataEntrada;
    private LocalDateTime dataSaida;
    private String status;
    private String fornecedor;
    private String lote;
    private LocalDateTime dataValidade;

    public Estoque() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public double getQuantidadeAtual() { return quantidadeAtual; }
    public void setQuantidadeAtual(double quantidadeAtual) { this.quantidadeAtual = quantidadeAtual; }

    public double getQuantidadeMinima() { return quantidadeMinima; }
    public void setQuantidadeMinima(double quantidadeMinima) { this.quantidadeMinima = quantidadeMinima; }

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
}

