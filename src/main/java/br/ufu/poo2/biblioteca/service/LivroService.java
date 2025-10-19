package br.ufu.poo2.biblioteca.service;

import java.util.List;
import java.text.SimpleDateFormat;

import org.springframework.stereotype.Service;

import br.ufu.poo2.biblioteca.model.Livro;
import br.ufu.poo2.biblioteca.repository.LivroRepository;
import br.ufu.poo2.biblioteca.interfaces.ConsultaLivro;
import br.ufu.poo2.biblioteca.interfaces.AdministracaoLivro;

@Service
public class LivroService implements ConsultaLivro, AdministracaoLivro {
    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public List<Livro> listarLivros() {
        return livroRepository.findAll();
    }

    // Implementação da interface ConsultaLivro
    @Override
    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id).orElse(null);
    }

    @Override
    public boolean isDisponivel(Long livroId) {
        Livro livro = buscarPorId(livroId);
        return livro != null && livro.getQuantidadeDisponivel() > 0;
    }

    @Override
    public int getQuantidadeDisponivel(Long livroId) {
        Livro livro = buscarPorId(livroId);
        return livro != null ? livro.getQuantidadeDisponivel() : 0;
    }

    @Override
    public String getInformacoesEmprestimo(Long livroId) {
        Livro livro = buscarPorId(livroId);
        if (livro == null) return "Livro não encontrado";

        StringBuilder info = new StringBuilder();
        info.append("Prazo de empréstimo: ").append(livro.getPrazoEmprestimoDias()).append(" dias\n");
        info.append("Valor da multa por dia de atraso: R$ ").append(String.format("%.2f", livro.getValorMultaDiaria())).append("\n");
        info.append("⚠️ ATENÇÃO: Após o vencimento, será cobrada multa diária com acréscimo de 10% sobre o valor total a cada dia de atraso!");
        return info.toString();
    }

    // Implementação da interface AdministracaoLivro
    @Override
    public void salvarLivro(Livro livro) {
        livroRepository.save(livro);
    }

    @Override
    public void deletarLivro(Long id) {
        Livro livro = buscarPorId(id);
        if (livro != null) {
            livroRepository.delete(livro);
        }
    }

    @Override
    public void atualizarConfiguracaoEmprestimo(Long livroId, int prazoEmprestimo, double valorMulta) {
        Livro livro = buscarPorId(livroId);
        if (livro != null) {
            livro.setPrazoEmprestimoDias(prazoEmprestimo);
            livro.setValorMultaDiaria(valorMulta);
            salvarLivro(livro);
        }
    }

    @Override
    public void alterarQuantidadeTotal(Long livroId, int novaQuantidade) {
        Livro livro = buscarPorId(livroId);
        if (livro != null) {
            int diferenca = novaQuantidade - livro.getQuantidadeTotal();
            livro.setQuantidadeTotal(novaQuantidade);
            livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + diferenca);
            salvarLivro(livro);
        }
    }

    // Métodos de compatibilidade para manter funcionamento existente
    public void saveLivro(Livro livro) {
        salvarLivro(livro);
    }

    public Livro findById(Long id) {
        return buscarPorId(id);
    }

    public void deleteLivro(Livro livro) {
        livroRepository.delete(livro);
    }
}
