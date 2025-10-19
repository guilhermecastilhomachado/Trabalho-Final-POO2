package br.ufu.poo2.biblioteca.state;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Estado: Multa Vencida (com juros acumulados)
 */
public class MultaVencida extends EstadoMulta {
    public MultaVencida(Multa multa) {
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
        java.util.Date hoje = new java.util.Date();
        long diasVencida = (hoje.getTime() - multa.getDataDevolucao().getTime()) / (1000 * 60 * 60 * 24);
        double juros = multa.getValor() * 0.10 * diasVencida; // 10% por dia
        return multa.getValor() + juros;
    }

    @Override
    public String getDescricaoEstado() {
        return "Vencida";
    }

    @Override
    public void processar() {
        // Multa vencida permanece vencida até ser paga ou absolvida
    }
}
