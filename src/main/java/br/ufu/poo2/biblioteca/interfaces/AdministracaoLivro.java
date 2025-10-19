package br.ufu.poo2.biblioteca.interfaces;

import br.ufu.poo2.biblioteca.model.Livro;

/**
 * Interface para operações administrativas de livros
 * Princípio ISP - Interface específica para administração
 */
public interface AdministracaoLivro {
    void salvarLivro(Livro livro);
    void deletarLivro(Long id);
    void atualizarConfiguracaoEmprestimo(Long livroId, int prazoEmprestimo, double valorMulta);
    void alterarQuantidadeTotal(Long livroId, int novaQuantidade);
}
