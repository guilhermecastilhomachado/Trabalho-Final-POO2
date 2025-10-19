package br.ufu.poo2.biblioteca.interfaces;

import br.ufu.poo2.biblioteca.model.Multa;

/**
 * Interface para operações de usuário com multas
 * Princípio ISP - Interface específica para usuários
 */
public interface OperacaoMultaUsuario {
    boolean pagarMulta(Long multaId);
    double calcularValorTotal(Long multaId);
    String getStatusMulta(Long multaId);
}
