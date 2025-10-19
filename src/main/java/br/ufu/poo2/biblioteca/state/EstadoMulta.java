package br.ufu.poo2.biblioteca.state;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Padrão State para gerenciar estados das multas
 * Cada estado tem comportamentos específicos
 */
public abstract class EstadoMulta {
    protected Multa multa;

    public EstadoMulta(Multa multa) {
        this.multa = multa;
    }

    public abstract boolean podeSerPaga();
    public abstract boolean podeSerAbsolvida();
    public abstract double calcularValorComJuros();
    public abstract String getDescricaoEstado();
    public abstract void processar();
}
