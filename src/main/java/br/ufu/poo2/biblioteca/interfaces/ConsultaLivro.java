package br.ufu.poo2.biblioteca.interfaces;

import br.ufu.poo2.biblioteca.model.Livro;

/**
 * Interface para operações básicas de consulta de livros
 * Princípio ISP - Interface específica para consultas
 */
public interface ConsultaLivro {
    Livro buscarPorId(Long id);
    boolean isDisponivel(Long livroId);
    int getQuantidadeDisponivel(Long livroId);
    String getInformacoesEmprestimo(Long livroId);
}
