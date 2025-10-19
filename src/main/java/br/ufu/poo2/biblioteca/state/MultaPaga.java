package br.ufu.poo2.biblioteca.state;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Estado: Multa Paga
 */
public class MultaPaga extends EstadoMulta {
    public MultaPaga(Multa multa) {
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
        return 0.0; // Multa já foi paga
    }

    @Override
    public String getDescricaoEstado() {
        return "Paga";
    }

    @Override
    public void processar() {
        // Multa paga não precisa de processamento
    }
}
