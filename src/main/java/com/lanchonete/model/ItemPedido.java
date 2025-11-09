package com.lanchonete.model;

/**
 * Classe Model para representar um Item de Pedido
 * Utilizada na tela de Cardápio para o carrinho de compras
 */
public class ItemPedido {

    private int id;
    private int idPedido;
    private int idProduto;
    private String nomeProduto;
    private String recheio;
    private String borda;
    private int quantidade;
    private double precoUnitario;
    private double precoTotal;

    // Construtor vazio (necessário para JavaFX TableView)
    public ItemPedido(int i, String nome, int quantidade, double preco) {
    }

    // Construtor completo
    public ItemPedido(int id, int idPedido, int idProduto, String nomeProduto,
                      String recheio, String borda, int quantidade,
                      double precoUnitario) {
        this.id = id;
        this.idPedido = idPedido;
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.recheio = recheio;
        this.borda = borda;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.precoTotal = calcularPrecoTotal();
    }

    // Construtor sem ID (para adicionar ao carrinho)
    public ItemPedido() {
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.recheio = recheio;
        this.borda = borda;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.precoTotal = calcularPrecoTotal();
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public String getRecheio() {
        return recheio != null ? recheio : "";
    }

    public void setRecheio(String recheio) {
        this.recheio = recheio;
    }

    public String getBorda() {
        return borda != null ? borda : "";
    }

    public void setBorda(String borda) {
        this.borda = borda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
        this.precoTotal = calcularPrecoTotal();
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
        this.precoTotal = calcularPrecoTotal();
    }

    public double getPrecoTotal() {
        return precoTotal;
    }

    public void setPrecoTotal(double precoTotal) {
        this.precoTotal = precoTotal;
    }

    // Método auxiliar para calcular o preço total
    private double calcularPrecoTotal() {
        return quantidade * precoUnitario;
    }

    // Método público para recalcular o total
    public void recalcularTotal() {
        this.precoTotal = calcularPrecoTotal();
    }

    @Override
    public String toString() {
        return "ItemPedido{" +
                "id=" + id +
                ", nomeProduto='" + nomeProduto + '\'' +
                ", recheio='" + recheio + '\'' +
                ", borda='" + borda + '\'' +
                ", quantidade=" + quantidade +
                ", precoUnitario=" + precoUnitario +
                ", precoTotal=" + precoTotal +
                '}';
    }

    public double getSubtotal() {
        return 0;
    }

    public int getProdutoId() {
        return 0;
    }

    public void setPedidoId(int pedidoId) {
    }

    public void setProdutoId(int produtoId) {
    }

    public void setSubtotal(double subtotal) {
    }
}