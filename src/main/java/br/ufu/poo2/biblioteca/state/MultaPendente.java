package br.ufu.poo2.biblioteca.state;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Estado: Multa Pendente (dentro do prazo)
 */
public class MultaPendente extends EstadoMulta {
    public MultaPendente(Multa multa) {
        super(multa);
    }

    @Override
    public boolean podeSerPaga() {
        return true;
    }

    @Override
    public boolean podeSerAbsolvida() {
        return true;
    }

    @Override
    public double calcularValorComJuros() {
        return multa.getValor(); // Valor original, sem juros
    }

    @Override
    public String getDescricaoEstado() {
        return "Pendente";
    }

    @Override
    public void processar() {
        java.util.Date hoje = new java.util.Date();
        if (hoje.after(multa.getDataDevolucao())) {
            multa.setEstado(new MultaVencida(multa));
        }
    }
}
