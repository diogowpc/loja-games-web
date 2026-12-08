package br.edu.ifpb.lojagames.dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CompraJogoDTO {

    private String nomeCliente;
    private String tituloJogo;
    private String tipoPagamento;
    private LocalDate dataVenda;
    private String status;

    public CompraJogoDTO() {
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getTituloJogo() {
        return tituloJogo;
    }

    public void setTituloJogo(String tituloJogo) {
        this.tituloJogo = tituloJogo;
    }

    public String getTipoPagamento() {
        return tipoPagamento;
    }

    public void setTipoPagamento(String tipoPagamento) {
        this.tipoPagamento = tipoPagamento;
    }

    public LocalDate getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDate dataVenda) {
        this.dataVenda = dataVenda;
    }

    // data no padrão brasileiro, para exibir na tabela
    public String getDataVendaFormatada() {
        return this.dataVenda.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
