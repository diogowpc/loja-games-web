package br.edu.ifpb.lojagames.dto;

import java.math.BigDecimal;

public class FaturamentoPagamentoDTO {

    private String formaPagamento;
    private Long qtdCompras;
    private BigDecimal totalVendido;

    public FaturamentoPagamentoDTO() {
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public Long getQtdCompras() {
        return qtdCompras;
    }

    public void setQtdCompras(Long qtdCompras) {
        this.qtdCompras = qtdCompras;
    }

    public BigDecimal getTotalVendido() {
        return totalVendido;
    }

    public void setTotalVendido(BigDecimal totalVendido) {
        this.totalVendido = totalVendido;
    }
}
