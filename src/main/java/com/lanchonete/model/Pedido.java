package com.lanchonete.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private long id;  // Alterado para long para compatibilidade
    private int usuarioId;
    private String clienteNome;  // Alterado de nomeCliente para clienteNome
    private LocalDateTime dataPedido;  // Alterado de dataHora para dataPedido
    private double subtotal;
    private double taxaServico;
    private double total;
    private String status; // PENDENTE, FINALIZADO, CANCELADO
    private String observacoes;
    private List<ItemPedido> itens;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.dataPedido = LocalDateTime.now();
        this.status = "PENDENTE";
    }

    public Pedido(int usuarioId, String clienteNome) {
        this();
        this.usuarioId = usuarioId;
        this.clienteNome = clienteNome;
    }

    // Getters e Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    // Mantém compatibilidade com código antigo
    public String getNomeCliente() {
        return clienteNome;
    }

    public void setNomeCliente(String nomeCliente) {
        this.clienteNome = nomeCliente;
    }

    public LocalDateTime getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDateTime dataPedido) {
        this.dataPedido = dataPedido;
    }

    // Mantém compatibilidade com código antigo
    public LocalDateTime getDataHora() {
        return dataPedido;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataPedido = dataHora;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getTaxaServico() {
        return taxaServico;
    }

    public void setTaxaServico(double taxaServico) {
        this.taxaServico = taxaServico;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public void adicionarItem(ItemPedido item) {
        this.itens.add(item);
    }

    public void calcularTotais() {
        this.subtotal = itens.stream()
                .mapToDouble(ItemPedido::getSubtotal)
                .sum();
        this.taxaServico = this.subtotal * 0.10; // 10% de taxa
        this.total = this.subtotal + this.taxaServico;
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " - " + clienteNome + " - " + status + " - Total: " + total + " MT";
    }
}