package br.edu.ifpb.lojagames.dto;

public class JogoCatalogoDTO {

    private Integer idJogo;
    private String titulo;
    private String desenvolvedora;
    private Integer anoLancamento;
    private String classificacaoIndicativa;
    private String generos;
    private String fornecedores;
        private java.math.BigDecimal precoVenda;

    public JogoCatalogoDTO() {
    }

    public Integer getIdJogo() {
        return idJogo;
    }

    public void setIdJogo(Integer idJogo) {
        this.idJogo = idJogo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDesenvolvedora() {
        return desenvolvedora;
    }

    public void setDesenvolvedora(String desenvolvedora) {
        this.desenvolvedora = desenvolvedora;
    }

    public Integer getAnoLancamento() {
        return anoLancamento;
    }

    public void setAnoLancamento(Integer anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

        public String getClassificacaoIndicativa() {
        return classificacaoIndicativa;
    }

    public void setClassificacaoIndicativa(String classificacaoIndicativa) {
        this.classificacaoIndicativa = classificacaoIndicativa;
    }

    public String getGeneros() {
        return generos;
    }

    public void setGeneros(String generos) {
        this.generos = generos;
    }

    public String getFornecedores() {
        return fornecedores;
    }

    public void setFornecedores(String fornecedores) {
        this.fornecedores = fornecedores;
    }

    public java.util.List<String> getListaFornecedores() {
        if (this.fornecedores == null || this.fornecedores.isBlank()) {
            return java.util.List.of();
        }
        return java.util.List.of(this.fornecedores.split(" \\| "));
    }

    public java.math.BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(java.math.BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    public String getCapa() {
        return "/img/capas/" + this.idJogo + ".png";
    }
}