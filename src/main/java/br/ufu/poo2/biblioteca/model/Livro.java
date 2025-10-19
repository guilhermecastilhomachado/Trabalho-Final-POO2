package br.ufu.poo2.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Entity
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "isbn")
    private String isbn;

    private String titulo;
    private String autor;
    private String editora;
    private String categoria; // 🆕 Campo categoria adicionado
    private int ano;

    // Campo capa que estava faltando
    private String capa;

    // Campo descricao que também estava faltando
    private String descricao;

    @Column(name = "quantidade_total")
    private int quantidadeTotal;

    @Column(name = "quantidade_disponivel")
    private int quantidadeDisponivel;

    // Novos campos para configuração do empréstimo
    @Column(name = "prazo_emprestimo_dias")
    private int prazoEmprestimoDias = 7; // valor padrão de 7 dias

    @Column(name = "valor_multa_diaria")
    private double valorMultaDiaria = 2.0; // valor padrão de R$ 2,00 por dia

    public void Emprestar() {
        if (quantidadeDisponivel <= 0) {
            throw new IllegalArgumentException("Não há livros disponíveis");
        }
        quantidadeDisponivel--;
    }

    public void Devolver() {
        quantidadeDisponivel++;
        if (quantidadeDisponivel > quantidadeTotal) {
            quantidadeTotal = quantidadeDisponivel;
        }
    }

    // Construtor para facilitar criação
    public Livro(String titulo, String autor, String isbn, String categoria, int quantidadeDisponivel) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.categoria = categoria;
        this.quantidadeDisponivel = quantidadeDisponivel;
        this.quantidadeTotal = quantidadeDisponivel;
    }

    @Override
    public String toString() {
        return "Livro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", autor='" + autor + '\'' +
                ", categoria='" + categoria + '\'' +
                ", quantidadeDisponivel=" + quantidadeDisponivel +
                '}';
    }
}
