package br.edu.ifpb.lojagames.dto;

import java.math.BigDecimal;

public class FaturamentoGeneroDTO {

    private String genero;
    private Long unidadesVendidas;
    private BigDecimal totalVendido;

    public FaturamentoGeneroDTO() {
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Long getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public void setUnidadesVendidas(Long unidadesVendidas) {
        this.unidadesVendidas = unidadesVendidas;
    }

    public BigDecimal getTotalVendido() {
        return totalVendido;
    }

    public void setTotalVendido(BigDecimal totalVendido) {
        this.totalVendido = totalVendido;
    }
}