package br.edu.ifpb.lojagames.dto;

import java.math.BigDecimal;

public class ItemCompraDTO {

    private String tituloJogo;
    private Integer quantidade;
    private BigDecimal precoUnitario;

    public ItemCompraDTO() {
    }

    public String getTituloJogo() {
        return tituloJogo;
    }

    public void setTituloJogo(String tituloJogo) {
        this.tituloJogo = tituloJogo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    // quantidade x preço, calculado na hora de exibir
    public BigDecimal getSubtotal() {
        return this.precoUnitario.multiply(BigDecimal.valueOf(this.quantidade));
    }
}