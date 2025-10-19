package br.ufu.poo2.biblioteca.interfaces;

import br.ufu.poo2.biblioteca.model.Multa;
import java.util.List;

/**
 * Interface para operações administrativas de multas
 * Princípio ISP - Interface específica para administração de multas
 */
public interface AdministracaoMulta {
    void absolverMulta(Long multaId, String observacoes);
    List<Multa> listarMultasPendentes();
    List<Multa> listarMultasVencidas();
    void processarMultasVencidas();
}
