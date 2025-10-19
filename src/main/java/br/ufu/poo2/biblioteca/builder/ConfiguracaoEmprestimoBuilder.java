package br.ufu.poo2.biblioteca.builder;

import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.model.Usuario;
import java.util.Date;
import java.util.Calendar;

/**
 * Padrão Builder para criar configurações de empréstimo
 * Permite construir objetos complexos passo a passo
 */
public class ConfiguracaoEmprestimoBuilder {
    private Livro livro;
    private Usuario usuario;
    private Date dataEmprestimo;
    private Date dataDevolucao;
    private double valorMulta;
    private String observacoes;

    public ConfiguracaoEmprestimoBuilder comLivro(Livro livro) {
        this.livro = livro;
        return this;
    }

    public ConfiguracaoEmprestimoBuilder comUsuario(Usuario usuario) {
        this.usuario = usuario;
        return this;
    }

    public ConfiguracaoEmprestimoBuilder comDataEmprestimo(Date dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
        return this;
    }

    public ConfiguracaoEmprestimoBuilder calcularDataDevolucao() {
        if (this.dataEmprestimo != null && this.livro != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(this.dataEmprestimo);
            cal.add(Calendar.DAY_OF_MONTH, this.livro.getPrazoEmprestimoDias());
            this.dataDevolucao = cal.getTime();
        }
        return this;
    }

    public ConfiguracaoEmprestimoBuilder comValorMulta(double valorMulta) {
        this.valorMulta = valorMulta;
        return this;
    }

    public ConfiguracaoEmprestimoBuilder calcularValorMulta() {
        if (this.livro != null) {
            this.valorMulta = this.livro.getValorMultaDiaria();
        }
        return this;
    }

    public ConfiguracaoEmprestimoBuilder comObservacoes(String observacoes) {
        this.observacoes = observacoes;
        return this;
    }

    public ConfiguracaoEmprestimo build() {
        return new ConfiguracaoEmprestimo(livro, usuario, dataEmprestimo,
                                        dataDevolucao, valorMulta, observacoes);
    }

    // Classe interna para representar a configuração criada
    public static class ConfiguracaoEmprestimo {
        private final Livro livro;
        private final Usuario usuario;
        private final Date dataEmprestimo;
        private final Date dataDevolucao;
        private final double valorMulta;
        private final String observacoes;

        public ConfiguracaoEmprestimo(Livro livro, Usuario usuario, Date dataEmprestimo,
                                    Date dataDevolucao, double valorMulta, String observacoes) {
            this.livro = livro;
            this.usuario = usuario;
            this.dataEmprestimo = dataEmprestimo;
            this.dataDevolucao = dataDevolucao;
            this.valorMulta = valorMulta;
            this.observacoes = observacoes;
        }

        // Getters
        public Livro getLivro() { return livro; }
        public Usuario getUsuario() { return usuario; }
        public Date getDataEmprestimo() { return dataEmprestimo; }
        public Date getDataDevolucao() { return dataDevolucao; }
        public double getValorMulta() { return valorMulta; }
        public String getObservacoes() { return observacoes; }
    }
}
