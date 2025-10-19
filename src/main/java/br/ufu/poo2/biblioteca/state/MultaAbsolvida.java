package br.ufu.poo2.biblioteca.state;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Estado: Multa Absolvida pelo Admin
 */
public class MultaAbsolvida extends EstadoMulta {
    public MultaAbsolvida(Multa multa) {
        super(multa);
    }

    @Override
    public boolean podeSerPaga() {
        return false;
    }

    @Override
    public boolean podeSerAbsolvida() {
        return false;
    }

    @Override
    public double calcularValorComJuros() {
        return 0.0; // Multa foi absolvida
    }

    @Override
    public String getDescricaoEstado() {
        return "Absolvida";
    }

    @Override
    public void processar() {
        // Multa absolvida não precisa de processamento
    }
}
